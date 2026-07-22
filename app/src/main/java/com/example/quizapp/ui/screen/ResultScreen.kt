package com.example.quizapp.ui.screen

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.runtime.LaunchedEffect
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.example.quizapp.R
import com.example.quizapp.ui.state.QuizUiState
import com.example.quizapp.ui.theme.app.AppTheme
@Composable
fun ResultScreen(
    state: QuizUiState.Result,
    onRestart: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shown = remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { shown.value = true }
    val scale by animateFloatAsState(
        targetValue = if (shown.value) 1f else 0.6f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "result-pop",
    )

    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.blast_anim))
    val blastProgress by animateLottieCompositionAsState(composition = composition, iterations = 1)

    val dimens = AppTheme.dimens

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(dimens.extraLarge),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text("🎉", style = AppTheme.typography.displayMedium, modifier = Modifier.scale(scale))
            Spacer(Modifier.height(dimens.medium))
            Text("Quiz complete!", style = AppTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(dimens.small))
            Text(
                text = "${percent(state)}% correct",
                style = AppTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.height(dimens.xxLarge))

            ScoreRow("Correct", "${state.correctCount} / ${state.totalQuestions}")
            Spacer(Modifier.height(dimens.mediumLarge))
            ScoreRow("Skipped", "${state.skippedCount}")
            Spacer(Modifier.height(dimens.mediumLarge))
            ScoreRow("Longest streak", "${state.longestStreak}", leadingIcon = R.drawable.ic_fire)

            Spacer(Modifier.height(dimens.xxxLarge))
            Button(
                onClick = onRestart,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Restart Quiz")
            }
        }

        LottieAnimation(
            composition = composition,
            progress = { blastProgress },
            modifier = Modifier.fillMaxSize(),
        )
    }
}

@Composable
private fun ScoreRow(label: String, value: String, @DrawableRes leadingIcon: Int? = null) {
    val dimens = AppTheme.dimens
    val colors = AppTheme.colors
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = dimens.cardPaddingHorizontal, vertical = dimens.large),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(label, style = AppTheme.typography.bodyLarge)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(dimens.small),
            ) {
                if (leadingIcon != null) {
                    Icon(
                        painter = painterResource(leadingIcon),
                        contentDescription = null,
                        tint = colors.streakForeground,
                        modifier = Modifier.size(dimens.large),
                    )
                }
                Text(
                    text = value,
                    style = AppTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

private fun percent(state: QuizUiState.Result): Int =
    if (state.totalQuestions == 0) 0 else state.correctCount * 100 / state.totalQuestions
