package com.example.simulator.roblox

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material.icons.rounded.ZoomOut
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AppIconAmber
import com.example.ui.theme.AppIconBlue
import com.example.ui.theme.AppIconEmerald
import com.example.ui.theme.AppIconIndigo
import com.example.ui.theme.AppIconOrange
import com.example.ui.theme.AppIconRed
import com.example.ui.theme.AppIconViolet
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ProEduCyan
import com.example.ui.theme.ProEduSky
import com.example.ui.theme.StatusOnlineGreen
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

data class Vec3(val x: Float, val y: Float, val z: Float) {
    operator fun plus(other: Vec3): Vec3 = Vec3(x + other.x, y + other.y, z + other.z)
    operator fun minus(other: Vec3): Vec3 = Vec3(x - other.x, y - other.y, z - other.z)
    fun dot(other: Vec3): Float = x * other.x + y * other.y + z * other.z
    fun cross(other: Vec3): Vec3 = Vec3(
        y * other.z - z * other.y,
        z * other.x - x * other.z,
        x * other.y - y * other.x
    )

    fun normalized(): Vec3 {
        val len = sqrt(x * x + y * y + z * z)
        return if (len > 1e-5f) Vec3(x / len, y / len, z / len) else Vec3(0f, 1f, 0f)
    }
}

data class ProjectedPoint(val x: Float, val y: Float, val depth: Float)

data class Camera3DState(
    val yawDeg: Float = Roblox3DCameraPreset.ISOMETRIC.yawDeg,
    val pitchDeg: Float = Roblox3DCameraPreset.ISOMETRIC.pitchDeg,
    val zoom: Float = Roblox3DCameraPreset.ISOMETRIC.zoom,
    val cameraDistance: Float = 11.5f
) {
    fun orbited(deltaYawDeg: Float, deltaPitchDeg: Float): Camera3DState = copy(
        yawDeg = Roblox3DEngine.normalizeYaw(yawDeg + deltaYawDeg),
        pitchDeg = Roblox3DEngine.clampPitch(pitchDeg + deltaPitchDeg)
    )

    fun zoomed(deltaZoom: Float): Camera3DState = copy(
        zoom = Roblox3DEngine.clampZoom(zoom + deltaZoom)
    )
}

data class VoxelBox3D(
    val cx: Float,
    val cy: Float,
    val cz: Float,
    val sx: Float,
    val sy: Float,
    val sz: Float,
    val baseColor: Color,
    val hasStuds: Boolean = true,
    val emissive: Boolean = false
)

private enum class BoxFace { TOP, BOTTOM, FRONT, BACK, RIGHT, LEFT }

private data class RenderQuad(
    val p0: ProjectedPoint,
    val p1: ProjectedPoint,
    val p2: ProjectedPoint,
    val p3: ProjectedPoint,
    val avgDepth: Float,
    val fillColor: Color,
    val strokeColor: Color,
    val studPoints: List<ProjectedPoint> = emptyList(),
    val studColor: Color = Color.White,
    val studRadius: Float = 2f
)

object Roblox3DEngine {
    const val MIN_PITCH_DEG = -8f
    const val MAX_PITCH_DEG = 74f
    const val MIN_ZOOM = 0.65f
    const val MAX_ZOOM = 1.85f

    fun clampPitch(pitchDeg: Float): Float = pitchDeg.coerceIn(MIN_PITCH_DEG, MAX_PITCH_DEG)

    fun clampZoom(zoom: Float): Float = zoom.coerceIn(MIN_ZOOM, MAX_ZOOM)

    fun normalizeYaw(yawDeg: Float): Float {
        var wrapped = yawDeg % 360f
        if (wrapped < 0f) wrapped += 360f
        return wrapped
    }

    fun rotateToCameraSpace(point: Vec3, yawDeg: Float, pitchDeg: Float): Vec3 {
        val yawRad = yawDeg * (PI.toFloat() / 180f)
        val pitchRad = pitchDeg * (PI.toFloat() / 180f)

        val cosY = cos(yawRad)
        val sinY = sin(yawRad)
        val x1 = point.x * cosY - point.z * sinY
        val z1 = point.x * sinY + point.z * cosY

        val cosP = cos(pitchRad)
        val sinP = sin(pitchRad)
        val y2 = point.y * cosP - z1 * sinP
        val z2 = point.y * sinP + z1 * cosP

        return Vec3(x1, y2, z2)
    }

