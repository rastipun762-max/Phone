package com.example.simulator.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.simulator.model.HomeLayoutReducer
import com.example.simulator.model.NavigationMode
import com.example.simulator.model.RegionalConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "pro_edu_settings_prefs"
)

class SettingsPreferencesRepository(context: Context) {

    private val dataStore = context.applicationContext.settingsDataStore

    private object Keys {
        val COUNTRY_NAME = stringPreferencesKey("region_country_name")
        val COUNTRY_CODE = stringPreferencesKey("region_country_code")
        val LOCALE_TAG = stringPreferencesKey("region_locale_tag")
        val TIMEZONE_ID = stringPreferencesKey("region_timezone_id")
        val DATE_FORMAT = stringPreferencesKey("region_date_format")
        val USE_24_HOUR = booleanPreferencesKey("region_use_24h")
        val CURRENCY_CODE = stringPreferencesKey("region_currency_code")
        val TEMP_UNIT = stringPreferencesKey("region_temp_unit")
        val MEASUREMENT_SYSTEM = stringPreferencesKey("region_measurement_system")

        val WALLPAPER_ID = stringPreferencesKey("display_wallpaper_id")
        val DARK_DISPLAY = booleanPreferencesKey("display_dark_theme")
        val DO_NOT_DISTURB = booleanPreferencesKey("system_do_not_disturb")
        val SCREEN_BRIGHTNESS = floatPreferencesKey("display_brightness")
        val NAVIGATION_MODE = stringPreferencesKey("system_navigation_mode")
        val FRAMED_MODE = booleanPreferencesKey("system_framed_mode")

        val MEDIA_VOLUME = intPreferencesKey("sound_media_volume")
        val RING_VOLUME = intPreferencesKey("sound_ring_volume")
        val NOTIFICATION_VOLUME = intPreferencesKey("sound_notification_volume")
        val HAPTICS_ENABLED = booleanPreferencesKey("sound_haptics_enabled")
        val TOUCH_SOUNDS_ENABLED = booleanPreferencesKey("sound_touch_clicks_enabled")
        val CHARGING_SOUND_ENABLED = booleanPreferencesKey("sound_charging_enabled")

        val BATTERY_PERCENT_POS = stringPreferencesKey("battery_percentage_pos")
        val BATTERY_POWER_SAVER = booleanPreferencesKey("battery_power_saver")
        val BATTERY_CHARGING_ANIM = booleanPreferencesKey("battery_charging_anim")
        val BATTERY_LOW_THRESHOLD = intPreferencesKey("battery_low_threshold")
        val HOME_LAYOUT_ENCODED = stringPreferencesKey("home_screen_layout_encoded")
    }

    val settingsFlow: Flow<PersistedSettings> = dataStore.data.map { prefs ->
        val defaultRegion = RegionalConfig()
        val defaultSound = SoundProfile()
        val navName = prefs[Keys.NAVIGATION_MODE]
        val navMode = NavigationMode.entries.firstOrNull { it.name == navName }
            ?: NavigationMode.THREE_BUTTON

        PersistedSettings(
            region = RegionalConfig(
                countryName = prefs[Keys.COUNTRY_NAME] ?: defaultRegion.countryName,
                countryCode = prefs[Keys.COUNTRY_CODE] ?: defaultRegion.countryCode,
                localeTag = prefs[Keys.LOCALE_TAG] ?: defaultRegion.localeTag,
                timeZoneId = prefs[Keys.TIMEZONE_ID] ?: defaultRegion.timeZoneId,
                dateFormatPattern = prefs[Keys.DATE_FORMAT] ?: defaultRegion.dateFormatPattern,
                use24HourFormat = prefs[Keys.USE_24_HOUR] ?: defaultRegion.use24HourFormat,
                currencyCode = prefs[Keys.CURRENCY_CODE] ?: defaultRegion.currencyCode,
                temperatureUnit = prefs[Keys.TEMP_UNIT] ?: defaultRegion.temperatureUnit,
                measurementSystem = prefs[Keys.MEASUREMENT_SYSTEM] ?: defaultRegion.measurementSystem
            ),
            selectedWallpaper = WallpaperOption.fromId(prefs[Keys.WALLPAPER_ID]),
            isDarkDisplay = prefs[Keys.DARK_DISPLAY] ?: true,
            isDoNotDisturb = prefs[Keys.DO_NOT_DISTURB] ?: false,
            screenBrightness = (prefs[Keys.SCREEN_BRIGHTNESS] ?: 0.92f).coerceIn(0.35f, 1.0f),
            navigationMode = navMode,
            isFramedMode = prefs[Keys.FRAMED_MODE] ?: true,
            soundProfile = SoundProfile(
                mediaVolume = (prefs[Keys.MEDIA_VOLUME] ?: defaultSound.mediaVolume).coerceIn(0, 100),
                ringVolume = (prefs[Keys.RING_VOLUME] ?: defaultSound.ringVolume).coerceIn(0, 100),
                notificationVolume = (prefs[Keys.NOTIFICATION_VOLUME] ?: defaultSound.notificationVolume).coerceIn(0, 100),
                hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: defaultSound.hapticsEnabled,
                touchSoundsEnabled = prefs[Keys.TOUCH_SOUNDS_ENABLED] ?: defaultSound.touchSoundsEnabled,
                chargingSoundEnabled = prefs[Keys.CHARGING_SOUND_ENABLED] ?: defaultSound.chargingSoundEnabled
            ),
            batterySettings = BatterySettings(
                percentagePosition = BatteryPercentagePosition.entries.firstOrNull {
                    it.name == prefs[Keys.BATTERY_PERCENT_POS]
                } ?: BatteryPercentagePosition.BESIDE_ICON,
                isPowerSaverEnabled = prefs[Keys.BATTERY_POWER_SAVER] ?: false,
                showChargingAnimation = prefs[Keys.BATTERY_CHARGING_ANIM] ?: true,
                lowBatteryThreshold = (prefs[Keys.BATTERY_LOW_THRESHOLD] ?: 20).coerceIn(10, 30)
            ),
            homeLayout = HomeLayoutReducer.decode(prefs[Keys.HOME_LAYOUT_ENCODED])
        )
    }

