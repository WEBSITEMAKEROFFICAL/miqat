package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.MiqatApplication
import com.example.data.local.QuizQuestionEntity
import com.example.domain.POST_PRAYER_ADHKAR
import com.example.domain.PrayerType
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class LockStage {
    PLEDGE,    // Confirm prayer performed + intention reminder
    QUIZ,      // Answer required Islamic/prayer questions
    ADHKAR,    // Optional post-prayer tasbih celebration before returning
    UNLOCKED   // Done!
}

data class LockQuizUiState(
    val prayerType: PrayerType = PrayerType.DHUHR,
    val dateKey: String = "",
    val isManualPreview: Boolean = false,
    val strictMode: Boolean = true,
    val emergencyPauseAvailable: Boolean = true,
    val stage: LockStage = LockStage.PLEDGE,
    val requiredCorrect: Int = 3,
    val correctCount: Int = 0,
    val totalAttempts: Int = 0,
    val currentQuestion: QuizQuestionEntity? = null,
    val selectedOptionIndex: Int? = null,
    val isAnswerCorrect: Boolean? = null,
    val isLoading: Boolean = true,
    val adhkarCounts: Map<Int, Int> = POST_PRAYER_ADHKAR.associate { it.id to 0 },
    val activeAdhkarIndex: Int = 0
)

class LockQuizViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = (application as MiqatApplication).repository
    private var deck: MutableList<QuizQuestionEntity> = mutableListOf()
    private var deckCursor = 0

    private val _uiState = MutableStateFlow(LockQuizUiState())
    val uiState: StateFlow<LockQuizUiState> = _uiState.asStateFlow()

    fun initialize(prayerType: PrayerType, dateKey: String, isManualPreview: Boolean) {
        viewModelScope.launch {
            val settings = repo.preferences.getSettings()
            val required = settings.questionsPerPrayer.coerceIn(2, 5)
            val emergencyKey = "${dateKey}_${prayerType.key}"
            val emergencyAvailable = !settings.strictMode &&
                settings.emergencyUnlockUsedForKey != emergencyKey

            val loaded = repo.loadQuizDeck(prayerType, required)
            deck = loaded.toMutableList()
            deckCursor = 0

            _uiState.value = LockQuizUiState(
                prayerType = prayerType,
                dateKey = dateKey,
                isManualPreview = isManualPreview,
                strictMode = settings.strictMode,
                emergencyPauseAvailable = emergencyAvailable,
                stage = LockStage.PLEDGE,
                requiredCorrect = required,
                currentQuestion = deck.firstOrNull(),
                isLoading = false
            )
        }
    }

    fun startQuizAfterPledge() {
        _uiState.update { it.copy(stage = LockStage.QUIZ) }
    }

    fun selectAnswer(optionIndex: Int) {
        val current = _uiState.value
        val question = current.currentQuestion ?: return
        if (current.selectedOptionIndex != null) return // Wait for next transition

        val isCorrect = optionIndex == question.correctIndex
        _uiState.update {
            it.copy(
                selectedOptionIndex = optionIndex,
                isAnswerCorrect = isCorrect,
                correctCount = if (isCorrect) it.correctCount + 1 else it.correctCount,
                totalAttempts = it.totalAttempts + 1
            )
        }
    }

    fun advanceToNextQuestion() {
        val state = _uiState.value
        if (state.selectedOptionIndex == null) return

        // If answered all required questions correctly -> unlock prayer & offer Adhkar
        if (state.isAnswerCorrect == true && state.correctCount >= state.requiredCorrect) {
            viewModelScope.launch {
                repo.recordPrayerCompletedAndUnlock(
                    prayerType = state.prayerType,
                    dateKey = state.dateKey,
                    correctCount = state.correctCount,
                    totalAttempts = state.totalAttempts,
                    isManualPreview = state.isManualPreview
                )
                _uiState.update { it.copy(stage = LockStage.ADHKAR) }
            }
            return
        }

        // If wrong, re-queue a copy near the end so the user learns genuinely
        if (state.isAnswerCorrect == false && state.currentQuestion != null) {
            deck.add(state.currentQuestion)
        }

        deckCursor++
        if (deckCursor >= deck.size) {
            deckCursor = 0
        }
        val nextQuestion = deck.getOrNull(deckCursor)

        _uiState.update {
            it.copy(
                currentQuestion = nextQuestion,
                selectedOptionIndex = null,
                isAnswerCorrect = null
            )
        }
    }

    fun incrementTasbih() {
        val state = _uiState.value
        val item = POST_PRAYER_ADHKAR.getOrNull(state.activeAdhkarIndex) ?: return
        val currentCount = state.adhkarCounts[item.id] ?: 0
        val nextCount = (currentCount + 1).coerceAtMost(item.targetCount)
        val updatedMap = state.adhkarCounts.toMutableMap().apply {
            this[item.id] = nextCount
        }
        _uiState.update { it.copy(adhkarCounts = updatedMap) }

        if (nextCount >= item.targetCount && state.activeAdhkarIndex < POST_PRAYER_ADHKAR.lastIndex) {
            viewModelScope.launch {
                delay(250L)
                _uiState.update { s ->
                    s.copy(activeAdhkarIndex = (s.activeAdhkarIndex + 1).coerceAtMost(POST_PRAYER_ADHKAR.lastIndex))
                }
            }
        }
    }

    fun finishAndClose() {
        _uiState.update { it.copy(stage = LockStage.UNLOCKED) }
    }

    fun exitPreviewAndClear() {
        viewModelScope.launch {
            val state = _uiState.value
            if (state.isManualPreview) {
                repo.preferences.setActiveLock(
                    isLocked = false,
                    prayerType = state.prayerType,
                    dateKey = state.dateKey,
                    isManualPreview = false
                )
            }
            _uiState.update { it.copy(stage = LockStage.UNLOCKED) }
        }
    }

    fun useEmergencyPause(onGranted: () -> Unit) {
        val state = _uiState.value
        viewModelScope.launch {
            repo.preferences.grantEmergencyPause("${state.dateKey}_${state.prayerType.key}")
            onGranted()
        }
    }
}
