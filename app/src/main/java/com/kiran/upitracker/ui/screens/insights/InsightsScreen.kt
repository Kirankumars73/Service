package com.kiran.upitracker.ui.screens.insights

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kiran.upitracker.domain.usecase.InsightRange
import com.kiran.upitracker.ui.components.AmountDisplayMode
import com.kiran.upitracker.ui.components.AmountText
import com.kiran.upitracker.ui.components.CategoryRingChart
import com.kiran.upitracker.ui.components.DailySpendBarChart
import com.kiran.upitracker.ui.components.SegmentedControl
import com.kiran.upitracker.ui.theme.CategoryColorTokens
import com.kiran.upitracker.ui.theme.GlassSurface
import com.kiran.upitracker.ui.theme.UpiRadii
import com.kiran.upitracker.ui.theme.UpiSpacing
import com.kiran.upitracker.ui.theme.UpiTheme

@Composable
fun InsightsScreen(
    viewModel: InsightsViewModel,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    InsightsContent(
        state = state,
        onSelectRange = viewModel::selectRange,
        onSelectBar = viewModel::selectBar,
        onSelectCategory = viewModel::selectCategory,
        modifier = modifier,
    )
}

@Composable
fun InsightsContent(
    state: InsightsUiState,
    onSelectRange: (InsightRange) -> Unit,
    onSelectBar: (Int) -> Unit,
    onSelectCategory: (Long?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = UpiTheme.colors

    when (state) {
        is InsightsUiState.Loading -> Box(modifier = modifier.fillMaxSize())
        is InsightsUiState.Error -> Box(
            modifier = modifier.fillMaxSize().padding(UpiSpacing.screenHorizontal),
            contentAlignment = Alignment.Center,
        ) {
            Text(text = state.message, style = UpiTheme.typography.body, color = colors.textSecondary)
        }
        is InsightsUiState.Content -> {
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
                item(key = "title") {
                    Text(
                        text = "Insights",
                        style = UpiTheme.typography.title,
                        color = colors.textPrimary,
                    )
                }

                item(key = "range_picker") {
                    SegmentedControl(
                        options = InsightRange.entries,
                        selectedOption = state.range,
                        labelOf = { it.label },
                        onSelect = onSelectRange,
                    )
                }

                item(key = "period_total") {
                    Column(modifier = Modifier.padding(vertical = UpiSpacing.xxs)) {
                        AmountText(
                            amount = state.totalSpend,
                            mode = AmountDisplayMode.SUMMARY,
                            signed = false,
                        )
                        Text(
                            text = state.periodLabel,
                            style = UpiTheme.typography.callout,
                            color = colors.textSecondary,
                        )
                    }
                }

                // Daily bars card
                item(key = "bars_card") {
                    GlassSurface(modifier = Modifier.fillMaxWidth()) {
                        Box(modifier = Modifier.padding(UpiSpacing.cardPadding)) {
                            DailySpendBarChart(
                                points = state.dailySeries,
                                selectedIndex = state.selectedBarIndex,
                                onSelectIndex = onSelectBar,
                                chartHeight = 144.dp,
                            )
                        }
                    }
                }

                // Category breakdown ring + legend
                item(key = "categories_card") {
                    GlassSurface(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(UpiSpacing.cardPadding),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(UpiSpacing.md),
                        ) {
                            CategoryRingChart(
                                categories = state.categories,
                                total = state.totalSpend,
                                selectedCategoryId = state.selectedCategoryId,
                                onSelectCategory = onSelectCategory,
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(UpiSpacing.xs),
                            ) {
                                if (state.categories.isEmpty()) {
                                    Text(
                                        text = "No payments in this period",
                                        style = UpiTheme.typography.callout,
                                        color = colors.textSecondary,
                                    )
                                } else {
                                    state.categories.take(6).forEach { cat ->
                                        val isHighlighted = state.selectedCategoryId == cat.categoryId
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(UpiRadii.innerTile))
                                                .background(
                                                    if (isHighlighted) colors.glassInnerSurface else colors.bgBase.copy(alpha = 0f)
                                                )
                                                .clickable { onSelectCategory(cat.categoryId) }
                                                .padding(horizontal = UpiSpacing.xs, vertical = UpiSpacing.xxs),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(8.dp)
                                                    .clip(CircleShape)
                                                    .background(CategoryColorTokens.colorForKey(cat.colorKey, colors.isDark)),
                                            )
                                            Spacer(modifier = Modifier.width(UpiSpacing.xs))
                                            Text(
                                                text = cat.name,
                                                style = UpiTheme.typography.callout,
                                                color = colors.textPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f),
                                            )
                                            Spacer(modifier = Modifier.width(UpiSpacing.xs))
                                            AmountText(
                                                amount = cat.total,
                                                mode = AmountDisplayMode.SUMMARY,
                                                signed = false,
                                                style = UpiTheme.typography.callout,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Top payees card
                item(key = "top_payees_card") {
                    GlassSurface(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(UpiSpacing.cardPadding),
                            verticalArrangement = Arrangement.spacedBy(UpiSpacing.sm),
                        ) {
                            Text(
                                text = "Top payees",
                                style = UpiTheme.typography.headline,
                                color = colors.textPrimary,
                            )
                            if (state.topPayees.isEmpty()) {
                                Text(
                                    text = "No payments in this period",
                                    style = UpiTheme.typography.callout,
                                    color = colors.textSecondary,
                                )
                            } else {
                                state.topPayees.forEachIndexed { index, payee ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .defaultMinSize(minHeight = 36.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = payee.name,
                                            style = UpiTheme.typography.body,
                                            color = colors.textPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f),
                                        )
                                        Spacer(modifier = Modifier.width(UpiSpacing.sm))
                                        AmountText(
                                            amount = payee.total,
                                            mode = AmountDisplayMode.SUMMARY,
                                            signed = false,
                                            style = UpiTheme.typography.body,
                                        )
                                    }
                                    if (index < state.topPayees.lastIndex) {
                                        HorizontalDivider(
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
