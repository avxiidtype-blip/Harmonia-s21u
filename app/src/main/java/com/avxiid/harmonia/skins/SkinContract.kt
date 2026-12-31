package com.avxiid.harmonia.skins

import android.content.Context
import android.graphics.Bitmap
import android.media.AudioManager
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.avxiid.harmonia.AppLang
import com.avxiid.harmonia.AudioTrack

/**
 * Isolated skin identifiers. Default is HARMONIA (original matte grainy player).
 */
enum class HarmoniaSkin(
    val id: String,
    val label: String,
    val descRu: String,
    val descUk: String,
    val descEn: String,
    val allowsMaterialYou: Boolean
) {
    HARMONIA(
        "harmonia",
        "Harmonia",
        "Эталонный матовый плеер с волной лайка",
        "Еталонний матовий плеєр із хвилею лайку",
        "Signature matte player & liquid heart wave",
        allowsMaterialYou = true
    ),
    IMMERSED(
        "immersed",
        "Immersed",
        "Полноэкранная обложка, чистый список, без Material You",
        "Повноекранна обкладинка, чистий список, без Material You",
        "Full-bleed dissolving cover & clean list (no Material You)",
        allowsMaterialYou = false
    ),
    MATERIAL_EXPRESSIVE(
        "material_exp",
        "Material Expressive",
        "Живая M3-волна, морф Play/Pause, крупные карточки",
        "Жива M3-хвиля, морф Play/Pause, великі картки",
        "Live M3 wave, morphing Play/Pause & bold cards",
        allowsMaterialYou = true
    ),
    RETRO_CLASSIC(
        "retro",
        "Retro Classic",
        "Олдскул белый/синий, плоский список с нотами, без Material You",
        "Олдскул білий/синій, плаский список із нотами, без Material You",
        "Classic flat white/blue, note list & speed control (no Material You)",
        allowsMaterialYou = false
    ),
    CRIMSON_SPIRIT(
        "crimson_spirit",
        "Crimson Spirit",
        "Эксклюзивный 2D-стиль: призрак, надгробия, бабочки и светлячки",
        "Ексклюзивний 2D-стиль: привид, надгробки, метелики та світлячки",
        "Exclusive 2D style: ghost seek, tombstones, butterflies & fireflies",
        allowsMaterialYou = false
    )
}

/**
 * Safe immutable contract passed to every isolated full-player skin.
 * Skins never touch ExoPlayer, DSP, or MediaScanner directly.
 */
data class PlayerSkinState(
    val track: AudioTrack,
    val bitmap: Bitmap?,
    val isPlaying: Boolean,
    val isFavorite: Boolean,
    val shuffleEnabled: Boolean,
    val repeatEnabled: Boolean,
    val positionProvider: () -> Long,
    val durationMs: Long,
    val speed: Float,
    val accent: Color,
    val isDark: Boolean,
    val lang: AppLang,
    val onSeekTo: (Long) -> Unit,
    val onTogglePlay: () -> Unit,
    val onNext: () -> Unit,
    val onPrev: () -> Unit,
    val onToggleShuffle: () -> Unit,
    val onToggleRepeat: () -> Unit,
    val onToggleFavorite: () -> Unit,
    val onCollapse: () -> Unit,
    val onCycleSpeed: () -> Unit = {}
)

/**
 * Reads and sets Android media volume cleanly for skins that include a volume slider.
 */
fun getMediaVolumeFraction(context: Context): Float {
    val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return 0.5f
    val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
    return am.getStreamVolume(AudioManager.STREAM_MUSIC).toFloat() / max
}

fun setMediaVolumeFraction(context: Context, fraction: Float) {
    val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
    val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
    val target = (fraction.coerceIn(0f, 1f) * max).toInt()
    try { am.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0) } catch (_: Throwable) {}
}

fun formatSkinTime(ms: Long): String {
    val safe = ms.coerceAtLeast(0L) / 1000L
    return "%d:%02d".format(safe / 60L, safe % 60L)
}
