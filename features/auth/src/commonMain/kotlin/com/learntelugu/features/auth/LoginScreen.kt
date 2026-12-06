package com.learntelugu.features.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.learntelugu.core.designsystem.component.SecondaryButton
import com.learntelugu.core.designsystem.image.AppImages
import com.learntelugu.core.designsystem.theme.AppTheme

@Composable
fun LoginScreen(
    state: LoginUiState,
    onContinueWithGoogle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(AppTheme.spacing.xl),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Image(AppImages.WizardHappy, contentDescription = null, modifier = Modifier.size(170.dp))
            Text("Welcome", style = typography.headlineLarge, textAlign = TextAlign.Center)
            Text(
                text = "वापसी पर स्वागत है",
                style = AppTheme.script.hindi.copy(fontSize = 16.sp, lineHeight = 24.sp),
                color = colors.primary,
                textAlign = TextAlign.Center,
            )
            Text(
                text = "Sign in to save your streak, scores and progress on every device.",
                style = typography.bodyMedium,
                color = colors.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.md),
        ) {
            state.error?.let {
                Text(it, style = typography.bodySmall, color = colors.error, textAlign = TextAlign.Center)
            }
            SecondaryButton(
                text = if (state.loading) "Signing in…" else "Continue with Google",
                onClick = onContinueWithGoogle,
                enabled = !state.loading,
            )
            Text(
                text = "New here? Your account is created automatically.",
                style = typography.bodySmall,
                color = colors.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Text(
                text = "By continuing, you agree to the Terms and Privacy Policy.",
                style = typography.bodySmall.copy(fontSize = 12.sp, lineHeight = 17.sp),
                color = colors.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}