    fun projectPoint(
        point: Vec3,
        yawDeg: Float,
        pitchDeg: Float,
        zoom: Float,
        viewportWidth: Float,
        viewportHeight: Float,
        cameraDistance: Float = 11.5f
    ): ProjectedPoint? {
        val cam = rotateToCameraSpace(point, yawDeg, pitchDeg)
        return projectCameraPoint(cam, zoom, viewportWidth, viewportHeight, cameraDistance)
    }

    internal fun projectCameraPoint(
        cam: Vec3,
        zoom: Float,
        viewportWidth: Float,
        viewportHeight: Float,
        cameraDistance: Float
    ): ProjectedPoint? {
        val depth = cameraDistance - cam.z
        if (depth <= 0.75f || viewportWidth <= 0f || viewportHeight <= 0f) return null
        val scaleBase = minOf(viewportWidth, viewportHeight) * 1.15f * zoom
        val sx = viewportWidth * 0.5f + (cam.x * scaleBase) / depth
        val sy = viewportHeight * 0.54f - (cam.y * scaleBase) / depth
        return ProjectedPoint(sx, sy, depth)
    }

    fun buildSceneVoxels(
        theme: Roblox3DSceneTheme,
        timeSec: Float,
        emoteProgress: Float
    ): List<VoxelBox3D> {
        val boxes = mutableListOf<VoxelBox3D>()
        val bob = sin(timeSec * 2.4f) * 0.14f
        val spinOffset = sin(timeSec * 1.8f) * 0.5f

        when (theme) {
            Roblox3DSceneTheme.OBBY_PARKOUR -> {
                boxes += VoxelBox3D(0f, -1.2f, 0f, 7.6f, 0.45f, 7.6f, Color(0xFF0F2547), hasStuds = true)
                boxes += VoxelBox3D(-2.1f, -0.45f, 1.5f, 2.0f, 0.55f, 2.0f, AppIconBlue)
                boxes += VoxelBox3D(-0.1f, 0.2f, 0.2f, 1.8f, 0.48f, 1.8f, ProEduCyan)
                boxes += VoxelBox3D(1.9f, 0.9f, -1.1f, 1.9f, 0.52f, 1.9f, AppIconEmerald)
                // Laser hazard bars
                boxes += VoxelBox3D(0.9f, 0.65f, 0.8f, 0.22f, 0.22f, 2.4f, AppIconRed, hasStuds = false, emissive = true)
                boxes += VoxelBox3D(-1.0f, 0.15f, -1.6f, 2.2f, 0.22f, 0.22f, AppIconRed, hasStuds = false, emissive = true)
                // Floating gold coin stud
                boxes += VoxelBox3D(1.9f, 1.8f + bob, -1.1f, 0.52f, 0.65f, 0.22f, AppIconAmber, hasStuds = false, emissive = true)
                // Checkpoint arch
                boxes += VoxelBox3D(2.5f, 1.9f, -1.7f, 0.28f, 1.6f, 0.28f, Color.White, hasStuds = false)
                boxes += VoxelBox3D(1.3f, 1.9f, -1.7f, 0.28f, 1.6f, 0.28f, Color.White, hasStuds = false)
                boxes += VoxelBox3D(1.9f, 2.75f, -1.7f, 1.55f, 0.28f, 0.34f, ProEduSky, emissive = true)
                addBlockyAvatar(boxes, x = -0.1f, baseY = 0.44f, z = 0.2f, timeSec = timeSec, emoteProgress = emoteProgress, shirt = AppIconBlue)
            }

            Roblox3DSceneTheme.NEON_TOWER -> {
                boxes += VoxelBox3D(0f, -1.55f, 0f, 6.4f, 0.45f, 6.4f, Color(0xFF191339), hasStuds = true)
                // Tier 1
                boxes += VoxelBox3D(-1.3f, -0.8f, 1.2f, 2.1f, 0.42f, 1.8f, AppIconViolet, emissive = true)
                // Tier 2 rotating/sliding look
                boxes += VoxelBox3D(1.1f + spinOffset * 0.45f, -0.05f, 0.5f, 2.1f, 0.4f, 1.6f, ProEduCyan, emissive = true)
                // Tier 3
                boxes += VoxelBox3D(0.8f, 0.75f, -1.3f, 2.0f, 0.4f, 1.7f, AppIconEmerald, emissive = true)
                // Tier 4
                boxes += VoxelBox3D(-1.0f, 1.5f, -0.7f, 1.9f, 0.42f, 1.9f, AppIconAmber, emissive = true)
                // Central core pillar
                boxes += VoxelBox3D(0f, 0.3f, 0f, 0.75f, 3.8f, 0.75f, Color(0xFF312E81), hasStuds = false)
                // Summit halo crown
                boxes += VoxelBox3D(-1.0f, 2.45f + bob, -0.7f, 0.7f, 0.38f, 0.7f, AppIconAmber, emissive = true)
                addBlockyAvatar(boxes, x = 0.8f, baseY = 0.95f, z = -1.3f, timeSec = timeSec, emoteProgress = emoteProgress, shirt = AppIconViolet)
            }

            Roblox3DSceneTheme.FACTORY_TYCOON -> {
                boxes += VoxelBox3D(0f, -1.2f, 0f, 7.6f, 0.42f, 7.6f, Color(0xFF1E293B), hasStuds = true)
                // Main conveyor track
                boxes += VoxelBox3D(0f, -0.75f, 0.7f, 5.4f, 0.38f, 1.35f, Color(0xFF334155), hasStuds = false)
                // Glowing bricks moving along conveyor
                val brickX = ((timeSec * 1.4f) % 4.0f) - 2.0f
                boxes += VoxelBox3D(brickX, -0.35f, 0.7f, 0.55f, 0.42f, 0.55f, ProEduCyan, emissive = true)
                boxes += VoxelBox3D((brickX + 2.0f) % 4.0f - 2.0f, -0.35f, 0.7f, 0.55f, 0.42f, 0.55f, AppIconAmber, emissive = true)
                // Dropper tower
                boxes += VoxelBox3D(-2.3f, 0.35f, 0.7f, 1.2f, 2.1f, 1.4f, AppIconIndigo)
                boxes += VoxelBox3D(-1.65f, 1.15f, 0.7f, 0.85f, 0.45f, 0.75f, ProEduSky)
                // Upgrader scanner gate
                boxes += VoxelBox3D(0.3f, 0.1f, 0.7f, 0.45f, 1.4f, 1.6f, AppIconEmerald, emissive = true)
                // Cash collector pad & reactor
                boxes += VoxelBox3D(2.4f, -0.45f, 0.7f, 1.2f, 0.85f, 1.5f, AppIconAmber)
                boxes += VoxelBox3D(-0.8f, 0.3f, -1.8f, 1.6f, 2.5f, 1.6f, AppIconViolet)
                boxes += VoxelBox3D(-0.8f, 1.75f + bob * 0.5f, -1.8f, 0.9f, 0.55f, 0.9f, ProEduCyan, emissive = true)
                addBlockyAvatar(boxes, x = 2.0f, baseY = -0.99f, z = -1.6f, timeSec = timeSec, emoteProgress = emoteProgress, shirt = AppIconIndigo)
            }

            Roblox3DSceneTheme.COLOR_ARENA -> {
                boxes += VoxelBox3D(0f, -1.25f, 0f, 7.6f, 0.36f, 7.6f, Color(0xFF0F172A), hasStuds = false)
                val gridColors = listOf(AppIconRed, ProEduSky, AppIconEmerald, AppIconAmber)
                var idx = 0
                for (gx in -1..1) {
                    for (gz in -1..1) {
                        val c = gridColors[idx % gridColors.size]
                        val dropY = if (idx == 4) 0.18f else -0.65f + (sin(timeSec * 1.5f + idx) * 0.08f)
                        boxes += VoxelBox3D(
                            cx = gx * 2.05f,
                            cy = dropY,
                            cz = gz * 2.05f,
                            sx = 1.78f,
                            sy = 0.46f,
                            sz = 1.78f,
                            baseColor = c,
                            emissive = (idx == 4)
                        )
                        idx++
                    }
                }
                // Floating target indicator beacon
                boxes += VoxelBox3D(0f, 2.25f + bob, 0f, 0.75f, 0.75f, 0.75f, AppIconAmber, emissive = true)
                addBlockyAvatar(boxes, x = 0f, baseY = 0.41f, z = 0f, timeSec = timeSec, emoteProgress = emoteProgress, shirt = AppIconEmerald)
            }

            Roblox3DSceneTheme.CITY_RP -> {
                boxes += VoxelBox3D(0f, -1.25f, 0f, 7.8f, 0.4f, 7.8f, Color(0xFF1E293B), hasStuds = true)
                // Road strip
                boxes += VoxelBox3D(0f, -0.98f, 1.3f, 7.6f, 0.14f, 1.5f, Color(0xFF0F172A), hasStuds = false)
                // Skyscrapers
                boxes += VoxelBox3D(-2.0f, 0.55f, -1.3f, 1.7f, 3.2f, 1.7f, AppIconBlue)
                boxes += VoxelBox3D(-2.0f, 2.3f, -1.3f, 1.1f, 0.35f, 1.1f, ProEduCyan, emissive = true)
                boxes += VoxelBox3D(0.4f, 0.15f, -1.5f, 1.8f, 2.4f, 1.6f, AppIconIndigo)
                boxes += VoxelBox3D(2.3f, -0.15f, -1.0f, 1.5f, 1.8f, 1.8f, AppIconEmerald)
                // Street vehicle voxel
                val carX = sin(timeSec * 0.9f) * 2.1f
                boxes += VoxelBox3D(carX, -0.62f, 1.3f, 1.45f, 0.48f, 0.85f, AppIconRed)
                boxes += VoxelBox3D(carX, -0.25f, 1.3f, 0.8f, 0.35f, 0.74f, Color.White, hasStuds = false)
                addBlockyAvatar(boxes, x = 0.4f, baseY = 1.35f, z = -1.5f, timeSec = timeSec, emoteProgress = emoteProgress, shirt = ProEduSky)
            }

            Roblox3DSceneTheme.SPEED_ORB -> {
                boxes += VoxelBox3D(0f, -1.35f, 0f, 7.6f, 0.36f, 7.6f, Color(0xFF091224), hasStuds = true)
                // Glowing neon speed runway
                boxes += VoxelBox3D(-1.8f, -0.8f, 1.8f, 2.2f, 0.38f, 1.6f, ProEduCyan, emissive = true)
                boxes += VoxelBox3D(0f, -0.35f, 0.3f, 2.2f, 0.38f, 1.6f, AppIconBlue, emissive = true)
                boxes += VoxelBox3D(1.8f, 0.15f, -1.2f, 2.2f, 0.38f, 1.6f, AppIconViolet, emissive = true)
                // Energy arches & collectable cyber orbs
                boxes += VoxelBox3D(0f, 0.75f, 0.3f, 0.25f, 1.8f, 0.25f, ProEduCyan, emissive = true)
                boxes += VoxelBox3D(1.8f, 1.3f + bob, -1.2f, 0.65f, 0.65f, 0.65f, AppIconAmber, emissive = true)
                boxes += VoxelBox3D(-1.8f, 0.4f - bob, 1.8f, 0.55f, 0.55f, 0.55f, ProEduCyan, emissive = true)
                addBlockyAvatar(boxes, x = 0f, baseY = -0.16f, z = 0.3f, timeSec = timeSec, emoteProgress = emoteProgress, shirt = AppIconOrange)
            }
        }
        return boxes
    }

