package com.learntelugu.features.splash

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.learntelugu.core.designsystem.image.AppImages
import com.learntelugu.core.designsystem.theme.AppTheme
import com.learntelugu.core.ui.effect.StatusBarIconsFor

private val WizardSize = 190.dp

@Composable
fun SplashScreen(modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    // Dark theme's primary is a pale blue, so use the deep brand blue there instead.
    val dark = AppTheme.colors.isDark
    val background = if (dark) colors.primaryContainer else colors.primary
    val titleColor = if (dark) colors.onPrimaryContainer else colors.onPrimary
    val subtitleColor = if (dark) colors.primary else colors.primaryContainer
    StatusBarIconsFor(background)
    // The wizard sits exactly in the center at the same size as Android's system splash icon
    // (androidApp res/drawable/splash_wizard.xml), so it stays still at hand-off and only the text appears.
    BoxWithConstraints(modifier.fillMaxSize().background(background)) {
        Image(
            painter = AppImages.WizardHappy,
            contentDescription = null,
            modifier = Modifier.align(Alignment.Center).size(WizardSize),
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = maxHeight / 2 + WizardSize / 2 + AppTheme.spacing.md)
                .padding(horizontal = AppTheme.spacing.xl),
            verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.md),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "తెలుగు",
                style = AppTheme.script.telugu.copy(fontSize = 48.sp, lineHeight = 72.sp),
                color = titleColor,
                textAlign = TextAlign.Center,
            )
            Text(
                text = "Learn Telugu",
                style = MaterialTheme.typography.titleLarge,
                color = subtitleColor,
                textAlign = TextAlign.Center,
            )
            Text(
                text = "10 minutes a day with your AI tutor",
                style = MaterialTheme.typography.bodyMedium,
                color = subtitleColor,
                textAlign = TextAlign.Center,
            )
        }
    }
}
