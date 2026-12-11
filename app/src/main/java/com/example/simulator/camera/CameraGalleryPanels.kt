package com.example.simulator.camera

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.AppIconRed
import com.example.ui.theme.BezelInnerObsidian
import com.example.ui.theme.BezelOuterDark
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ProEduSky
import com.example.ui.theme.StatusOnlineGreen
import com.example.ui.theme.StatusWarningAmber
import java.io.File

@Composable
fun GalleryAppScreen(
    viewModel: CameraViewModel,
    onOpenCameraApp: () -> Unit,
    onExitToHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        if (state.route == CameraRoute.VIEWFINDER) {
            viewModel.openGalleryGrid()
        }
    }

    BackHandler(enabled = state.route == CameraRoute.PHOTO_DETAIL || state.showDeleteConfirm || state.showPhotoInfoSheet) {
        if (!viewModel.handleGalleryBack()) {
            onExitToHome()
        }
    }

    Surface(
        color = DarkBackground,
        contentColor = Color.White,
        modifier = modifier
            .fillMaxSize()
            .testTag("launched_app_gallery")
    ) {
        when (state.route) {
            CameraRoute.PHOTO_DETAIL -> {
                val selected = state.selectedPhoto
                if (selected == null) {
                    viewModel.openGalleryGrid()
                } else {
                    PhotoDetailViewer(
                        photo = selected,
                        showInfoSheet = state.showPhotoInfoSheet,
                        showDeleteConfirm = state.showDeleteConfirm,
                        onBack = viewModel::openGalleryGrid,
                        onToggleFavorite = { viewModel.toggleFavoritePhoto(selected.id) },
                        onToggleInfoSheet = { viewModel.setPhotoInfoSheetVisible(!state.showPhotoInfoSheet) },
                        onRequestDelete = { viewModel.setDeleteConfirmVisible(true) },
                        onDismissDelete = { viewModel.setDeleteConfirmVisible(false) },
                        onConfirmDelete = viewModel::deleteSelectedPhoto
                    )
                }
            }
            else -> {
                CameraGalleryPanel(
                    photos = state.visiblePhotos,
                    totalPhotoCount = state.photos.size,
                    showFavoritesOnly = state.showFavoritesOnly,
                    backLabel = "Home",
                    onBack = onExitToHome,
                    onToggleFavoritesOnly = viewModel::toggleFavoritesFilter,
                    onSelectPhoto = viewModel::openPhotoDetail,
                    onOpenCamera = onOpenCameraApp
                )
            }
        }
    }
}

