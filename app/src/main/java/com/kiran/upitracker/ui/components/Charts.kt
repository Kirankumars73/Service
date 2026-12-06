package com.kiran.upitracker.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.kiran.upitracker.domain.model.Money
import com.kiran.upitracker.domain.usecase.CategoryRemainingSlice
import com.kiran.upitracker.domain.usecase.CategorySpend
import com.kiran.upitracker.domain.usecase.DailySpendPoint
import com.kiran.upitracker.ui.theme.CategoryColorTokens
import com.kiran.upitracker.ui.theme.LocalReduceAnimations
import com.kiran.upitracker.ui.theme.UpiRadii
import com.kiran.upitracker.ui.theme.UpiSpacing
import com.kiran.upitracker.ui.theme.UpiTheme
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.roundToInt

/**
 * Daily bar chart per 01_DESIGN.md section 5:
 * - Rounded top corners 6dp, up to 8dp wide (scales down gracefully if 31 bars on narrow width)
 * - Unselected bars barUnselected, selected bar accent
 * - No grid lines, hairline baseline only
 * - Axis labels ONLY for first, last, and selected point
 * - Small glass pill tooltip above the selected bar
 * - Empty chart: flat hairline with "No payments in this period"
 */
@Composable
fun DailySpendBarChart(
    points: List<DailySpendPoint>,
    selectedIndex: Int?,
    modifier: Modifier = Modifier,
    onSelectIndex: ((Int) -> Unit)? = null,
    chartHeight: Dp = 150.dp,
    showAxisLabels: Boolean = true,
) {
    val colors = UpiTheme.colors
    val reduceAnimations = LocalReduceAnimations.current
    val maxPaise = points.maxOfOrNull { it.total.paise } ?: 0L

    if (points.isEmpty() || maxPaise <= 0L) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .semantics { contentDescription = "No payments in this period" },
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.height(chartHeight / 2))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(colors.textTertiary.copy(alpha = 0.4f)),
            )
            Spacer(modifier = Modifier.height(UpiSpacing.xs))
            Text(
                text = "No payments in this period",
                style = UpiTheme.typography.caption,
                color = colors.textSecondary,
            )
            Spacer(modifier = Modifier.height(chartHeight / 3))
        }
        return
    }

    val entranceProgress = remember { Animatable(if (reduceAnimations) 1f else 0f) }
    LaunchedEffect(Unit) {
        if (!reduceAnimations) {
            entranceProgress.animateTo(
                targetValue = 1f,
                animationSpec = spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMedium),
            )
        } else {
            entranceProgress.snapTo(1f)
        }
    }

    var widthPx by remember { mutableIntStateOf(0) }
    val validSelected = selectedIndex?.takeIf { it in points.indices }

    val chartSummary = buildString {
        append("Spend chart, ${points.size} periods, total ")
        append(Money(points.sumOf { it.total.paise }).format())
        if (validSelected != null) {
            val pt = points[validSelected]
            append(". Selected ${pt.tooltipTitle}: ${pt.total.format()}")
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .semantics { contentDescription = chartSummary },
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(chartHeight + 36.dp)
                .onSizeChanged { widthPx = it.width },
        ) {
            // Tooltip glass pill above selected bar
            if (validSelected != null && widthPx > 0) {
                val pt = points[validSelected]
                val step = widthPx.toFloat() / points.size.toFloat()
                val centerX = (step * validSelected + step / 2f).roundToInt()
                Box(
                    modifier = Modifier
                        .padding(bottom = 4.dp)
                        .align(Alignment.TopStart)
                        .offsetPxClamped(centerX, widthPx),
                ) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(colors.accent)
                            .padding(horizontal = UpiSpacing.sm, vertical = UpiSpacing.xxs),
                    ) {
                        Text(
                            text = "${pt.tooltipTitle} · ${pt.total.format()}",
                            style = UpiTheme.typography.caption,
                            color = colors.onAccent,
                            maxLines = 1,
                        )
                    }
                }
            }

            // Bars canvas
            val ratios = points.map { point ->
                val targetRatio = (point.total.paise.toFloat() / maxPaise.toFloat()).coerceIn(0f, 1f)
                val animatedRatio by animateFloatAsState(
                    targetValue = targetRatio * entranceProgress.value,
                    animationSpec = if (reduceAnimations) spring(stiffness = Spring.StiffnessHigh) else spring(
                        dampingRatio = 0.85f,
                        stiffness = Spring.StiffnessMedium,
                    ),
                    label = "barRatio",
                )
                animatedRatio
            }

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(chartHeight)
                    .align(Alignment.BottomCenter)
                    .then(
                        if (onSelectIndex != null) {
                            Modifier.pointerInput(points.size) {
                                detectTapGestures { offset ->
                                    if (size.width > 0 && points.isNotEmpty()) {
                                        val idx = ((offset.x / size.width.toFloat()) * points.size)
                                            .toInt()
                                            .coerceIn(0, points.lastIndex)
                                        onSelectIndex(idx)
                                    }
                                }
                            }
                        } else {
                            Modifier
                        }
                    ),
            ) {
                val n = points.size
                val slotWidth = size.width / n.toFloat()
                val maxBarWidth = 8.dp.toPx()
                val barWidth = minOf(maxBarWidth, (slotWidth * 0.62f).coerceAtLeast(3.dp.toPx()))
                val topCorner = minOf(UpiRadii.barTop.toPx(), barWidth / 2f)
                val baselineY = size.height - 1.dp.toPx()

                // Hairline baseline
                drawLine(
                    color = colors.glassBorderTop,
                    start = Offset(0f, baselineY),
                    end = Offset(size.width, baselineY),
                    strokeWidth = 1.dp.toPx(),
                )

                for (i in points.indices) {
                    val ratio = ratios[i]
                    val minVisibleHeight = if (points[i].total.paise > 0L) 4.dp.toPx() else 0f
                    val barHeight = maxOf(minVisibleHeight, (baselineY - 6.dp.toPx()) * ratio)
                    if (barHeight <= 0f) continue

                    val left = slotWidth * i + (slotWidth - barWidth) / 2f
                    val top = baselineY - barHeight
                    val barColor = if (validSelected == i) colors.accent else colors.barUnselected

                    drawRoundRect(
                        color = barColor,
                        topLeft = Offset(left, top),
                        size = Size(barWidth, barHeight),
                        cornerRadius = CornerRadius(topCorner, topCorner),
                    )
                }
            }
        }

        if (showAxisLabels && points.isNotEmpty()) {
            Spacer(modifier = Modifier.height(UpiSpacing.xs))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = points.first().label,
                    style = UpiTheme.typography.caption,
                    color = if (validSelected == 0) colors.accent else colors.textSecondary,
                )
                if (validSelected != null && validSelected > 0 && validSelected < points.lastIndex) {
                    Text(
                        text = points[validSelected].label,
                        style = UpiTheme.typography.caption,
                        color = colors.accent,
                    )
                }
                if (points.size > 1) {
                    Text(
                        text = points.last().label,
                        style = UpiTheme.typography.caption,
                        color = if (validSelected == points.lastIndex) colors.accent else colors.textSecondary,
                    )
                }
            }
        }
    }
}

