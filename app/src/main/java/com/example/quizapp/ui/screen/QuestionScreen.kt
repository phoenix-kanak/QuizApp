package com.example.quizapp.ui.screen

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.example.quizapp.R
import com.example.quizapp.ui.components.OptionCard
import com.example.quizapp.ui.components.OptionStatus
import com.example.quizapp.ui.components.StreakBadge
import com.example.quizapp.ui.state.QuizUiState
import com.example.quizapp.ui.theme.app.AppTheme
import kotlin.math.abs

@Composable
fun QuestionScreen(
    state: QuizUiState.Active,
    onOptionSelected: (Int) -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dimens = AppTheme.dimens
    val colors = AppTheme.colors

    val quizComposition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.quiz))
    val quizProgress by animateLottieCompositionAsState(
        composition = quizComposition,
        iterations = LottieConstants.IterateForever,
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(dimens.extraLarge),
    ) {
        LottieAnimation(
            composition = quizComposition,
            progress = { quizProgress },
            modifier = Modifier
                .fillMaxWidth()
                .height(dimens.bannerHeight),
        )
        Spacer(Modifier.height(dimens.large))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Question ${state.questionNumber} of ${state.totalQuestions}",
                style = AppTheme.typography.labelLarge,
            )
            StreakBadge(
                currentStreak = state.currentStreak,
                isActive = state.isStreakActive
            )
        }
        Spacer(Modifier.height(dimens.mediumLarge))

        val animatedProgress by animateFloatAsState(state.progress, tween(400))
        LinearProgressIndicator(
            progress = { animatedProgress },
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(Modifier.height(dimens.extraLarge))

        AnimatedContent(
            targetState = state.question,
            transitionSpec = {
                (slideInHorizontally { it } + fadeIn()) togetherWith
                    (slideOutHorizontally { -it } + fadeOut())
            },
            modifier = Modifier.weight(1f),
        ) { question ->
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = question.text,
                    style = AppTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(dimens.extraLarge))
                question.options.forEachIndexed { i, option ->
                    OptionCard(
                        text = option,
                        status = statusFor(i, state),
                        enabled = !state.answerRevealed,
                        onClick = { onOptionSelected(i) },
                    )
                    Spacer(Modifier.height(dimens.mediumLarge))
                }
            }
        }

        Button(
            onClick = onSkip,
            colors = ButtonDefaults.buttonColors(
                containerColor = colors.accent,
                contentColor = Color.White,
            ),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                if (state.answerRevealed)
                    "Next"
                else "Skip")
        }
    }
}

private fun statusFor(optionIndex: Int, state: QuizUiState.Active): OptionStatus {
    if (!state.answerRevealed) return OptionStatus.IDLE
    val correctIndex = state.question.correctIndex
    return when (optionIndex) {
        correctIndex -> OptionStatus.CORRECT
        state.selectedIndex -> OptionStatus.WRONG
        else -> OptionStatus.DISABLED
    }
}
