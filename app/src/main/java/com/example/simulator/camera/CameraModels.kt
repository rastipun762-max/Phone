package com.example.simulator.camera

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

enum class CameraCaptureMode(val label: String) {
    LIVE_CAMERA("Live Cam"),
    SIMULATION("Virtual Studio")
}

enum class CameraLens(val label: String, val focalLength: String) {
    REAR("Rear 50MP", "24mm f/1.8"),
    FRONT("Front 16MP", "26mm f/2.2")
}

enum class CameraFilter(val id: String, val label: String) {
    NATURAL("natural", "Natural"),
    VIVID("vivid", "Vivid"),
    MONO("mono", "Mono"),
    WARM("warm", "Warm"),
    CYBER("cyber", "Cyber");

    companion object {
        fun fromId(id: String?): CameraFilter =
            entries.firstOrNull { it.id == id } ?: NATURAL
    }
}

enum class SimulatedScene(val id: String, val label: String, val subtitle: String) {
    SUNSET_HORIZON("sunset", "Sunset", "Golden Horizon"),
    NEON_SKYLINE("neon", "Neon City", "Night Skyline"),
    BOTANICAL_STUDIO("botanical", "Botanical", "Studio Leaf"),
    ALPINE_DAWN("alpine", "Alpine", "Mountain Dawn"),
    STARFIELD("starfield", "Cosmos", "Deep Night Sky");

    companion object {
        fun fromId(id: String?): SimulatedScene =
            entries.firstOrNull { it.id == id } ?: SUNSET_HORIZON
    }
}

enum class CameraAspectRatio(
    val id: String,
    val label: String,
    val widthPx: Int,
    val heightPx: Int,
    val previewRatio: Float
) {
    RATIO_4_3("4:3", "4:3", 1080, 1440, 3f / 4f),
    RATIO_16_9("16:9", "16:9", 1080, 1920, 9f / 16f),
    RATIO_1_1("1:1", "1:1", 1080, 1080, 1f);

    fun next(): CameraAspectRatio {
        val list = entries
        return list[(ordinal + 1) % list.size]
    }
}

enum class CameraTimer(val seconds: Int, val label: String) {
    OFF(0, "Off"),
    SEC_3(3, "3s"),
    SEC_5(5, "5s");

    fun next(): CameraTimer {
        val list = entries
        return list[(ordinal + 1) % list.size]
    }
}

enum class CameraFlashMode(val label: String) {
    OFF("Off"),
    AUTO("Auto"),
    ON("On");

    fun next(): CameraFlashMode {
        val list = entries
        return list[(ordinal + 1) % list.size]
    }
}

enum class CameraRoute {
    VIEWFINDER,
    GALLERY_GRID,
    PHOTO_DETAIL
}

data class CameraPhotoEntry(
    val id: String,
    val filePath: String,
    val capturedAtMillis: Long,
    val timestampLabel: String,
    val sourceLabel: String,
    val isSimulated: Boolean,
    val lensLabel: String,
    val filter: CameraFilter,
    val zoomLevel: Float,
    val aspectRatioLabel: String,
    val widthPx: Int,
    val heightPx: Int,
    val fileSizeBytes: Long,
    val isFavorite: Boolean = false
)

