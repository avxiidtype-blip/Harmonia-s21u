package com.avxiid.harmonia

import androidx.media3.common.C
import androidx.media3.common.audio.AudioProcessor
import androidx.media3.common.audio.BaseAudioProcessor
import androidx.media3.common.util.UnstableApi
import java.nio.ByteBuffer
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tanh

enum class HarmoniaReverbPreset(val labelRu: String, val labelUk: String, val labelEn: String, val feedback: Float, val damp: Float) {
    ROOM("Комната", "Кімната", "Room", 0.68f, 0.44f),
    STUDIO("Студия", "Студія", "Studio", 0.76f, 0.32f),
    HALL("Зал", "Зал", "Hall", 0.84f, 0.24f)
}

@OptIn(UnstableApi::class)
class HarmoniaAudioProcessor : BaseAudioProcessor() {

    @Volatile var enabled: Boolean = false
    @Volatile var preampDb: Float = -2.0f
    @Volatile var subBassDb: Float = 0f
    @Volatile var warmth: Float = 0f
    @Volatile var stereoWidth: Float = 0f
    @Volatile var crossfeed: Float = 0f
    @Volatile var reverbMix: Float = 0f
    @Volatile var reverbPreset: HarmoniaReverbPreset = HarmoniaReverbPreset.STUDIO
    @Volatile var loudnessEnabled: Boolean = false
    @Volatile var monoEnabled: Boolean = false
    @Volatile var swapChannels: Boolean = false
    @Volatile var reverbHpfHz: Float = 180f
    @Volatile var fadeInMs: Float = 120f

    private var sampleRate: Int = 44100
    private var encoding: Int = C.ENCODING_PCM_16BIT

    private var lsB0 = 1.0; private var lsB1 = 0.0; private var lsB2 = 0.0; private var lsA1 = 0.0; private var lsA2 = 0.0
    private var lsZ1L = 0.0; private var lsZ2L = 0.0; private var lsZ1R = 0.0; private var lsZ2R = 0.0
    private var hsB0 = 1.0; private var hsB1 = 0.0; private var hsB2 = 0.0; private var hsA1 = 0.0; private var hsA2 = 0.0
    private var hsZ1L = 0.0; private var hsZ2L = 0.0; private var hsZ1R = 0.0; private var hsZ2R = 0.0

    // Cached scalar gains so pow()/tanh() aren't recomputed every audio buffer
    private var cachedPreampKey = Float.NaN
    private var cachedPreamp = 1f
    private var cachedWarmKey = Float.NaN
    private var cachedWarmDrive = 1f
    private var cachedWarmNorm = 1f

    private var lastSubGain = -999f
    private var lastLoudness = false

    private var cfCoeff = 0.9f
    private var cfL = 0f
    private var cfR = 0f

    // 180 Hz one-pole HPF state before reverb so sub-bass stays punchy and clean
    private var revHpfCoeff = 0.97f
    private var lastRevHpfHz = -1f
    private var lastFadeMs = -1f
    private var revHpfPrevIn = 0f
    private var revHpfPrevOut = 0f

    @Volatile private var fadeGain = 1f
    private var fadeStep = 0.0002f

    private var combL: Array<FloatArray> = emptyArray()
    private var combR: Array<FloatArray> = emptyArray()
    private var combIdxL = IntArray(4)
    private var combIdxR = IntArray(4)
    private var combFilterL = FloatArray(4)
    private var combFilterR = FloatArray(4)
    private var apL: Array<FloatArray> = emptyArray()
    private var apR: Array<FloatArray> = emptyArray()
    private var apIdxL = IntArray(2)
    private var apIdxR = IntArray(2)

    fun triggerFadeIn() {
        fadeGain = 0.02f
    }

    override fun onConfigure(inputAudioFormat: AudioProcessor.AudioFormat): AudioProcessor.AudioFormat {
        val enc = inputAudioFormat.encoding
        if (inputAudioFormat.channelCount != 2 || (enc != C.ENCODING_PCM_16BIT && enc != C.ENCODING_PCM_FLOAT)) {
            return AudioProcessor.AudioFormat.NOT_SET
        }
        sampleRate = inputAudioFormat.sampleRate.coerceAtLeast(8000)
        encoding = enc
        cfCoeff = exp(-2.0 * PI * 700.0 / sampleRate).toFloat()
        revHpfCoeff = exp(-2.0 * PI * 180.0 / sampleRate).toFloat()
        fadeStep = 1f / (sampleRate * 0.12f).coerceAtLeast(1f)
        allocateReverbBuffers()
        lastSubGain = -999f
        cachedPreampKey = Float.NaN
        lastRevHpfHz = -1f
        lastFadeMs = -1f
        updateFiltersIfNeeded()
        return inputAudioFormat
    }

