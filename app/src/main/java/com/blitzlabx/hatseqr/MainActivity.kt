package com.blitzlabx.hatseqr

import android.content.Intent
import android.graphics.Color as AndroidColor
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.blitzlabx.hatseqr.domain.model.QrPayloadParser
import com.blitzlabx.hatseqr.ui.components.HasteBottomNavBar
import com.blitzlabx.hatseqr.ui.components.HasteNavigationRail
import com.blitzlabx.hatseqr.ui.components.MainTab
import com.blitzlabx.hatseqr.ui.navigation.HistoryRoute
import com.blitzlabx.hatseqr.ui.navigation.OnboardingRoute
import com.blitzlabx.hatseqr.ui.navigation.ResultRoute
import com.blitzlabx.hatseqr.ui.navigation.ScanRoute
import com.blitzlabx.hatseqr.ui.navigation.SettingsRoute
import com.blitzlabx.hatseqr.ui.navigation.SplashRoute
import com.blitzlabx.hatseqr.ui.screens.HistoryScreen
import com.blitzlabx.hatseqr.ui.screens.OnboardingScreen
import com.blitzlabx.hatseqr.ui.screens.ResultScreen
import com.blitzlabx.hatseqr.ui.screens.ScanScreen
import com.blitzlabx.hatseqr.ui.screens.SettingsScreen
import com.blitzlabx.hatseqr.ui.screens.SplashScreen
import com.blitzlabx.hatseqr.ui.theme.EmeraldNeon
import com.blitzlabx.hatseqr.ui.theme.HasteQrTheme
import com.blitzlabx.hatseqr.ui.theme.ObsidianBg
import com.blitzlabx.hatseqr.ui.theme.ObsidianCard
import com.blitzlabx.hatseqr.ui.theme.TextPrimary
import com.blitzlabx.hatseqr.ui.viewmodel.HasteViewModel
import com.blitzlabx.hatseqr.ui.viewmodel.ScanEvent
import com.blitzlabx.hatseqr.ui.viewmodel.ScanMessage
import com.example.R

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )
        setContent {
            HasteQrTheme {
                HasteQrApp()
            }
        }
    }
}

