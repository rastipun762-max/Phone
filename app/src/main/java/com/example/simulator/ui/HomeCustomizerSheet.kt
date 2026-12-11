package com.example.simulator.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AspectRatio
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DashboardCustomize
import androidx.compose.material.icons.rounded.Dock
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.simulator.model.AppCatalog
import com.example.simulator.model.HomeGridSizePreset
import com.example.simulator.model.HomeIconPack
import com.example.simulator.model.HomeIconSize
import com.example.simulator.model.HomeLayoutReducer
import com.example.simulator.model.HomeScreenLayoutState
import com.example.simulator.model.HomeWidgetType
import com.example.simulator.model.VirtualAppId
import com.example.simulator.settings.WallpaperOption
import com.example.ui.theme.AppIconRed
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ProEduSky
import com.example.ui.theme.StatusOnlineGreen

enum class HomeCustomizerTab(val label: String, val icon: ImageVector) {
    STYLE("Style", Icons.Rounded.Palette),
    WIDGETS("Widgets", Icons.Rounded.Widgets),
    GRID("Grid", Icons.Rounded.GridView),
    DOCK("Dock", Icons.Rounded.Dock)
}

@Composable
fun HomeCustomizerOverlay(
    layout: HomeScreenLayoutState,
    installedAppIds: Set<VirtualAppId>,
    initialTab: HomeCustomizerTab = HomeCustomizerTab.STYLE,
    selectedWallpaper: WallpaperOption = WallpaperOption.AURORA,
    isDarkDisplay: Boolean = true,
    onSelectWallpaper: (WallpaperOption) -> Unit = {},
    onUpdateLayout: (String, (HomeScreenLayoutState) -> HomeScreenLayoutState) -> Unit,
    onResetLayout: () -> Unit,
    onDismiss: () -> Unit
) {
    var selectedTab by remember(initialTab) { mutableStateOf(initialTab) }
    val feedback = LocalSimulatorFeedback.current
    val hostView = LocalView.current

    val installedApps = remember(installedAppIds) {
        AppCatalog.allApps.filter { it.id in installedAppIds }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.68f))
            .clickable(onClick = onDismiss)
            .padding(10.dp)
            .testTag("home_customizer_overlay"),
        contentAlignment = Alignment.BottomCenter
    ) {
        Card(
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = false) {}
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DashboardCustomize,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Column {
                            Text(
                                text = "Customize Home Screen",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "${layout.iconPack.label} • ${layout.gridColumns}×${layout.gridRows} • ${selectedWallpaper.label}",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(44.dp)
                            .testTag("home_customizer_close")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close home customizer"
                        )
                    }
                }

                // Category Tabs
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    HomeCustomizerTab.entries.forEach { tab ->
                        val active = selectedTab == tab
                        FilterChip(
                            selected = active,
                            onClick = { selectedTab = tab },
                            label = {
                                Text(
                                    text = tab.label,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = tab.icon,
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp)
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 44.dp)
                                .testTag("customizer_tab_${tab.name.lowercase()}")
                        )
                    }
                }

                HorizontalDivider()

                // Scrollable Content Area
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(310.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    when (selectedTab) {
                        HomeCustomizerTab.STYLE -> {
                            StyleCustomizerTab(
                                layout = layout,
                                selectedWallpaper = selectedWallpaper,
                                isDarkDisplay = isDarkDisplay,
                                onSelectIconPack = { pack ->
                                    feedback?.trigger(FeedbackCue.GESTURE_COMMIT, hostView)
                                    onUpdateLayout("Icon Pack: ${pack.label}") {
                                        HomeLayoutReducer.setIconPack(it, pack)
                                    }
                                },
                                onSelectWallpaper = { option ->
                                    feedback?.trigger(FeedbackCue.GESTURE_COMMIT, hostView)
                                    onSelectWallpaper(option)
                                }
                            )
                        }

                        HomeCustomizerTab.WIDGETS -> {
                            WidgetsCustomizerTab(
                                layout = layout,
                                onAddWidget = { type ->
                                    feedback?.trigger(FeedbackCue.GESTURE_COMMIT, hostView)
                                    onUpdateLayout("Added ${type.title} widget") {
                                        HomeLayoutReducer.addWidget(it, type)
                                    }
                                },
                                onRemoveWidget = { type ->
                                    feedback?.trigger(FeedbackCue.GESTURE_TICK, hostView)
                                    onUpdateLayout("Removed ${type.title} widget") {
                                        HomeLayoutReducer.removeWidget(it, type)
                                    }
                                },
                                onToggleCompact = { type ->
                                    feedback?.trigger(FeedbackCue.GESTURE_TICK, hostView)
                                    onUpdateLayout("Resized ${type.title} widget") {
                                        HomeLayoutReducer.toggleWidgetCompact(it, type)
                                    }
                                }
                            )
                        }

                        HomeCustomizerTab.GRID -> {
                            GridAppsCustomizerTab(
                                layout = layout,
                                installedApps = installedApps,
                                onApplyPreset = { preset ->
                                    feedback?.trigger(FeedbackCue.GESTURE_TICK, hostView)
                                    onUpdateLayout("Grid set to ${preset.label}") {
                                        HomeLayoutReducer.applyGridPreset(it, preset)
                                    }
                                },
                                onSetColumns = { cols ->
                                    feedback?.trigger(FeedbackCue.GESTURE_TICK, hostView)
                                    onUpdateLayout("Grid set to $cols columns") {
                                        HomeLayoutReducer.setGridColumns(it, cols)
                                    }
                                },
                                onSetRows = { rows ->
                                    feedback?.trigger(FeedbackCue.GESTURE_TICK, hostView)
                                    onUpdateLayout("Grid set to $rows rows") {
                                        HomeLayoutReducer.setGridRows(it, rows)
                                    }
                                },
                                onSetIconSize = { iconSize ->
                                    feedback?.trigger(FeedbackCue.GESTURE_TICK, hostView)
                                    onUpdateLayout("Icon size: ${iconSize.label}") {
                                        HomeLayoutReducer.setIconSize(it, iconSize)
                                    }
                                },
                                onToggleLabels = {
                                    onUpdateLayout("Toggled icon labels") {
                                        HomeLayoutReducer.toggleIconLabels(it)
                                    }
                                },
                                onToggleAppInGrid = { appId ->
                                    val isPresent = appId in layout.gridApps
                                    feedback?.trigger(FeedbackCue.GESTURE_TICK, hostView)
                                    onUpdateLayout(
                                        if (isPresent) "Removed ${AppCatalog.byId(appId).name} from Home"
                                        else "Added ${AppCatalog.byId(appId).name} to Home"
                                    ) {
                                        if (isPresent) HomeLayoutReducer.removeAppFromGrid(it, appId)
                                        else HomeLayoutReducer.addAppToGrid(it, appId)
                                    }
                                }
                            )
                        }

                        HomeCustomizerTab.DOCK -> {
                            DockCustomizerTab(
                                layout = layout,
                                installedApps = installedApps,
                                onMoveDockApp = { appId, delta ->
                                    feedback?.trigger(FeedbackCue.GESTURE_TICK, hostView)
                                    onUpdateLayout("Reordered dock") {
                                        HomeLayoutReducer.moveDockApp(it, appId, delta)
                                    }
                                },
                                onToggleDockApp = { appId ->
                                    val isPinned = appId in layout.dockApps
                                    feedback?.trigger(FeedbackCue.GESTURE_COMMIT, hostView)
                                    onUpdateLayout(
                                        if (isPinned) "Unpinned ${AppCatalog.byId(appId).name} from Dock"
                                        else "Pinned ${AppCatalog.byId(appId).name} to Dock"
                                    ) {
                                        if (isPinned) HomeLayoutReducer.removeAppFromDock(it, appId)
                                        else HomeLayoutReducer.pinAppToDock(it, appId, replaceLastIfFull = true)
                                    }
                                }
                            )
                        }
                    }
                }

                HorizontalDivider()

                // Footer Controls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            feedback?.trigger(FeedbackCue.GESTURE_COMMIT, hostView)
                            onResetLayout()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("home_reset_layout_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.RestartAlt,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.size(4.dp))
                        Text("Reset", fontSize = 12.sp)
                    }
                    Button(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1.3f)
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("home_customizer_done_button")
                    ) {
                        Text("Done", fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun WidgetsCustomizerTab(
    layout: HomeScreenLayoutState,
    onAddWidget: (HomeWidgetType) -> Unit,
    onRemoveWidget: (HomeWidgetType) -> Unit,
    onToggleCompact: (HomeWidgetType) -> Unit
) {
    Text(
        text = "Tap to add or remove interactive widgets. Toggle Compact/Full size anytime.",
        fontSize = 11.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )

    HomeWidgetType.entries.forEach { widgetType ->
        val activePlacement = layout.widgets.firstOrNull { it.type == widgetType }
        val isActive = activePlacement != null
        Surface(
            color = if (isActive) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
            } else {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
            },
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(
                1.dp,
                if (isActive) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                else MaterialTheme.colorScheme.outlineVariant
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("customizer_widget_${widgetType.name.lowercase()}")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = widgetType.title,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (isActive) {
                            Surface(
                                color = StatusOnlineGreen.copy(alpha = 0.18f),
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = if (activePlacement.isCompact) "Compact" else "Full",
                                    color = StatusOnlineGreen,
                                    fontSize = 9.sp,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = widgetType.subtitle,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (isActive) {
                    IconButton(
                        onClick = { onToggleCompact(widgetType) },
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AspectRatio,
                            contentDescription = "Resize ${widgetType.title}",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Surface(
                        color = AppIconRed.copy(alpha = 0.14f),
                        shape = CircleShape,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .clickable { onRemoveWidget(widgetType) }
                            .testTag("customizer_remove_widget_${widgetType.name.lowercase()}")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Remove ${widgetType.title}",
                                tint = AppIconRed,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                } else {
                    Surface(
                        color = MaterialTheme.colorScheme.primary,
                        shape = CircleShape,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .clickable { onAddWidget(widgetType) }
                            .testTag("customizer_add_widget_${widgetType.name.lowercase()}")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "Add ${widgetType.title}",
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StyleCustomizerTab(
    layout: HomeScreenLayoutState,
    selectedWallpaper: WallpaperOption,
    isDarkDisplay: Boolean,
    onSelectIconPack: (HomeIconPack) -> Unit,
    onSelectWallpaper: (WallpaperOption) -> Unit
) {
    Text(
        text = "Icon Packs",
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.SemiBold
    )
    val sampleIds = listOf(VirtualAppId.CHROME, VirtualAppId.CAMERA, VirtualAppId.PLAY_STORE)
    HomeIconPack.entries.chunked(2).forEach { pair ->
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            pair.forEach { pack ->
                val selected = layout.iconPack == pack
                Surface(
                    color = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(
                        width = if (selected) 1.5.dp else 1.dp,
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onSelectIconPack(pack) }
                        .testTag("customizer_icon_pack_${pack.name.lowercase()}")
                ) {
                    Column(
                        modifier = Modifier.padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                sampleIds.forEach { id ->
                                    StyledAppIconSurface(
                                        app = AppCatalog.byId(id),
                                        iconPack = pack,
                                        iconSize = 22.dp,
                                        isDarkDisplay = isDarkDisplay
                                    )
                                }
                            }
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                        Text(
                            text = pack.label,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }
                }
            }
            if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
        }
    }

    Text(
        text = "Wallpaper Backgrounds",
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(top = 4.dp)
    )
    WallpaperOption.entries.chunked(2).forEach { pair ->
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            pair.forEach { option ->
                val selected = selectedWallpaper == option
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(
                        width = if (selected) 2.dp else 1.dp,
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onSelectWallpaper(option) }
                        .testTag("customizer_wallpaper_${option.id}")
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                        ) {
                            WallpaperBackgroundLayer(
                                option = option,
                                contentDescription = option.label,
                                modifier = Modifier.fillMaxSize()
                            )
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Selected",
                                    tint = ProEduSky,
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(4.dp)
                                        .size(18.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.surface)
                                )
                            }
                        }
                        Text(
                            text = option.label,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                        )
                    }
                }
            }
            if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun GridAppsCustomizerTab(
    layout: HomeScreenLayoutState,
    installedApps: List<com.example.simulator.model.VirtualAppDescriptor>,
    onApplyPreset: (HomeGridSizePreset) -> Unit,
    onSetColumns: (Int) -> Unit,
    onSetRows: (Int) -> Unit,
    onSetIconSize: (HomeIconSize) -> Unit,
    onToggleLabels: () -> Unit,
    onToggleAppInGrid: (VirtualAppId) -> Unit
) {
    // Grid Size Presets
    Text(
        text = "Grid Size Layout (${layout.gridColumns}×${layout.gridRows})",
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.SemiBold
    )
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        HomeGridSizePreset.entries.forEach { preset ->
            val selected = layout.gridColumns == preset.columns && layout.gridRows == preset.rows
            Surface(
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(
                    1.dp,
                    if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                ),
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onApplyPreset(preset) }
                    .testTag("grid_preset_${preset.columns}x${preset.rows}")
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 8.dp)) {
                    Text(
                        text = preset.label,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }

    // Columns & Rows Fine-Tuning
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Columns", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                (HomeLayoutReducer.MIN_COLUMNS..HomeLayoutReducer.MAX_COLUMNS).forEach { cols ->
                    val active = layout.gridColumns == cols
                    Surface(
                        color = if (active) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onSetColumns(cols) }
                            .testTag("grid_density_$cols")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "$cols",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (active) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Rows", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                (HomeLayoutReducer.MIN_ROWS..HomeLayoutReducer.MAX_ROWS).forEach { rows ->
                    val active = layout.gridRows == rows
                    Surface(
                        color = if (active) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onSetRows(rows) }
                            .testTag("grid_rows_$rows")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "$rows",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (active) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }

    // Icon Scale Selector
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        HomeIconSize.entries.forEach { sizeOption ->
            val selected = layout.iconSize == sizeOption
            FilterChip(
                selected = selected,
                onClick = { onSetIconSize(sizeOption) },
                label = {
                    Text(
                        text = sizeOption.label,
                        fontSize = 11.sp,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                },
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 40.dp)
                    .testTag("customizer_icon_size_${sizeOption.name.lowercase()}")
            )
        }
    }

    // Icon Labels Switch
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
            .clickable(onClick = onToggleLabels)
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .testTag("home_toggle_labels"),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text("Show App Labels", fontSize = 13.sp, fontWeight = FontWeight.Medium)
            Text(
                "Display names beneath grid launcher icons",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = layout.showIconLabels,
            onCheckedChange = { onToggleLabels() }
        )
    }

    // Apps Picker
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Home Grid Apps",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = "${layout.gridApps.size}/${HomeLayoutReducer.MAX_GRID_APPS}",
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.primary
        )
    }

    installedApps.chunked(2).forEach { pair ->
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            pair.forEach { app ->
                val isSelected = app.id in layout.gridApps
                Surface(
                    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(
                        1.dp,
                        if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onToggleAppInGrid(app.id) }
                        .testTag("customizer_grid_app_${app.id.name.lowercase()}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(app.accentColor, app.accentColor.copy(alpha = 0.78f))
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = app.icon,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Text(
                            text = app.name,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = if (isSelected) Icons.Rounded.Check else Icons.Rounded.Add,
                            contentDescription = if (isSelected) "Remove ${app.name}" else "Add ${app.name}",
                            tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
            if (pair.size == 1) {
                Spacer(modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun DockCustomizerTab(
    layout: HomeScreenLayoutState,
    installedApps: List<com.example.simulator.model.VirtualAppDescriptor>,
    onMoveDockApp: (VirtualAppId, Int) -> Unit,
    onToggleDockApp: (VirtualAppId) -> Unit
) {
    Text(
        text = "Pinned Dock Apps (${layout.dockApps.size}/${HomeLayoutReducer.MAX_DOCK_APPS})",
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.SemiBold
    )
    Text(
        text = "Your App Drawer button stays pinned to the dock automatically. Reorder or swap up to ${HomeLayoutReducer.MAX_DOCK_APPS} favorite apps below.",
        fontSize = 11.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )

    if (layout.dockApps.isEmpty()) {
        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.Apps, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("No apps pinned to dock yet — tap any app below to pin it.", fontSize = 12.sp)
            }
        }
    } else {
        layout.dockApps.forEachIndexed { idx, appId ->
            val app = AppCatalog.byId(appId)
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(app.accentColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(app.icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(17.dp))
                    }
                    Text(
                        text = app.name,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = { onMoveDockApp(appId, -1) },
                        enabled = idx > 0,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Move ${app.name} left",
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    IconButton(
                        onClick = { onMoveDockApp(appId, 1) },
                        enabled = idx < layout.dockApps.lastIndex,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "Move ${app.name} right",
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    IconButton(
                        onClick = { onToggleDockApp(appId) },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Unpin ${app.name}",
                            tint = AppIconRed,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }

    Text(
        text = "Pin Installed Apps",
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(top = 4.dp)
    )

    installedApps.chunked(2).forEach { pair ->
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            pair.forEach { app ->
                val pinned = app.id in layout.dockApps
                Surface(
                    color = if (pinned) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(
                        1.dp,
                        if (pinned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onToggleDockApp(app.id) }
                        .testTag("customizer_dock_app_${app.id.name.lowercase()}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(app.accentColor),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(app.icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
                        }
                        Text(
                            text = app.name,
                            fontSize = 12.sp,
                            fontWeight = if (pinned) FontWeight.SemiBold else FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = if (pinned) Icons.Rounded.Check else Icons.Rounded.Add,
                            contentDescription = if (pinned) "Unpin ${app.name}" else "Pin ${app.name}",
                            tint = if (pinned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
            if (pair.size == 1) {
                Spacer(modifier = Modifier.weight(1f))
            }
        }
    }
}
