package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocationCity
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PhoneEnabled
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.MiqatSettings
import com.example.domain.CALCULATION_METHODS
import com.example.domain.MonthlyActivationStatus
import com.example.domain.POST_PRAYER_ADHKAR
import com.example.domain.ThemeMode
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.SuccessEmerald

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    settings: MiqatSettings,
    activationStatus: MonthlyActivationStatus,
    onOpenActivationSheet: () -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onPreviewQuizLock: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    var tasbihIndex by remember { mutableIntStateOf(0) }
    var tasbihCount by remember { mutableIntStateOf(0) }
    val currentDhikr = POST_PRAYER_ADHKAR[tasbihIndex]
    val methodName = CALCULATION_METHODS.firstOrNull { it.id == settings.calculationMethod }?.arabicName
        ?: "أم القرى — مكة المكرمة"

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
                        text = "الإعدادات والأذكار",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "خصّص مدينتك وطريقة الحساب والمظهر",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Location & Calculation Summary
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenActivationSheet),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    shape = MaterialTheme.shapes.large
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocationCity,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "المدينة وطريقة الحساب",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = "${activationStatus.cityArabicLabel} • $methodName",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = "تغيير",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Text(
                            text = if (activationStatus.isActivatedForCurrentMonth) {
                                "الحالة: مفعّل لشهر ${activationStatus.currentYearMonth} ويعمل دون إنترنت"
                            } else {
                                "الحالة: يلزم الاتصال بالإنترنت مرة واحدة لتفعيل هذا الشهر"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = if (activationStatus.isActivatedForCurrentMonth) SuccessEmerald else GoldAccent
                        )
                    }
                }
            }

            // Theme selector
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    shape = MaterialTheme.shapes.large
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = if (settings.themeMode == ThemeMode.DARK) Icons.Rounded.DarkMode else Icons.Rounded.Palette,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text("المظهر", style = MaterialTheme.typography.titleMedium)
                        }
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ThemeMode.entries.forEach { mode ->
                                FilterChip(
                                    selected = settings.themeMode == mode,
                                    onClick = { onThemeModeChange(mode) },
                                    label = { Text(mode.arabicLabel) }
                                )
                            }
                        }
                    }
                }
            }

            // Interactive Post-Prayer Tasbih Card
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tasbih_card"),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
                    shape = MaterialTheme.shapes.large
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = GoldAccent)
                            Text("المسبحة وأذكار ما بعد الصلاة", style = MaterialTheme.typography.titleMedium)
                        }

                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            POST_PRAYER_ADHKAR.forEachIndexed { idx, item ->
                                FilterChip(
                                    selected = idx == tasbihIndex,
                                    onClick = {
                                        tasbihIndex = idx
                                        tasbihCount = 0
                                    },
                                    label = { Text(item.text, maxLines = 1) }
                                )
                            }
                        }

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    if (tasbihCount + 1 >= currentDhikr.targetCount) {
                                        tasbihCount = 0
                                        tasbihIndex = (tasbihIndex + 1) % POST_PRAYER_ADHKAR.size
                                    } else {
                                        tasbihCount++
                                    }
                                }
                                .testTag("tasbih_tap_button"),
                            shape = MaterialTheme.shapes.large,
                            color = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 22.dp, horizontal = 16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = currentDhikr.text,
                                    style = MaterialTheme.typography.headlineSmall.copy(fontFamily = AmiriFontFamily)
                                )
                                Text(
                                    text = "$tasbihCount / ${currentDhikr.targetCount}",
                                    style = MaterialTheme.typography.headlineLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "اضغط للتسبيح",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                                )
                            }
                        }

                        Text(
                            text = currentDhikr.benefit,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Practice quiz launcher
            item {
                Button(
                    onClick = onPreviewQuizLock,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("settings_practice_quiz_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.Quiz, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("اختبار سريع للأسئلة الشرعية وقفل الصلاة")
                }
            }

            // Privacy & Safety Info Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    shape = MaterialTheme.shapes.large
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text("حول الخصوصية والأمان", style = MaterialTheme.typography.titleMedium)
                        }
                        Text(
                            text = "• جميع مواقيت الصلاة وسجل صلواتك محفوظ محلياً على جهازك دون الحاجة لإنشاء حساب.\n• يتصل التطبيق بالإنترنت مرة واحدة في الشهر فقط لجلب مواقيت الصلاة من خدمة Aladhan.\n• يتم دائماً استثناء تطبيق الهاتف وجهات الاتصال والطوارئ والإعدادات من القفل.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PhoneEnabled,
                                contentDescription = null,
                                tint = SuccessEmerald,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "مكالمات الطوارئ متاحة دائماً حتى أثناء القفل",
                                style = MaterialTheme.typography.labelMedium,
                                color = SuccessEmerald
                            )
                        }
                    }
                }
            }
        }
    }
}
