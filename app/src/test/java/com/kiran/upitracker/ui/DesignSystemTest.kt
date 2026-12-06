package com.kiran.upitracker.ui

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.google.common.truth.Truth.assertThat
import com.kiran.upitracker.data.db.dao.TransactionWithCategory
import com.kiran.upitracker.data.db.entity.CategoryEntity
import com.kiran.upitracker.data.db.entity.TransactionEntity
import com.kiran.upitracker.domain.model.Direction
import com.kiran.upitracker.domain.model.Money
import com.kiran.upitracker.domain.model.Source
import com.kiran.upitracker.domain.model.ThemeMode
import com.kiran.upitracker.domain.usecase.DailySpendPoint
import com.kiran.upitracker.ui.components.AmountDisplayMode
import com.kiran.upitracker.ui.components.AmountText
import com.kiran.upitracker.ui.components.DailySpendBarChart
import com.kiran.upitracker.ui.components.SegmentedControl
import com.kiran.upitracker.ui.components.TransactionRow
import com.kiran.upitracker.ui.theme.DarkUpiColors
import com.kiran.upitracker.ui.theme.GlassTier
import com.kiran.upitracker.ui.theme.LightUpiColors
import com.kiran.upitracker.ui.theme.UpiTrackerTheme
import com.kiran.upitracker.ui.theme.resolveGlassTier
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.pow

@RunWith(RobolectricTestRunner::class)
class DesignSystemTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun glassTierFallback_triggersBelowApi31OrWhenReduceTransparencyOn() {
        assertThat(resolveGlassTier(sdkInt = 28, reduceTransparency = false)).isEqualTo(GlassTier.SOLID_FALLBACK)
        assertThat(resolveGlassTier(sdkInt = 31, reduceTransparency = true)).isEqualTo(GlassTier.SOLID_FALLBACK)
        assertThat(resolveGlassTier(sdkInt = 34, reduceTransparency = false)).isEqualTo(GlassTier.FULL_BLUR)
    }

    @Test
    fun contrastRatios_meetWcagAgainstBrightestAuroraAndGlassInBothThemes() {
        listOf(DarkUpiColors, LightUpiColors).forEach { palette ->
            val auroraPeaks = listOf(
                palette.auroraBlue.copy(alpha = palette.auroraBlueAlpha).compositeOver(palette.bgBase),
                palette.auroraMint.copy(alpha = palette.auroraMintAlpha).compositeOver(palette.bgBase),
                palette.auroraRose.copy(alpha = palette.auroraRoseAlpha).compositeOver(palette.bgBase),
            )
            auroraPeaks.forEach { auroraPeak ->
                val glassOverAurora = palette.glassFill.compositeOver(auroraPeak)

                // Hero text over brightest aurora peak must exceed 3.0:1
                val heroFg = palette.textPrimary.compositeOver(auroraPeak)
                assertThat(contrastRatio(heroFg, auroraPeak)).isAtLeast(3.0)

                // Primary and secondary text on glass must exceed 4.5:1
                val primaryOnGlass = palette.textPrimary.compositeOver(glassOverAurora)
                assertThat(contrastRatio(primaryOnGlass, glassOverAurora)).isAtLeast(4.5)

                val secondaryOnGlass = palette.textSecondary.compositeOver(glassOverAurora)
                assertThat(contrastRatio(secondaryOnGlass, glassOverAurora)).isAtLeast(4.5)
            }

            // Fallback solid surface contrast
            val primaryOnFallback = palette.textPrimary.compositeOver(palette.glassSolidFallback)
            assertThat(contrastRatio(primaryOnFallback, palette.glassSolidFallback)).isAtLeast(4.5)
        }
    }

    @Test
    fun components_survive200PercentFontScaleLongTextRtlAnd31Bars() {
        var selectedOption = "Week"
        val thirtyOnePoints = (1..31).map { day ->
            DailySpendPoint(
                label = day.toString(),
                tooltipTitle = "$day Dec",
                total = Money(if (day == 15) 5_000_000L else (day * 1_000L)),
                count = 1,
            )
        }
        val longRow = TransactionWithCategory(
            transaction = TransactionEntity(
                id = 1L,
                upiRef = "123456789012",
                dedupeKey = "k",
                amountPaise = 42_000L,
                direction = Direction.DEBIT,
                payeeName = "Very Long Merchant Name Private Limited Bangalore India",
                payeeVpa = null,
                bankCode = "HDFCBK",
                accountLast4 = "1234",
                categoryId = 1L,
                occurredAt = 1_733_400_000_000L,
                source = Source.SMS,
                rawMessageId = null,
                note = null,
                createdAt = 1L,
                updatedAt = 1L,
            ),
            category = CategoryEntity(1L, "Food", "restaurant", "food", true),
        )

        composeRule.setContent {
            CompositionLocalProvider(
                LocalDensity provides Density(density = 2f, fontScale = 2.0f),
                LocalLayoutDirection provides LayoutDirection.Rtl,
            ) {
                UpiTrackerTheme(themeMode = ThemeMode.DARK, reduceTransparency = true) {
                    AmountText(
                        amount = Money(9_999_999_900L),
                        mode = AmountDisplayMode.HERO,
                        signed = false,
                    )
                    TransactionRow(item = longRow, onClick = {})
                    SegmentedControl(
                        options = listOf("Day", "Week", "Month", "Year"),
                        selectedOption = selectedOption,
                        labelOf = { it },
                        onSelect = { selectedOption = it },
                    )
                    DailySpendBarChart(
                        points = thirtyOnePoints,
                        selectedIndex = 14,
                        onSelectIndex = {},
                        modifier = Modifier.width(300.dp),
                    )
                }
            }
        }

        composeRule.onNodeWithText("₹9,99,99,999").assertIsDisplayed()
        composeRule.onNodeWithText("Month").performClick()
        assertThat(selectedOption).isEqualTo("Month")
        composeRule.onNodeWithContentDescription("Very Long Merchant Name Private Limited Bangalore India", substring = true)
            .assertIsDisplayed()
    }

    @Test
    fun dailySpendBarChart_emptyStateShowsExpectedCopy() {
        composeRule.setContent {
            UpiTrackerTheme {
                DailySpendBarChart(
                    points = emptyList(),
                    selectedIndex = null,
                )
            }
        }
        composeRule.onNodeWithText("No payments in this period").assertIsDisplayed()
    }

    private fun contrastRatio(fg: Color, bg: Color): Double {
        val l1 = relativeLuminance(fg)
        val l2 = relativeLuminance(bg)
        val lighter = maxOf(l1, l2)
        val darker = minOf(l1, l2)
        return (lighter + 0.05) / (darker + 0.05)
    }

    private fun relativeLuminance(c: Color): Double {
        fun linearize(channel: Float): Double {
            return if (channel <= 0.04045f) channel / 12.92 else ((channel + 0.055) / 1.055).pow(2.4)
        }
        return 0.2126 * linearize(c.red) + 0.7152 * linearize(c.green) + 0.0722 * linearize(c.blue)
    }
}
