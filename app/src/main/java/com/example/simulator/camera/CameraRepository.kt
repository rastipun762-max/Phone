package com.example.simulator.camera

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Shader
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private val Context.cameraDataStore by preferencesDataStore(name = "pro_edu_camera_prefs")

class CameraRepository(private val context: Context) {

    private object Keys {
        val PHOTOS_JSON = stringPreferencesKey("captured_photos_json")
        val SELECTED_SCENE = stringPreferencesKey("selected_scene_id")
        val SELECTED_FILTER = stringPreferencesKey("selected_filter_id")
    }

    private val photosDir: File by lazy {
        File(context.filesDir, "virtual_camera_photos").apply { mkdirs() }
    }

    fun createPhotoOutputFile(photoId: String): File {
        photosDir.mkdirs()
        return File(photosDir, "PROEDU_${photoId}.jpg")
    }

    suspend fun loadPhotos(): List<CameraPhotoEntry> = withContext(Dispatchers.IO) {
        val prefs = context.cameraDataStore.data.first()
        val raw = prefs[Keys.PHOTOS_JSON].orEmpty()
        if (raw.isBlank()) return@withContext emptyList()

        val parsed = runCatching {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val path = obj.getString("filePath")
                    val file = File(path)
                    if (file.exists() && file.length() > 0L) {
                        add(
                            CameraPhotoEntry(
                                id = obj.getString("id"),
                                filePath = path,
                                capturedAtMillis = obj.getLong("capturedAtMillis"),
                                timestampLabel = obj.getString("timestampLabel"),
                                sourceLabel = obj.getString("sourceLabel"),
                                isSimulated = obj.getBoolean("isSimulated"),
                                lensLabel = obj.getString("lensLabel"),
                                filter = CameraFilter.fromId(obj.optString("filterId")),
                                zoomLevel = obj.optDouble("zoomLevel", 1.0).toFloat(),
                                aspectRatioLabel = obj.optString("aspectRatioLabel", "4:3"),
                                widthPx = obj.optInt("widthPx", 1080),
                                heightPx = obj.optInt("heightPx", 1440),
                                fileSizeBytes = file.length(),
                                isFavorite = obj.optBoolean("isFavorite", false)
                            )
                        )
                    }
                }
            }.sortedByDescending { it.capturedAtMillis }
        }.getOrElse { emptyList() }

        parsed
    }

    suspend fun savePhotos(photos: List<CameraPhotoEntry>) = withContext(Dispatchers.IO) {
        val array = JSONArray()
        photos.forEach { entry ->
            val obj = JSONObject().apply {
                put("id", entry.id)
                put("filePath", entry.filePath)
                put("capturedAtMillis", entry.capturedAtMillis)
                put("timestampLabel", entry.timestampLabel)
                put("sourceLabel", entry.sourceLabel)
                put("isSimulated", entry.isSimulated)
                put("lensLabel", entry.lensLabel)
                put("filterId", entry.filter.id)
                put("zoomLevel", entry.zoomLevel.toDouble())
                put("aspectRatioLabel", entry.aspectRatioLabel)
                put("widthPx", entry.widthPx)
                put("heightPx", entry.heightPx)
                put("fileSizeBytes", entry.fileSizeBytes)
                put("isFavorite", entry.isFavorite)
            }
            array.put(obj)
        }
        context.cameraDataStore.edit { prefs ->
            prefs[Keys.PHOTOS_JSON] = array.toString()
        }
    }

    suspend fun loadPreferences(): Pair<SimulatedScene, CameraFilter> = withContext(Dispatchers.IO) {
        val prefs = context.cameraDataStore.data.first()
        val scene = SimulatedScene.fromId(prefs[Keys.SELECTED_SCENE])
        val filter = CameraFilter.fromId(prefs[Keys.SELECTED_FILTER])
        scene to filter
    }

    suspend fun savePreferences(scene: SimulatedScene, filter: CameraFilter) = withContext(Dispatchers.IO) {
        context.cameraDataStore.edit { prefs ->
            prefs[Keys.SELECTED_SCENE] = scene.id
            prefs[Keys.SELECTED_FILTER] = filter.id
        }
    }

    suspend fun deletePhotoFile(filePath: String) = withContext(Dispatchers.IO) {
        runCatching {
            val file = File(filePath)
            if (file.exists()) {
                file.delete()
            }
        }
    }

    suspend fun renderSimulatedCapture(
        outputFile: File,
        scene: SimulatedScene,
        lens: CameraLens,
        filter: CameraFilter,
        aspectRatio: CameraAspectRatio,
        zoomLevel: Float,
        exposureEv: Float,
        flashEnabled: Boolean,
        seed: Long
    ): Triple<Long, Int, Int> = withContext(Dispatchers.IO) {
        val w = aspectRatio.widthPx
        val h = aspectRatio.heightPx
        val baseBitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val baseCanvas = Canvas(baseBitmap)

        baseCanvas.save()
        val effectiveScale = zoomLevel.coerceIn(0.5f, 3.0f)
        baseCanvas.scale(effectiveScale, effectiveScale, w / 2f, h / 2f)
        drawSimulatedScene(
            canvas = baseCanvas,
            width = w.toFloat(),
            height = h.toFloat(),
            scene = scene,
            lens = lens,
            flashEnabled = flashEnabled,
            seed = seed
        )
        baseCanvas.restore()

        val finalBitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val finalCanvas = Canvas(finalBitmap)
        val filterPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            colorFilter = ColorMatrixColorFilter(
                ColorMatrix(CameraFormatters.buildColorMatrixValues(filter, exposureEv))
            )
        }
        finalCanvas.drawBitmap(baseBitmap, 0f, 0f, filterPaint)
        baseBitmap.recycle()

        // Soft optical vignette
        val vignettePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                w / 2f,
                h / 2f,
                maxOf(w, h) * 0.72f,
                intArrayOf(Color.TRANSPARENT, Color.argb(65, 4, 8, 16)),
                floatArrayOf(0.55f, 1.0f),
                Shader.TileMode.CLAMP
            )
        }
        finalCanvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), vignettePaint)

        FileOutputStream(outputFile).use { stream ->
            finalBitmap.compress(Bitmap.CompressFormat.JPEG, 92, stream)
            stream.flush()
        }
        finalBitmap.recycle()

        Triple(outputFile.length(), w, h)
    }

    private fun drawSimulatedScene(
        canvas: Canvas,
        width: Float,
        height: Float,
        scene: SimulatedScene,
        lens: CameraLens,
        flashEnabled: Boolean,
        seed: Long
    ) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        when (scene) {
            SimulatedScene.SUNSET_HORIZON -> {
                paint.shader = LinearGradient(
                    0f, 0f, 0f, height,
                    intArrayOf(
                        Color.rgb(24, 24, 68),
                        Color.rgb(168, 62, 108),
                        Color.rgb(249, 134, 72),
                        Color.rgb(252, 206, 114)
                    ),
                    floatArrayOf(0f, 0.42f, 0.72f, 1f),
                    Shader.TileMode.CLAMP
                )
                canvas.drawRect(-width, -height, width * 2, height * 2, paint)
                paint.shader = null

                // Glowing sun disc
                val sunY = height * 0.56f
                paint.shader = RadialGradient(
                    width * 0.52f, sunY, width * 0.34f,
                    intArrayOf(Color.argb(245, 255, 244, 200), Color.argb(0, 255, 160, 80)),
                    null,
                    Shader.TileMode.CLAMP
                )
                canvas.drawCircle(width * 0.52f, sunY, width * 0.34f, paint)
                paint.shader = null

                // Horizon hills & water shimmer
                paint.color = Color.rgb(34, 22, 48)
                val ridge = Path().apply {
                    moveTo(0f, height * 0.68f)
                    lineTo(width * 0.25f, height * 0.61f)
                    lineTo(width * 0.56f, height * 0.66f)
                    lineTo(width * 0.84f, height * 0.59f)
                    lineTo(width, height * 0.65f)
                    lineTo(width, height * 0.72f)
                    lineTo(0f, height * 0.72f)
                    close()
                }
                canvas.drawPath(ridge, paint)

                paint.shader = LinearGradient(
                    0f, height * 0.71f, 0f, height,
                    intArrayOf(Color.rgb(88, 42, 74), Color.rgb(22, 18, 36)),
                    null,
                    Shader.TileMode.CLAMP
                )
                canvas.drawRect(0f, height * 0.71f, width, height, paint)
                paint.shader = null

                paint.color = Color.argb(120, 255, 214, 130)
                for (i in 0 until 14) {
                    val y = height * (0.74f + i * 0.017f)
                    val span = width * (0.28f - i * 0.014f).coerceAtLeast(0.04f)
                    canvas.drawRoundRect(
                        width * 0.52f - span, y,
                        width * 0.52f + span, y + 6f,
                        4f, 4f, paint
                    )
                }
            }

            SimulatedScene.NEON_SKYLINE -> {
                paint.shader = LinearGradient(
                    0f, 0f, 0f, height,
                    intArrayOf(Color.rgb(7, 10, 26), Color.rgb(19, 26, 58), Color.rgb(45, 22, 74)),
                    null,
                    Shader.TileMode.CLAMP
                )
                canvas.drawRect(-width, -height, width * 2, height * 2, paint)
                paint.shader = null

                // Ambient neon aura
                paint.shader = RadialGradient(
                    width * 0.35f, height * 0.55f, width * 0.5f,
                    intArrayOf(Color.argb(140, 34, 211, 238), Color.TRANSPARENT),
                    null,
                    Shader.TileMode.CLAMP
                )
                canvas.drawCircle(width * 0.35f, height * 0.55f, width * 0.5f, paint)

                paint.shader = RadialGradient(
                    width * 0.74f, height * 0.48f, width * 0.45f,
                    intArrayOf(Color.argb(140, 244, 63, 94), Color.TRANSPARENT),
                    null,
                    Shader.TileMode.CLAMP
                )
                canvas.drawCircle(width * 0.74f, height * 0.48f, width * 0.45f, paint)
                paint.shader = null

                val towerWidths = listOf(0.14f, 0.18f, 0.16f, 0.22f, 0.16f, 0.14f)
                val towerHeights = listOf(0.46f, 0.62f, 0.50f, 0.70f, 0.56f, 0.44f)
                var cursorX = 0f
                val rng = Random(seed)
                towerWidths.forEachIndexed { idx, wf ->
                    val tw = width * wf
                    val th = height * towerHeights[idx]
                    val top = height - th
                    paint.color = Color.rgb(12 + idx * 3, 16 + idx * 2, 30)
                    canvas.drawRect(cursorX, top, cursorX + tw - 8f, height, paint)

                    // Lit windows
                    for (wy in (top + 28f).toInt() until (height - 30f).toInt() step 36) {
                        for (wx in (cursorX + 16f).toInt() until (cursorX + tw - 24f).toInt() step 26) {
                            if (rng.nextFloat() > 0.32f) {
                                paint.color = if ((wx + wy) % 3 == 0) {
                                    Color.argb(210, 56, 189, 248)
                                } else {
                                    Color.argb(190, 251, 191, 36)
                                }
                                canvas.drawRect(wx.toFloat(), wy.toFloat(), wx + 12f, wy + 18f, paint)
                            }
                        }
                    }
                    cursorX += tw
                }
            }

            SimulatedScene.BOTANICAL_STUDIO -> {
                paint.shader = LinearGradient(
                    0f, 0f, width, height,
                    intArrayOf(Color.rgb(10, 38, 32), Color.rgb(18, 72, 54), Color.rgb(9, 28, 24)),
                    null,
                    Shader.TileMode.CLAMP
                )
                canvas.drawRect(-width, -height, width * 2, height * 2, paint)
                paint.shader = null

                // Warm studio key light
                paint.shader = RadialGradient(
                    width * 0.32f, height * 0.28f, width * 0.55f,
                    intArrayOf(Color.argb(135, 167, 243, 208), Color.TRANSPARENT),
                    null,
                    Shader.TileMode.CLAMP
                )
                canvas.drawCircle(width * 0.32f, height * 0.28f, width * 0.55f, paint)
                paint.shader = null

                // Botanical leaf silhouettes
                val leafCount = 7
                for (i in 0 until leafCount) {
                    val angle = -55f + i * 19f
                    canvas.save()
                    canvas.translate(width * 0.5f, height * 0.85f)
                    canvas.rotate(angle)
                    paint.color = if (i % 2 == 0) Color.rgb(22, 130, 88) else Color.rgb(16, 102, 70)
                    val leafPath = Path().apply {
                        moveTo(0f, 0f)
                        quadTo(-width * 0.18f, -height * 0.32f, 0f, -height * 0.62f)
                        quadTo(width * 0.18f, -height * 0.32f, 0f, 0f)
                        close()
                    }
                    canvas.drawPath(leafPath, paint)
                    paint.color = Color.argb(90, 167, 243, 208)
                    paint.strokeWidth = 4f
                    canvas.drawLine(0f, -20f, 0f, -height * 0.56f, paint)
                    canvas.restore()
                }
            }

            SimulatedScene.ALPINE_DAWN -> {
                paint.shader = LinearGradient(
                    0f, 0f, 0f, height,
                    intArrayOf(Color.rgb(15, 32, 68), Color.rgb(56, 128, 188), Color.rgb(224, 242, 254)),
                    floatArrayOf(0f, 0.52f, 0.82f),
                    Shader.TileMode.CLAMP
                )
                canvas.drawRect(-width, -height, width * 2, height * 2, paint)
                paint.shader = null

                // Distant peak
                paint.color = Color.rgb(71, 105, 146)
                val farPeak = Path().apply {
                    moveTo(0f, height * 0.66f)
                    lineTo(width * 0.32f, height * 0.38f)
                    lineTo(width * 0.65f, height * 0.58f)
                    lineTo(width * 0.90f, height * 0.42f)
                    lineTo(width, height * 0.54f)
                    lineTo(width, height)
                    lineTo(0f, height)
                    close()
                }
                canvas.drawPath(farPeak, paint)

                // Snow highlights
                paint.color = Color.argb(190, 241, 245, 249)
                val snowCap = Path().apply {
                    moveTo(width * 0.32f, height * 0.38f)
                    lineTo(width * 0.22f, height * 0.47f)
                    lineTo(width * 0.31f, height * 0.45f)
                    lineTo(width * 0.41f, height * 0.48f)
                    close()
                }
                canvas.drawPath(snowCap, paint)

                // Foreground ridge
                paint.color = Color.rgb(22, 41, 66)
                val nearRidge = Path().apply {
                    moveTo(0f, height * 0.72f)
                    lineTo(width * 0.48f, height * 0.56f)
                    lineTo(width, height * 0.76f)
                    lineTo(width, height)
                    lineTo(0f, height)
                    close()
                }
                canvas.drawPath(nearRidge, paint)
            }

            SimulatedScene.STARFIELD -> {
                paint.shader = LinearGradient(
                    0f, 0f, width, height,
                    intArrayOf(Color.rgb(5, 8, 22), Color.rgb(16, 20, 52), Color.rgb(8, 12, 30)),
                    null,
                    Shader.TileMode.CLAMP
                )
                canvas.drawRect(-width, -height, width * 2, height * 2, paint)

                // Nebula band
                paint.shader = RadialGradient(
                    width * 0.56f, height * 0.44f, width * 0.58f,
                    intArrayOf(Color.argb(135, 139, 92, 246), Color.argb(70, 56, 189, 248), Color.TRANSPARENT),
                    null,
                    Shader.TileMode.CLAMP
                )
                canvas.drawCircle(width * 0.56f, height * 0.44f, width * 0.58f, paint)
                paint.shader = null

                val rng = Random(seed)
                for (i in 0 until 130) {
                    val sx = rng.nextFloat() * width
                    val sy = rng.nextFloat() * height
                    val r = 1.4f + rng.nextFloat() * 3.2f
                    val alpha = 120 + rng.nextInt(135)
                    paint.color = Color.argb(alpha, 235, 245, 255)
                    canvas.drawCircle(sx, sy, r, paint)
                }

                // Crescent planet
                paint.color = Color.rgb(226, 232, 240)
                canvas.drawCircle(width * 0.28f, height * 0.28f, width * 0.09f, paint)
                paint.color = Color.rgb(11, 14, 38)
                canvas.drawCircle(width * 0.31f, height * 0.26f, width * 0.085f, paint)
            }
        }

        // Front selfie lens simulation adds a subtle studio portrait silhouette overlay
        if (lens == CameraLens.FRONT) {
            paint.shader = RadialGradient(
                width * 0.5f, height * 0.45f, width * 0.48f,
                intArrayOf(Color.argb(55, 255, 255, 255), Color.TRANSPARENT),
                null,
                Shader.TileMode.CLAMP
            )
            canvas.drawCircle(width * 0.5f, height * 0.45f, width * 0.48f, paint)
            paint.shader = null

            paint.color = Color.argb(145, 20, 26, 40)
            canvas.drawCircle(width * 0.5f, height * 0.42f, width * 0.14f, paint)
            val shoulders = Path().apply {
                moveTo(width * 0.22f, height)
                quadTo(width * 0.5f, height * 0.56f, width * 0.78f, height)
                close()
            }
            canvas.drawPath(shoulders, paint)
        }

        if (flashEnabled) {
            paint.color = Color.argb(40, 255, 255, 245)
            canvas.drawRect(0f, 0f, width, height, paint)
        }

        // Keep unused angle helper references clean if expanded later
        val _unusedSin = sin(0.0)
        val _unusedCos = cos(0.0)
        if (_unusedSin > 2.0 && _unusedCos > 2.0) canvas.save()
    }
}
