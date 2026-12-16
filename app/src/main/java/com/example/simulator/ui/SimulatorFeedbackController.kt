package com.example.simulator.ui

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.SystemClock
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.roundToInt
import kotlin.math.sin

enum class FeedbackCue {
    UI_TAP,
    NAV_TAP,
    HARDWARE_TAP,
    GESTURE_TICK,
    GESTURE_COMMIT
}

object FeedbackSoundSynthesis {
    const val SAMPLE_RATE_HZ = 22050

    fun computeVolumeGain(mediaVolumePercent: Int, isDoNotDisturb: Boolean): Float {
        if (isDoNotDisturb) return 0f
        val normalized = mediaVolumePercent.coerceIn(0, 100) / 100f
        if (normalized <= 0f) return 0f
        // Subtle tactile audio curve capped gently so clicks stay refined
        return (normalized * normalized * 0.28f + normalized * 0.14f).coerceIn(0f, 0.42f)
    }

    fun generateCuePcm(cue: FeedbackCue): ShortArray {
        val (durationMs, startHz, endHz, decayRate) = when (cue) {
            FeedbackCue.UI_TAP -> CueAcousticSpec(11, 1480f, 680f, 10.5f)
            FeedbackCue.NAV_TAP -> CueAcousticSpec(15, 980f, 440f, 8.5f)
            FeedbackCue.HARDWARE_TAP -> CueAcousticSpec(14, 1920f, 820f, 11.0f)
            FeedbackCue.GESTURE_TICK -> CueAcousticSpec(12, 1680f, 1180f, 12.0f)
            FeedbackCue.GESTURE_COMMIT -> CueAcousticSpec(22, 740f, 1240f, 6.2f)
        }
        val sampleCount = ((SAMPLE_RATE_HZ * durationMs) / 1000).coerceAtLeast(16)
        val buffer = ShortArray(sampleCount)
        var phase = 0.0
        for (i in 0 until sampleCount) {
            val t = i.toFloat() / sampleCount.toFloat()
            val freq = startHz + (endHz - startHz) * t
            phase += (2.0 * PI * freq) / SAMPLE_RATE_HZ
            val attack = (t / 0.08f).coerceIn(0f, 1f)
            val envelope = attack * exp(-decayRate * t)
            val harmonic = sin(phase) * 0.8 + sin(phase * 1.9) * 0.2
            val sample = (harmonic * envelope * Short.MAX_VALUE * 0.65).roundToInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
            buffer[i] = sample.toShort()
        }
        return buffer
    }

    private data class CueAcousticSpec(
        val durationMs: Int,
        val startHz: Float,
        val endHz: Float,
        val decayRate: Float
    )
}

class SimulatorFeedbackController(context: Context) {
    private val appContext = context.applicationContext
    private val audioExecutor = Executors.newSingleThreadExecutor()
    private val lock = Any()
    private var activeTrack: AudioTrack? = null

    @Volatile
    var hapticsEnabled: Boolean = true

    @Volatile
    var touchSoundsEnabled: Boolean = true

    @Volatile
    var mediaVolume: Int = 70

    @Volatile
    var isDoNotDisturb: Boolean = false

    @Volatile
    private var lastExplicitCueUptimeMs: Long = 0L

    private val pcmCache: Map<FeedbackCue, ShortArray> by lazy {
        FeedbackCue.entries.associateWith { FeedbackSoundSynthesis.generateCuePcm(it) }
    }