    private fun allocateReverbBuffers() {
        val scale = sampleRate / 44100.0
        val baseCombs = intArrayOf(1116, 1188, 1277, 1356)
        val baseAps = intArrayOf(556, 441)
        combL = Array(4) { i -> FloatArray((baseCombs[i] * scale).toInt().coerceAtLeast(64)) }
        combR = Array(4) { i -> FloatArray(((baseCombs[i] + 23) * scale).toInt().coerceAtLeast(64)) }
        apL = Array(2) { i -> FloatArray((baseAps[i] * scale).toInt().coerceAtLeast(32)) }
        apR = Array(2) { i -> FloatArray(((baseAps[i] + 23) * scale).toInt().coerceAtLeast(32)) }
        combIdxL = IntArray(4); combIdxR = IntArray(4)
        combFilterL = FloatArray(4); combFilterR = FloatArray(4)
        apIdxL = IntArray(2); apIdxR = IntArray(2)
    }

    private fun updateFiltersIfNeeded() {
        val effectiveSub = (subBassDb + if (loudnessEnabled) 2.2f else 0f).coerceIn(0f, 10f)
        if (effectiveSub != lastSubGain) {
            lastSubGain = effectiveSub
            val A = 10.0.pow(effectiveSub / 40.0)
            val w0 = 2.0 * PI * 85.0 / sampleRate
            val cosW = cos(w0)
            val alpha = sin(w0) / (2.0 * 0.7071)
            val twoSqrtAAlpha = 2.0 * sqrt(A) * alpha
            val a0 = (A + 1.0) + (A - 1.0) * cosW + twoSqrtAAlpha
            lsB0 = (A * ((A + 1.0) - (A - 1.0) * cosW + twoSqrtAAlpha)) / a0
            lsB1 = (2.0 * A * ((A - 1.0) - (A + 1.0) * cosW)) / a0
            lsB2 = (A * ((A + 1.0) - (A - 1.0) * cosW - twoSqrtAAlpha)) / a0
            lsA1 = (-2.0 * ((A - 1.0) + (A + 1.0) * cosW)) / a0
            lsA2 = ((A + 1.0) + (A - 1.0) * cosW - twoSqrtAAlpha) / a0
        }
        if (loudnessEnabled != lastLoudness) {
            lastLoudness = loudnessEnabled
            val gainDb = if (loudnessEnabled) 2.0 else 0.0
            val A = 10.0.pow(gainDb / 40.0)
            val w0 = 2.0 * PI * 9800.0 / sampleRate
            val cosW = cos(w0)
            val alpha = sin(w0) / (2.0 * 0.7071)
            val twoSqrtAAlpha = 2.0 * sqrt(A) * alpha
            val a0 = (A + 1.0) - (A - 1.0) * cosW + twoSqrtAAlpha
            hsB0 = (A * ((A + 1.0) + (A - 1.0) * cosW + twoSqrtAAlpha)) / a0
            hsB1 = (-2.0 * A * ((A - 1.0) + (A + 1.0) * cosW)) / a0
            hsB2 = (A * ((A + 1.0) + (A - 1.0) * cosW - twoSqrtAAlpha)) / a0
            hsA1 = (2.0 * ((A - 1.0) - (A + 1.0) * cosW)) / a0
            hsA2 = ((A + 1.0) - (A - 1.0) * cosW - twoSqrtAAlpha) / a0
        }
    }

    private fun softLimit(x: Float): Float {
        val ax = abs(x)
        if (ax <= 0.84f) return x
        val sign = if (x >= 0f) 1f else -1f
        val excess = (ax - 0.84f) / 0.16f
        return sign * (0.84f + 0.15f * tanh(excess.toDouble()).toFloat())
    }

