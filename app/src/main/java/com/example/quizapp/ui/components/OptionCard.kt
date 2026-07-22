package com.example.quizapp.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.text.font.FontWeight
import com.example.quizapp.ui.theme.app.AppTheme

enum class OptionStatus { IDLE, CORRECT, WRONG, DISABLED }
@Composable
fun OptionCard(
    text: String,
    status: OptionStatus,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val dimens = AppTheme.dimens
    val colors = AppTheme.colors
    val correctColor = colors.correct
    val wrongColor = colors.wrong
    val borderColor = colors.accent

    val targetContainer = when (status) {
        OptionStatus.CORRECT -> correctColor
        OptionStatus.WRONG -> wrongColor
        OptionStatus.IDLE -> Color.Transparent
        OptionStatus.DISABLED -> Color.Transparent
    }
    val isFilled = status == OptionStatus.CORRECT || status == OptionStatus.WRONG
    val contentColor = when {
        isFilled -> Color.White
        status == OptionStatus.DISABLED -> scheme.onSurface.copy(alpha = 0.4f)
        else -> scheme.onSurface
    }
    val border = when (status) {
        OptionStatus.DISABLED -> BorderStroke(dimens.hairline, borderColor.copy(alpha = 0.4f))
        OptionStatus.IDLE -> BorderStroke(dimens.hairline, borderColor)
        else -> null
    }
    val container by animateColorAsState(
        targetValue = targetContainer,
        animationSpec = if (isFilled) tween(0) else tween(250),
    )

    Card(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(dimens.large),
        colors = CardDefaults.cardColors(
            contentColor = contentColor,
            disabledContainerColor = container,
            disabledContentColor = contentColor,
        ),
        border = border,
        modifier = modifier
            .fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = dimens.cardPaddingHorizontal,
                    vertical = dimens.cardPaddingVertical
                ),
        ) {
            Text(
                text = text,
                style = AppTheme.typography.bodyLarge,
                fontWeight = if (isFilled) FontWeight.SemiBold else FontWeight.Normal,
                color = contentColor,
                modifier = Modifier.weight(1f),
            )
        }
    }
}
