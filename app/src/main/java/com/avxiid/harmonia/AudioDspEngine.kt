package com.avxiid.harmonia

import android.media.audiofx.DynamicsProcessing
import android.media.audiofx.Visualizer
import android.os.Build
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min

/**
 * Shared hub linking PlaybackService's real audioSessionId
 * to both DynamicsProcessing DSP and real-time Visualizer FFT.
 */
object HarmoniaAudioHub {
    private val _sessionId = MutableStateFlow(0)
    val sessionId: StateFlow<Int> = _sessionId.asStateFlow()

    private val _dspActive = MutableStateFlow(false)
    val dspActive: StateFlow<Boolean> = _dspActive.asStateFlow()

    private val _visualizerActive = MutableStateFlow(false)
    val visualizerActive: StateFlow<Boolean> = _visualizerActive.asStateFlow()

    // 24 normalized FFT magnitude bars (0f..1f)
    private val _fftBars = MutableStateFlow(FloatArray(24))
    val fftBars: StateFlow<FloatArray> = _fftBars.asStateFlow()

    // 3 smoothed energy bands for beat-reactive ambient gradient
    private val _bassEnergy = MutableStateFlow(0f)
    val bassEnergy: StateFlow<Float> = _bassEnergy.asStateFlow()

    private val _midEnergy = MutableStateFlow(0f)
    val midEnergy: StateFlow<Float> = _midEnergy.asStateFlow()

    private val _highEnergy = MutableStateFlow(0f)
    val highEnergy: StateFlow<Float> = _highEnergy.asStateFlow()

    private var dp: DynamicsProcessing? = null
    private var attachedDpSession: Int = -1
    private var visualizer: Visualizer? = null
    private var attachedVisSession: Int = -1
    private var lastConfig: DspConfig = DspConfig()

    private val smoothedBars = FloatArray(24)
    private var smoothBass = 0f
    private var smoothMid = 0f
    private var smoothHigh = 0f

    fun updateSessionId(id: Int) {
        if (id > 0 && id != _sessionId.value) {
            _sessionId.value = id
            applyDsp(lastConfig)
        }
    }

    fun applyDsp(config: DspConfig): Boolean {
        lastConfig = config
        val session = _sessionId.value
        if (session <= 0) {
            _dspActive.value = false
            return false
        }

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
            _dspActive.value = false
            return false
        }

