package com.example.ui.screens

import android.Manifest
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.MiqatSettings
import com.example.data.repository.InstalledAppItem
import com.example.domain.PermissionHealth
import com.example.service.PermissionChecker
import com.example.ui.components.PermissionRowCard
import com.example.ui.components.SectionHeader

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AppGuardScreen(
    settings: MiqatSettings,
    permissionHealth: PermissionHealth,
    installedApps: List<InstalledAppItem>,
    appsLoading: Boolean,
    onToggleGuard: (Boolean) -> Unit,
    onToggleStrictMode: (Boolean) -> Unit,
    onGracePeriodChange: (Int) -> Unit,
    onQuestionsCountChange: (Int) -> Unit,
    onToggleApp: (InstalledAppItem, Boolean) -> Unit,
    onSetAllApps: (Boolean) -> Unit,
    onRefreshPermissions: () -> Unit,
    onPreviewLock: () -> Unit
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {
        onRefreshPermissions()
    }

    val filteredApps = remember(installedApps, searchQuery) {
        if (searchQuery.isBlank()) installedApps
        else installedApps.filter {
            it.label.contains(searchQuery, ignoreCase = true) ||
                it.packageName.contains(searchQuery, ignoreCase = true)
        }
    }
    val guardedCount = remember(installedApps) { installedApps.count { it.isGuarded } }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "حماية التطبيقات",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "يُمنع فتح التطبيقات المختارة عند دخول وقت الصلاة حتى تصلي وتجيب عن الأسئلة",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Master Guard Toggle
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (settings.guardEnabled) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surface
                    ),
                    shape = MaterialTheme.shapes.large
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Shield,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (settings.guardEnabled) "حارس الصلاة مفعّل" else "حارس الصلاة متوقف",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "$guardedCount تطبيقاً مقفلاً عند الصلاة",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = settings.guardEnabled,
                            onCheckedChange = onToggleGuard,
                            modifier = Modifier.testTag("master_guard_switch")
                        )
                    }
                }
            }

            // Permissions Health Section
            item {
                SectionHeader(
                    title = "الأذونات المطلوبة للحماية",
                    subtitle = "${permissionHealth.coreGrantedCount}/4 جاهزة"
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PermissionRowCard(
                        title = "إذن تتبع استخدام التطبيقات",
                        description = "لاكتشاف فتح التطبيق المقفل أثناء وقت الصلاة",
                        isGranted = permissionHealth.hasUsageStats,
                        buttonLabel = "منح",
                        testTag = "grant_usage_button",
                        onAction = { PermissionChecker.openUsageAccessSettings(context) }
                    )
                    PermissionRowCard(
                        title = "إذن الظهور فوق التطبيقات",
                        description = "لعرض شاشة قفل الصلاة فوراً فوق أي تطبيق",
                        isGranted = permissionHealth.hasOverlay,
                        buttonLabel = "منح",
                        testTag = "grant_overlay_button",
                        onAction = { PermissionChecker.openOverlaySettings(context) }
                    )
                    PermissionRowCard(
                        title = "إذن الإشعارات",
                        description = "لتنبيهك بدخول وقت الصلاة وتشغيل الحارس في الخلفية",
                        isGranted = permissionHealth.hasNotifications,
                        buttonLabel = "تفعيل",
                        testTag = "grant_notifications_button",
                        onAction = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                PermissionChecker.openAppNotificationSettings(context)
                            }
                        }
                    )
                    PermissionRowCard(
                        title = "التنبيهات الدقيقة",
                        description = "لتفعيل القفل عند لحظة الأذان بدقة عالية",
                        isGranted = permissionHealth.hasExactAlarm,
                        buttonLabel = "منح",
                        testTag = "grant_exact_alarm_button",
                        onAction = { PermissionChecker.openExactAlarmSettings(context) }
                    )
                }
            }

            // Lock Rules Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    shape = MaterialTheme.shapes.large
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "قواعد القفل والأسئلة",
                            style = MaterialTheme.typography.titleMedium
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "مهلة قبل قفل التطبيقات بعد الأذان",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(0, 5, 10, 15, 30).forEach { min ->
                                    FilterChip(
                                        selected = settings.gracePeriodMinutes == min,
                                        onClick = { onGracePeriodChange(min) },
                                        label = {
                                            Text(if (min == 0) "فوري" else "$min د")
                                        }
                                    )
                                }
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "عدد الأسئلة المطلوب الإجابة عنها للفتح",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(2, 3, 5).forEach { count ->
                                    FilterChip(
                                        selected = settings.questionsPerPrayer == count,
                                        onClick = { onQuestionsCountChange(count) },
                                        label = { Text("$count أسئلة") }
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "الوضع الصارم",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = "يمنع خيار الإيقاف الطارئ المؤقت (تبقى المكالمات متاحة دائماً)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = settings.strictMode,
                                onCheckedChange = onToggleStrictMode,
                                modifier = Modifier.testTag("strict_mode_switch")
                            )
                        }

                        Button(
                            onClick = onPreviewLock,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("guard_preview_lock_button"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("تجربة شاشة القفل والأسئلة الآن")
                        }
                    }
                }
            }

            // Apps Selection Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "التطبيقات المقفلة ($guardedCount)",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Row {
                        TextButton(onClick = { onSetAllApps(true) }) {
                            Text("قفل الكل")
                        }
                        TextButton(onClick = { onSetAllApps(false) }) {
                            Text("إلغاء الكل")
                        }
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("apps_search_input"),
                    label = { Text("ابحث عن تطبيق...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp)
                )
            }

            if (appsLoading) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
            } else if (filteredApps.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Apps,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(40.dp)
                        )
                        Text("لا توجد تطبيقات مطابقة", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            } else {
                items(filteredApps, key = { it.packageName }) { app ->
                    AppGuardRow(
                        item = app,
                        onToggle = { checked -> onToggleApp(app, checked) }
                    )
                }
            }

            item {
                OutlinedButton(
                    onClick = onRefreshPermissions,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("إعادة فحص الأذونات")
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun AppGuardRow(
    item: InstalledAppItem,
    onToggle: (Boolean) -> Unit
) {
    val bitmap = remember(item.packageName) {
        drawableToBitmap(item.icon)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = 1.dp,
            color = if (item.isGuarded) MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
            else MaterialTheme.colorScheme.outlineVariant
        ),
        shape = RoundedCornerShape(14.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (bitmap != null) {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = item.label,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Apps, contentDescription = null, modifier = Modifier.size(20.dp))
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.label,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
                Text(
                    text = if (item.isGuarded) "مقفل أثناء وقت الصلاة" else "مستثنى من القفل",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (item.isGuarded) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Switch(
                checked = item.isGuarded,
                onCheckedChange = onToggle
            )
        }
    }
}

private fun drawableToBitmap(drawable: Drawable?): Bitmap? {
    if (drawable == null) return null
    return try {
        val width = drawable.intrinsicWidth.takeIf { it > 0 }?.coerceAtMost(96) ?: 96
        val height = drawable.intrinsicHeight.takeIf { it > 0 }?.coerceAtMost(96) ?: 96
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        bmp
    } catch (_: Exception) {
        null
    }
}