    suspend fun saveSettings(settings: PersistedSettings) {
        dataStore.edit { prefs ->
            prefs[Keys.COUNTRY_NAME] = settings.region.countryName
            prefs[Keys.COUNTRY_CODE] = settings.region.countryCode
            prefs[Keys.LOCALE_TAG] = settings.region.localeTag
            prefs[Keys.TIMEZONE_ID] = settings.region.timeZoneId
            prefs[Keys.DATE_FORMAT] = settings.region.dateFormatPattern
            prefs[Keys.USE_24_HOUR] = settings.region.use24HourFormat
            prefs[Keys.CURRENCY_CODE] = settings.region.currencyCode
            prefs[Keys.TEMP_UNIT] = settings.region.temperatureUnit
            prefs[Keys.MEASUREMENT_SYSTEM] = settings.region.measurementSystem

            prefs[Keys.WALLPAPER_ID] = settings.selectedWallpaper.id
            prefs[Keys.DARK_DISPLAY] = settings.isDarkDisplay
            prefs[Keys.DO_NOT_DISTURB] = settings.isDoNotDisturb
            prefs[Keys.SCREEN_BRIGHTNESS] = settings.screenBrightness
            prefs[Keys.NAVIGATION_MODE] = settings.navigationMode.name
            prefs[Keys.FRAMED_MODE] = settings.isFramedMode

            prefs[Keys.MEDIA_VOLUME] = settings.soundProfile.mediaVolume
            prefs[Keys.RING_VOLUME] = settings.soundProfile.ringVolume
            prefs[Keys.NOTIFICATION_VOLUME] = settings.soundProfile.notificationVolume
            prefs[Keys.HAPTICS_ENABLED] = settings.soundProfile.hapticsEnabled
            prefs[Keys.TOUCH_SOUNDS_ENABLED] = settings.soundProfile.touchSoundsEnabled
            prefs[Keys.CHARGING_SOUND_ENABLED] = settings.soundProfile.chargingSoundEnabled

            prefs[Keys.BATTERY_PERCENT_POS] = settings.batterySettings.percentagePosition.name
            prefs[Keys.BATTERY_POWER_SAVER] = settings.batterySettings.isPowerSaverEnabled
            prefs[Keys.BATTERY_CHARGING_ANIM] = settings.batterySettings.showChargingAnimation
            prefs[Keys.BATTERY_LOW_THRESHOLD] = settings.batterySettings.lowBatteryThreshold
            prefs[Keys.HOME_LAYOUT_ENCODED] = HomeLayoutReducer.encode(settings.homeLayout)
        }
    }

    suspend fun resetToDefaults() {
        saveSettings(PersistedSettings())
    }
}
