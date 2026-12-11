package com.example.simulator.camera

import android.app.Application
import android.content.pm.PackageManager
import android.media.MediaActionSound
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import java.util.UUID

class CameraViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = CameraRepository(application.applicationContext)
    private val _uiState = MutableStateFlow(CameraUiState())
    val uiState: StateFlow<CameraUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null
    private var bannerJob: Job? = null
    private var shutterSound: MediaActionSound? = null

    init {
        refreshPermissionStatus()
        viewModelScope.launch {
            val savedPhotos = repository.loadPhotos()
            val (savedScene, savedFilter) = repository.loadPreferences()
            _uiState.update { current ->
                current.copy(
                    photos = savedPhotos,
                    simulatedScene = savedScene,
                    filter = savedFilter,
                    selectedPhotoId = savedPhotos.firstOrNull()?.id
                )
            }
        }
    }

    fun refreshPermissionStatus() {
        val granted = ContextCompat.checkSelfPermission(
            getApplication(),
            android.Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
        _uiState.update { it.copy(hasCameraPermission = granted) }
    }

    fun onPermissionResult(granted: Boolean) {
        _uiState.update { current ->
            current.copy(
                hasCameraPermission = granted,
                captureMode = if (granted && current.hasHardwareCamera) {
                    CameraCaptureMode.LIVE_CAMERA
                } else {
                    CameraCaptureMode.SIMULATION
                },
                statusBanner = if (granted) {
                    "Live camera access granted"
                } else {
                    "Camera permission declined — Virtual Studio Simulation active"
                }
            )
        }
        scheduleClearBanner()
    }

    fun onHardwareAvailabilityChanged(available: Boolean) {
        _uiState.update { current ->
            if (current.hasHardwareCamera == available) return@update current
            current.copy(
                hasHardwareCamera = available,
                captureMode = if (!available) CameraCaptureMode.SIMULATION else current.captureMode,
                statusBanner = if (!available) {
                    "No hardware camera detected — switched to Simulation Mode"
                } else {
                    current.statusBanner
                }
            )
        }
        if (!available) scheduleClearBanner()
    }

    fun setCaptureMode(mode: CameraCaptureMode) {
        if (mode == CameraCaptureMode.LIVE_CAMERA && !_uiState.value.hasHardwareCamera) {
            showBanner("Camera hardware unavailable on this device — Simulation Mode active")
            return
        }
        _uiState.update { it.copy(captureMode = mode) }
    }

    fun toggleLens() {
        _uiState.update { current ->
            val nextLens = if (current.lens == CameraLens.REAR) CameraLens.FRONT else CameraLens.REAR
            current.copy(lens = nextLens, zoomLevel = 1.0f)
        }
    }

    fun selectFilter(filter: CameraFilter) {
        _uiState.update { it.copy(filter = filter) }
        persistPreferences()
    }

    fun selectSimulatedScene(scene: SimulatedScene) {
        _uiState.update { it.copy(simulatedScene = scene) }
        persistPreferences()
    }

    fun cycleAspectRatio() {
        _uiState.update { it.copy(aspectRatio = it.aspectRatio.next()) }
    }

    fun cycleTimer() {
        _uiState.update { it.copy(timer = it.timer.next()) }
    }

    fun cycleFlashMode() {
        _uiState.update { it.copy(flashMode = it.flashMode.next()) }
    }

    fun setZoom(zoom: Float) {
        _uiState.update { it.copy(zoomLevel = zoom.coerceIn(0.5f, 3.0f)) }
    }

    fun setExposureEv(ev: Float) {
        _uiState.update { it.copy(exposureEv = ev.coerceIn(-2.0f, 2.0f)) }
    }

    fun toggleGridLines() {
        _uiState.update { it.copy(showGridLines = !it.showGridLines) }
    }

    fun toggleShutterSound() {
        _uiState.update { it.copy(shutterSoundEnabled = !it.shutterSoundEnabled) }
    }

    fun openViewfinder() {
        _uiState.update {
            it.copy(
                route = CameraRoute.VIEWFINDER,
                showDeleteConfirm = false,
                showPhotoInfoSheet = false
            )
        }
    }

    fun openGalleryGrid() {
        _uiState.update {
            it.copy(
                route = CameraRoute.GALLERY_GRID,
                showDeleteConfirm = false,
                showPhotoInfoSheet = false
            )
        }
    }

    fun openPhotoDetail(photoId: String) {
        _uiState.update {
            it.copy(
                route = CameraRoute.PHOTO_DETAIL,
                selectedPhotoId = photoId,
                showDeleteConfirm = false,
                showPhotoInfoSheet = false
            )
        }
    }

    fun toggleFavoritesFilter() {
        _uiState.update { it.copy(showFavoritesOnly = !it.showFavoritesOnly) }
    }

    fun toggleFavoritePhoto(photoId: String) {
        viewModelScope.launch {
            val updated = _uiState.value.photos.map { entry ->
                if (entry.id == photoId) entry.copy(isFavorite = !entry.isFavorite) else entry
            }
            _uiState.update { it.copy(photos = updated) }
            repository.savePhotos(updated)
        }
    }

    fun setDeleteConfirmVisible(visible: Boolean) {
        _uiState.update { it.copy(showDeleteConfirm = visible) }
    }

    fun setPhotoInfoSheetVisible(visible: Boolean) {
        _uiState.update { it.copy(showPhotoInfoSheet = visible) }
    }

    fun deleteSelectedPhoto() {
        val target = _uiState.value.selectedPhoto ?: return
        viewModelScope.launch {
            repository.deletePhotoFile(target.filePath)
            val remaining = _uiState.value.photos.filterNot { it.id == target.id }
            repository.savePhotos(remaining)
            _uiState.update { current ->
                current.copy(
                    photos = remaining,
                    selectedPhotoId = remaining.firstOrNull()?.id,
                    showDeleteConfirm = false,
                    showPhotoInfoSheet = false,
                    route = if (remaining.isEmpty()) CameraRoute.GALLERY_GRID else CameraRoute.GALLERY_GRID,
                    statusBanner = "Photo deleted"
                )
            }
            scheduleClearBanner()
        }
    }

    fun requestCapture(onExecuteLiveCapture: ((File, (Boolean, String?) -> Unit) -> Unit)? = null) {
        val current = _uiState.value
        if (current.isCapturing) return

        val waitSeconds = current.timer.seconds
        timerJob?.cancel()

        if (waitSeconds > 0) {
            timerJob = viewModelScope.launch {
                _uiState.update { it.copy(isCapturing = true, countdownRemaining = waitSeconds) }
                for (sec in waitSeconds downTo 1) {
                    _uiState.update { it.copy(countdownRemaining = sec) }
                    delay(1000L)
                }
                _uiState.update { it.copy(countdownRemaining = 0) }
                executeCaptureNow(onExecuteLiveCapture)
            }
        } else {
            executeCaptureNow(onExecuteLiveCapture)
        }
    }

    fun cancelCountdown() {
        timerJob?.cancel()
        _uiState.update { it.copy(isCapturing = false, countdownRemaining = 0) }
    }

    private fun executeCaptureNow(
        onExecuteLiveCapture: ((File, (Boolean, String?) -> Unit) -> Unit)?
    ) {
        val state = _uiState.value
        val photoId = UUID.randomUUID().toString().take(8)
        val outputFile = repository.createPhotoOutputFile(photoId)
        val now = System.currentTimeMillis()

        triggerShutterEffects(state.shutterSoundEnabled)

        val useLive = state.captureMode == CameraCaptureMode.LIVE_CAMERA &&
            state.hasCameraPermission &&
            state.hasHardwareCamera &&
            onExecuteLiveCapture != null

        if (useLive) {
            _uiState.update { it.copy(isCapturing = true) }
            onExecuteLiveCapture?.invoke(outputFile) { success, errorMsg ->
                if (success && outputFile.exists() && outputFile.length() > 0L) {
                    val entry = CameraPhotoEntry(
                        id = photoId,
                        filePath = outputFile.absolutePath,
                        capturedAtMillis = now,
                        timestampLabel = CameraFormatters.formatTimestamp(now),
                        sourceLabel = "Live Camera",
                        isSimulated = false,
                        lensLabel = state.lens.label,
                        filter = state.filter,
                        zoomLevel = state.zoomLevel,
                        aspectRatioLabel = state.aspectRatio.label,
                        widthPx = state.aspectRatio.widthPx,
                        heightPx = state.aspectRatio.heightPx,
                        fileSizeBytes = outputFile.length(),
                        isFavorite = false
                    )
                    saveCapturedEntry(entry, "Saved live photo to Gallery")
                } else {
                    _uiState.update {
                        it.copy(
                            isCapturing = false,
                            statusBanner = errorMsg ?: "Capture failed — try Simulation Mode"
                        )
                    }
                    scheduleClearBanner()
                }
            }
        } else {
            viewModelScope.launch {
                _uiState.update { it.copy(isCapturing = true) }
                val result = runCatching {
                    repository.renderSimulatedCapture(
                        outputFile = outputFile,
                        scene = state.simulatedScene,
                        lens = state.lens,
                        filter = state.filter,
                        aspectRatio = state.aspectRatio,
                        zoomLevel = state.zoomLevel,
                        exposureEv = state.exposureEv,
                        flashEnabled = state.flashMode == CameraFlashMode.ON,
                        seed = now
                    )
                }
                result.onSuccess { (sizeBytes, widthPx, heightPx) ->
                    val entry = CameraPhotoEntry(
                        id = photoId,
                        filePath = outputFile.absolutePath,
                        capturedAtMillis = now,
                        timestampLabel = CameraFormatters.formatTimestamp(now),
                        sourceLabel = "Sim: ${state.simulatedScene.label}",
                        isSimulated = true,
                        lensLabel = state.lens.label,
                        filter = state.filter,
                        zoomLevel = state.zoomLevel,
                        aspectRatioLabel = state.aspectRatio.label,
                        widthPx = widthPx,
                        heightPx = heightPx,
                        fileSizeBytes = sizeBytes,
                        isFavorite = false
                    )
                    saveCapturedEntry(entry, "Captured ${state.simulatedScene.label} photo")
                }.onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isCapturing = false,
                            statusBanner = "Simulated capture failed: ${err.message ?: "unknown"}"
                        )
                    }
                    scheduleClearBanner()
                }
            }
        }
    }

    private fun saveCapturedEntry(entry: CameraPhotoEntry, bannerText: String) {
        viewModelScope.launch {
            val updated = listOf(entry) + _uiState.value.photos
            repository.savePhotos(updated)
            _uiState.update {
                it.copy(
                    photos = updated,
                    selectedPhotoId = entry.id,
                    isCapturing = false,
                    statusBanner = bannerText
                )
            }
            scheduleClearBanner()
        }
    }

    private fun triggerShutterEffects(playSound: Boolean) {
        _uiState.update { it.copy(shutterFlashTrigger = System.currentTimeMillis()) }
        if (playSound) {
            runCatching {
                val sound = shutterSound ?: MediaActionSound().also {
                    it.load(MediaActionSound.SHUTTER_CLICK)
                    shutterSound = it
                }
                sound.play(MediaActionSound.SHUTTER_CLICK)
            }
        }
    }

    private fun persistPreferences() {
        val state = _uiState.value
        viewModelScope.launch {
            repository.savePreferences(state.simulatedScene, state.filter)
        }
    }

    private fun showBanner(message: String) {
        _uiState.update { it.copy(statusBanner = message) }
        scheduleClearBanner()
    }

    private fun scheduleClearBanner() {
        bannerJob?.cancel()
        bannerJob = viewModelScope.launch {
            delay(2800L)
            _uiState.update { it.copy(statusBanner = null) }
        }
    }

    /**
     * Handles virtual Back button press inside Camera app.
     * Returns true if consumed internally, false if shell should exit Camera.
     */
    fun handleCameraBack(): Boolean {
        val state = _uiState.value
        return when {
            state.showDeleteConfirm -> {
                _uiState.update { it.copy(showDeleteConfirm = false) }
                true
            }
            state.showPhotoInfoSheet -> {
                _uiState.update { it.copy(showPhotoInfoSheet = false) }
                true
            }
            state.countdownRemaining > 0 -> {
                cancelCountdown()
                true
            }
            state.route == CameraRoute.PHOTO_DETAIL -> {
                _uiState.update { it.copy(route = CameraRoute.GALLERY_GRID) }
                true
            }
            state.route == CameraRoute.GALLERY_GRID -> {
                _uiState.update { it.copy(route = CameraRoute.VIEWFINDER) }
                true
            }
            else -> false
        }
    }

    /**
     * Handles virtual Back button press inside standalone Gallery app.
     */
    fun handleGalleryBack(): Boolean {
        val state = _uiState.value
        return when {
            state.showDeleteConfirm -> {
                _uiState.update { it.copy(showDeleteConfirm = false) }
                true
            }
            state.showPhotoInfoSheet -> {
                _uiState.update { it.copy(showPhotoInfoSheet = false) }
                true
            }
            state.route == CameraRoute.PHOTO_DETAIL -> {
                _uiState.update { it.copy(route = CameraRoute.GALLERY_GRID) }
                true
            }
            else -> false
        }
    }

    override fun onCleared() {
        super.onCleared()
        runCatching { shutterSound?.release() }
    }
}
