package com.learntelugu.core.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.learntelugu.core.designsystem.resources.Res
import com.learntelugu.core.designsystem.resources.noto_sans_bold
import com.learntelugu.core.designsystem.resources.noto_sans_devanagari_medium
import com.learntelugu.core.designsystem.resources.noto_sans_devanagari_regular
import com.learntelugu.core.designsystem.resources.noto_sans_medium
import com.learntelugu.core.designsystem.resources.noto_sans_regular
import com.learntelugu.core.designsystem.resources.noto_sans_semibold
import com.learntelugu.core.designsystem.resources.noto_sans_telugu_bold
import com.learntelugu.core.designsystem.resources.noto_sans_telugu_regular
import org.jetbrains.compose.resources.Font

@Composable
internal fun notoSans() = FontFamily(
    Font(Res.font.noto_sans_regular, FontWeight.Normal),
    Font(Res.font.noto_sans_medium, FontWeight.Medium),
    Font(Res.font.noto_sans_semibold, FontWeight.SemiBold),
    Font(Res.font.noto_sans_bold, FontWeight.Bold),
)

@Composable
internal fun appTypography(): Typography {
    val noto = notoSans()
    return Typography(
        headlineLarge = TextStyle(fontFamily = noto, fontWeight = FontWeight.Bold, fontSize = 28.sp, lineHeight = 38.sp),
        headlineMedium = TextStyle(fontFamily = noto, fontWeight = FontWeight.Bold, fontSize = 24.sp, lineHeight = 34.sp),
        headlineSmall = TextStyle(fontFamily = noto, fontWeight = FontWeight.Bold, fontSize = 22.sp, lineHeight = 31.sp),
        titleLarge = TextStyle(fontFamily = noto, fontWeight = FontWeight.SemiBold, fontSize = 20.sp, lineHeight = 28.sp),
        titleMedium = TextStyle(fontFamily = noto, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 22.sp),
        titleSmall = TextStyle(fontFamily = noto, fontWeight = FontWeight.Medium, fontSize = 16.sp, lineHeight = 22.sp),
        bodyLarge = TextStyle(fontFamily = noto, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 22.sp),
        bodyMedium = TextStyle(fontFamily = noto, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 20.sp),
        bodySmall = TextStyle(fontFamily = noto, fontWeight = FontWeight.Normal, fontSize = 13.sp, lineHeight = 18.sp),
        labelLarge = TextStyle(fontFamily = noto, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 22.sp),
        labelMedium = TextStyle(fontFamily = noto, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, lineHeight = 17.sp),
        labelSmall = TextStyle(fontFamily = noto, fontWeight = FontWeight.Medium, fontSize = 11.sp, lineHeight = 16.sp),
    )
}

@Composable
internal fun appScriptTypography(): AppScriptTypography {
    val telugu = FontFamily(
        Font(Res.font.noto_sans_telugu_regular, FontWeight.Normal),
        Font(Res.font.noto_sans_telugu_bold, FontWeight.Bold),
    )
    val devanagari = FontFamily(
        Font(Res.font.noto_sans_devanagari_regular, FontWeight.Normal),
        Font(Res.font.noto_sans_devanagari_medium, FontWeight.Medium),
    )
    return AppScriptTypography(
        telugu = TextStyle(fontFamily = telugu, fontWeight = FontWeight.Bold, fontSize = 40.sp, lineHeight = 60.sp),
        teluguSmall = TextStyle(fontFamily = telugu, fontWeight = FontWeight.Bold, fontSize = 20.sp, lineHeight = 30.sp),
        hindi = TextStyle(fontFamily = devanagari, fontWeight = FontWeight.Medium, fontSize = 24.sp, lineHeight = 36.sp),
        hindiSmall = TextStyle(fontFamily = devanagari, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 21.sp),
    )
}

/** Telugu and Hindi styles for lesson content. UI text uses `MaterialTheme.typography`. */
@Immutable
data class AppScriptTypography(
    val telugu: TextStyle = TextStyle(),
    val teluguSmall: TextStyle = TextStyle(),
    val hindi: TextStyle = TextStyle(),
    val hindiSmall: TextStyle = TextStyle(),
)

val LocalScriptTypography = staticCompositionLocalOf { AppScriptTypography() }