    private fun addBlockyAvatar(
        boxes: MutableList<VoxelBox3D>,
        x: Float,
        baseY: Float,
        z: Float,
        timeSec: Float,
        emoteProgress: Float,
        shirt: Color
    ) {
        val jumpY = if (emoteProgress > 0f) sin(emoteProgress * PI.toFloat()) * 1.15f else 0f
        val y = baseY + jumpY
        val armWave = if (emoteProgress > 0f) sin(emoteProgress * PI.toFloat() * 4f) * 0.3f else sin(timeSec * 3.2f) * 0.08f

        // Legs
        boxes += VoxelBox3D(x - 0.18f, y + 0.32f, z, 0.28f, 0.64f, 0.32f, Color(0xFF1E293B), hasStuds = false)
        boxes += VoxelBox3D(x + 0.18f, y + 0.32f, z, 0.28f, 0.64f, 0.32f, Color(0xFF1E293B), hasStuds = false)
        // Torso
        boxes += VoxelBox3D(x, y + 1.02f, z, 0.68f, 0.76f, 0.38f, shirt, hasStuds = false)
        // Arms
        boxes += VoxelBox3D(x - 0.52f, y + 1.02f + armWave, z, 0.26f, 0.72f, 0.3f, Color(0xFFFDE047), hasStuds = false)
        boxes += VoxelBox3D(x + 0.52f, y + 1.02f - armWave, z, 0.26f, 0.72f, 0.3f, Color(0xFFFDE047), hasStuds = false)
        // Head
        boxes += VoxelBox3D(x, y + 1.66f, z, 0.52f, 0.52f, 0.52f, Color(0xFFFDE047), hasStuds = true)
    }