        return try {
            val bandCount = config.eqBands.size.coerceAtLeast(1)
            if (dp == null || attachedDpSession != session) {
                releaseDsp()
                val dpConfig = DynamicsProcessing.Config.Builder(
                    DynamicsProcessing.VARIANT_FAVOR_FREQUENCY_RESOLUTION,
                    2,
                    true, bandCount,
                    false, 0,
                    false, 0,
                    true
                ).build()
                dp = DynamicsProcessing(0, session, dpConfig)
                attachedDpSession = session
            }

            val engine = dp ?: return false

            val shouldBoost = config.warmBassEnabled || config.eqBands.any { kotlin.math.abs(it.gainDb) > 0.1f }
            engine.enabled = shouldBoost

            // Preamp & Dual-Speaker Balance
            val basePreamp = if (config.warmBassEnabled) config.preampDb else 0f
            val leftDb = basePreamp + linearToDb(config.topGain.coerceIn(0.4f, 1.4f))
            val rightDb = basePreamp + linearToDb(config.bottomGain.coerceIn(0.4f, 1.4f))
            engine.setInputGainbyChannel(0, leftDb)
            engine.setInputGainbyChannel(1, rightDb)

            // Apply Pre-EQ bands
            for (ch in 0..1) {
                config.eqBands.forEachIndexed { idx, band ->
                    val gain = if (config.warmBassEnabled || kotlin.math.abs(band.gainDb) > 0.05f) band.gainDb else 0f
                    val eqBand = DynamicsProcessing.EqBand(true, band.freqHz, gain)
                    engine.setPreEqBandByChannelIndex(ch, idx, eqBand)
                }
            }

            // Soft limiter protection
            if (config.limiterEnabled) {
                val limiter = DynamicsProcessing.Limiter(
                    true,
                    true,
                    0,
                    1.0f,
                    60.0f,
                    4.0f,
                    -0.8f,
                    0.0f
                )
                engine.setLimiterAllChannelsTo(limiter)
            }

            _dspActive.value = shouldBoost
            true
        } catch (_: Throwable) {
            _dspActive.value = false
            false
        }
    }

    fun startVisualizer(hasRecordAudioPermission: Boolean) {
        if (!hasRecordAudioPermission) {
            stopVisualizer()
            return
        }
        val session = _sessionId.value
        if (session <= 0) return
        if (visualizer != null && attachedVisSession == session) {
            try {
                visualizer?.enabled = true
                _visualizerActive.value = true
            } catch (_: Throwable) {}
            return
        }
        stopVisualizer()
        try {
            val sizeRange = Visualizer.getCaptureSizeRange()
            val captureSize = min(sizeRange[1], max(sizeRange[0], 512))
            val vis = Visualizer(session).apply {
                this.captureSize = captureSize
                setDataCaptureListener(object : Visualizer.OnDataCaptureListener {
                    override fun onWaveFormDataCapture(
                        v: Visualizer?,
                        waveform: ByteArray?,
                        samplingRate: Int
                    ) = Unit

                    override fun onFftDataCapture(
                        v: Visualizer?,
                        fft: ByteArray?,
                        samplingRate: Int
                    ) {
                        if (fft == null || fft.size < 8) return
                        processFft(fft)
                    }
                }, Visualizer.getMaxCaptureRate() / 2, false, true)
                enabled = true
            }
            visualizer = vis
            attachedVisSession = session
            _visualizerActive.value = true
        } catch (_: Throwable) {
            _visualizerActive.value = false
        }
    }

    private fun processFft(fft: ByteArray) {
        val bins = fft.size / 2
        val maxBars = smoothedBars.size

        var bassSum = 0f
        var midSum = 0f
        var highSum = 0f

        for (i in 0 until maxBars) {
            // Logarithmic grouping so low bass isn't squished into 1 bar
            val startRatio = (i.toFloat() / maxBars).let { it * it }
            val endRatio = ((i + 1).toFloat() / maxBars).let { it * it }
            val startBin = max(1, (startRatio * bins * 0.72f).toInt())
            val endBin = max(startBin + 1, min(bins - 1, (endRatio * bins * 0.72f).toInt()))

            var peak = 0f
            for (b in startBin until endBin) {
                val idx = b * 2
                if (idx + 1 < fft.size) {
                    val re = fft[idx].toFloat()
                    val im = fft[idx + 1].toFloat()
                    val mag = hypot(re, im)
                    if (mag > peak) peak = mag
                }
            }
            val norm = (peak / 95f).coerceIn(0f, 1f)
            val prev = smoothedBars[i]
            // Fast attack, smooth decay
            val next = if (norm > prev) prev * 0.35f + norm * 0.65f else prev * 0.78f + norm * 0.22f
            smoothedBars[i] = next

            when {
                i < 5 -> bassSum += next
                i < 15 -> midSum += next
                else -> highSum += next
            }
        }

        val bass = (bassSum / 5f).coerceIn(0f, 1f)
        val mid = (midSum / 10f).coerceIn(0f, 1f)
        val high = (highSum / 9f).coerceIn(0f, 1f)

        smoothBass = if (bass > smoothBass) smoothBass * 0.3f + bass * 0.7f else smoothBass * 0.84f + bass * 0.16f
        smoothMid = if (mid > smoothMid) smoothMid * 0.35f + mid * 0.65f else smoothMid * 0.86f + mid * 0.14f
        smoothHigh = if (high > smoothHigh) smoothHigh * 0.4f + high * 0.6f else smoothHigh * 0.86f + high * 0.14f

        _fftBars.value = smoothedBars.copyOf()
        _bassEnergy.value = smoothBass
        _midEnergy.value = smoothMid
        _highEnergy.value = smoothHigh
    }

    fun decayWhenPaused() {
        for (i in smoothedBars.indices) {
            smoothedBars[i] *= 0.82f
            if (smoothedBars[i] < 0.01f) smoothedBars[i] = 0f
        }
        smoothBass *= 0.82f
        smoothMid *= 0.82f
        smoothHigh *= 0.82f
        _fftBars.value = smoothedBars.copyOf()
        _bassEnergy.value = smoothBass
        _midEnergy.value = smoothMid
        _highEnergy.value = smoothHigh
    }

    fun stopVisualizer() {
        try {
            visualizer?.enabled = false
            visualizer?.release()
        } catch (_: Throwable) {}
        visualizer = null
        attachedVisSession = -1
        _visualizerActive.value = false
    }

    fun releaseDsp() {
        try {
            dp?.release()
        } catch (_: Throwable) {}
        dp = null
        attachedDpSession = -1
        _dspActive.value = false
    }

    private fun linearToDb(linear: Float): Float {
        return (20.0 * kotlin.math.log10(linear.coerceAtLeast(0.01f).toDouble())).toFloat().coerceIn(-12f, 6f)
    }
}