data class CameraUiState(
    val captureMode: CameraCaptureMode = CameraCaptureMode.SIMULATION,
    val hasCameraPermission: Boolean = false,
    val hasHardwareCamera: Boolean = true,
    val lens: CameraLens = CameraLens.REAR,
    val filter: CameraFilter = CameraFilter.NATURAL,
    val simulatedScene: SimulatedScene = SimulatedScene.SUNSET_HORIZON,
    val aspectRatio: CameraAspectRatio = CameraAspectRatio.RATIO_4_3,
    val timer: CameraTimer = CameraTimer.OFF,
    val flashMode: CameraFlashMode = CameraFlashMode.OFF,
    val zoomLevel: Float = 1.0f,
    val exposureEv: Float = 0.0f,
    val showGridLines: Boolean = true,
    val countdownRemaining: Int = 0,
    val isCapturing: Boolean = false,
    val shutterFlashTrigger: Long = 0L,
    val shutterSoundEnabled: Boolean = true,
    val route: CameraRoute = CameraRoute.VIEWFINDER,
    val photos: List<CameraPhotoEntry> = emptyList(),
    val selectedPhotoId: String? = null,
    val showFavoritesOnly: Boolean = false,
    val showDeleteConfirm: Boolean = false,
    val showPhotoInfoSheet: Boolean = false,
    val statusBanner: String? = null
) {
    val visiblePhotos: List<CameraPhotoEntry>
        get() = if (showFavoritesOnly) photos.filter { it.isFavorite } else photos

    val selectedPhoto: CameraPhotoEntry?
        get() = photos.firstOrNull { it.id == selectedPhotoId }

    val latestPhoto: CameraPhotoEntry?
        get() = photos.firstOrNull()
}

object CameraFormatters {
    val zoomStops = listOf(0.5f, 1.0f, 2.0f, 3.0f)

    fun formatZoom(zoom: Float): String {
        val rounded = (zoom * 10f).roundToInt() / 10f
        return if (rounded == rounded.toInt().toFloat()) {
            "${rounded.toInt()}x"
        } else {
            "${rounded}x"
        }
    }

    fun formatTimestamp(millis: Long): String {
        val formatter = SimpleDateFormat("MMM d, yyyy • h:mm a", Locale.US)
        return formatter.format(Date(millis))
    }

    fun formatFileSize(bytes: Long): String {
        if (bytes <= 0L) return "0 KB"
        val kb = bytes / 1024.0
        return if (kb >= 1024.0) {
            String.format(Locale.US, "%.1f MB", kb / 1024.0)
        } else {
            String.format(Locale.US, "%.0f KB", kb)
        }
    }

    /**
     * Returns a 4x5 RGBA color matrix (20 floats) combining the chosen [filter] and [exposureEv].
     */
    fun buildColorMatrixValues(filter: CameraFilter, exposureEv: Float = 0f): FloatArray {
        val base = when (filter) {
            CameraFilter.NATURAL -> floatArrayOf(
                1f, 0f, 0f, 0f, 0f,
                0f, 1f, 0f, 0f, 0f,
                0f, 0f, 1f, 0f, 0f,
                0f, 0f, 0f, 1f, 0f
            )
            CameraFilter.VIVID -> floatArrayOf(
                1.22f, -0.10f, -0.05f, 0f, 6f,
                -0.06f, 1.18f, -0.06f, 0f, 4f,
                -0.05f, -0.10f, 1.24f, 0f, 6f,
                0f, 0f, 0f, 1f, 0f
            )
            CameraFilter.MONO -> floatArrayOf(
                0.33f, 0.59f, 0.11f, 0f, 0f,
                0.33f, 0.59f, 0.11f, 0f, 0f,
                0.33f, 0.59f, 0.11f, 0f, 0f,
                0f, 0f, 0f, 1f, 0f
            )
            CameraFilter.WARM -> floatArrayOf(
                1.14f, 0.04f, 0f, 0f, 12f,
                0.02f, 1.03f, 0f, 0f, 4f,
                0f, 0f, 0.86f, 0f, -8f,
                0f, 0f, 0f, 1f, 0f
            )
            CameraFilter.CYBER -> floatArrayOf(
                0.92f, 0f, 0.18f, 0f, -6f,
                0f, 1.10f, 0.14f, 0f, 4f,
                0.15f, 0.08f, 1.26f, 0f, 16f,
                0f, 0f, 0f, 1f, 0f
            )
        }
        val evOffset = (exposureEv.coerceIn(-2f, 2f) * 26f)
        if (evOffset != 0f) {
            base[4] += evOffset
            base[9] += evOffset
            base[14] += evOffset
        }
        return base
    }
}
