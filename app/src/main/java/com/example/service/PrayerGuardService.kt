package com.example.service

import android.app.Notification
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.LockOverlayActivity
import com.example.MainActivity
import com.example.MiqatApplication
import com.example.R
import com.example.domain.PrayerType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class PrayerGuardService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var monitorJob: Job? = null
    private var lastOverlayLaunchMillis = 0L

    override fun onCreate() {
        super.onCreate()
        NotificationHelper.ensureChannels(this)
        startInForeground(lockedPrayer = null)
        startMonitoringLoop()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopSelf()
            return START_NOT_STICKY
        }
        return START_STICKY
    }

    private fun startInForeground(lockedPrayer: PrayerType?) {
        val notification = buildNotification(lockedPrayer)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                NotificationHelper.NOTIFICATION_ID_GUARD,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(NotificationHelper.NOTIFICATION_ID_GUARD, notification)
        }
    }

    private fun buildNotification(lockedPrayer: PrayerType?): Notification {
        val openAppIntent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }
        val contentIntent = PendingIntent.getActivity(
            this,
            10,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val text = if (lockedPrayer != null) {
            getString(R.string.guard_service_locked_text, "صلاة ${lockedPrayer.arabicName}")
        } else {
            getString(R.string.guard_service_text)
        }

        return NotificationCompat.Builder(this, NotificationHelper.CHANNEL_GUARD)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(getString(R.string.guard_service_title))
            .setContentText(text)
            .setOngoing(true)
            .setSilent(true)
            .setContentIntent(contentIntent)
            .build()
    }

    private fun updateNotification(lockedPrayer: PrayerType?) {
        if (!PermissionChecker.hasNotificationPermission(this)) return
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        nm.notify(NotificationHelper.NOTIFICATION_ID_GUARD, buildNotification(lockedPrayer))
    }

    private fun startMonitoringLoop() {
        monitorJob?.cancel()
        monitorJob = serviceScope.launch {
            val app = applicationContext as? MiqatApplication ?: return@launch
            val repo = app.repository
            var lastEvaluatedMinute = -1L
            var lastNotifiedPrayer: PrayerType? = null

            while (isActive) {
                try {
                    val settings = repo.preferences.getSettings()
                    if (!settings.guardEnabled) {
                        delay(5000L)
                        continue
                    }

                    val currentMinute = System.currentTimeMillis() / 60_000L
                    if (currentMinute != lastEvaluatedMinute) {
                        lastEvaluatedMinute = currentMinute
                        repo.evaluateAndSyncLockState()
                    }

                    val refreshed = repo.preferences.getSettings()
                    val lock = refreshed.activeLock
                    val notifPrayer = if (lock.isLocked) lock.prayerType else null
                    if (notifPrayer != lastNotifiedPrayer) {
                        lastNotifiedPrayer = notifPrayer
                        updateNotification(notifPrayer)
                    }

                    val tempPauseUntil = repo.preferences.getTempPauseUntil()
                    val isPaused = System.currentTimeMillis() < tempPauseUntil

                    if (lock.isLocked && !isPaused && PermissionChecker.hasUsageStatsPermission(this@PrayerGuardService)) {
                        val fgPackage = detectForegroundPackage()
                        if (fgPackage != null && fgPackage != packageName) {
                            val guarded = repo.getGuardedPackageNames()
                            val now = System.currentTimeMillis()
                            if (guarded.contains(fgPackage) && (now - lastOverlayLaunchMillis) > 1500L) {
                                lastOverlayLaunchMillis = now
                                launchLockScreen(lock.prayerType, lock.dateKey, lock.isManualPreview)
                            }
                        }
                    }
                } catch (_: Exception) {
                    // Keep guard service resilient
                }
                delay(1200L)
            }
        }
    }

    private fun detectForegroundPackage(): String? {
        val usm = getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager ?: return null
        val endTime = System.currentTimeMillis()
        val beginTime = endTime - 10_000L
        var lastPkg: String? = null
        var lastTime = 0L

        val events = usm.queryEvents(beginTime, endTime)
        val event = UsageEvents.Event()
        while (events.hasNextEvent()) {
            events.getNextEvent(event)
            if (event.eventType == UsageEvents.Event.ACTIVITY_RESUMED && event.timeStamp >= lastTime) {
                lastTime = event.timeStamp
                lastPkg = event.packageName
            }
        }
        return lastPkg
    }

    private fun launchLockScreen(prayerType: PrayerType, dateKey: String, isPreview: Boolean) {
        val lockIntent = Intent(this, LockOverlayActivity::class.java).apply {
            addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
            )
            putExtra(LockOverlayActivity.EXTRA_PRAYER_KEY, prayerType.key)
            putExtra(LockOverlayActivity.EXTRA_DATE_KEY, dateKey)
            putExtra(LockOverlayActivity.EXTRA_IS_PREVIEW, isPreview)
        }
        runCatching { startActivity(lockIntent) }
    }

    override fun onDestroy() {
        monitorJob?.cancel()
        serviceScope.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        const val ACTION_START = "com.example.action.START_GUARD"
        const val ACTION_STOP = "com.example.action.STOP_GUARD"

        fun start(context: Context) {
            val intent = Intent(context, PrayerGuardService::class.java).apply {
                action = ACTION_START
            }
            runCatching {
                ContextCompat.startForegroundService(context, intent)
            }
        }

        fun stop(context: Context) {
            val intent = Intent(context, PrayerGuardService::class.java).apply {
                action = ACTION_STOP
            }
            runCatching { context.stopService(intent) }
        }
    }
}
