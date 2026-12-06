package com.learntelugu.features.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.learntelugu.core.datastore.settings.LanguageMode
import com.learntelugu.core.datastore.settings.ReminderTime
import com.learntelugu.core.datastore.settings.TeluguLevel
import com.learntelugu.core.datastore.settings.VoiceSpeed
import com.learntelugu.core.designsystem.component.SecondaryButton
import com.learntelugu.core.designsystem.component.TimePickerDialog
import com.learntelugu.core.designsystem.icon.AppIcons
import com.learntelugu.core.designsystem.theme.AppTheme

private enum class Editing { Language, Level, VoiceSpeed, Reminder }

/**
 * Account, progress badges and settings. Badges come from `GET /v1/progress` and are hidden until it loads.
 */
@Composable
fun ProfileScreen(
    state: ProfileUiState,
    remindersOn: Boolean,
    onLanguageSelect: (LanguageMode) -> Unit,
    onLevelSelect: (TeluguLevel) -> Unit,
    onReminderChange: (ReminderTime) -> Unit,
    onVoiceSpeedSelect: (VoiceSpeed) -> Unit,
    onRemindersToggle: (Boolean) -> Unit,
    onSignOut: () -> Unit,
    onMessageShow: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var editing by remember { mutableStateOf<Editing?>(null) }
    var confirmSignOut by remember { mutableStateOf(false) }
    val snackbar = remember { SnackbarHostState() }
    val currentOnMessageShow by rememberUpdatedState(onMessageShow)
    LaunchedEffect(state.message) {
        state.message?.let {
            snackbar.showSnackbar(it)
            currentOnMessageShow()
        }
    }

    Box(modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(AppTheme.spacing.lg),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            AccountHeader(name = state.displayName, email = state.email)
            state.badges?.let { BadgeRow(it) }
            SettingsCard(
                state = state,
                remindersOn = remindersOn,
                onEdit = { editing = it },
                onRemindersToggle = onRemindersToggle,
            )
            SecondaryButton(text = "Sign out", onClick = { confirmSignOut = true })
        }
        SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter).padding(AppTheme.spacing.lg))
    }

    EditDialogs(
        editing = editing,
        state = state,
        onDismiss = { editing = null },
        onLanguageSelect = onLanguageSelect,
        onLevelSelect = onLevelSelect,
        onReminderChange = onReminderChange,
        onVoiceSpeedSelect = onVoiceSpeedSelect,
    )
    if (confirmSignOut) {
        AlertDialog(
            onDismissRequest = { confirmSignOut = false },
            title = { Text("Sign out?") },
            text = { Text("You'll need to sign in with Google again to keep learning.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmSignOut = false
                        onSignOut()
                    },
                ) { Text("Sign out") }
            },
            dismissButton = { TextButton(onClick = { confirmSignOut = false }) { Text("Cancel") } },
        )
    }
}

/** "Level N", "Day N", and the streak chip only once there is a streak. */
@Composable
private fun BadgeRow(badges: Badges) {
    val colors = MaterialTheme.colorScheme
    Row(horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.sm)) {
        Badge("Level ${badges.level}", colors.primaryContainer, colors.primary)
        Badge("Day ${badges.day}", colors.primaryContainer, colors.primary)
        if (badges.streak > 0) {
            Badge("${badges.streak} day streak", colors.secondaryContainer, AppTheme.colors.streak)
        }
    }
}

@Composable
private fun Badge(text: String, container: Color, content: Color) {
    Text(
        text = text,
        modifier = Modifier.background(container, RoundedCornerShape(14.dp)).padding(horizontal = 12.dp, vertical = 6.dp),
        style = MaterialTheme.typography.labelMedium,
        color = content,
    )
}

