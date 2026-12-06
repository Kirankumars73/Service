package com.kiran.upitracker.ui.screens.today

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kiran.upitracker.R
import com.kiran.upitracker.domain.model.Direction
import com.kiran.upitracker.domain.model.Money
import com.kiran.upitracker.domain.usecase.TodaySummary
import com.kiran.upitracker.ui.components.AmountDisplayMode
import com.kiran.upitracker.ui.components.AmountText
import com.kiran.upitracker.ui.components.CategoryChip
import com.kiran.upitracker.ui.components.CategoryRemainingPieChart
import com.kiran.upitracker.ui.components.DailySpendBarChart
import com.kiran.upitracker.ui.components.EmptyState
import com.kiran.upitracker.ui.components.GlassButton
import com.kiran.upitracker.ui.components.ReviewBanner
import com.kiran.upitracker.ui.components.TransactionRow
import com.kiran.upitracker.ui.components.UpiIcons
import com.kiran.upitracker.ui.theme.CategoryColorTokens
import com.kiran.upitracker.ui.theme.GlassSurface
import com.kiran.upitracker.ui.theme.LocalReduceAnimations
import com.kiran.upitracker.ui.theme.UpiRadii
import com.kiran.upitracker.ui.theme.UpiSpacing
import com.kiran.upitracker.ui.theme.UpiTheme
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun TodayScreen(
    viewModel: TodayViewModel,
    onOpenSettings: () -> Unit,
    onOpenInsights: () -> Unit,
    onOpenReview: () -> Unit,
    onOpenTransaction: (Long) -> Unit,
    onOpenAppSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val hasSmsPermission by viewModel.hasSmsPermission.collectAsStateWithLifecycle()
    var showPlanSheet by rememberSaveable { mutableStateOf(false) }

    TodayContent(
        state = state,
        hasSmsPermission = hasSmsPermission,
        onOpenSettings = onOpenSettings,
        onOpenInsights = onOpenInsights,
        onOpenReview = onOpenReview,
        onOpenTransaction = onOpenTransaction,
        onOpenAppSettings = onOpenAppSettings,
        onOpenPlanSheet = { showPlanSheet = true },
        onQuickTag = viewModel::quickTagTransaction,
        onCreateCategoryAndTag = viewModel::createCategoryAndTagTransaction,
        modifier = modifier,
    )

    val contentState = state as? TodayUiState.Content
    if (showPlanSheet && contentState != null) {
        val monthKey = contentState.budgetOverview.monthKey
        MonthlyPlanSheet(
            overview = contentState.budgetOverview,
            categories = contentState.categories,
            onSaveInitial = { text -> viewModel.setMonthlyInitial(monthKey, text) },
            onClearPlan = { viewModel.clearMonthlyPlan(monthKey) },
            onSetAllocation = { catId, text -> viewModel.setCategoryAllocation(monthKey, catId, text) },
            onRemoveAllocation = { catId -> viewModel.removeCategoryAllocation(monthKey, catId) },
            onCreateCategoryAndAllocate = { name, amt -> viewModel.createCategoryAndAllocate(monthKey, name, amt) },
            onDismiss = { showPlanSheet = false },
        )
    }
}