    override fun queueInput(inputBuffer: ByteBuffer) {
        val pos = inputBuffer.position()
        val limit = inputBuffer.limit()
        val remaining = limit - pos
        if (remaining <= 0) return

        val out = replaceOutputBuffer(remaining)
        if (!enabled && fadeGain >= 0.999f) {
            out.put(inputBuffer)
            out.flip()
            return
        }

        lastRevHpfHz = -1f
        lastFadeMs = -1f
        val targetHpf = reverbHpfHz
        if (targetHpf != lastRevHpfHz) {
            lastRevHpfHz = targetHpf
            revHpfCoeff = if (targetHpf > 1f) exp(-2.0 * PI * targetHpf.toDouble() / sampleRate).toFloat() else 0f
        }
        val targetFade = fadeInMs.coerceIn(0f, 1000f)
        if (targetFade != lastFadeMs) {
            lastFadeMs = targetFade
            fadeStep = if (targetFade < 5f) 1f else 1f / (sampleRate * (targetFade / 1000f)).coerceAtLeast(1f)
        }
        updateFiltersIfNeeded()
        val autoHeadroomDb = -((subBassDb * 0.42f) + (if (loudnessEnabled) 1.8f else 0f) + (warmth * 1.2f))
        val effectivePreampDb = (preampDb + autoHeadroomDb).coerceIn(-16f, 2f)
        if (effectivePreampDb != cachedPreampKey) {
            cachedPreampKey = effectivePreampDb
            cachedPreamp = 10.0.pow(effectivePreampDb / 20.0).toFloat()
        }
        val warm = if (enabled) warmth else 0f
        if (warm != cachedWarmKey) {
            cachedWarmKey = warm
            cachedWarmDrive = 1f + warm * 1.25f
            cachedWarmNorm = if (warm > 0.01f) tanh(cachedWarmDrive.toDouble()).toFloat() else 1f
        }

        val preamp = if (enabled) cachedPreamp else 1f
        val subActive = enabled && (subBassDb > 0.05f || loudnessEnabled)
        val loudActive = enabled && loudnessEnabled
        val width = if (enabled) stereoWidth else 0f
        val cf = if (enabled) crossfeed else 0f
        val revMix = if (enabled) reverbMix else 0f
        val revPreset = reverbPreset
        val fb = revPreset.feedback
        val damp = revPreset.damp
        val invDamp = 1f - damp
        val doSwap = enabled && swapChannels
        val doMono = enabled && monoEnabled
        val warmDrive = cachedWarmDrive
        val warmNorm = cachedWarmNorm

        val bytesPerFrame = if (encoding == C.ENCODING_PCM_16BIT) 4 else 8
        val frames = remaining / bytesPerFrame

        for (f in 0 until frames) {
            var l: Float
            var r: Float
            if (encoding == C.ENCODING_PCM_16BIT) {
                l = inputBuffer.short / 32768f
                r = inputBuffer.short / 32768f
            } else {
                l = inputBuffer.float
                r = inputBuffer.float
            }

            if (enabled) {
                l *= preamp
                r *= preamp

                if (doSwap) { val tmp = l; l = r; r = tmp }
                if (doMono) { val m = (l + r) * 0.5f; l = m; r = m }

                if (subActive) {
                    val outL = lsB0 * l + lsZ1L
                    lsZ1L = lsB1 * l - lsA1 * outL + lsZ2L
                    lsZ2L = lsB2 * l - lsA2 * outL
                    l = outL.toFloat()

                    val outR = lsB0 * r + lsZ1R
                    lsZ1R = lsB1 * r - lsA1 * outR + lsZ2R
                    lsZ2R = lsB2 * r - lsA2 * outR
                    r = outR.toFloat()
                }
                if (loudActive) {
                    val outL = hsB0 * l + hsZ1L
                    hsZ1L = hsB1 * l - hsA1 * outL + hsZ2L
                    hsZ2L = hsB2 * l - hsA2 * outL
                    l = outL.toFloat()

                    val outR = hsB0 * r + hsZ1R
                    hsZ1R = hsB1 * r - hsA1 * outR + hsZ2R
                    hsZ2R = hsB2 * r - hsA2 * outR
                    r = outR.toFloat()
                }
                if (cf > 0.01f) {
                    cfL = cfCoeff * cfL + (1f - cfCoeff) * r
                    cfR = cfCoeff * cfR + (1f - cfCoeff) * l
                    val mix = cf * 0.34f
                    l = l * (1f - mix) + cfL * mix
                    r = r * (1f - mix) + cfR * mix
                }
                if (width > 0.01f) {
                    val mid = (l + r) * 0.5f
                    val side = (l - r) * 0.5f * (1f + width * 1.15f)
                    l = mid + side
                    r = mid - side
                }
                if (revMix > 0.01f && combL.isNotEmpty()) {
                    // Clean 180 Hz HPF keeps reverb airy without muddying sub-bass
                    val rawMono = (l + r) * 0.22f
                    val hpfOut = if (revHpfCoeff > 0.01f) revHpfCoeff * (revHpfPrevOut + rawMono - revHpfPrevIn) else rawMono
                    revHpfPrevIn = rawMono
                    revHpfPrevOut = hpfOut
                    val revIn = hpfOut

                    var accL = 0f; var accR = 0f
                    for (c in 0 until 4) {
                        val bL = combL[c]; val iL = combIdxL[c]; val oL = bL[iL]
                        combFilterL[c] = oL * invDamp + combFilterL[c] * damp
                        bL[iL] = revIn + combFilterL[c] * fb
                        combIdxL[c] = if (iL + 1 >= bL.size) 0 else iL + 1
                        accL += oL

                        val bR = combR[c]; val iR = combIdxR[c]; val oR = bR[iR]
                        combFilterR[c] = oR * invDamp + combFilterR[c] * damp
                        bR[iR] = revIn + combFilterR[c] * fb
                        combIdxR[c] = if (iR + 1 >= bR.size) 0 else iR + 1
                        accR += oR
                    }
                    accL *= 0.25f; accR *= 0.25f
                    for (a in 0 until 2) {
                        val bL = apL[a]; val iL = apIdxL[a]; val bufL = bL[iL]
                        val yL = -accL + bufL
                        bL[iL] = accL + bufL * 0.5f
                        apIdxL[a] = if (iL + 1 >= bL.size) 0 else iL + 1
                        accL = yL

                        val bR = apR[a]; val iR = apIdxR[a]; val bufR = bR[iR]
                        val yR = -accR + bufR
                        bR[iR] = accR + bufR * 0.5f
                        apIdxR[a] = if (iR + 1 >= bR.size) 0 else iR + 1
                        accR = yR
                    }
                    l = l * (1f - revMix * 0.30f) + accL * (revMix * 0.50f)
                    r = r * (1f - revMix * 0.30f) + accR * (revMix * 0.50f)
                }
                if (warm > 0.01f) {
                    l = (1f - warm) * l + warm * (tanh((l * warmDrive).toDouble()).toFloat() / warmNorm)
                    r = (1f - warm) * r + warm * (tanh((r * warmDrive).toDouble()).toFloat() / warmNorm)
                }
                l = softLimit(l)
                r = softLimit(r)
            }

            if (fadeGain < 1f) {
                l *= fadeGain
                r *= fadeGain
                fadeGain = (fadeGain + fadeStep).coerceAtMost(1f)
            }

            if (encoding == C.ENCODING_PCM_16BIT) {
                out.putShort((l.coerceIn(-0.999f, 0.999f) * 32767f).toInt().toShort())
                out.putShort((r.coerceIn(-0.999f, 0.999f) * 32767f).toInt().toShort())
            } else {
                out.putFloat(l.coerceIn(-0.999f, 0.999f))
                out.putFloat(r.coerceIn(-0.999f, 0.999f))
            }
        }
        if (inputBuffer.hasRemaining()) out.put(inputBuffer)
        out.flip()
    }

    override fun onFlush() {
        lsZ1L = 0.0; lsZ2L = 0.0; lsZ1R = 0.0; lsZ2R = 0.0
        hsZ1L = 0.0; hsZ2L = 0.0; hsZ1R = 0.0; hsZ2R = 0.0
        cfL = 0f; cfR = 0f
        revHpfPrevIn = 0f; revHpfPrevOut = 0f
        combL.forEach { it.fill(0f) }; combR.forEach { it.fill(0f) }
        apL.forEach { it.fill(0f) }; apR.forEach { it.fill(0f) }
        combFilterL.fill(0f); combFilterR.fill(0f)
    }

    override fun onReset() {
        onFlush()
        fadeGain = 1f
    }
}
