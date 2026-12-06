package com.kiran.upitracker.ui.components

import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import com.kiran.upitracker.domain.model.Direction
import com.kiran.upitracker.domain.model.Money
import com.kiran.upitracker.ui.theme.UpiTheme

enum class AmountDisplayMode {
    HERO,
    SUMMARY,
    LIST_ITEM,
    EXACT,
}

@Composable
fun AmountText(
    amount: Money,
    modifier: Modifier = Modifier,
    direction: Direction = Direction.DEBIT,
    mode: AmountDisplayMode = AmountDisplayMode.LIST_ITEM,
    signed: Boolean = true,
    style: TextStyle = when (mode) {
        AmountDisplayMode.HERO -> UpiTheme.typography.display
        AmountDisplayMode.SUMMARY -> UpiTheme.typography.title
        AmountDisplayMode.LIST_ITEM -> UpiTheme.typography.body
        AmountDisplayMode.EXACT -> UpiTheme.typography.title
    },
    color: Color? = null,
) {
    val colors = UpiTheme.colors
    val baseFormatted = when (mode) {
        AmountDisplayMode.HERO, AmountDisplayMode.SUMMARY -> amount.format(showPaise = false)
        AmountDisplayMode.LIST_ITEM -> amount.formatSmart()
        AmountDisplayMode.EXACT -> amount.format(showPaise = true)
    }

    val text = if (!signed) {
        baseFormatted
    } else when (direction) {
        Direction.CREDIT -> "+$baseFormatted"
        Direction.DEBIT -> if (amount.paise == 0L) baseFormatted else "−$baseFormatted"
    }

    val resolvedColor = color ?: when {
        !signed -> colors.textPrimary
        direction == Direction.CREDIT -> colors.positive
        else -> colors.textPrimary
    }

    val finalStyle = style.copy(
        color = resolvedColor,
        fontFeatureSettings = "tnum",
    )

    if (mode == AmountDisplayMode.HERO) {
        BasicText(
            text = text,
            modifier = modifier,
            style = finalStyle,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            autoSize = TextAutoSize.StepBased(
                minFontSize = 28.sp,
                maxFontSize = finalStyle.fontSize,
                stepSize = 2.sp,
            ),
        )
    } else {
        BasicText(
            text = text,
            modifier = modifier,
            style = finalStyle,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