@Composable
fun CameraGalleryPanel(
    photos: List<CameraPhotoEntry>,
    totalPhotoCount: Int,
    showFavoritesOnly: Boolean,
    backLabel: String,
    onBack: () -> Unit,
    onToggleFavoritesOnly: () -> Unit,
    onSelectPhoto: (String) -> Unit,
    onOpenCamera: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        // Gallery Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(DarkSurface)
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("gallery_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back to $backLabel",
                        tint = Color.White
                    )
                }
                Column {
                    Text(
                        text = stringResource(R.string.gallery_app_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                    Text(
                        text = "$totalPhotoCount ${if (totalPhotoCount == 1) "photo" else "photos"} captured",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                        color = Color.White.copy(alpha = 0.7f)
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(
                    selected = showFavoritesOnly,
                    onClick = onToggleFavoritesOnly,
                    label = {
                        Text(
                            text = if (showFavoritesOnly) "Favorites" else "All",
                            fontSize = 11.sp
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = if (showFavoritesOnly) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = null,
                            tint = if (showFavoritesOnly) AppIconRed else Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = BezelOuterDark,
                        labelColor = Color.White,
                        selectedContainerColor = AppIconRed.copy(alpha = 0.22f),
                        selectedLabelColor = Color.White
                    ),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 40.dp)
                        .testTag("gallery_favorites_filter")
                )

                IconButton(
                    onClick = onOpenCamera,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("gallery_open_camera_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CameraAlt,
                        contentDescription = "Open Camera",
                        tint = ProEduSky
                    )
                }
            }
        }

        HorizontalDivider(color = BezelOuterDark)

        if (photos.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkSurface),
                    border = BorderStroke(1.dp, ProEduSky.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(ProEduSky.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PhotoLibrary,
                                contentDescription = null,
                                tint = ProEduSky,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                        Text(
                            text = if (showFavoritesOnly) "No Favorite Photos Yet" else "No Photos Captured Yet",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                        Text(
                            text = if (showFavoritesOnly) {
                                "Tap the heart icon while viewing any captured photo to mark it as a favorite."
                            } else {
                                "Capture photos using the Live Camera or Virtual Studio Simulation to review them here."
                            },
                            fontSize = 13.sp,
                            color = Color.White.copy(alpha = 0.72f)
                        )
                        Button(
                            onClick = if (showFavoritesOnly) onToggleFavoritesOnly else onOpenCamera,
                            colors = ButtonDefaults.buttonColors(containerColor = ProEduSky),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("gallery_empty_cta")
                        ) {
                            Text(
                                text = if (showFavoritesOnly) "Show All Photos" else "Open Camera",
                                color = BezelInnerObsidian,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                contentPadding = PaddingValues(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .testTag("gallery_photo_grid")
            ) {
                items(photos, key = { it.id }) { entry ->
                    Box(
                        modifier = Modifier
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(DarkSurface)
                            .clickable { onSelectPhoto(entry.id) }
                            .testTag("gallery_photo_item_${entry.id}")
                    ) {
                        AsyncImage(
                            model = File(entry.filePath),
                            contentDescription = "${entry.sourceLabel} captured ${entry.timestampLabel}",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )

                        // Source tag badge (SIM or CAM)
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(5.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(BezelInnerObsidian.copy(alpha = 0.78f))
                                .padding(horizontal = 5.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = if (entry.isSimulated) "SIM" else "CAM",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (entry.isSimulated) StatusWarningAmber else StatusOnlineGreen
                            )
                        }

                        if (entry.isFavorite) {
                            Icon(
                                imageVector = Icons.Rounded.Favorite,
                                contentDescription = "Favorite",
                                tint = AppIconRed,
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(6.dp)
                                    .size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PhotoDetailViewer(
    photo: CameraPhotoEntry,
    showInfoSheet: Boolean,
    showDeleteConfirm: Boolean,
    onBack: () -> Unit,
    onToggleFavorite: () -> Unit,
    onToggleInfoSheet: () -> Unit,
    onRequestDelete: () -> Unit,
    onDismissDelete: () -> Unit,
    onConfirmDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    var scale by remember(photo.id) { mutableFloatStateOf(1f) }
    var panOffset by remember(photo.id) { mutableStateOf(Offset.Zero) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BezelInnerObsidian)
            .testTag("photo_detail_viewer")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Action Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DarkSurface)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("detail_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back to Gallery",
                            tint = Color.White
                        )
                    }
                    Column {
                        Text(
                            text = photo.sourceLabel,
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = photo.timestampLabel,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            color = Color.White.copy(alpha = 0.68f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("detail_favorite_button")
                    ) {
                        Icon(
                            imageVector = if (photo.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = "Toggle Favorite",
                            tint = if (photo.isFavorite) AppIconRed else Color.White
                        )
                    }
                    IconButton(
                        onClick = onToggleInfoSheet,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("detail_info_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = "Photo Details",
                            tint = if (showInfoSheet) ProEduSky else Color.White
                        )
                    }
                    IconButton(
                        onClick = onRequestDelete,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("detail_delete_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Delete Photo",
                            tint = AppIconRed
                        )
                    }
                }
            }

            // Zoomable Photo Stage
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .pointerInput(photo.id) {
                        detectTransformGestures { _, pan, zoom, _ ->
                            val nextScale = (scale * zoom).coerceIn(1f, 4f)
                            scale = nextScale
                            panOffset = if (nextScale > 1.02f) {
                                Offset(panOffset.x + pan.x, panOffset.y + pan.y)
                            } else {
                                Offset.Zero
                            }
                        }
                    }
                    .pointerInput(photo.id) {
                        detectTapGestures(
                            onDoubleTap = {
                                if (scale > 1.05f) {
                                    scale = 1f
                                    panOffset = Offset.Zero
                                } else {
                                    scale = 2.2f
                                }
                            }
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = File(photo.filePath),
                    contentDescription = "${photo.sourceLabel} full preview",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(10.dp)
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                            translationX = panOffset.x
                            translationY = panOffset.y
                        }
                )
            }

            // Bottom Optical Strip / Info Panel
            Surface(
                color = DarkSurface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${photo.lensLabel} • ${photo.filter.label} • ${CameraFormatters.formatZoom(photo.zoomLevel)}",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp,
                            color = ProEduSky
                        )
                        Text(
                            text = "${photo.widthPx}×${photo.heightPx}",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.72f)
                        )
                    }

                    if (showInfoSheet) {
                        HorizontalDivider(color = BezelOuterDark)
                        Spacer(modifier = Modifier.height(2.dp))
                        PhotoMetadataRow("Capture Source", photo.sourceLabel)
                        PhotoMetadataRow("Aspect Ratio", photo.aspectRatioLabel)
                        PhotoMetadataRow("File Size", CameraFormatters.formatFileSize(photo.fileSizeBytes))
                        PhotoMetadataRow("Saved Storage", File(photo.filePath).name)
                    }
                }
            }
        }

        if (showDeleteConfirm) {
            AlertDialog(
                onDismissRequest = onDismissDelete,
                title = { Text("Delete Photo?") },
                text = { Text("This permanently removes the captured image from local gallery storage.") },
                confirmButton = {
                    TextButton(
                        onClick = onConfirmDelete,
                        modifier = Modifier.testTag("confirm_delete_photo_button")
                    ) {
                        Text("Delete", color = AppIconRed, fontWeight = FontWeight.SemiBold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = onDismissDelete) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}

@Composable
private fun PhotoMetadataRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            color = Color.White.copy(alpha = 0.65f)
        )
        Text(
            text = value,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 11.sp,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
