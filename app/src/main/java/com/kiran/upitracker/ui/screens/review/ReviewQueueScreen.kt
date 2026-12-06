package com.kiran.upitracker.ui.screens.review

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kiran.upitracker.R
import com.kiran.upitracker.data.db.entity.CategoryEntity
import com.kiran.upitracker.ui.components.CategoryChip
import com.kiran.upitracker.ui.components.EmptyState
import com.kiran.upitracker.ui.components.GlassButton
import com.kiran.upitracker.ui.components.UpiIcons
import com.kiran.upitracker.ui.theme.GlassSurface
import com.kiran.upitracker.ui.theme.UpiRadii
import com.kiran.upitracker.ui.theme.UpiSpacing
import com.kiran.upitracker.ui.theme.UpiTheme

@Composable
fun ReviewQueueScreen(
    viewModel: ReviewQueueViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    ReviewQueueContent(
        state = state,
        onBack = onBack,
        onSaveItem = { draft, amount, payee, catId ->
            viewModel.saveAsPayment(
                rawMessageId = draft.raw.id,
                amountText = amount,
                payeeText = payee,
                vpaText = draft.extractedVpa,
                accountLast4 = draft.extractedAccountLast4,
                categoryId = catId,
            )
        },
        onIgnoreItem = { viewModel.ignore(it.raw.id) },
        modifier = modifier,
    )
}

@Composable
fun ReviewQueueContent(
    state: ReviewQueueUiState,
    onBack: () -> Unit,
    onSaveItem: (ReviewItemDraft, String, String, Long?) -> Boolean,
    onIgnoreItem: (ReviewItemDraft) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = UpiTheme.colors

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentPadding = PaddingValues(
            horizontal = UpiSpacing.screenHorizontal,
            vertical = UpiSpacing.sm,
        ),
        verticalArrangement = Arrangement.spacedBy(UpiSpacing.cardGap),
    ) {
        item(key = "review_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.defaultMinSize(48.dp, 48.dp),
                ) {
                    Icon(
                        imageVector = UpiIcons.Back,
                        contentDescription = "Back",
                        tint = colors.textPrimary,
                    )
                }
                Spacer(modifier = Modifier.width(UpiSpacing.xs))
                Text(
                    text = "Needs review",
                    style = UpiTheme.typography.title,
                    color = colors.textPrimary,
                )
            }
        }

        if (state.items.isEmpty()) {
            item(key = "review_empty") {
                GlassSurface(modifier = Modifier.fillMaxWidth()) {
                    EmptyState(
                        icon = UpiIcons.Check,
                        message = "All bank alerts have been reviewed.",
                    )
                }
            }
        } else {
            items(
                items = state.items,
                key = { "review_${it.raw.id}" },
            ) { draft ->
                ReviewItemCard(
                    draft = draft,
                    categories = state.categories,
                    onSave = { amount, payee, catId -> onSaveItem(draft, amount, payee, catId) },
                    onIgnore = { onIgnoreItem(draft) },
                )
            }
        }
    }
}

@Composable
private fun ReviewItemCard(
    draft: ReviewItemDraft,
    categories: List<CategoryEntity>,
    onSave: (String, String, Long?) -> Boolean,
    onIgnore: () -> Unit,
) {
    val colors = UpiTheme.colors
    var amountText by remember(draft.raw.id) { mutableStateOf(draft.extractedAmountText) }
    var payeeText by remember(draft.raw.id) { mutableStateOf(draft.extractedPayee) }
    var selectedCategoryId by remember(draft.raw.id) { mutableStateOf<Long?>(null) }
    var showAmountError by remember(draft.raw.id) { mutableStateOf(false) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = colors.textPrimary,
        unfocusedTextColor = colors.textPrimary,
        focusedBorderColor = colors.accent,
        unfocusedBorderColor = if (draft.missingAmount) colors.textPrimary else colors.glassBorderTop,
        focusedLabelColor = colors.textPrimary,
        unfocusedLabelColor = colors.textSecondary,
        cursorColor = colors.accent,
    )

    GlassSurface(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(UpiSpacing.cardPadding),
            verticalArrangement = Arrangement.spacedBy(UpiSpacing.sm),
        ) {
            Text(
                text = draft.raw.bankCode,
                style = UpiTheme.typography.callout,
                color = colors.textPrimary,
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(UpiRadii.innerTile))
                    .background(colors.glassInnerSurface)
                    .padding(UpiSpacing.sm),
            ) {
                Text(
                    text = draft.raw.body.orEmpty(),
                    style = UpiTheme.typography.callout,
                    color = colors.textPrimary,
                )
            }

            if (draft.missingAmount || showAmountError) {
                Text(
                    text = stringResource(R.string.review_item_missing_amount),
                    style = UpiTheme.typography.caption,
                    color = colors.attention,
                )
            }

            OutlinedTextField(
                value = amountText,
                onValueChange = {
                    amountText = it
                    showAmountError = false
                },
                label = { Text("Amount (INR)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth(),
            )

            OutlinedTextField(
                value = payeeText,
                onValueChange = { payeeText = it },
                label = { Text("Payee") },
                singleLine = true,
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth(),
            )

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
                        selected = selectedCategoryId == cat.id,
                        onClick = { selectedCategoryId = cat.id },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(UpiSpacing.xs),
            ) {
                GlassButton(
                    text = "Not a payment",
                    onClick = onIgnore,
                    modifier = Modifier.weight(1f),
                )
                GlassButton(
                    text = "Save as payment",
                    onClick = {
                        val ok = onSave(amountText, payeeText, selectedCategoryId)
                        if (!ok) showAmountError = true
                    },
                    primary = true,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}
