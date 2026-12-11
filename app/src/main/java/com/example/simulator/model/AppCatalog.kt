package com.example.simulator.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Contacts
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Mail
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Message
import androidx.compose.material.icons.rounded.MonitorHeart
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shop
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.ui.theme.AppIconAmber
import com.example.ui.theme.AppIconBlue
import com.example.ui.theme.AppIconEmerald
import com.example.ui.theme.AppIconIndigo
import com.example.ui.theme.AppIconOrange
import com.example.ui.theme.AppIconRed
import com.example.ui.theme.AppIconSlate
import com.example.ui.theme.AppIconTeal
import com.example.ui.theme.AppIconViolet

enum class AppCategory(val label: String) {
    ALL("All"),
    GOOGLE("Google"),
    GAMES("Games"),
    UTILITIES("Utilities"),
    PRODUCTIVITY("Productivity"),
    SYSTEM("System")
}

enum class VirtualAppId {
    SEARCH,
    CHROME,
    GMAIL,
    YOUTUBE,
    MAPS,
    DRIVE,
    CALENDAR,
    PHOTOS,
    TRANSLATE,
    PLAY_STORE,
    ROBLOX,
    CALCULATOR,
    PHONE,
    MESSAGES,
    CONTACTS,
    CAMERA,
    GALLERY,
    FILES,
    CLOCK,
    NOTES,
    SETTINGS,
    DIAGNOSTICS
}

data class VirtualAppDescriptor(
    val id: VirtualAppId,
    val name: String,
    val category: AppCategory,
    val icon: ImageVector,
    val accentColor: Color,
    val summary: String,
    val badgeCount: Int = 0
)

