package com.example.quizapp.ui.screen

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.quizapp.ui.state.QuizUiState
import com.example.quizapp.ui.state.QuizViewModel
import com.example.quizapp.ui.theme.app.AppTheme

@Composable
fun QuizApp(viewModel: QuizViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        AnimatedContent(
            targetState = state,
            modifier = Modifier.padding(innerPadding),
        ) { current ->
            when (current) {
                is QuizUiState.Loading -> LoadingScreen()
                is QuizUiState.Error -> ErrorScreen(current.message, onRetry = viewModel::retry)
                is QuizUiState.Active -> QuestionScreen(
                    state = current,
                    onOptionSelected = viewModel::onOptionSelected,
                    onSkip = viewModel::onSkip,
                )
                is QuizUiState.Result -> ResultScreen(
                    state = current,
                    onRestart = viewModel::onRestart,
                )
            }
        }
    }
}

@Composable
private fun LoadingScreen() {
    val dimens = AppTheme.dimens
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        CircularProgressIndicator()
        Spacer(Modifier.height(dimens.large))
        Text(
            text = "Preparing your quiz…",
            style = AppTheme.typography.bodyMedium
        )
    }
}

@Composable
private fun ErrorScreen(message: String, onRetry: () -> Unit) {
    val dimens = AppTheme.dimens
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(dimens.extraLarge),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(text = "Something went wrong",
            style = AppTheme.typography.headlineSmall
        )
        Spacer(modifier = Modifier.height(dimens.medium))
        Text(
            text = message,
            style = AppTheme.typography.bodyMedium
        )
        Spacer(modifier = Modifier.height(dimens.extraLarge))
        Button(onClick = onRetry) {
            Text(text = "Retry")
        }
    }
}
