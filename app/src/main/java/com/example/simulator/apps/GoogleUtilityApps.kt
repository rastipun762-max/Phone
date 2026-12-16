package com.example.simulator.apps

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Directions
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material.icons.rounded.ZoomOut
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.simulator.camera.CameraPhotoEntry
import com.example.simulator.model.SmartphoneUiState
import com.example.ui.theme.AppIconAmber
import com.example.ui.theme.AppIconBlue
import com.example.ui.theme.AppIconEmerald
import com.example.ui.theme.AppIconIndigo
import com.example.ui.theme.AppIconOrange
import com.example.ui.theme.AppIconRed
import com.example.ui.theme.AppIconTeal
import com.example.ui.theme.AppIconViolet
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ProEduCyan
import com.example.ui.theme.StatusOnlineGreen
import kotlinx.coroutines.delay
import java.io.File
import java.net.URLEncoder

@Composable
fun SearchAppBody(
    state: VirtualAppsUiState,
    phoneState: SmartphoneUiState,
    viewModel: VirtualAppsViewModel,
    onOpenUrlInChrome: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var query by rememberSaveable { mutableStateOf("") }

    fun submitQuery(q: String) {
        val clean = q.trim()
        if (clean.isEmpty()) return
        viewModel.recordSearchQuery(clean)
        val encoded = URLEncoder.encode(clean, "UTF-8")
        onOpenUrlInChrome("https://www.google.com/search?q=$encoded")
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search web, news, topics...", fontSize = 13.sp) },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("google_search_input")
                )
                Button(
                    onClick = { submitQuery(query) },
                    enabled = query.isNotBlank(),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 52.dp)
                        .testTag("google_search_submit")
                ) {
                    Text("Go")
                }
            }
        }

        // Instant Local Snapshot Card
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "${phoneState.region.countryName} • ${phoneState.clockTimeFormatted}",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        text = "${phoneState.dayOfWeekFormatted} • Network: ${phoneState.network.label} • Battery: ${phoneState.battery.levelPercent}%",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {
            Text("Trending Topics", style = MaterialTheme.typography.titleSmall)
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Android 16", "Jetpack Compose", "Roblox Discover", "Space Telescope").forEach { topic ->
                    FilterChip(
                        selected = false,
                        onClick = { submitQuery(topic) },
                        label = { Text(topic, fontSize = 12.sp) },
                        modifier = Modifier.defaultMinSize(minHeight = 40.dp)
                    )
                }
            }
        }

        item {
            Text("Recent Searches", style = MaterialTheme.typography.titleSmall)
        }

        items(state.searchHistory) { item ->
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { submitQuery(item) }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Rounded.History, contentDescription = null, tint = AppIconBlue)
                    Text(item, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                    Icon(Icons.Rounded.Public, contentDescription = "Open in Chrome", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
fun MapsAppBody(
    onOpenUrlInChrome: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val landmarks = MapsEngine.landmarks
    var origin by remember { mutableStateOf(landmarks.first()) }
    var destination by remember { mutableStateOf(landmarks[2]) }
    var mapZoom by remember { mutableFloatStateOf(1.0f) }

    val (distKm, etaMins) = remember(origin, destination) {
        MapsEngine.estimateRoute(origin, destination)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Interactive Vector Map Canvas
        Card(
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, AppIconTeal.copy(alpha = 0.45f)),
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1.32f)
        ) {
            val isDarkMap = MaterialTheme.colorScheme.background.red < 0.5f
            val mapBgColor = if (isDarkMap) Color(0xFF0E1B2B) else Color(0xFFE8F1FA)
            val mapGridColor = if (isDarkMap) Color(0xFF1E324B) else Color(0xFFCBD5E1)
            val mapRouteColor = if (isDarkMap) ProEduCyan else MaterialTheme.colorScheme.primary

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(mapBgColor)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val cx = w * 0.5f
                    val cy = h * 0.5f
                    fun tx(nx: Float) = cx + (nx - 0.5f) * w * mapZoom
                    fun ty(ny: Float) = cy + (ny - 0.5f) * h * mapZoom

                    // City street grid
                    for (i in 1..7) {
                        val p = i / 8f
                        drawLine(mapGridColor, Offset(0f, ty(p)), Offset(w, ty(p)), strokeWidth = 2f)
                        drawLine(mapGridColor, Offset(tx(p), 0f), Offset(tx(p), h), strokeWidth = 2f)
                    }

                    // Route line
                    val fromPt = Offset(tx(origin.xNorm), ty(origin.yNorm))
                    val toPt = Offset(tx(destination.xNorm), ty(destination.yNorm))
                    drawLine(
                        color = mapRouteColor,
                        start = fromPt,
                        end = toPt,
                        strokeWidth = 6f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f))
                    )

                    // Landmarks
                    landmarks.forEach { lm ->
                        val pt = Offset(tx(lm.xNorm), ty(lm.yNorm))
                        val pinColor = when (lm.id) {
                            origin.id -> AppIconEmerald
                            destination.id -> AppIconRed
                            else -> AppIconAmber
                        }
                        drawCircle(pinColor.copy(alpha = 0.25f), radius = 18f * mapZoom, center = pt)
                        drawCircle(pinColor, radius = 9f * mapZoom, center = pt)
                    }
                }

                // Zoom Controls
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        onClick = { mapZoom = (mapZoom + 0.15f).coerceAtMost(1.5f) },
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.6f),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.ZoomIn, contentDescription = "Zoom in map", tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                    }
                    Surface(
                        onClick = { mapZoom = (mapZoom - 0.15f).coerceAtLeast(0.8f) },
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.6f),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.ZoomOut, contentDescription = "Zoom out map", tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }

        // Route Info Card
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.Directions, contentDescription = null, tint = AppIconTeal)
                    Column {
                        Text("${origin.name} → ${destination.name}", style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(
                            text = if (distKm == 0.0) "Arrived at destination" else "$distKm km • ~$etaMins min drive",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                OutlinedButton(
                    onClick = {
                        val q = URLEncoder.encode(destination.name, "UTF-8")
                        onOpenUrlInChrome("https://www.google.com/maps/search/?api=1&query=$q")
                    },
                    modifier = Modifier.defaultMinSize(minHeight = 44.dp)
                ) {
                    Text("Web", fontSize = 12.sp)
                }
            }
        }

        // Destination Pins
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(landmarks, key = { it.id }) { lm ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { destination = lm }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = null,
                            tint = if (destination.id == lm.id) AppIconRed else AppIconTeal
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(lm.name, style = MaterialTheme.typography.titleSmall)
                            Text("${lm.category} • ${lm.address}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        TextButton(onClick = { origin = lm }) {
                            Text(if (origin.id == lm.id) "Start" else "Set Start", fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DriveAppBody(
    state: VirtualAppsUiState,
    viewModel: VirtualAppsViewModel,
    modifier: Modifier = Modifier
) {
    var filterMode by rememberSaveable { mutableIntStateOf(0) } // 0=My Drive, 1=Starred, 2=Shared
    var showNewDoc by remember { mutableStateOf(false) }
    var previewDoc by remember { mutableStateOf<VirtualDriveItem?>(null) }

    if (showNewDoc) {
        var title by remember { mutableStateOf("") }
        var content by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showNewDoc = false },
            title = { Text("New Cloud Doc") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Doc Title") }, singleLine = true)
                    OutlinedTextField(value = content, onValueChange = { content = it }, label = { Text("Summary") }, minLines = 3)
                }
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.addDriveDoc(title, content)
                    showNewDoc = false
                }) { Text("Create") }
            },
            dismissButton = {
                TextButton(onClick = { showNewDoc = false }) { Text("Cancel") }
            }
        )
    }

    previewDoc?.let { doc ->
        AlertDialog(
            onDismissRequest = { previewDoc = null },
            title = { Text(doc.title) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("${doc.typeLabel} • ${doc.sizeLabel} • ${doc.owner}", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                    Text(doc.contentPreview, style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = { Button(onClick = { previewDoc = null }) { Text("Done") } }
        )
    }

    val visible = state.driveItems.filter {
        when (filterMode) {
            1 -> it.isStarred
            2 -> it.isShared
            else -> true
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.Cloud, contentDescription = null, tint = AppIconAmber)
                        Text("Cloud Storage", style = MaterialTheme.typography.titleSmall)
                    }
                    Text("4.2 GB / 15 GB", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp)
                }
                LinearProgressIndicator(
                    progress = { 0.28f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(CircleShape)
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("My Drive", "Starred", "Shared").forEachIndexed { idx, label ->
                    FilterChip(
                        selected = filterMode == idx,
                        onClick = { filterMode = idx },
                        label = { Text(label, fontSize = 11.sp) },
                        modifier = Modifier.defaultMinSize(minHeight = 40.dp)
                    )
                }
            }
            Button(
                onClick = { showNewDoc = true },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.defaultMinSize(minHeight = 44.dp)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Create Drive Doc", modifier = Modifier.size(16.dp))
                Text("Doc", fontSize = 12.sp)
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(visible, key = { it.id }) { doc ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { previewDoc = doc }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Rounded.Description, contentDescription = null, tint = AppIconAmber)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(doc.title, style = MaterialTheme.typography.titleSmall)
                            Text("${doc.typeLabel} • ${doc.sizeLabel} • ${doc.modifiedLabel}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(
                            onClick = { viewModel.toggleDriveStar(doc.id) },
                            modifier = Modifier.size(44.dp)
                        ) {
                            Icon(
                                imageVector = if (doc.isStarred) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                contentDescription = "Star drive item",
                                tint = if (doc.isStarred) AppIconAmber else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PhotosAppBody(
    state: VirtualAppsUiState,
    cameraPhotos: List<CameraPhotoEntry>,
    viewModel: VirtualAppsViewModel,
    modifier: Modifier = Modifier
) {
    var filterMode by rememberSaveable { mutableIntStateOf(0) } // 0=All, 1=Camera, 2=Favorites
    var selectedPhoto by remember { mutableStateOf<VirtualPhotoAsset?>(null) }

    val combined = remember(cameraPhotos, state.samplePhotos) {
        val captured = cameraPhotos.map { entry ->
            VirtualPhotoAsset(
                id = "cam_${entry.id}",
                title = entry.sourceLabel,
                album = "Camera",
                dateLabel = entry.timestampLabel,
                accentHex = 0xFF3B82F6,
                isFavorite = entry.isFavorite,
                filePath = entry.filePath
            )
        }
        captured + state.samplePhotos
    }

    val visible = combined.filter { photo ->
        when (filterMode) {
            1 -> photo.album == "Camera"
            2 -> photo.isFavorite
            else -> true
        }
    }

    selectedPhoto?.let { photo ->
        AlertDialog(
            onDismissRequest = { selectedPhoto = null },
            title = { Text(photo.title) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1.2f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(Color(photo.accentHex), Color(0xFF0F172A))
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (photo.filePath != null) {
                            AsyncImage(
                                model = File(photo.filePath),
                                contentDescription = photo.title,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, tint = Color.White, modifier = Modifier.size(48.dp))
                        }
                    }
                    Text("${photo.album} • ${photo.dateLabel}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
            confirmButton = { Button(onClick = { selectedPhoto = null }) { Text("Close") } }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("All", "Camera", "Favorites").forEachIndexed { idx, label ->
                FilterChip(
                    selected = filterMode == idx,
                    onClick = { filterMode = idx },
                    label = { Text(label, fontSize = 12.sp) },
                    modifier = Modifier.defaultMinSize(minHeight = 40.dp)
                )
            }
        }

        if (visible.isEmpty()) {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "No photos in this album yet. Capture one using Camera or switch back to All.",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(16.dp)
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(visible, key = { it.id }) { photo ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedPhoto = photo }
                    ) {
                        Column {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(104.dp)
                                    .background(
                                        Brush.linearGradient(
                                            listOf(Color(photo.accentHex), Color(0xFF1E293B))
                                        )
                                    )
                            ) {
                                if (photo.filePath != null) {
                                    AsyncImage(
                                        model = File(photo.filePath),
                                        contentDescription = photo.title,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.PhotoLibrary,
                                        contentDescription = null,
                                        tint = Color.White.copy(alpha = 0.8f),
                                        modifier = Modifier
                                            .size(32.dp)
                                            .align(Alignment.Center)
                                    )
                                }
                                if (photo.filePath == null) {
                                    IconButton(
                                        onClick = { viewModel.toggleSamplePhotoFavorite(photo.id) },
                                        modifier = Modifier.align(Alignment.TopEnd)
                                    ) {
                                        Icon(
                                            imageVector = if (photo.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                            contentDescription = "Favorite photo",
                                            tint = if (photo.isFavorite) AppIconRed else Color.White
                                        )
                                    }
                                }
                            }
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(photo.title, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(photo.album, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TranslateAppBody(
    state: VirtualAppsUiState,
    viewModel: VirtualAppsViewModel,
    onOpenUrlInChrome: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val result = remember(state.translateInput, state.translateSource, state.translateTarget) {
        TranslateEngine.translate(state.translateInput, state.translateSource, state.translateTarget)
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "From: ${state.translateSource.label}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    )
                }
                IconButton(
                    onClick = viewModel::swapTranslateLanguages,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("translate_swap_button")
                ) {
                    Icon(Icons.Rounded.SwapHoriz, contentDescription = "Swap source and target languages")
                }
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "To: ${state.translateTarget.label}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                TranslateLanguage.entries.forEach { lang ->
                    FilterChip(
                        selected = state.translateTarget == lang,
                        onClick = { viewModel.setTranslateTarget(lang) },
                        label = { Text(lang.label, fontSize = 11.sp) },
                        modifier = Modifier.defaultMinSize(minHeight = 40.dp)
                    )
                }
            }
        }

        item {
            OutlinedTextField(
                value = state.translateInput,
                onValueChange = viewModel::updateTranslateInput,
                label = { Text("Enter text (${state.translateSource.label})") },
                minLines = 2,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("translate_input")
            )
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                TranslateEngine.quickPhrases.forEach { phrase ->
                    FilterChip(
                        selected = state.translateInput.equals(phrase, ignoreCase = true),
                        onClick = { viewModel.updateTranslateInput(phrase) },
                        label = { Text(phrase, fontSize = 11.sp) },
                        modifier = Modifier.defaultMinSize(minHeight = 38.dp)
                    )
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, AppIconIndigo.copy(alpha = 0.45f)),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = state.translateTarget.label,
                        fontSize = 11.sp,
                        color = AppIconIndigo,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = result.translatedText.ifEmpty { "Type or pick a phrase above" },
                        style = MaterialTheme.typography.titleMedium
                    )
                    result.pronunciationNote?.let { note ->
                        Text(note, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        item {
            OutlinedButton(
                onClick = {
                    val encoded = URLEncoder.encode(state.translateInput, "UTF-8")
                    val url = "https://translate.google.com/?sl=${state.translateSource.code}&tl=${state.translateTarget.code}&text=$encoded"
                    onOpenUrlInChrome(url)
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
            ) {
                Icon(Icons.Rounded.Public, contentDescription = null)
                Spacer(modifier = Modifier.size(6.dp))
                Text("Open Google Translate in Chrome")
            }
        }
    }
}

@Composable
fun DiagnosticsAppBody(
    state: SmartphoneUiState,
    modifier: Modifier = Modifier
) {
    var runningCheck by remember { mutableStateOf(false) }
    var lastRunSummary by remember { mutableStateOf("Tap Run System Check to verify all subsystems.") }

    LaunchedEffect(runningCheck) {
        if (runningCheck) {
            delay(850L)
            val runtime = Runtime.getRuntime()
            val usedMb = (runtime.totalMemory() - runtime.freeMemory()) / (1024 * 1024)
            val maxMb = runtime.maxMemory() / (1024 * 1024)
            lastRunSummary = "All checks passed • Network: ${state.network.label} • JVM Heap: ${usedMb}MB / ${maxMb}MB"
            runningCheck = false
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.Speed, contentDescription = null, tint = AppIconViolet)
                        Text("Device Health & Telemetry", style = MaterialTheme.typography.titleSmall)
                    }
                    Text(lastRunSummary, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (runningCheck) {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    }
                    Button(
                        onClick = { runningCheck = true },
                        enabled = !runningCheck,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("diagnostics_run_button")
                    ) {
                        Text(if (runningCheck) "Running Checks..." else "Run System Check")
                    }
                }
            }
        }

        val items = listOf(
            "Region & Locale" to "${state.region.countryName} (${state.region.localeTag})",
            "Time Zone" to "${state.region.timeZoneId} (${state.timezoneAbbr})",
            "Battery" to "${state.battery.levelPercent}% (${if (state.battery.isCharging) "Charging" else state.battery.healthLabel})",
            "Network" to "${state.network.label} • Validated=${state.network.isValidated}",
            "Display Theme" to if (state.isDarkDisplay) "Dark Mode Active" else "Light Mode Active",
            "Installed Apps" to "${state.installedAppIds.size} active in Pro Edu Shell"
        )
        items(items) { (label, value) ->
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(label, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(value, style = MaterialTheme.typography.bodyMedium)
                    }
                    Icon(Icons.Rounded.CheckCircle, contentDescription = "Healthy", tint = StatusOnlineGreen)
                }
            }
        }
    }
}
