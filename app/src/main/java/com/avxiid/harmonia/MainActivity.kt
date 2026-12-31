package com.avxiid.harmonia

import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import android.app.Activity

import androidx.compose.material.icons.rounded.Lock

import androidx.compose.material3.Surface

import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import com.avxiid.harmonia.skins.*

import android.Manifest
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.media.AudioDeviceCallback
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.os.Build
import android.os.Bundle
import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.toArgb
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.Density
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.MoreExecutors
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.haze
import dev.chrisbanes.haze.hazeChild
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

private val AccentSwatches = listOf(
    Color(0xFF7C3AED), Color(0xFF6366F1), Color(0xFF38BDF8), Color(0xFF22D3EE),
    Color(0xFF14B8A6), Color(0xFF34D399), Color(0xFF84CC16), Color(0xFFF59E0B),
    Color(0xFFF97316), Color(0xFFFB7185), Color(0xFFEC4899), Color(0xFF94A3B8)
)

private val HarmoniaTypography = Typography(
    displaySmall = TextStyle(fontSize = 28.sp, fontWeight = FontWeight.Black, letterSpacing = (-0.5).sp),
    headlineSmall = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.3).sp),
    titleLarge = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.ExtraBold),
    titleMedium = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Bold),
    titleSmall = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Bold),
    bodyLarge = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.SemiBold),
    bodyMedium = TextStyle(fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold),
    bodySmall = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Bold),
    labelLarge = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.ExtraBold),
    labelMedium = TextStyle(fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold),
    labelSmall = TextStyle(fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold)
)


private fun buildTypography(preset: FontPreset): Typography {
    val fam = when (preset) {
        FontPreset.SERIF, FontPreset.ITALIC, FontPreset.CONTRAST -> FontFamily.Serif
        FontPreset.MONO -> FontFamily.Monospace
        else -> FontFamily.SansSerif
    }
    val wBoost = when (preset) {
        FontPreset.HEAVY, FontPreset.COMPACT_BOLD -> FontWeight.Black
        FontPreset.AIRY, FontPreset.THIN -> FontWeight.Light
        else -> FontWeight.Bold
    }
    val track = when (preset) {
        FontPreset.WIDE -> 1.1.sp
        FontPreset.COMPACT_BOLD -> (-0.6).sp
        FontPreset.MONO -> 0.2.sp
        else -> 0.sp
    }
    val style = if (preset == FontPreset.ITALIC) FontStyle.Italic else FontStyle.Normal
    return Typography(
        displaySmall = TextStyle(fontFamily = fam, fontStyle = style, fontSize = 28.sp, fontWeight = if (preset == FontPreset.THIN) FontWeight.Normal else FontWeight.Black, letterSpacing = (track.value - 0.5f).sp),
        headlineSmall = TextStyle(fontFamily = fam, fontStyle = style, fontSize = 22.sp, fontWeight = wBoost, letterSpacing = (track.value - 0.3f).sp),
        titleLarge = TextStyle(fontFamily = fam, fontStyle = style, fontSize = 20.sp, fontWeight = wBoost, letterSpacing = track),
        titleMedium = TextStyle(fontFamily = fam, fontStyle = style, fontSize = 16.sp, fontWeight = wBoost, letterSpacing = track),
        titleSmall = TextStyle(fontFamily = fam, fontStyle = style, fontSize = 14.sp, fontWeight = wBoost, letterSpacing = track),
        bodyLarge = TextStyle(fontFamily = fam, fontStyle = style, fontSize = 15.sp, fontWeight = if (preset == FontPreset.AIRY || preset == FontPreset.THIN) FontWeight.Normal else FontWeight.SemiBold, letterSpacing = track),
        bodyMedium = TextStyle(fontFamily = fam, fontStyle = style, fontSize = 13.5.sp, fontWeight = if (preset == FontPreset.AIRY || preset == FontPreset.THIN) FontWeight.Normal else FontWeight.SemiBold, letterSpacing = track),
        bodySmall = TextStyle(fontFamily = fam, fontStyle = style, fontSize = 12.sp, fontWeight = FontWeight.Medium, letterSpacing = track),
        labelLarge = TextStyle(fontFamily = fam, fontStyle = style, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = track),
        labelMedium = TextStyle(fontFamily = fam, fontStyle = style, fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = track),
        labelSmall = TextStyle(fontFamily = fam, fontStyle = style, fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = track)
    )
}

object HarmoniaPrefs {
    private const val PREF_NAME = "harmonia_prefs_v7"
    fun prefs(context: Context) = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    fun saveFavorites(context: Context, ids: Set<Long>) { prefs(context).edit().putStringSet("fav_ids", ids.map { it.toString() }.toSet()).apply() }
    fun loadFavorites(context: Context): Set<Long> = prefs(context).getStringSet("fav_ids", emptySet())?.mapNotNull { it.toLongOrNull() }?.toSet() ?: emptySet()
    fun saveEqBands(context: Context, profileId: String, bands: List<EqBand>) { prefs(context).edit().putString("eq_gains_$profileId", bands.joinToString(",") { it.gainDb.toString() }).apply() }
    fun loadEqBandsForProfile(context: Context, profile: OutputProfile): List<EqBand> {
        val defaults = when (profile) { OutputProfile.REDMI_BUDS -> redmiBudsBands(); OutputProfile.EDIFIER -> edifierBands(); else -> defaultS21UltraBands() }
        val raw = prefs(context).getString("eq_gains_${profile.id}", null) ?: return defaults
        val parsed = raw.split(",").mapNotNull { it.toFloatOrNull() }
        return if (parsed.size == defaults.size) defaults.mapIndexed { i, b -> b.copy(gainDb = parsed[i].coerceIn(-6f, 6f)) } else defaults
    }
    fun saveEngineForProfile(context: Context, profileId: String, st: HarmoniaEngineState) {
        val k = "eng_${profileId}_"
        prefs(context).edit()
            .putBoolean("${k}on", st.enabled).putString("${k}preset", st.preset.id)
            .putFloat("${k}preamp", st.preampDb).putFloat("${k}sub", st.subBassDb)
            .putFloat("${k}warm", st.warmth).putFloat("${k}width", st.stereoWidth)
            .putFloat("${k}cf", st.crossfeed).putFloat("${k}rev", st.reverbMix)
            .putString("${k}rev_p", st.reverbPreset.name).putBoolean("${k}loud", st.loudnessEnabled)
            .putBoolean("${k}mono", st.monoEnabled).putBoolean("${k}swap", st.swapChannels).putFloat("${k}hpf", st.reverbHpfHz).putFloat("${k}fade", st.fadeInMs)
            .apply()
    }
    fun loadEngineForProfile(context: Context, profileId: String, fallback: HarmoniaEngineState): HarmoniaEngineState {
        val pf = prefs(context); val k = "eng_${profileId}_"
        if (!pf.contains("${k}preamp")) return fallback
        return fallback.copy(
            enabled = pf.getBoolean("${k}on", fallback.enabled),
            preset = HarmoniaEnginePreset.entries.firstOrNull { it.id == pf.getString("${k}preset", fallback.preset.id) } ?: fallback.preset,
            preampDb = pf.getFloat("${k}preamp", fallback.preampDb),
            subBassDb = pf.getFloat("${k}sub", fallback.subBassDb),
            warmth = pf.getFloat("${k}warm", fallback.warmth),
            stereoWidth = pf.getFloat("${k}width", fallback.stereoWidth),
            crossfeed = pf.getFloat("${k}cf", fallback.crossfeed),
            reverbMix = pf.getFloat("${k}rev", fallback.reverbMix),
            reverbPreset = HarmoniaReverbPreset.entries.firstOrNull { it.name == pf.getString("${k}rev_p", fallback.reverbPreset.name) } ?: fallback.reverbPreset,
            loudnessEnabled = pf.getBoolean("${k}loud", fallback.loudnessEnabled),
            monoEnabled = pf.getBoolean("${k}mono", fallback.monoEnabled),
            swapChannels = pf.getBoolean("${k}swap", fallback.swapChannels),
            reverbHpfHz = pf.getFloat("${k}hpf", fallback.reverbHpfHz),
            fadeInMs = pf.getFloat("${k}fade", fallback.fadeInMs)
        )
    }
}

