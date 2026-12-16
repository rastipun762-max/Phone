package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.simulator.SmartphoneViewModel
import com.example.simulator.apps.VirtualAppsViewModel
import com.example.simulator.browser.BrowserViewModel
import com.example.simulator.browser.ChromeBrowserScreen
import com.example.simulator.calculator.CalculatorScreen
import com.example.simulator.calculator.CalculatorViewModel
import com.example.simulator.camera.CameraScreen
import com.example.simulator.camera.CameraViewModel
import com.example.simulator.camera.GalleryAppScreen
import com.example.simulator.model.VirtualAppId
import com.example.simulator.model.VirtualModal
import com.example.simulator.playstore.PlayStoreCatalog
import com.example.simulator.playstore.PlayStoreScreen
import com.example.simulator.playstore.PlayStoreViewModel
import com.example.simulator.roblox.RobloxScreen
import com.example.simulator.roblox.RobloxViewModel
import com.example.simulator.settings.SettingsScreen
import com.example.simulator.ui.SmartphoneShellScreen
import com.example.simulator.youtube.YouTubeScreen
import com.example.simulator.youtube.YouTubeViewModel
import com.example.ui.theme.ProEduTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: SmartphoneViewModel = viewModel()
            val browserViewModel: BrowserViewModel = viewModel()
            val youtubeViewModel: YouTubeViewModel = viewModel()
            val calculatorViewModel: CalculatorViewModel = viewModel()
            val cameraViewModel: CameraViewModel = viewModel()
            val robloxViewModel: RobloxViewModel = viewModel()
            val playStoreViewModel: PlayStoreViewModel = viewModel()
            val virtualAppsViewModel: VirtualAppsViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val playStoreUiState by playStoreViewModel.uiState.collectAsStateWithLifecycle()
            val cameraUiState by cameraViewModel.uiState.collectAsStateWithLifecycle()
            val virtualAppsUiState by virtualAppsViewModel.uiState.collectAsStateWithLifecycle()

            val systemInDark = isSystemInDarkTheme()

            LaunchedEffect(systemInDark, uiState.themePreferenceMode) {
                viewModel.syncSystemDarkTheme(systemInDark)
            }

            LaunchedEffect(playStoreUiState.installedAppIds) {
                viewModel.syncInstalledApps(playStoreUiState.installedAppIds)
            }

            LaunchedEffect(playStoreViewModel) {
                playStoreViewModel.updateNotices.collect { notice ->
                    viewModel.postPlayStoreUpdateNotification(notice.title, notice.body)
                }
            }

            val hasActiveOverlay = uiState.showVolumeHud ||
                uiState.isShadeExpanded ||
                uiState.isRecentsOpen ||
                uiState.isAppDrawerOpen ||
                uiState.activeAppId != null ||
                uiState.activeModal != VirtualModal.NONE

            fun handleBack() {
                val noShellModalOpen = !uiState.isShadeExpanded &&
                    !uiState.isRecentsOpen &&
                    !uiState.isAppDrawerOpen &&
                    uiState.activeModal == VirtualModal.NONE

                when {
                    noShellModalOpen && uiState.activeAppId == VirtualAppId.CHROME -> {
                        if (!browserViewModel.handleVirtualBack()) {
                            viewModel.onVirtualBackPressed()
                        }
                    }
                    noShellModalOpen && uiState.activeAppId == VirtualAppId.YOUTUBE -> {
                        if (!youtubeViewModel.handleVirtualBack()) {
                            viewModel.onVirtualBackPressed()
                        }
                    }
                    noShellModalOpen && uiState.activeAppId == VirtualAppId.SETTINGS -> {
                        if (!viewModel.handleSettingsBack()) {
                            viewModel.onVirtualBackPressed()
                        }
                    }
                    noShellModalOpen && uiState.activeAppId == VirtualAppId.CALCULATOR -> {
                        if (!calculatorViewModel.handleVirtualBack()) {
                            viewModel.onVirtualBackPressed()
                        }
                    }
                    noShellModalOpen && uiState.activeAppId == VirtualAppId.CAMERA -> {
                        if (!cameraViewModel.handleCameraBack()) {
                            viewModel.onVirtualBackPressed()
                        }
                    }
                    noShellModalOpen && uiState.activeAppId == VirtualAppId.GALLERY -> {
                        if (!cameraViewModel.handleGalleryBack()) {
                            viewModel.onVirtualBackPressed()
                        }
                    }
                    noShellModalOpen && uiState.activeAppId == VirtualAppId.ROBLOX -> {
                        if (!robloxViewModel.handleVirtualBack()) {
                            viewModel.onVirtualBackPressed()
                        }
                    }
                    noShellModalOpen && uiState.activeAppId == VirtualAppId.PLAY_STORE -> {
                        if (!playStoreViewModel.handleVirtualBack()) {
                            viewModel.onVirtualBackPressed()
                        }
                    }
                    noShellModalOpen && uiState.activeAppId == VirtualAppId.MESSAGES && virtualAppsUiState.selectedSmsThreadId != null -> {
                        virtualAppsViewModel.openSmsThread(null)
                    }
                    noShellModalOpen && uiState.activeAppId == VirtualAppId.GMAIL && virtualAppsUiState.selectedEmailId != null -> {
                        virtualAppsViewModel.selectEmail(null)
                    }
                    else -> {
                        viewModel.onVirtualBackPressed()
                    }
                }
            }

            BackHandler(enabled = hasActiveOverlay) {
                handleBack()
            }

            ProEduTheme(
                darkTheme = uiState.isDarkDisplay,
                oledDark = uiState.isOledDarkEnabled
            ) {
                SmartphoneShellScreen(
                    state = uiState,
                    onToggleFrameMode = viewModel::toggleFrameMode,
                    onToggleOrientation = viewModel::toggleOrientation,
                    onToggleDisplayTheme = viewModel::toggleDisplayTheme,
                    onToggleTimeFormat = viewModel::toggleTimeFormat,
                    onToggleDoNotDisturb = viewModel::toggleDoNotDisturb,
                    onToggleNavigationMode = viewModel::toggleNavigationMode,
                    onUpdateBrightness = viewModel::updateBrightness,
                    onPullDownShade = viewModel::toggleShade,
                    onSetShadeExpanded = viewModel::setShadeExpanded,
                    onDismissNotification = viewModel::dismissNotification,
                    onClearAllNotifications = viewModel::clearAllNotifications,
                    onPressPower = viewModel::pressPowerButton,
                    onWakeScreen = viewModel::wakeScreen,
                    onVolumeUp = { viewModel.adjustVolume(10) },
                    onVolumeDown = { viewModel.adjustVolume(-10) },
                    onVirtualBack = { handleBack() },
                    onVirtualHome = viewModel::onVirtualHomePressed,
                    onVirtualRecents = viewModel::onVirtualRecentsPressed,
                    onOpenAppDrawer = viewModel::openAppDrawer,
                    onCloseAppDrawer = viewModel::closeAppDrawer,
                    onDrawerSearchChange = viewModel::updateDrawerSearchQuery,
                    onSelectAppCategory = viewModel::selectAppCategory,
                    onLaunchApp = viewModel::launchApp,
                    onCloseActiveApp = viewModel::closeActiveApp,
                    onRemoveRecentApp = viewModel::removeRecentApp,
                    onOpenModal = viewModel::openModal,
                    onCloseModal = viewModel::closeModal,
                    onUpdateBatterySettings = viewModel::updateBatterySettings,
                    onToggleBatterySaver = viewModel::toggleBatterySaver,
                    onOpenBatterySettings = viewModel::openBatterySettingsPage,
                    removableAppIds = PlayStoreCatalog.allListings
                        .filter { it.isRemovable }
                        .map { it.appId }
                        .toSet(),
                    onDeleteApp = playStoreViewModel::uninstallApp,
                    browserContent = {
                        ChromeBrowserScreen(
                            viewModel = browserViewModel,
                            onExitToHome = viewModel::onVirtualHomePressed
                        )
                    },
                    youtubeContent = {
                        YouTubeScreen(viewModel = youtubeViewModel)
                    },
                    settingsContent = {
                        SettingsScreen(
                            state = uiState,
                            onNavigateSubScreen = viewModel::openSettingsSubScreen,
                            onExitToHome = viewModel::onVirtualHomePressed,
                            onApplyRegionPreset = viewModel::applyRegionPreset,
                            onUpdateRegion = viewModel::updateRegionConfig,
                            onSelectWallpaper = viewModel::selectWallpaper,
                            onToggleDarkDisplay = viewModel::toggleDisplayTheme,
                            onUpdateBrightness = viewModel::updateBrightness,
                            onToggleFrameMode = viewModel::toggleFrameMode,
                            onToggleOrientation = viewModel::toggleOrientation,
                            onToggleNavigationMode = viewModel::toggleNavigationMode,
                            onToggleDoNotDisturb = viewModel::toggleDoNotDisturb,
                            onUpdateSoundProfile = viewModel::updateSoundProfile,
                            onUpdateBatterySettings = viewModel::updateBatterySettings,
                            onRunNetworkDiagnostics = viewModel::runNetworkDiagnostics,
                            onResetAllDefaults = viewModel::resetAllSettingsToDefaults,
                            onUpdateHomeLayout = viewModel::updateHomeLayout,
                            onResetHomeLayout = viewModel::resetHomeLayout,
                            onSetThemeMode = { mode -> viewModel.setThemePreferenceMode(mode, systemInDark) },
                            onToggleOledDark = viewModel::toggleOledDarkMode,
                            onToggleWifi = viewModel::toggleWifi,
                            onToggleBluetooth = viewModel::toggleBluetooth,
                            onToggleAirplaneMode = viewModel::toggleAirplaneMode,
                            onSelectWifiSsid = viewModel::selectWifiSsid,
                            onToggleBluetoothDevice = viewModel::toggleBluetoothDevice,
                            onTapBuildNumber = viewModel::tapBuildNumber
                        )
                    },
                    calculatorContent = {
                        CalculatorScreen(
                            viewModel = calculatorViewModel,
                            onExitToHome = viewModel::onVirtualHomePressed
                        )
                    },
                    cameraContent = {
                        CameraScreen(
                            viewModel = cameraViewModel,
                            onExitToHome = viewModel::onVirtualHomePressed
                        )
                    },
                    galleryContent = {
                        GalleryAppScreen(
                            viewModel = cameraViewModel,
                            onOpenCameraApp = { viewModel.launchApp(VirtualAppId.CAMERA) },
                            onExitToHome = viewModel::onVirtualHomePressed
                        )
                    },
                    robloxContent = {
                        RobloxScreen(
                            viewModel = robloxViewModel,
                            onExitToHome = viewModel::onVirtualHomePressed
                        )
                    },
                    playStoreContent = {
                        PlayStoreScreen(
                            viewModel = playStoreViewModel,
                            onLaunchVirtualApp = viewModel::launchApp,
                            onExitToHome = viewModel::onVirtualHomePressed
                        )
                    },
                    onOpenUrlInChrome = { url ->
                        browserViewModel.openNewTab(url)
                        viewModel.launchApp(VirtualAppId.CHROME)
                    },
                    cameraPhotos = cameraUiState.photos,
                    virtualAppsViewModel = virtualAppsViewModel,
                    onSwitchToRecentApp = viewModel::switchToRecentApp,
                    onClearAllRecentApps = viewModel::clearAllRecentApps,
                    onUpdateHomeLayout = viewModel::updateHomeLayout,
                    onResetHomeLayout = viewModel::resetHomeLayout,
                    onSelectWallpaper = viewModel::selectWallpaper,
                    onToggleWifi = viewModel::toggleWifi,
                    onToggleBluetooth = viewModel::toggleBluetooth,
                    onToggleFlashlight = viewModel::toggleFlashlight,
                    onToggleAirplaneMode = viewModel::toggleAirplaneMode,
                    onOpenSettingsFromShade = viewModel::openSettingsFromShade,
                    onSelectShadeTab = viewModel::selectShadeTab,
                    onSelectNotificationFilter = viewModel::selectNotificationFilter,
                    onMarkNotificationRead = viewModel::markNotificationRead,
                    onMarkAllNotificationsRead = viewModel::markAllNotificationsRead,
                    onReplyToNotification = viewModel::replyToNotification,
                    onOpenNotificationTarget = viewModel::openNotificationTarget,
                    onSnoozeNotification = viewModel::snoozeNotification,
                    onToggleNotificationHistory = viewModel::toggleNotificationHistoryEnabled,
                    onRestoreNotificationFromHistory = viewModel::restoreNotificationFromHistory,
                    onDeleteHistoryEntry = viewModel::deleteHistoryEntry,
                    onClearNotificationHistory = viewModel::clearNotificationHistory,
                    onSendDemoNotification = viewModel::sendIncomingDemoNotification,
                    onSetMediaVolume = viewModel::setMediaVolume,
                    onSetRingVolume = viewModel::setRingVolume,
                    onSetNotificationVolume = viewModel::setNotificationVolume,
                    onToggleMuteMedia = viewModel::toggleMuteMedia,
                    onToggleVolumePanelExpanded = viewModel::toggleVolumePanelExpanded,
                    onSetVolumeHudInteracting = viewModel::setVolumeHudInteracting,
                    onDismissVolumeHud = viewModel::dismissVolumeHud,
                    onOpenSoundSettings = viewModel::openSoundSettingsPage,
                    calendarEvents = virtualAppsUiState.calendarEvents
                )
            }
        }
    }
}
