package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.domain.PrayerTimeCalculator
import com.example.domain.PrayerType
import com.example.ui.screens.LockOverlayScreen
import com.example.ui.theme.MiqatTheme
import com.example.ui.viewmodel.LockQuizViewModel
import com.example.ui.viewmodel.LockStage

class LockOverlayActivity : ComponentActivity() {

    private val viewModel: LockQuizViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val prayerKey = intent.getStringExtra(EXTRA_PRAYER_KEY)
        val dateKey = intent.getStringExtra(EXTRA_DATE_KEY) ?: PrayerTimeCalculator.todayDateKey()
        val isPreview = intent.getBooleanExtra(EXTRA_IS_PREVIEW, false)
        val prayerType = PrayerType.fromKey(prayerKey)

        viewModel.initialize(prayerType, dateKey, isPreview)

        setContent {
            MiqatTheme(darkTheme = true) {
                val state by viewModel.uiState.collectAsStateWithLifecycle()

                LaunchedEffect(state.stage) {
                    if (state.stage == LockStage.UNLOCKED) {
                        finish()
                    }
                }

                LockOverlayScreen(
                    uiState = state,
                    onStartQuiz = { viewModel.startQuizAfterPledge() },
                    onSelectAnswer = { viewModel.selectAnswer(it) },
                    onNextQuestion = { viewModel.advanceToNextQuestion() },
                    onTapTasbih = { viewModel.incrementTasbih() },
                    onEmergencyPause = {
                        viewModel.useEmergencyPause {
                            finish()
                        }
                    },
                    onCloseUnlocked = { viewModel.finishAndClose() },
                    onExitPreview = {
                        viewModel.exitPreviewAndClear()
                    }
                )
            }
        }
    }

    companion object {
        const val EXTRA_PRAYER_KEY = "extra_prayer_key"
        const val EXTRA_DATE_KEY = "extra_date_key"
        const val EXTRA_IS_PREVIEW = "extra_is_preview"
    }
}
