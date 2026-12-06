package com.kiran.upitracker.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.kiran.upitracker.data.db.dao.TransactionWithCategory
import com.kiran.upitracker.domain.model.Direction
import com.kiran.upitracker.domain.model.Money
import com.kiran.upitracker.ui.theme.CategoryColorTokens
import com.kiran.upitracker.ui.theme.GlassSurface
import com.kiran.upitracker.ui.theme.UpiRadii
import com.kiran.upitracker.ui.theme.UpiSpacing
import com.kiran.upitracker.ui.theme.UpiTheme
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun TransactionRow(
    item: TransactionWithCategory,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    needsReview: Boolean = false,
) {
    val colors = UpiTheme.colors
    val txn = item.transaction
    val cat = item.category
    val dotColor = CategoryColorTokens.colorForKey(cat?.colorKey, colors.isDark)
    val payeeDisplay = txn.payeeName?.takeIf { it.isNotBlank() }
        ?: txn.payeeVpa?.takeIf { it.isNotBlank() }
        ?: txn.bankCode

    val timeText = Instant.ofEpochMilli(txn.occurredAt)
        .atZone(ZoneId.systemDefault())
        .format(DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH))
        .lowercase(Locale.ENGLISH)

    val rupeesForTalkBack = txn.amountPaise / 100L
    val catName = cat?.name ?: "Other"
    val spoken = "$payeeDisplay, $rupeesForTalkBack rupees, $timeText, $catName"

    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = UpiSpacing.minTouchTarget)
            .clip(RoundedCornerShape(UpiRadii.innerTile))
            .clickable(role = Role.Button, onClick = onClick)
            .semantics(mergeDescendants = true) {
                contentDescription = spoken
            }
            .padding(vertical = 10.dp, horizontal = UpiSpacing.xs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (needsReview) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .border(1.5.dp, colors.textPrimary, CircleShape),
            )
        } else {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(dotColor),
            )
        }
        Spacer(modifier = Modifier.width(UpiSpacing.sm))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = payeeDisplay,
                style = UpiTheme.typography.body,
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = timeText,
                style = UpiTheme.typography.caption,
                color = colors.textSecondary,
                maxLines = 1,
            )
        }
        Spacer(modifier = Modifier.width(UpiSpacing.sm))
        AmountText(
            amount = Money(txn.amountPaise),
            direction = txn.direction,
            mode = AmountDisplayMode.LIST_ITEM,
        )
    }
}

@Composable
fun CategoryChip(
    name: String,
    colorKey: String?,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = UpiTheme.colors
    val dotColor = if (selected) colors.onAccent else CategoryColorTokens.colorForKey(colorKey, colors.isDark)
    val bg = if (selected) colors.accent else colors.glassFill
    val borderColor = if (selected) colors.accent else colors.glassBorderTop
    val labelColor = if (selected) colors.onAccent else colors.textPrimary

    Row(
        modifier = modifier
            .defaultMinSize(minHeight = UpiSpacing.minTouchTarget)
            .clip(CircleShape)
            .background(bg)
            .border(width = 1.dp, color = borderColor, shape = CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = UpiSpacing.md, vertical = UpiSpacing.xs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(UpiSpacing.xs),
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(dotColor),
        )
        Text(
            text = name,
            style = UpiTheme.typography.callout,
            color = labelColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun ReviewBanner(
    count: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (count <= 0) return
    val colors = UpiTheme.colors
    val label = if (count == 1) "1 payment needs review" else "$count payments need review"

    GlassSurface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(UpiRadii.innerTile),
        cornerRadius = UpiRadii.innerTile,
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = UpiSpacing.minTouchTarget)
                .padding(horizontal = UpiSpacing.cardPadding, vertical = UpiSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .border(1.5.dp, colors.textPrimary, CircleShape),
            )
            Spacer(modifier = Modifier.width(UpiSpacing.sm))
            Text(
                text = label,
                style = UpiTheme.typography.callout,
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun EmptyState(
    icon: ImageVector,
    message: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    val colors = UpiTheme.colors
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = UpiSpacing.xl, horizontal = UpiSpacing.lg),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(UpiSpacing.md),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = colors.textSecondary,
            modifier = Modifier.size(32.dp),
        )
        Text(
            text = message,
            style = UpiTheme.typography.body,
            color = colors.textSecondary,
            textAlign = TextAlign.Center,
        )
        if (actionLabel != null && onAction != null) {
            GlassButton(
                text = actionLabel,
                onClick = onAction,
            )
        }
    }
}

@Composable
fun GlassButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    primary: Boolean = false,
) {
    val colors = UpiTheme.colors
    val bg = if (primary) colors.accent else Color.Transparent
    val borderColor = if (primary) colors.accent else colors.glassBorderTop
    val textColor = if (primary) colors.onAccent else colors.textPrimary

    Box(
        modifier = modifier
            .defaultMinSize(minWidth = UpiSpacing.minTouchTarget, minHeight = UpiSpacing.minTouchTarget)
            .clip(CircleShape)
            .background(bg)
            .border(1.dp, borderColor, CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = UpiSpacing.lg, vertical = UpiSpacing.sm),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = UpiTheme.typography.callout,
            color = textColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GlassSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = UpiTheme.colors
    val shape = RoundedCornerShape(topStart = UpiRadii.sheetTop, topEnd = UpiRadii.sheetTop)
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        shape = shape,
        containerColor = Color.Transparent,
        scrimColor = Color.Black.copy(alpha = 0.45f),
        dragHandle = null,
        modifier = modifier,
    ) {
        GlassSurface(
            modifier = Modifier.fillMaxWidth(),
            shape = shape,
            cornerRadius = UpiRadii.sheetTop,
            strong = true,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = UpiSpacing.cardPadding, vertical = UpiSpacing.sm),
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(bottom = UpiSpacing.md)
                        .width(40.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(colors.textTertiary),
                )
                content()
                Spacer(modifier = Modifier.height(UpiSpacing.md))
            }
        }
    }
}