object AppCatalog {
    val allApps: List<VirtualAppDescriptor> = listOf(
        VirtualAppDescriptor(
            id = VirtualAppId.SEARCH,
            name = "Search",
            category = AppCategory.GOOGLE,
            icon = Icons.Rounded.Search,
            accentColor = AppIconBlue,
            summary = "Web, images, news & suggestions"
        ),
        VirtualAppDescriptor(
            id = VirtualAppId.CHROME,
            name = "Chrome",
            category = AppCategory.GOOGLE,
            icon = Icons.Rounded.Language,
            accentColor = AppIconEmerald,
            summary = "Multi-tab browser & bookmarks"
        ),
        VirtualAppDescriptor(
            id = VirtualAppId.GMAIL,
            name = "Gmail",
            category = AppCategory.GOOGLE,
            icon = Icons.Rounded.Mail,
            accentColor = AppIconRed,
            summary = "OAuth email & inbox threads",
            badgeCount = 2
        ),
        VirtualAppDescriptor(
            id = VirtualAppId.YOUTUBE,
            name = "YouTube",
            category = AppCategory.GOOGLE,
            icon = Icons.Rounded.PlayCircle,
            accentColor = AppIconRed,
            summary = "Videos, channels & Shorts"
        ),
        VirtualAppDescriptor(
            id = VirtualAppId.MAPS,
            name = "Maps",
            category = AppCategory.GOOGLE,
            icon = Icons.Rounded.Map,
            accentColor = AppIconTeal,
            summary = "Places, routes & geolocation"
        ),
        VirtualAppDescriptor(
            id = VirtualAppId.DRIVE,
            name = "Drive",
            category = AppCategory.GOOGLE,
            icon = Icons.Rounded.Cloud,
            accentColor = AppIconAmber,
            summary = "Cloud documents & storage"
        ),
        VirtualAppDescriptor(
            id = VirtualAppId.CALENDAR,
            name = "Calendar",
            category = AppCategory.PRODUCTIVITY,
            icon = Icons.Rounded.CalendarMonth,
            accentColor = AppIconBlue,
            summary = "Monthly schedule & events"
        ),
        VirtualAppDescriptor(
            id = VirtualAppId.PHOTOS,
            name = "Photos",
            category = AppCategory.GOOGLE,
            icon = Icons.Rounded.PhotoLibrary,
            accentColor = AppIconOrange,
            summary = "Photo backup & albums"
        ),
        VirtualAppDescriptor(
            id = VirtualAppId.TRANSLATE,
            name = "Translate",
            category = AppCategory.GOOGLE,
            icon = Icons.Rounded.Translate,
            accentColor = AppIconIndigo,
            summary = "Instant language translation"
        ),
        VirtualAppDescriptor(
            id = VirtualAppId.PLAY_STORE,
            name = "Play Store",
            category = AppCategory.GOOGLE,
            icon = Icons.Rounded.Shop,
            accentColor = AppIconEmerald,
            summary = "Apps, games & virtual updates"
        ),
        VirtualAppDescriptor(
            id = VirtualAppId.ROBLOX,
            name = "Roblox",
            category = AppCategory.GAMES,
            icon = Icons.Rounded.SportsEsports,
            accentColor = AppIconRed,
            summary = "Playable arcade & Roblox.com hub"
        ),
        VirtualAppDescriptor(
            id = VirtualAppId.CALCULATOR,
            name = "Calculator",
            category = AppCategory.UTILITIES,
            icon = Icons.Rounded.Calculate,
            accentColor = AppIconTeal,
            summary = "Standard & scientific math"
        ),
        VirtualAppDescriptor(
            id = VirtualAppId.PHONE,
            name = "Phone",
            category = AppCategory.UTILITIES,
            icon = Icons.Rounded.Phone,
            accentColor = AppIconEmerald,
            summary = "Dial pad & call history"
        ),
        VirtualAppDescriptor(
            id = VirtualAppId.MESSAGES,
            name = "Messages",
            category = AppCategory.UTILITIES,
            icon = Icons.Rounded.Message,
            accentColor = AppIconBlue,
            summary = "SMS-style conversations",
            badgeCount = 1
        ),
        VirtualAppDescriptor(
            id = VirtualAppId.CONTACTS,
            name = "Contacts",
            category = AppCategory.PRODUCTIVITY,
            icon = Icons.Rounded.Contacts,
            accentColor = AppIconViolet,
            summary = "People, details & favorites"
        ),
        VirtualAppDescriptor(
            id = VirtualAppId.CAMERA,
            name = "Camera",
            category = AppCategory.UTILITIES,
            icon = Icons.Rounded.CameraAlt,
            accentColor = AppIconSlate,
            summary = "Photo capture & lens switcher"
        ),
        VirtualAppDescriptor(
            id = VirtualAppId.GALLERY,
            name = "Gallery",
            category = AppCategory.UTILITIES,
            icon = Icons.Rounded.PhotoLibrary,
            accentColor = AppIconAmber,
            summary = "Device images & viewer"
        ),
        VirtualAppDescriptor(
            id = VirtualAppId.FILES,
            name = "Files",
            category = AppCategory.PRODUCTIVITY,
            icon = Icons.Rounded.Folder,
            accentColor = AppIconOrange,
            summary = "Folders, upload & preview"
        ),
        VirtualAppDescriptor(
            id = VirtualAppId.CLOCK,
            name = "Clock",
            category = AppCategory.UTILITIES,
            icon = Icons.Rounded.AccessTime,
            accentColor = AppIconIndigo,
            summary = "World clock, timer & stopwatch"
        ),
        VirtualAppDescriptor(
            id = VirtualAppId.NOTES,
            name = "Notes",
            category = AppCategory.PRODUCTIVITY,
            icon = Icons.Rounded.EditNote,
            accentColor = AppIconAmber,
            summary = "Quick notes with auto-save"
        ),
        VirtualAppDescriptor(
            id = VirtualAppId.SETTINGS,
            name = "Settings",
            category = AppCategory.SYSTEM,
            icon = Icons.Rounded.Settings,
            accentColor = AppIconSlate,
            summary = "Region, network, display & OS"
        ),
        VirtualAppDescriptor(
            id = VirtualAppId.DIAGNOSTICS,
            name = "Diagnostics",
            category = AppCategory.SYSTEM,
            icon = Icons.Rounded.MonitorHeart,
            accentColor = AppIconViolet,
            summary = "Network, device & OAuth checks"
        )
    )

    val homeShortcutIds: List<VirtualAppId> = listOf(
        VirtualAppId.CHROME,
        VirtualAppId.YOUTUBE,
        VirtualAppId.CALCULATOR,
        VirtualAppId.SETTINGS
    )

    val secondaryHomeShortcutIds: List<VirtualAppId> = listOf(
        VirtualAppId.PLAY_STORE,
        VirtualAppId.ROBLOX,
        VirtualAppId.CAMERA,
        VirtualAppId.GALLERY
    )

    fun byId(id: VirtualAppId): VirtualAppDescriptor =
        allApps.first { it.id == id }
}
