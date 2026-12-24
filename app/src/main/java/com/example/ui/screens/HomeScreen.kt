package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.MiqatSettings
import com.example.domain.MonthlyActivationStatus
import com.example.domain.PermissionHealth
import com.example.domain.PrayerScheduleItem
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.prayerIcon
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBright
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.WarningAmber
import com.example.ui.viewmodel.HomeSnapshot

@Composable
fun HomeScreen(
    snapshot: HomeSnapshot,
    activationStatus: MonthlyActivationStatus,
    settings: MiqatSettings,
    permissionHealth: PermissionHealth,
    guardedAppsCount: Int,
    onOpenActivationSheet: () -> Unit,
    onOpenGuardTab: () -> Unit,
    onLaunchLockScreen: () -> Unit,
    onPreviewQuizLock: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top Brand Greeting Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "ميقات",
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontFamily = AmiriFontFamily
                            ),
                            color = MaterialTheme.colorScheme.primary
                        )
                        val hijriLabel = snapshot.todayDay?.let {
                            "${it.weekdayAr} • ${it.hijriDay} ${it.hijriMonthAr} ${it.hijriYear} هـ"
                        } ?: "حارس الصلاة والمواقيت الشهرية"
                        Text(
                            text = hijriLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    StatusPill(
                        label = activationStatus.cityArabicLabel,
                        icon = Icons.Rounded.LocationOn,
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50.dp))
                            .clickable(onClick = onOpenActivationSheet)
                    )
                }
            }

            // Dawn Sanctuary Hero Card
            item {
                DawnHeroCard(
                    snapshot = snapshot,
                    isActivated = activationStatus.isActivatedForCurrentMonth,
                    onActivateClick = onOpenActivationSheet
                )
            }

            // Active Lock Urgent Banner (if a prayer lock is currently engaged)
            item {
                AnimatedVisibility(
                    visible = settings.activeLock.isLocked,
                    enter = fadeIn() + slideInVertically()
                ) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("active_lock_banner"),
                        colors = CardDefaults.cardColors(
                            containerColor = EmeraldDeep
                        ),
                        border = BorderStroke(1.dp, GoldBright.copy(alpha = 0.6f)),
                        shape = MaterialTheme.shapes.large
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = null,
                                    tint = GoldBright,
                                    modifier = Modifier.size(24.dp)
                                )
                                Text(
                                    text = "التطبيقات مقفلة لصلاة ${settings.activeLock.prayerType.arabicName}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White
                                )
                            }
                            Text(
                                text = "أدِّ صلاتك بخشوع، ثم أجب عن ${settings.questionsPerPrayer} أسئلة شرعية لفتح التطبيقات فوراً.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                            Button(
                                onClick = onLaunchLockScreen,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("unlock_now_button"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = GoldBright,
                                    contentColor = EmeraldDeep
                                ),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(Icons.Rounded.Quiz, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("صليتُ — أجب عن الأسئلة للفتح", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Monthly Offline Activation Status Card
            item {
                MonthlyActivationCard(
                    status = activationStatus,
                    onSyncClick = onOpenActivationSheet
                )
            }

            // Guard Readiness Quick Strip
            if (!permissionHealth.allGranted || guardedAppsCount == 0) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onOpenGuardTab)
                            .testTag("setup_guard_card"),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer
                        ),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WarningAmber,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(24.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "أكمل إعداد حارس التطبيقات",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Text(
                                    text = "فعّل أذونات الاستخدام واختر التطبيقات المراد قفلها عند دخول وقت الصلاة.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                                )
                            }
                            Text(
                                text = "إعداد",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            // Today's Prayer Schedule Header
            item {
                SectionHeader(
                    title = "صلوات اليوم",
                    subtitle = if (snapshot.todayDay != null) {
                        "أتممت ${snapshot.completedTodayCount} من ٥ صلوات اليوم"
                    } else {
                        "فعّل مواقيت الشهر لعرض جدول اليوم"
                    }
                )
            }

            if (snapshot.scheduleItems.isNotEmpty()) {
                items(snapshot.scheduleItems, key = { it.type.key }) { item ->
                    PrayerTimelineRow(item = item)
                }
            } else {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        shape = MaterialTheme.shapes.large
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CloudSync,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(40.dp)
                            )
                            Text(
                                text = "لم يتم تحميل مواقيت هذا الشهر بعد",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "اتصل بالإنترنت مرة واحدة الآن لتفعيل جميع مواقيت الشهر والعمل بعدها دون إنترنت.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Button(
                                onClick = onOpenActivationSheet,
                                modifier = Modifier
                                    .padding(top = 6.dp)
                                    .height(48.dp)
                                    .testTag("home_empty_activate_button"),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text("تفعيل الشهر الآن")
                            }
                        }
                    }
                }
            }

            // Weekly Consistency & Streak Card
            item {
                WeeklyStreakCard(
                    streakDays = snapshot.streakDays,
                    weekData = snapshot.weekCompletionMap,
                    guardedAppsCount = guardedAppsCount
                )
            }

            // Instant Test Preview Button
            item {
                OutlinedButton(
                    onClick = onPreviewQuizLock,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("preview_lock_button"),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shield,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("معاينة شاشة القفل والأسئلة الشرعية")
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun DawnHeroCard(
    snapshot: HomeSnapshot,
    isActivated: Boolean,
    onActivateClick: () -> Unit
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_dawn_sanctuary)
    } else null

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9.2f),
        shape = MaterialTheme.shapes.extraLarge,
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AsyncImage(
                model = R.drawable.img_dawn_sanctuary,
                contentDescription = "مشهد فجر هادئ",
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            // Soft dark emerald gradient scrim on the right side (RTL start) for crisp contrast
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color(0xFF0F3D29).copy(alpha = 0.48f),
                                Color(0xFF0A2F20).copy(alpha = 0.88f)
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.Start
            ) {
                Surface(
                    color = Color.White.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(50.dp)
                ) {
                    Text(
                        text = if (isActivated && snapshot.nextPrayerName.isNotEmpty()) {
                            "الصلاة القادمة: ${snapshot.nextPrayerName}"
                        } else {
                            "بانتظار التفعيل الشهري"
                        },
                        color = GoldBright,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = if (isActivated) snapshot.countdownText else "ميقاتك يبدأ هنا",
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontSize = if (isActivated) 32.sp else 24.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = Color.White
                    )
                    Text(
                        text = if (isActivated) {
                            "الوقت المتبقي على الأذان • أتممت ${snapshot.completedTodayCount}/5"
                        } else {
                            "اتصل مرة واحدة شهرياً لتحميل جدول الصلوات"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.86f)
                    )
                }

                if (!isActivated) {
                    Button(
                        onClick = onActivateClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GoldBright,
                            contentColor = EmeraldDeep
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.height(40.dp)
                    ) {
                        Text("تفعيل الآن", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    }
                } else {
                    LinearProgressIndicator(
                        progress = { (snapshot.completedTodayCount / 5f).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth(0.55f)
                            .height(6.dp)
                            .clip(RoundedCornerShape(50.dp)),
                        color = GoldBright,
                        trackColor = Color.White.copy(alpha = 0.25f)
                    )
                }
            }
        }
    }
}

