package com.kiran.upitracker.ui.screens.activity

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kiran.upitracker.R
import com.kiran.upitracker.ui.components.AmountDisplayMode
import com.kiran.upitracker.ui.components.AmountText
import com.kiran.upitracker.ui.components.CategoryChip
import com.kiran.upitracker.ui.components.EmptyState
import com.kiran.upitracker.ui.components.GlassButton
import com.kiran.upitracker.ui.components.TransactionRow
import com.kiran.upitracker.ui.components.UpiIcons
import com.kiran.upitracker.ui.theme.GlassSurface
import com.kiran.upitracker.ui.theme.UpiRadii
import com.kiran.upitracker.ui.theme.UpiSpacing
import com.kiran.upitracker.ui.theme.UpiTheme
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun ActivityScreen(
    viewModel: ActivityViewModel,
    onOpenTransaction: (Long) -> Unit,
    onOpenReview: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    val deletedTxn = (state as? ActivityUiState.Content)?.lastDeleted
    LaunchedEffect(deletedTxn?.id) {
        if (deletedTxn != null) {
            val res = snackbarHostState.showSnackbar(
                message = "Deleted",
                actionLabel = "Undo",
                duration = SnackbarDuration.Short,
            )
            if (res == SnackbarResult.ActionPerformed) {
                viewModel.undoDelete()
            } else {
                viewModel.clearDeletedBanner()
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        ActivityContent(
            state = state,
            onQueryChange = viewModel::setQuery,
            onSelectFilter = viewModel::setFilter,
            onOpenTransaction = onOpenTransaction,
            onDeleteTransaction = viewModel::deleteTransaction,
            onOpenReview = onOpenReview,
        )

        val colors = UpiTheme.colors
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = UpiSpacing.tabBarHeight + UpiSpacing.xl),
        ) { data ->
            Snackbar(
                snackbarData = data,
                containerColor = colors.accent,
                contentColor = colors.onAccent,
                actionColor = colors.onAccent,
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ActivityContent(
    state: ActivityUiState,
    onQueryChange: (String) -> Unit,
    onSelectFilter: (ActivityFilter) -> Unit,
    onOpenTransaction: (Long) -> Unit,
    onDeleteTransaction: (Long) -> Unit,
    onOpenReview: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = UpiTheme.colors

    when (state) {
        is ActivityUiState.Loading -> Box(modifier = modifier.fillMaxSize())
        is ActivityUiState.Error -> Box(
            modifier = modifier.fillMaxSize().padding(UpiSpacing.screenHorizontal),
            contentAlignment = Alignment.Center,
        ) {
            Text(text = state.message, style = UpiTheme.typography.body, color = colors.textSecondary)
        }
        is ActivityUiState.Content -> {
            val dayFmt = remember { DateTimeFormatter.ofPattern("EEE, d MMM", Locale.ENGLISH) }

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
                item(key = "activity_title") {
                    Text(
                        text = "Activity",
                        style = UpiTheme.typography.title,
                        color = colors.textPrimary,
                    )
                }

                // Search pill
                item(key = "search_bar") {
                    GlassSurface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(UpiRadii.innerTile),
                        cornerRadius = UpiRadii.innerTile,
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = UpiSpacing.minTouchTarget)
                                .padding(horizontal = UpiSpacing.md),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = UpiIcons.Search,
                                contentDescription = null,
                                tint = colors.textSecondary,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.width(UpiSpacing.sm))
                            Box(modifier = Modifier.weight(1f)) {
                                if (state.query.isEmpty()) {
                                    Text(
                                        text = "Search payees or notes",
                                        style = UpiTheme.typography.body,
                                        color = colors.textTertiary,
                                    )
                                }
                                BasicTextField(
                                    value = state.query,
                                    onValueChange = onQueryChange,
                                    singleLine = true,
                                    textStyle = UpiTheme.typography.body.copy(color = colors.textPrimary),
                                    cursorBrush = SolidColor(colors.accent),
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                            if (state.query.isNotEmpty()) {
                                IconButton(
                                    onClick = { onQueryChange("") },
                                    modifier = Modifier.size(36.dp),
                                ) {
                                    Icon(
                                        imageVector = UpiIcons.Close,
                                        contentDescription = "Clear search",
                                        tint = colors.textSecondary,
                                    )
                                }
                            }
                        }
                    }
                }

                // Filter chips
                item(key = "filter_chips") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(UpiSpacing.xs),
                    ) {
                        ActivityFilter.entries.forEach { filter ->
                            val label = if (filter == ActivityFilter.NEEDS_REVIEW && state.reviewCount > 0) {
                                "${filter.label} (${state.reviewCount})"
                            } else {
                                filter.label
                            }
                            CategoryChip(
                                name = label,
                                colorKey = if (filter == ActivityFilter.NEEDS_REVIEW) "food" else "other",
                                selected = state.filter == filter,
                                onClick = { onSelectFilter(filter) },
                            )
                        }
                    }
                }

                if (state.filter == ActivityFilter.NEEDS_REVIEW) {
                    if (state.reviewItems.isEmpty()) {
                        item(key = "no_review_items") {
                            GlassSurface(modifier = Modifier.fillMaxWidth()) {
                                EmptyState(
                                    icon = UpiIcons.Check,
                                    message = "No messages waiting for review.",
                                )
                            }
                        }
                    } else {
                        item(key = "open_review_queue") {
                            GlassSurface(modifier = Modifier.fillMaxWidth()) {
                                Column(
                                    modifier = Modifier.padding(UpiSpacing.cardPadding),
                                    verticalArrangement = Arrangement.spacedBy(UpiSpacing.sm),
                                ) {
                                    Text(
                                        text = "${state.reviewItems.size} messages need your review",
                                        style = UpiTheme.typography.headline,
                                        color = colors.textPrimary,
                                    )
                                    Text(
                                        text = "Add any missing fields or mark non-payments as ignored.",
                                        style = UpiTheme.typography.callout,
                                        color = colors.textSecondary,
                                    )
                                    GlassButton(
                                        text = "Review now",
                                        onClick = onOpenReview,
                                        primary = true,
                                    )
                                }
                            }
                        }
                    }
                } else if (state.dayGroups.isEmpty()) {
                    item(key = "activity_empty") {
                        GlassSurface(modifier = Modifier.fillMaxWidth()) {
                            EmptyState(
                                icon = UpiIcons.ActivityOutline,
                                message = if (state.query.isNotBlank()) {
                                    "No payments match \"${state.query}\"."
                                } else {
                                    stringResource(R.string.activity_empty)
                                },
                            )
                        }
                    }
                } else {
                    state.dayGroups.forEach { group ->
                        stickyHeader(key = "header_${group.date}") {
                            GlassSurface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(UpiRadii.innerTile),
                                cornerRadius = UpiRadii.innerTile,
                                strong = true,
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = UpiSpacing.md, vertical = UpiSpacing.xs),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = group.date.format(dayFmt),
                                        style = UpiTheme.typography.callout,
                                        color = colors.textPrimary,
                                    )
                                    AmountText(
                                        amount = group.dayDebitTotal,
                                        mode = AmountDisplayMode.SUMMARY,
                                        signed = false,
                                        style = UpiTheme.typography.callout,
                                    )
                                }
                            }
                        }

                        items(
                            items = group.items,
                            key = { "txn_${it.transaction.id}" },
                        ) { row ->
                            val dismissState = rememberSwipeToDismissBoxState()
                            LaunchedEffect(dismissState.currentValue) {
                                if (dismissState.currentValue == SwipeToDismissBoxValue.EndToStart) {
                                    onDeleteTransaction(row.transaction.id)
                                }
                            }

                            SwipeToDismissBox(
                                state = dismissState,
                                enableDismissFromStartToEnd = false,
                                backgroundContent = {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clip(RoundedCornerShape(UpiRadii.innerTile))
                                            .background(colors.glassInnerSurface)
                                            .padding(horizontal = UpiSpacing.md),
                                        contentAlignment = Alignment.CenterEnd,
                                    ) {
                                        Icon(
                                            imageVector = UpiIcons.Delete,
                                            contentDescription = "Delete",
                                            tint = colors.textPrimary,
                                        )
                                    }
                                },
                            ) {
                                GlassSurface(
                                    modifier = Modifier.fillMaxWidth(),
                                    cornerRadius = UpiRadii.innerTile,
                                ) {
                                    Box(modifier = Modifier.padding(horizontal = UpiSpacing.sm)) {
                                        TransactionRow(
                                            item = row,
                                            onClick = { onOpenTransaction(row.transaction.id) },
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
