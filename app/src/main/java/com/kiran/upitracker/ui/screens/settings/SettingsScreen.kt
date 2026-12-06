package com.kiran.upitracker.ui.screens.settings

import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kiran.upitracker.BuildConfig
import com.kiran.upitracker.R
import com.kiran.upitracker.domain.model.ThemeMode
import com.kiran.upitracker.ui.components.CategoryChip
import com.kiran.upitracker.ui.components.GlassButton
import com.kiran.upitracker.ui.components.SegmentedControl
import com.kiran.upitracker.ui.components.UpiIcons
import com.kiran.upitracker.ui.theme.GlassSurface
import com.kiran.upitracker.ui.theme.UpiRadii
import com.kiran.upitracker.ui.theme.UpiSpacing
import com.kiran.upitracker.ui.theme.UpiTheme
import java.time.LocalDate

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onBack: () -> Unit,
    onOpenReliabilityHelp: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv"),
    ) { uri ->
        if (uri != null) {
            viewModel.exportCsv(uri)
        }
    }

    SettingsContent(
        state = state,
        onBack = onBack,
        onToggleBank = viewModel::toggleBank,
        onAddRule = viewModel::addRule,
        onDeleteRule = viewModel::deleteRule,
        onThemeChange = viewModel::setThemeMode,
        onReduceTransparencyChange = viewModel::setReduceTransparency,
        onShowCreditsChange = viewModel::setShowCredits,
        onRunBackfill = viewModel::runBackfillNow,
        onExportCsv = {
            exportLauncher.launch("upi-expenses-${LocalDate.now()}.csv")
        },
        onOpenNotificationAccess = {
            context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
        },
        onOpenReliabilityHelp = onOpenReliabilityHelp,
        onDeleteAllData = viewModel::deleteAllData,
        onClearBanner = viewModel::clearBanner,
        modifier = modifier,
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsContent(
    state: SettingsUiState,
    onBack: () -> Unit,
    onToggleBank: (String, Boolean) -> Unit,
    onAddRule: (String, Long) -> Unit,
    onDeleteRule: (Long) -> Unit,
    onThemeChange: (ThemeMode) -> Unit,
    onReduceTransparencyChange: (Boolean) -> Unit,
    onShowCreditsChange: (Boolean) -> Unit,
    onRunBackfill: () -> Unit,
    onExportCsv: () -> Unit,
    onOpenNotificationAccess: () -> Unit,
    onOpenReliabilityHelp: () -> Unit,
    onDeleteAllData: () -> Unit,
    onClearBanner: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = UpiTheme.colors
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var newRulePattern by remember { mutableStateOf("") }
    var newRuleCategoryId by remember { mutableStateOf<Long?>(null) }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = colors.glassFillStrong,
            titleContentColor = colors.textPrimary,
            textContentColor = colors.textSecondary,
            title = { Text("Delete all data") },
            text = { Text(stringResource(R.string.delete_all_prompt)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteAllData()
                    }
                ) {
                    Text(stringResource(R.string.delete_all_action), color = colors.textPrimary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Cancel", color = colors.textSecondary)
                }
            },
        )
    }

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
        item(key = "settings_header") {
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
                    text = "Settings",
                    style = UpiTheme.typography.title,
                    color = colors.textPrimary,
                )
            }
        }

        state.statusBanner?.let { msg ->
            item(key = "status_banner") {
                GlassSurface(modifier = Modifier.fillMaxWidth(), onClick = onClearBanner) {
                    Text(
                        text = msg,
                        style = UpiTheme.typography.callout,
                        color = colors.positive,
                        modifier = Modifier.padding(UpiSpacing.cardPadding),
                    )
                }
            }
        }

        // Theme and Reduce transparency
        item(key = "appearance") {
            GlassSurface(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(UpiSpacing.cardPadding),
                    verticalArrangement = Arrangement.spacedBy(UpiSpacing.sm),
                ) {
                    Text(
                        text = "Appearance",
                        style = UpiTheme.typography.headline,
                        color = colors.textPrimary,
                    )
                    SegmentedControl(
                        options = ThemeMode.entries,
                        selectedOption = state.settings.themeMode,
                        labelOf = { mode ->
                            when (mode) {
                                ThemeMode.SYSTEM -> "System"
                                ThemeMode.DARK -> "Dark"
                                ThemeMode.LIGHT -> "Light"
                            }
                        },
                        onSelect = onThemeChange,
                    )
                    SettingsSwitchRow(
                        title = "Reduce transparency",
                        subtitle = "Uses solid frosted surfaces instead of backdrop blur.",
                        checked = state.settings.reduceTransparency,
                        onCheckedChange = onReduceTransparencyChange,
                    )
                    SettingsSwitchRow(
                        title = "Track UPI credits",
                        subtitle = "Also save incoming UPI transfers alongside spending.",
                        checked = state.settings.showCredits,
                        onCheckedChange = onShowCreditsChange,
                    )
                }
            }
        }

        // Bank sender allowlist
        item(key = "banks") {
            GlassSurface(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(UpiSpacing.cardPadding),
                    verticalArrangement = Arrangement.spacedBy(UpiSpacing.sm),
                ) {
                    Text(
                        text = "Banks",
                        style = UpiTheme.typography.headline,
                        color = colors.textPrimary,
                    )
                    if (state.allBanksDisabledWarning) {
                        Text(
                            text = "All banks are off. No new SMS payments will be captured.",
                            style = UpiTheme.typography.callout,
                            color = colors.attention,
                        )
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(UpiSpacing.xs),
                        verticalArrangement = Arrangement.spacedBy(UpiSpacing.xs),
                    ) {
                        state.banks.forEach { bank ->
                            CategoryChip(
                                name = bank.displayName,
                                colorKey = if (bank.enabled) "bills" else "other",
                                selected = bank.enabled,
                                onClick = { onToggleBank(bank.code, !bank.enabled) },
                            )
                        }
                    }
                }
            }
        }

        // Categories and user merchant rules
        item(key = "rules") {
            val userRules = state.rules.filter { it.isUserRule }
            GlassSurface(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(UpiSpacing.cardPadding),
                    verticalArrangement = Arrangement.spacedBy(UpiSpacing.sm),
                ) {
                    Text(
                        text = "Categories and rules",
                        style = UpiTheme.typography.headline,
                        color = colors.textPrimary,
                    )
                    OutlinedTextField(
                        value = newRulePattern,
                        onValueChange = { newRulePattern = it },
                        label = { Text("Payee keyword (e.g. swiggy)") },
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
                        modifier = Modifier.fillMaxWidth(),
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(UpiSpacing.xs),
                        verticalArrangement = Arrangement.spacedBy(UpiSpacing.xs),
                    ) {
                        state.categories.forEach { cat ->
                            CategoryChip(
                                name = cat.name,
                                colorKey = cat.colorKey,
                                selected = newRuleCategoryId == cat.id,
                                onClick = { newRuleCategoryId = cat.id },
                            )
                        }
                    }
                    GlassButton(
                        text = "Save rule",
                        onClick = {
                            val catId = newRuleCategoryId ?: state.categories.firstOrNull()?.id
                            if (newRulePattern.isNotBlank() && catId != null) {
                                onAddRule(newRulePattern, catId)
                                newRulePattern = ""
                            }
                        },
                    )
                    if (userRules.isNotEmpty()) {
                        userRules.forEach { rule ->
                            val catName = state.categories.firstOrNull { it.id == rule.categoryId }?.name ?: "Other"
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(UpiRadii.innerTile))
                                    .background(colors.glassInnerSurface)
                                    .padding(horizontal = UpiSpacing.sm, vertical = UpiSpacing.xs),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "${rule.pattern} → $catName",
                                    style = UpiTheme.typography.callout,
                                    color = colors.textPrimary,
                                )
                                IconButton(onClick = { onDeleteRule(rule.id) }) {
                                    Icon(
                                        imageVector = UpiIcons.Delete,
                                        contentDescription = "Delete rule",
                                        tint = colors.textSecondary,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Data & Background Reliability
        item(key = "data_tools") {
            GlassSurface(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(UpiSpacing.cardPadding),
                    verticalArrangement = Arrangement.spacedBy(UpiSpacing.sm),
                ) {
                    Text(
                        text = "Data and reliability",
                        style = UpiTheme.typography.headline,
                        color = colors.textPrimary,
                    )
                    GlassButton(
                        text = if (state.backfillProgress.isRunning) {
                            "Importing (${state.backfillProgress.saved} saved)"
                        } else {
                            "Import last 30 days from SMS"
                        },
                        onClick = onRunBackfill,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    GlassButton(
                        text = "Export as CSV",
                        onClick = onExportCsv,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    GlassButton(
                        text = "Payee enricher (notification access)",
                        onClick = onOpenNotificationAccess,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    GlassButton(
                        text = "Background reliability help",
                        onClick = onOpenReliabilityHelp,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    GlassButton(
                        text = "Delete all data",
                        onClick = { showDeleteConfirm = true },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }

        if (BuildConfig.DEBUG && state.debugLogs.isNotEmpty()) {
            item(key = "debug_logs") {
                GlassSurface(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(UpiSpacing.cardPadding),
                        verticalArrangement = Arrangement.spacedBy(UpiSpacing.xs),
                    ) {
                        Text(
                            text = "Debug ingestion log (redacted)",
                            style = UpiTheme.typography.headline,
                            color = colors.textPrimary,
                        )
                        state.debugLogs.take(20).forEach { entry ->
                            Text(
                                text = "${entry.bankCode} · ${entry.outcome} · ${entry.reason}",
                                style = UpiTheme.typography.caption,
                                color = colors.textSecondary,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val colors = UpiTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = UpiSpacing.minTouchTarget),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = UpiTheme.typography.body, color = colors.textPrimary)
            Text(text = subtitle, style = UpiTheme.typography.caption, color = colors.textSecondary)
        }
        Spacer(modifier = Modifier.width(UpiSpacing.sm))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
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

@Composable
fun BackgroundReliabilityHelpScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = UpiTheme.colors
    val context = LocalContext.current
    val brand = remember { Build.MANUFACTURER.orEmpty() }

    val guides = remember {
        listOf(
            "Xiaomi / Redmi / Poco (MIUI / HyperOS)" to "App info → Autostart → Enable. Battery saver → No restrictions. Lock the app in Recents if needed.",
            "Samsung (One UI)" to "Settings → Battery → Background usage limits → Never auto sleeping apps → Add UPI Tracker. App info → Battery → Unrestricted.",
            "OnePlus / Oppo / Realme (ColorOS / OxygenOS)" to "App info → Battery usage → Allow background activity & Allow auto-launch.",
            "Vivo / iQOO (Funtouch OS)" to "iManager → App manager → Autostart → Enable. Battery → High background power consumption → Allow.",
            "Pixel / Stock Android" to "App info → App battery usage → Unrestricted.",
            "Duplicate note" to "Two separate payments of the exact same amount to the same payee within the same minute without a UPI reference collapse into one.",
        )
    }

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
        item(key = "help_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack, modifier = Modifier.defaultMinSize(48.dp, 48.dp)) {
                    Icon(imageVector = UpiIcons.Back, contentDescription = "Back", tint = colors.textPrimary)
                }
                Spacer(modifier = Modifier.width(UpiSpacing.xs))
                Text(
                    text = "Background reliability",
                    style = UpiTheme.typography.title,
                    color = colors.textPrimary,
                )
            }
        }

        item(key = "device_brand") {
            GlassSurface(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(UpiSpacing.cardPadding),
                    verticalArrangement = Arrangement.spacedBy(UpiSpacing.sm),
                ) {
                    Text(
                        text = if (brand.isNotBlank()) "Your device: $brand" else "Battery optimization",
                        style = UpiTheme.typography.headline,
                        color = colors.textPrimary,
                    )
                    Text(
                        text = "Allow unrestricted battery usage so bank SMS alerts are captured even when the app is closed.",
                        style = UpiTheme.typography.body,
                        color = colors.textSecondary,
                    )
                    GlassButton(
                        text = "Open app battery settings",
                        onClick = {
                            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                data = android.net.Uri.fromParts("package", context.packageName, null)
                            }
                            context.startActivity(intent)
                        },
                        primary = true,
                    )
                }
            }
        }

        guides.forEach { (title, steps) ->
            item(key = title) {
                GlassSurface(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(UpiSpacing.cardPadding),
                        verticalArrangement = Arrangement.spacedBy(UpiSpacing.xs),
                    ) {
                        Text(text = title, style = UpiTheme.typography.headline, color = colors.textPrimary)
                        Text(text = steps, style = UpiTheme.typography.callout, color = colors.textSecondary)
                    }
                }
            }
        }
    }
}
