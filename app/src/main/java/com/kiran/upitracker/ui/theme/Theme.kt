package com.kiran.upitracker.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import android.provider.Settings
import com.kiran.upitracker.R
import com.kiran.upitracker.domain.model.ThemeMode

val InterFontFamily = FontFamily(
    Font(R.font.inter_light, FontWeight.Light),
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_medium, FontWeight.Medium),
    Font(R.font.inter_semibold, FontWeight.SemiBold),
)

@Immutable
data class UpiTypography(
    val display: TextStyle = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Light,
        fontSize = 56.sp,
        lineHeight = 60.sp,
        letterSpacing = (-0.02).em,
        fontFeatureSettings = "tnum",
    ),
    val title: TextStyle = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 28.sp,
        lineHeight = 34.sp,
        fontFeatureSettings = "tnum",
    ),
    val headline: TextStyle = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
    ),
    val body: TextStyle = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 22.sp,
    ),
    val callout: TextStyle = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    val caption: TextStyle = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
    ),
)

val LocalUpiTypography = staticCompositionLocalOf { UpiTypography() }
val LocalReduceTransparency = staticCompositionLocalOf { false }
val LocalReduceAnimations = staticCompositionLocalOf { false }

object UpiTheme {
    val colors: UpiColors
        @Composable
        @ReadOnlyComposable
        get() = LocalUpiColors.current

    val typography: UpiTypography
        @Composable
        @ReadOnlyComposable
        get() = LocalUpiTypography.current
}

@Composable
fun UpiTrackerTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    reduceTransparency: Boolean = false,
    content: @Composable () -> Unit,
) {
    val isDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }
    val colors = if (isDark) DarkUpiColors else LightUpiColors
    val typography = remember { UpiTypography() }

    val context = LocalContext.current
    val removeAnimations = remember(context) {
        runCatching {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f,
            ) == 0f
        }.getOrDefault(false)
    }

    val m3Scheme = if (isDark) {
        darkColorScheme(
            primary = colors.accent,
            onPrimary = colors.onAccent,
            background = colors.bgBase,
            onBackground = colors.textPrimary,
            surface = colors.glassFillStrong,
            onSurface = colors.textPrimary,
            surfaceVariant = colors.glassInnerSurface,
            onSurfaceVariant = colors.textSecondary,
            outline = colors.glassBorderTop,
            error = colors.textPrimary,
        )
    } else {
        lightColorScheme(
            primary = colors.accent,
            onPrimary = colors.onAccent,
            background = colors.bgBase,
            onBackground = colors.textPrimary,
            surface = colors.glassFillStrong,
            onSurface = colors.textPrimary,
            surfaceVariant = colors.glassInnerSurface,
            onSurfaceVariant = colors.textSecondary,
            outline = colors.glassBorderTop,
            error = colors.textPrimary,
        )
    }

    CompositionLocalProvider(
        LocalUpiColors provides colors,
        LocalUpiTypography provides typography,
        LocalReduceTransparency provides reduceTransparency,
        LocalReduceAnimations provides removeAnimations,
    ) {
        MaterialTheme(
            colorScheme = m3Scheme,
            content = content,
        )
    }
}
