package com.learntelugu.features.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.learntelugu.core.datastore.settings.LanguageMode
import com.learntelugu.core.datastore.settings.LearningSettings
import com.learntelugu.core.datastore.settings.ReminderTime
import com.learntelugu.core.datastore.settings.TeluguLevel
import com.learntelugu.core.designsystem.component.PrimaryButton
import com.learntelugu.core.designsystem.component.QuizOption
import com.learntelugu.core.designsystem.component.QuizOptionState
import com.learntelugu.core.designsystem.component.SelectableChip
import com.learntelugu.core.designsystem.icon.AppIcons
import com.learntelugu.core.designsystem.theme.AppTheme

private val LanguageMode.label: String
    get() = when (this) {
        LanguageMode.Hindi -> "Hindi"
        LanguageMode.English -> "English"
        LanguageMode.Mixed -> "Hindi + English"
    }

private val TeluguLevel.label: String
    get() = when (this) {
        TeluguLevel.Zero -> "Zero, I am a beginner"
        TeluguLevel.Some -> "I know a little"
    }

@Composable
fun SetupScreen(
    settings: LearningSettings,
    onLanguageSelect: (LanguageMode) -> Unit,
    onLevelSelect: (TeluguLevel) -> Unit,
    onReminderChange: (ReminderTime) -> Unit,
    onStartLearning: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showTimePicker by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(AppTheme.spacing.xl),
    ) {
        SetupOptions(
            settings = settings,
            onLanguageSelect = onLanguageSelect,
            onLevelSelect = onLevelSelect,
            onReminderClick = { showTimePicker = true },
            modifier = Modifier.weight(1f),
        )
        Spacer(Modifier.size(AppTheme.spacing.lg))
        PrimaryButton(text = "Start learning", onClick = onStartLearning)
    }

    if (showTimePicker) {
        ReminderTimeDialog(
            initial = settings.reminderTime,
            onConfirm = {
                onReminderChange(it)
                showTimePicker = false
            },
            onDismiss = { showTimePicker = false },
        )
    }
}

@Composable
private fun SetupOptions(
    settings: LearningSettings,
    onLanguageSelect: (LanguageMode) -> Unit,
    onLevelSelect: (TeluguLevel) -> Unit,
    onReminderClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val typography = MaterialTheme.typography
    Column(
        modifier = modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.xl),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.xs)) {
            Text("Set up your learning", style = typography.headlineMedium.copy(fontSize = 26.sp, lineHeight = 36.sp))
            Text(
                text = "You can change this later in Profile.",
                style = typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Section("Explain in") {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                LanguageMode.entries.forEach { mode ->
                    SelectableChip(
                        text = mode.label,
                        selected = settings.languageMode == mode,
                        onClick = { onLanguageSelect(mode) },
                    )
                }
            }
        }
        Section("Your Telugu level") {
            TeluguLevel.entries.forEach { level ->
                QuizOption(
                    text = level.label,
                    state = if (settings.teluguLevel == level) QuizOptionState.Selected else QuizOptionState.Default,
                    onClick = { onLevelSelect(level) },
                )
            }
        }
        Section("Daily reminder") {
            ReminderRow(time = settings.reminderTime, onClick = onReminderClick)
        }
    }
}

@Composable
private fun Section(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium)
        content()
    }
}

@Composable
private fun ReminderRow(time: ReminderTime, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.outline),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.md),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(AppIcons.Timer, contentDescription = null, tint = colors.primary, modifier = Modifier.size(22.dp))
            Text(
                text = "Remind me at",
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleSmall.copy(fontSize = 15.sp, lineHeight = 21.sp),
            )
            Text(
                text = time.label(),
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp, lineHeight = 21.sp),
                color = colors.primary,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReminderTimeDialog(
    initial: ReminderTime,
    onConfirm: (ReminderTime) -> Unit,
    onDismiss: () -> Unit,
) {
    val state = rememberTimePickerState(initialHour = initial.hour, initialMinute = initial.minute, is24Hour = false)
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = { onConfirm(ReminderTime(state.hour, state.minute)) }) { Text("OK") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
        text = { TimePicker(state = state) },
    )
}
