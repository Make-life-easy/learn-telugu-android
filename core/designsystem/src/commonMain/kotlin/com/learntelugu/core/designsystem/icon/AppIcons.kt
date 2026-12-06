package com.learntelugu.core.designsystem.icon

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.Painter
import com.learntelugu.core.designsystem.resources.Res
import com.learntelugu.core.designsystem.resources.ic_check
import com.learntelugu.core.designsystem.resources.ic_chevron_right
import com.learntelugu.core.designsystem.resources.ic_home
import com.learntelugu.core.designsystem.resources.ic_person
import com.learntelugu.core.designsystem.resources.ic_progress
import com.learntelugu.core.designsystem.resources.ic_timer
import com.learntelugu.core.designsystem.resources.ic_tutor
import org.jetbrains.compose.resources.painterResource

/** App icons. Draw with `Icon(AppIcons.Check, ...)` so the tint follows the theme. */
object AppIcons {
    val Check: Painter
        @Composable get() = painterResource(Res.drawable.ic_check)

    val Timer: Painter
        @Composable get() = painterResource(Res.drawable.ic_timer)

    val ChevronRight: Painter
        @Composable get() = painterResource(Res.drawable.ic_chevron_right)

    val Person: Painter
        @Composable get() = painterResource(Res.drawable.ic_person)

    // Bottom navigation tabs
    val Home: Painter
        @Composable get() = painterResource(Res.drawable.ic_home)

    val Progress: Painter
        @Composable get() = painterResource(Res.drawable.ic_progress)

    val Tutor: Painter
        @Composable get() = painterResource(Res.drawable.ic_tutor)
}
