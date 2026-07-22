package com.example.quizapp.ui.state

import com.example.quizapp.data.Question

const val STREAK_THRESHOLD = 3

sealed class QuizUiState {

    data object Loading : QuizUiState()
    data class Error(val message: String) : QuizUiState()
    data class Active(
        val question: Question,
        val questionNumber: Int,
        val totalQuestions: Int,
        val selectedIndex: Int?,
        val answerRevealed: Boolean,
        val correctCount: Int,
        val skippedCount: Int,
        val currentStreak: Int,
        val longestStreak: Int,
    ) : QuizUiState() {
        val isStreakActive: Boolean get() = currentStreak >= STREAK_THRESHOLD
        val progress: Float get() = questionNumber.toFloat() / totalQuestions
    }

    data class Result(
        val correctCount: Int,
        val totalQuestions: Int,
        val skippedCount: Int,
        val longestStreak: Int,
    ) : QuizUiState()
}