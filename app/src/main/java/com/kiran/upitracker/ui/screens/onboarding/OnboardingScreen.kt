package com.kiran.upitracker.ui.screens.onboarding

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kiran.upitracker.R
import com.kiran.upitracker.ui.components.CategoryChip
import com.kiran.upitracker.ui.components.GlassButton
import com.kiran.upitracker.ui.theme.GlassSurface
import com.kiran.upitracker.ui.theme.UpiSpacing
import com.kiran.upitracker.ui.theme.UpiTheme

@Composable
fun OnboardingScreen(
    viewModel: OnboardingViewModel,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner, state.step) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME && state.step == OnboardingStep.PERMISSION) {
                val hasReceive = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.RECEIVE_SMS,
                ) == PackageManager.PERMISSION_GRANTED
                val hasRead = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.READ_SMS,
                ) == PackageManager.PERMISSION_GRANTED
                if (hasReceive || hasRead) {
                    viewModel.onPermissionGranted()
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) { grants ->
        val receiveGranted = grants[Manifest.permission.RECEIVE_SMS] == true
        val readGranted = grants[Manifest.permission.READ_SMS] == true
        if (receiveGranted || readGranted) {
            viewModel.onPermissionGranted()
        } else {
            viewModel.onPermissionDenied()
        }
    }

    OnboardingContent(
        state = state,
        onToggleBank = viewModel::toggleBank,
        onProceedToPermission = viewModel::proceedToPermission,
        onRequestSmsPermission = {
            val perms = buildList {
                add(Manifest.permission.RECEIVE_SMS)
                add(Manifest.permission.READ_SMS)
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                    add(Manifest.permission.POST_NOTIFICATIONS)
                }
            }.toTypedArray()
            permissionLauncher.launch(perms)
        },
        onOpenAppSettings = {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", context.packageName, null)
            }
            context.startActivity(intent)
        },
        onSkipOrFinish = viewModel::skipOrFinish,
        modifier = modifier,
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingContent(
    state: OnboardingUiState,
    onToggleBank: (String, Boolean) -> Unit,
    onProceedToPermission: () -> Unit,
    onRequestSmsPermission: () -> Unit,
    onOpenAppSettings: () -> Unit,
    onSkipOrFinish: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = UpiTheme.colors

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = UpiSpacing.screenHorizontal, vertical = UpiSpacing.lg),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(UpiSpacing.md),
        ) {
            Spacer(modifier = Modifier.height(UpiSpacing.lg))
            Text(
                text = stringResource(R.string.onboarding_title),
                style = UpiTheme.typography.title,
                color = colors.textPrimary,
            )
            Text(
                text = stringResource(R.string.onboarding_privacy),
                style = UpiTheme.typography.body,
                color = colors.textSecondary,
            )
            Spacer(modifier = Modifier.height(UpiSpacing.xs))

            when (state.step) {
                OnboardingStep.BANKS -> {
                    GlassSurface(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(UpiSpacing.cardPadding),
                            verticalArrangement = Arrangement.spacedBy(UpiSpacing.sm),
                        ) {
                            Text(
                                text = "Choose your banks",
                                style = UpiTheme.typography.headline,
                                color = colors.textPrimary,
                            )
                            Text(
                                text = "Only messages from selected bank senders are read.",
                                style = UpiTheme.typography.callout,
                                color = colors.textSecondary,
                            )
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

                OnboardingStep.PERMISSION -> {
                    GlassSurface(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(UpiSpacing.cardPadding),
                            verticalArrangement = Arrangement.spacedBy(UpiSpacing.md),
                        ) {
                            Text(
                                text = "Allow SMS access",
                                style = UpiTheme.typography.headline,
                                color = colors.textPrimary,
                            )
                            Text(
                                text = if (state.permissionDenied) {
                                    stringResource(R.string.sms_permission_denied)
                                } else {
                                    stringResource(R.string.sms_permission_rationale)
                                },
                                style = UpiTheme.typography.body,
                                color = colors.textSecondary,
                            )
                            if (state.permissionDenied) {
                                GlassButton(
                                    text = "Open Settings",
                                    onClick = onOpenAppSettings,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        }
                    }
                }

                OnboardingStep.IMPORT -> {
                    GlassSurface(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(UpiSpacing.cardPadding),
                            verticalArrangement = Arrangement.spacedBy(UpiSpacing.md),
                        ) {
                            Text(
                                text = stringResource(R.string.import_progress),
                                style = UpiTheme.typography.headline,
                                color = colors.textPrimary,
                            )
                            if (state.backfillProgress.isRunning) {
                                val total = state.backfillProgress.total.coerceAtLeast(1)
                                LinearProgressIndicator(
                                    progress = { state.backfillProgress.processed.toFloat() / total.toFloat() },
                                    modifier = Modifier.fillMaxWidth(),
                                    color = colors.accent,
                                    trackColor = colors.glassInnerSurface,
                                )
                                Text(
                                    text = "${state.backfillProgress.saved} payments imported so far",
                                    style = UpiTheme.typography.callout,
                                    color = colors.textSecondary,
                                )
                            } else {
                                Text(
                                    text = "${state.backfillProgress.saved} payments imported from the last 30 days.",
                                    style = UpiTheme.typography.body,
                                    color = colors.textSecondary,
                                )
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(UpiSpacing.md))
        }

        Spacer(modifier = Modifier.height(UpiSpacing.md))

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(UpiSpacing.md),
        ) {
            when (state.step) {
                OnboardingStep.BANKS -> {
                    GlassButton(
                        text = "Continue",
                        onClick = onProceedToPermission,
                        primary = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                OnboardingStep.PERMISSION -> {
                    GlassButton(
                        text = "Allow SMS access",
                        onClick = onRequestSmsPermission,
                        primary = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    GlassButton(
                        text = "Skip for now",
                        onClick = onSkipOrFinish,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                OnboardingStep.IMPORT -> {
                    GlassButton(
                        text = if (state.backfillProgress.isRunning) "Continue in background" else "Done",
                        onClick = onSkipOrFinish,
                        primary = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            // 3-step indicator dots
            Row(
                horizontalArrangement = Arrangement.spacedBy(UpiSpacing.xs),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OnboardingStep.entries.forEach { s ->
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(if (s == state.step) colors.textPrimary else colors.textTertiary),
                    )
                }
            }
        }
    }
}
