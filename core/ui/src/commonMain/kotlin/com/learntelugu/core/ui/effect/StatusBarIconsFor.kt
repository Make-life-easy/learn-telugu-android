package com.learntelugu.core.ui.effect

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/** While in composition, picks light or dark status bar icons so they stay readable on [background]. */
@Composable
expect fun StatusBarIconsFor(background: Color)