object HarmoniaHaptics {
    private fun vibrator(context: Context): Vibrator =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager).defaultVibrator
        else @Suppress("DEPRECATION") (context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator)

    private fun fire(v: Vibrator, effect: VibrationEffect) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) v.vibrate(effect, VibrationAttributes.Builder().setUsage(VibrationAttributes.USAGE_TOUCH).build())
        else @Suppress("DEPRECATION") v.vibrate(effect)
    }

    fun softSwell(context: Context, level: Int) {
        if (level <= 0) return
        try {
            val v = vibrator(context); if (!v.hasVibrator()) return
            val scale = when (level) { 1 -> 0.34f; 2 -> 0.56f; else -> 0.78f }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && v.areAllPrimitivesSupported(VibrationEffect.Composition.PRIMITIVE_SLOW_RISE)) {
                fire(v, VibrationEffect.startComposition().addPrimitive(VibrationEffect.Composition.PRIMITIVE_SLOW_RISE, scale).compose()); return
            }
            val peak = (108f * scale).toInt().coerceIn(22, 120)
            fire(v, VibrationEffect.createWaveform(longArrayOf(0L, 12L, 16L, 20L, 16L, 12L), intArrayOf(0, (peak * 0.30f).toInt(), (peak * 0.68f).toInt(), peak, (peak * 0.52f).toInt(), (peak * 0.16f).toInt()), -1))
        } catch (_: Throwable) {}
    }

    fun playStyle(context: Context, level: Int, style: HapticStyle) {
        if (level <= 0) return
        when (style) {
            HapticStyle.THUD -> softThud(context, level)
            HapticStyle.VELVET -> softSwell(context, level)
            HapticStyle.DUBSTEP -> softSwell(context, level.coerceAtLeast(2))
            HapticStyle.CRISP -> tick(context, level)
            HapticStyle.HEARTBEAT -> try {
                val v = vibrator(context); if (!v.hasVibrator()) return
                val p = when (level) { 1 -> 95; 2 -> 145; else -> 200 }
                fire(v, VibrationEffect.createWaveform(longArrayOf(0L, 18L, 65L, 26L), intArrayOf(0, p, 0, (p * 0.72f).toInt()), -1))
            } catch (_: Throwable) {}
            HapticStyle.SPRING -> try {
                val v = vibrator(context); if (!v.hasVibrator()) return
                val p = when (level) { 1 -> 80; 2 -> 125; else -> 175 }
                fire(v, VibrationEffect.createWaveform(longArrayOf(0L, 10L, 14L, 18L, 14L), intArrayOf(0, (p * 0.3f).toInt(), p, (p * 0.6f).toInt(), (p * 0.2f).toInt()), -1))
            } catch (_: Throwable) {}
            HapticStyle.SUB_BASS -> try {
                val v = vibrator(context); if (!v.hasVibrator()) return
                val p = when (level) { 1 -> 120; 2 -> 175; else -> 235 }
                fire(v, VibrationEffect.createWaveform(longArrayOf(0L, 38L, 18L, 16L), intArrayOf(0, p, (p * 0.55f).toInt(), (p * 0.2f).toInt()), -1))
            } catch (_: Throwable) {}
            HapticStyle.VINYL -> try {
                val v = vibrator(context); if (!v.hasVibrator()) return
                val p = when (level) { 1 -> 55; 2 -> 85; else -> 120 }
                fire(v, VibrationEffect.createWaveform(longArrayOf(0L, 8L, 12L, 8L, 12L, 8L), intArrayOf(0, p, 0, (p * 0.8f).toInt(), 0, (p * 0.6f).toInt()), -1))
            } catch (_: Throwable) {}
        }
    }

    fun softThud(context: Context, level: Int) {
        if (level <= 0) return
        try {
            val v = vibrator(context); if (!v.hasVibrator()) return
            val scale = when (level) { 1 -> 0.34f; 2 -> 0.56f; else -> 0.78f }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && v.areAllPrimitivesSupported(VibrationEffect.Composition.PRIMITIVE_THUD)) {
                fire(v, VibrationEffect.startComposition().addPrimitive(VibrationEffect.Composition.PRIMITIVE_THUD, scale).compose()); return
            }
            fire(v, VibrationEffect.createOneShot(18L, (72f * scale).toInt().coerceIn(22, 95)))
        } catch (_: Throwable) {}
    }

    fun byStyle(context: Context, level: Int, style: HapticStyle) {
        playStyle(context, level, style)
    }

    fun tick(context: Context, level: Int, heavy: Boolean = false) {
        if (level <= 0) return
        try {
            val v = vibrator(context); if (!v.hasVibrator()) return
            if (heavy) { softSwell(context, level); return }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && v.areAllPrimitivesSupported(VibrationEffect.Composition.PRIMITIVE_LOW_TICK)) {
                val scale = when (level) { 1 -> 0.28f; 2 -> 0.44f; else -> 0.62f }
                fire(v, VibrationEffect.startComposition().addPrimitive(VibrationEffect.Composition.PRIMITIVE_LOW_TICK, scale).compose())
                return
            }
            val effect = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) VibrationEffect.createPredefined(VibrationEffect.EFFECT_TICK) else VibrationEffect.createOneShot(8L, 32)
            fire(v, effect)
        } catch (_: Throwable) {}
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState); enableEdgeToEdge(); setContent { HarmoniaRootApp() }
    }
}

@Composable
private fun effectiveThemeMode(mode: AppThemeMode): AppThemeMode = if (mode == AppThemeMode.AUTO) { if (isSystemInDarkTheme()) AppThemeMode.OLED else AppThemeMode.LIGHT } else mode

@Composable
private fun resolveAccent(effectiveMode: AppThemeMode, index: Int, isPremium: Boolean): Color {
    if (isPremium) {
        return when (effectiveMode) {
            AppThemeMode.OLED, AppThemeMode.TONAL -> Color(0xFFE5BA5C)
            else -> Color(0xFF9C6F1C)
        }
    }
    return if (index == AccentSwatches.lastIndex) when (effectiveMode) { AppThemeMode.OLED, AppThemeMode.TONAL -> Color(0xFFFFFFFF); else -> Color(0xFF141416) } else AccentSwatches[index]
}

private fun safeOn(bg: Color): Color = if (bg.luminance() < 0.45f) Color(0xFFF6F5F8) else Color(0xFF171513)

@Composable
private fun buildColorScheme(effectiveMode: AppThemeMode, accent: Color, isPremium: Boolean) = when (effectiveMode) {
    AppThemeMode.OLED -> {
        val mono = accent == Color(0xFFFFFFFF)
        if (isPremium) {
            darkColorScheme(
                primary = Color(0xFFE5BA5C), onPrimary = Color(0xFF1C1304),
                primaryContainer = Color(0xFF2D220E), onPrimaryContainer = Color(0xFFFFF0C4),
                background = Color(0xFF0A0805), onBackground = Color(0xFFFAF3E0),
                surface = Color(0xFF141008), onSurface = Color(0xFFFAF3E0),
                surfaceVariant = Color(0xFF221B0F), onSurfaceVariant = Color(0xFFCBB991)
            )
        } else if (mono) {
            darkColorScheme(primary = Color.White, onPrimary = Color.Black, primaryContainer = Color(0xFF28282C), onPrimaryContainer = Color(0xFFF5F5F7), background = Color.Black, onBackground = Color(0xFFF5F5F7), surface = Color(0xFF0E0E10), onSurface = Color(0xFFF5F5F7), surfaceVariant = Color(0xFF1B1B1F), onSurfaceVariant = Color(0xFFA8A8B0))
        } else {
            val container = lerp(Color(0xFF121216), accent, 0.28f)
            darkColorScheme(primary = accent, onPrimary = safeOn(accent), primaryContainer = container, onPrimaryContainer = safeOn(container), background = Color.Black, onBackground = Color(0xFFF8F7FC), surface = Color(0xFF0E0E12), onSurface = Color(0xFFF8F7FC), surfaceVariant = Color(0xFF1A1A20), onSurfaceVariant = Color(0xFFB6B6C2))
        }
    }
    AppThemeMode.TONAL -> {
        val mono = accent == Color(0xFFFFFFFF)
        if (isPremium) {
            darkColorScheme(
                primary = Color(0xFFE5BA5C), onPrimary = Color(0xFF1C1304),
                primaryContainer = Color(0xFF332611), onPrimaryContainer = Color(0xFFFFF0C4),
                background = Color(0xFF130F09), onBackground = Color(0xFFFAF3E0),
                surface = Color(0xFF1D170E), onSurface = Color(0xFFFAF3E0),
                surfaceVariant = Color(0xFF2C2314), onSurfaceVariant = Color(0xFFCDBB94)
            )
        } else if (mono) {
            darkColorScheme(primary = Color.White, onPrimary = Color.Black, primaryContainer = Color(0xFF303036), onPrimaryContainer = Color(0xFFF5F5F7), background = Color(0xFF121214), onBackground = Color(0xFFF5F5F7), surface = Color(0xFF1A1A1E), onSurface = Color(0xFFF5F5F7), surfaceVariant = Color(0xFF26262C), onSurfaceVariant = Color(0xFFAEAEB6))
        } else {
            val container = lerp(Color(0xFF1C1C22), accent, 0.30f)
            darkColorScheme(primary = accent, onPrimary = safeOn(accent), primaryContainer = container, onPrimaryContainer = safeOn(container), background = Color(0xFF121216), onBackground = Color(0xFFF6F6F8), surface = Color(0xFF1A1A20), onSurface = Color(0xFFF6F6F8), surfaceVariant = Color(0xFF26262E), onSurfaceVariant = Color(0xFFB8B8C4))
        }
    }
    AppThemeMode.SEPIA -> {
        val container = lerp(Color(0xFFF6EFE4), accent, 0.22f)
        lightColorScheme(primary = accent, onPrimary = safeOn(accent), primaryContainer = container, onPrimaryContainer = safeOn(container), background = Color(0xFFF6EFE4), onBackground = Color(0xFF221813), surface = Color(0xFFFFFAF2), onSurface = Color(0xFF221813), surfaceVariant = Color(0xFFEBE0CE), onSurfaceVariant = Color(0xFF6B5A4E))
    }
    AppThemeMode.TINTED -> {
        val tintBase = if (accent.luminance() < 0.08f) Color(0xFF2C2C34) else accent
        val bg = lerp(Color(0xFFF6F6F8), tintBase, 0.11f)
        val surf = lerp(Color(0xFFFFFFFF), tintBase, 0.07f)
        val surfVar = lerp(Color(0xFFECECF0), tintBase, 0.15f)
        val container = lerp(Color(0xFFF2F2F5), tintBase, 0.26f)
        val onBg = lerp(Color(0xFF19181A), tintBase, 0.10f)
        val onMuted = lerp(Color(0xFF5D5A62), tintBase, 0.18f)
        lightColorScheme(primary = accent, onPrimary = safeOn(accent), primaryContainer = container, onPrimaryContainer = safeOn(container), background = bg, onBackground = onBg, surface = surf, onSurface = onBg, surfaceVariant = surfVar, onSurfaceVariant = onMuted)
    }
    else -> {
        if (isPremium) {
            lightColorScheme(
                primary = Color(0xFF9C6F1C), onPrimary = Color.White,
                primaryContainer = Color(0xFFF3E4BD), onPrimaryContainer = Color(0xFF2C1E05),
                background = Color(0xFFFBF7EC), onBackground = Color(0xFF211808),
                surface = Color(0xFFFFFDF8), onSurface = Color(0xFF211808),
                surfaceVariant = Color(0xFFF0E6CD), onSurfaceVariant = Color(0xFF6D5A35)
            )
        } else {
            val mono = accent == Color(0xFF141416)
            if (mono) {
                lightColorScheme(primary = Color(0xFF141416), onPrimary = Color.White, primaryContainer = Color(0xFFE3E3E7), onPrimaryContainer = Color(0xFF141416), background = Color(0xFFF4F4F6), onBackground = Color(0xFF141416), surface = Color.White, onSurface = Color(0xFF141416), surfaceVariant = Color(0xFFEAEAEF), onSurfaceVariant = Color(0xFF52525B))
            } else {
                val container = lerp(Color(0xFFF5F5F7), accent, 0.20f)
                lightColorScheme(primary = accent, onPrimary = safeOn(accent), primaryContainer = container, onPrimaryContainer = safeOn(container), background = Color(0xFFF5F5F7), onBackground = Color(0xFF141418), surface = Color.White, onSurface = Color(0xFF141418), surfaceVariant = Color(0xFFECECF0), onSurfaceVariant = Color(0xFF52525E))
            }
        }
    }
}