    fun renderScene(
        drawScope: DrawScope,
        boxes: List<VoxelBox3D>,
        camera: Camera3DState,
        lighting: Roblox3DLighting
    ) {
        val width = drawScope.size.width
        val height = drawScope.size.height
        if (width <= 0f || height <= 0f) return

        val lightDir = when (lighting) {
            Roblox3DLighting.NEON_NIGHT -> Vec3(0.42f, 0.78f, 0.46f).normalized()
            Roblox3DLighting.SUNSET -> Vec3(-0.62f, 0.55f, 0.56f).normalized()
            Roblox3DLighting.DAYLIGHT -> Vec3(0.35f, 0.90f, 0.28f).normalized()
        }
        val ambientFloor = when (lighting) {
            Roblox3DLighting.NEON_NIGHT -> 0.42f
            Roblox3DLighting.SUNSET -> 0.48f
            Roblox3DLighting.DAYLIGHT -> 0.56f
        }
        val tintColor = when (lighting) {
            Roblox3DLighting.NEON_NIGHT -> Color(0xFF0B1120)
            Roblox3DLighting.SUNSET -> Color(0xFFFF7A59)
            Roblox3DLighting.DAYLIGHT -> Color(0xFFFFFFFF)
        }

        val quads = ArrayList<RenderQuad>(boxes.size * 3)

        for (box in boxes) {
            val hx = box.sx * 0.5f
            val hy = box.sy * 0.5f
            val hz = box.sz * 0.5f
            val x0 = box.cx - hx
            val x1 = box.cx + hx
            val y0 = box.cy - hy
            val y1 = box.cy + hy
            val z0 = box.cz - hz
            val z1 = box.cz + hz

            // 8 corners in world space
            val w000 = Vec3(x0, y0, z0)
            val w100 = Vec3(x1, y0, z0)
            val w110 = Vec3(x1, y1, z0)
            val w010 = Vec3(x0, y1, z0)
            val w001 = Vec3(x0, y0, z1)
            val w101 = Vec3(x1, y0, z1)
            val w111 = Vec3(x1, y1, z1)
            val w011 = Vec3(x0, y1, z1)

            val c000 = rotateToCameraSpace(w000, camera.yawDeg, camera.pitchDeg)
            val c100 = rotateToCameraSpace(w100, camera.yawDeg, camera.pitchDeg)
            val c110 = rotateToCameraSpace(w110, camera.yawDeg, camera.pitchDeg)
            val c010 = rotateToCameraSpace(w010, camera.yawDeg, camera.pitchDeg)
            val c001 = rotateToCameraSpace(w001, camera.yawDeg, camera.pitchDeg)
            val c101 = rotateToCameraSpace(w101, camera.yawDeg, camera.pitchDeg)
            val c111 = rotateToCameraSpace(w111, camera.yawDeg, camera.pitchDeg)
            val c011 = rotateToCameraSpace(w011, camera.yawDeg, camera.pitchDeg)

            val p000 = projectCameraPoint(c000, camera.zoom, width, height, camera.cameraDistance)
            val p100 = projectCameraPoint(c100, camera.zoom, width, height, camera.cameraDistance)
            val p110 = projectCameraPoint(c110, camera.zoom, width, height, camera.cameraDistance)
            val p010 = projectCameraPoint(c010, camera.zoom, width, height, camera.cameraDistance)
            val p001 = projectCameraPoint(c001, camera.zoom, width, height, camera.cameraDistance)
            val p101 = projectCameraPoint(c101, camera.zoom, width, height, camera.cameraDistance)
            val p111 = projectCameraPoint(c111, camera.zoom, width, height, camera.cameraDistance)
            val p011 = projectCameraPoint(c011, camera.zoom, width, height, camera.cameraDistance)

            fun tryAddFace(
                face: BoxFace,
                worldNormal: Vec3,
                c0: Vec3, c1: Vec3, c2: Vec3, c3: Vec3,
                p0: ProjectedPoint?, p1: ProjectedPoint?, p2: ProjectedPoint?, p3: ProjectedPoint?
            ) {
                if (p0 == null || p1 == null || p2 == null || p3 == null) return
                val camNormal = (c1 - c0).cross(c2 - c0)
                val centerCam = Vec3(
                    (c0.x + c1.x + c2.x + c3.x) * 0.25f,
                    (c0.y + c1.y + c2.y + c3.y) * 0.25f,
                    (c0.z + c1.z + c2.z + c3.z) * 0.25f
                )
                val toCam = Vec3(-centerCam.x, -centerCam.y, camera.cameraDistance - centerCam.z)
                if (camNormal.dot(toCam) <= 0f) return

                val diffuse = worldNormal.dot(lightDir).coerceIn(0f, 1f)
                val shade = if (box.emissive) {
                    (0.78f + diffuse * 0.22f).coerceIn(0f, 1f)
                } else {
                    (ambientFloor + diffuse * (1f - ambientFloor)).coerceIn(0f, 1f)
                }
                val tinted = when (lighting) {
                    Roblox3DLighting.SUNSET -> lerp(box.baseColor, tintColor, 0.16f)
                    Roblox3DLighting.NEON_NIGHT -> if (box.emissive) box.baseColor else lerp(box.baseColor, tintColor, 0.12f)
                    Roblox3DLighting.DAYLIGHT -> lerp(box.baseColor, Color.White, 0.08f)
                }
                val shadedFill = Color(
                    red = (tinted.red * shade).coerceIn(0f, 1f),
                    green = (tinted.green * shade).coerceIn(0f, 1f),
                    blue = (tinted.blue * shade).coerceIn(0f, 1f),
                    alpha = tinted.alpha
                )
                val avgDepth = (p0.depth + p1.depth + p2.depth + p3.depth) * 0.25f
                val stroke = if (box.emissive) Color.White.copy(alpha = 0.38f) else Color.Black.copy(alpha = 0.26f)

                val studs = if (face == BoxFace.TOP && box.hasStuds && box.sx >= 0.5f && box.sz >= 0.5f) {
                    val cols = (box.sx / 1.15f).toInt().coerceIn(1, 4)
                    val rows = (box.sz / 1.15f).toInt().coerceIn(1, 4)
                    buildList {
                        for (ix in 0 until cols) {
                            val rx = if (cols == 1) 0f else ((ix + 0.5f) / cols - 0.5f) * (box.sx * 0.72f)
                            for (iz in 0 until rows) {
                                val rz = if (rows == 1) 0f else ((iz + 0.5f) / rows - 0.5f) * (box.sz * 0.72f)
                                projectPoint(
                                    point = Vec3(box.cx + rx, y1 + 0.02f, box.cz + rz),
                                    yawDeg = camera.yawDeg,
                                    pitchDeg = camera.pitchDeg,
                                    zoom = camera.zoom,
                                    viewportWidth = width,
                                    viewportHeight = height,
                                    cameraDistance = camera.cameraDistance
                                )?.let(::add)
                            }
                        }
                    }
                } else {
                    emptyList()
                }

                quads += RenderQuad(
                    p0 = p0,
                    p1 = p1,
                    p2 = p2,
                    p3 = p3,
                    avgDepth = avgDepth,
                    fillColor = shadedFill,
                    strokeColor = stroke,
                    studPoints = studs,
                    studColor = lerp(shadedFill, Color.White, 0.28f),
                    studRadius = (3.4f * camera.zoom).coerceIn(2.2f, 6.2f)
                )
            }

            tryAddFace(BoxFace.TOP, Vec3(0f, 1f, 0f), c011, c111, c110, c010, p011, p111, p110, p010)
            tryAddFace(BoxFace.BOTTOM, Vec3(0f, -1f, 0f), c000, c100, c101, c001, p000, p100, p101, p001)
            tryAddFace(BoxFace.FRONT, Vec3(0f, 0f, 1f), c001, c101, c111, c011, p001, p101, p111, p011)
            tryAddFace(BoxFace.BACK, Vec3(0f, 0f, -1f), c100, c000, c010, c110, p100, p000, p010, p110)
            tryAddFace(BoxFace.RIGHT, Vec3(1f, 0f, 0f), c101, c100, c110, c111, p101, p100, p110, p111)
            tryAddFace(BoxFace.LEFT, Vec3(-1f, 0f, 0f), c000, c001, c011, c010, p000, p001, p011, p010)
        }

        quads.sortByDescending { it.avgDepth }

        val path = Path()
        for (q in quads) {
            path.reset()
            path.moveTo(q.p0.x, q.p0.y)
            path.lineTo(q.p1.x, q.p1.y)
            path.lineTo(q.p2.x, q.p2.y)
            path.lineTo(q.p3.x, q.p3.y)
            path.close()
            drawScope.drawPath(path = path, color = q.fillColor)
            drawScope.drawPath(
                path = path,
                color = q.strokeColor,
                style = Stroke(width = 1.2f, join = StrokeJoin.Round)
            )
            if (q.studPoints.isNotEmpty()) {
                for (stud in q.studPoints) {
                    drawScope.drawCircle(
                        color = q.studColor,
                        radius = q.studRadius,
                        center = Offset(stud.x, stud.y)
                    )
                }
            }
        }
    }
}

