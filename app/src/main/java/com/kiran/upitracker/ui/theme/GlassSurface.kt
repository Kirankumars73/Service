package com.kiran.upitracker.ui.theme

import android.os.Build
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeState

val LocalHazeState = staticCompositionLocalOf<HazeState?> { null }

/**
 * Clean monochrome canvas background.
 */
@Composable
fun AuroraBackground(
    modifier: Modifier = Modifier,
) {
    val colors = UpiTheme.colors
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.bgBase),
    )
}

enum class GlassTier {
    FULL_BLUR,
    SOLID_FALLBACK,
}

fun resolveGlassTier(sdkInt: Int = Build.VERSION.SDK_INT, reduceTransparency: Boolean): GlassTier {
    return if (sdkInt >= Build.VERSION_CODES.S && !reduceTransparency) {
        GlassTier.FULL_BLUR
    } else {
        GlassTier.SOLID_FALLBACK
    }
}

/**
 * Minimalist flat monochrome surface with a crisp 1dp hairline border.
 */
@Composable
fun GlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(UpiRadii.card),
    cornerRadius: Dp = UpiRadii.card,
    strong: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val colors = UpiTheme.colors
    val reduceAnimations = LocalReduceAnimations.current
    val fillColor = if (strong) colors.glassFillStrong else colors.glassFill

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (onClick != null && isPressed && !reduceAnimations) 0.985f else 1f,
        animationSpec = spring(dampingRatio = 0.85f),
        label = "surfacePressScale",
    )

    val clickableModifier = if (onClick != null) {
        Modifier.clickable(
            interactionSource = interactionSource,
            indication = null,
            role = Role.Button,
            onClick = onClick,
        )
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .background(fillColor)
            .border(width = 1.dp, color = colors.glassBorderTop, shape = shape)
            .then(clickableModifier),
        content = content,
    )
}