@Composable
private fun MonthlyActivationCard(
    status: MonthlyActivationStatus,
    onSyncClick: () -> Unit
) {
    val active = status.isActivatedForCurrentMonth
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onSyncClick)
            .testTag("monthly_status_card"),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            width = 1.dp,
            color = if (active) SuccessEmerald.copy(alpha = 0.35f) else WarningAmber.copy(alpha = 0.55f)
        ),
        shape = MaterialTheme.shapes.medium
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(
                        if (active) SuccessEmerald.copy(alpha = 0.14f)
                        else WarningAmber.copy(alpha = 0.16f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (active) Icons.Rounded.CloudDone else Icons.Rounded.CloudSync,
                    contentDescription = null,
                    tint = if (active) SuccessEmerald else WarningAmber,
                    modifier = Modifier.size(22.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (active) "الشهر مفعّل ويعمل دون إنترنت" else "يلزم التفعيل الشهري",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = if (active) {
                        "محفوظ ${status.daysCached} يوماً • متبقي ${status.daysRemainingInMonth} يوم قبل التحديث القادم"
                    } else {
                        "اتصل بالإنترنت مرة واحدة فقط لهذا الشهر لتحميل مواقيت الصلاة"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = if (active) "تحديث" else "تفعيل",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun PrayerTimelineRow(item: PrayerScheduleItem) {
    val bgColor = when {
        item.isCompleted -> MaterialTheme.colorScheme.surface
        item.isNext -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
        item.isCurrent -> GoldAccent.copy(alpha = 0.14f)
        else -> MaterialTheme.colorScheme.surface
    }
    val borderColor = when {
        item.isCompleted -> SuccessEmerald.copy(alpha = 0.4f)
        item.isNext -> MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
        item.isCurrent -> GoldAccent.copy(alpha = 0.65f)
        else -> MaterialTheme.colorScheme.outlineVariant
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        border = BorderStroke(1.dp, borderColor),
        shape = MaterialTheme.shapes.medium
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(
                        if (item.isCompleted) SuccessEmerald.copy(alpha = 0.14f)
                        else MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = prayerIcon(item.type),
                    contentDescription = item.type.arabicName,
                    tint = if (item.isCompleted) SuccessEmerald else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = item.type.arabicName,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (item.isNext) {
                        Surface(
                            color = MaterialTheme.colorScheme.primary,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = "القادمة",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    } else if (item.isCurrent && !item.isCompleted) {
                        Surface(
                            color = GoldAccent,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = "الوقت الحالي",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Text(
                    text = item.type.shortHint,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = item.displayTime12h,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = if (item.isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.LockOpen,
                        contentDescription = null,
                        tint = if (item.isCompleted) SuccessEmerald else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = if (item.isCompleted) "تمّت الصلاة" else "${item.type.rakatCount} ركعات",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (item.isCompleted) SuccessEmerald else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun WeeklyStreakCard(
    streakDays: Int,
    weekData: List<Pair<String, Int>>,
    guardedAppsCount: Int
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shape = MaterialTheme.shapes.large
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "التزامك الأسبوعي",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "$guardedAppsCount تطبيقاً محمياً بانتظار صلاتك",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StatusPill(
                    label = "$streakDays أيام متتالية",
                    icon = Icons.Rounded.LocalFireDepartment,
                    containerColor = GoldAccent.copy(alpha = 0.16f),
                    contentColor = MaterialTheme.colorScheme.onSurface
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                weekData.forEach { (dayLabel, count) ->
                    val fraction = (count / 5f).coerceIn(0.12f, 1f)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(22.dp)
                                .height(54.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant),
                            contentAlignment = Alignment.BottomCenter
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height((54 * fraction).dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (count == 5) SuccessEmerald
                                        else if (count > 0) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.outlineVariant
                                    )
                            )
                        }
                        Text(
                            text = dayLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