@Composable
fun Mini3DWorldPreview(
    sceneTheme: Roblox3DSceneTheme,
    lighting: Roblox3DLighting = Roblox3DLighting.NEON_NIGHT,
    modifier: Modifier = Modifier
) {
    val staticBoxes = remember(sceneTheme) {
        Roblox3DEngine.buildSceneVoxels(sceneTheme, timeSec = 0.6f, emoteProgress = 0f)
    }
    val cam = remember {
        Camera3DState(yawDeg = 38f, pitchDeg = 26f, zoom = 0.92f)
    }
    Canvas(modifier = modifier) {
        Roblox3DEngine.renderScene(
            drawScope = this,
            boxes = staticBoxes,
            camera = cam,
            lighting = lighting
        )
    }
}

@Composable
fun RobloxExperience3DViewerScreen(
    experience: RobloxExperienceItem,
    isFavorite: Boolean,
    onBack: () -> Unit,
    onToggleFavorite: () -> Unit,
    onPlayExperience: () -> Unit,
    onOpenOnRobloxWeb: () -> Unit,
    modifier: Modifier = Modifier
) {
    var camera by remember(experience.id) { mutableStateOf(Camera3DState()) }
    var autoOrbit by remember(experience.id) { mutableStateOf(true) }
    var lighting by remember(experience.id) { mutableStateOf(Roblox3DLighting.NEON_NIGHT) }
    var timeSec by remember(experience.id) { mutableFloatStateOf(0f) }
    var emoteProgress by remember(experience.id) { mutableFloatStateOf(0f) }

    LaunchedEffect(experience.id, autoOrbit) {
        var lastNanos = 0L
        while (true) {
            withFrameNanos { nanos ->
                if (lastNanos != 0L) {
                    val dt = ((nanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                    timeSec += dt
                    if (autoOrbit) {
                        camera = camera.orbited(deltaYawDeg = dt * 20f, deltaPitchDeg = 0f)
                    }
                    if (emoteProgress > 0f) {
                        emoteProgress = (emoteProgress + dt * 1.35f).let { if (it >= 1f) 0f else it }
                    }
                }
                lastNanos = nanos
            }
        }
    }

    val accent = Color(experience.accentHex)
    val skyBrush = remember(lighting, accent) {
        when (lighting) {
            Roblox3DLighting.NEON_NIGHT -> Brush.verticalGradient(
                listOf(Color(0xFF090F24), Color(0xFF131D3B), accent.copy(alpha = 0.25f))
            )
            Roblox3DLighting.SUNSET -> Brush.verticalGradient(
                listOf(Color(0xFF2B1338), Color(0xFF7C2D12), Color(0xFFF59E0B).copy(alpha = 0.45f))
            )
            Roblox3DLighting.DAYLIGHT -> Brush.verticalGradient(
                listOf(Color(0xFF0284C7), Color(0xFF38BDF8), Color(0xFFBAE6FD))
            )
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(12.dp)
            .testTag("roblox_3d_viewer_screen"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Header Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("viewer_3d_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back to Roblox Catalog"
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = experience.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "by ${experience.creator} • ${experience.genreTag}",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            IconButton(
                onClick = onToggleFavorite,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("viewer_3d_favorite_button")
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = if (isFavorite) "Remove favorite" else "Favorite experience",
                    tint = if (isFavorite) AppIconRed else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Interactive 3D Viewport
        Card(
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.2.dp, accent.copy(alpha = 0.55f)),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.16f)
                    .background(skyBrush)
                    .pointerInput(experience.id) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            autoOrbit = false
                            camera = camera.orbited(
                                deltaYawDeg = -dragAmount.x * 0.42f,
                                deltaPitchDeg = dragAmount.y * 0.32f
                            )
                        }
                    }
                    .testTag("viewer_3d_canvas")
            ) {
                val sceneBoxes = remember(experience.sceneTheme, timeSec, emoteProgress) {
                    Roblox3DEngine.buildSceneVoxels(
                        theme = experience.sceneTheme,
                        timeSec = timeSec,
                        emoteProgress = emoteProgress
                    )
                }

                Canvas(modifier = Modifier.fillMaxSize()) {
                    Roblox3DEngine.renderScene(
                        drawScope = this,
                        boxes = sceneBoxes,
                        camera = camera,
                        lighting = lighting
                    )
                }

                // Top HUD
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = Color.Black.copy(alpha = 0.56f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ViewInAr,
                                contentDescription = null,
                                tint = ProEduCyan,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "3D • ${camera.yawDeg.toInt()}° / ${abs(camera.pitchDeg.toInt())}°",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 10.sp,
                                color = Color.White
                            )
                        }
                    }

                    Surface(
                        onClick = { autoOrbit = !autoOrbit },
                        color = if (autoOrbit) accent.copy(alpha = 0.85f) else Color.Black.copy(alpha = 0.56f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 36.dp)
                            .testTag("viewer_3d_auto_orbit_toggle")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "Toggle auto orbit",
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = if (autoOrbit) "Auto-Orbit ON" else "Orbit Paused",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                        }
                    }
                }

                // Bottom HUD (Emote + Zoom controls + Drag hint)
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = { if (emoteProgress == 0f) emoteProgress = 0.01f },
                        color = Color.Black.copy(alpha = 0.62f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 40.dp)
                            .testTag("viewer_3d_emote_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AccessibilityNew,
                                contentDescription = "Trigger avatar jump emote",
                                tint = AppIconAmber,
                                modifier = Modifier.size(15.dp)
                            )
                            Text("Avatar Jump", fontSize = 11.sp, color = Color.White)
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Surface(
                            onClick = { camera = camera.zoomed(-0.15f) },
                            color = Color.Black.copy(alpha = 0.62f),
                            shape = CircleShape,
                            modifier = Modifier
                                .size(40.dp)
                                .testTag("viewer_3d_zoom_out")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.ZoomOut,
                                    contentDescription = "Zoom out 3D scene",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Surface(
                            onClick = { camera = camera.zoomed(0.15f) },
                            color = Color.Black.copy(alpha = 0.62f),
                            shape = CircleShape,
                            modifier = Modifier
                                .size(40.dp)
                                .testTag("viewer_3d_zoom_in")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.ZoomIn,
                                    contentDescription = "Zoom in 3D scene",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Drag hint + Camera & Lighting Controls
        Text(
            text = "Drag across the 3D scene to orbit 360°, switch camera angles, or test lighting.",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Roblox3DCameraPreset.entries.forEach { preset ->
                val isSelected = abs(camera.pitchDeg - preset.pitchDeg) < 6f &&
                    abs(camera.zoom - preset.zoom) < 0.08f
                FilterChip(
                    selected = isSelected,
                    onClick = {
                        autoOrbit = false
                        camera = Camera3DState(
                            yawDeg = preset.yawDeg,
                            pitchDeg = preset.pitchDeg,
                            zoom = preset.zoom
                        )
                    },
                    label = { Text(preset.label, fontSize = 11.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 40.dp)
                        .testTag("viewer_3d_cam_${preset.name.lowercase()}")
                )
            }

            Roblox3DLighting.entries.forEach { lightMode ->
                FilterChip(
                    selected = lighting == lightMode,
                    onClick = { lighting = lightMode },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.WbSunny,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp)
                        )
                    },
                    label = { Text(lightMode.label, fontSize = 11.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = accent.copy(alpha = 0.22f),
                        selectedLabelColor = accent
                    ),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 40.dp)
                        .testTag("viewer_3d_light_${lightMode.name.lowercase()}")
                )
            }
        }

        // Stats & Experience Description Card
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    ViewerStatBlock(label = "Playing", value = experience.activePlayersLabel, valueColor = StatusOnlineGreen)
                    ViewerStatBlock(label = "Rating", value = "${experience.likePercent}%", valueColor = AppIconAmber)
                    ViewerStatBlock(label = "Visits", value = experience.visitsLabel, valueColor = MaterialTheme.colorScheme.primary)
                }

                Text(
                    text = experience.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    experience.highlights.forEach { tag ->
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = null,
                                    tint = accent,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(tag, fontSize = 10.sp, fontWeight = FontWeight.Medium)
                            }
                        }
                    }
                }
            }
        }

        // Primary CTAs
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onPlayExperience,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = accent),
                modifier = Modifier
                    .weight(1.35f)
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("viewer_3d_play_button")
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.size(6.dp))
                Text("Play Mini-Game", color = Color.White, fontWeight = FontWeight.SemiBold)
            }

            OutlinedButton(
                onClick = onOpenOnRobloxWeb,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("viewer_3d_open_web_button")
            ) {
                Icon(Icons.Rounded.Public, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.size(4.dp))
                Text("Roblox.com", maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }

        Spacer(modifier = Modifier.height(4.dp))
    }
}

@Composable
private fun ViewerStatBlock(
    label: String,
    value: String,
    valueColor: Color
) {
    Column {
        Text(
            text = label,
            fontSize = 10.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            color = valueColor
        )
    }
}
