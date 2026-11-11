package com.learntelugu.core.designsystem.icon

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.Painter
import com.learntelugu.core.designsystem.resources.Res
import com.learntelugu.core.designsystem.resources.ic_check
import com.learntelugu.core.designsystem.resources.ic_timer
import org.jetbrains.compose.resources.painterResource

/** App icons. Draw with `Icon(AppIcons.Check, ...)` so the tint follows the theme. */
object AppIcons {
    val Check: Painter
        @Composable get() = painterResource(Res.drawable.ic_check)

    val Timer: Painter
        @Composable get() = painterResource(Res.drawable.ic_timer)
}
