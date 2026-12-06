package com.kiran.upitracker.ui.screens.today

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.kiran.upitracker.data.db.entity.CategoryEntity
import com.kiran.upitracker.domain.model.Money
import com.kiran.upitracker.domain.usecase.MonthlyBudgetOverview
import com.kiran.upitracker.ui.components.CategoryChip
import com.kiran.upitracker.ui.components.GlassButton
import com.kiran.upitracker.ui.components.GlassSheet
import com.kiran.upitracker.ui.components.UpiIcons
import com.kiran.upitracker.ui.theme.UpiRadii
import com.kiran.upitracker.ui.theme.UpiSpacing
import com.kiran.upitracker.ui.theme.UpiTheme
import java.time.format.TextStyle
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MonthlyPlanSheet(
    overview: MonthlyBudgetOverview,
    categories: List<CategoryEntity>,
    onSaveInitial: (String) -> Boolean,
    onClearPlan: () -> Unit,
    onSetAllocation: (Long, String) -> Boolean,
    onRemoveAllocation: (Long) -> Unit,
    onCreateCategoryAndAllocate: (String, String?) -> Boolean,
    onDismiss: () -> Unit,
) {
    val colors = UpiTheme.colors
    val monthTitle = overview.month.month.getDisplayName(TextStyle.FULL, Locale.ENGLISH)

    var initialText by remember(overview.monthKey, overview.initialAmount.paise) {
        mutableStateOf(
            if (overview.hasInitial) overview.initialAmount.formatCsvDecimal().removeSuffix(".00") else ""
        )
    }
    var initialError by remember { mutableStateOf(false) }

    var selectedCategoryId by remember(categories) {
        mutableStateOf(categories.firstOrNull()?.id)
    }
    var creatingNewCategory by remember { mutableStateOf(false) }
    var customCategoryName by remember { mutableStateOf("") }
    var allocAmountText by remember { mutableStateOf("") }
    var allocError by remember { mutableStateOf<String?>(null) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = colors.textPrimary,
        unfocusedTextColor = colors.textPrimary,
        focusedBorderColor = colors.accent,
        unfocusedBorderColor = colors.glassBorderTop,
        focusedLabelColor = colors.textPrimary,
        unfocusedLabelColor = colors.textSecondary,
        cursorColor = colors.accent,
    )

    val suggestedNames = remember(categories) {
        val existingLower = categories.map { it.name.lowercase() }.toSet()
        listOf("Saving", "Rent", "Enjoyment").filter { it.lowercase() !in existingLower }
    }

    GlassSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 560.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(UpiSpacing.sm),
        ) {
            Text(
                text = "$monthTitle plan",
                style = UpiTheme.typography.headline,
                color = colors.textPrimary,
            )
            Text(
                text = "Optional initial amount or salary for $monthTitle.",
                style = UpiTheme.typography.callout,
                color = colors.textSecondary,
            )

            OutlinedTextField(
                value = initialText,
                onValueChange = {
                    initialText = it
                    initialError = false
                },
                label = { Text("Initial amount (INR)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth(),
            )
            if (initialError) {
                Text(
                    text = "Enter a valid amount.",
                    style = UpiTheme.typography.caption,
                    color = colors.textPrimary,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(UpiSpacing.xs),
            ) {
                if (overview.hasInitial) {
                    GlassButton(
                        text = "Clear",
                        onClick = {
                            onClearPlan()
                            onDismiss()
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
                GlassButton(
                    text = if (overview.hasInitial) "Update initial" else "Save initial",
                    onClick = {
                        if (!onSaveInitial(initialText)) {
                            initialError = true
                        }
                    },
                    primary = true,
                    modifier = Modifier.weight(1f),
                )
            }

            if (overview.hasInitial) {
                HorizontalDivider(
                    modifier = Modifier.padding(vertical = UpiSpacing.xs),
                    thickness = 1.dp,
                    color = colors.glassBorderTop,
                )

                Text(
                    text = "Split into categories",
                    style = UpiTheme.typography.headline,
                    color = colors.textPrimary,
                )
                val unalloc = overview.unallocatedInitial
                val unallocText = if (unalloc.paise >= 0L) {
                    "${unalloc.format()} unallocated of ${overview.initialAmount.format()}"
                } else {
                    "Over-allocated by ${Money(-unalloc.paise).format()}"
                }
                Text(
                    text = unallocText,
                    style = UpiTheme.typography.callout,
                    color = colors.textSecondary,
                )

                // Category chips + quick suggestions + "+ New"
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(UpiSpacing.xs),
                ) {
                    categories.forEach { cat ->
                        CategoryChip(
                            name = cat.name,
                            colorKey = cat.colorKey,
                            selected = !creatingNewCategory && selectedCategoryId == cat.id,
                            onClick = {
                                creatingNewCategory = false
                                selectedCategoryId = cat.id
                                allocError = null
                            },
                        )
                    }
                    suggestedNames.forEach { suggested ->
                        CategoryChip(
                            name = "+ $suggested",
                            colorKey = "other",
                            selected = creatingNewCategory && customCategoryName.equals(suggested, ignoreCase = true),
                            onClick = {
                                creatingNewCategory = true
                                customCategoryName = suggested
                                allocError = null
                            },
                        )
                    }
                    CategoryChip(
                        name = "+ New",
                        colorKey = "other",
                        selected = creatingNewCategory && suggestedNames.none { it.equals(customCategoryName, ignoreCase = true) },
                        onClick = {
                            creatingNewCategory = true
                            customCategoryName = ""
                            allocError = null
                        },
                    )
                }

                if (creatingNewCategory) {
                    OutlinedTextField(
                        value = customCategoryName,
                        onValueChange = {
                            customCategoryName = it
                            allocError = null
                        },
                        label = { Text("Category name (e.g. Saving, Rent)") },
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(UpiSpacing.xs),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedTextField(
                        value = allocAmountText,
                        onValueChange = {
                            allocAmountText = it
                            allocError = null
                        },
                        label = { Text("Amount (INR)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        colors = fieldColors,
                        modifier = Modifier.weight(1f),
                    )
                    GlassButton(
                        text = "Add",
                        onClick = {
                            val ok = if (creatingNewCategory) {
                                onCreateCategoryAndAllocate(customCategoryName, allocAmountText)
                            } else {
                                val catId = selectedCategoryId
                                if (catId == null) false else onSetAllocation(catId, allocAmountText)
                            }
                            if (ok) {
                                allocAmountText = ""
                                customCategoryName = ""
                                creatingNewCategory = false
                                allocError = null
                            } else {
                                allocError = "Enter a category and valid amount."
                            }
                        },
                        primary = true,
                    )
                }

                allocError?.let { err ->
                    Text(
                        text = err,
                        style = UpiTheme.typography.caption,
                        color = colors.textPrimary,
                    )
                }

                val allocatedOnly = overview.slices.filter { !it.isUnallocatedPool && it.categoryId != null }
                if (allocatedOnly.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(UpiSpacing.xxs))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(UpiRadii.innerTile))
                            .background(colors.glassInnerSurface)
                            .padding(horizontal = UpiSpacing.sm, vertical = UpiSpacing.xs),
                        verticalArrangement = Arrangement.spacedBy(UpiSpacing.xxs),
                    ) {
                        allocatedOnly.forEachIndexed { idx, slice ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 40.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = slice.name,
                                        style = UpiTheme.typography.callout,
                                        color = colors.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    val sub = if (slice.overspent.paise > 0L) {
                                        "Allocated ${slice.allocated.format()} · Over by ${slice.overspent.format()}"
                                    } else {
                                        "Allocated ${slice.allocated.format()} · ${slice.remaining.format()} left"
                                    }
                                    Text(
                                        text = sub,
                                        style = UpiTheme.typography.caption,
                                        color = colors.textSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                IconButton(
                                    onClick = { slice.categoryId?.let(onRemoveAllocation) },
                                    modifier = Modifier.defaultMinSize(40.dp, 40.dp),
                                ) {
                                    Icon(
                                        imageVector = UpiIcons.Close,
                                        contentDescription = "Remove ${slice.name}",
                                        tint = colors.textSecondary,
                                    )
                                }
                            }
                            if (idx < allocatedOnly.lastIndex) {
                                HorizontalDivider(thickness = 1.dp, color = colors.glassBorderTop)
                            }
                        }
                    }
                }
            }
        }
    }
}
