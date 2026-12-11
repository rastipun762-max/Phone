package com.example.simulator.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DashboardCustomize
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Dock
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.ViewCarousel
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt
import com.example.R
import com.example.simulator.apps.VirtualCalendarEvent
import com.example.simulator.model.AppCatalog
import com.example.simulator.model.DeviceOrientation
import com.example.simulator.model.HomeLayoutReducer
import com.example.simulator.model.HomeScreenLayoutState
import com.example.simulator.model.NavigationMode
import com.example.simulator.model.SmartphoneUiState
import com.example.simulator.model.VirtualAppDescriptor
import com.example.simulator.model.VirtualAppId
import com.example.simulator.model.VirtualModal
import com.example.simulator.settings.BatteryPercentagePosition
import com.example.simulator.settings.BatterySettings
import com.example.ui.theme.AppIconRed
import com.example.ui.theme.BezelInnerObsidian
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ObsidianWallpaperBottom
import com.example.ui.theme.ObsidianWallpaperMid
import com.example.ui.theme.ObsidianWallpaperTop
import com.example.ui.theme.PhoneScreenScrimDark
import com.example.ui.theme.PhoneScreenScrimLight
import com.example.ui.theme.ProEduSky
import com.example.ui.theme.StatusOfflineRed
import com.example.ui.theme.StatusOnlineGreen

