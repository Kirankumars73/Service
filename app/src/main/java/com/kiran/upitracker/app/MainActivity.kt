package com.kiran.upitracker.app

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.kiran.upitracker.data.settings.AppSettings
import com.kiran.upitracker.data.settings.SettingsStore
import com.kiran.upitracker.ui.components.FloatingTabBar
import com.kiran.upitracker.ui.components.MainTab
import com.kiran.upitracker.ui.screens.activity.ActivityScreen
import com.kiran.upitracker.ui.screens.activity.ActivityViewModel
import com.kiran.upitracker.ui.screens.detail.TransactionDetailSheet
import com.kiran.upitracker.ui.screens.detail.TransactionDetailViewModel
import com.kiran.upitracker.ui.screens.insights.InsightsScreen
import com.kiran.upitracker.ui.screens.insights.InsightsViewModel
import com.kiran.upitracker.ui.screens.onboarding.OnboardingScreen
import com.kiran.upitracker.ui.screens.onboarding.OnboardingViewModel
import com.kiran.upitracker.ui.screens.review.ReviewQueueScreen
import com.kiran.upitracker.ui.screens.review.ReviewQueueViewModel
import com.kiran.upitracker.ui.screens.settings.BackgroundReliabilityHelpScreen
import com.kiran.upitracker.ui.screens.settings.SettingsScreen
import com.kiran.upitracker.ui.screens.settings.SettingsViewModel
import com.kiran.upitracker.ui.screens.today.TodayScreen
import com.kiran.upitracker.ui.screens.today.TodayViewModel
import com.kiran.upitracker.ui.theme.AuroraBackground
import com.kiran.upitracker.ui.theme.LocalReduceAnimations
import com.kiran.upitracker.ui.theme.UpiTrackerTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

private object Routes {
    const val MAIN = "main"
    const val REVIEW = "review"
    const val SETTINGS = "settings"
    const val RELIABILITY_HELP = "reliability_help"
}

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var settingsStore: SettingsStore

    private var pendingTagTransactionId by mutableStateOf<Long?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        extractPendingTagId(intent)
        enableEdgeToEdge()
        setContent {
            val settings by settingsStore.settings.collectAsStateWithLifecycle(initialValue = AppSettings())
            val systemDark = isSystemInDarkTheme()
            val isDark = when (settings.themeMode) {
                com.kiran.upitracker.domain.model.ThemeMode.SYSTEM -> systemDark
                com.kiran.upitracker.domain.model.ThemeMode.DARK -> true
                com.kiran.upitracker.domain.model.ThemeMode.LIGHT -> false
            }
            SideEffect {
                enableEdgeToEdge(
                    statusBarStyle = if (isDark) {
                        SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(
                            android.graphics.Color.TRANSPARENT,
                            android.graphics.Color.TRANSPARENT,
                        )
                    },
                    navigationBarStyle = if (isDark) {
                        SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(
                            android.graphics.Color.TRANSPARENT,
                            android.graphics.Color.TRANSPARENT,
                        )
                    },
                )
            }
            UpiTrackerTheme(
                themeMode = settings.themeMode,
                reduceTransparency = settings.reduceTransparency,
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    AuroraBackground()

                    if (!settings.onboardingDone) {
                        val onboardingVm: OnboardingViewModel = hiltViewModel()
                        OnboardingScreen(viewModel = onboardingVm)
                    } else {
                        UpiTrackerMainHost(
                            pendingTagTransactionId = pendingTagTransactionId,
                            onConsumedPendingTagId = { pendingTagTransactionId = null },
                        )
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        extractPendingTagId(intent)
    }

    private fun extractPendingTagId(intent: Intent?) {
        val txnId = intent?.getLongExtra(EXTRA_TAG_TRANSACTION_ID, -1L) ?: -1L
        if (txnId > 0L) {
            pendingTagTransactionId = txnId
        }
    }

    companion object {
        const val EXTRA_TAG_TRANSACTION_ID = "extra_tag_transaction_id"
    }
}

@Composable
private fun UpiTrackerMainHost(
    pendingTagTransactionId: Long? = null,
    onConsumedPendingTagId: () -> Unit = {},
) {
    val navController = rememberNavController()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val reduceAnimations = LocalReduceAnimations.current

    var selectedTab by rememberSaveable { mutableStateOf(MainTab.TODAY) }
    var activeTransactionId by rememberSaveable { mutableStateOf<Long?>(null) }

    LaunchedEffect(pendingTagTransactionId) {
        if (pendingTagTransactionId != null) {
            activeTransactionId = pendingTagTransactionId
            onConsumedPendingTagId()
        }
    }

    val todayVm: TodayViewModel = hiltViewModel()
    val insightsVm: InsightsViewModel = hiltViewModel()
    val activityVm: ActivityViewModel = hiltViewModel()

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val hasReceive = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.RECEIVE_SMS,
                ) == PackageManager.PERMISSION_GRANTED
                val hasRead = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.READ_SMS,
                ) == PackageManager.PERMISSION_GRANTED
                todayVm.updateSmsPermission(hasReceive || hasRead)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    NavHost(
        navController = navController,
        startDestination = Routes.MAIN,
    ) {
        composable(Routes.MAIN) {
            Box(modifier = Modifier.fillMaxSize()) {
                Crossfade(
                    targetState = selectedTab,
                    animationSpec = tween(durationMillis = if (reduceAnimations) 0 else 150),
                    label = "mainTabCrossfade",
                ) { tab ->
                    when (tab) {
                        MainTab.TODAY -> TodayScreen(
                            viewModel = todayVm,
                            onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                            onOpenInsights = { selectedTab = MainTab.INSIGHTS },
                            onOpenReview = { navController.navigate(Routes.REVIEW) },
                            onOpenTransaction = { activeTransactionId = it },
                            onOpenAppSettings = {
                                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                    data = Uri.fromParts("package", context.packageName, null)
                                }
                                context.startActivity(intent)
                            },
                        )
                        MainTab.INSIGHTS -> InsightsScreen(viewModel = insightsVm)
                        MainTab.ACTIVITY -> ActivityScreen(
                            viewModel = activityVm,
                            onOpenTransaction = { activeTransactionId = it },
                            onOpenReview = { navController.navigate(Routes.REVIEW) },
                        )
                    }
                }

                FloatingTabBar(
                    selectedTab = selectedTab,
                    onSelectTab = { selectedTab = it },
                    modifier = Modifier.align(Alignment.BottomCenter),
                )
            }
        }

        composable(Routes.REVIEW) {
            val reviewVm: ReviewQueueViewModel = hiltViewModel()
            ReviewQueueScreen(
                viewModel = reviewVm,
                onBack = { navController.popBackStack() },
            )
        }

        composable(Routes.SETTINGS) {
            val settingsVm: SettingsViewModel = hiltViewModel()
            SettingsScreen(
                viewModel = settingsVm,
                onBack = { navController.popBackStack() },
                onOpenReliabilityHelp = { navController.navigate(Routes.RELIABILITY_HELP) },
            )
        }

        composable(Routes.RELIABILITY_HELP) {
            BackgroundReliabilityHelpScreen(
                onBack = { navController.popBackStack() },
            )
        }
    }

    activeTransactionId?.let { txnId ->
        val detailVm: TransactionDetailViewModel = hiltViewModel()
        TransactionDetailSheet(
            transactionId = txnId,
            viewModel = detailVm,
            onDismiss = { activeTransactionId = null },
        )
    }
}