@Composable
fun TodayContent(
    state: TodayUiState,
    hasSmsPermission: Boolean,
    onOpenSettings: () -> Unit,
    onOpenInsights: () -> Unit,
    onOpenReview: () -> Unit,
    onOpenTransaction: (Long) -> Unit,
    onOpenAppSettings: () -> Unit,
    modifier: Modifier = Modifier,
    onOpenPlanSheet: () -> Unit = {},
    onQuickTag: (Long, Long) -> Unit = { _, _ -> },
    onCreateCategoryAndTag: (Long, String) -> Boolean = { _, _ -> false },
) {
    val colors = UpiTheme.colors
    val reduceAnimations = LocalReduceAnimations.current

    when (state) {
        is TodayUiState.Loading -> {
            Box(modifier = modifier.fillMaxSize())
        }
        is TodayUiState.Error -> {
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .padding(UpiSpacing.screenHorizontal),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = state.message,
                    style = UpiTheme.typography.body,
                    color = colors.textSecondary,
                )
            }
        }
        is TodayUiState.Content -> {
            val summary = state.summary
            val budget = state.budgetOverview
            val dateLabel = summary.date.format(DateTimeFormatter.ofPattern("EEE, d MMM", Locale.ENGLISH))
            var selectedSliceIdx by remember { mutableStateOf<Int?>(null) }

            // Count up hero total once per session (600ms) unless Remove animations is enabled
            var hasAnimatedOnce by rememberSaveable { mutableStateOf(false) }
            val heroFraction = remember { Animatable(if (reduceAnimations || hasAnimatedOnce) 1f else 0f) }
            LaunchedEffect(summary.todayTotal.paise, reduceAnimations) {
                if (!hasAnimatedOnce && !reduceAnimations && summary.todayTotal.paise > 0L) {
                    heroFraction.animateTo(1f, animationSpec = tween(durationMillis = 600))
                    hasAnimatedOnce = true
                } else {
                    heroFraction.snapTo(1f)
                    hasAnimatedOnce = true
                }
            }
            val displayedHero = Money((summary.todayTotal.paise * heroFraction.value).toLong())

            LazyColumn(
                modifier = modifier
                    .fillMaxSize()
                    .statusBarsPadding(),
                contentPadding = PaddingValues(
                    start = UpiSpacing.screenHorizontal,
                    end = UpiSpacing.screenHorizontal,
                    top = UpiSpacing.sm,
                    bottom = UpiSpacing.tabBarHeight + UpiSpacing.xl + 24.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(UpiSpacing.cardGap),
            ) {
                // Header: date + gear icon
                item(key = "header") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = dateLabel,
                            style = UpiTheme.typography.headline,
                            color = colors.textPrimary,
                        )
                        IconButton(
                            onClick = onOpenSettings,
                            modifier = Modifier.defaultMinSize(
                                minWidth = UpiSpacing.minTouchTarget,
                                minHeight = UpiSpacing.minTouchTarget,
                            ),
                        ) {
                            Icon(
                                imageVector = UpiIcons.Settings,
                                contentDescription = "Settings",
                                tint = colors.textPrimary,
                            )
                        }
                    }
                }

                // Permission-denied notice if SMS access is off
                if (!hasSmsPermission) {
                    item(key = "permission_warning") {
                        GlassSurface(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.padding(UpiSpacing.cardPadding),
                                verticalArrangement = Arrangement.spacedBy(UpiSpacing.sm),
                            ) {
                                Text(
                                    text = stringResource(R.string.sms_permission_denied),
                                    style = UpiTheme.typography.callout,
                                    color = colors.textPrimary,
                                )
                                GlassButton(
                                    text = "Open Settings",
                                    onClick = onOpenAppSettings,
                                )
                            }
                        }
                    }
                }

                // Hero: Monthly Balance (when initial set) OR Today Spend (when initial not set)
                if (budget.hasInitial) {
                    val monthName = budget.month.month.getDisplayName(TextStyle.FULL, Locale.ENGLISH)
                    val isNegative = budget.remainingBalance.paise < 0L
                    val absRemaining = Money(kotlin.math.abs(budget.remainingBalance.paise))

                    item(key = "monthly_balance_hero") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = UpiSpacing.xs),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "$monthName balance",
                                    style = UpiTheme.typography.callout,
                                    color = colors.textSecondary,
                                )
                                Text(
                                    text = "Edit plan",
                                    style = UpiTheme.typography.callout,
                                    color = colors.textPrimary,
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .clickable(role = Role.Button, onClick = onOpenPlanSheet)
                                        .padding(horizontal = UpiSpacing.xs, vertical = UpiSpacing.xxs),
                                )
                            }
                            Spacer(modifier = Modifier.height(UpiSpacing.xxs))
                            AmountText(
                                amount = absRemaining,
                                direction = if (isNegative) Direction.DEBIT else Direction.CREDIT,
                                mode = AmountDisplayMode.HERO,
                                signed = isNegative,
                            )
                            Spacer(modifier = Modifier.height(UpiSpacing.xxs))
                            Text(
                                text = "of ${budget.initialAmount.format(showPaise = false)} initial · ${summary.todayTotal.format(showPaise = false)} spent today",
                                style = UpiTheme.typography.callout,
                                color = colors.textSecondary,
                            )
                        }
                    }

                    // Minimalist category-left pie chart card
                    item(key = "monthly_pie_card") {
                        GlassSurface(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = if (budget.slices.none { !it.isUnallocatedPool }) onOpenPlanSheet else null,
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(UpiSpacing.cardPadding),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(UpiSpacing.md),
                            ) {
                                CategoryRemainingPieChart(
                                    slices = budget.slices,
                                    selectedIndex = selectedSliceIdx,
                                    onSelectIndex = { selectedSliceIdx = it },
                                    chartSize = 108.dp,
                                )
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(UpiSpacing.xxs),
                                ) {
                                    if (budget.slices.isEmpty()) {
                                        Text(
                                            text = "No balance left this month.",
                                            style = UpiTheme.typography.callout,
                                            color = colors.textSecondary,
                                        )
                                    } else {
                                        budget.slices.take(6).forEachIndexed { idx, slice ->
                                            val isSelected = selectedSliceIdx == idx
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(UpiRadii.innerTile))
                                                    .background(
                                                        if (isSelected) colors.glassInnerSurface else Color.Transparent
                                                    )
                                                    .clickable {
                                                        selectedSliceIdx = if (isSelected) null else idx
                                                    }
                                                    .padding(horizontal = UpiSpacing.xs, vertical = 3.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(8.dp)
                                                        .clip(CircleShape)
                                                        .background(
                                                            CategoryColorTokens.colorForKey(slice.colorKey, colors.isDark)
                                                        ),
                                                )
                                                Spacer(modifier = Modifier.width(UpiSpacing.xs))
                                                Text(
                                                    text = slice.name,
                                                    style = UpiTheme.typography.callout,
                                                    color = colors.textPrimary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f),
                                                )
                                                Spacer(modifier = Modifier.width(UpiSpacing.xs))
                                                Text(
                                                    text = slice.remaining.format(showPaise = false),
                                                    style = UpiTheme.typography.callout,
                                                    color = colors.textSecondary,
                                                    maxLines = 1,
                                                )
                                            }
                                        }
                                        if (budget.slices.none { !it.isUnallocatedPool }) {
                                            Spacer(modifier = Modifier.height(UpiSpacing.xxs))
                                            Text(
                                                text = "Tap to split into Saving, Rent, Groceries",
                                                style = UpiTheme.typography.caption,
                                                color = colors.textSecondary,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    item(key = "hero") {
                        val spokenHero = "${summary.todayTotal.paise / 100L} rupees spent today, ${summary.paymentCount} payments"
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = UpiSpacing.xs)
                                .semantics(mergeDescendants = true) {
                                    contentDescription = spokenHero
                                },
                        ) {
                            Text(
                                text = "Spent today",
                                style = UpiTheme.typography.callout,
                                color = colors.textSecondary,
                            )
                            Spacer(modifier = Modifier.height(UpiSpacing.xxs))
                            AmountText(
                                amount = displayedHero,
                                mode = AmountDisplayMode.HERO,
                                signed = false,
                            )
                            Spacer(modifier = Modifier.height(UpiSpacing.xxs))
                            Text(
                                text = formatUsualComparison(summary),
                                style = UpiTheme.typography.callout,
                                color = colors.textSecondary,
                            )
                        }
                    }
                }

                // Review banner (only when reviewCount > 0)
                if (summary.reviewCount > 0) {
                    item(key = "review_banner") {
                        ReviewBanner(
                            count = summary.reviewCount,
                            onClick = onOpenReview,
                        )
                    }
                }

                // Optional slim prompt to add monthly initial balance (when not set yet)
                if (!budget.hasInitial) {
                    item(key = "set_monthly_initial_prompt") {
                        GlassSurface(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = onOpenPlanSheet,
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = UpiSpacing.minTouchTarget)
                                    .padding(horizontal = UpiSpacing.cardPadding, vertical = UpiSpacing.sm),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Monthly initial balance",
                                        style = UpiTheme.typography.callout,
                                        color = colors.textPrimary,
                                    )
                                    Text(
                                        text = "Optional · track what's left by category",
                                        style = UpiTheme.typography.caption,
                                        color = colors.textSecondary,
                                    )
                                }
                                Spacer(modifier = Modifier.width(UpiSpacing.sm))
                                Text(
                                    text = "Set",
                                    style = UpiTheme.typography.callout,
                                    color = colors.onAccent,
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(colors.accent)
                                        .padding(horizontal = UpiSpacing.md, vertical = 6.dp),
                                )
                            }
                        }
                    }
                }

                // Quick tag card for newly auto-read untagged debits
                if (state.untaggedTransactions.isNotEmpty()) {
                    item(key = "quick_tag_card") {
                        val newest = state.untaggedTransactions.first()
                        val txn = newest.transaction
                        val payeeDisplay = txn.payeeName?.takeIf { it.isNotBlank() }
                            ?: txn.payeeVpa?.takeIf { it.isNotBlank() }
                            ?: txn.bankCode
                        var showNewInput by remember(txn.id) { mutableStateOf(false) }
                        var newTagName by remember(txn.id) { mutableStateOf("") }

                        GlassSurface(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(UpiSpacing.cardPadding),
                                verticalArrangement = Arrangement.spacedBy(UpiSpacing.sm),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = if (state.untaggedTransactions.size > 1) {
                                            "Tag payment (1 of ${state.untaggedTransactions.size})"
                                        } else {
                                            "Tag payment"
                                        },
                                        style = UpiTheme.typography.caption,
                                        color = colors.textSecondary,
                                    )
                                    Text(
                                        text = "Details",
                                        style = UpiTheme.typography.caption,
                                        color = colors.textPrimary,
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .clickable(role = Role.Button) { onOpenTransaction(txn.id) }
                                            .padding(horizontal = UpiSpacing.xs, vertical = 2.dp),
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = payeeDisplay,
                                        style = UpiTheme.typography.body,
                                        color = colors.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f),
                                    )
                                    Spacer(modifier = Modifier.width(UpiSpacing.sm))
                                    AmountText(
                                        amount = Money(txn.amountPaise),
                                        direction = txn.direction,
                                        mode = AmountDisplayMode.LIST_ITEM,
                                    )
                                }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(UpiSpacing.xs),
                                ) {
                                    state.categories.forEach { cat ->
                                        CategoryChip(
                                            name = cat.name,
                                            colorKey = cat.colorKey,
                                            selected = false,
                                            onClick = { onQuickTag(txn.id, cat.id) },
                                        )
                                    }
                                    CategoryChip(
                                        name = "+ New",
                                        colorKey = "other",
                                        selected = showNewInput,
                                        onClick = { showNewInput = !showNewInput },
                                    )
                                }

                                if (showNewInput) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(UpiSpacing.xs),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        OutlinedTextField(
                                            value = newTagName,
                                            onValueChange = { newTagName = it },
                                            label = { Text("Tag name (e.g. Enjoyment)") },
                                            singleLine = true,
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedTextColor = colors.textPrimary,
                                                unfocusedTextColor = colors.textPrimary,
                                                focusedBorderColor = colors.accent,
                                                unfocusedBorderColor = colors.glassBorderTop,
                                                focusedLabelColor = colors.textPrimary,
                                                unfocusedLabelColor = colors.textSecondary,
                                                cursorColor = colors.accent,
                                            ),
                                            modifier = Modifier.weight(1f),
                                        )
                                        GlassButton(
                                            text = "Tag",
                                            onClick = {
                                                if (onCreateCategoryAndTag(txn.id, newTagName)) {
                                                    newTagName = ""
                                                    showNewInput = false
                                                }
                                            },
                                            primary = true,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // This week summary card (tapping opens Insights)
                item(key = "week_card") {
                    GlassSurface(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = onOpenInsights,
                    ) {
                        Column(
                            modifier = Modifier.padding(UpiSpacing.cardPadding),
                            verticalArrangement = Arrangement.spacedBy(UpiSpacing.sm),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "This week",
                                    style = UpiTheme.typography.headline,
                                    color = colors.textPrimary,
                                )
                                AmountText(
                                    amount = summary.weekTotal,
                                    mode = AmountDisplayMode.SUMMARY,
                                    signed = false,
                                    style = UpiTheme.typography.headline,
                                )
                            }
                            DailySpendBarChart(
                                points = summary.weekSeries,
                                selectedIndex = summary.weekSeries.lastIndex,
                                onSelectIndex = null,
                                chartHeight = 96.dp,
                                showAxisLabels = true,
                            )
                        }
                    }
                }

                // Today's transactions card or empty state
                if (summary.todayTransactions.isEmpty()) {
                    item(key = "empty_today") {
                        GlassSurface(modifier = Modifier.fillMaxWidth()) {
                            EmptyState(
                                icon = UpiIcons.TodayOutline,
                                message = stringResource(R.string.today_empty),
                            )
                        }
                    }
                } else {
                    item(key = "today_list_card") {
                        GlassSurface(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = UpiSpacing.sm, vertical = UpiSpacing.xs),
                            ) {
                                summary.todayTransactions.forEachIndexed { index, row ->
                                    TransactionRow(
                                        item = row,
                                        onClick = { onOpenTransaction(row.transaction.id) },
                                    )
                                    if (index < summary.todayTransactions.lastIndex) {
                                        HorizontalDivider(
                                            modifier = Modifier.padding(horizontal = UpiSpacing.xs),
                                            thickness = 1.dp,
                                            color = colors.glassBorderTop,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun formatUsualComparison(summary: TodaySummary): String {
    val countWord = if (summary.paymentCount == 1) "1 payment" else "${summary.paymentCount} payments"
    if (!summary.hasHistory || summary.usualDayAverage.paise <= 0L) {
        return countWord
    }
    val delta = summary.deltaFromUsual.paise
    return when {
        delta > 0L -> "$countWord, ${Money(delta).format()} more than your usual day"
        delta < 0L -> "$countWord, ${Money(-delta).format()} less than your usual day"
        else -> "$countWord, matching your usual day"
    }
}
