package com.learntelugu.features.progress

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.learntelugu.core.designsystem.component.ErrorView
import com.learntelugu.core.designsystem.component.LoadingView
import com.learntelugu.core.designsystem.theme.AppTheme
import com.learntelugu.core.progress.Progress
import com.learntelugu.core.progress.RevisionWord
import com.learntelugu.core.ui.state.UiState
import com.learntelugu.core.ui.state.userMessage
import kotlinx.datetime.LocalDate

private val WeekdayLetters = listOf("M", "T", "W", "T", "F", "S", "S")
private val DaySize = 36.dp

@Composable
fun ProgressScreen(
    state: UiState<Progress>,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        when (state) {
            UiState.Loading -> LoadingView()
            is UiState.Error -> ErrorView(message = state.error.userMessage(), onRetry = onRetry)
            is UiState.Success -> ProgressContent(state.data)
        }
    }
}

@Composable
private fun ProgressContent(progress: Progress) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .verticalScroll(rememberScrollState())
            .padding(AppTheme.spacing.lg),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text("Your progress", style = MaterialTheme.typography.headlineMedium.copy(fontSize = 26.sp, lineHeight = 36.sp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            val primary = MaterialTheme.colorScheme.primary
            StatCard(progress.wordsLearned.toString(), "words", primary, Modifier.weight(1f))
            StatCard(progress.averageScore?.let { "$it%" } ?: "–", "avg score", primary, Modifier.weight(1f))
            StatCard(progress.streak.toString(), "day streak", AppTheme.colors.streak, Modifier.weight(1f))
        }
        if (progress.isEmpty) {
            Text(
                text = "Finish your first lesson to start tracking progress.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Card { MonthCalendar(progress) }
        Card { WordsToRevise(progress.wordsToRevise) }
    }
}

@Composable
private fun StatCard(value: String, label: String, valueColor: Color, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(18.dp)
    Column(
        modifier = modifier.background(colors.surface, shape).border(1.dp, colors.outline, shape).padding(14.dp),
    ) {
        Text(value, style = MaterialTheme.typography.headlineMedium, color = valueColor)
        Text(label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Normal, color = colors.onSurfaceVariant)
    }
}

@Composable
private fun Card(content: @Composable ColumnScope.() -> Unit) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier = Modifier.fillMaxWidth().background(colors.surface, shape).border(1.dp, colors.outline, shape).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.sm),
        content = content,
    )
}

@Composable
private fun ColumnScope.MonthCalendar(progress: Progress) {
    Text(monthTitle(progress.month), style = MaterialTheme.typography.titleMedium)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        WeekdayLetters.forEach { DayCell(text = it, textColor = MaterialTheme.colorScheme.onSurfaceVariant) }
    }
    calendarWeeks(progress.month).forEach { week ->
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            week.forEach { day ->
                if (day == null) Spacer(Modifier.size(DaySize)) else CalendarDay(day, progress)
            }
        }
    }
}

/** Completed: filled orange. Today (not done yet): orange ring. Past days are muted, future days normal. */
@Composable
private fun CalendarDay(day: LocalDate, progress: Progress) {
    val colors = MaterialTheme.colorScheme
    val streak = AppTheme.colors.streak
    val completed = day in progress.completedDays
    val isToday = day == progress.today
    DayCell(
        text = day.dayOfMonth.toString(),
        textColor = when {
            completed -> colors.onPrimary
            day < progress.today -> colors.onSurfaceVariant
            else -> colors.onSurface
        },
        background = if (completed) streak else Color.Transparent,
        border = if (isToday && !completed) BorderStroke(2.dp, streak) else null,
    )
}

@Composable
private fun DayCell(
    text: String,
    textColor: Color,
    background: Color = Color.Transparent,
    border: BorderStroke? = null,
) {
    val base = Modifier.size(DaySize).background(background, CircleShape)
    Box(
        modifier = if (border != null) base.border(border, CircleShape) else base,
        contentAlignment = Alignment.Center,
    ) {
        Text(text, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium, color = textColor)
    }
}

@Composable
private fun ColumnScope.WordsToRevise(words: List<RevisionWord>) {
    Text("Words to revise", style = MaterialTheme.typography.titleMedium)
    if (words.isEmpty()) {
        Text(
            text = "No words to revise yet. Words you get wrong in tests will show up here.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
    words.forEach { RevisionRow(it) }
}

@Composable
private fun RevisionRow(word: RevisionWord) {
    val colors = MaterialTheme.colorScheme
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.md),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = word.telugu,
                style = AppTheme.script.teluguSmall.copy(fontWeight = FontWeight.Medium),
                color = colors.onSurface,
            )
            Text(word.meaning, style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
        }
        Text(
            text = if (word.mistakes == 1) "1 mistake" else "${word.mistakes} mistakes",
            modifier = Modifier
                .background(AppTheme.colors.wrongContainer, RoundedCornerShape(12.dp))
                .padding(horizontal = 10.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelMedium,
            color = AppTheme.colors.wrong,
        )
    }
}
