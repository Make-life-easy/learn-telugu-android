package com.learntelugu.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.learntelugu.core.designsystem.theme.AppTheme

/** Quiz answer row. Not clickable once answered (Correct/Wrong). */
@Composable
fun QuizOption(
    text: String,
    state: QuizOptionState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val (container: Color, border: BorderStroke) = when (state) {
        QuizOptionState.Default -> colors.surface to BorderStroke(1.dp, colors.outline)
        QuizOptionState.Selected -> colors.primaryContainer to BorderStroke(2.dp, colors.primary)
        QuizOptionState.Correct -> AppTheme.colors.correctContainer to BorderStroke(2.dp, AppTheme.colors.correct)
        QuizOptionState.Wrong -> AppTheme.colors.wrongContainer to BorderStroke(2.dp, AppTheme.colors.wrong)
    }
    val answered = state == QuizOptionState.Correct || state == QuizOptionState.Wrong
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().heightIn(min = 56.dp),
        enabled = !answered,
        shape = RoundedCornerShape(16.dp),
        color = container,
        contentColor = colors.onSurface,
        border = border,
    ) {
        Box(Modifier.padding(horizontal = AppTheme.spacing.lg), contentAlignment = Alignment.CenterStart) {
            Text(text, style = MaterialTheme.typography.titleSmall)
        }
    }
}

enum class QuizOptionState { Default, Selected, Correct, Wrong }
