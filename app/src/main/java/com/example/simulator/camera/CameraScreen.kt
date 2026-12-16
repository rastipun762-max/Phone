package com.example.simulator.camera

import android.Manifest
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Cameraswitch
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FlashAuto
import androidx.compose.material.icons.rounded.FlashOff
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.GridOff
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.AppIconAmber
import com.example.ui.theme.AppIconEmerald
import com.example.ui.theme.AppIconIndigo
import com.example.ui.theme.AppIconRed
import com.example.ui.theme.AppIconViolet
import com.example.ui.theme.BezelButtonMetal
import com.example.ui.theme.BezelInnerObsidian
import com.example.ui.theme.BezelOuterDark
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ProEduCyan
import com.example.ui.theme.ProEduSky
import com.example.ui.theme.StatusOnlineGreen
import com.example.ui.theme.StatusWarningAmber
import java.io.File
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun CameraScreen(
    viewModel: CameraViewModel,
    onExitToHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        viewModel.onPermissionResult(granted)
    }

    LaunchedEffect(Unit) {
        viewModel.refreshPermissionStatus()
        viewModel.openViewfinder()
    }

    BackHandler(enabled = state.route != CameraRoute.VIEWFINDER || state.countdownRemaining > 0) {
        if (!viewModel.handleCameraBack()) {
            onExitToHome()
        }
    }

    var liveImageCapture by remember { mutableStateOf<ImageCapture?>(null) }

    val executeLiveCapture: (File, (Boolean, String?) -> Unit) -> Unit = { outputFile, callback ->
        val capture = liveImageCapture
        if (capture == null) {
            callback(false, "CameraX session still initializing")
        } else {
            val options = ImageCapture.OutputFileOptions.Builder(outputFile).build()
            capture.takePicture(
                options,
                ContextCompat.getMainExecutor(context),
                object : ImageCapture.OnImageSavedCallback {
                    override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                        callback(true, null)
                    }

                    override fun onError(exception: ImageCaptureException) {
                        callback(false, exception.message ?: "Live capture failed")
                    }
                }
            )
        }
    }

    Surface(
        color = DarkBackground,
        contentColor = Color.White,
        modifier = modifier
            .fillMaxSize()
            .testTag("launched_app_camera")
    ) {
        when (state.route) {
            CameraRoute.VIEWFINDER -> {
                CameraViewfinderContent(
                    state = state,
                    onClose = onExitToHome,
                    onRequestLiveMode = {
                        if (state.hasCameraPermission) {
                            viewModel.setCaptureMode(CameraCaptureMode.LIVE_CAMERA)
                        } else {
                            permissionLauncher.launch(Manifest.permission.CAMERA)
                        }
                    },
                    onSelectSimulationMode = {
                        viewModel.setCaptureMode(CameraCaptureMode.SIMULATION)
                    },
                    onToggleGrid = viewModel::toggleGridLines,
                    onCycleTimer = viewModel::cycleTimer,
                    onCycleFlash = viewModel::cycleFlashMode,
                    onCycleAspectRatio = viewModel::cycleAspectRatio,
                    onToggleSound = viewModel::toggleShutterSound,
                    onSelectScene = viewModel::selectSimulatedScene,
                    onSelectFilter = viewModel::selectFilter,
                    onSelectZoom = viewModel::setZoom,
                    onChangeExposure = viewModel::setExposureEv,
                    onOpenGallery = viewModel::openGalleryGrid,
                    onFlipLens = viewModel::toggleLens,
                    onCaptureClick = {
                        if (state.countdownRemaining > 0) {
                            viewModel.cancelCountdown()
                        } else {
                            viewModel.requestCapture(executeLiveCapture)
                        }
                    },
                    onLiveCaptureReady = { liveImageCapture = it },
                    onHardwareUnavailable = { viewModel.onHardwareAvailabilityChanged(false) }
                )
            }
            CameraRoute.GALLERY_GRID -> {
                CameraGalleryPanel(
                    photos = state.visiblePhotos,
                    totalPhotoCount = state.photos.size,
                    showFavoritesOnly = state.showFavoritesOnly,
                    backLabel = "Camera",
                    onBack = viewModel::openViewfinder,
                    onToggleFavoritesOnly = viewModel::toggleFavoritesFilter,
                    onSelectPhoto = viewModel::openPhotoDetail,
                    onOpenCamera = viewModel::openViewfinder
                )
            }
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
        }
    }
}

