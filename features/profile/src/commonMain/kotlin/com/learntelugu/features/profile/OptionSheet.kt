package com.learntelugu.features.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.learntelugu.core.designsystem.component.QuizOption
import com.learntelugu.core.designsystem.component.QuizOptionState
import com.learntelugu.core.designsystem.theme.AppTheme

/** Bottom sheet with one choice per row (the same rows as Setup). Picking one saves and closes it. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun <T> OptionSheet(
    title: String,
    options: List<T>,
    selected: T,
    label: (T) -> String,
    onSelect: (T) -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier.padding(start = AppTheme.spacing.xl, end = AppTheme.spacing.xl, bottom = AppTheme.spacing.xl),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(title, style = MaterialTheme.typography.titleLarge)
            options.forEach { option ->
                QuizOption(
                    text = label(option),
                    state = if (option == selected) QuizOptionState.Selected else QuizOptionState.Default,
                    onClick = {
                        if (option != selected) onSelect(option)
                        onDismiss()
                    },
                )
            }
        }
    }
}