private fun List<AudioTrack>.toMediaItems(): List<MediaItem> = map { t ->
    MediaItem.Builder().setMediaId(t.id.toString()).setUri(t.uri).setMediaMetadata(MediaMetadata.Builder().setTitle(t.title).setArtist(t.artist).build()).build()
}

private fun MediaController.currentMediaIds(): List<String> = List(mediaItemCount) { idx -> getMediaItemAt(idx).mediaId }

@Composable
fun HarmoniaRootApp() {
    val context = LocalContext.current; val scope = rememberCoroutineScope(); val prefs = remember { HarmoniaPrefs.prefs(context) }

    var lang by remember { mutableStateOf(AppLang.entries.firstOrNull { it.code == prefs.getString("lang", "uk") } ?: AppLang.UK) }
    var themeMode by remember { mutableStateOf(AppThemeMode.entries.firstOrNull { it.id == prefs.getString("theme", "auto") } ?: AppThemeMode.AUTO) }
    var accentIndex by remember { mutableIntStateOf(prefs.getInt("accent_idx", AccentSwatches.lastIndex).coerceIn(0, AccentSwatches.lastIndex)) }
    var onboardingDone by remember { mutableStateOf(prefs.getBoolean("onboarding_done_v76", false)) }
    var isFakePremium by remember { mutableStateOf(prefs.getBoolean("fake_premium", false)) }
    var premiumGoldEnabled by remember { mutableStateOf(prefs.getBoolean("premium_gold_on", true)) }
    var useGradientPalette by remember { mutableStateOf(prefs.getBoolean("use_grad_pal", false)) }
    var gradientIndex by remember { mutableIntStateOf(prefs.getInt("grad_idx", 0).coerceIn(0, HarmoniaGradientSwatches.lastIndex)) }
    var showPremiumDialog by remember { mutableStateOf(false) }
    var lockNoticeText by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(lockNoticeText) { if (lockNoticeText != null) { delay(1900L); lockNoticeText = null } }
    var showSplash by remember { mutableStateOf(true) }
    var playerStyle by remember { mutableStateOf(PlayerStyle.entries.firstOrNull { it.id == prefs.getString("player_style", "classic") } ?: PlayerStyle.CLASSIC) }
    var buttonStyle by remember { mutableStateOf(ButtonStyle.entries.firstOrNull { it.id == prefs.getString("btn_style", "expressive") } ?: ButtonStyle.EXPRESSIVE) }
    var seekbarStyle by remember { mutableStateOf(SeekbarStyle.entries.firstOrNull { it.id == prefs.getString("seek_style", "waveform") } ?: SeekbarStyle.WAVEFORM) }
    var blurMode by remember { mutableStateOf(BlurMode.entries.firstOrNull { it.id == prefs.getString("blur_mode", "soft") } ?: BlurMode.SOFT) }
    var animPreset by remember { mutableStateOf(AnimPreset.entries.firstOrNull { it.id == prefs.getString("anim_preset", "spring") } ?: AnimPreset.SPRING) }
    var visMode by remember { mutableStateOf(VisualizerMode.entries.firstOrNull { it.id == prefs.getString("vis_mode", "off") } ?: VisualizerMode.OFF) }
    var outputProfile by remember { mutableStateOf(OutputProfile.entries.firstOrNull { it.id == prefs.getString("output_profile", "s21u") } ?: OutputProfile.S21U_SPEAKERS) }
    var trackSort by remember { mutableStateOf(TrackSort.entries.firstOrNull { it.id == prefs.getString("track_sort", "recent") } ?: TrackSort.RECENT) }
    var hapticLevel by remember { mutableIntStateOf(prefs.getInt("haptic_level", 1)) }
    var hapticStyle by remember { mutableStateOf(HapticStyle.entries.firstOrNull { it.id == prefs.getString("haptic_style", "thud") } ?: HapticStyle.THUD) }
    var blurIntensity by remember { mutableFloatStateOf(prefs.getFloat("blur_dp", 28f)) }
    var grainIntensity by remember { mutableFloatStateOf(prefs.getFloat("grain_lvl", 0.62f)) }
    var beatGradientEnabled by remember { mutableStateOf(prefs.getBoolean("beat_gradient", true)) }
    var warmBassEnabled by remember { mutableStateOf(if (isRealGalaxyS21Ultra()) prefs.getBoolean("warm_bass", false) else false) }
    var stereoBalanceEnabled by remember { mutableStateOf(prefs.getBoolean("stereo_bal_on", false)) }
    var topBalance by remember { mutableFloatStateOf(prefs.getFloat("top_bal", 1.0f)) }
    var bottomBalance by remember { mutableFloatStateOf(prefs.getFloat("bot_bal", 1.0f)) }

    var engineState by remember {
        mutableStateOf(HarmoniaEngineState(
            enabled = prefs.getBoolean("eng_on", false),
            preset = HarmoniaEnginePreset.entries.firstOrNull { it.id == prefs.getString("eng_preset", "flagship") } ?: HarmoniaEnginePreset.FLAGSHIP,
            preampDb = prefs.getFloat("eng_preamp", -1.5f), subBassDb = prefs.getFloat("eng_sub", 4.0f),
            warmth = prefs.getFloat("eng_warm", 0.28f), stereoWidth = prefs.getFloat("eng_width", 0.42f),
            crossfeed = prefs.getFloat("eng_cf", 0.18f), reverbMix = prefs.getFloat("eng_rev", 0.14f),
            reverbPreset = HarmoniaReverbPreset.entries.firstOrNull { it.name == prefs.getString("eng_rev_p", "STUDIO") } ?: HarmoniaReverbPreset.STUDIO,
            loudnessEnabled = prefs.getBoolean("eng_loud", true), monoEnabled = prefs.getBoolean("eng_mono", false), swapChannels = prefs.getBoolean("eng_swap", false)
        ))
    }

    var eqBands by remember { mutableStateOf(HarmoniaPrefs.loadEqBandsForProfile(context, outputProfile)) }
    var favoriteIds by remember { mutableStateOf(HarmoniaPrefs.loadFavorites(context)) }
    var widgetStyle by remember { mutableStateOf(prefs.getString("widget_style", "music11") ?: "music11") }
    var widgetOpacity by remember { mutableFloatStateOf(prefs.getFloat("widget_opacity", 0.92f)) }
    var widgetCorner by remember { mutableFloatStateOf(prefs.getFloat("widget_corner", 28f)) }
    var widgetShowProg by remember { mutableStateOf(prefs.getBoolean("widget_show_prog", true)) }
    var widgetShowArtist by remember { mutableStateOf(prefs.getBoolean("widget_show_artist", true)) }
    var minDurationSec by remember { mutableIntStateOf(prefs.getInt("min_dur_sec", 4)) }
    var showQualityBadge by remember { mutableStateOf(prefs.getBoolean("show_q_badge", true)) }
    var keepScreenOn by remember { mutableStateOf(prefs.getBoolean("keep_screen_on", false)) }
    var cardCornerDp by remember { mutableFloatStateOf(prefs.getFloat("card_corner_dp", 24f)) }
    var artCornerDp by remember { mutableFloatStateOf(prefs.getFloat("art_corner_dp", 16f)) }
    var oledDimCovers by remember { mutableStateOf(prefs.getBoolean("oled_dim_covers", false)) }
    var useMaterialYou by remember { mutableStateOf(prefs.getBoolean("use_material_you", false)) }
    var activeSkin by remember { mutableStateOf(HarmoniaSkin.entries.firstOrNull { it.id == prefs.getString("active_skin", HarmoniaSkin.HARMONIA.id) } ?: HarmoniaSkin.HARMONIA) }
    var motionExtreme by remember { mutableStateOf(prefs.getBoolean("motion_extreme", false)) }
    var showExtremeWarning by remember { mutableStateOf(false) }
    var invertWaveformSeek by remember { mutableStateOf(prefs.getBoolean("invert_wf_seek", false)) }
    var autoSwitchOutput by remember { mutableStateOf(prefs.getBoolean("auto_switch_out", true)) }
    var fontPreset by remember { mutableStateOf(FontPreset.entries.firstOrNull { it.id == prefs.getString("font_preset", "default") } ?: FontPreset.DEFAULT) }
    var textScale by remember { mutableFloatStateOf(prefs.getFloat("text_scale", 1.0f).coerceIn(0.85f, 1.15f)) }
    var uiScale by remember { mutableFloatStateOf(prefs.getFloat("ui_scale", 1.0f).coerceIn(0.88f, 1.12f)) }
    var listDensity by remember { mutableStateOf(ListDensity.entries.firstOrNull { it.id == prefs.getString("list_density", "standard") } ?: ListDensity.STANDARD) }
    var showAlbumInList by remember { mutableStateOf(prefs.getBoolean("show_album_list", false)) }
    var currentAudioSpecs by remember { mutableStateOf<String?>(null) }

    val motionProfile = rememberMotionProfile(animPreset, blurMode, blurIntensity, isExtreme = motionExtreme)

    var activeTab by remember { mutableStateOf(MainTab.TRACKS) }
    var settingsSubpage by remember { mutableStateOf(SettingsSubpage.NONE) }
    var showFavoritesOnly by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var showSearch by remember { mutableStateOf(false) }
    var isPlayerExpanded by remember { mutableStateOf(false) }
    val sheetProgress = remember { Animatable(0f) }
    val showPlayerOverlay by remember { derivedStateOf { isPlayerExpanded || sheetProgress.value > 0.01f } }

    val tracksListState = rememberLazyListState()
    val favsListState = rememberLazyListState()
    val currentNavIndex = when { activeTab == MainTab.TRACKS && !showFavoritesOnly -> 0; activeTab == MainTab.TRACKS && showFavoritesOnly -> 1; activeTab == MainTab.SETTINGS -> 2; else -> 3 }

    val tracks = remember { mutableStateListOf<AudioTrack>() }
    var currentTrack by remember { mutableStateOf<AudioTrack?>(null) }
    var isPlaying by remember { mutableStateOf(false) }
    var shuffleEnabled by remember { mutableStateOf(false) }
    var repeatEnabled by remember { mutableStateOf(false) }
    var positionMs by remember { mutableLongStateOf(0L) }
    var durationMs by remember { mutableLongStateOf(1L) }
    var currentBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var currentWaveform by remember { mutableStateOf<FloatArray?>(null) }

    val audioPermKey = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) Manifest.permission.READ_MEDIA_AUDIO else Manifest.permission.READ_EXTERNAL_STORAGE
    var hasAudioPerm by remember { mutableStateOf(ContextCompat.checkSelfPermission(context, audioPermKey) == PackageManager.PERMISSION_GRANTED) }
    var hasMicPerm by remember { mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) }

    val audioPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
        hasAudioPerm = result[audioPermKey] ?: (ContextCompat.checkSelfPermission(context, audioPermKey) == PackageManager.PERMISSION_GRANTED)
    }
    val micPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        hasMicPerm = granted; if (granted && visMode != VisualizerMode.OFF) HarmoniaAudioHub.startVisualizer(true)
    }

    LaunchedEffect(Unit) { delay(1050L); showSplash = false }
    LaunchedEffect(showSplash, onboardingDone) {
        if (!showSplash && onboardingDone) {
            val needed = mutableListOf<String>()
            if (!hasAudioPerm) needed.add(audioPermKey)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) needed.add(Manifest.permission.POST_NOTIFICATIONS)
            if (needed.isNotEmpty()) audioPermLauncher.launch(needed.toTypedArray())
        }
    }
    LaunchedEffect(hasAudioPerm) {
        if (hasAudioPerm) {
            val found = HarmoniaMediaScanner.scanTracksAsync(context)
            tracks.clear(); tracks.addAll(found)
            if (currentTrack == null && found.isNotEmpty()) {
                val savedId = prefs.getLong("last_track_id", -1L)
                currentTrack = found.firstOrNull { it.id == savedId } ?: found.first()
            }
        }
    }

    var controller by remember { mutableStateOf<MediaController?>(null) }
    DisposableEffect(Unit) {
        val token = SessionToken(context, ComponentName(context, PlaybackService::class.java))
        val future: ListenableFuture<MediaController> = MediaController.Builder(context, token).buildAsync()
        future.addListener({ try { controller = future.get() } catch (_: Throwable) {} }, MoreExecutors.directExecutor())
        onDispose { MediaController.releaseFuture(future) }
    }

    LaunchedEffect(isFakePremium) {
        prefs.edit().putBoolean("fake_premium", isFakePremium).putBoolean("premium_gold_on", premiumGoldEnabled).putBoolean("use_grad_pal", useGradientPalette).putInt("grad_idx", gradientIndex).apply()
    }

    LaunchedEffect(engineState, outputProfile) {
        HarmoniaEngineBridge.apply(engineState)
        delay(260L)
        HarmoniaPrefs.saveEngineForProfile(context, outputProfile.id, engineState)
        prefs.edit().putBoolean("eng_on", engineState.enabled).putString("eng_preset", engineState.preset.id).putFloat("eng_preamp", engineState.preampDb).putFloat("eng_sub", engineState.subBassDb).putFloat("eng_warm", engineState.warmth).putFloat("eng_width", engineState.stereoWidth).putFloat("eng_cf", engineState.crossfeed).putFloat("eng_rev", engineState.reverbMix).putString("eng_rev_p", engineState.reverbPreset.name).putBoolean("eng_loud", engineState.loudnessEnabled).putBoolean("eng_mono", engineState.monoEnabled).putBoolean("eng_swap", engineState.swapChannels).apply()
    }

    LaunchedEffect(controller, engineState.speed, engineState.pitch) {
        controller?.playbackParameters = PlaybackParameters(engineState.speed, engineState.pitch)
    }

    LaunchedEffect(engineState.sleepTimerMin, controller) {
        val mins = engineState.sleepTimerMin; val mc = controller ?: return@LaunchedEffect
        if (mins <= 0) return@LaunchedEffect
        val initialVol = mc.volume.coerceIn(0f, 1f)
        val totalMs = mins * 60_000L; val fadeMs = 10_000L; val steps = 20
        try {
            if (totalMs > fadeMs) delay(totalMs - fadeMs)
            for (step in 1..steps) { mc.volume = initialVol * (1f - step / steps.toFloat()); delay(fadeMs / steps) }
            mc.pause()
        } finally { mc.volume = initialVol }
        engineState = engineState.copy(sleepTimerMin = 0)
    }

    val tracksSnapshot = tracks.toList()
    LaunchedEffect(controller, tracksSnapshot) {
        val mc = controller ?: return@LaunchedEffect
        if (tracksSnapshot.isEmpty()) return@LaunchedEffect
        mc.currentMediaItem?.mediaId?.toLongOrNull()?.let { activeId -> tracksSnapshot.firstOrNull { it.id == activeId }?.let { currentTrack = it } }
        val desiredIds = tracksSnapshot.map { it.id.toString() }
        if (mc.currentMediaIds() != desiredIds) {
            val savedId = prefs.getLong("last_track_id", -1L).takeIf { it > 0L }?.toString()
            val activeId = mc.currentMediaItem?.mediaId ?: currentTrack?.id?.toString() ?: savedId
            val pos = if (mc.currentMediaItem != null) mc.currentPosition.coerceAtLeast(0L) else prefs.getLong("last_position_ms", 0L).coerceAtLeast(0L)
            val wasPlaying = mc.isPlaying
            mc.setMediaItems(tracksSnapshot.toMediaItems(), desiredIds.indexOf(activeId).coerceAtLeast(0), pos)
            mc.repeatMode = if (repeatEnabled) Player.REPEAT_MODE_ALL else Player.REPEAT_MODE_OFF
            mc.shuffleModeEnabled = shuffleEnabled
            mc.playbackParameters = PlaybackParameters(engineState.speed, engineState.pitch)
            mc.prepare(); if (wasPlaying) mc.play()
        }
    }

    DisposableEffect(controller) {
        val mc = controller ?: return@DisposableEffect onDispose {}
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
                if (playing && hasMicPerm && (visMode != VisualizerMode.OFF || settingsSubpage == SettingsSubpage.AUDIO_EQ)) HarmoniaAudioHub.startVisualizer(true) else HarmoniaAudioHub.stopVisualizer()
            }
            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                mediaItem?.mediaId?.toLongOrNull()?.let { id -> tracks.firstOrNull { it.id == id }?.let { currentTrack = it } }
            }
        }
        mc.addListener(listener); isPlaying = mc.isPlaying; onDispose { mc.removeListener(listener) }
    }

    LaunchedEffect(visMode, settingsSubpage, isPlaying, hasMicPerm) {
        if (isPlaying && hasMicPerm && (visMode != VisualizerMode.OFF || settingsSubpage == SettingsSubpage.AUDIO_EQ)) HarmoniaAudioHub.startVisualizer(true) else HarmoniaAudioHub.stopVisualizer()
    }

    DisposableEffect(autoSwitchOutput) {
        if (!autoSwitchOutput) return@DisposableEffect onDispose {}
        val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return@DisposableEffect onDispose {}
        val cb = object : AudioDeviceCallback() {
            override fun onAudioDevicesAdded(addedDevices: Array<out AudioDeviceInfo>?) {
                val hasBt = addedDevices?.any { it.type == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP || it.type == AudioDeviceInfo.TYPE_WIRED_HEADPHONES || it.type == AudioDeviceInfo.TYPE_WIRED_HEADSET } == true
                if (hasBt && outputProfile == OutputProfile.S21U_SPEAKERS) {
                    HarmoniaPrefs.saveEngineForProfile(context, outputProfile.id, engineState)
                    outputProfile = OutputProfile.REDMI_BUDS
                    eqBands = HarmoniaPrefs.loadEqBandsForProfile(context, outputProfile)
                    engineState = HarmoniaPrefs.loadEngineForProfile(context, outputProfile.id, engineState)
                }
            }
            override fun onAudioDevicesRemoved(removedDevices: Array<out AudioDeviceInfo>?) {
                val hadBt = removedDevices?.any { it.type == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP || it.type == AudioDeviceInfo.TYPE_WIRED_HEADPHONES || it.type == AudioDeviceInfo.TYPE_WIRED_HEADSET } == true
                if (hadBt && outputProfile != OutputProfile.S21U_SPEAKERS) {
                    HarmoniaPrefs.saveEngineForProfile(context, outputProfile.id, engineState)
                    outputProfile = OutputProfile.S21U_SPEAKERS
                    eqBands = HarmoniaPrefs.loadEqBandsForProfile(context, outputProfile)
                    engineState = HarmoniaPrefs.loadEngineForProfile(context, outputProfile.id, engineState)
                }
            }
        }
        am.registerAudioDeviceCallback(cb, null)
        onDispose { am.unregisterAudioDeviceCallback(cb) }
    }

    val effMode = effectiveThemeMode(themeMode)
    val isDarkTheme = effMode == AppThemeMode.OLED || effMode == AppThemeMode.TONAL
    val accent = resolveAccent(effMode, accentIndex, isFakePremium)

    LaunchedEffect(currentTrack?.id, isPlaying, currentBitmap, effMode, accentIndex, widgetStyle, widgetOpacity, widgetCorner, widgetShowProg, widgetShowArtist) {
        delay(220L)
        currentTrack?.let { t -> HarmoniaWidgetState.title = t.title; HarmoniaWidgetState.artist = t.artist; HarmoniaWidgetState.gradStart = accent.toArgb(); HarmoniaWidgetState.gradEnd = accent.copy(alpha = 0.55f).toArgb(); HarmoniaWidget.persistLastTrack(context, t.title, t.artist) }
        HarmoniaWidgetState.isPlaying = isPlaying; HarmoniaWidgetState.coverBitmap = currentBitmap; HarmoniaWidgetState.accentColorInt = accent.toArgb()
        HarmoniaWidgetState.isDarkTheme = isDarkTheme
        HarmoniaWidgetState.progress = (positionMs.toFloat() / durationMs.coerceAtLeast(1L)).coerceIn(0f, 1f)
        prefs.edit().putString("widget_style", widgetStyle).putFloat("widget_opacity", widgetOpacity).putFloat("widget_corner", widgetCorner).putBoolean("widget_show_prog", widgetShowProg).putBoolean("widget_show_artist", widgetShowArtist).apply()
        HarmoniaWidget.refreshAll(context)
    }

    LaunchedEffect(controller, isPlaying) {
        var widgetTick = 0
        while (isActive) {
            val mc = controller
            if (mc != null) { positionMs = mc.currentPosition.coerceAtLeast(0L); if (mc.duration > 0L) durationMs = mc.duration }
            if (!isPlaying) HarmoniaAudioHub.decayWhenPaused()
            if (isPlaying && ++widgetTick >= 120) { widgetTick = 0; HarmoniaWidgetState.progress = (positionMs.toFloat() / durationMs.coerceAtLeast(1L)).coerceIn(0f, 1f); HarmoniaWidget.refreshAll(context) }
            delay(if (isPlaying) 60L else 220L)
        }
    }

    val realSessionId by HarmoniaAudioHub.sessionId.collectAsState()
    val dspActive by HarmoniaAudioHub.dspActive.collectAsState()
    LaunchedEffect(realSessionId, warmBassEnabled, stereoBalanceEnabled, topBalance, bottomBalance, eqBands) {
        HarmoniaAudioHub.applyDsp(DspConfig(warmBassEnabled = warmBassEnabled, topGain = if (stereoBalanceEnabled) topBalance else 1.0f, bottomGain = if (stereoBalanceEnabled) bottomBalance else 1.0f, eqBands = eqBands, stereoBalanceEnabled = stereoBalanceEnabled))
    }

    LaunchedEffect(currentTrack?.id) {
        val t = currentTrack ?: return@LaunchedEffect
        currentBitmap = HarmoniaMediaScanner.loadAlbumArt(context, t)
        currentAudioSpecs = HarmoniaMediaScanner.loadAudioSpecs(context, t)
        currentWaveform = HarmoniaMediaScanner.getCachedWaveform(context, t.id)
        if (currentWaveform == null) currentWaveform = HarmoniaMediaScanner.extractRealWaveform(context, t)
        if (t.durationMs > 0) durationMs = t.durationMs
        prefs.edit().putLong("last_track_id", t.id).apply()
    }
    LaunchedEffect(positionMs, isPlaying, currentTrack?.id) {
        val tid = currentTrack?.id ?: return@LaunchedEffect
        if (positionMs > 0L) prefs.edit().putLong("last_track_id", tid).putLong("last_position_ms", positionMs).apply()
    }

    LaunchedEffect(lang, themeMode, accentIndex, onboardingDone, playerStyle, activeSkin, premiumGoldEnabled, useGradientPalette, gradientIndex, buttonStyle, seekbarStyle, blurMode, animPreset, visMode, outputProfile, trackSort, hapticLevel, blurIntensity, grainIntensity, beatGradientEnabled, warmBassEnabled, stereoBalanceEnabled, topBalance, bottomBalance) {
        prefs.edit().putString("lang", lang.code).putString("theme", themeMode.id).putInt("accent_idx", accentIndex).putBoolean("onboarding_done_v76", onboardingDone).putString("player_style", playerStyle.id).putString("btn_style", buttonStyle.id).putString("seek_style", seekbarStyle.id).putString("blur_mode", blurMode.id).putString("anim_preset", animPreset.id).putString("vis_mode", visMode.id).putString("output_profile", outputProfile.id).putString("track_sort", trackSort.id).putInt("haptic_level", hapticLevel).putString("haptic_style", hapticStyle.id).putFloat("blur_dp", blurIntensity).putFloat("grain_lvl", grainIntensity).putBoolean("beat_gradient", beatGradientEnabled).putInt("min_dur_sec", minDurationSec).putBoolean("show_q_badge", showQualityBadge).putBoolean("keep_screen_on", keepScreenOn).putFloat("card_corner_dp", cardCornerDp).putFloat("art_corner_dp", artCornerDp).putBoolean("oled_dim_covers", oledDimCovers).putBoolean("use_material_you", useMaterialYou).putString("active_skin", activeSkin.id).putBoolean("premium_gold_on", premiumGoldEnabled).putBoolean("use_grad_pal", useGradientPalette).putInt("grad_idx", gradientIndex).putBoolean("motion_extreme", motionExtreme).putBoolean("invert_wf_seek", invertWaveformSeek).putBoolean("auto_switch_out", autoSwitchOutput).putString("font_preset", fontPreset.id).putFloat("text_scale", textScale).putFloat("ui_scale", uiScale).putString("list_density", listDensity.id).putBoolean("show_album_list", showAlbumInList).putBoolean("warm_bass", warmBassEnabled).putBoolean("stereo_bal_on", stereoBalanceEnabled).putFloat("top_bal", topBalance).putFloat("bot_bal", bottomBalance).apply()
    }

    fun playTrack(track: AudioTrack, autoPlay: Boolean = true) {
        val mc = controller; currentTrack = track
        if (mc != null) {
            val desiredIds = tracks.map { it.id.toString() }
            val idx = desiredIds.indexOf(track.id.toString()).coerceAtLeast(0)
            if (mc.currentMediaIds() == desiredIds) mc.seekTo(idx, 0L) else { mc.setMediaItems(tracks.toMediaItems(), idx, 0L); mc.prepare() }
            if (autoPlay) mc.play()
        }
        HarmoniaHaptics.tick(context, hapticLevel)
    }

    fun togglePlayPause() {
        val mc = controller ?: return
        if (mc.mediaItemCount == 0 && tracks.isNotEmpty()) {
            playTrack(currentTrack ?: tracks.first(), true)
        } else if (mc.isPlaying) {
            mc.pause()
        } else {
            if (mc.playbackState == Player.STATE_IDLE) mc.prepare()
            mc.play()
        }
        HarmoniaHaptics.softThud(context, hapticLevel)
    }

    fun skipNext() { controller?.takeIf { it.mediaItemCount > 0 }?.seekToNextMediaItem(); HarmoniaHaptics.tick(context, hapticLevel) }
    fun skipPrev() { controller?.takeIf { it.mediaItemCount > 0 }?.seekToPreviousMediaItem(); HarmoniaHaptics.tick(context, hapticLevel) }

    fun toggleFavorite(track: AudioTrack) {
        val updated = favoriteIds.toMutableSet()
        val adding = if (updated.contains(track.id)) { updated.remove(track.id); false } else { updated.add(track.id); true }
        favoriteIds = updated; HarmoniaPrefs.saveFavorites(context, updated)
        if (adding) HarmoniaHaptics.softSwell(context, hapticLevel) else HarmoniaHaptics.tick(context, hapticLevel)
    }

    fun openFullPlayer() { isPlayerExpanded = true; scope.launch { sheetProgress.animateTo(1f, motionProfile.tabScaleInSpec) } }
    fun closeFullPlayer() { scope.launch { sheetProgress.animateTo(0f, spring(0.86f, 310f)); isPlayerExpanded = false } }
    fun navigateToNavIndex(index: Int) {
        val target = index.coerceIn(0, 3)
        when (target) { 0 -> { activeTab = MainTab.TRACKS; showFavoritesOnly = false }; 1 -> { activeTab = MainTab.TRACKS; showFavoritesOnly = true }; 2 -> { activeTab = MainTab.SETTINGS }; 3 -> { activeTab = MainTab.INFO; settingsSubpage = SettingsSubpage.NONE } }
        if (isPlayerExpanded) closeFullPlayer(); HarmoniaHaptics.tick(context, hapticLevel)
    }

    BackHandler(enabled = !showSplash && onboardingDone && (showPremiumDialog || showSearch || isPlayerExpanded || settingsSubpage != SettingsSubpage.NONE || activeTab != MainTab.TRACKS || showFavoritesOnly)) {
        when { showPremiumDialog -> showPremiumDialog = false; showSearch -> { showSearch = false; searchQuery = "" }; isPlayerExpanded -> closeFullPlayer(); settingsSubpage != SettingsSubpage.NONE -> settingsSubpage = SettingsSubpage.NONE; activeTab != MainTab.TRACKS -> activeTab = MainTab.TRACKS; showFavoritesOnly -> showFavoritesOnly = false }
    }

    val dynamicSwatches = AccentSwatches.dropLast(1) + listOf(when (effMode) { AppThemeMode.OLED, AppThemeMode.TONAL -> Color.White; else -> Color(0xFF141416) })
    val colors = when {
        activeSkin == HarmoniaSkin.IMMERSED -> if (isDarkTheme) {
            darkColorScheme(primary = Color(0xFFFA2D48), onPrimary = Color.White, primaryContainer = Color(0xFF2C1217), onPrimaryContainer = Color.White, background = Color.Black, onBackground = Color.White, surface = Color(0xFF1C1C1E), onSurface = Color.White, surfaceVariant = Color(0xFF2C2C2E), onSurfaceVariant = Color(0xFF98989F))
        } else {
            lightColorScheme(primary = Color(0xFFFA2D48), onPrimary = Color.White, primaryContainer = Color(0xFFFFE5E8), onPrimaryContainer = Color(0xFF3A000C), background = Color.White, onBackground = Color.Black, surface = Color(0xFFF2F2F7), onSurface = Color.Black, surfaceVariant = Color(0xFFE5E5EA), onSurfaceVariant = Color(0xFF6E6E73))
        }
        activeSkin == HarmoniaSkin.CRIMSON_SPIRIT -> darkColorScheme(
            primary = Color(0xFFD63344), onPrimary = Color(0xFFF6E9DA),
            primaryContainer = Color(0xFF3A1822), onPrimaryContainer = Color(0xFFF6E9DA),
            background = Color(0xFF12090D), onBackground = Color(0xFFF6E9DA),
            surface = Color(0xFF1E0F16), onSurface = Color(0xFFF6E9DA),
            surfaceVariant = Color(0xFF2B1620), onSurfaceVariant = Color(0xFFB59A93)
        )
        activeSkin == HarmoniaSkin.RETRO_CLASSIC -> if (isDarkTheme) {
            darkColorScheme(primary = Color(0xFF0A84FF), onPrimary = Color.White, primaryContainer = Color(0xFF102A44), onPrimaryContainer = Color.White, background = Color.Black, onBackground = Color.White, surface = Color(0xFF1C1C1E), onSurface = Color.White, surfaceVariant = Color(0xFF2C2C2E), onSurfaceVariant = Color(0xFF8E8E93))
        } else {
            lightColorScheme(primary = Color(0xFF007AFF), onPrimary = Color.White, primaryContainer = Color(0xFFE5F1FF), onPrimaryContainer = Color(0xFF003166), background = Color.White, onBackground = Color.Black, surface = Color(0xFFF2F2F7), onSurface = Color.Black, surfaceVariant = Color(0xFFE5E5EA), onSurfaceVariant = Color(0xFF7D7D84))
        }
        useMaterialYou && activeSkin.allowsMaterialYou && !isFakePremium && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> if (isDarkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        else -> buildColorScheme(effMode, accent, isFakePremium && premiumGoldEnabled && activeSkin == HarmoniaSkin.HARMONIA)
    }
    val friendlyDevice = remember { resolveFriendlyDeviceName(Build.MODEL) }
    val bassEnergy by HarmoniaAudioHub.bassEnergy.collectAsState()
    val midEnergy by HarmoniaAudioHub.midEnergy.collectAsState()
    val highEnergy by HarmoniaAudioHub.highEnergy.collectAsState()
    val fftBars by HarmoniaAudioHub.fftBars.collectAsState()
    val screenMode = when { showSplash -> 0; !onboardingDone -> 1; else -> 2 }
    val hazeState = remember { HazeState() }
    val activeBeat = isPlaying && visMode != VisualizerMode.OFF
    val smoothBass by animateFloatAsState(if (activeBeat) bassEnergy else 0.06f, tween(950), label = "sb_bass")
    val smoothMid by animateFloatAsState(if (activeBeat) midEnergy else 0.04f, tween(1100), label = "sb_mid")
    val smoothHigh by animateFloatAsState(if (activeBeat) highEnergy else 0.04f, tween(1200), label = "sb_high")
    val filteredAllTracks = remember(tracksSnapshot, searchQuery, trackSort, minDurationSec) {
        val q = searchQuery.trim().lowercase()
        val minMs = minDurationSec * 1000L
        val base = tracksSnapshot.filter { it.durationMs >= minMs && (q.isEmpty() || it.title.lowercase().contains(q) || it.artist.lowercase().contains(q)) }
        when (trackSort) {
            TrackSort.RECENT -> base.sortedByDescending { it.dateAddedSec }
            TrackSort.AZ -> base.sortedBy { it.title.lowercase() }
            TrackSort.ZA -> base.sortedByDescending { it.title.lowercase() }
            TrackSort.ARTIST -> base.sortedBy { it.artist.lowercase() }
            TrackSort.LONGEST -> base.sortedByDescending { it.durationMs }
            TrackSort.SHORTEST -> base.sortedBy { it.durationMs }
        }
    }
    val filteredFavTracks = remember(filteredAllTracks, favoriteIds) {
        filteredAllTracks.filter { favoriteIds.contains(it.id) }
    }

    val baseDensity = LocalDensity.current
    val customDensity = remember(baseDensity, uiScale, textScale) {
        Density(density = baseDensity.density * uiScale, fontScale = baseDensity.fontScale * textScale)
    }
    CompositionLocalProvider(LocalDensity provides customDensity) {
    val hostView = LocalView.current
    if (!hostView.isInEditMode) {
        SideEffect {
            val window = (hostView.context as? Activity)?.window ?: return@SideEffect
            val insets = WindowCompat.getInsetsController(window, hostView)
            insets.isAppearanceLightStatusBars = !isDarkTheme
            insets.isAppearanceLightNavigationBars = !isDarkTheme
        }
    }
    MaterialTheme(colorScheme = colors, typography = buildTypography(fontPreset)) {
        AnimatedContent(targetState = screenMode, transitionSpec = { (fadeIn(tween(360)) + scaleIn(spring(0.84f, 320f), initialScale = 0.96f)) togetherWith fadeOut(tween(220)) }, label = "root_gate") { mode ->
            when (mode) {
                0 -> HarmoniaSplashScreen(lang, accent)
                1 -> OnboardingScreen(lang, themeMode, accentIndex, dynamicSwatches, colors.primary, friendlyDevice, { lang = it }, { themeMode = it }, { accentIndex = it }, { HarmoniaHaptics.softSwell(context, hapticLevel) }, playerStyle = playerStyle, onPlayerStyleChange = { playerStyle = it }) { onboardingDone = true }
                else -> {
                    Box(modifier = Modifier.fillMaxSize().background(colors.background)) {
                        if (beatGradientEnabled) {
                            Box(modifier = Modifier.fillMaxSize().drawBehind {
                                drawRect(
                                    Brush.radialGradient(
                                        colors = listOf(accent.copy(alpha = 0.09f + smoothBass * 0.24f), accent.copy(alpha = 0.04f + smoothMid * 0.12f), Color.Transparent),
                                        center = Offset(size.width * (0.34f + smoothMid * 0.32f), size.height * (0.26f + smoothHigh * 0.20f)),
                                        radius = size.maxDimension * (0.60f + smoothBass * 0.28f)
                                    )
                                )
                            })
                        }

                        // Без тяжёлого полноэкранного Modifier.blur — переключение вкладок идёт плавно на 120 Гц
                        Box(modifier = Modifier.fillMaxSize().haze(state = hazeState).statusBarsPadding()) {
                            AnimatedContent(
                                targetState = currentNavIndex,
                                transitionSpec = {
                                    val originX = when (targetState) { 0 -> 0.16f; 1 -> 0.39f; 2 -> 0.62f; else -> 0.84f }
                                    (scaleIn(motionProfile.tabScaleInSpec, if (animPreset == AnimPreset.REDUCED) 0.96f else 0.92f, TransformOrigin(originX, 1f)) + slideInVertically(tween(motionProfile.durationMs)) { if (animPreset == AnimPreset.REDUCED) 0 else it / 22 } + fadeIn(motionProfile.fadeInSpec)) togetherWith
                                        (scaleOut(motionProfile.tabScaleOutSpec, if (animPreset == AnimPreset.REDUCED) 0.98f else 0.96f, TransformOrigin(originX, 1f)) + fadeOut(motionProfile.fadeOutSpec))
                                },
                                label = "nav_morph"
                            ) { navIdx ->
                                when (navIdx) {
                                    0, 1 -> {
                                        val activeList = if (navIdx == 1) filteredFavTracks else filteredAllTracks
                                        val activeListState = if (navIdx == 1) favsListState else tracksListState
                                        when (activeSkin) {
                                            HarmoniaSkin.IMMERSED -> SkinImmersedTracks(
                                                tracks = activeList, currentTrack = currentTrack, favoriteIds = favoriteIds,
                                                searchQuery = searchQuery, listState = activeListState, isDark = isDarkTheme, lang = lang,
                                                onSearchChange = { searchQuery = it }, onTrackClick = { playTrack(it, true) }, onToggleFavorite = { toggleFavorite(it) }
                                            )
                                            HarmoniaSkin.MATERIAL_EXPRESSIVE -> SkinMaterialTracks(
                                                tracks = activeList, currentTrack = currentTrack, favoriteIds = favoriteIds,
                                                searchQuery = searchQuery, listState = activeListState, lang = lang,
                                                onSearchChange = { searchQuery = it }, onTrackClick = { playTrack(it, true) }, onToggleFavorite = { toggleFavorite(it) }
                                            )
                                            HarmoniaSkin.CRIMSON_SPIRIT -> SkinCrimsonSpiritTracks(
                                                tracks = activeList, currentTrack = currentTrack, favoriteIds = favoriteIds,
                                                searchQuery = searchQuery, listState = activeListState, lang = lang,
                                                onSearchChange = { searchQuery = it }, onTrackClick = { playTrack(it, true) }, onToggleFavorite = { toggleFavorite(it) }
                                            )
                                            HarmoniaSkin.RETRO_CLASSIC -> SkinRetroTracks(
                                                tracks = activeList, currentTrack = currentTrack,
                                                searchQuery = searchQuery, listState = activeListState, isDark = isDarkTheme, lang = lang,
                                                onSearchChange = { searchQuery = it }, onTrackClick = { playTrack(it, true) }, onToggleFavorite = { toggleFavorite(it) }
                                            )
                                            HarmoniaSkin.HARMONIA -> TracksScreen(activeList, currentTrack, isPlaying, favoriteIds, navIdx == 1, trackSort, showSearch, searchQuery, activeListState, lang, colors.primary, grainIntensity, motionProfile, hazeState = hazeState, onSortChange = { trackSort = it; HarmoniaHaptics.tick(context, hapticLevel) }, onToggleSearch = { showSearch = !showSearch; if (!showSearch) searchQuery = "" }, onSearchChange = { searchQuery = it }, onRescan = { scope.launch { val found = HarmoniaMediaScanner.scanTracksAsync(context); tracks.clear(); tracks.addAll(found); HarmoniaHaptics.softSwell(context, hapticLevel) } }, onTrackClick = { playTrack(it, true) }, onToggleFavorite = { toggleFavorite(it) }, cardCornerDp = cardCornerDp, artCornerDp = artCornerDp, showQualityBadge = showQualityBadge, oledDimCovers = oledDimCovers && isDarkTheme, listDensity = listDensity, showAlbumInList = showAlbumInList, onPlayRandom = { if (activeList.isNotEmpty()) playTrack(activeList.random(), true) })
                                        }
                                    }
                                    2 -> SettingsScreen(
                                        settingsSubpage, { settingsSubpage = it; HarmoniaHaptics.tick(context, hapticLevel) },
                                        lang, themeMode, accentIndex, dynamicSwatches, playerStyle, buttonStyle, seekbarStyle, blurMode,
                                        animPreset, outputProfile, hapticLevel, blurIntensity, grainIntensity, beatGradientEnabled,
                                        warmBassEnabled, dspActive, realSessionId, hasMicPerm, stereoBalanceEnabled, topBalance, bottomBalance,
                                        eqBands, fftBars, engineState, widgetStyle, widgetOpacity, widgetCorner, widgetShowProg, widgetShowArtist,
                                        onThemeChange = { themeMode = it }, onAccentChange = { accentIndex = it }, onPlayerStyleChange = { playerStyle = it },
                                        onButtonStyleChange = { buttonStyle = it }, onSeekbarStyleChange = { seekbarStyle = it }, onBlurModeChange = { blurMode = it },
                                        onAnimPresetChange = { animPreset = it }, onOutputChange = { profile -> HarmoniaPrefs.saveEngineForProfile(context, outputProfile.id, engineState); outputProfile = profile; eqBands = HarmoniaPrefs.loadEqBandsForProfile(context, profile); engineState = HarmoniaPrefs.loadEngineForProfile(context, profile.id, engineState) },
                                        onHapticChange = { hapticLevel = it; HarmoniaHaptics.byStyle(context, it, hapticStyle) }, onBlurChange = { blurIntensity = it },
                                        onGrainChange = { grainIntensity = it }, onBeatGradientChange = { beatGradientEnabled = it },
                                        onWarmBassToggle = { warmBassEnabled = !warmBassEnabled; HarmoniaHaptics.softSwell(context, hapticLevel) },
                                        onStereoBalanceToggle = { stereoBalanceEnabled = it; HarmoniaHaptics.tick(context, hapticLevel) },
                                        onBalanceChange = { t, b -> topBalance = t; bottomBalance = b },
                                        onEqBandChange = { idx, gain -> val u = eqBands.toMutableList().also { it[idx] = it[idx].copy(gainDb = gain) }; eqBands = u; HarmoniaPrefs.saveEqBands(context, outputProfile.id, u) },
                                        onEqPreset = { p -> eqBands = p; HarmoniaPrefs.saveEqBands(context, outputProfile.id, p) },
                                        onEngineChange = { engineState = it }, onRequestMic = { micPermLauncher.launch(Manifest.permission.RECORD_AUDIO) },
                                        onWidgetStyleChange = { widgetStyle = it }, onWidgetOpacityChange = { widgetOpacity = it },
                                        onWidgetCornerChange = { widgetCorner = it }, onWidgetShowProgChange = { widgetShowProg = it },
                                        onWidgetShowArtistChange = { widgetShowArtist = it }, onRefreshWidget = { HarmoniaWidget.refreshAll(context); HarmoniaHaptics.softSwell(context, hapticLevel) },
                                        onSliderResetHaptic = { HarmoniaHaptics.softSwell(context, hapticLevel) },
                                        isPlaying = isPlaying,
                                        resolvedAccent = accent,
                                        hapticStyle = hapticStyle,
                                        onHapticStyleChange = { hapticStyle = it; HarmoniaHaptics.byStyle(context, hapticLevel, it) },
                                        totalTracksCount = tracksSnapshot.size,
                                        losslessCount = tracksSnapshot.count { it.qualityLabel == "LOSSLESS" },
                                        favCount = favoriteIds.size,
                                        totalDurationHours = tracksSnapshot.sumOf { it.durationMs } / 3_600_000f,
                                        minDurationSec = minDurationSec,
                                        onMinDurationChange = { minDurationSec = it },
                                        showQualityBadge = showQualityBadge,
                                        onShowQualityBadgeChange = { showQualityBadge = it },
                                        keepScreenOn = keepScreenOn,
                                        onKeepScreenOnChange = { keepScreenOn = it },
                                        cardCornerDp = cardCornerDp,
                                        onCardCornerChange = { cardCornerDp = it },
                                        artCornerDp = artCornerDp,
                                        onArtCornerChange = { artCornerDp = it },
                                        oledDimCovers = oledDimCovers,
                                        onOledDimCoversChange = { oledDimCovers = it },
                                        onClearCaches = { HarmoniaMediaScanner.clearCaches(context); currentWaveform = null },
                                        useMaterialYou = useMaterialYou,
                                        onMaterialYouChange = { useMaterialYou = it },
                                        activeSkin = activeSkin,
                                        onActiveSkinChange = { activeSkin = it; HarmoniaHaptics.tick(context, hapticLevel) },
                                        onLockedNotice = { msg -> lockNoticeText = msg; HarmoniaHaptics.tick(context, hapticLevel) },
                                        isPremiumUnlocked = isFakePremium,
                                        premiumGoldEnabled = premiumGoldEnabled,
                                        onPremiumGoldChange = { premiumGoldEnabled = it },
                                        onOpenPremiumSheet = { showPremiumDialog = true },
                                        useGradientPalette = useGradientPalette,
                                        onUseGradientChange = { useGradientPalette = it },
                                        gradientIndex = gradientIndex,
                                        onGradientIndexChange = { gradientIndex = it },
                                        onApplyDeviceTier = { tier -> blurIntensity = tier.recBlurDp; grainIntensity = tier.recGrain; blurMode = tier.recBlurMode; beatGradientEnabled = tier.recBeatGradient; motionExtreme = tier.recMotionExtreme; lockNoticeText = tr(lang, "Профиль ${tier.badge} применён", "Профіль ${tier.badge} застосовано", "${tier.badge} profile applied"); HarmoniaHaptics.softSwell(context, hapticLevel) },
                                        motionExtreme = motionExtreme,
                                        onRequestExtremeMode = { showExtremeWarning = true },
                                        onDisableExtremeMode = { motionExtreme = false; prefs.edit().putBoolean("motion_extreme", false).apply() },
                                        invertWaveformSeek = invertWaveformSeek,
                                        onInvertWaveformSeekChange = { invertWaveformSeek = it },
                                        autoSwitchOutput = autoSwitchOutput,
                                        onAutoSwitchOutputChange = { autoSwitchOutput = it },
                                        fontPreset = fontPreset,
                                        onFontPresetChange = { fontPreset = it },
                                        textScale = textScale,
                                        onTextScaleChange = { textScale = it },
                                        uiScale = uiScale,
                                        onUiScaleChange = { uiScale = it },
                                        listDensity = listDensity,
                                        onListDensityChange = { listDensity = it },
                                        showAlbumInList = showAlbumInList,
                                        onShowAlbumInListChange = { showAlbumInList = it },
                                        onApplyLookProfile = { lp ->
                                            when (lp) {
                                                LookProfile.MATTE_OBSIDIAN -> { themeMode = AppThemeMode.OLED; accentIndex = AccentSwatches.lastIndex; useMaterialYou = false; blurMode = BlurMode.SOFT; blurIntensity = 28f; grainIntensity = 0.65f; fontPreset = FontPreset.DEFAULT; playerStyle = PlayerStyle.CLASSIC }
                                                LookProfile.PEARL_STUDIO -> { themeMode = AppThemeMode.LIGHT; accentIndex = AccentSwatches.lastIndex; useMaterialYou = false; blurMode = BlurMode.SOFT; blurIntensity = 24f; grainIntensity = 0.48f; fontPreset = FontPreset.DEFAULT; playerStyle = PlayerStyle.CLASSIC }
                                                LookProfile.CINEMA_GLASS -> { themeMode = AppThemeMode.OLED; blurMode = BlurMode.LIQUID; blurIntensity = 38f; grainIntensity = 0.58f; playerStyle = PlayerStyle.FULL_BLEED; fontPreset = FontPreset.SERIF }
                                                LookProfile.MINIMAL_RAW -> { blurIntensity = 0f; grainIntensity = 0f; blurMode = BlurMode.CRISP; fontPreset = FontPreset.DEFAULT; animPreset = AnimPreset.CRISP }
                                            }
                                        },
                                        onResetAppearance = {
                                            themeMode = AppThemeMode.AUTO; accentIndex = AccentSwatches.lastIndex; useMaterialYou = false
                                            blurIntensity = 28f; grainIntensity = 0.62f; cardCornerDp = 24f; artCornerDp = 16f
                                            textScale = 1.0f; uiScale = 1.0f; fontPreset = FontPreset.DEFAULT; listDensity = ListDensity.STANDARD
                                        }
                                    )
                                    else -> Box(modifier = Modifier.fillMaxSize()) {
                                        InfoScreen(
                                            lang = lang,
                                            friendlyDevice = friendlyDevice,
                                            accent = colors.primary,
                                            isPremium = isFakePremium,
                                            isDark = isDarkTheme,
                                            onOpenPremium = { showPremiumDialog = true; HarmoniaHaptics.tick(context, hapticLevel) },
                                            onResetPremium = { isFakePremium = false; HarmoniaHaptics.tick(context, hapticLevel) },
                                            onOpenInstagram = { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://instagram.com/avxiid"))) },
                                            onOpenThanksInstagram = { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://instagram.com/why_maks.im"))) }
                                        )
                                        if (activeSkin == HarmoniaSkin.CRIMSON_SPIRIT) SakuraInfoOverlay()
                                    }
                                }
                            }
                        }

                        Box(modifier = Modifier.align(Alignment.TopCenter).zIndex(4f).fillMaxWidth()) {
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colorStops = arrayOf(
                                                0.0f to colors.background.copy(alpha = 0.99f),
                                                0.74f to colors.background.copy(alpha = 0.94f),
                                                1.0f to Color.Transparent
                                            )
                                        )
                                    )
                            )
                            Box(modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(bottom = 10.dp)) {
                            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(MaterialTheme.colorScheme.primaryContainer)
                                        .then(
                                            if (isFakePremium) Modifier.border(1.dp, HarmoniaPremiumPalette.accentBorder(isDarkTheme), RoundedCornerShape(16.dp))
                                            else Modifier
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.GraphicEq, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(26.dp))
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    if (isFakePremium) {
                                        HarmoniaPremiumTitle(isDark = isDarkTheme, fontSize = 18.sp)
                                    } else {
                                        AvxHarmoniaWordmark(mainColor = MaterialTheme.colorScheme.onBackground, mainSize = 18.sp)
                                    }
                                    val rightLabel = if (outputProfile == OutputProfile.S21U_SPEAKERS) "Speakers" else outputProfile.label
                                    Text("$friendlyDevice × $rightLabel", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                IconButtonCircle(Icons.Rounded.Language) { lang = AppLang.entries[(lang.ordinal + 1) % AppLang.entries.size]; HarmoniaHaptics.tick(context, hapticLevel) }
                                Spacer(Modifier.width(8.dp))
                                IconButtonCircle(if (effMode == AppThemeMode.LIGHT || effMode == AppThemeMode.SEPIA) Icons.Rounded.DarkMode else Icons.Rounded.LightMode) { themeMode = AppThemeMode.entries[(themeMode.ordinal + 1) % AppThemeMode.entries.size]; HarmoniaHaptics.tick(context, hapticLevel) }
                            }
                            }
                        }

                        Column(modifier = Modifier.align(Alignment.BottomCenter).zIndex(4f).fillMaxWidth().background(Brush.verticalGradient(listOf(Color.Transparent, colors.background.copy(0.62f), colors.background.copy(0.94f), colors.background))).padding(top = 22.dp)) {
                            currentTrack?.let { ct -> MiniPlayerBar(ct, currentBitmap, isPlaying, { (positionMs.toFloat() / durationMs.coerceAtLeast(1L)).coerceIn(0f, 1f) }, colors.primary, grainIntensity, motionProfile.glassAlpha, hazeState = hazeState, blurDp = motionProfile.effectiveBlurDp, noiseFactor = motionProfile.hazeNoiseFactor, onOpen = { openFullPlayer() }, onTogglePlay = { togglePlayPause() }, onNext = { skipNext() }, onPrev = { skipPrev() }) }
                            HarmoniaBottomNav(currentNavIndex, favoriteIds.size, lang, grainIntensity, motionProfile.glassAlpha, hazeState = hazeState, blurDp = motionProfile.effectiveBlurDp, noiseFactor = motionProfile.hazeNoiseFactor) { navigateToNavIndex(it) }
                        }

                        if (showPlayerOverlay) {
                            Box(modifier = Modifier.fillMaxSize().zIndex(20f)) {
                                currentTrack?.let { track ->
                                    val skinState = PlayerSkinState(
                                        track = track, bitmap = currentBitmap, isPlaying = isPlaying,
                                        isFavorite = favoriteIds.contains(track.id), shuffleEnabled = shuffleEnabled,
                                        repeatEnabled = repeatEnabled, positionProvider = { positionMs },
                                        durationMs = durationMs, speed = engineState.speed, accent = colors.primary,
                                        isDark = isDarkTheme, lang = lang,
                                        onSeekTo = { targetMs -> positionMs = targetMs; controller?.seekTo(targetMs) },
                                        onTogglePlay = { togglePlayPause() }, onNext = { skipNext() }, onPrev = { skipPrev() },
                                        onToggleShuffle = { shuffleEnabled = !shuffleEnabled; controller?.shuffleModeEnabled = shuffleEnabled },
                                        onToggleRepeat = { repeatEnabled = !repeatEnabled; controller?.repeatMode = if (repeatEnabled) Player.REPEAT_MODE_ALL else Player.REPEAT_MODE_OFF },
                                        onToggleFavorite = { toggleFavorite(track) }, onCollapse = { closeFullPlayer() },
                                        onCycleSpeed = {
                                            val speeds = listOf(1.0f, 1.25f, 1.5f, 2.0f, 0.75f)
                                            val next = speeds[(speeds.indexOfFirst { kotlin.math.abs(it - engineState.speed) < 0.05f }.coerceAtLeast(0) + 1) % speeds.size]
                                            engineState = engineState.copy(speed = next)
                                        }
                                    )
                                    androidx.compose.animation.AnimatedContent(
                                        targetState = activeSkin,
                                        transitionSpec = {
                                            when (targetState) {
                                                HarmoniaSkin.IMMERSED -> (androidx.compose.animation.fadeIn(androidx.compose.animation.core.tween(380)) + androidx.compose.animation.slideInVertically(androidx.compose.animation.core.tween(380)) { it / 8 }) togetherWith androidx.compose.animation.fadeOut(androidx.compose.animation.core.tween(240))
                                                HarmoniaSkin.MATERIAL_EXPRESSIVE -> (androidx.compose.animation.fadeIn(androidx.compose.animation.core.tween(320)) + androidx.compose.animation.scaleIn(androidx.compose.animation.core.spring(0.68f, 340f), 0.93f)) togetherWith androidx.compose.animation.fadeOut(androidx.compose.animation.core.tween(200))
                                                HarmoniaSkin.CRIMSON_SPIRIT -> (androidx.compose.animation.fadeIn(androidx.compose.animation.core.tween(420)) + androidx.compose.animation.scaleIn(androidx.compose.animation.core.tween(420), 0.96f)) togetherWith androidx.compose.animation.fadeOut(androidx.compose.animation.core.tween(260))
                                                HarmoniaSkin.RETRO_CLASSIC -> (androidx.compose.animation.slideInHorizontally(androidx.compose.animation.core.tween(220)) { it }) togetherWith (androidx.compose.animation.slideOutHorizontally(androidx.compose.animation.core.tween(220)) { -it / 4 })
                                                HarmoniaSkin.HARMONIA -> androidx.compose.animation.fadeIn(androidx.compose.animation.core.tween(260)) togetherWith androidx.compose.animation.fadeOut(androidx.compose.animation.core.tween(200))
                                            }
                                        },
                                        label = "skin_player_transition"
                                    ) { shownSkin ->
                                    when (shownSkin) {
                                        HarmoniaSkin.IMMERSED -> SkinImmersedPlayer(skinState)
                                        HarmoniaSkin.MATERIAL_EXPRESSIVE -> SkinMaterialExpressivePlayer(skinState)
                                        HarmoniaSkin.CRIMSON_SPIRIT -> SkinCrimsonSpiritPlayer(skinState)
                                        HarmoniaSkin.RETRO_CLASSIC -> SkinRetroClassicPlayer(skinState)
                                        HarmoniaSkin.HARMONIA -> FullPlayerScreen(
                                        track, currentBitmap, currentWaveform, isPlaying, favoriteIds.contains(track.id),
                                        shuffleEnabled, repeatEnabled, { positionMs }, durationMs, playerStyle, buttonStyle,
                                        seekbarStyle, blurMode, visMode, fftBars, friendlyDevice, outputProfile, accent, dspActive,
                                        warmBassEnabled, lang, blurIntensity, grainIntensity, { sheetProgress.value }, currentNavIndex,
                                        favoriteIds.size, { navigateToNavIndex(it) }, { visMode = it },
                                        { targetMs -> positionMs = targetMs; controller?.seekTo(targetMs) },
                                        { togglePlayPause() }, { skipNext() }, { skipPrev() },
                                        { shuffleEnabled = !shuffleEnabled; controller?.shuffleModeEnabled = shuffleEnabled },
                                        { repeatEnabled = !repeatEnabled; controller?.repeatMode = if (repeatEnabled) Player.REPEAT_MODE_ALL else Player.REPEAT_MODE_OFF },
                                        { toggleFavorite(track) }, { closeFullPlayer() },
                                        { target -> closeFullPlayer(); activeTab = MainTab.SETTINGS; settingsSubpage = target },
                                        { delta -> scope.launch { sheetProgress.snapTo((sheetProgress.value - delta).coerceIn(0f, 1f)) } },
                                        { if (sheetProgress.value < 0.72f) closeFullPlayer() else openFullPlayer() },
                                        onSoftHaptic = { HarmoniaHaptics.softSwell(context, hapticLevel) },
                                        onPlayHaptic = { HarmoniaHaptics.softThud(context, hapticLevel) },
                                        audioSpecs = currentAudioSpecs,
                                        keepScreenOn = keepScreenOn,
                                        oledDimCovers = oledDimCovers && isDarkTheme,
                                        invertWaveformSeek = invertWaveformSeek,
                                        motionExtreme = motionExtreme
                                    )
                                    }
                                    }
                                }
                            }
                        }

                        
                        androidx.compose.animation.AnimatedVisibility(
                            visible = lockNoticeText != null,
                            enter = androidx.compose.animation.fadeIn(androidx.compose.animation.core.tween(180)) + androidx.compose.animation.slideInVertically(androidx.compose.animation.core.tween(220)) { -it / 2 },
                            exit = androidx.compose.animation.fadeOut(androidx.compose.animation.core.tween(180)) + androidx.compose.animation.slideOutVertically(androidx.compose.animation.core.tween(180)) { -it / 2 },
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .statusBarsPadding()
                                .padding(top = 68.dp, start = 20.dp, end = 20.dp)
                                .zIndex(30f)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                color = colors.surface.copy(alpha = 0.94f),
                                shadowElevation = 10.dp,
                                modifier = Modifier.border(1.dp, colors.primary.copy(alpha = 0.28f), RoundedCornerShape(22.dp))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.Lock, null, tint = colors.primary, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = lockNoticeText.orEmpty(),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = colors.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        if (showPremiumDialog) {
                            HarmoniaPremiumSheet(
                                languageCode = lang.code,
                                isDark = isDarkTheme,
                                alreadyPremium = isFakePremium,
                                onUnlock = { isFakePremium = true },
                                onDismiss = { showPremiumDialog = false }
                            )
                        }

                        if (showExtremeWarning) {
                            HarmoniaExtremeWarningDialog(
                                lang = lang,
                                accent = accent,
                                onConfirmAndRestart = {
                                    showExtremeWarning = false
                                    motionExtreme = true
                                    prefs.edit().putBoolean("motion_extreme", true).commit()
                                    restartHarmoniaApp(context)
                                },
                                onDismiss = { showExtremeWarning = false }
                            )
                        }
                    }
                }
            }
        }
    }}
}
