package com.example.simulator.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.example.simulator.model.SmartphoneUiState
import com.example.simulator.model.VirtualAppId
import com.example.simulator.ui.StyledAppIconSurface
import com.example.simulator.ui.WallpaperBackgroundLayer
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.PhoneScreenScrimDark
import com.example.ui.theme.PhoneScreenScrimLight
import com.example.ui.theme.ProEduSky

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomePersonalizationSettingsPanel(
    state: SmartphoneUiState,
    onSelectWallpaper: (WallpaperOption) -> Unit,
    onUpdateHomeLayout: (String, (HomeScreenLayoutState) -> HomeScreenLayoutState) -> Unit,
    onResetHomeLayout: () -> Unit
) {
    val layout = state.homeLayout
    val previewApps = listOf(
        VirtualAppId.CHROME,
        VirtualAppId.CAMERA,
        VirtualAppId.PLAY_STORE,
        VirtualAppId.YOUTUBE,
        VirtualAppId.SETTINGS
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(14.dp)
            .testTag("settings_home_personalization_panel"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Live Mini Home Screen Preview
        Card(
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("settings_home_live_preview")
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp)
            ) {
                WallpaperBackgroundLayer(
                    option = state.selectedWallpaper,
                    contentDescription = "Live home screen preview",
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            if (state.isDarkDisplay) Color.Black.copy(alpha = 0.28f)
                            else Color.White.copy(alpha = 0.56f)
                        )
                )
                val previewTextColor = if (state.isDarkDisplay) Color.White else MaterialTheme.colorScheme.onSurface
                val previewScrim = if (state.isDarkDisplay) PhoneScreenScrimDark else PhoneScreenScrimLight

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = state.clockTimeFormatted,
                                color = previewTextColor,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "${layout.iconPack.label} • ${layout.gridColumns}×${layout.gridRows} • ${state.selectedWallpaper.label}",
                                color = previewTextColor.copy(alpha = 0.85f),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        Surface(
                            color = previewScrim,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = "Live Preview",
                                color = previewTextColor,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    // Sample Grid Row matching active columns, icon pack & scale
                    val sampleCols = layout.gridColumns.coerceIn(3, 5)
                    val sampleIconDp = when (sampleCols) {
                        3 -> (34f * layout.iconSize.scaleFactor).dp
                        5 -> (26f * layout.iconSize.scaleFactor).dp
                        else -> (30f * layout.iconSize.scaleFactor).dp
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        previewApps.take(sampleCols).forEach { appId ->
                            val app = AppCatalog.byId(appId)
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(3.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                StyledAppIconSurface(
                                    app = app,
                                    iconPack = layout.iconPack,
                                    iconSize = sampleIconDp,
                                    isDarkDisplay = state.isDarkDisplay
                                )
                                if (layout.showIconLabels) {
                                    Text(
                                        text = app.name,
                                        color = previewTextColor,
                                        fontSize = 9.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }

                    // Mini Dock Indicator
                    Surface(
                        color = previewScrim,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            layout.dockApps.take(4).forEach { dockId ->
                                StyledAppIconSurface(
                                    app = AppCatalog.byId(dockId),
                                    iconPack = layout.iconPack,
                                    iconSize = 22.dp,
                                    isDarkDisplay = state.isDarkDisplay
                                )
                            }
                        }
                    }
                }
            }
        }

        // 1. Icon Packs Section
        PersonalizationSectionHeader(
            icon = Icons.Rounded.Palette,
            title = "Home Screen Icon Packs",
            badge = layout.iconPack.label
        )

        val packPreviewIds = listOf(VirtualAppId.CHROME, VirtualAppId.CAMERA, VirtualAppId.PLAY_STORE)
        HomeIconPack.entries.chunked(2).forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                pair.forEach { pack ->
                    val selected = layout.iconPack == pack
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (selected) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            }
                        ),
                        border = BorderStroke(
                            width = if (selected) 2.dp else 1.dp,
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                onUpdateHomeLayout("Icon Pack: ${pack.label}") {
                                    HomeLayoutReducer.setIconPack(it, pack)
                                }
                            }
                            .testTag("settings_icon_pack_${pack.name.lowercase()}")
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                    packPreviewIds.forEach { id ->
                                        StyledAppIconSurface(
                                            app = AppCatalog.byId(id),
                                            iconPack = pack,
                                            iconSize = 26.dp,
                                            isDarkDisplay = state.isDarkDisplay
                                        )
                                    }
                                }
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = "Selected icon pack",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Column {
                                Text(
                                    text = pack.label,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = pack.subtitle,
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
                if (pair.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }

        // 2. Grid Size Layout Section
        PersonalizationSectionHeader(
            icon = Icons.Rounded.GridView,
            title = "Grid Size & Icon Layout",
            badge = "${layout.gridColumns}×${layout.gridRows} (${layout.maxGridSlots} slots)"
        )

        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Quick Grid Presets",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    HomeGridSizePreset.entries.forEach { preset ->
                        val active = layout.gridColumns == preset.columns && layout.gridRows == preset.rows
                        FilterChip(
                            selected = active,
                            onClick = {
                                onUpdateHomeLayout("Grid size ${preset.label}") {
                                    HomeLayoutReducer.applyGridPreset(it, preset)
                                }
                            },
                            label = {
                                Text(
                                    text = "${preset.label} • ${preset.subtitle}",
                                    fontSize = 11.sp
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 44.dp)
                                .testTag("settings_grid_preset_${preset.columns}x${preset.rows}")
                        )
                    }
                }

                // Columns & Rows Fine-Tuning
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Columns",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Medium
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            (HomeLayoutReducer.MIN_COLUMNS..HomeLayoutReducer.MAX_COLUMNS).forEach { cols ->
                                val selected = layout.gridColumns == cols
                                Surface(
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minHeight = 40.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable {
                                            onUpdateHomeLayout("Grid $cols columns") {
                                                HomeLayoutReducer.setGridColumns(it, cols)
                                            }
                                        }
                                        .testTag("settings_grid_cols_$cols")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "$cols",
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Rows",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Medium
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            (HomeLayoutReducer.MIN_ROWS..HomeLayoutReducer.MAX_ROWS).forEach { rows ->
                                val selected = layout.gridRows == rows
                                Surface(
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minHeight = 40.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable {
                                            onUpdateHomeLayout("Grid $rows rows") {
                                                HomeLayoutReducer.setGridRows(it, rows)
                                            }
                                        }
                                        .testTag("settings_grid_rows_$rows")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "$rows",
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Icon Scale Selector
                Text(
                    text = "Icon Size",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Medium
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HomeIconSize.entries.forEach { sizeOption ->
                        val selected = layout.iconSize == sizeOption
                        FilterChip(
                            selected = selected,
                            onClick = {
                                onUpdateHomeLayout("Icon size: ${sizeOption.label}") {
                                    HomeLayoutReducer.setIconSize(it, sizeOption)
                                }
                            },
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
                                .defaultMinSize(minHeight = 44.dp)
                                .testTag("settings_icon_size_${sizeOption.name.lowercase()}")
                        )
                    }
                }

                // Show Labels Toggle
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .clickable {
                            onUpdateHomeLayout("Toggled home icon labels") {
                                HomeLayoutReducer.toggleIconLabels(it)
                            }
                        }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                        .testTag("settings_home_labels_switch"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Show App Names", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        Text(
                            "Display labels below icons on the home grid",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = layout.showIconLabels,
                        onCheckedChange = {
                            onUpdateHomeLayout("Toggled home icon labels") {
                                HomeLayoutReducer.toggleIconLabels(it)
                            }
                        }
                    )
                }
            }
        }

        // 3. Wallpaper Backgrounds Section
        PersonalizationSectionHeader(
            icon = Icons.Rounded.Wallpaper,
            title = "Wallpaper Backgrounds",
            badge = state.selectedWallpaper.label
        )

        WallpaperOption.entries.chunked(2).forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                pair.forEach { option ->
                    val selected = state.selectedWallpaper == option
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(
                            width = if (selected) 2.dp else 1.dp,
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onSelectWallpaper(option) }
                            .testTag("settings_wallpaper_bg_${option.id}")
                    ) {
                        Column {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(78.dp)
                            ) {
                                WallpaperBackgroundLayer(
                                    option = option,
                                    contentDescription = "${option.label} wallpaper",
                                    modifier = Modifier.fillMaxSize()
                                )
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = "Selected wallpaper",
                                        tint = ProEduSky,
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(6.dp)
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.surface)
                                    )
                                }
                            }
                            Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                                Text(
                                    text = option.label,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1
                                )
                                Text(
                                    text = option.subtitle,
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
                if (pair.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }

        // Reset Home Personalization Button
        OutlinedButton(
            onClick = onResetHomeLayout,
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp)
                .testTag("settings_reset_home_layout")
        ) {
            Icon(
                imageVector = Icons.Rounded.RestartAlt,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("Reset Icon Pack & Grid to Defaults")
        }
    }
}

@Composable
private fun PersonalizationSectionHeader(
    icon: ImageVector,
    title: String,
    badge: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
        }
        Text(
            text = badge,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.SemiBold
        )
    }
}
