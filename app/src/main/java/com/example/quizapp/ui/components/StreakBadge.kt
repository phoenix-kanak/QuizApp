package com.example.quizapp.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.example.quizapp.R
import com.example.quizapp.ui.theme.app.AppTheme

@Composable
fun StreakBadge(
    currentStreak: Int,
    isActive: Boolean,
    modifier: Modifier = Modifier,
) {
    val dimens = AppTheme.dimens
    val colors = AppTheme.colors
    AnimatedVisibility(
        visible = isActive,
        enter = scaleIn() + fadeIn(),
        exit = scaleOut() + fadeOut(),
        modifier = modifier,
    ) {
        val transition = rememberInfiniteTransition()
        val scale by transition.animateFloat(
            initialValue = 1f,
            targetValue = 1.12f,
            animationSpec = infiniteRepeatable(tween(600), RepeatMode.Reverse),
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimens.small),
            modifier = Modifier
                .scale(scale)
                .background(
                    color = colors.streakBackground.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(50),
                )
                .padding(horizontal = dimens.mediumLarge, vertical = dimens.smallMedium)
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_fire),
                contentDescription = null,
                tint = colors.streakForeground,
                modifier = Modifier.size(dimens.large),
            )
            Text(
                text = "$currentStreak streak",
                style = AppTheme.typography.labelLarge,
                color = colors.streakForeground,
            )
        }
    }
}