    private val vibrator: Vibrator? by lazy {
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val mgr = appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                mgr?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
        }.getOrNull()
    }

    fun trigger(cue: FeedbackCue, hostView: View? = null, isExplicit: Boolean = true) {
        if (isExplicit) {
            lastExplicitCueUptimeMs = SystemClock.uptimeMillis()
        }
        if (hapticsEnabled) {
            performSubtleHaptic(cue, hostView)
        }
        if (touchSoundsEnabled) {
            playSubtleClickSound(cue)
        }
    }

    fun triggerPassiveTapIfNotRecent(hostView: View? = null) {
        val elapsed = SystemClock.uptimeMillis() - lastExplicitCueUptimeMs
        if (elapsed >= 65L) {
            trigger(FeedbackCue.UI_TAP, hostView = hostView, isExplicit = false)
        }
    }

    private fun performSubtleHaptic(cue: FeedbackCue, hostView: View?) {
        val vib = vibrator
        val hasHardwareVibrator = runCatching { vib?.hasVibrator() == true }.getOrDefault(false)
        var performedHardwareVibration = false

        if (hasHardwareVibrator && vib != null) {
            performedHardwareVibration = runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val effectId = when (cue) {
                        FeedbackCue.UI_TAP, FeedbackCue.GESTURE_TICK -> VibrationEffect.EFFECT_TICK
                        FeedbackCue.NAV_TAP, FeedbackCue.GESTURE_COMMIT -> VibrationEffect.EFFECT_CLICK
                        FeedbackCue.HARDWARE_TAP -> VibrationEffect.EFFECT_HEAVY_CLICK
                    }
                    val supportsPredefined = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                        vib.areAllEffectsSupported(effectId) == Vibrator.VIBRATION_EFFECT_SUPPORT_YES
                    } else {
                        true
                    }
                    if (supportsPredefined) {
                        vib.vibrate(VibrationEffect.createPredefined(effectId))
                    } else {
                        val (durationMs, amplitude) = oneShotSpecFor(cue)
                        vib.vibrate(VibrationEffect.createOneShot(durationMs, amplitude))
                    }
                } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    val (durationMs, amplitude) = oneShotSpecFor(cue)
                    vib.vibrate(VibrationEffect.createOneShot(durationMs, amplitude))
                } else {
                    val (durationMs, _) = oneShotSpecFor(cue)
                    @Suppress("DEPRECATION")
                    vib.vibrate(durationMs)
                }
                true
            }.getOrDefault(false)
        }

        if (hostView != null && (!performedHardwareVibration || cue == FeedbackCue.HARDWARE_TAP)) {
            runCatching {
                val constant = when (cue) {
                    FeedbackCue.UI_TAP -> HapticFeedbackConstants.KEYBOARD_TAP
                    FeedbackCue.GESTURE_TICK -> HapticFeedbackConstants.CLOCK_TICK
                    FeedbackCue.NAV_TAP -> HapticFeedbackConstants.VIRTUAL_KEY
                    FeedbackCue.GESTURE_COMMIT -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                        HapticFeedbackConstants.CONFIRM
                    } else {
                        HapticFeedbackConstants.VIRTUAL_KEY
                    }
                    FeedbackCue.HARDWARE_TAP -> HapticFeedbackConstants.LONG_PRESS
                }
                @Suppress("DEPRECATION")
                hostView.performHapticFeedback(constant, HapticFeedbackConstants.FLAG_IGNORE_VIEW_SETTING)
            }
        }
    }

    private fun oneShotSpecFor(cue: FeedbackCue): Pair<Long, Int> = when (cue) {
        FeedbackCue.UI_TAP -> 9L to 48
        FeedbackCue.GESTURE_TICK -> 11L to 64
        FeedbackCue.NAV_TAP -> 14L to 88
        FeedbackCue.GESTURE_COMMIT -> 18L to 112
        FeedbackCue.HARDWARE_TAP -> 22L to 150
    }

    private fun playSubtleClickSound(cue: FeedbackCue) {
        val gain = FeedbackSoundSynthesis.computeVolumeGain(mediaVolume, isDoNotDisturb)
        if (gain <= 0f) return

        val samples = pcmCache[cue] ?: return
        runCatching {
            audioExecutor.execute {
                runCatching {
                    val minBytes = AudioTrack.getMinBufferSize(
                        FeedbackSoundSynthesis.SAMPLE_RATE_HZ,
                        AudioFormat.CHANNEL_OUT_MONO,
                        AudioFormat.ENCODING_PCM_16BIT
                    ).coerceAtLeast(samples.size * 2)
                    val targetSampleCount = maxOf(samples.size, (minBytes + 1) / 2)
                    val paddedSamples = if (targetSampleCount == samples.size) {
                        samples
                    } else {
                        samples.copyOf(targetSampleCount)
                    }
                    val byteBufferSize = paddedSamples.size * 2
                    val track = AudioTrack.Builder()
                        .setAudioAttributes(
                            AudioAttributes.Builder()
                                .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                                .build()
                        )
                        .setAudioFormat(
                            AudioFormat.Builder()
                                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                                .setSampleRate(FeedbackSoundSynthesis.SAMPLE_RATE_HZ)
                                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                                .build()
                        )
                        .setTransferMode(AudioTrack.MODE_STATIC)
                        .setBufferSizeInBytes(byteBufferSize)
                        .build()

                    track.write(paddedSamples, 0, paddedSamples.size)
                    track.setVolume(gain)
                    synchronized(lock) {
                        activeTrack?.let { prev ->
                            runCatching {
                                prev.pause()
                                prev.flush()
                                prev.release()
                            }
                        }
                        activeTrack = track
                    }
                    track.play()
                }
            }
        }
    }

    fun dispose() {
        runCatching {
            synchronized(lock) {
                activeTrack?.let { track ->
                    runCatching {
                        track.pause()
                        track.flush()
                        track.release()
                    }
                }
                activeTrack = null
            }
            audioExecutor.shutdownNow()
        }
    }
}

val LocalSimulatorFeedback = compositionLocalOf<SimulatorFeedbackController?> { null }

@Composable
fun rememberSimulatorFeedbackController(
    hapticsEnabled: Boolean,
    touchSoundsEnabled: Boolean,
    mediaVolume: Int,
    isDoNotDisturb: Boolean
): SimulatorFeedbackController {
    val context = LocalContext.current
    val controller = remember(context) { SimulatorFeedbackController(context) }

    LaunchedEffect(hapticsEnabled, touchSoundsEnabled, mediaVolume, isDoNotDisturb) {
        controller.hapticsEnabled = hapticsEnabled
        controller.touchSoundsEnabled = touchSoundsEnabled
        controller.mediaVolume = mediaVolume
        controller.isDoNotDisturb = isDoNotDisturb
    }

    DisposableEffect(controller) {
        onDispose { controller.dispose() }
    }

    return controller
}
