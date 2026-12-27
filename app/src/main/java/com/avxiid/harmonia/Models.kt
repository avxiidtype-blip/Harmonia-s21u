package com.avxiid.harmonia

import android.net.Uri
import android.os.Build

data class AudioTrack(
    val id: Long,
    val title: String,
    val artist: String,
    val durationMs: Long,
    val uri: Uri,
    val ext: String,
    val isFavorite: Boolean = false
) {
    val qualityLabel: String
        get() = when (ext.uppercase()) {
            "FLAC", "WAV", "ALAC", "AIFF" -> "${ext.uppercase()} · LOSSLESS"
            "AAC", "WMA" -> "${ext.uppercase()} · LOW QUALITY"
            else -> "${ext.uppercase()} · LOSSY"
        }

    val isLossless: Boolean
        get() = ext.uppercase() in setOf("FLAC", "WAV", "ALAC", "AIFF")
}

data class DevicePreset(
    val id: String,
    val name: String,
    val meta: String,
    val preampDb: Float,
    val bandGains: FloatArray
)

object DevicePresets {
    val S21U_WARM_BASS = DevicePreset(
        id = "s21u",
        name = "Galaxy S21 Ultra (Warm Bass)",
        meta = "No Root · DynamicsProcessing · 80 Hz HPF + Punch 135 Hz",
        preampDb = -2.0f,
        bandGains = floatArrayOf(-2.0f, 4.5f, 2.0f, -2.0f, -1.0f, 2.0f)
    )
    val REDMI_BUDS_5_PRO = DevicePreset(
        id = "redmi",
        name = "Redmi Buds 5 Pro (LDAC)",
        meta = "LDAC · 24-bit / 96 kHz · Dual Coaxial",
        preampDb = -1.0f,
        bandGains = floatArrayOf(-1.5f, 1.5f, -0.5f, 1.5f, -2.0f, 2.5f)
    )
    val EDIFIER_W820NB_PLUS = DevicePreset(
        id = "edifier",
        name = "Edifier W820NB Plus (LDAC)",
        meta = "LDAC · 24-bit / 96 kHz · 40mm Dynamic",
        preampDb = -1.0f,
        bandGains = floatArrayOf(1.5f, -2.0f, 0.5f, 2.5f, 1.0f, 3.0f)
    )
    val FLAT = DevicePreset(
        id = "flat",
        name = "Flat / Bypass",
        meta = "Unprocessed clean output",
        preampDb = 0f,
        bandGains = floatArrayOf(0f, 0f, 0f, 0f, 0f, 0f)
    )
    val ALL = listOf(S21U_WARM_BASS, REDMI_BUDS_5_PRO, EDIFIER_W820NB_PLUS, FLAT)
}

fun friendlyDeviceName(): String {
    val m = Build.MODEL ?: "Android Device"
    return when {
        m.startsWith("SM-G998", true) -> "Galaxy S21 Ultra"
        m.startsWith("SM-G996", true) -> "Galaxy S21+"
        m.startsWith("SM-G991", true) -> "Galaxy S21"
        m.startsWith("SM-S908", true) -> "Galaxy S22 Ultra"
        m.startsWith("SM-S918", true) -> "Galaxy S23 Ultra"
        m.startsWith("SM-S928", true) -> "Galaxy S24 Ultra"
        else -> m
    }
}
