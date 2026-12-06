package com.kiran.upitracker.ui.screens.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kiran.upitracker.domain.model.Money
import com.kiran.upitracker.ui.components.AmountDisplayMode
import com.kiran.upitracker.ui.components.AmountText
import com.kiran.upitracker.ui.components.CategoryChip
import com.kiran.upitracker.ui.components.GlassButton
import com.kiran.upitracker.ui.components.GlassSheet
import com.kiran.upitracker.ui.components.UpiIcons
import com.kiran.upitracker.ui.theme.UpiRadii
import com.kiran.upitracker.ui.theme.UpiSpacing
import com.kiran.upitracker.ui.theme.UpiTheme
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionDetailSheet(
    transactionId: Long,
    viewModel: TransactionDetailViewModel,
    onDismiss: () -> Unit,
) {
    LaunchedEffect(transactionId) {
        viewModel.load(transactionId)
    }
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(state.deleted) {
        if (state.deleted) {
            onDismiss()
        }
    }

    val item = state.item ?: return
    val txn = item.transaction
    val colors = UpiTheme.colors
    val context = LocalContext.current

    var editing by remember(txn.id) { mutableStateOf(false) }
    var amountField by remember(txn.id, txn.amountPaise) {
        mutableStateOf(Money(txn.amountPaise).formatCsvDecimal())
    }
    var payeeField by remember(txn.id, txn.payeeName) {
        mutableStateOf(txn.payeeName.orEmpty())
    }
    var noteField by remember(txn.id, txn.note) {
        mutableStateOf(txn.note.orEmpty())
    }
    var copiedFeedback by remember { mutableStateOf(false) }
    var showNewCategory by remember(txn.id) { mutableStateOf(false) }
    var newCategoryName by remember(txn.id) { mutableStateOf("") }

    val dateTimeText = remember(txn.occurredAt) {
        Instant.ofEpochMilli(txn.occurredAt)
            .atZone(ZoneId.systemDefault())
            .format(DateTimeFormatter.ofPattern("EEE, d MMM yyyy · h:mm a", Locale.ENGLISH))
    }

    val payeeDisplay = txn.payeeName?.takeIf { it.isNotBlank() }
        ?: txn.payeeVpa?.takeIf { it.isNotBlank() }
        ?: txn.bankCode

    GlassSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(UpiSpacing.sm),
        ) {
            // Exact amount (always shows paise)
            AmountText(
                amount = Money(txn.amountPaise),
                direction = txn.direction,
                mode = AmountDisplayMode.EXACT,
            )

            Text(
                text = payeeDisplay,
                style = UpiTheme.typography.headline,
                color = colors.textPrimary,
            )

            Text(
                text = dateTimeText,
                style = UpiTheme.typography.callout,
                color = colors.textSecondary,
            )

            // Category picker chips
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
                        selected = txn.categoryId == cat.id,
                        onClick = {
                            showNewCategory = false
                            viewModel.selectCategory(cat.id)
                        },
                    )
                }
                CategoryChip(
                    name = "+ New",
                    colorKey = "other",
                    selected = showNewCategory,
                    onClick = { showNewCategory = !showNewCategory },
                )
            }

            if (showNewCategory) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(UpiSpacing.xs),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedTextField(
                        value = newCategoryName,
                        onValueChange = { newCategoryName = it },
                        label = { Text("New tag (e.g. Enjoyment)") },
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
                            if (viewModel.createAndSelectCategory(newCategoryName)) {
                                newCategoryName = ""
                                showNewCategory = false
                            }
                        },
                        primary = true,
                    )
                }
            }

            // "Always use this category for <payee>" toggle after changing category
            if (state.offerAlwaysRuleForCategoryId != null && (!txn.payeeName.isNullOrBlank() || !txn.payeeVpa.isNullOrBlank())) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(UpiRadii.innerTile))
                        .background(colors.glassInnerSurface)
                        .padding(horizontal = UpiSpacing.md, vertical = UpiSpacing.xs),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Always use this category for $payeeDisplay",
                        style = UpiTheme.typography.callout,
                        color = colors.textPrimary,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(modifier = Modifier.width(UpiSpacing.xs))
                    Switch(
                        checked = state.alwaysUseRuleChecked,
                        onCheckedChange = viewModel::toggleAlwaysUseCategory,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = colors.onAccent,
                            checkedTrackColor = colors.accent,
                            checkedBorderColor = colors.accent,
                            uncheckedThumbColor = colors.textSecondary,
                            uncheckedTrackColor = colors.glassInnerSurface,
                            uncheckedBorderColor = colors.glassBorderTop,
                        ),
                    )
                }
            }

            // Bank + Account last 4 + UPI Ref
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(UpiRadii.innerTile))
                    .background(colors.glassInnerSurface)
                    .padding(UpiSpacing.md),
                verticalArrangement = Arrangement.spacedBy(UpiSpacing.xs),
            ) {
                val accountDisplay = txn.accountLast4?.let { "${txn.bankCode} · •••• $it" } ?: txn.bankCode
                Text(
                    text = accountDisplay,
                    style = UpiTheme.typography.callout,
                    color = colors.textPrimary,
                )
                if (!txn.payeeVpa.isNullOrBlank()) {
                    Text(
                        text = txn.payeeVpa,
                        style = UpiTheme.typography.caption,
                        color = colors.textSecondary,
                    )
                }
                if (!txn.upiRef.isNullOrBlank()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = if (copiedFeedback) "Copied ${txn.upiRef}" else "UPI Ref ${txn.upiRef}",
                            style = UpiTheme.typography.caption,
                            color = colors.textSecondary,
                        )
                        IconButton(
                            onClick = {
                                val clipboard = context.getSystemService(android.content.ClipboardManager::class.java)
                                clipboard?.setPrimaryClip(
                                    android.content.ClipData.newPlainText("UPI Reference", txn.upiRef)
                                )
                                copiedFeedback = true
                            },
                            modifier = Modifier.defaultMinSize(48.dp, 48.dp),
                        ) {
                            Icon(
                                imageVector = UpiIcons.Copy,
                                contentDescription = "Copy UPI reference",
                                tint = colors.textPrimary,
                            )
                        }
                    }
                }
            }

            if (editing) {
                val fieldColors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = colors.textPrimary,
                    unfocusedTextColor = colors.textPrimary,
                    focusedBorderColor = colors.accent,
                    unfocusedBorderColor = colors.glassBorderTop,
                    focusedLabelColor = colors.textPrimary,
                    unfocusedLabelColor = colors.textSecondary,
                    cursorColor = colors.accent,
                )
                OutlinedTextField(
                    value = amountField,
                    onValueChange = { amountField = it },
                    label = { Text("Amount") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = payeeField,
                    onValueChange = { payeeField = it },
                    label = { Text("Payee") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = noteField,
                    onValueChange = { noteField = it },
                    label = { Text("Note") },
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth(),
                )
                state.editError?.let { err ->
                    Text(
                        text = err,
                        style = UpiTheme.typography.caption,
                        color = colors.attention,
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(UpiSpacing.xs),
                ) {
                    GlassButton(
                        text = "Cancel",
                        onClick = {
                            amountField = Money(txn.amountPaise).formatCsvDecimal()
                            payeeField = txn.payeeName.orEmpty()
                            noteField = txn.note.orEmpty()
                            viewModel.clearEditError()
                            editing = false
                        },
                        modifier = Modifier.weight(1f),
                    )
                    GlassButton(
                        text = "Save",
                        onClick = {
                            if (viewModel.saveEdits(amountField, payeeField, noteField)) {
                                editing = false
                            }
                        },
                        primary = true,
                        modifier = Modifier.weight(1f),
                    )
                }
            } else {
                if (!txn.note.isNullOrBlank()) {
                    Text(
                        text = txn.note,
                        style = UpiTheme.typography.body,
                        color = colors.textSecondary,
                    )
                }
                Spacer(modifier = Modifier.height(UpiSpacing.xxs))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(UpiSpacing.xs),
                ) {
                    GlassButton(
                        text = "Edit",
                        onClick = { editing = true },
                        modifier = Modifier.weight(1f),
                    )
                    GlassButton(
                        text = "Delete",
                        onClick = viewModel::delete,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}