@Composable
fun VirtualHomeScreen(
    state: SmartphoneUiState,
    onPullDownShade: () -> Unit,
    onOpenAppDrawer: () -> Unit,
    onLaunchApp: (VirtualAppId) -> Unit,
    onRemoveRecentApp: (VirtualAppId) -> Unit,
    onOpenModal: (VirtualModal) -> Unit,
    onCloseModal: () -> Unit,
    onResumeHome: () -> Unit,
    onToggleOrientation: () -> Unit,
    onToggleFrameMode: () -> Unit,
    onToggleDisplayTheme: () -> Unit,
    onToggleTimeFormat: () -> Unit,
    onToggleNavigationMode: () -> Unit,
    removableAppIds: Set<VirtualAppId> = emptySet(),
    onDeleteApp: (VirtualAppId) -> Unit = {},
    onClearAllRecentApps: () -> Unit = {},
    onUpdateHomeLayout: (String, (HomeScreenLayoutState) -> HomeScreenLayoutState) -> Unit = { _, _ -> },
    onResetHomeLayout: () -> Unit = {},
    onToggleBatterySaver: () -> Unit = {},
    onOpenUrlInChrome: (String) -> Unit = {},
    onVolumeUp: () -> Unit = {},
    onVolumeDown: () -> Unit = {},
    calendarEvents: List<VirtualCalendarEvent> = emptyList(),
    modifier: Modifier = Modifier
) {
    val isDark = state.isDarkDisplay
    val primaryText = if (isDark) Color.White else MaterialTheme.colorScheme.onSurface
    val secondaryText = if (isDark) Color.White.copy(alpha = 0.78f) else MaterialTheme.colorScheme.onSurfaceVariant
    val cardSurface = if (isDark) PhoneScreenScrimDark else PhoneScreenScrimLight
    val feedback = LocalSimulatorFeedback.current
    val hostView = LocalView.current

    var isEditMode by remember { mutableStateOf(false) }
    var selectedEditAppId by remember { mutableStateOf<VirtualAppId?>(null) }
    var customizerTab by remember { mutableStateOf<HomeCustomizerTab?>(null) }
    var pendingDeleteApp by remember { mutableStateOf<VirtualAppDescriptor?>(null) }
    var statusNotice by remember { mutableStateOf<String?>(null) }

    val layout = state.homeLayout
    val visibleGridApps = remember(layout.gridApps, state.installedAppIds) {
        layout.gridApps.filter { it in state.installedAppIds }
    }
    val visibleDockApps = remember(layout.dockApps, state.installedAppIds) {
        layout.dockApps.filter { it in state.installedAppIds }
    }
    val columns = layout.gridColumns.coerceIn(HomeLayoutReducer.MIN_COLUMNS, HomeLayoutReducer.MAX_COLUMNS)
    val gridIconBoxSize: Dp = when (columns) {
        3 -> 54.dp
        5 -> 42.dp
        else -> 48.dp
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(isEditMode, customizerTab) {
                if (!isEditMode && customizerTab == null) {
                    detectVerticalDragGestures { _, dragAmount ->
                        if (dragAmount < -24f) {
                            onOpenAppDrawer()
                        } else if (dragAmount > 24f) {
                            onPullDownShade()
                        }
                    }
                }
            }
    ) {
        // Wallpaper Background (responds live to Settings selection)
        val wallpaperDrawable = state.selectedWallpaper.drawableRes
        if (wallpaperDrawable != null) {
            Image(
                painter = painterResource(id = wallpaperDrawable),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                ObsidianWallpaperTop,
                                ObsidianWallpaperMid,
                                ObsidianWallpaperBottom
                            )
                        )
                    )
            )
        }

        // Adaptive readability scrim
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    if (isDark) Color.Black.copy(alpha = 0.25f)
                    else Color.White.copy(alpha = 0.62f)
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Scrollable Interactive Widgets + Customizable App Grid Canvas
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Live Edit Mode Banner
                AnimatedVisibility(visible = isEditMode) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.92f),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_edit_mode_banner")
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = statusNotice ?: "Editing Home • Tap an app to move or pin",
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(
                                    onClick = {
                                        isEditMode = false
                                        selectedEditAppId = null
                                        statusNotice = null
                                    },
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 36.dp)
                                        .testTag("home_edit_done_button")
                                ) {
                                    Text("Done", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(
                                    color = MaterialTheme.colorScheme.primary,
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(50))
                                        .clickable { customizerTab = HomeCustomizerTab.WIDGETS }
                                        .testTag("home_add_widget_pill")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Widgets,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onPrimary,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "+ Widget",
                                            color = MaterialTheme.colorScheme.onPrimary,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                                Surface(
                                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(50))
                                        .clickable { customizerTab = HomeCustomizerTab.GRID }
                                        .testTag("home_grid_settings_pill")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Text(
                                            text = "${columns}× Grid",
                                            color = MaterialTheme.colorScheme.onSurface,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                                Surface(
                                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(50))
                                        .clickable { customizerTab = HomeCustomizerTab.DOCK }
                                        .testTag("home_dock_settings_pill")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Dock,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "Dock",
                                            color = MaterialTheme.colorScheme.onSurface,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Dynamic Interactive Widgets Stack
                if (layout.widgets.isEmpty()) {
                    Surface(
                        color = cardSurface,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, primaryText.copy(alpha = 0.14f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { customizerTab = HomeCustomizerTab.WIDGETS }
                            .testTag("home_empty_widgets_card")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Widgets,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Tap to add interactive widgets",
                                    color = primaryText,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "Add widget",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                } else {
                    layout.widgets.forEachIndexed { idx, placement ->
                        InteractiveHomeWidgetCard(
                            placement = placement,
                            index = idx,
                            totalWidgets = layout.widgets.size,
                            state = state,
                            primaryText = primaryText,
                            secondaryText = secondaryText,
                            cardSurface = cardSurface,
                            isEditMode = isEditMode,
                            calendarEvents = calendarEvents,
                            onToggleDisplayTheme = onToggleDisplayTheme,
                            onToggleTimeFormat = onToggleTimeFormat,
                            onToggleBatterySaver = onToggleBatterySaver,
                            onOpenModal = onOpenModal,
                            onPullDownShade = onPullDownShade,
                            onOpenAppDrawer = onOpenAppDrawer,
                            onLaunchApp = onLaunchApp,
                            onOpenUrlInChrome = onOpenUrlInChrome,
                            onVolumeUp = onVolumeUp,
                            onVolumeDown = onVolumeDown,
                            onUpdateLayout = onUpdateHomeLayout
                        )
                    }
                }

                // Selected Grid App Reorder / Pin / Delete Strip in Edit Mode
                val selectedApp = selectedEditAppId?.takeIf { it in visibleGridApps }?.let { AppCatalog.byId(it) }
                if (isEditMode && selectedApp != null) {
                    val idx = visibleGridApps.indexOf(selectedApp.id)
                    val isPinnedInDock = selectedApp.id in visibleDockApps
                    val isRemovable = selectedApp.id in removableAppIds
                    Surface(
                        color = cardSurface,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_selected_app_controls")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = selectedApp.name,
                                color = primaryText,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = {
                                        feedback?.trigger(FeedbackCue.GESTURE_TICK, hostView)
                                        onUpdateHomeLayout("Moved ${selectedApp.name} left") {
                                            HomeLayoutReducer.moveGridApp(it, selectedApp.id, -1)
                                        }
                                    },
                                    enabled = idx > 0,
                                    modifier = Modifier
                                        .size(36.dp)
                                        .testTag("home_move_app_left")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                        contentDescription = "Move ${selectedApp.name} left",
                                        tint = if (idx > 0) primaryText else secondaryText.copy(alpha = 0.3f),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        feedback?.trigger(FeedbackCue.GESTURE_TICK, hostView)
                                        onUpdateHomeLayout("Moved ${selectedApp.name} right") {
                                            HomeLayoutReducer.moveGridApp(it, selectedApp.id, 1)
                                        }
                                    },
                                    enabled = idx < visibleGridApps.lastIndex,
                                    modifier = Modifier
                                        .size(36.dp)
                                        .testTag("home_move_app_right")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                        contentDescription = "Move ${selectedApp.name} right",
                                        tint = if (idx < visibleGridApps.lastIndex) primaryText else secondaryText.copy(alpha = 0.3f),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        feedback?.trigger(FeedbackCue.GESTURE_COMMIT, hostView)
                                        onUpdateHomeLayout(
                                            if (isPinnedInDock) "Unpinned ${selectedApp.name} from Dock"
                                            else "Pinned ${selectedApp.name} to Dock"
                                        ) {
                                            if (isPinnedInDock) HomeLayoutReducer.removeAppFromDock(it, selectedApp.id)
                                            else HomeLayoutReducer.pinAppToDock(it, selectedApp.id, replaceLastIfFull = true)
                                        }
                                    },
                                    modifier = Modifier
                                        .size(36.dp)
                                        .testTag("home_pin_app_dock")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Dock,
                                        contentDescription = if (isPinnedInDock) "Unpin from Dock" else "Pin to Dock",
                                        tint = if (isPinnedInDock) StatusOnlineGreen else primaryText,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        feedback?.trigger(FeedbackCue.GESTURE_COMMIT, hostView)
                                        selectedEditAppId = null
                                        onUpdateHomeLayout("Removed ${selectedApp.name} from Home") {
                                            HomeLayoutReducer.removeAppFromGrid(it, selectedApp.id)
                                        }
                                    },
                                    modifier = Modifier
                                        .size(36.dp)
                                        .testTag("home_remove_app_grid")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Remove,
                                        contentDescription = "Remove ${selectedApp.name} from Home",
                                        tint = primaryText,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                if (isRemovable) {
                                    IconButton(
                                        onClick = { pendingDeleteApp = selectedApp },
                                        modifier = Modifier
                                            .size(36.dp)
                                            .testTag("home_uninstall_app_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.DeleteOutline,
                                            contentDescription = "Uninstall ${selectedApp.name}",
                                            tint = AppIconRed,
                                            modifier = Modifier.size(17.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Customizable Multi-Column App Launcher Grid
                val gridCells: List<VirtualAppId?> = remember(visibleGridApps, isEditMode) {
                    if (isEditMode && visibleGridApps.size < HomeLayoutReducer.MAX_GRID_APPS) {
                        visibleGridApps + null
                    } else {
                        visibleGridApps
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_custom_app_grid"),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    gridCells.chunked(columns).forEach { rowSlots ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            rowSlots.forEach { slotAppId ->
                                if (slotAppId == null) {
                                    HomeAddAppGridTile(
                                        iconSize = gridIconBoxSize,
                                        labelColor = primaryText,
                                        showLabel = layout.showIconLabels,
                                        onClick = { customizerTab = HomeCustomizerTab.GRID },
                                        modifier = Modifier.weight(1f)
                                    )
                                } else {
                                    val app = AppCatalog.byId(slotAppId)
                                    HomeGridAppIconTile(
                                        app = app,
                                        iconSize = gridIconBoxSize,
                                        labelColor = primaryText,
                                        showLabel = layout.showIconLabels,
                                        isEditMode = isEditMode,
                                        isSelected = isEditMode && selectedEditAppId == app.id,
                                        onClick = {
                                            if (isEditMode) {
                                                selectedEditAppId = if (selectedEditAppId == app.id) null else app.id
                                                statusNotice = "Selected ${app.name} • Move, pin to dock, or remove"
                                            } else {
                                                onLaunchApp(app.id)
                                            }
                                        },
                                        onLongClick = {
                                            feedback?.trigger(FeedbackCue.GESTURE_COMMIT, hostView)
                                            isEditMode = true
                                            selectedEditAppId = app.id
                                            statusNotice = "Editing ${app.name}"
                                        },
                                        onQuickRemove = {
                                            feedback?.trigger(FeedbackCue.GESTURE_TICK, hostView)
                                            if (selectedEditAppId == app.id) selectedEditAppId = null
                                            onUpdateHomeLayout("Removed ${app.name} from Home") {
                                                HomeLayoutReducer.removeAppFromGrid(it, app.id)
                                            }
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                            repeat(columns - rowSlots.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }

                // Quick Customize & Shade Controls Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = cardSurface,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, primaryText.copy(alpha = 0.14f)),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .clip(RoundedCornerShape(50))
                            .clickable { customizerTab = HomeCustomizerTab.WIDGETS }
                            .testTag("home_customize_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DashboardCustomize,
                                contentDescription = "Customize Home Screen",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Customize",
                                color = primaryText,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                        }
                    }

                    Surface(
                        color = if (isEditMode) MaterialTheme.colorScheme.primary else cardSurface,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(
                            1.dp,
                            if (isEditMode) MaterialTheme.colorScheme.primary else primaryText.copy(alpha = 0.14f)
                        ),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .clip(RoundedCornerShape(50))
                            .clickable {
                                isEditMode = !isEditMode
                                if (!isEditMode) {
                                    selectedEditAppId = null
                                    statusNotice = null
                                }
                            }
                            .testTag("home_edit_mode_toggle")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = if (isEditMode) "Finish editing home" else "Edit home layout",
                                tint = if (isEditMode) MaterialTheme.colorScheme.onPrimary else primaryText,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (isEditMode) "Done" else "Edit",
                                color = if (isEditMode) MaterialTheme.colorScheme.onPrimary else primaryText,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Surface(
                        color = cardSurface,
                        shape = CircleShape,
                        border = BorderStroke(1.dp, primaryText.copy(alpha = 0.14f)),
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onPullDownShade)
                            .testTag("pull_down_shade_pill")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.ExpandMore,
                                contentDescription = "Open Quick Settings",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }

            // Customizable Floating App Launcher Dock (pinned favorite apps + always-available App Drawer)
            Surface(
                color = cardSurface,
                shape = RoundedCornerShape(26.dp),
                border = BorderStroke(
                    width = if (isEditMode) 1.5.dp else 1.dp,
                    color = if (isEditMode) MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
                    else primaryText.copy(alpha = 0.14f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
                    .testTag("home_launcher_dock")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    visibleDockApps.forEach { dockAppId ->
                        val app = AppCatalog.byId(dockAppId)
                        HomeDockAppIcon(
                            app = app,
                            isEditMode = isEditMode,
                            onClick = {
                                if (isEditMode) {
                                    customizerTab = HomeCustomizerTab.DOCK
                                } else {
                                    onLaunchApp(app.id)
                                }
                            },
                            onLongClick = {
                                feedback?.trigger(FeedbackCue.GESTURE_COMMIT, hostView)
                                customizerTab = HomeCustomizerTab.DOCK
                            },
                            onUnpin = {
                                feedback?.trigger(FeedbackCue.GESTURE_TICK, hostView)
                                onUpdateHomeLayout("Unpinned ${app.name} from Dock") {
                                    HomeLayoutReducer.removeAppFromDock(it, app.id)
                                }
                            }
                        )
                    }

                    // Always-accessible App Drawer Button pinned to the Dock
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.9f),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(onClick = onOpenAppDrawer)
                            .semantics { contentDescription = "Open App Drawer (${state.installedAppIds.size} apps)" }
                            .testTag("open_app_drawer_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Apps,
                                contentDescription = "App Drawer",
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }
        }

        // Home Customizer Studio Overlay (Widgets, Grid & Apps, Dock)
        val activeCustomizerTab = customizerTab
        if (activeCustomizerTab != null) {
            HomeCustomizerOverlay(
                layout = layout,
                installedAppIds = state.installedAppIds,
                initialTab = activeCustomizerTab,
                onUpdateLayout = onUpdateHomeLayout,
                onResetLayout = onResetHomeLayout,
                onDismiss = { customizerTab = null }
            )
        }

        // Smooth Horizontal Recent Apps Switcher Carousel Overlay
        AnimatedVisibility(
            visible = state.isRecentsOpen,
            enter = fadeIn() + scaleIn(
                initialScale = 0.92f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            ) + slideInVertically { it / 12 },
            exit = fadeOut() + scaleOut(targetScale = 0.94f) + slideOutVertically { it / 12 }
        ) {
            val carouselListState = rememberLazyListState()
            val snapFlingBehavior = rememberSnapFlingBehavior(lazyListState = carouselListState)

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(BezelInnerObsidian.copy(alpha = 0.90f))
                    .clickable(onClick = onResumeHome)
                    .padding(vertical = 14.dp)
                    .testTag("recents_overlay_card")
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Header row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ViewCarousel,
                                contentDescription = null,
                                tint = ProEduSky,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Recent Apps (${state.recentApps.size})",
                                color = Color.White,
                                style = MaterialTheme.typography.titleSmall
                            )
                        }
                        if (state.recentApps.isNotEmpty()) {
                            TextButton(
                                onClick = onClearAllRecentApps,
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("recents_clear_all_button")
                            ) {
                                Text("Clear all", color = ProEduSky, fontSize = 12.sp)
                            }
                        }
                    }

                    if (state.recentApps.isEmpty()) {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            ),
                            shape = RoundedCornerShape(24.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp)
                                .clickable(enabled = false) {}
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ViewCarousel,
                                    contentDescription = null,
                                    tint = ProEduSky,
                                    modifier = Modifier.size(34.dp)
                                )
                                Text(
                                    text = "No Recent Apps",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = "Open any app, then swipe up & hold or swipe across the bottom edge to switch.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            verticalArrangement = Arrangement.Center
                        ) {
                            LazyRow(
                                state = carouselListState,
                                flingBehavior = snapFlingBehavior,
                                contentPadding = PaddingValues(horizontal = 28.dp),
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("recents_carousel_row")
                            ) {
                                items(state.recentApps, key = { it.name }) { appId ->
                                    val app = AppCatalog.byId(appId)
                                    RecentAppPreviewTile(
                                        app = app,
                                        isCurrent = state.activeAppId == appId,
                                        onOpen = { onLaunchApp(app.id) },
                                        onDismissCard = { onRemoveRecentApp(app.id) }
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Swipe sideways to browse • Swipe card up to close",
                                color = Color.White.copy(alpha = 0.65f),
                                fontSize = 11.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onResumeHome,
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("resume_home_button")
                        ) {
                            Text("Resume Home")
                        }
                    }
                }
            }
        }
    }

    val deleteTarget = pendingDeleteApp
    if (deleteTarget != null) {
        AlertDialog(
            onDismissRequest = { pendingDeleteApp = null },
            title = { Text("Delete ${deleteTarget.name}?") },
            text = {
                Text(
                    "Remove ${deleteTarget.name} from Pro Edu launcher? You can reinstall it anytime from Play Store."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteApp(deleteTarget.id)
                        pendingDeleteApp = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AppIconRed),
                    modifier = Modifier.testTag("home_confirm_delete_button")
                ) {
                    Text("Delete", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { pendingDeleteApp = null },
                    modifier = Modifier.testTag("home_cancel_delete_button")
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun HomeGridAppIconTile(
    app: VirtualAppDescriptor,
    iconSize: Dp,
    labelColor: Color,
    showLabel: Boolean,
    isEditMode: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onQuickRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.90f else if (isSelected) 1.05f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "home_grid_icon_scale"
    )

    Column(
        modifier = modifier
            .scale(scale)
            .defaultMinSize(minWidth = 52.dp, minHeight = if (showLabel) 72.dp else 56.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(
                if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
                else Color.Transparent
            )
            .combinedClickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(),
                onClick = onClick,
                onLongClick = onLongClick
            )
            .padding(vertical = 5.dp, horizontal = 2.dp)
            .testTag("home_shortcut_${app.id.name.lowercase()}"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(contentAlignment = Alignment.TopEnd) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(
                    width = if (isSelected) 2.dp else 1.dp,
                    color = when {
                        isSelected -> MaterialTheme.colorScheme.primary
                        isEditMode -> Color.White.copy(alpha = 0.45f)
                        else -> Color.White.copy(alpha = 0.22f)
                    }
                ),
                tonalElevation = 4.dp,
                modifier = Modifier.size(iconSize)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    app.accentColor,
                                    app.accentColor.copy(alpha = 0.78f)
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = app.icon,
                        contentDescription = app.name,
                        tint = Color.White,
                        modifier = Modifier.size(iconSize * 0.52f)
                    )
                }
            }

            if (isEditMode) {
                Box(
                    modifier = Modifier
                        .size(19.dp)
                        .clip(CircleShape)
                        .background(AppIconRed)
                        .clickable(onClick = onQuickRemove)
                        .testTag("home_grid_remove_badge_${app.id.name.lowercase()}"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Remove,
                        contentDescription = "Remove ${app.name} from home grid",
                        tint = Color.White,
                        modifier = Modifier.size(13.dp)
                    )
                }
            } else if (app.badgeCount > 0) {
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(StatusOfflineRed),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = app.badgeCount.toString(),
                        color = Color.White,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        if (showLabel) {
            Text(
                text = app.name,
                color = labelColor,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun HomeAddAppGridTile(
    iconSize: Dp,
    labelColor: Color,
    showLabel: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .defaultMinSize(minWidth = 52.dp, minHeight = if (showLabel) 72.dp else 56.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 5.dp, horizontal = 2.dp)
            .testTag("home_grid_add_app_tile"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Surface(
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)),
            modifier = Modifier.size(iconSize)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "Add app to home screen",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
        if (showLabel) {
            Text(
                text = "Add App",
                color = labelColor.copy(alpha = 0.85f),
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun HomeDockAppIcon(
    app: VirtualAppDescriptor,
    isEditMode: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onUnpin: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.88f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "dock_icon_scale"
    )

    Box(
        contentAlignment = Alignment.TopEnd,
        modifier = Modifier
            .scale(scale)
            .size(48.dp)
            .clip(RoundedCornerShape(16.dp))
            .combinedClickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(),
                onClick = onClick,
                onLongClick = onLongClick
            )
            .testTag("home_dock_app_${app.id.name.lowercase()}")
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
            tonalElevation = 4.dp,
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                app.accentColor,
                                app.accentColor.copy(alpha = 0.78f)
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = app.icon,
                    contentDescription = app.name,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        if (isEditMode) {
            Box(
                modifier = Modifier
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(AppIconRed)
                    .clickable(onClick = onUnpin)
                    .testTag("home_dock_unpin_${app.id.name.lowercase()}"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Remove,
                    contentDescription = "Unpin ${app.name} from dock",
                    tint = Color.White,
                    modifier = Modifier.size(12.dp)
                )
            }
        } else if (app.badgeCount > 0) {
            Box(
                modifier = Modifier
                    .padding(top = 1.dp, end = 1.dp)
                    .size(14.dp)
                    .clip(CircleShape)
                    .background(StatusOfflineRed),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = app.badgeCount.toString(),
                    color = Color.White,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
internal fun VirtualModalDialog(
    state: SmartphoneUiState,
    onClose: () -> Unit,
    onToggleOrientation: () -> Unit,
    onToggleFrameMode: () -> Unit,
    onToggleDisplayTheme: () -> Unit,
    onToggleTimeFormat: () -> Unit,
    onToggleNavigationMode: () -> Unit,
    onUpdateBatterySettings: ((BatterySettings) -> BatterySettings) -> Unit = {},
    onToggleBatterySaver: () -> Unit = {},
    onOpenBatterySettings: () -> Unit = {}
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.65f))
            .clickable(onClick = onClose)
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = false) {}
                .testTag("virtual_modal_dialog")
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = when (state.activeModal) {
                            VirtualModal.STATUS_INSPECTOR -> "Status Bar Inspector"
                            VirtualModal.BATTERY_INSPECTOR -> "Battery & Charging"
                            VirtualModal.REGION_PREVIEW -> "Device Region (${state.region.countryCode})"
                            VirtualModal.FRAME_OPTIONS -> "Frame & Display"
                            VirtualModal.NONE -> ""
                        },
                        style = MaterialTheme.typography.titleMedium
                    )
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("modal_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close dialog"
                        )
                    }
                }

                HorizontalDivider()

                val tempDisplay = if (state.region.temperatureUnit == "°F") {
                    val tempF = (state.battery.temperatureCelsius * 9f / 5f) + 32f
                    "${"%.1f".format(tempF)}°F"
                } else {
                    "${"%.1f".format(state.battery.temperatureCelsius)}°C"
                }

                when (state.activeModal) {
                    VirtualModal.STATUS_INSPECTOR -> {
                        InfoLine("Clock", "${state.clockTimeFormatted}:${state.clockSecondsFormatted} ${state.timezoneAbbr}")
                        InfoLine("Date", "${state.dayOfWeekFormatted} • ${state.dateFormatted}")
                        InfoLine("Battery", "${state.battery.levelPercent}% (${if (state.battery.isCharging) "Charging • ${state.battery.pluggedSource}" else "Discharging"}, $tempDisplay)")
                        InfoLine("Network", "${state.network.label} (Connected=${state.network.isConnected}, Validated=${state.network.isValidated})")
                        InfoLine("VPN Transport", if (state.network.isVpnActive) "Active" else "None")
                        InfoLine("Notifications", "${state.notifications.size} active")
                    }

                    VirtualModal.BATTERY_INSPECTOR -> {
                        InfoLine("Charge Level", "${state.battery.levelPercent}%")
                        InfoLine("Power Source", if (state.battery.isCharging) "Charging (${state.battery.pluggedSource})" else "Battery (Discharging)")
                        InfoLine("Health & Temp", "${state.battery.healthLabel} • $tempDisplay")
                        InfoLine("Voltage", "${state.battery.voltageMv} mV")
                        if (state.battery.chargeTimeRemainingMinutes != null) {
                            InfoLine("Est. Full In", "${state.battery.chargeTimeRemainingMinutes} min")
                        }
                        HorizontalDivider()
                        OutlinedButton(
                            onClick = {
                                val positions = BatteryPercentagePosition.entries
                                val nextIdx = (positions.indexOf(state.batterySettings.percentagePosition) + 1) % positions.size
                                onUpdateBatterySettings { it.copy(percentagePosition = positions[nextIdx]) }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("modal_cycle_battery_style")
                        ) {
                            Text("Status Bar %: ${state.batterySettings.percentagePosition.label}")
                        }
                        OutlinedButton(
                            onClick = onToggleBatterySaver,
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("modal_toggle_battery_saver")
                        ) {
                            Text("Battery Saver: ${if (state.batterySettings.isPowerSaverEnabled) "On" else "Off"}")
                        }
                        OutlinedButton(
                            onClick = {
                                onUpdateBatterySettings { it.copy(showChargingAnimation = !it.showChargingAnimation) }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("modal_toggle_charging_anim")
                        ) {
                            Text("Charging Pulse: ${if (state.batterySettings.showChargingAnimation) "Animated" else "Static"}")
                        }
                        Button(
                            onClick = onOpenBatterySettings,
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("modal_open_battery_settings")
                        ) {
                            Text("Open Full Battery Settings")
                        }
                    }

                    VirtualModal.REGION_PREVIEW -> {
                        InfoLine("Country", state.region.countryName)
                        InfoLine("Locale", state.region.localeTag)
                        InfoLine("Time Zone", state.region.timeZoneId)
                        InfoLine("Date Format", state.region.dateFormatPattern)
                        InfoLine("Clock Mode", if (state.region.use24HourFormat) "24-hour" else "12-hour")
                        InfoLine("Currency", state.region.currencyCode)
                        InfoLine("Temperature", state.region.temperatureUnit)
                        InfoLine("Measurements", state.region.measurementSystem)
                    }

                    VirtualModal.FRAME_OPTIONS -> {
                        OutlinedButton(
                            onClick = onToggleFrameMode,
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                        ) {
                            Text(if (state.isFramedMode) "Switch to Full Screen" else "Switch to Device Frame")
                        }
                        OutlinedButton(
                            onClick = onToggleOrientation,
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                        ) {
                            Text("Orientation: ${if (state.orientation == DeviceOrientation.PORTRAIT) "Portrait" else "Landscape"}")
                        }
                        OutlinedButton(
                            onClick = onToggleDisplayTheme,
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                        ) {
                            Text("Display Theme: ${if (state.isDarkDisplay) "Dark" else "Light"}")
                        }
                        OutlinedButton(
                            onClick = onToggleTimeFormat,
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                        ) {
                            Text("Clock: ${if (state.region.use24HourFormat) "24-hour" else "12-hour (US)"}")
                        }
                        OutlinedButton(
                            onClick = onToggleNavigationMode,
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                        ) {
                            Text("Navigation: ${if (state.navigationMode == NavigationMode.THREE_BUTTON) "3-Button" else "Gesture Pill"}")
                        }
                    }

                    VirtualModal.NONE -> Unit
                }
            }
        }
    }
}

@Composable
private fun InfoLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.End
        )
    }
}

@Composable
fun LockScreenOverlay(
    state: SmartphoneUiState,
    onWake: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BezelInnerObsidian)
            .clickable(onClick = onWake)
            .padding(24.dp)
            .testTag("lock_screen_overlay"),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = state.clockTimeFormatted,
            color = Color.White,
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 42.sp
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "${state.dayOfWeekFormatted} • ${state.dateFormatted}",
            color = Color.White.copy(alpha = 0.72f),
            fontSize = 14.sp
        )
        Spacer(modifier = Modifier.height(22.dp))
        Icon(
            imageVector = Icons.Rounded.LockOpen,
            contentDescription = "Tap to wake screen",
            tint = ProEduSky,
            modifier = Modifier.size(28.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.screen_locked_hint),
            color = Color.White.copy(alpha = 0.6f),
            fontSize = 12.sp,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun RecentAppPreviewTile(
    app: VirtualAppDescriptor,
    isCurrent: Boolean,
    onOpen: () -> Unit,
    onDismissCard: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val feedback = LocalSimulatorFeedback.current
    val hostView = LocalView.current
    val dragOffsetY = remember(app.id) { Animatable(0f) }
    val dismissThresholdPx = 110f
    val fadeAlpha = (1f - (abs(dragOffsetY.value) / 260f)).coerceIn(0.25f, 1f)

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = if (isCurrent) 2.dp else 1.dp,
            color = if (isCurrent) ProEduSky else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 10.dp),
        modifier = Modifier
            .width(214.dp)
            .height(276.dp)
            .offset { IntOffset(0, dragOffsetY.value.roundToInt()) }
            .alpha(fadeAlpha)
            .graphicsLayer {
                val scale = (1f - (abs(dragOffsetY.value) / 900f)).coerceIn(0.86f, 1f)
                scaleX = scale
                scaleY = scale
            }
            .pointerInput(app.id) {
                detectVerticalDragGestures(
                    onDragEnd = {
                        scope.launch {
                            if (dragOffsetY.value <= -dismissThresholdPx) {
                                feedback?.trigger(FeedbackCue.GESTURE_COMMIT, hostView)
                                dragOffsetY.animateTo(-360f, spring(stiffness = Spring.StiffnessMedium))
                                onDismissCard()
                            } else {
                                dragOffsetY.animateTo(
                                    0f,
                                    spring(
                                        dampingRatio = Spring.DampingRatioNoBouncy,
                                        stiffness = Spring.StiffnessMediumLow
                                    )
                                )
                            }
                        }
                    },
                    onDragCancel = {
                        scope.launch { dragOffsetY.animateTo(0f, spring()) }
                    },
                    onVerticalDrag = { change, dragAmount ->
                        change.consume()
                        scope.launch {
                            val next = (dragOffsetY.value + dragAmount).coerceAtMost(24f)
                            dragOffsetY.snapTo(next)
                        }
                    }
                )
            }
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onOpen)
            .testTag("recent_app_${app.id.name.lowercase()}")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Card Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                app.accentColor,
                                app.accentColor.copy(alpha = 0.8f)
                            )
                        )
                    )
                    .padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = app.icon,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = app.name,
                        color = Color.White,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = onDismissCard,
                    modifier = Modifier
                        .size(40.dp)
                        .testTag("recent_app_close_${app.id.name.lowercase()}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close ${app.name}",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            // Card Preview Body
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Surface(
                    color = app.accentColor.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.size(64.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = app.icon,
                            contentDescription = app.name,
                            tint = app.accentColor,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = app.category.label,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = app.accentColor
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = app.summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Footer indicator
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (isCurrent) "Active • Tap to resume" else "Tap to switch",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (isCurrent) ProEduSky else MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
        }
    }
}