private fun Modifier.offsetPxClamped(centerX: Int, containerWidthPx: Int): Modifier =
    this.offset {
        val approxHalfPill = (containerWidthPx * 0.16f).roundToInt()
        val x = (centerX - approxHalfPill).coerceIn(0, (containerWidthPx - approxHalfPill * 2).coerceAtLeast(0))
        IntOffset(x, 0)
    }

/**
 * Category donut ring per 01_DESIGN.md section 5:
 * - 10dp stroke, rounded caps, 4 degree gaps between segments, total in center
 * - Tapping a segment highlights it and its legend row
 */
@Composable
fun CategoryRingChart(
    categories: List<CategorySpend>,
    total: Money,
    selectedCategoryId: Long?,
    onSelectCategory: (Long?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = UpiTheme.colors
    val gapDegrees = 4f
    val totalSweep = if (categories.size > 1) 360f - gapDegrees * categories.size else 360f
    val grandPaise = categories.sumOf { it.total.paise }.coerceAtLeast(1L)

    val spoken = if (categories.isEmpty()) {
        "No payments in this period"
    } else {
        categories.joinToString(", ") { "${it.name} ${it.total.format()}" }
    }

    Box(
        modifier = modifier
            .size(132.dp)
            .semantics { contentDescription = spoken },
        contentAlignment = Alignment.Center,
    ) {
        if (categories.isEmpty()) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    color = colors.textTertiary.copy(alpha = 0.25f),
                    style = Stroke(width = 10.dp.toPx()),
                )
            }
        } else {
            val segments = remember(categories, grandPaise) {
                var angle = -90f
                categories.map { cat ->
                    val sweep = (cat.total.paise.toFloat() / grandPaise.toFloat()) * totalSweep
                    val seg = Triple(cat, angle, sweep.coerceAtLeast(2f))
                    angle += sweep + gapDegrees
                    seg
                }
            }

            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(segments) {
                        detectTapGestures { offset ->
                            val cx = size.width / 2f
                            val cy = size.height / 2f
                            val dist = hypot(offset.x - cx, offset.y - cy)
                            val minDim = minOf(size.width, size.height).toFloat()
                            if (dist < minDim * 0.2f) {
                                onSelectCategory(null)
                                return@detectTapGestures
                            }
                            var deg = (atan2(offset.y - cy, offset.x - cx) * 180.0 / PI).toFloat()
                            if (deg < -90f) deg += 360f
                            val hit = segments.firstOrNull { (_, start, sweep) ->
                                deg >= start && deg <= start + sweep
                            }
                            if (hit != null) {
                                onSelectCategory(hit.first.categoryId)
                            }
                        }
                    },
            ) {
                val strokePx = 10.dp.toPx()
                val inset = strokePx / 2f
                val arcSize = Size(size.width - strokePx, size.height - strokePx)

                for ((cat, startAngle, sweepAngle) in segments) {
                    val baseColor = CategoryColorTokens.colorForKey(cat.colorKey, colors.isDark)
                    val isDimmed = selectedCategoryId != null && selectedCategoryId != cat.categoryId
                    val drawColor = if (isDimmed) baseColor.copy(alpha = 0.28f) else baseColor

                    drawArc(
                        color = drawColor,
                        startAngle = startAngle,
                        sweepAngle = sweepAngle,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = arcSize,
                        style = Stroke(width = strokePx, cap = StrokeCap.Round),
                    )
                }
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            AmountText(
                amount = total,
                mode = AmountDisplayMode.SUMMARY,
                signed = false,
                style = UpiTheme.typography.headline,
            )
            Text(
                text = "Total",
                style = UpiTheme.typography.caption,
                color = colors.textSecondary,
            )
        }
    }
}

