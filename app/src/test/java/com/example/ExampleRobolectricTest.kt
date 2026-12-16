package com.example

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.example.simulator.model.BatteryStatus
import com.example.simulator.model.NetworkStatus
import com.example.simulator.model.NetworkTransportType
import com.example.simulator.model.NotificationCategory
import com.example.simulator.model.RegionalConfig
import com.example.simulator.model.SmartphoneUiState
import com.example.simulator.model.StatusNotification
import com.example.simulator.ui.SmartphoneShellScreen
import com.example.ui.theme.ProEduTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `app name matches Pro Edu`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Pro Edu", appName)
    }

    @Test
    fun `smartphone frame status bar and quick settings render and respond`() {
        composeTestRule.setContent {
            var state by remember {
                mutableStateOf(
                    SmartphoneUiState(
                        clockTimeFormatted = "9:41 AM",
                        clockSecondsFormatted = "05",
                        dateFormatted = "12/09/2026",
                        dayOfWeekFormatted = "Wed, Dec 9",
                        timezoneAbbr = "EST",
                        battery = BatteryStatus(levelPercent = 87, isCharging = true),
                        network = NetworkStatus(
                            isConnected = true,
                            isValidated = true,
                            transportType = NetworkTransportType.WIFI,
                            label = "Wi-Fi"
                        ),
                        region = RegionalConfig(),
                        notifications = listOf(
                            StatusNotification(
                                id = "n1",
                                title = "System Ready",
                                body = "Pro Edu shell initialized",
                                timestampLabel = "Now",
                                category = NotificationCategory.SYSTEM
                            )
                        )
                    )
                )
            }

            ProEduTheme(darkTheme = state.isDarkDisplay) {
                SmartphoneShellScreen(
                    state = state,
                    onToggleFrameMode = { state = state.copy(isFramedMode = !state.isFramedMode) },
                    onToggleOrientation = {},
                    onToggleDisplayTheme = { state = state.copy(isDarkDisplay = !state.isDarkDisplay) },
                    onToggleTimeFormat = {},
                    onToggleDoNotDisturb = {},
                    onToggleNavigationMode = {},
                    onUpdateBrightness = {},
                    onPullDownShade = { state = state.copy(isShadeExpanded = !state.isShadeExpanded) },
                    onSetShadeExpanded = { state = state.copy(isShadeExpanded = it) },
                    onDismissNotification = {},
                    onClearAllNotifications = {},
                    onPressPower = { state = state.copy(isScreenAwake = !state.isScreenAwake) },
                    onWakeScreen = { state = state.copy(isScreenAwake = true) },
                    onVolumeUp = {},
                    onVolumeDown = {},
                    onVirtualBack = {
                        state = state.copy(
                            isShadeExpanded = false,
                            isRecentsOpen = false,
                            isAppDrawerOpen = false,
                            activeAppId = null
                        )
                    },
                    onVirtualHome = {
                        state = state.copy(
                            isShadeExpanded = false,
                            isRecentsOpen = false,
                            isAppDrawerOpen = false,
                            activeAppId = null
                        )
                    },
                    onVirtualRecents = { state = state.copy(isRecentsOpen = !state.isRecentsOpen) },
                    onOpenAppDrawer = { state = state.copy(isAppDrawerOpen = true) },
                    onCloseAppDrawer = { state = state.copy(isAppDrawerOpen = false, drawerSearchQuery = "") },
                    onDrawerSearchChange = { state = state.copy(drawerSearchQuery = it) },
                    onSelectAppCategory = { state = state.copy(selectedAppCategory = it) },
                    onLaunchApp = { appId ->
                        state = state.copy(
                            activeAppId = appId,
                            isAppDrawerOpen = false,
                            recentApps = listOf(appId) + state.recentApps.filterNot { it == appId }
                        )
                    },
                    onCloseActiveApp = { state = state.copy(activeAppId = null) },
                    onRemoveRecentApp = { appId ->
                        state = state.copy(recentApps = state.recentApps.filterNot { it == appId })
                    },
                    onOpenModal = { state = state.copy(activeModal = it) },
                    onCloseModal = { state = state.copy(activeModal = com.example.simulator.model.VirtualModal.NONE) }
                )
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("smartphone_chassis").assertIsDisplayed()
        composeTestRule.onNodeWithTag("virtual_status_bar").assertIsDisplayed()
        composeTestRule.onNodeWithTag("status_bar_clock").assertIsDisplayed()
        composeTestRule.onNodeWithTag("status_bar_network").assertIsDisplayed()
        composeTestRule.onNodeWithTag("status_bar_battery").assertIsDisplayed()

        // Open App Drawer, select category, and launch Calculator
        composeTestRule.onNodeWithTag("open_app_drawer_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("app_drawer_overlay").assertIsDisplayed()
        composeTestRule.onNodeWithTag("app_icon_calculator").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("launched_app_calculator").assertIsDisplayed()

        // Return home via virtual back
        composeTestRule.onNodeWithTag("virtual_nav_back").performClick()
        composeTestRule.waitForIdle()

        // Toggle Dark/Light theme directly from Launcher pill
        composeTestRule.onNodeWithTag("launcher_theme_toggle").assertIsDisplayed()
        composeTestRule.onNodeWithTag("launcher_theme_toggle").performClick()
        composeTestRule.waitForIdle()

        // Tap status bar to expand Quick Settings shade and toggle theme via QS tile
        composeTestRule.onNodeWithTag("virtual_status_bar").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("quick_settings_shade").assertIsDisplayed()
        composeTestRule.onNodeWithTag("qs_tile_theme").assertIsDisplayed()
        composeTestRule.onNodeWithTag("qs_tile_theme").performClick()
        composeTestRule.waitForIdle()

        // Collapse shade via virtual back button
        composeTestRule.onNodeWithTag("virtual_nav_back").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("quick_settings_shade").assertDoesNotExist()

        // Press physical power button to sleep display
        composeTestRule.onNodeWithTag("hardware_power_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("lock_screen_overlay").assertIsDisplayed()
    }

    @Test
    fun `hardware volume buttons open interactive volume slider panel`() {
        composeTestRule.setContent {
            var state by remember { mutableStateOf(SmartphoneUiState(mediaVolume = 70, preMuteMediaVolume = 70)) }
            ProEduTheme(darkTheme = state.isDarkDisplay) {
                SmartphoneShellScreen(
                    state = state,
                    onToggleFrameMode = {},
                    onToggleOrientation = {},
                    onToggleDisplayTheme = {},
                    onToggleTimeFormat = {},
                    onToggleDoNotDisturb = { state = state.copy(isDoNotDisturb = !state.isDoNotDisturb) },
                    onToggleNavigationMode = {},
                    onUpdateBrightness = {},
                    onPullDownShade = {},
                    onSetShadeExpanded = {},
                    onDismissNotification = {},
                    onClearAllNotifications = {},
                    onPressPower = {},
                    onWakeScreen = {},
                    onVolumeUp = {
                        val next = (state.mediaVolume + 10).coerceIn(0, 100)
                        state = state.copy(mediaVolume = next, preMuteMediaVolume = next, showVolumeHud = true)
                    },
                    onVolumeDown = {
                        val next = (state.mediaVolume - 10).coerceIn(0, 100)
                        state = state.copy(mediaVolume = next, showVolumeHud = true)
                    },
                    onVirtualBack = {},
                    onVirtualHome = {},
                    onVirtualRecents = {},
                    onOpenAppDrawer = {},
                    onCloseAppDrawer = {},
                    onDrawerSearchChange = {},
                    onSelectAppCategory = {},
                    onLaunchApp = {},
                    onCloseActiveApp = {},
                    onRemoveRecentApp = {},
                    onOpenModal = {},
                    onCloseModal = {},
                    onSetMediaVolume = { vol -> state = state.copy(mediaVolume = vol, showVolumeHud = true) },
                    onToggleMuteMedia = {
                        val (next, saved) = com.example.simulator.ui.VolumeControlLogic.computeMuteToggleResult(
                            state.mediaVolume,
                            state.preMuteMediaVolume
                        )
                        state = state.copy(mediaVolume = next, preMuteMediaVolume = saved, showVolumeHud = true)
                    },
                    onToggleVolumePanelExpanded = {
                        state = state.copy(showVolumeHud = true, isVolumePanelExpanded = !state.isVolumePanelExpanded)
                    },
                    onDismissVolumeHud = {
                        state = state.copy(showVolumeHud = false, isVolumePanelExpanded = false)
                    }
                )
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("hardware_volume_up").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("volume_hud").assertIsDisplayed()
        composeTestRule.onNodeWithTag("volume_vertical_slider").assertIsDisplayed()
        composeTestRule.onNodeWithTag("volume_mute_button").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("volume_panel_expand_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("volume_panel_expanded").assertIsDisplayed()
        composeTestRule.onNodeWithTag("volume_slider_media").assertIsDisplayed()
        composeTestRule.onNodeWithTag("volume_slider_ring").assertIsDisplayed()
        composeTestRule.onNodeWithTag("volume_slider_notifications").assertIsDisplayed()

        composeTestRule.onNodeWithTag("volume_panel_close_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("volume_hud").assertDoesNotExist()
    }
}
