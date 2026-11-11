package com.learntelugu.core.designsystem.image

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.Painter
import com.learntelugu.core.designsystem.resources.Res
import com.learntelugu.core.designsystem.resources.wizard_happy
import org.jetbrains.compose.resources.painterResource

/** Bundled illustrations. Draw with `Image(AppImages.WizardHappy, ...)`. */
object AppImages {
    val WizardHappy: Painter
        @Composable get() = painterResource(Res.drawable.wizard_happy)
}