/**
 * Minimalist monochrome filled pie chart showing remaining monthly balance by category.
 */
@Composable
fun CategoryRemainingPieChart(
    slices: List<CategoryRemainingSlice>,
    selectedIndex: Int?,
    onSelectIndex: (Int?) -> Unit,
    modifier: Modifier = Modifier,
    chartSize: Dp = 112.dp,
) {
    val colors = UpiTheme.colors
    val positiveSlices = remember(slices) {
        slices.mapIndexedNotNull { idx, slice ->
            if (slice.remaining.paise > 0L) idx to slice else null
        }
    }
    val totalLeftPaise = positiveSlices.sumOf { it.second.remaining.paise }

    val spoken = if (positiveSlices.isEmpty()) {
        "No balance remaining"
    } else {
        positiveSlices.joinToString(", ") { (_, s) -> "${s.name} ${s.remaining.format()} left" }
    }

    Box(
        modifier = modifier
            .size(chartSize)
            .semantics { contentDescription = spoken },
        contentAlignment = Alignment.Center,
    ) {
        if (positiveSlices.isEmpty() || totalLeftPaise <= 0L) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    color = colors.glassBorderTop,
                    style = Stroke(width = 2.dp.toPx()),
                )
            }
            Text(
                text = "₹0 left",
                style = UpiTheme.typography.caption,
                color = colors.textSecondary,
            )
        } else {
            val segments = remember(positiveSlices, totalLeftPaise) {
                var angle = -90f
                positiveSlices.map { (origIdx, slice) ->
                    val sweep = (slice.remaining.paise.toFloat() / totalLeftPaise.toFloat()) * 360f
                    val seg = Triple(origIdx, slice, angle to sweep.coerceAtLeast(2f))
                    angle += sweep
                    seg
                }
            }

            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(segments) {
                        detectTapGestures { offset ->
                            val cx = size.width / 2f
                            val cy = size.height / 2f
                            var deg = (atan2(offset.y - cy, offset.x - cx) * 180.0 / PI).toFloat()
                            if (deg < -90f) deg += 360f
                            val hit = segments.firstOrNull { (_, _, angles) ->
                                deg >= angles.first && deg <= angles.first + angles.second
                            }
                            if (hit != null) {
                                onSelectIndex(if (selectedIndex == hit.first) null else hit.first)
                            } else {
                                onSelectIndex(null)
                            }
                        }
                    },
            ) {
                for ((origIdx, slice, angles) in segments) {
                    val baseColor = CategoryColorTokens.colorForKey(slice.colorKey, colors.isDark)
                    val isDimmed = selectedIndex != null && selectedIndex != origIdx
                    val drawColor = if (isDimmed) baseColor.copy(alpha = 0.25f) else baseColor

                    drawArc(
                        color = drawColor,
                        startAngle = angles.first,
                        sweepAngle = angles.second,
                        useCenter = true,
                    )
                    if (segments.size > 1) {
                        drawArc(
                            color = colors.glassFill,
                            startAngle = angles.first,
                            sweepAngle = angles.second,
                            useCenter = true,
                            style = Stroke(width = 1.5.dp.toPx()),
                        )
                    }
                }
            }
        }
    }
}
