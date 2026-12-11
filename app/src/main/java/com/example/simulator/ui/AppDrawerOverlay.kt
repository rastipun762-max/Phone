package com.example.simulator.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.simulator.model.AppCatalog
import com.example.simulator.model.AppCategory
import com.example.simulator.model.VirtualAppDescriptor
import com.example.simulator.model.VirtualAppId
import com.example.ui.theme.AppIconRed
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.PhoneShadeSurfaceDark
import com.example.ui.theme.PhoneShadeSurfaceLight
import com.example.ui.theme.PhoneTileInactiveDark
import com.example.ui.theme.PhoneTileInactiveLight
import com.example.ui.theme.StatusOfflineRed

@Composable
fun AppDrawerOverlay(
    visible: Boolean,
    searchQuery: String,
    selectedCategory: AppCategory,
    isDarkDisplay: Boolean,
    onSearchQueryChange: (String) -> Unit,
    onSelectCategory: (AppCategory) -> Unit,
    onLaunchApp: (VirtualAppId) -> Unit,
    onDismiss: () -> Unit,
    installedAppIds: Set<VirtualAppId> = VirtualAppId.entries.toSet(),
    removableAppIds: Set<VirtualAppId> = emptySet(),
    onDeleteApp: (VirtualAppId) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var isDeleteMode by remember { mutableStateOf(false) }
    var pendingDeleteApp by remember { mutableStateOf<VirtualAppDescriptor?>(null) }
    var protectedCoreNotice by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(visible) {
        if (!visible) {
            isDeleteMode = false
            pendingDeleteApp = null
            protectedCoreNotice = null
        }
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + slideInVertically(
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = Spring.StiffnessMediumLow
            )
        ) { it / 2 },
        exit = fadeOut() + slideOutVertically { it / 2 },
        modifier = modifier
    ) {
        val focusManager = LocalFocusManager.current
        val surfaceBg = if (isDarkDisplay) PhoneShadeSurfaceDark else PhoneShadeSurfaceLight
        val primaryText = if (isDarkDisplay) Color.White else MaterialTheme.colorScheme.onSurface
        val secondaryText = if (isDarkDisplay) Color.White.copy(alpha = 0.72f) else MaterialTheme.colorScheme.onSurfaceVariant
        val fieldBg = if (isDarkDisplay) PhoneTileInactiveDark else PhoneTileInactiveLight

        val installedCatalog = remember(installedAppIds) {
            AppCatalog.allApps.filter { it.id in installedAppIds }
        }
        val filteredApps = remember(searchQuery, selectedCategory, installedCatalog) {
            val normalizedQuery = searchQuery.trim().lowercase()
            installedCatalog.filter { app ->
                val matchesCategory = selectedCategory == AppCategory.ALL || app.category == selectedCategory
                val matchesQuery = normalizedQuery.isEmpty() ||
                    app.name.lowercase().contains(normalizedQuery) ||
                    app.category.label.lowercase().contains(normalizedQuery) ||
                    app.summary.lowercase().contains(normalizedQuery)
                matchesCategory && matchesQuery
            }
        }

        Surface(
            color = surfaceBg,
            modifier = Modifier
                .fillMaxSize()
                .testTag("app_drawer_overlay")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Swipe-down Handle & Header Row
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .pointerInput(Unit) {
                            detectVerticalDragGestures { _, dragAmount ->
                                if (dragAmount > 20f) onDismiss()
                            }
                        },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .width(40.dp)
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(primaryText.copy(alpha = 0.35f))
                    )
                    Spacer(modifier = Modifier.height(6.dp))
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
                                imageVector = Icons.Rounded.Apps,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Applications",
                                color = primaryText,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "${filteredApps.size}",
                                color = secondaryText,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 11.sp
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (removableAppIds.isNotEmpty()) {
                                IconButton(
                                    onClick = {
                                        isDeleteMode = !isDeleteMode
                                        protectedCoreNotice = null
                                    },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("app_drawer_delete_mode_toggle")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = if (isDeleteMode) "Exit delete mode" else "Delete apps",
                                        tint = if (isDeleteMode) AppIconRed else primaryText
                                    )
                                }
                            }

                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("app_drawer_close_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.KeyboardArrowDown,
                                    contentDescription = "Close App Drawer",
                                    tint = primaryText
                                )
                            }
                        }
                    }
                }

                if (isDeleteMode) {
                    Surface(
                        color = AppIconRed.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, AppIconRed.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("app_drawer_delete_banner")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = protectedCoreNotice ?: "Tap a highlighted app to delete it",
                                color = primaryText,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(
                                onClick = {
                                    isDeleteMode = false
                                    protectedCoreNotice = null
                                },
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 40.dp)
                                    .testTag("app_drawer_delete_done_button")
                            ) {
                                Text("Done", fontSize = 12.sp, color = AppIconRed)
                            }
                        }
                    }
                }

                // Search Bar
                TextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = {
                        Text(
                            text = "Search apps or categories...",
                            color = secondaryText,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Search apps",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(19.dp)
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { onSearchQueryChange("") },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("app_drawer_clear_search")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Clear search",
                                    tint = secondaryText,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(26.dp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = fieldBg,
                        unfocusedContainerColor = fieldBg,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        focusedTextColor = primaryText,
                        unfocusedTextColor = primaryText
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("app_drawer_search")
                )

                // Category Chips Row
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(horizontal = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(AppCategory.entries, key = { it.name }) { category ->
                        val count = if (category == AppCategory.ALL) {
                            installedCatalog.size
                        } else {
                            installedCatalog.count { it.category == category }
                        }
                        val isSelected = selectedCategory == category
                        FilterChip(
                            selected = isSelected,
                            onClick = { onSelectCategory(category) },
                            label = {
                                Text(
                                    text = "${category.label} ($count)",
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("drawer_category_${category.name.lowercase()}")
                        )
                    }
                }

                // App Icons Grid or Empty Search State
                if (filteredApps.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SearchOff,
                            contentDescription = null,
                            tint = secondaryText,
                            modifier = Modifier.size(38.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "No apps match \"$searchQuery\"",
                            color = primaryText,
                            style = MaterialTheme.typography.titleSmall,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = {
                                onSearchQueryChange("")
                                onSelectCategory(AppCategory.ALL)
                            },
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                        ) {
                            Text("Reset filters")
                        }
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 72.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(bottom = 12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .testTag("app_drawer_grid")
                    ) {
                        items(filteredApps, key = { it.id.name }) { app ->
                            val isRemovable = app.id in removableAppIds
                            AppDrawerIconTile(
                                app = app,
                                labelColor = primaryText,
                                isDeleteBadgeVisible = isDeleteMode && isRemovable,
                                isDimmed = isDeleteMode && !isRemovable,
                                onClick = {
                                    focusManager.clearFocus()
                                    if (isDeleteMode) {
                                        if (isRemovable) {
                                            protectedCoreNotice = null
                                            pendingDeleteApp = app
                                        } else {
                                            protectedCoreNotice = "${app.name} is a core OS app and stays installed"
                                        }
                                    } else {
                                        onLaunchApp(app.id)
                                    }
                                },
                                onLongClick = if (isRemovable) {
                                    {
                                        focusManager.clearFocus()
                                        pendingDeleteApp = app
                                    }
                                } else {
                                    {
                                        focusManager.clearFocus()
                                        isDeleteMode = true
                                        protectedCoreNotice = "${app.name} is a core OS app and stays installed"
                                    }
                                }
                            )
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
                    modifier = Modifier.testTag("app_drawer_confirm_delete_button")
                ) {
                    Text("Delete", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { pendingDeleteApp = null },
                    modifier = Modifier.testTag("app_drawer_cancel_delete_button")
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppDrawerIconTile(
    app: VirtualAppDescriptor,
    labelColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tagPrefix: String = "app_icon",
    onLongClick: (() -> Unit)? = null,
    isDeleteBadgeVisible: Boolean = false,
    isDimmed: Boolean = false
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.90f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "app_icon_press_scale"
    )

    Column(
        modifier = modifier
            .scale(scale)
            .alpha(if (isDimmed) 0.42f else 1f)
            .defaultMinSize(minWidth = 64.dp, minHeight = 76.dp)
            .clip(RoundedCornerShape(16.dp))
            .combinedClickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(),
                onClick = onClick,
                onLongClick = onLongClick
            )
            .padding(vertical = 6.dp, horizontal = 4.dp)
            .testTag("${tagPrefix}_${app.id.name.lowercase()}"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(contentAlignment = Alignment.TopEnd) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(
                    1.dp,
                    if (isDeleteBadgeVisible) AppIconRed else Color.White.copy(alpha = 0.2f)
                ),
                tonalElevation = 4.dp,
                modifier = Modifier.size(50.dp)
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
                        modifier = Modifier.size(26.dp)
                    )
                }
            }

            if (isDeleteBadgeVisible) {
                Box(
                    modifier = Modifier
                        .padding(top = 0.dp, end = 0.dp)
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(AppIconRed)
                        .testTag("app_drawer_delete_badge_${app.id.name.lowercase()}"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Delete ${app.name}",
                        tint = Color.White,
                        modifier = Modifier.size(12.dp)
                    )
                }
            } else if (app.badgeCount > 0) {
                Box(
                    modifier = Modifier
                        .padding(top = 1.dp, end = 1.dp)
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
