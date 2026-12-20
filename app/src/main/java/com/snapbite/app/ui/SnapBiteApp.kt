package com.snapbite.app.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.ShowChart
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material3.FabPosition
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.snapbite.app.ui.screens.HomeScreen
import com.snapbite.app.ui.screens.OnboardingScreen
import com.snapbite.app.ui.screens.PlanScreen
import com.snapbite.app.ui.screens.ProgressScreen
import com.snapbite.app.ui.screens.ScanScreen
import com.snapbite.app.ui.screens.SettingsScreen
import com.snapbite.app.ui.theme.SnapColors
import com.snapbite.app.viewmodel.AppTab
import com.snapbite.app.viewmodel.SnapBiteViewModel

@Composable
fun SnapBiteApp(viewModel: SnapBiteViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val activeTab by viewModel.activeTab.collectAsStateWithLifecycle()
    val scanState by viewModel.scanState.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()
    val connectionStatus by viewModel.connectionStatus.collectAsStateWithLifecycle()
    val isTesting by viewModel.isTestingConnection.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(toastMessage) {
        val msg = toastMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.consumeToast()
    }

    if (!uiState.settings.onboardingCompleted) {
        OnboardingScreen(
            initialProfile = uiState.profile,
            onFinish = { viewModel.completeOnboarding(it) }
        )
        return
    }

    if (scanState.isOpen) {
        ScanScreen(
            scanState = scanState,
            hasApiKey = uiState.settings.hasValidKey,
            geminiModel = uiState.settings.geminiModel,
            onClose = viewModel::closeScanner,
            onPhotoSelected = viewModel::onPhotoSelected,
            onNoteChange = viewModel::setScanNote,
            onSlotChange = viewModel::setScanSlot,
            onAnalyzeClick = viewModel::scanSelectedPhoto,
            onDemoScanClick = viewModel::runDemoScan,
            onPortionChange = viewModel::setPortionMultiplier,
            onRemoveItem = viewModel::removeDraftItem,
            onSaveDraft = viewModel::saveDraftMeal,
            onSaveCatalogItems = viewModel::addCatalogMealItems,
            onSaveCustomMeal = viewModel::addManualMeal,
            onGoToSettings = {
                viewModel.closeScanner()
                viewModel.selectTab(AppTab.MENU)
            }
        )
        return
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = {
            SnackbarHost(snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    shape = RoundedCornerShape(14.dp),
                    containerColor = SnapColors.EmeraldDark,
                    contentColor = Color.White
                )
            }
        },
        floatingActionButtonPosition = FabPosition.Center,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { viewModel.openScanner(null) },
                shape = CircleShape,
                containerColor = SnapColors.Emerald,
                contentColor = Color.White,
                elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 6.dp),
                modifier = Modifier
                    .offset(y = 34.dp)
                    .size(64.dp)
            ) {
                Icon(
                    Icons.Rounded.CameraAlt,
                    contentDescription = "Snap & Scan Meal",
                    modifier = Modifier.size(28.dp)
                )
            }
        },
        bottomBar = {
            Surface(
                tonalElevation = 2.dp,
                shadowElevation = 8.dp,
                color = MaterialTheme.colorScheme.surfaceContainerLowest
            ) {
                NavigationBar(
                    containerColor = Color.Transparent,
                    modifier = Modifier.navigationBarsPadding()
                ) {
                    BottomTabItem(AppTab.HOME, Icons.Rounded.Home, activeTab, viewModel::selectTab)
                    BottomTabItem(AppTab.PLAN, Icons.Rounded.TrackChanges, activeTab, viewModel::selectTab)
                    // Center spacer slot for the prominent Snap Camera button
                    NavigationBarItem(
                        selected = false,
                        onClick = { viewModel.openScanner(null) },
                        icon = { Box(Modifier.size(24.dp)) },
                        label = {
                            Text(
                                "Scan",
                                style = MaterialTheme.typography.labelSmall,
                                color = SnapColors.Emerald,
                                fontWeight = FontWeight.ExtraBold
                            )
                        },
                        enabled = true
                    )
                    BottomTabItem(AppTab.PROGRESS, Icons.Rounded.ShowChart, activeTab, viewModel::selectTab)
                    BottomTabItem(AppTab.MENU, Icons.Rounded.Menu, activeTab, viewModel::selectTab)
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            AnimatedContent(
                targetState = activeTab,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "tab_content"
            ) { tab ->
                when (tab) {
                    AppTab.HOME -> HomeScreen(
                        state = uiState,
                        onShiftDate = viewModel::shiftDate,
                        onResetToday = viewModel::resetToToday,
                        onOpenScanner = viewModel::openScanner,
                        onDeleteMeal = viewModel::deleteMeal,
                        onSetWater = viewModel::setWater,
                        onAddExercise = viewModel::addExercise,
                        onDeleteExercise = viewModel::deleteExercise,
                        onOpenPlanTab = { viewModel.selectTab(AppTab.PLAN) }
                    )
                    AppTab.PLAN -> PlanScreen(
                        state = uiState,
                        onUpdateProfile = viewModel::updateProfile,
                        onApplyAdaptive = viewModel::applyAdaptiveAdjustment,
                        onResetAdaptive = viewModel::resetAdaptiveAdjustment
                    )
                    AppTab.PROGRESS -> ProgressScreen(
                        state = uiState,
                        onLogWeight = viewModel::logWeight
                    )
                    AppTab.MENU -> SettingsScreen(
                        state = uiState,
                        isTestingConnection = isTesting,
                        connectionStatus = connectionStatus,
                        onSaveSettings = viewModel::updateSettings,
                        onUpdateProfile = viewModel::updateProfile,
                        onTestConnection = viewModel::testGeminiConnection,
                        onClearData = viewModel::clearAllData
                    )
                }
            }
        }
    }
}

@Composable
private fun androidx.compose.foundation.layout.RowScope.BottomTabItem(
    tab: AppTab,
    icon: ImageVector,
    activeTab: AppTab,
    onSelect: (AppTab) -> Unit
) {
    val selected = activeTab == tab
    NavigationBarItem(
        selected = selected,
        onClick = { onSelect(tab) },
        icon = { Icon(icon, contentDescription = tab.label) },
        label = {
            Text(
                tab.label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            )
        },
        colors = NavigationBarItemDefaults.colors(
            selectedIconColor = SnapColors.EmeraldDark,
            selectedTextColor = SnapColors.Emerald,
            indicatorColor = SnapColors.EmeraldSoft
        )
    )
}
