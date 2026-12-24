package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.domain.POST_PRAYER_ADHKAR
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.GoldBright
import com.example.ui.theme.LockOverlayScrim
import com.example.ui.theme.SuccessEmerald
import com.example.ui.viewmodel.LockQuizUiState
import com.example.ui.viewmodel.LockStage

@Composable
fun LockOverlayScreen(
    uiState: LockQuizUiState,
    onStartQuiz: () -> Unit,
    onSelectAnswer: (Int) -> Unit,
    onNextQuestion: () -> Unit,
    onTapTasbih: () -> Unit,
    onEmergencyPause: () -> Unit,
    onCloseUnlocked: () -> Unit,
    onExitPreview: () -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current

    // Prevent back button bypass during an active prayer lock
    BackHandler(enabled = uiState.stage != LockStage.ADHKAR && uiState.stage != LockStage.UNLOCKED) {
        if (uiState.isManualPreview) {
            onExitPreview()
        }
    }

    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_lock_night)
    } else null

    Box(modifier = Modifier.fillMaxSize()) {
        // Atmospheric night mosque backdrop
        AsyncImage(
            model = R.drawable.img_lock_night,
            contentDescription = null,
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            LockOverlayScrim.copy(alpha = 0.72f),
                            LockOverlayScrim.copy(alpha = 0.85f),
                            LockOverlayScrim.copy(alpha = 0.92f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp)
                .widthIn(max = 560.dp)
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar with emergency dialer & preview badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = GoldBright.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(50.dp),
                    border = BorderStroke(1.dp, GoldBright.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (uiState.stage == LockStage.ADHKAR) Icons.Rounded.LockOpen else Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = GoldBright,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (uiState.isManualPreview) {
                                "معاينة القفل • ${uiState.prayerType.arabicName}"
                            } else {
                                "قفل صلاة ${uiState.prayerType.arabicName}"
                            },
                            color = GoldBright,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                if (uiState.isManualPreview) {
                    TextButton(
                        onClick = onExitPreview,
                        modifier = Modifier.testTag("close_preview_button")
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "إغلاق المعاينة", tint = Color.White.copy(alpha = 0.85f))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("خروج", color = Color.White.copy(alpha = 0.85f))
                    }
                } else {
                    TextButton(
                        onClick = {
                            val dialIntent = Intent(Intent.ACTION_DIAL).apply {
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                            runCatching { context.startActivity(dialIntent) }
                        },
                        modifier = Modifier.testTag("emergency_dial_button")
                    ) {
                        Icon(Icons.Rounded.Phone, contentDescription = "اتصال طوارئ", tint = Color.White.copy(alpha = 0.85f), modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("اتصال", color = Color.White.copy(alpha = 0.85f))
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (uiState.isLoading) {
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = GoldBright)
                }
            } else {
                AnimatedContent(
                    targetState = uiState.stage,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    modifier = Modifier.weight(1f),
                    label = "lock_stage_transition"
                ) { stage ->
                    when (stage) {
                        LockStage.PLEDGE -> PledgeStageContent(
                            uiState = uiState,
                            onStartQuiz = onStartQuiz,
                            onEmergencyPause = onEmergencyPause
                        )
                        LockStage.QUIZ -> QuizStageContent(
                            uiState = uiState,
                            onSelectAnswer = { idx ->
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelectAnswer(idx)
                            },
                            onNextQuestion = onNextQuestion
                        )
                        LockStage.ADHKAR, LockStage.UNLOCKED -> AdhkarUnlockedStage(
                            uiState = uiState,
                            onTapTasbih = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onTapTasbih()
                            },
                            onFinish = onCloseUnlocked
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PledgeStageContent(
    uiState: LockQuizUiState,
    onStartQuiz: () -> Unit,
    onEmergencyPause: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(84.dp)
                .clip(CircleShape)
                .background(GoldBright.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Lock,
                contentDescription = null,
                tint = GoldBright,
                modifier = Modifier.size(40.dp)
            )
        }

        Spacer(modifier = Modifier.height(22.dp))

        Text(
            text = "حان وقت صلاة ${uiState.prayerType.arabicName}",
            style = MaterialTheme.typography.displayMedium.copy(fontFamily = AmiriFontFamily),
            color = Color.White,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = uiState.prayerType.shortHint,
            style = MaterialTheme.typography.bodyMedium,
            color = GoldBright.copy(alpha = 0.92f),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.10f)),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
            shape = MaterialTheme.shapes.large
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "﴿ إِنَّ الصَّلَاةَ كَانَتْ عَلَى الْمُؤْمِنِينَ كِتَابًا مَوْقُوتًا ﴾",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontFamily = AmiriFontFamily,
                        lineHeight = 32.sp
                    ),
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "التطبيقات مقفلة الآن مؤقتاً لحمايتك من الانشغال. بعد أن تؤدي صلاتك بخشوع، أجب عن ${uiState.requiredCorrect} أسئلة شرعية ليتم فتح التطبيقات فوراً.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.82f),
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        Button(
            onClick = onStartQuiz,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .testTag("start_quiz_button"),
            colors = ButtonDefaults.buttonColors(
                containerColor = GoldBright,
                contentColor = EmeraldDeep
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(
                text = "نعم، أدّيتُ الصلاة — ابدأ الأسئلة",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        if (uiState.emergencyPauseAvailable && !uiState.isManualPreview) {
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedButton(
                onClick = onEmergencyPause,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("emergency_pause_button"),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Rounded.Timer, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("مهلة طارئة دقيقتين (مرة واحدة لهذه الصلاة)")
            }
        }
    }
}

@Composable
private fun QuizStageContent(
    uiState: LockQuizUiState,
    onSelectAnswer: (Int) -> Unit,
    onNextQuestion: () -> Unit
) {
    val question = uiState.currentQuestion ?: return
    val options = listOf(question.optionA, question.optionB, question.optionC, question.optionD)
    val answered = uiState.selectedOptionIndex != null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Progress header
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "أسئلة التحقق من الصلاة",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White
                )
                Text(
                    text = "${uiState.correctCount} / ${uiState.requiredCorrect} صحيحة",
                    style = MaterialTheme.typography.labelLarge,
                    color = GoldBright,
                    fontWeight = FontWeight.Bold
                )
            }
            LinearProgressIndicator(
                progress = { (uiState.correctCount.toFloat() / uiState.requiredCorrect.coerceAtLeast(1)).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(50.dp)),
                color = GoldBright,
                trackColor = Color.White.copy(alpha = 0.2f)
            )
        }

        // Question card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.12f)),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
            shape = MaterialTheme.shapes.large
        ) {
            Text(
                text = question.questionText,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontFamily = AmiriFontFamily,
                    fontSize = 23.sp,
                    lineHeight = 34.sp
                ),
                color = Color.White,
                modifier = Modifier.padding(20.dp)
            )
        }

        // 4 Option Cards
        options.forEachIndexed { idx, optText ->
            val isSelected = uiState.selectedOptionIndex == idx
            val isCorrectOption = idx == question.correctIndex

            val containerColor = when {
                !answered -> Color.White.copy(alpha = 0.08f)
                isCorrectOption -> SuccessEmerald.copy(alpha = 0.35f)
                isSelected && !isCorrectOption -> ErrorCrimson.copy(alpha = 0.35f)
                else -> Color.White.copy(alpha = 0.05f)
            }
            val borderColor = when {
                !answered -> Color.White.copy(alpha = 0.24f)
                isCorrectOption -> Color(0xFF62E09D)
                isSelected && !isCorrectOption -> Color(0xFFFF9696)
                else -> Color.White.copy(alpha = 0.12f)
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(enabled = !answered) { onSelectAnswer(idx) }
                    .testTag("quiz_option_$idx"),
                color = containerColor,
                border = BorderStroke(1.2.dp, borderColor),
                shape = RoundedCornerShape(14.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 15.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val letter = listOf("أ", "ب", "ج", "د").getOrElse(idx) { "" }
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = letter,
                            color = Color.White,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = optText,
                        color = Color.White,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.weight(1f)
                    )
                    if (answered && isCorrectOption) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "إجابة صحيحة",
                            tint = Color(0xFF62E09D),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }

        // Explanation & Next Button
        if (answered) {
            val isCorrect = uiState.isAnswerCorrect == true
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = if (isCorrect) SuccessEmerald.copy(alpha = 0.25f) else ErrorCrimson.copy(alpha = 0.25f),
                border = BorderStroke(
                    1.dp,
                    if (isCorrect) Color(0xFF62E09D).copy(alpha = 0.5f)
                    else Color(0xFFFF9696).copy(alpha = 0.5f)
                ),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = if (isCorrect) "أحسنت! إجابة صحيحة" else "إجابة غير صحيحة — تعلّم الفائدة وتابع",
                        color = if (isCorrect) Color(0xFF8FF3BD) else Color(0xFFFFC1C1),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = question.explanation,
                        color = Color.White.copy(alpha = 0.92f),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            Button(
                onClick = onNextQuestion,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("quiz_next_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = GoldBright,
                    contentColor = EmeraldDeep
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                val finishing = isCorrect && uiState.correctCount >= uiState.requiredCorrect
                Text(
                    text = if (finishing) "إتمام التحقق وفتح التطبيقات" else "السؤال التالي",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun AdhkarUnlockedStage(
    uiState: LockQuizUiState,
    onTapTasbih: () -> Unit,
    onFinish: () -> Unit
) {
    val activeItem = POST_PRAYER_ADHKAR.getOrElse(uiState.activeAdhkarIndex) { POST_PRAYER_ADHKAR.first() }
    val currentCount = uiState.adhkarCounts[activeItem.id] ?: 0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(84.dp)
                .clip(CircleShape)
                .background(SuccessEmerald.copy(alpha = 0.28f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.LockOpen,
                contentDescription = null,
                tint = Color(0xFF77F2B0),
                modifier = Modifier.size(40.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "تقبل الله طاعتك",
            style = MaterialTheme.typography.displayMedium.copy(fontFamily = AmiriFontFamily),
            color = Color.White
        )
        Text(
            text = if (uiState.isManualPreview) {
                "انتهت المعاينة بنجاح — هكذا يتم فتح تطبيقاتك بعد الصلاة والأسئلة."
            } else {
                "تم تسجيل صلاة ${uiState.prayerType.arabicName} وفتح جميع التطبيقات حتى الصلاة القادمة."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White.copy(alpha = 0.86f),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(22.dp))

        // Quick optional post-prayer Adhkar tap card
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.large)
                .clickable(onClick = onTapTasbih)
                .testTag("lock_tasbih_button"),
            color = Color.White.copy(alpha = 0.12f),
            border = BorderStroke(1.dp, GoldBright.copy(alpha = 0.45f)),
            shape = MaterialTheme.shapes.large
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = GoldBright, modifier = Modifier.size(18.dp))
                    Text("أذكار بعد الصلاة (اختياري)", color = GoldBright, style = MaterialTheme.typography.labelLarge)
                }
                Text(
                    text = activeItem.text,
                    style = MaterialTheme.typography.headlineMedium.copy(fontFamily = AmiriFontFamily),
                    color = Color.White
                )
                Text(
                    text = "$currentCount / ${activeItem.targetCount}",
                    style = MaterialTheme.typography.headlineLarge,
                    color = GoldBright,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "اضغط للذكر والتسبيح",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.72f)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = onFinish,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("finish_unlock_button"),
            colors = ButtonDefaults.buttonColors(
                containerColor = GoldBright,
                contentColor = EmeraldDeep
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(
                text = "العودة والمتابعة",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
