package com.example.data.repository

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.os.Build
import com.example.data.local.GuardedAppEntity

data class InstalledAppItem(
    val packageName: String,
    val label: String,
    val icon: Drawable?,
    val isGuarded: Boolean
)

class InstalledAppsProvider(private val context: Context) {

    private val exemptPackages = setOf(
        context.packageName,
        "com.android.dialer",
        "com.google.android.dialer",
        "com.samsung.android.dialer",
        "com.android.contacts",
        "com.google.android.contacts",
        "com.android.settings",
        "com.android.emergency",
        "com.android.phone",
        "com.android.systemui"
    )

    fun loadLaunchableApps(savedStates: Map<String, Boolean>): List<InstalledAppItem> {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }

        val resolveInfos = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(intent, 0)
        }

        val defaultSuggested = listOf(
            "instagram", "tiktok", "musically", "youtube", "twitter", "facebook",
            "snapchat", "whatsapp", "telegram", "reddit", "netflix", "twitch", "game", "chrome"
        )

        return resolveInfos
            .mapNotNull { info ->
                val pkg = info.activityInfo?.packageName ?: return@mapNotNull null
                if (exemptPackages.contains(pkg)) return@mapNotNull null
                val label = info.loadLabel(pm)?.toString()?.trim().takeUnless { it.isNullOrBlank() } ?: pkg
                val icon = try {
                    info.loadIcon(pm)
                } catch (_: Exception) {
                    null
                }
                val defaultGuarded = defaultSuggested.any { pkg.contains(it, ignoreCase = true) }
                InstalledAppItem(
                    packageName = pkg,
                    label = label,
                    icon = icon,
                    isGuarded = savedStates[pkg] ?: defaultGuarded
                )
            }
            .distinctBy { it.packageName }
            .sortedWith(compareByDescending<InstalledAppItem> { it.isGuarded }.thenBy { it.label.lowercase() })
    }

    fun toEntities(items: List<InstalledAppItem>): List<GuardedAppEntity> {
        return items.map { GuardedAppEntity(it.packageName, it.label, it.isGuarded) }
    }
}
