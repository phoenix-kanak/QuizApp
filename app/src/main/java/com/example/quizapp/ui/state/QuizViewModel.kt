package com.example.quizapp.ui.state

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.quizapp.data.Question
import com.example.quizapp.data.QuizRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class QuizViewModel(
    private val handle: SavedStateHandle,
    private val repository: QuizRepository,
) : ViewModel() {

    private var questions: List<Question> = emptyList()
    private var advanceJob: Job? = null

    private val _uiState = MutableStateFlow<QuizUiState>(QuizUiState.Loading)
    val uiState: StateFlow<QuizUiState> = _uiState.asStateFlow()

    private var index: Int
        get() = handle[KEY_INDEX] ?: 0
        set(v) { handle[KEY_INDEX] = v }
    private var correct: Int
        get() = handle[KEY_CORRECT] ?: 0
        set(v) { handle[KEY_CORRECT] = v }
    private var skipped: Int
        get() = handle[KEY_SKIPPED] ?: 0
        set(v) { handle[KEY_SKIPPED] = v }
    private var streak: Int
        get() = handle[KEY_STREAK] ?: 0
        set(v) { handle[KEY_STREAK] = v }
    private var longest: Int
        get() = handle[KEY_LONGEST] ?: 0
        set(v) { handle[KEY_LONGEST] = v }
    private var selected: Int
        get() = handle[KEY_SELECTED] ?: NO_SELECTION
        set(v) { handle[KEY_SELECTED] = v }
    private var revealed: Boolean
        get() = handle[KEY_REVEALED] ?: false
        set(v) { handle[KEY_REVEALED] = v }
    private var finished: Boolean
        get() = handle[KEY_FINISHED] ?: false
        set(v) { handle[KEY_FINISHED] = v }

    init {
        load()
    }

    private fun load() {
        _uiState.value = QuizUiState.Loading
        viewModelScope.launch {
            repository.getQuestions()
                .onSuccess { loaded ->
                    questions = loaded
                    render()
                    if (revealed && !finished) scheduleAdvance()
                }
                .onFailure {
                    _uiState.value = QuizUiState.Error(it.message ?: "Failed to load questions.")
                }
        }
    }

    fun retry() = load()
    fun onOptionSelected(optionIndex: Int) {
        if (revealed || finished || questions.isEmpty()) return
        selected = optionIndex
        revealed = true
        if (optionIndex == questions[index].correctIndex) {
            correct += 1
            streak += 1
            if (streak > longest) longest = streak
        } else {
            streak = 0
        }
        render()
        scheduleAdvance()
    }

    fun onSkip() {
        if (finished || questions.isEmpty()) return
        advanceJob?.cancel()
        if (!revealed) skipped += 1
        advance()
    }

    fun onRestart() {
        advanceJob?.cancel()
        index = 0
        correct = 0
        skipped = 0
        streak = 0
        longest = 0
        selected = NO_SELECTION
        revealed = false
        finished = false
        render()
    }

    private fun scheduleAdvance() {
        advanceJob?.cancel()
        advanceJob = viewModelScope.launch {
            delay(REVEAL_DELAY_MS)
            advance()
        }
    }

    private fun advance() {
        advanceJob?.cancel()
        if (index >= questions.lastIndex) {
            finished = true
        } else {
            index += 1
        }
        selected = NO_SELECTION
        revealed = false
        render()
    }

    private fun render() {
        if (questions.isEmpty()) return
        _uiState.value = if (finished) {
            QuizUiState.Result(
                correctCount = correct,
                totalQuestions = questions.size,
                skippedCount = skipped,
                longestStreak = longest,
            )
        } else {
            QuizUiState.Active(
                question = questions[index],
                questionNumber = index + 1,
                totalQuestions = questions.size,
                selectedIndex = selected.takeIf { it >= 0 },
                answerRevealed = revealed,
                correctCount = correct,
                skippedCount = skipped,
                currentStreak = streak,
                longestStreak = longest,
            )
        }
    }

    companion object {
        const val REVEAL_DELAY_MS = 2_000L
        private const val NO_SELECTION = -1

        private const val KEY_INDEX = "index"
        private const val KEY_CORRECT = "correct"
        private const val KEY_SKIPPED = "skipped"
        private const val KEY_STREAK = "streak"
        private const val KEY_LONGEST = "longest"
        private const val KEY_SELECTED = "selected"
        private const val KEY_REVEALED = "revealed"
        private const val KEY_FINISHED = "finished"

        fun factory(repository: QuizRepository) = viewModelFactory {
            initializer { QuizViewModel(createSavedStateHandle(), repository) }
        }
    }
}