@Composable
private fun CameraViewfinderContent(
    state: CameraUiState,
    onClose: () -> Unit,
    onRequestLiveMode: () -> Unit,
    onSelectSimulationMode: () -> Unit,
    onToggleGrid: () -> Unit,
    onCycleTimer: () -> Unit,
    onCycleFlash: () -> Unit,
    onCycleAspectRatio: () -> Unit,
    onToggleSound: () -> Unit,
    onSelectScene: (SimulatedScene) -> Unit,
    onSelectFilter: (CameraFilter) -> Unit,
    onSelectZoom: (Float) -> Unit,
    onChangeExposure: (Float) -> Unit,
    onOpenGallery: () -> Unit,
    onFlipLens: () -> Unit,
    onCaptureClick: () -> Unit,
    onLiveCaptureReady: (ImageCapture?) -> Unit,
    onHardwareUnavailable: () -> Unit
) {
    var focusPoint by remember { mutableStateOf<Offset?>(null) }
    var showExposureControls by remember { mutableStateOf(false) }

    val flashAnim = remember { Animatable(0f) }
    LaunchedEffect(state.shutterFlashTrigger) {
        if (state.shutterFlashTrigger > 0L) {
            flashAnim.snapTo(0.85f)
            flashAnim.animateTo(0f, animationSpec = tween(durationMillis = 220))
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        // Top Utility Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(DarkSurface)
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Mode Pill Switcher: Virtual Studio Simulation vs Live CameraX
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(BezelOuterDark)
                    .padding(3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ModePillTab(
                    label = "Studio Sim",
                    selected = state.captureMode == CameraCaptureMode.SIMULATION,
                    onClick = onSelectSimulationMode,
                    testTag = "camera_mode_sim"
                )
                ModePillTab(
                    label = "Live Cam",
                    selected = state.captureMode == CameraCaptureMode.LIVE_CAMERA,
                    onClick = onRequestLiveMode,
                    testTag = "camera_mode_live"
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onCycleFlash,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("camera_flash_button")
                ) {
                    Icon(
                        imageVector = when (state.flashMode) {
                            CameraFlashMode.OFF -> Icons.Rounded.FlashOff
                            CameraFlashMode.AUTO -> Icons.Rounded.FlashAuto
                            CameraFlashMode.ON -> Icons.Rounded.FlashOn
                        },
                        contentDescription = "Flash mode ${state.flashMode.label}",
                        tint = if (state.flashMode == CameraFlashMode.OFF) Color.White else StatusWarningAmber,
                        modifier = Modifier.size(20.dp)
                    )
                }

                IconButton(
                    onClick = onCycleTimer,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("camera_timer_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Timer,
                            contentDescription = "Timer ${state.timer.label}",
                            tint = if (state.timer == CameraTimer.OFF) Color.White else ProEduCyan,
                            modifier = Modifier.size(20.dp)
                        )
                        if (state.timer != CameraTimer.OFF) {
                            Text(
                                text = state.timer.label,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                color = ProEduCyan,
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(top = 12.dp)
                            )
                        }
                    }
                }

                IconButton(
                    onClick = onToggleGrid,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("camera_grid_button")
                ) {
                    Icon(
                        imageVector = if (state.showGridLines) Icons.Rounded.GridOn else Icons.Rounded.GridOff,
                        contentDescription = "Toggle grid lines",
                        tint = if (state.showGridLines) ProEduSky else Color.White.copy(alpha = 0.7f),
                        modifier = Modifier.size(20.dp)
                    )
                }

                IconButton(
                    onClick = onClose,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("camera_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close Camera",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // Main Viewfinder Area
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            val useLiveViewfinder = state.captureMode == CameraCaptureMode.LIVE_CAMERA &&
                state.hasCameraPermission &&
                state.hasHardwareCamera

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(state.aspectRatio.previewRatio, matchHeightConstraintsFirst = true)
                    .clip(RoundedCornerShape(18.dp))
                    .background(BezelInnerObsidian)
                    .border(1.dp, BezelButtonMetal.copy(alpha = 0.6f), RoundedCornerShape(18.dp))
                    .pointerInput(Unit) {
                        detectTapGestures { offset ->
                            focusPoint = offset
                        }
                    }
                    .testTag("camera_viewfinder")
            ) {
                if (useLiveViewfinder) {
                    CameraXLivePreview(
                        lens = state.lens,
                        zoomLevel = state.zoomLevel,
                        flashMode = state.flashMode,
                        onImageCaptureReady = onLiveCaptureReady,
                        onHardwareUnavailable = onHardwareUnavailable,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    SimulatedViewfinderCanvas(
                        scene = state.simulatedScene,
                        lens = state.lens,
                        filter = state.filter,
                        zoomLevel = state.zoomLevel,
                        exposureEv = state.exposureEv,
                        flashEnabled = state.flashMode == CameraFlashMode.ON,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // Rule of Thirds Grid Overlay
                if (state.showGridLines) {
                    RuleOfThirdsGrid(modifier = Modifier.fillMaxSize())
                }

                // Focus Reticle on Tap
                focusPoint?.let { point ->
                    FocusReticleOverlay(
                        point = point,
                        onFadeComplete = { focusPoint = null }
                    )
                }

                // Prominent Mode / Optics Status Badge
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (!useLiveViewfinder) {
                        Surface(
                            color = BezelInnerObsidian.copy(alpha = 0.82f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, StatusWarningAmber.copy(alpha = 0.7f)),
                            modifier = Modifier.testTag("camera_simulation_badge")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(StatusWarningAmber)
                                )
                                Text(
                                    text = "${stringResource(R.string.camera_simulation_badge)} • ${state.simulatedScene.label}",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = StatusWarningAmber
                                )
                            }
                        }
                    } else {
                        Surface(
                            color = BezelInnerObsidian.copy(alpha = 0.78f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, StatusOnlineGreen.copy(alpha = 0.65f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(StatusOnlineGreen)
                                )
                                Text(
                                    text = "LIVE OPTICS • ${state.lens.focalLength}",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = StatusOnlineGreen
                                )
                            }
                        }
                    }
                }

                // Top-Right Aspect Ratio & Sound Mini Chips
                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = BezelInnerObsidian.copy(alpha = 0.78f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 32.dp)
                            .clickable(onClick = onCycleAspectRatio)
                            .testTag("camera_aspect_button")
                    ) {
                        Text(
                            text = state.aspectRatio.label,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                        )
                    }
                    Surface(
                        color = BezelInnerObsidian.copy(alpha = 0.78f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .size(32.dp)
                            .clickable(onClick = onToggleSound)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (state.shutterSoundEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                                contentDescription = "Toggle shutter sound",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                // Permission Prompt Pill if user tapped Live Cam before granting permission
                if (state.captureMode == CameraCaptureMode.LIVE_CAMERA && !state.hasCameraPermission) {
                    Surface(
                        color = BezelInnerObsidian.copy(alpha = 0.90f),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, ProEduSky.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(20.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Videocam,
                                contentDescription = null,
                                tint = ProEduSky,
                                modifier = Modifier.size(28.dp)
                            )
                            Text(
                                text = "Camera Access Required for Live Viewfinder",
                                style = MaterialTheme.typography.titleSmall,
                                color = Color.White
                            )
                            Text(
                                text = "Grant camera permission or continue capturing in Virtual Studio Simulation Mode.",
                                fontSize = 12.sp,
                                color = Color.White.copy(alpha = 0.78f)
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = onRequestLiveMode,
                                    colors = ButtonDefaults.buttonColors(containerColor = ProEduSky),
                                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                                ) {
                                    Text("Allow Camera", color = BezelInnerObsidian, fontWeight = FontWeight.SemiBold)
                                }
                                Button(
                                    onClick = onSelectSimulationMode,
                                    colors = ButtonDefaults.buttonColors(containerColor = BezelButtonMetal),
                                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                                ) {
                                    Text("Use Simulation", color = Color.White)
                                }
                            }
                        }
                    }
                }

                // Bottom-Viewfinder Zoom Pills & Exposure EV Toggle
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Zoom Pills
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(18.dp))
                            .background(BezelInnerObsidian.copy(alpha = 0.78f))
                            .padding(horizontal = 4.dp, vertical = 3.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        CameraFormatters.zoomStops.forEach { stop ->
                            val selected = kotlin.math.abs(state.zoomLevel - stop) < 0.05f
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(if (selected) ProEduSky else Color.Transparent)
                                    .clickable { onSelectZoom(stop) }
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = CameraFormatters.formatZoom(stop),
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) BezelInnerObsidian else Color.White
                                )
                            }
                        }
                    }

                    // EV Chip
                    Surface(
                        color = if (showExposureControls) ProEduSky else BezelInnerObsidian.copy(alpha = 0.78f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .clickable { showExposureControls = !showExposureControls }
                            .testTag("camera_ev_toggle")
                    ) {
                        val evSign = if (state.exposureEv > 0.05f) "+" else ""
                        Text(
                            text = "EV ${evSign}${String.format(Locale.US, "%.1f", state.exposureEv)}",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (showExposureControls) BezelInnerObsidian else Color.White,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                        )
                    }
                }

                // Countdown Overlay
                if (state.countdownRemaining > 0) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.42f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${state.countdownRemaining}",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 68.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }

                // Shutter Flash Animation Layer
                if (flashAnim.value > 0.01f) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.White.copy(alpha = flashAnim.value))
                    )
                }
            }

            // Status / Feedback Toast Banner
            androidx.compose.animation.AnimatedVisibility(
                visible = state.statusBanner != null,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 48.dp)
            ) {
                Surface(
                    color = DarkSurface.copy(alpha = 0.94f),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, ProEduSky.copy(alpha = 0.55f))
                ) {
                    Text(
                        text = state.statusBanner.orEmpty(),
                        fontSize = 11.sp,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                    )
                }
            }
        }

        // Optional Exposure Slider Drawer
        AnimatedVisibility(visible = showExposureControls) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DarkSurface)
                    .padding(horizontal = 16.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "EV",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 11.sp,
                    color = ProEduSky
                )
                Slider(
                    value = state.exposureEv,
                    onValueChange = onChangeExposure,
                    valueRange = -2.0f..2.0f,
                    colors = SliderDefaults.colors(
                        thumbColor = ProEduSky,
                        activeTrackColor = ProEduSky
                    ),
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = String.format(Locale.US, "%.1f", state.exposureEv),
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 11.sp,
                    color = Color.White
                )
            }
        }

        // Scene Strip (in Simulation Mode) + Filter Strip
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(DarkSurface)
                .padding(top = 6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (state.captureMode == CameraCaptureMode.SIMULATION) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(SimulatedScene.entries, key = { it.id }) { scene ->
                        val selected = state.simulatedScene == scene
                        Surface(
                            color = if (selected) ProEduSky.copy(alpha = 0.22f) else BezelOuterDark,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(
                                1.dp,
                                if (selected) ProEduSky else Color.Transparent
                            ),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 32.dp)
                                .clickable { onSelectScene(scene) }
                                .testTag("camera_scene_${scene.id}")
                        ) {
                            Text(
                                text = scene.label,
                                fontSize = 11.sp,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (selected) ProEduSky else Color.White.copy(alpha = 0.85f),
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            LazyRow(
                contentPadding = PaddingValues(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(CameraFilter.entries, key = { it.id }) { filter ->
                    val selected = state.filter == filter
                    Surface(
                        color = if (selected) Color.White else BezelOuterDark,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 30.dp)
                            .clickable { onSelectFilter(filter) }
                            .testTag("camera_filter_${filter.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = if (selected) BezelInnerObsidian else ProEduCyan,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = filter.label,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = if (selected) BezelInnerObsidian else Color.White
                            )
                        }
                    }
                }
            }

            // Bottom Capture Dock: Gallery Thumbnail | Shutter Button | Lens Switch
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Gallery Thumbnail Button
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(BezelOuterDark)
                        .border(1.5.dp, Color.White.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                        .clickable(onClick = onOpenGallery)
                        .testTag("camera_gallery_button"),
                    contentAlignment = Alignment.Center
                ) {
                    val latest = state.latestPhoto
                    if (latest != null) {
                        AsyncImage(
                            model = File(latest.filePath),
                            contentDescription = stringResource(R.string.camera_gallery_desc),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(3.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(BezelInnerObsidian.copy(alpha = 0.85f))
                                .padding(horizontal = 4.dp, vertical = 1.dp)
                        ) {
                            Text(
                                text = "${state.photos.size}",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 9.sp,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.PhotoLibrary,
                            contentDescription = stringResource(R.string.camera_gallery_desc),
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                // Dual-Ring Shutter Button
                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .clip(CircleShape)
                        .border(3.5.dp, Color.White, CircleShape)
                        .padding(6.dp)
                        .clip(CircleShape)
                        .background(
                            if (state.countdownRemaining > 0) AppIconRed else Color.White
                        )
                        .clickable(onClick = onCaptureClick)
                        .testTag("camera_shutter_button"),
                    contentAlignment = Alignment.Center
                ) {
                    if (state.countdownRemaining > 0) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Cancel countdown",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.CameraAlt,
                            contentDescription = stringResource(R.string.camera_shutter_desc),
                            tint = BezelInnerObsidian,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                // Flip Lens Button + Optics Label
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    IconButton(
                        onClick = onFlipLens,
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(BezelOuterDark)
                            .testTag("camera_flip_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Cameraswitch,
                            contentDescription = stringResource(R.string.camera_flip_desc),
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Text(
                        text = if (state.lens == CameraLens.REAR) "REAR" else "FRONT",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 9.sp,
                        color = Color.White.copy(alpha = 0.72f)
                    )
                }
            }
        }
    }
}

@Composable
private fun ModePillTab(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Box(
        modifier = Modifier
            .defaultMinSize(minHeight = 34.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) ProEduSky else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (selected) BezelInnerObsidian else Color.White.copy(alpha = 0.85f)
        )
    }
}

@Composable
private fun CameraXLivePreview(
    lens: CameraLens,
    zoomLevel: Float,
    flashMode: CameraFlashMode,
    onImageCaptureReady: (ImageCapture?) -> Unit,
    onHardwareUnavailable: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val previewView = remember {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
            if (com.example.simulator.browser.WebViewRecoveryPolicy.isEmulatorEnvironment()) {
                implementationMode = PreviewView.ImplementationMode.COMPATIBLE
            }
        }
    }
    var boundCamera by remember { mutableStateOf<Camera?>(null) }
    var activeImageCapture by remember { mutableStateOf<ImageCapture?>(null) }

    val mappedFlashMode = when (flashMode) {
        CameraFlashMode.OFF -> ImageCapture.FLASH_MODE_OFF
        CameraFlashMode.AUTO -> ImageCapture.FLASH_MODE_AUTO
        CameraFlashMode.ON -> ImageCapture.FLASH_MODE_ON
    }

    LaunchedEffect(lens) {
        val providerFuture = ProcessCameraProvider.getInstance(context)
        providerFuture.addListener(
            {
                runCatching {
                    val provider = providerFuture.get()
                    val selector = if (lens == CameraLens.FRONT) {
                        CameraSelector.DEFAULT_FRONT_CAMERA
                    } else {
                        CameraSelector.DEFAULT_BACK_CAMERA
                    }
                    if (!provider.hasCamera(selector)) {
                        onHardwareUnavailable()
                        return@addListener
                    }

                    val preview = Preview.Builder().build().also {
                        it.setSurfaceProvider(previewView.surfaceProvider)
                    }
                    val imageCapture = ImageCapture.Builder()
                        .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                        .setFlashMode(mappedFlashMode)
                        .build()

                    provider.unbindAll()
                    val camera = provider.bindToLifecycle(
                        lifecycleOwner,
                        selector,
                        preview,
                        imageCapture
                    )
                    boundCamera = camera
                    activeImageCapture = imageCapture
                    onImageCaptureReady(imageCapture)
                }.onFailure {
                    activeImageCapture = null
                    onImageCaptureReady(null)
                    onHardwareUnavailable()
                }
            },
            ContextCompat.getMainExecutor(context)
        )
    }

    LaunchedEffect(mappedFlashMode, activeImageCapture) {
        activeImageCapture?.flashMode = mappedFlashMode
    }

    LaunchedEffect(zoomLevel, boundCamera) {
        runCatching {
            val camera = boundCamera ?: return@runCatching
            val minZoom = camera.cameraInfo.zoomState.value?.minZoomRatio ?: 1f
            val maxZoom = camera.cameraInfo.zoomState.value?.maxZoomRatio ?: 4f
            camera.cameraControl.setZoomRatio(zoomLevel.coerceIn(minZoom, maxZoom))
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            runCatching {
                ProcessCameraProvider.getInstance(context).get().unbindAll()
            }
            onImageCaptureReady(null)
        }
    }

    AndroidView(
        factory = { previewView },
        modifier = modifier
    )
}

@Composable
private fun SimulatedViewfinderCanvas(
    scene: SimulatedScene,
    lens: CameraLens,
    filter: CameraFilter,
    zoomLevel: Float,
    exposureEv: Float,
    flashEnabled: Boolean,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "sim_viewfinder_motion")
    val pulse by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sim_pulse"
    )

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = zoomLevel.coerceIn(0.5f, 3.0f)
                scaleY = zoomLevel.coerceIn(0.5f, 3.0f)
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            when (scene) {
                SimulatedScene.SUNSET_HORIZON -> {
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF181844),
                                Color(0xFFA83E6C),
                                Color(0xFFF98648),
                                Color(0xFFFCCE72)
                            )
                        )
                    )
                    val sunCenter = Offset(w * 0.52f, h * (0.55f + pulse * 0.015f))
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFFFDF4C8), Color(0x00FFA050)),
                            center = sunCenter,
                            radius = w * 0.34f
                        ),
                        radius = w * 0.34f,
                        center = sunCenter
                    )
                    val ridge = Path().apply {
                        moveTo(0f, h * 0.68f)
                        lineTo(w * 0.25f, h * 0.61f)
                        lineTo(w * 0.56f, h * 0.66f)
                        lineTo(w * 0.84f, h * 0.59f)
                        lineTo(w, h * 0.65f)
                        lineTo(w, h * 0.72f)
                        lineTo(0f, h * 0.72f)
                        close()
                    }
                    drawPath(ridge, Color(0xFF221630))
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0xFF582A4A), Color(0xFF161224)),
                            startY = h * 0.71f,
                            endY = h
                        ),
                        topLeft = Offset(0f, h * 0.71f),
                        size = Size(w, h * 0.29f)
                    )
                }

                SimulatedScene.NEON_SKYLINE -> {
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0xFF070A1A), Color(0xFF131A3A), Color(0xFF2D164A))
                        )
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(ProEduCyan.copy(alpha = 0.45f + pulse * 0.15f), Color.Transparent),
                            center = Offset(w * 0.34f, h * 0.54f),
                            radius = w * 0.45f
                        ),
                        radius = w * 0.45f,
                        center = Offset(w * 0.34f, h * 0.54f)
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(AppIconRed.copy(alpha = 0.42f), Color.Transparent),
                            center = Offset(w * 0.74f, h * 0.46f),
                            radius = w * 0.4f
                        ),
                        radius = w * 0.4f,
                        center = Offset(w * 0.74f, h * 0.46f)
                    )
                    val heights = listOf(0.45f, 0.62f, 0.50f, 0.70f, 0.55f, 0.43f)
                    val colW = w / heights.size
                    heights.forEachIndexed { idx, hf ->
                        val top = h * (1f - hf)
                        drawRect(
                            color = BezelInnerObsidian,
                            topLeft = Offset(idx * colW + 2f, top),
                            size = Size(colW - 4f, h - top)
                        )
                        drawRect(
                            color = if (idx % 2 == 0) ProEduSky.copy(alpha = 0.45f) else AppIconAmber.copy(alpha = 0.45f),
                            topLeft = Offset(idx * colW + 8f, top + 14f),
                            size = Size(colW - 16f, 6f)
                        )
                    }
                }

                SimulatedScene.BOTANICAL_STUDIO -> {
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(Color(0xFF0A2620), Color(0xFF124836), Color(0xFF091C18))
                        )
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(AppIconEmerald.copy(alpha = 0.4f), Color.Transparent),
                            center = Offset(w * 0.35f, h * 0.32f),
                            radius = w * 0.5f
                        ),
                        radius = w * 0.5f,
                        center = Offset(w * 0.35f, h * 0.32f)
                    )
                    for (i in 0 until 6) {
                        val angle = -0.7f + i * 0.28f + (pulse - 0.5f) * 0.04f
                        val tip = Offset(
                            w * 0.5f + sin(angle) * h * 0.54f,
                            h * 0.85f - cos(angle) * h * 0.54f
                        )
                        drawLine(
                            color = if (i % 2 == 0) AppIconEmerald else Color(0xFF106646),
                            start = Offset(w * 0.5f, h * 0.88f),
                            end = tip,
                            strokeWidth = 24f
                        )
                    }
                }

                SimulatedScene.ALPINE_DAWN -> {
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0xFF0F2044), Color(0xFF3880BC), Color(0xFFE0F2FE))
                        )
                    )
                    val peak = Path().apply {
                        moveTo(0f, h * 0.68f)
                        lineTo(w * 0.32f, h * 0.38f)
                        lineTo(w * 0.64f, h * 0.58f)
                        lineTo(w * 0.90f, h * 0.42f)
                        lineTo(w, h * 0.54f)
                        lineTo(w, h)
                        lineTo(0f, h)
                        close()
                    }
                    drawPath(peak, Color(0xFF476992))
                    val foreground = Path().apply {
                        moveTo(0f, h * 0.74f)
                        lineTo(w * 0.48f, h * 0.57f)
                        lineTo(w, h * 0.76f)
                        lineTo(w, h)
                        lineTo(0f, h)
                        close()
                    }
                    drawPath(foreground, Color(0xFF162942))
                }

                SimulatedScene.STARFIELD -> {
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(Color(0xFF050816), Color(0xFF101434), Color(0xFF080C1E))
                        )
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                AppIconViolet.copy(alpha = 0.45f + pulse * 0.1f),
                                AppIconIndigo.copy(alpha = 0.2f),
                                Color.Transparent
                            ),
                            center = Offset(w * 0.55f, h * 0.44f),
                            radius = w * 0.55f
                        ),
                        radius = w * 0.55f,
                        center = Offset(w * 0.55f, h * 0.44f)
                    )
                    for (i in 0 until 36) {
                        val sx = ((i * 73) % 100) / 100f * w
                        val sy = ((i * 41) % 100) / 100f * h
                        drawCircle(
                            color = Color.White.copy(alpha = 0.55f + ((i % 4) * 0.1f)),
                            radius = if (i % 5 == 0) 3.2f else 1.8f,
                            center = Offset(sx, sy)
                        )
                    }
                }
            }

            if (lens == CameraLens.FRONT) {
                drawCircle(
                    color = Color(0x99141A28),
                    radius = w * 0.13f,
                    center = Offset(w * 0.5f, h * 0.42f)
                )
                val shoulders = Path().apply {
                    moveTo(w * 0.24f, h)
                    quadraticTo(w * 0.5f, h * 0.57f, w * 0.76f, h)
                    close()
                }
                drawPath(shoulders, Color(0x99141A28))
            }

            if (flashEnabled) {
                drawRect(Color.White.copy(alpha = 0.14f))
            }
        }

        // Apply live preview color grading tint overlay matching ColorFilter behavior on Canvas
        val evTint = when {
            exposureEv > 0.1f -> Color.White.copy(alpha = (exposureEv / 2f) * 0.25f)
            exposureEv < -0.1f -> Color.Black.copy(alpha = (-exposureEv / 2f) * 0.35f)
            else -> Color.Transparent
        }
        val filterTint = when (filter) {
            CameraFilter.NATURAL -> Color.Transparent
            CameraFilter.VIVID -> ProEduCyan.copy(alpha = 0.08f)
            CameraFilter.MONO -> Color(0x661E293B)
            CameraFilter.WARM -> AppIconAmber.copy(alpha = 0.14f)
            CameraFilter.CYBER -> AppIconViolet.copy(alpha = 0.16f)
        }
        if (filterTint != Color.Transparent) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(filterTint)
            )
        }
        if (evTint != Color.Transparent) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(evTint)
            )
        }
    }
}