@Composable
private fun AccountHeader(name: String, email: String) {
    val colors = MaterialTheme.colorScheme
    Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier.size(64.dp).background(colors.primaryContainer, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(AppIcons.Person, contentDescription = null, tint = colors.primary, modifier = Modifier.size(34.dp))
        }
        Column {
            Text(
                text = name.ifEmpty { email.ifEmpty { "…" } },
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
            if (name.isNotEmpty() && email.isNotEmpty()) {
                Text(email, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun SettingsCard(
    state: ProfileUiState,
    remindersOn: Boolean,
    onEdit: (Editing) -> Unit,
    onRemindersToggle: (Boolean) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.surface, shape)
            .border(1.dp, colors.outline, shape)
            .padding(horizontal = AppTheme.spacing.lg, vertical = AppTheme.spacing.xs),
    ) {
        SettingRow("Explain in", state.settings.languageMode.label) { onEdit(Editing.Language) }
        HorizontalDivider(color = colors.outline)
        SettingRow("Daily reminder", state.settings.reminderTime.label()) { onEdit(Editing.Reminder) }
        HorizontalDivider(color = colors.outline)
        SettingRow("Voice speed", state.voiceSpeed.label) { onEdit(Editing.VoiceSpeed) }
        HorizontalDivider(color = colors.outline)
        SettingRow("Telugu level", state.settings.teluguLevel.shortLabel) { onEdit(Editing.Level) }
        HorizontalDivider(color = colors.outline)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onRemindersToggle(!remindersOn) }
                .padding(vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Push notifications", modifier = Modifier.weight(1f), style = RowLabelStyle())
            Switch(checked = remindersOn, onCheckedChange = onRemindersToggle)
        }
    }
}

@Composable
private fun SettingRow(label: String, value: String, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, modifier = Modifier.weight(1f), style = RowLabelStyle())
        Text(value, style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
        Icon(AppIcons.ChevronRight, contentDescription = null, tint = colors.onSurfaceVariant, modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun RowLabelStyle() = MaterialTheme.typography.titleSmall.copy(fontSize = 15.sp, lineHeight = 21.sp)

@Composable
private fun EditDialogs(
    editing: Editing?,
    state: ProfileUiState,
    onDismiss: () -> Unit,
    onLanguageSelect: (LanguageMode) -> Unit,
    onLevelSelect: (TeluguLevel) -> Unit,
    onReminderChange: (ReminderTime) -> Unit,
    onVoiceSpeedSelect: (VoiceSpeed) -> Unit,
) {
    when (editing) {
        Editing.Language -> OptionSheet(
            title = "Explain in",
            options = LanguageMode.entries,
            selected = state.settings.languageMode,
            label = { it.label },
            onSelect = onLanguageSelect,
            onDismiss = onDismiss,
        )
        Editing.Level -> OptionSheet(
            title = "Your Telugu level",
            options = TeluguLevel.entries,
            selected = state.settings.teluguLevel,
            label = { it.longLabel },
            onSelect = onLevelSelect,
            onDismiss = onDismiss,
        )
        Editing.VoiceSpeed -> OptionSheet(
            title = "Voice speed",
            options = VoiceSpeed.entries,
            selected = state.voiceSpeed,
            label = { it.label },
            onSelect = onVoiceSpeedSelect,
            onDismiss = onDismiss,
        )
        Editing.Reminder -> TimePickerDialog(
            initialHour = state.settings.reminderTime.hour,
            initialMinute = state.settings.reminderTime.minute,
            onConfirm = { hour, minute ->
                onReminderChange(ReminderTime(hour, minute))
                onDismiss()
            },
            onDismiss = onDismiss,
        )
        null -> Unit
    }
}

private val LanguageMode.label: String
    get() = when (this) {
        LanguageMode.Hindi -> "Hindi"
        LanguageMode.English -> "English"
        LanguageMode.Mixed -> "Hindi + English"
    }

private val TeluguLevel.shortLabel: String
    get() = when (this) {
        TeluguLevel.Zero -> "Beginner"
        TeluguLevel.Some -> "Know a little"
    }

private val TeluguLevel.longLabel: String
    get() = when (this) {
        TeluguLevel.Zero -> "Zero, I am a beginner"
        TeluguLevel.Some -> "I know a little"
    }

private val VoiceSpeed.label: String
    get() = when (this) {
        VoiceSpeed.Slow -> "Slow"
        VoiceSpeed.Normal -> "Normal"
        VoiceSpeed.Fast -> "Fast"
    }
