package com.kiran.upitracker.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class UpiColors(
    val isDark: Boolean,
    val bgBase: Color,
    val auroraBlue: Color,
    val auroraMint: Color,
    val auroraRose: Color,
    val auroraBlueAlpha: Float,
    val auroraMintAlpha: Float,
    val auroraRoseAlpha: Float,
    val glassFill: Color,
    val glassFillStrong: Color,
    val glassInnerSurface: Color,
    val glassBorderTop: Color,
    val glassBorderBottom: Color,
    val glassSolidFallback: Color,
    val glassShadow: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val accent: Color,
    val onAccent: Color,
    val positive: Color,
    val attention: Color,
    val barUnselected: Color,
)

val DarkUpiColors = UpiColors(
    isDark = true,
    bgBase = Color(0xFF000000),
    auroraBlue = Color(0xFF000000),
    auroraMint = Color(0xFF000000),
    auroraRose = Color(0xFF000000),
    auroraBlueAlpha = 0f,
    auroraMintAlpha = 0f,
    auroraRoseAlpha = 0f,
    glassFill = Color(0xFF0D0D0D),
    glassFillStrong = Color(0xFF141414),
    glassInnerSurface = Color(0xFF1A1A1A),
    glassBorderTop = Color(0xFF292929),
    glassBorderBottom = Color(0xFF222222),
    glassSolidFallback = Color(0xFF0D0D0D),
    glassShadow = Color.Transparent,
    textPrimary = Color(0xFFFFFFFF),
    textSecondary = Color(0xFFA3A3A3),
    textTertiary = Color(0xFF666666),
    accent = Color(0xFFFFFFFF),
    onAccent = Color(0xFF000000),
    positive = Color(0xFFFFFFFF),
    attention = Color(0xFFE5E5E5),
    barUnselected = Color(0xFF2E2E2E),
)

val LightUpiColors = UpiColors(
    isDark = false,
    bgBase = Color(0xFFFFFFFF),
    auroraBlue = Color(0xFFFFFFFF),
    auroraMint = Color(0xFFFFFFFF),
    auroraRose = Color(0xFFFFFFFF),
    auroraBlueAlpha = 0f,
    auroraMintAlpha = 0f,
    auroraRoseAlpha = 0f,
    glassFill = Color(0xFFF6F6F6),
    glassFillStrong = Color(0xFFEEEEEE),
    glassInnerSurface = Color(0xFFE6E6E6),
    glassBorderTop = Color(0xFFDFDFDF),
    glassBorderBottom = Color(0xFFDFDFDF),
    glassSolidFallback = Color(0xFFF6F6F6),
    glassShadow = Color.Transparent,
    textPrimary = Color(0xFF000000),
    textSecondary = Color(0xFF5C5C5C),
    textTertiary = Color(0xFF999999),
    accent = Color(0xFF000000),
    onAccent = Color(0xFFFFFFFF),
    positive = Color(0xFF000000),
    attention = Color(0xFF1A1A1A),
    barUnselected = Color(0xFFD4D4D4),
)

object CategoryColorTokens {
    fun colorForKey(key: String?, isDark: Boolean = true): Color = if (isDark) {
        when (key?.lowercase()) {
            "food" -> Color(0xFFFFFFFF)
            "transport" -> Color(0xFFD4D4D4)
            "shopping" -> Color(0xFFADADAD)
            "bills" -> Color(0xFF8A8A8A)
            "entertainment" -> Color(0xFFE5E5E5)
            "health" -> Color(0xFFBFBFBF)
            "groceries" -> Color(0xFF737373)
            else -> Color(0xFF595959)
        }
    } else {
        when (key?.lowercase()) {
            "food" -> Color(0xFF000000)
            "transport" -> Color(0xFF2B2B2B)
            "shopping" -> Color(0xFF525252)
            "bills" -> Color(0xFF757575)
            "entertainment" -> Color(0xFF1A1A1A)
            "health" -> Color(0xFF404040)
            "groceries" -> Color(0xFF8C8C8C)
            else -> Color(0xFFA6A6A6)
        }
    }
}

object UpiSpacing {
    val xxs = 4.dp
    val xs = 8.dp
    val sm = 12.dp
    val md = 16.dp
    val screenHorizontal = 20.dp
    val cardPadding = 20.dp
    val cardGap = 12.dp
    val lg = 24.dp
    val xl = 32.dp
    val minTouchTarget = 48.dp
    val tabBarHeight = 60.dp
    val tabBarBottomMargin = 16.dp
}

object UpiRadii {
    val card = 16.dp
    val innerTile = 10.dp
    val pill = 999.dp
    val sheetTop = 20.dp
    val barTop = 3.dp
}

object UpiBlur {
    val card = 28.dp
    val strong = 40.dp
}

val LocalUpiColors = staticCompositionLocalOf { DarkUpiColors }