@Composable
private fun RuleOfThirdsGrid(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val lineColor = Color.White.copy(alpha = 0.24f)
        val stroke = 1.dp.toPx()
        val w = size.width
        val h = size.height
        drawLine(lineColor, Offset(w / 3f, 0f), Offset(w / 3f, h), stroke)
        drawLine(lineColor, Offset(2f * w / 3f, 0f), Offset(2f * w / 3f, h), stroke)
        drawLine(lineColor, Offset(0f, h / 3f), Offset(w, h / 3f), stroke)
        drawLine(lineColor, Offset(0f, 2f * h / 3f), Offset(w, 2f * h / 3f), stroke)
    }
}

@Composable
private fun FocusReticleOverlay(
    point: Offset,
    onFadeComplete: () -> Unit
) {
    val scale = remember(point) { Animatable(1.35f) }
    LaunchedEffect(point) {
        scale.animateTo(1.0f, animationSpec = tween(220))
        kotlinx.coroutines.delay(900)
        onFadeComplete()
    }
    Canvas(modifier = Modifier.fillMaxSize()) {
        val boxRadius = 26.dp.toPx() * scale.value
        drawCircle(
            color = StatusWarningAmber,
            radius = boxRadius,
            center = point,
            style = Stroke(width = 2.dp.toPx())
        )
    }
}