@Composable
fun HasteQrApp(
    viewModel: HasteViewModel = viewModel()
) {
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isScanningLocked by viewModel.isScanningLocked.collectAsStateWithLifecycle()
    val isDecodingGallery by viewModel.isDecodingGallery.collectAsStateWithLifecycle()

    val backStackEntry by navController.currentBackStackEntryAsState()
    val destination = backStackEntry?.destination
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    val showChrome = destination != null &&
        !destination.hasRoute<SplashRoute>() &&
        !destination.hasRoute<OnboardingRoute>()

    val activeTab = remember(destination, backStackEntry) {
        when {
            destination?.hasRoute<HistoryRoute>() == true -> MainTab.HISTORY
            destination?.hasRoute<SettingsRoute>() == true -> MainTab.SETTINGS
            destination?.hasRoute<ResultRoute>() == true -> {
                val args = runCatching { backStackEntry?.toRoute<ResultRoute>() }.getOrNull()
                if (args?.fromHistory == true) MainTab.HISTORY else MainTab.SCAN
            }
            else -> MainTab.SCAN
        }
    }

    LaunchedEffect(destination) {
        if (destination?.hasRoute<ScanRoute>() == true) {
            viewModel.unlockScanner()
        }
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is ScanEvent.ScanCompleted -> {
                    navController.navigate(
                        ResultRoute(
                            rawValue = event.rawValue,
                            fromHistory = false,
                            recordId = event.recordId
                        )
                    )
                    if (event.shouldAutoOpen) {
                        val parsed = QrPayloadParser.parse(event.rawValue)
                        parsed.launchTarget?.let { target ->
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(target)))
                            }
                        }
                    }
                }
                is ScanEvent.Message -> {
                    val msg = when (event.messageType) {
                        ScanMessage.GALLERY_NOT_FOUND -> context.getString(R.string.scan_gallery_not_found)
                        ScanMessage.GALLERY_READ_ERROR -> context.getString(R.string.scan_gallery_error)
                    }
                    snackbarHostState.showSnackbar(msg)
                }
            }
        }
    }

    val navigateToTab: (MainTab) -> Unit = { tab ->
        val targetRoute: Any = when (tab) {
            MainTab.SCAN -> ScanRoute
            MainTab.HISTORY -> HistoryRoute
            MainTab.SETTINGS -> SettingsRoute
        }
        if (tab == MainTab.SCAN) {
            viewModel.unlockScanner()
        }
        navController.navigate(targetRoute) {
            popUpTo<ScanRoute> {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        val useNavigationRail = maxWidth >= 720.dp
        val bottomReservedHeight = if (showChrome && !useNavigationRail) 92.dp else 0.dp

        Scaffold(
            containerColor = ObsidianBg,
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier
                        .navigationBarsPadding()
                        .padding(bottom = if (showChrome && !useNavigationRail) 84.dp else 16.dp)
                ) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = ObsidianCard,
                        contentColor = TextPrimary,
                        actionColor = EmeraldNeon
                    )
                }
            }
        ) { _ ->
            Row(modifier = Modifier.fillMaxSize()) {
                if (showChrome && useNavigationRail) {
                    HasteNavigationRail(
                        currentTab = activeTab,
                        onSelectTab = navigateToTab
                    )
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    NavHost(
                        navController = navController,
                        startDestination = SplashRoute,
                        enterTransition = { fadeIn(animationSpec = tween(220)) },
                        exitTransition = { fadeOut(animationSpec = tween(180)) },
                        popEnterTransition = { fadeIn(animationSpec = tween(220)) },
                        popExitTransition = { fadeOut(animationSpec = tween(180)) },
                        modifier = Modifier.fillMaxSize()
                    ) {
                        composable<SplashRoute> {
                            SplashScreen(
                                isReady = uiState.isReady,
                                hasCompletedOnboarding = uiState.settings.hasCompletedOnboarding,
                                onFinished = { goToScanner ->
                                    val dest: Any = if (goToScanner) ScanRoute else OnboardingRoute
                                    navController.navigate(dest) {
                                        popUpTo<SplashRoute> { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable<OnboardingRoute> {
                            OnboardingScreen(
                                onGetStarted = {
                                    viewModel.completeOnboarding()
                                    navController.navigate(ScanRoute) {
                                        popUpTo<OnboardingRoute> { inclusive = true }
                                    }
                                },
                                onSkip = {
                                    viewModel.completeOnboarding()
                                    navController.navigate(ScanRoute) {
                                        popUpTo<OnboardingRoute> { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable<ScanRoute> {
                            ScanScreen(
                                isScanningLocked = isScanningLocked,
                                isDecodingGallery = isDecodingGallery,
                                bottomBarReservedHeight = bottomReservedHeight,
                                onQrDetected = { raw -> viewModel.onQrDetected(raw) },
                                onPickGalleryImage = { uri -> viewModel.decodeFromGalleryUri(uri) }
                            )
                        }

                        composable<ResultRoute> { entry ->
                            val route = entry.toRoute<ResultRoute>()
                            ResultScreen(
                                rawValue = route.rawValue,
                                fromHistory = route.fromHistory,
                                recordId = route.recordId,
                                bottomBarReservedHeight = bottomReservedHeight,
                                onScanAgain = {
                                    viewModel.unlockScanner()
                                    navController.popBackStack()
                                },
                                onDeleteRecord = { id ->
                                    viewModel.deleteHistoryItem(id)
                                }
                            )
                        }

                        composable<HistoryRoute> {
                            HistoryScreen(
                                history = uiState.history,
                                bottomBarReservedHeight = bottomReservedHeight,
                                onItemClick = { record ->
                                    navController.navigate(
                                        ResultRoute(
                                            rawValue = record.rawValue,
                                            fromHistory = true,
                                            recordId = record.id
                                        )
                                    )
                                },
                                onClearAll = { viewModel.clearAllHistory() },
                                onGoToScan = { navigateToTab(MainTab.SCAN) }
                            )
                        }

                        composable<SettingsRoute> {
                            SettingsScreen(
                                settings = uiState.settings,
                                historyCount = uiState.history.size,
                                bottomBarReservedHeight = bottomReservedHeight,
                                onToggleHaptic = viewModel::setHapticEnabled,
                                onToggleBeep = viewModel::setBeepEnabled,
                                onToggleAutoCopy = viewModel::setAutoCopy,
                                onToggleAutoOpen = viewModel::setAutoOpenUrls,
                                onToggleSaveHistory = viewModel::setSaveHistory,
                                onClearAllHistory = viewModel::clearAllHistory
                            )
                        }
                    }

                    if (showChrome && !useNavigationRail) {
                        HasteBottomNavBar(
                            currentTab = activeTab,
                            onSelectTab = navigateToTab,
                            modifier = Modifier.align(Alignment.BottomCenter)
                        )
                    }
                }
            }
        }
    }
}
