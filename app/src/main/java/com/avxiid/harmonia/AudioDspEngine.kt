package com.avxiid.harmonia

import android.media.audiofx.DynamicsProcessing

class AudioDspEngine {
    private var processor: DynamicsProcessing? = null
    private val bandFreqs = floatArrayOf(85f, 135f, 280f, 2100f, 4800f, 10500f)

    fun attachToSession(audioSessionId: Int, preset: DevicePreset, bypass: Boolean) {
        if (audioSessionId == 0) return
        try {
            release()
            val config = DynamicsProcessing.Config.Builder(
                DynamicsProcessing.VARIANT_FAVOR_FREQUENCY_RESOLUTION,
                1,
                true, bandFreqs.size,
                false, 0,
                false, 0,
                true
            ).build()

            val dp = DynamicsProcessing(0, audioSessionId, config)
            dp.setInputGainAllChannelsTo(if (bypass) 0f else preset.preampDb)

            val eq = DynamicsProcessing.Eq(true, true, bandFreqs.size)
            bandFreqs.forEachIndexed { idx, freq ->
                eq.setBand(
                    idx,
                    DynamicsProcessing.EqBand(true, freq, if (bypass) 0f else preset.bandGains[idx])
                )
            }
            dp.setPreEqAllChannelsTo(eq)

            val limiter = DynamicsProcessing.Limiter(
                !bypass, !bypass, 0, 2f, 45f, 12f, -1.5f, 0f
            )
            dp.setLimiterAllChannelsTo(limiter)
            dp.enabled = !bypass
            processor = dp
        } catch (_: Throwable) { }
    }

    fun release() {
        try { processor?.release() } catch (_: Throwable) { }
        processor = null
    }
}
