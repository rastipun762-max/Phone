package com.example

import com.example.simulator.browser.BrowserInputResult
import com.example.simulator.browser.BrowserTab
import com.example.simulator.browser.BrowserUiState
import com.example.simulator.browser.BrowserUrlHelper
import com.example.simulator.browser.WebViewRecoveryPolicy
import com.example.simulator.model.AppCatalog
import com.example.simulator.model.AppCategory
import com.example.simulator.model.BatteryStatus
import com.example.simulator.model.DeviceOrientation
import com.example.simulator.model.HomeGridSizePreset
import com.example.simulator.model.HomeIconPack
import com.example.simulator.model.HomeIconSize
import com.example.simulator.model.HomeLayoutReducer
import com.example.simulator.model.HomeScreenLayoutState
import com.example.simulator.model.HomeWidgetType
import com.example.simulator.model.NavigationMode
import com.example.simulator.model.NetworkStatus
import com.example.simulator.model.NetworkTransportType
import com.example.simulator.model.NotificationArchiveReason
import com.example.simulator.model.NotificationCategory
import com.example.simulator.model.NotificationCenterReducer
import com.example.simulator.model.NotificationShadeTab
import com.example.simulator.model.RegionalConfig
import com.example.simulator.model.SmartphoneUiState
import com.example.simulator.calculator.AngleUnit
import com.example.simulator.calculator.CalculatorEngine
import com.example.simulator.calculator.CalculatorMode
import com.example.simulator.calculator.CalculatorViewModel
import com.example.simulator.calculator.EvalResult
import com.example.simulator.camera.CameraAspectRatio
import com.example.simulator.camera.CameraCaptureMode
import com.example.simulator.camera.CameraFilter
import com.example.simulator.camera.CameraFlashMode
import com.example.simulator.camera.CameraFormatters
import com.example.simulator.camera.CameraPhotoEntry
import com.example.simulator.camera.CameraTimer
import com.example.simulator.camera.CameraUiState
import com.example.simulator.model.ThemePreferenceMode
import com.example.simulator.model.VirtualAppId
import com.example.simulator.playstore.AppInstallPhase
import com.example.simulator.playstore.AppInstallProgress
import com.example.simulator.playstore.AutoUpdatePolicy
import com.example.simulator.playstore.PlayStoreCatalog
import com.example.simulator.playstore.PlayStoreFilter
import com.example.simulator.playstore.PlayStoreUiState
import com.example.simulator.playstore.PlayStoreUrlHelper
import com.example.simulator.playstore.PlayStoreVersionHelper
import com.example.simulator.roblox.ArcadeGameId
import com.example.simulator.roblox.Camera3DState
import com.example.simulator.roblox.OfficialRobloxShortcuts
import com.example.simulator.roblox.Roblox3DEngine
import com.example.simulator.roblox.Roblox3DSceneTheme
import com.example.simulator.roblox.RobloxCatalogGenre
import com.example.simulator.roblox.RobloxExperienceCatalog
import com.example.simulator.roblox.RobloxFormatters
import com.example.simulator.roblox.RobloxTab
import com.example.simulator.roblox.RobloxUiState
import com.example.simulator.roblox.RobloxUrlHelper
import com.example.simulator.roblox.SavedRobloxBookmark
import com.example.simulator.roblox.TycoonState
import com.example.simulator.roblox.Vec3
import com.example.simulator.settings.BatteryPercentagePosition
import com.example.simulator.settings.BatterySettings
import com.example.simulator.settings.PersistedSettings
import com.example.simulator.settings.RegionOptions
import com.example.simulator.settings.SoundProfile
import com.example.simulator.settings.WallpaperOption
import com.example.simulator.apps.ClockFormatters
import com.example.simulator.apps.DialerFormatter
import com.example.simulator.apps.MapsEngine
import com.example.simulator.apps.TranslateEngine
import com.example.simulator.apps.TranslateLanguage
import com.example.simulator.apps.VirtualAppsUiState
import com.example.simulator.ui.BottomSwipeOutcome
import com.example.simulator.ui.EdgeGesturePolicy
import com.example.simulator.ui.FeedbackCue
import com.example.simulator.ui.FeedbackSoundSynthesis
import com.example.simulator.ui.GestureSwitchDirection
import com.example.simulator.ui.VolumeControlLogic
import com.example.simulator.ui.dragDistanceToCornerDp
import com.example.simulator.ui.dragDistanceToScale
import com.example.simulator.ui.horizontalDragToProgress
import com.example.simulator.youtube.YouTubeFormatter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun defaultRegionalConfig_matchesUnitedStatesDefaults() {
        val region = RegionalConfig()
        assertEquals("United States", region.countryName)
        assertEquals("US", region.countryCode)
        assertEquals("en-US", region.localeTag)
        assertEquals("America/New_York", region.timeZoneId)
        assertEquals("MM/dd/yyyy", region.dateFormatPattern)
        assertFalse(region.use24HourFormat)
        assertEquals("USD", region.currencyCode)
        assertEquals("°F", region.temperatureUnit)
        assertEquals("US Customary", region.measurementSystem)
    }

    @Test
    fun initialSmartphoneUiState_hasExpectedShellDefaults() {
        val state = SmartphoneUiState()
        assertTrue(state.isScreenAwake)
        assertTrue(state.isFramedMode)
        assertEquals(DeviceOrientation.PORTRAIT, state.orientation)
        assertEquals(NavigationMode.THREE_BUTTON, state.navigationMode)
        assertFalse(state.isShadeExpanded)
        assertFalse(state.isAppDrawerOpen)
        assertEquals(AppCategory.ALL, state.selectedAppCategory)
        assertNull(state.activeAppId)
        assertTrue(state.isDarkDisplay)
        assertFalse(state.copy(isDarkDisplay = !state.isDarkDisplay).isDarkDisplay)
        assertTrue(state.isWifiEnabled)
        assertTrue(state.isBluetoothEnabled)
        assertFalse(state.isFlashlightEnabled)
        assertFalse(state.isAirplaneMode)

        val liveWifi = NetworkStatus(
            isConnected = true,
            isValidated = true,
            transportType = NetworkTransportType.WIFI,
            label = "Wi-Fi",
            signalLevel = 4,
            downlinkMbps = 320
        )
        val connectedState = state.copy(network = liveWifi)
        assertEquals(liveWifi, connectedState.effectiveNetwork)

        val wifiDisabled = connectedState.copy(isWifiEnabled = false)
        assertFalse(wifiDisabled.effectiveNetwork.isConnected)
        assertEquals("Wi-Fi Off", wifiDisabled.effectiveNetwork.label)
        assertEquals(0, wifiDisabled.effectiveNetwork.signalLevel)

        val airplaneState = connectedState.copy(isAirplaneMode = true)
        assertFalse(airplaneState.effectiveNetwork.isConnected)
        assertEquals("Airplane Mode", airplaneState.effectiveNetwork.label)
        assertEquals(NetworkTransportType.OFFLINE, airplaneState.effectiveNetwork.transportType)
    }

    @Test
    fun appCatalog_containsAllCategoriesAndExpectedApps() {
        val googleApps = AppCatalog.allApps.filter { it.category == AppCategory.GOOGLE }
        val utilityApps = AppCatalog.allApps.filter { it.category == AppCategory.UTILITIES }
        val gameApps = AppCatalog.allApps.filter { it.category == AppCategory.GAMES }
        val systemApps = AppCatalog.allApps.filter { it.category == AppCategory.SYSTEM }

        assertTrue(googleApps.any { it.id == VirtualAppId.GMAIL })
        assertTrue(googleApps.any { it.id == VirtualAppId.YOUTUBE })
        assertTrue(googleApps.any { it.id == VirtualAppId.CHROME })
        assertTrue(googleApps.any { it.id == VirtualAppId.PLAY_STORE })
        assertTrue(utilityApps.any { it.id == VirtualAppId.CALCULATOR })
        assertTrue(gameApps.any { it.id == VirtualAppId.ROBLOX })
        assertTrue(systemApps.any { it.id == VirtualAppId.DIAGNOSTICS })
        assertEquals(22, AppCatalog.allApps.size)
    }

    @Test
    fun browserUrlHelper_normalizesDomainsBlocksUnsafeSchemesAndBuildsSearch() {
        assertEquals(
            BrowserInputResult.ValidWebUrl("https://developer.android.com"),
            BrowserUrlHelper.resolveInput("developer.android.com")
        )
        assertEquals(
            BrowserInputResult.ValidWebUrl("https://example.org/docs"),
            BrowserUrlHelper.resolveInput("https://example.org/docs")
        )
        assertTrue(
            BrowserUrlHelper.resolveInput("javascript:alert(1)") is BrowserInputResult.BlockedScheme
        )
        assertTrue(
            BrowserUrlHelper.resolveInput("file:///etc/passwd") is BrowserInputResult.BlockedScheme
        )
        val searchResult = BrowserUrlHelper.resolveInput("jetpack compose material 3")
        assertTrue(searchResult is BrowserInputResult.SearchQueryUrl)
        assertEquals(
            "https://www.google.com/search?q=jetpack+compose+material+3",
            (searchResult as BrowserInputResult.SearchQueryUrl).searchUrl
        )
    }

    @Test
    fun browserUiState_resolvesActiveTabSafely() {
        val t1 = BrowserTab(id = "tab-1", url = "https://www.google.com")
        val t2 = BrowserTab(id = "tab-2", url = "https://en.wikipedia.org", isPrivate = true)
        val state = BrowserUiState(tabs = listOf(t1, t2), activeTabId = "tab-2")
        assertEquals("tab-2", state.activeTab.id)
        assertTrue(state.activeTab.isPrivate)
    }

    @Test
    fun youtubeFormatter_formatsDurationsCountsAndUrls() {
        assertEquals("4:13", YouTubeFormatter.formatIsoDuration("PT4M13S"))
        assertEquals("1:02:05", YouTubeFormatter.formatIsoDuration("PT1H2M5S"))
        assertEquals("0:45", YouTubeFormatter.formatIsoDuration("PT45S"))
        assertEquals("1.3M", YouTubeFormatter.formatCompactCount(1_280_000L))
        assertEquals("9.4K", YouTubeFormatter.formatCompactCount(9_420L))
        assertEquals(
            "https://m.youtube.com/results?search_query=android+compose",
            YouTubeFormatter.buildWebSearchUrl("android compose")
        )
        assertEquals(
            "https://www.youtube-nocookie.com/embed/abc123?autoplay=1&playsinline=1&rel=0",
            YouTubeFormatter.buildEmbedUrl("abc123")
        )
    }

    @Test
    fun settingsModels_provideWallpapersPresetsAndUsDefaults() {
        assertEquals(8, WallpaperOption.entries.size)
        assertEquals(WallpaperOption.AURORA, WallpaperOption.fromId(null))
        assertEquals(WallpaperOption.HORIZON, WallpaperOption.fromId("horizon"))
        assertEquals(WallpaperOption.EMERALD, WallpaperOption.fromId("emerald"))
        assertEquals(WallpaperOption.OBSIDIAN, WallpaperOption.fromId("obsidian"))
        assertEquals(WallpaperOption.SUNSET_SOLAR, WallpaperOption.fromId("sunset_solar"))
        assertEquals(WallpaperOption.CYBER_VIOLET, WallpaperOption.fromId("cyber_violet"))
        assertEquals(WallpaperOption.SAKURA_MIST, WallpaperOption.fromId("sakura_mist"))
        assertEquals(WallpaperOption.FOREST_SLATE, WallpaperOption.fromId("forest_slate"))
        assertNotNull(WallpaperOption.AURORA.drawableRes)
        assertNull(WallpaperOption.OBSIDIAN.drawableRes)
        assertTrue(WallpaperOption.entries.all { it.drawableRes != null || it.gradientColors.size >= 2 })

        val usPreset = RegionOptions.presets.first { it.id == "us" }
        assertEquals("US", usPreset.region.countryCode)
        assertEquals("America/New_York", usPreset.region.timeZoneId)
        assertEquals("°F", usPreset.region.temperatureUnit)

        val jpPreset = RegionOptions.presets.first { it.id == "jp" }
        assertEquals("JPY", jpPreset.region.currencyCode)
        assertTrue(jpPreset.region.use24HourFormat)

        val persisted = PersistedSettings()
        assertEquals(WallpaperOption.AURORA, persisted.selectedWallpaper)
        assertEquals(70, SoundProfile().mediaVolume)
        assertTrue(persisted.isDarkDisplay)
    }

    @Test
    fun calculatorEngine_handlesStandardAndScientificMathAccurately() {
        val basic = CalculatorEngine.evaluate("2+3×4−(6÷2)")
        assertTrue(basic is EvalResult.Success)
        assertEquals("11", (basic as EvalResult.Success).formatted)

        val floatingFix = CalculatorEngine.evaluate("0.1+0.2")
        assertEquals("0.3", (floatingFix as EvalResult.Success).formatted)

        val trigDeg = CalculatorEngine.evaluate("sin(30)+cos(60)", AngleUnit.DEG)
        assertEquals("1", (trigDeg as EvalResult.Success).formatted)

        val trigRad = CalculatorEngine.evaluate("cos(π)", AngleUnit.RAD)
        assertEquals("-1", (trigRad as EvalResult.Success).formatted)

        val invTrig = CalculatorEngine.evaluate("sin⁻¹(0.5)", AngleUnit.DEG)
        assertEquals("30", (invTrig as EvalResult.Success).formatted)

        val sci = CalculatorEngine.evaluate("√(144)+log(1000)+5!", AngleUnit.DEG)
        assertEquals("135", (sci as EvalResult.Success).formatted)

        val powerRightAssoc = CalculatorEngine.evaluate("2^3^2")
        assertEquals("512", (powerRightAssoc as EvalResult.Success).formatted)

        val implicitMul = CalculatorEngine.evaluate("2(3+4)−50%")
        assertEquals("13.5", (implicitMul as EvalResult.Success).formatted)

        assertTrue(CalculatorEngine.evaluate("8÷0") is EvalResult.Error)
        assertTrue(CalculatorEngine.evaluate("tan(90)", AngleUnit.DEG) is EvalResult.Error)
        assertTrue(CalculatorEngine.evaluate("ln(-4)") is EvalResult.Error)
    }

    @Test
    fun calculatorViewModel_managesModesHistoryMemoryAndEditing() {
        val vm = CalculatorViewModel()
        assertEquals(CalculatorMode.STANDARD, vm.uiState.value.mode)

        vm.setMode(CalculatorMode.SCIENTIFIC)
        assertEquals(CalculatorMode.SCIENTIFIC, vm.uiState.value.mode)

        vm.appendDigit("1")
        vm.appendDigit("2")
        vm.appendOperator('×')
        vm.appendDigit("5")
        assertEquals("60", vm.uiState.value.livePreview)

        vm.evaluateEquals()
        assertEquals("60", vm.uiState.value.expression)
        assertEquals(1, vm.uiState.value.history.size)

        vm.memoryAdjust(add = true)
        assertTrue(vm.uiState.value.hasMemory)
        vm.clearAll()
        vm.memoryRecall()
        assertEquals("60", vm.uiState.value.expression)

        // Negate result and verify Ans parses Unicode minus cleanly
        vm.clearAll()
        vm.appendDigit("6")
        vm.appendDigit("0")
        vm.evaluateEquals()
        vm.toggleSign()
        assertEquals("−60", vm.uiState.value.lastAnswer)
        vm.clearAll()
        vm.appendToken("Ans")
        vm.appendOperator('+')
        vm.appendDigit("1")
        vm.appendDigit("0")
        vm.evaluateEquals()
        assertEquals("-50", vm.uiState.value.expression)

        // Scientific notation EE + negative exponent + decimal guard inside exponent
        vm.clearAll()
        vm.appendDigit("2")
        vm.appendScientificExponent()
        vm.appendOperator('−')
        vm.appendDigit("3")
        vm.appendDecimal()
        assertEquals("2E−3", vm.uiState.value.expression)
        vm.evaluateEquals()
        assertEquals("0.002", vm.uiState.value.expression)

        // Reciprocal 1/x
        vm.clearAll()
        vm.appendDigit("5")
        vm.appendReciprocal()
        vm.evaluateEquals()
        assertEquals("0.2", vm.uiState.value.expression)
    }

    @Test
    fun batteryStatusAndSettings_haveExpectedDefaultsAndModes() {
        val battery = BatteryStatus(levelPercent = 82, isCharging = true, pluggedSource = "AC Fast")
        assertEquals(82, battery.levelPercent)
        assertTrue(battery.isCharging)
        assertEquals("AC Fast", battery.pluggedSource)

        val settings = BatterySettings()
        assertEquals(BatteryPercentagePosition.BESIDE_ICON, settings.percentagePosition)
        assertFalse(settings.isPowerSaverEnabled)
        assertTrue(settings.showChargingAnimation)
        assertEquals(20, settings.lowBatteryThreshold)
        assertEquals(settings, PersistedSettings().batterySettings)
    }

    @Test
    fun cameraModelsAndGalleryState_workAsExpected() {
        assertEquals("1x", CameraFormatters.formatZoom(1.0f))
        assertEquals("0.5x", CameraFormatters.formatZoom(0.5f))
        assertEquals("2x", CameraFormatters.formatZoom(2.0f))
        assertEquals("512 KB", CameraFormatters.formatFileSize(512 * 1024L))
        assertEquals("1.5 MB", CameraFormatters.formatFileSize((1.5 * 1024 * 1024).toLong()))

        val monoMatrix = CameraFormatters.buildColorMatrixValues(CameraFilter.MONO, exposureEv = 1.0f)
        assertEquals(20, monoMatrix.size)
        assertEquals(0.33f, monoMatrix[0], 0.001f)
        assertEquals(26f, monoMatrix[4], 0.001f)

        assertEquals(CameraAspectRatio.RATIO_16_9, CameraAspectRatio.RATIO_4_3.next())
        assertEquals(CameraTimer.SEC_3, CameraTimer.OFF.next())
        assertEquals(CameraFlashMode.AUTO, CameraFlashMode.OFF.next())

        val p1 = CameraPhotoEntry(
            id = "a1",
            filePath = "/tmp/a1.jpg",
            capturedAtMillis = 2000L,
            timestampLabel = "Dec 9, 2026 • 5:00 AM",
            sourceLabel = "Sim: Sunset",
            isSimulated = true,
            lensLabel = "Rear 50MP",
            filter = CameraFilter.VIVID,
            zoomLevel = 1.0f,
            aspectRatioLabel = "4:3",
            widthPx = 1080,
            heightPx = 1440,
            fileSizeBytes = 204800L,
            isFavorite = false
        )
        val p2 = p1.copy(id = "a2", capturedAtMillis = 3000L, isFavorite = true)

        val state = CameraUiState(
            captureMode = CameraCaptureMode.SIMULATION,
            photos = listOf(p2, p1),
            selectedPhotoId = "a1",
            showFavoritesOnly = true
        )
        assertEquals(1, state.visiblePhotos.size)
        assertEquals("a2", state.visiblePhotos.first().id)
        assertEquals("a1", state.selectedPhoto?.id)
        assertEquals("a2", state.latestPhoto?.id)
    }

    @Test
    fun robloxModels_tycoonMathAndUrlSafetyWorkCorrectly() {
        val baseTycoon = TycoonState()
        assertEquals(1L, baseTycoon.rebirthMultiplier())
        assertEquals(1L, baseTycoon.bricksPerTap())
        assertEquals(0L, baseTycoon.bricksPerSecond())
        assertEquals(15L, baseTycoon.tapUpgradeCost())
        assertEquals(25L, baseTycoon.dropperCost())
        assertEquals(2500L, baseTycoon.rebirthThreshold())
        assertFalse(baseTycoon.canRebirth())

        val upgraded = TycoonState(
            bricks = 3000L,
            tapLevel = 3,
            dropperCount = 2,
            conveyorCount = 1,
            reactorCount = 1,
            rebirths = 1
        )
        assertEquals(2L, upgraded.rebirthMultiplier())
        assertEquals(10L, upgraded.bricksPerTap())
        assertEquals(152L, upgraded.bricksPerSecond())
        assertFalse(upgraded.canRebirth())
        assertTrue(upgraded.copy(bricks = 10_000L).canRebirth())

        assertEquals("850", RobloxFormatters.formatCompact(850L))
        assertEquals("1.5K", RobloxFormatters.formatCompact(1_500L))
        assertEquals("2M", RobloxFormatters.formatCompact(2_000_000L))

        assertEquals(
            "https://www.roblox.com/discover",
            RobloxUrlHelper.buildSearchUrl("   ")
        )
        assertEquals(
            "https://www.roblox.com/discover/?Keyword=blox+fruits",
            RobloxUrlHelper.buildSearchUrl("blox fruits")
        )
        assertTrue(RobloxUrlHelper.isSafeWebUrl("https://www.roblox.com/charts"))
        assertFalse(RobloxUrlHelper.isSafeWebUrl("javascript:alert(1)"))
        assertFalse(RobloxUrlHelper.isSafeWebUrl("file:///etc/passwd"))
        assertTrue(RobloxUrlHelper.isTrustedRobloxDomain("https://create.roblox.com"))
        assertFalse(RobloxUrlHelper.isTrustedRobloxDomain("https://example.com"))
        assertTrue(OfficialRobloxShortcuts.items.size >= 4)

        val uiState = RobloxUiState(
            selectedTab = RobloxTab.ARCADE,
            activeArcadeGame = ArcadeGameId.OBBY_RUNNER,
            bookmarks = listOf(
                SavedRobloxBookmark(
                    id = "b1",
                    title = "Discover",
                    url = RobloxUrlHelper.DISCOVER_HOME_URL,
                    savedAtMillis = 1000L
                )
            )
        )
        assertTrue(uiState.isCurrentPortalBookmarked)
    }

    @Test
    fun playStoreModels_catalogFilteringAndUrlSafetyWorkCorrectly() {
        assertEquals(AppCatalog.allApps.size, PlayStoreCatalog.allListings.size)

        val gamesOnly = PlayStoreUiState(selectedFilter = PlayStoreFilter.GAMES).filteredListings
        assertEquals(1, gamesOnly.size)
        assertEquals(VirtualAppId.ROBLOX, gamesOnly.first().appId)

        val searchCalc = PlayStoreUiState(searchQuery = "scientific").filteredListings
        assertTrue(searchCalc.any { it.appId == VirtualAppId.CALCULATOR })

        val stateWithRemoval = PlayStoreUiState(
            installedAppIds = VirtualAppId.entries.toSet() - VirtualAppId.ROBLOX
        )
        assertTrue(stateWithRemoval.totalInstalledStorageMb > 0)
        assertFalse(VirtualAppId.ROBLOX in stateWithRemoval.installedAppIds)

        assertEquals(
            "https://play.google.com/store/apps",
            PlayStoreUrlHelper.buildSearchUrl("")
        )
        assertEquals(
            "https://play.google.com/store/search?q=calculator&c=apps",
            PlayStoreUrlHelper.buildSearchUrl("calculator")
        )
        assertTrue(PlayStoreUrlHelper.isSafeWebUrl("https://play.google.com/store/games"))
        assertFalse(PlayStoreUrlHelper.isSafeWebUrl("javascript:alert(1)"))
        assertFalse(PlayStoreUrlHelper.isSafeWebUrl("file:///etc/hosts"))

        assertTrue(PlayStoreCatalog.byId(VirtualAppId.ROBLOX).isRemovable)
        assertTrue(PlayStoreCatalog.byId(VirtualAppId.NOTES).isRemovable)
        assertTrue(PlayStoreCatalog.byId(VirtualAppId.CAMERA).isRemovable)
        assertTrue(PlayStoreCatalog.byId(VirtualAppId.CALCULATOR).isRemovable)
        assertTrue(PlayStoreCatalog.byId(VirtualAppId.CHROME).isRemovable)
        assertFalse(PlayStoreCatalog.byId(VirtualAppId.PLAY_STORE).isRemovable)
        assertFalse(PlayStoreCatalog.byId(VirtualAppId.SETTINGS).isRemovable)

        assertNull(stateWithRemoval.batchUpdateProgress)
        val batchUpdating = PlayStoreUiState(
            isUpdatingAll = true,
            batchUpdateCompletedCount = 2,
            batchUpdateTotalCount = 4
        )
        assertEquals(0.5f, batchUpdating.batchUpdateProgress ?: 0f, 0.001f)

        val fractionalBatch = batchUpdating.copy(batchActiveSubProgress = 0.5f)
        assertEquals(0.625f, fractionalBatch.batchUpdateProgress ?: 0f, 0.001f)

        val downloadingTask = AppInstallProgress(
            phase = AppInstallPhase.DOWNLOADING,
            progress = 0.5f,
            downloadedMb = 32f,
            totalMb = 64,
            speedMbps = 24.5f,
            isUpdate = false
        )
        assertEquals(50, downloadingTask.percent)
        assertFalse(downloadingTask.isIndeterminate)
        assertTrue(downloadingTask.statusSummary().contains("50%"))
        assertTrue(downloadingTask.statusSummary().contains("64 MB"))

        val verifyingTask = downloadingTask.copy(phase = AppInstallPhase.VERIFYING, progress = 1f)
        assertTrue(verifyingTask.isIndeterminate)
        assertTrue(verifyingTask.statusSummary().contains("Verifying"))

        val installingTask = downloadingTask.copy(phase = AppInstallPhase.INSTALLING, isUpdate = true)
        assertTrue(installingTask.isIndeterminate)
        assertEquals("Installing update...", installingTask.statusSummary())

        val stateWithTask = PlayStoreUiState(
            installTasks = mapOf(VirtualAppId.ROBLOX to downloadingTask)
        )
        assertEquals(0.5f, stateWithTask.installingProgress[VirtualAppId.ROBLOX] ?: 0f, 0.001f)
    }

    @Test
    fun robloxCatalogAnd3DEngine_filterAndProjectAccurately() {
        assertEquals(4, ArcadeGameId.entries.size)
        assertTrue(RobloxExperienceCatalog.items.size >= 6)
        assertTrue(RobloxExperienceCatalog.items.all { RobloxUrlHelper.isSafeWebUrl(it.robloxWebUrl) })

        val featured = RobloxUiState().featuredExperiences
        assertEquals(4, featured.size)
        assertTrue(featured.all { it.isFeatured })

        val tycoonMatches = RobloxExperienceCatalog.filter(
            query = "tycoon",
            genre = RobloxCatalogGenre.ALL
        )
        assertEquals(1, tycoonMatches.size)
        assertEquals(ArcadeGameId.BRICK_TYCOON, tycoonMatches.first().playableGameId)

        val favOnly = RobloxExperienceCatalog.filter(
            query = "",
            genre = RobloxCatalogGenre.ALL,
            favoriteIds = setOf("tower_of_neon"),
            favoritesOnly = true
        )
        assertEquals(1, favOnly.size)
        assertEquals("tower_of_neon", favOnly.first().id)

        val selectedState = RobloxUiState(selectedExperienceId = "tower_of_neon")
        assertEquals("Tower of Neon Climber", selectedState.selectedExperience?.title)

        // 3D Camera & Projection math checks
        val cam = Camera3DState(yawDeg = 350f, pitchDeg = 70f, zoom = 1.0f)
        val orbited = cam.orbited(deltaYawDeg = 25f, deltaPitchDeg = 20f)
        assertEquals(15f, orbited.yawDeg, 0.001f)
        assertEquals(Roblox3DEngine.MAX_PITCH_DEG, orbited.pitchDeg, 0.001f)

        val zoomed = cam.zoomed(deltaZoom = 5.0f)
        assertEquals(Roblox3DEngine.MAX_ZOOM, zoomed.zoom, 0.001f)

        val originProj = Roblox3DEngine.projectPoint(
            point = Vec3(0f, 0f, 0f),
            yawDeg = 0f,
            pitchDeg = 0f,
            zoom = 1f,
            viewportWidth = 400f,
            viewportHeight = 300f
        )
        assertNotNull(originProj)
        assertEquals(200f, originProj!!.x, 0.5f)
        assertEquals(162f, originProj.y, 0.5f)

        // Point behind the camera near plane should return null
        val behindCamera = Roblox3DEngine.projectPoint(
            point = Vec3(0f, 0f, 20f),
            yawDeg = 0f,
            pitchDeg = 0f,
            zoom = 1f,
            viewportWidth = 400f,
            viewportHeight = 300f,
            cameraDistance = 11.5f
        )
        assertNull(behindCamera)

        Roblox3DSceneTheme.entries.forEach { theme ->
            val voxels = Roblox3DEngine.buildSceneVoxels(theme, timeSec = 1.2f, emoteProgress = 0.5f)
            assertTrue("Expected non-empty 3D scene for $theme", voxels.size >= 8)
        }
    }

    @Test
    fun webViewRecoveryPolicy_detectsEmulatorsAndLimitsAutoRecovery() {
        assertTrue(WebViewRecoveryPolicy.shouldAutoRecover(0))
        assertFalse(WebViewRecoveryPolicy.shouldAutoRecover(WebViewRecoveryPolicy.MAX_AUTO_RECOVERIES))

        assertTrue(
            WebViewRecoveryPolicy.isEmulatorEnvironment(
                fingerprint = "google/sdk_gphone64_x86_64/emu64x:15/...",
                model = "sdk_gphone64_x86_64",
                manufacturer = "Google",
                hardware = "ranchu",
                product = "sdk_gphone64_x86_64"
            )
        )
        assertTrue(
            WebViewRecoveryPolicy.isEmulatorEnvironment(
                fingerprint = "google/aosp_cf_x86_64_phone/vsoc_x86_64:15/...",
                model = "Cuttlefish x86_64 phone",
                manufacturer = "Google",
                hardware = "cutf86",
                product = "aosp_cf_x86_64_phone"
            )
        )
        assertFalse(
            WebViewRecoveryPolicy.isEmulatorEnvironment(
                fingerprint = "google/husky/husky:15/AP3A...",
                model = "Pixel 8 Pro",
                manufacturer = "Google",
                hardware = "husky",
                product = "husky"
            )
        )
    }

    @Test
    fun virtualAppsModels_formattersMapsAndTranslateWorkAccurately() {
        assertEquals("555", DialerFormatter.formatDigits("555"))
        assertEquals("555-0148", DialerFormatter.formatDigits("5550148"))
        assertEquals("(555) 014-8291", DialerFormatter.formatDigits("5550148291"))
        assertEquals("*#06#", DialerFormatter.formatDigits("*#06#"))
        assertEquals("02:05", DialerFormatter.formatCallDuration(125))

        assertEquals("01:02.34", ClockFormatters.formatStopwatchMillis(62_345L))
        assertEquals("05:00", ClockFormatters.formatTimerSeconds(300))

        val from = MapsEngine.landmarks.first()
        val to = MapsEngine.landmarks.last()
        assertEquals(0.0 to 0, MapsEngine.estimateRoute(from, from))
        val (distKm, driveMins) = MapsEngine.estimateRoute(from, to)
        assertTrue(distKm > 0.0)
        assertTrue(driveMins >= 3)

        val spanishHello = TranslateEngine.translate("Hello", TranslateLanguage.ENGLISH, TranslateLanguage.SPANISH)
        assertEquals("Hola", spanishHello.translatedText)
        assertTrue(spanishHello.isExactPhraseMatch)

        val frenchWord = TranslateEngine.translate("cold water", TranslateLanguage.ENGLISH, TranslateLanguage.FRENCH)
        assertEquals("cold eau", frenchWord.translatedText)
        assertFalse(frenchWord.isExactPhraseMatch)

        val state = VirtualAppsUiState()
        assertTrue(state.contacts.isNotEmpty())
        assertTrue(state.smsThreads.isNotEmpty())
        assertTrue(state.emails.isNotEmpty())
        assertTrue(state.notes.isNotEmpty())
        assertTrue(state.calendarEvents.isNotEmpty())
        assertTrue(state.files.isNotEmpty())
        assertTrue(state.driveItems.isNotEmpty())
        assertTrue(state.samplePhotos.isNotEmpty())
    }

    @Test
    fun edgeGesturePolicy_resolvesHomeRecentsAndRecentAppSwitching() {
        val recents = listOf(VirtualAppId.CHROME, VirtualAppId.YOUTUBE, VirtualAppId.CALCULATOR)

        // From Home, swiping right enters the most recent app
        assertEquals(
            VirtualAppId.CHROME,
            EdgeGesturePolicy.resolveHorizontalSwitchTarget(
                activeAppId = null,
                recentApps = recents,
                direction = GestureSwitchDirection.TO_OLDER_RECENT
            )
        )
        // From Home, swiping left has no newer app
        assertNull(
            EdgeGesturePolicy.resolveHorizontalSwitchTarget(
                activeAppId = null,
                recentApps = recents,
                direction = GestureSwitchDirection.TO_NEWER_RECENT
            )
        )

        // Stepping across recent apps: CHROME -> YOUTUBE -> CALCULATOR -> null
        assertEquals(
            VirtualAppId.YOUTUBE,
            EdgeGesturePolicy.resolveHorizontalSwitchTarget(
                activeAppId = VirtualAppId.CHROME,
                recentApps = recents,
                direction = GestureSwitchDirection.TO_OLDER_RECENT
            )
        )
        assertEquals(
            VirtualAppId.CALCULATOR,
            EdgeGesturePolicy.resolveHorizontalSwitchTarget(
                activeAppId = VirtualAppId.YOUTUBE,
                recentApps = recents,
                direction = GestureSwitchDirection.TO_OLDER_RECENT
            )
        )
        assertNull(
            EdgeGesturePolicy.resolveHorizontalSwitchTarget(
                activeAppId = VirtualAppId.CALCULATOR,
                recentApps = recents,
                direction = GestureSwitchDirection.TO_OLDER_RECENT
            )
        )

        // Stepping back toward newer recent apps: CALCULATOR -> YOUTUBE -> CHROME -> null
        assertEquals(
            VirtualAppId.YOUTUBE,
            EdgeGesturePolicy.resolveHorizontalSwitchTarget(
                activeAppId = VirtualAppId.CALCULATOR,
                recentApps = recents,
                direction = GestureSwitchDirection.TO_NEWER_RECENT
            )
        )
        assertEquals(
            VirtualAppId.CHROME,
            EdgeGesturePolicy.resolveHorizontalSwitchTarget(
                activeAppId = VirtualAppId.YOUTUBE,
                recentApps = recents,
                direction = GestureSwitchDirection.TO_NEWER_RECENT
            )
        )
        assertNull(
            EdgeGesturePolicy.resolveHorizontalSwitchTarget(
                activeAppId = VirtualAppId.CHROME,
                recentApps = recents,
                direction = GestureSwitchDirection.TO_NEWER_RECENT
            )
        )

        // Empty recents returns null
        assertNull(
            EdgeGesturePolicy.resolveHorizontalSwitchTarget(
                activeAppId = null,
                recentApps = emptyList(),
                direction = GestureSwitchDirection.TO_OLDER_RECENT
            )
        )

        // Bottom swipe outcomes from an active app
        assertEquals(
            BottomSwipeOutcome.CANCEL,
            EdgeGesturePolicy.resolveBottomSwipeOutcome(
                dragUpPx = 20f,
                velocityY = -50f,
                heldInRecentsZone = false,
                hasForegroundLayer = true,
                hasRecentApps = true,
                homeThresholdPx = 160f,
                recentsThresholdPx = 75f,
                flingVelocityThreshold = 1000f
            )
        )
        assertEquals(
            BottomSwipeOutcome.HOME,
            EdgeGesturePolicy.resolveBottomSwipeOutcome(
                dragUpPx = 180f,
                velocityY = -100f,
                heldInRecentsZone = false,
                hasForegroundLayer = true,
                hasRecentApps = true,
                homeThresholdPx = 160f,
                recentsThresholdPx = 75f,
                flingVelocityThreshold = 1000f
            )
        )
        assertEquals(
            BottomSwipeOutcome.HOME,
            EdgeGesturePolicy.resolveBottomSwipeOutcome(
                dragUpPx = 50f,
                velocityY = -1200f,
                heldInRecentsZone = false,
                hasForegroundLayer = true,
                hasRecentApps = true,
                homeThresholdPx = 160f,
                recentsThresholdPx = 75f,
                flingVelocityThreshold = 1000f
            )
        )
        assertEquals(
            BottomSwipeOutcome.RECENTS,
            EdgeGesturePolicy.resolveBottomSwipeOutcome(
                dragUpPx = 190f,
                velocityY = -10f,
                heldInRecentsZone = true,
                hasForegroundLayer = true,
                hasRecentApps = true,
                homeThresholdPx = 160f,
                recentsThresholdPx = 75f,
                flingVelocityThreshold = 1000f
            )
        )

        // Bottom swipe outcomes from Home screen
        assertEquals(
            BottomSwipeOutcome.OPEN_DRAWER,
            EdgeGesturePolicy.resolveBottomSwipeOutcome(
                dragUpPx = 100f,
                velocityY = -200f,
                heldInRecentsZone = false,
                hasForegroundLayer = false,
                hasRecentApps = true,
                homeThresholdPx = 160f,
                recentsThresholdPx = 75f,
                flingVelocityThreshold = 1000f
            )
        )
        assertEquals(
            BottomSwipeOutcome.RECENTS,
            EdgeGesturePolicy.resolveBottomSwipeOutcome(
                dragUpPx = 95f,
                velocityY = 0f,
                heldInRecentsZone = true,
                hasForegroundLayer = false,
                hasRecentApps = true,
                homeThresholdPx = 160f,
                recentsThresholdPx = 75f,
                flingVelocityThreshold = 1000f
            )
        )

        // Transform math bounds
        assertEquals(1.0f, dragDistanceToScale(0f), 0.001f)
        assertEquals(0.76f, dragDistanceToScale(1f), 0.001f)
        assertEquals(0f, dragDistanceToCornerDp(0f), 0.001f)
        assertEquals(28f, dragDistanceToCornerDp(1f), 0.001f)
        assertEquals(0.5f, horizontalDragToProgress(110f, 400f), 0.001f)
    }

    @Test
    fun feedbackSoundSynthesis_generatesSubtlePcmAndRespectsDnd() {
        val defaults = SoundProfile()
        assertTrue(defaults.hapticsEnabled)
        assertTrue(defaults.touchSoundsEnabled)

        assertEquals(0f, FeedbackSoundSynthesis.computeVolumeGain(70, isDoNotDisturb = true), 0.0001f)
        assertEquals(0f, FeedbackSoundSynthesis.computeVolumeGain(0, isDoNotDisturb = false), 0.0001f)

        val midGain = FeedbackSoundSynthesis.computeVolumeGain(70, isDoNotDisturb = false)
        val fullGain = FeedbackSoundSynthesis.computeVolumeGain(100, isDoNotDisturb = false)
        assertTrue(midGain > 0f && midGain < fullGain)
        assertTrue(fullGain <= 0.42f)

        FeedbackCue.entries.forEach { cue ->
            val pcm = FeedbackSoundSynthesis.generateCuePcm(cue)
            assertTrue("Expected non-empty PCM for $cue", pcm.size >= 100)
            assertTrue("Expected non-silent waveform for $cue", pcm.any { it != 0.toShort() })
        }
    }

    @Test
    fun homeLayoutReducer_customizesGridDockWidgetsAndRoundTripsSerialization() {
        val initial = HomeScreenLayoutState()
        assertEquals(4, initial.gridColumns)
        assertTrue(initial.showIconLabels)
        assertEquals(2, initial.widgets.size)
        assertEquals(HomeWidgetType.CLOCK_THEME, initial.widgets.first().type)
        assertEquals(4, initial.dockApps.size)

        // Grid columns clamping & label toggling
        val dense = HomeLayoutReducer.setGridColumns(initial, 9)
        assertEquals(HomeLayoutReducer.MAX_COLUMNS, dense.gridColumns)
        val cozy = HomeLayoutReducer.setGridColumns(dense, 1)
        assertEquals(HomeLayoutReducer.MIN_COLUMNS, cozy.gridColumns)
        val noLabels = HomeLayoutReducer.toggleIconLabels(cozy)
        assertFalse(noLabels.showIconLabels)

        // Grid apps add / reorder / remove
        val addedGrid = HomeLayoutReducer.addAppToGrid(noLabels, VirtualAppId.TRANSLATE)
        assertTrue(VirtualAppId.TRANSLATE in addedGrid.gridApps)
        val movedLeft = HomeLayoutReducer.moveGridApp(addedGrid, VirtualAppId.TRANSLATE, -1)
        assertEquals(addedGrid.gridApps.lastIndex - 1, movedLeft.gridApps.indexOf(VirtualAppId.TRANSLATE))
        val removedGrid = HomeLayoutReducer.removeAppFromGrid(movedLeft, VirtualAppId.TRANSLATE)
        assertFalse(VirtualAppId.TRANSLATE in removedGrid.gridApps)

        // Dock pinning up to MAX_DOCK_APPS + reorder + replaceLastIfFull
        val pinned5 = HomeLayoutReducer.pinAppToDock(removedGrid, VirtualAppId.SETTINGS)
        assertEquals(5, pinned5.dockApps.size)
        assertEquals(VirtualAppId.SETTINGS, pinned5.dockApps.last())
        val swappedDock = HomeLayoutReducer.pinAppToDock(pinned5, VirtualAppId.ROBLOX, replaceLastIfFull = true)
        assertEquals(5, swappedDock.dockApps.size)
        assertEquals(VirtualAppId.ROBLOX, swappedDock.dockApps.last())
        val reorderedDock = HomeLayoutReducer.moveDockApp(swappedDock, VirtualAppId.ROBLOX, -2)
        assertEquals(2, reorderedDock.dockApps.indexOf(VirtualAppId.ROBLOX))

        // Widgets add / resize / reorder / remove
        val withNotes = HomeLayoutReducer.addWidget(reorderedDock, HomeWidgetType.QUICK_NOTES)
        assertEquals(3, withNotes.widgets.size)
        val compactNotes = HomeLayoutReducer.toggleWidgetCompact(withNotes, HomeWidgetType.QUICK_NOTES)
        assertTrue(compactNotes.widgets.first { it.type == HomeWidgetType.QUICK_NOTES }.isCompact)
        val movedWidget = HomeLayoutReducer.moveWidget(compactNotes, HomeWidgetType.QUICK_NOTES, -1)
        assertEquals(HomeWidgetType.QUICK_NOTES, movedWidget.widgets[1].type)

        // Interactive checklist task toggle & add
        val withTask = HomeLayoutReducer.addQuickTask(movedWidget, "Pin Chrome to dock")
        assertEquals(initial.quickTasks.size + 1, withTask.quickTasks.size)
        val toggledTask = HomeLayoutReducer.toggleQuickTask(withTask, withTask.quickTasks.first().id)
        assertEquals(!withTask.quickTasks.first().isDone, toggledTask.quickTasks.first().isDone)

        // Grid rows, presets, icon packs & icon scale
        assertEquals(6, HomeIconPack.entries.size)
        assertEquals(5, HomeGridSizePreset.entries.size)
        assertEquals(5, initial.gridRows)
        assertEquals(HomeIconPack.CLASSIC_SQUIRCLE, initial.iconPack)
        assertEquals(HomeIconSize.MEDIUM, initial.iconSize)

        val presetCompact = HomeLayoutReducer.applyGridPreset(toggledTask, HomeGridSizePreset.ULTRA_5X6)
        assertEquals(5, presetCompact.gridColumns)
        assertEquals(6, presetCompact.gridRows)
        assertEquals(HomeGridSizePreset.ULTRA_5X6, HomeGridSizePreset.matching(presetCompact.gridColumns, presetCompact.gridRows))

        val clampedRows = HomeLayoutReducer.setGridRows(presetCompact, 99)
        assertEquals(HomeLayoutReducer.MAX_ROWS, clampedRows.gridRows)
        val cozyRows = HomeLayoutReducer.setGridRows(clampedRows, 1)
        assertEquals(HomeLayoutReducer.MIN_ROWS, cozyRows.gridRows)

        val styled = HomeLayoutReducer.setIconSize(
            HomeLayoutReducer.setIconPack(cozyRows, HomeIconPack.NEON_DARK),
            HomeIconSize.LARGE
        )
        assertEquals(HomeIconPack.NEON_DARK, styled.iconPack)
        assertEquals(HomeIconSize.LARGE, styled.iconSize)
        assertEquals(HomeIconPack.GLASS_FROST, HomeIconPack.fromName("GLASS_FROST"))
        assertEquals(HomeIconPack.CLASSIC_SQUIRCLE, HomeIconPack.fromName("UNKNOWN_PACK"))

        // Serialization v2 encode / decode round-trip
        val encoded = HomeLayoutReducer.encode(styled)
        assertTrue(encoded.startsWith("v2|"))
        val decoded = HomeLayoutReducer.decode(encoded)
        assertEquals(styled, decoded)

        // Backward-compatible v1 decode preserves legacy columns/widgets/grid/dock and defaults new style fields
        val legacyV1 = "v1|3|0|CLOCK_THEME:1|YOUTUBE,SETTINGS|PHONE,CHROME|task_1~0~Legacy task"
        val decodedLegacy = HomeLayoutReducer.decode(legacyV1)
        assertEquals(3, decodedLegacy.gridColumns)
        assertEquals(5, decodedLegacy.gridRows)
        assertFalse(decodedLegacy.showIconLabels)
        assertEquals(HomeIconPack.CLASSIC_SQUIRCLE, decodedLegacy.iconPack)
        assertEquals(HomeIconSize.MEDIUM, decodedLegacy.iconSize)
        assertEquals(listOf(VirtualAppId.YOUTUBE, VirtualAppId.SETTINGS), decodedLegacy.gridApps)
        assertEquals(listOf(VirtualAppId.PHONE, VirtualAppId.CHROME), decodedLegacy.dockApps)

        // Sanitize when an app is uninstalled
        val installedSubset = VirtualAppId.entries.toSet() - VirtualAppId.ROBLOX - VirtualAppId.YOUTUBE
        val sanitized = HomeLayoutReducer.sanitizeForInstalledApps(decoded, installedSubset)
        assertFalse(VirtualAppId.ROBLOX in sanitized.dockApps)
        assertFalse(VirtualAppId.YOUTUBE in sanitized.gridApps)

        // Invalid encoded string falls back cleanly to defaults
        assertEquals(HomeScreenLayoutState(), HomeLayoutReducer.decode("corrupted_payload"))
    }

    @Test
    fun notificationCenterReducer_managesDismissReplySnoozeAndHistory() {
        val base = SmartphoneUiState(
            notifications = NotificationCenterReducer.initialActiveNotifications(),
            notificationHistory = NotificationCenterReducer.initialNotificationHistory()
        )
        assertTrue(base.notifications.size >= 4)
        assertTrue(base.notificationHistory.size >= 3)
        assertTrue(base.unreadNotificationCount >= 3)

        // Inline reply records reply text, marks read, and logs REPLIED entry in history
        val msgId = base.notifications.first { it.supportsQuickReply }.id
        val replied = NotificationCenterReducer.replyToNotification(
            state = base,
            notificationId = msgId,
            replyText = "On my way!",
            archivedAtLabel = "4:15 PM",
            nowMillis = 10_000L
        )
        val repliedNotif = replied.notifications.first { it.id == msgId }
        assertEquals("On my way!", repliedNotif.repliedText)
        assertFalse(repliedNotif.isUnread)
        assertEquals(NotificationArchiveReason.REPLIED, replied.notificationHistory.first().archivedReason)

        // Dismiss moves notification from active list into history
        val dismissed = NotificationCenterReducer.dismissNotification(
            state = replied,
            notificationId = msgId,
            archivedAtLabel = "4:16 PM",
            nowMillis = 11_000L
        )
        assertFalse(dismissed.notifications.any { it.id == msgId })
        assertEquals(NotificationArchiveReason.DISMISSED, dismissed.notificationHistory.first().archivedReason)

        // Restore brings history entry back into active notifications and switches to ACTIVE tab
        val historyIdToRestore = dismissed.notificationHistory.first().id
        val restored = NotificationCenterReducer.restoreFromHistory(
            state = dismissed.copy(activeShadeTab = NotificationShadeTab.HISTORY),
            historyId = historyIdToRestore,
            restoredTimeLabel = "4:17 PM"
        )
        assertEquals(NotificationShadeTab.ACTIVE, restored.activeShadeTab)
        assertFalse(restored.notificationHistory.any { it.id == historyIdToRestore })
        assertTrue(restored.notifications.first().isUnread)

        // Snooze removes notification temporarily and archives SNOOZED entry
        val snoozeTargetId = restored.notifications.last().id
        val (snoozedState, snoozedNotif) = NotificationCenterReducer.snoozeNotification(
            state = restored,
            notificationId = snoozeTargetId,
            archivedAtLabel = "4:18 PM",
            nowMillis = 12_000L
        )
        assertNotNull(snoozedNotif)
        assertEquals(NotificationArchiveReason.SNOOZED, snoozedState.notificationHistory.first().archivedReason)

        // Filtering active and history entries works accurately
        val msgOnly = NotificationCenterReducer.filterActive(base.notifications, NotificationCategory.MESSAGES)
        assertTrue(msgOnly.all { it.category == NotificationCategory.MESSAGES })
        val replySearch = NotificationCenterReducer.filterHistory(replied.notificationHistory, "replied")
        assertTrue(replySearch.isNotEmpty())

        // Disabling history recording prevents dismissed alerts from being appended
        val historyPaused = NotificationCenterReducer.dismissNotification(
            state = base.copy(isNotificationHistoryEnabled = false),
            notificationId = msgId,
            archivedAtLabel = "4:20 PM",
            nowMillis = 13_000L
        )
        assertEquals(base.notificationHistory.size, historyPaused.notificationHistory.size)

        // Clear all archives all remaining notifications, and clearHistory empties history
        val clearedAll = NotificationCenterReducer.clearAllNotifications(base, "4:21 PM", 14_000L)
        assertTrue(clearedAll.notifications.isEmpty())
        assertEquals(base.notificationHistory.size + base.notifications.size, clearedAll.notificationHistory.size)
        val emptiedHistory = NotificationCenterReducer.clearHistory(clearedAll)
        assertTrue(emptiedHistory.notificationHistory.isEmpty())
    }

    @Test
    fun playStoreUpdateCenter_waveVersionsAndBatchSizesWorkCorrectly() {
        assertEquals("132.0.0", PlayStoreVersionHelper.versionForWave("132.0.0", 0))
        assertEquals("132.0.1", PlayStoreVersionHelper.versionForWave("132.0.0", 1))
        assertEquals("44.2.20", PlayStoreVersionHelper.versionForWave("44.2.18", 2))

        assertEquals(AutoUpdatePolicy.WIFI_ONLY, AutoUpdatePolicy.fromName(null))
        assertEquals(AutoUpdatePolicy.ANY_NETWORK, AutoUpdatePolicy.fromName("ANY_NETWORK"))
        assertEquals(AutoUpdatePolicy.DISABLED, AutoUpdatePolicy.fromName("DISABLED"))

        val state = PlayStoreUiState()
        assertEquals(AppCatalog.allApps.size, state.pendingUpdateIds.size)
        assertEquals(VirtualAppId.entries.toSet(), state.pendingUpdateIds)
        assertTrue(PlayStoreCatalog.allListings.all { it.version != it.updatedVersion })
        assertTrue(state.pendingUpdateTotalMb > 400)
        assertTrue(state.playStoreHasSelfUpdate)

        val chrome = PlayStoreCatalog.byId(VirtualAppId.CHROME)
        assertEquals(chrome.version, state.currentVersionOf(chrome))
        assertEquals(chrome.updatedVersion, state.targetUpdateVersionOf(chrome))

        val settings = PlayStoreCatalog.byId(VirtualAppId.SETTINGS)
        assertEquals("15.0", state.currentVersionOf(settings))
        assertEquals("15.1", state.targetUpdateVersionOf(settings))

        val playStore = PlayStoreCatalog.byId(VirtualAppId.PLAY_STORE)
        assertEquals("44.2.18", state.currentVersionOf(playStore))
        assertEquals("44.2.19", state.targetUpdateVersionOf(playStore))
        val syncedSelf = state.copy(playStoreBuildVersion = "44.2.19", playStoreHasSelfUpdate = false)
        assertEquals("44.2.19", syncedSelf.currentVersionOf(playStore))
        assertEquals("44.2.19", syncedSelf.targetUpdateVersionOf(playStore))

        val wave2 = state.copy(updateWave = 1, updatedAppIds = setOf(VirtualAppId.CHROME))
        assertEquals("132.0.1", wave2.currentVersionOf(chrome))
        assertEquals("132.0.2", wave2.targetUpdateVersionOf(chrome))
    }

    @Test
    fun themePreferenceMode_resolvesDarkLightSystemAndOledDefaults() {
        assertTrue(ThemePreferenceMode.DARK.resolveDark(systemIsDark = false))
        assertFalse(ThemePreferenceMode.LIGHT.resolveDark(systemIsDark = true))
        assertTrue(ThemePreferenceMode.SYSTEM.resolveDark(systemIsDark = true))
        assertFalse(ThemePreferenceMode.SYSTEM.resolveDark(systemIsDark = false))

        assertEquals(ThemePreferenceMode.DARK, ThemePreferenceMode.fromName(null, fallbackDark = true))
        assertEquals(ThemePreferenceMode.LIGHT, ThemePreferenceMode.fromName(null, fallbackDark = false))
        assertEquals(ThemePreferenceMode.SYSTEM, ThemePreferenceMode.fromName("SYSTEM"))

        val defaultState = SmartphoneUiState()
        assertTrue(defaultState.isDarkDisplay)
        assertEquals(ThemePreferenceMode.DARK, defaultState.themePreferenceMode)
        assertFalse(defaultState.isOledDarkEnabled)

        val defaultPersisted = PersistedSettings()
        assertTrue(defaultPersisted.isDarkDisplay)
        assertEquals(ThemePreferenceMode.DARK, defaultPersisted.themePreferenceMode)
        assertFalse(defaultPersisted.isOledDarkEnabled)
        assertTrue(defaultPersisted.isWifiEnabled)
        assertTrue(defaultPersisted.isBluetoothEnabled)
        assertEquals("ProEdu-5G", defaultPersisted.selectedWifiSsid)
    }

    @Test
    fun connectivitySettings_wifiBluetoothSummariesAndCatalogWorkCorrectly() {
        val base = SmartphoneUiState(
            network = NetworkStatus(
                isConnected = true,
                isValidated = true,
                transportType = NetworkTransportType.WIFI,
                label = "Wi-Fi",
                signalLevel = 4,
                downlinkMbps = 320
            )
        )
        assertEquals("Connected • ProEdu-5G", base.wifiStatusSummary)
        assertEquals("On • 1 connected", base.bluetoothStatusSummary)

        val wifiOff = base.copy(isWifiEnabled = false)
        assertEquals("Off", wifiOff.wifiStatusSummary)

        val btOff = base.copy(isBluetoothEnabled = false)
        assertEquals("Off", btOff.bluetoothStatusSummary)

        val btReady = base.copy(connectedBluetoothDeviceIds = emptySet())
        assertEquals("On • Ready to pair", btReady.bluetoothStatusSummary)

        val airplaneOn = base.copy(isAirplaneMode = true)
        assertEquals("Airplane Mode active", airplaneOn.wifiStatusSummary)
        assertEquals("Off (Airplane Mode)", airplaneOn.bluetoothStatusSummary)

        assertEquals(4, com.example.simulator.settings.ConnectivityCatalog.wifiNetworks.size)
        assertEquals(4, com.example.simulator.settings.ConnectivityCatalog.bluetoothAccessories.size)
        assertEquals("Device Info", com.example.simulator.settings.SettingsSubScreen.ABOUT.title)
        assertEquals("Bluetooth & Devices", com.example.simulator.settings.SettingsSubScreen.BLUETOOTH.title)
    }

    @Test
    fun volumeControlLogic_clampsMapsPointersAndTogglesMuteCorrectly() {
        assertEquals(0, VolumeControlLogic.clampPercent(-15))
        assertEquals(100, VolumeControlLogic.clampPercent(145))
        assertEquals(64, VolumeControlLogic.clampPercent(64))

        assertEquals(100, VolumeControlLogic.verticalPointerToPercent(yPx = 0f, trackHeightPx = 200f))
        assertEquals(50, VolumeControlLogic.verticalPointerToPercent(yPx = 100f, trackHeightPx = 200f))
        assertEquals(0, VolumeControlLogic.verticalPointerToPercent(yPx = 200f, trackHeightPx = 200f))
        assertEquals(100, VolumeControlLogic.verticalPointerToPercent(yPx = -20f, trackHeightPx = 200f))
        assertEquals(0, VolumeControlLogic.verticalPointerToPercent(yPx = 250f, trackHeightPx = 200f))

        assertEquals(0, VolumeControlLogic.stepBucket(9))
        assertEquals(7, VolumeControlLogic.stepBucket(74))
        assertEquals(10, VolumeControlLogic.stepBucket(100))

        // Mute saves previous non-zero volume; unmute restores it
        val (mutedVol, savedPreMute) = VolumeControlLogic.computeMuteToggleResult(currentVolume = 65, preMuteVolume = 50)
        assertEquals(0, mutedVol)
        assertEquals(65, savedPreMute)

        val (restoredVol, restoredPreMute) = VolumeControlLogic.computeMuteToggleResult(currentVolume = 0, preMuteVolume = savedPreMute)
        assertEquals(65, restoredVol)
        assertEquals(65, restoredPreMute)

        // Fallback when preMuteVolume was 0
        val (fallbackVol, _) = VolumeControlLogic.computeMuteToggleResult(currentVolume = 0, preMuteVolume = 0)
        assertEquals(70, fallbackVol)
    }
}
