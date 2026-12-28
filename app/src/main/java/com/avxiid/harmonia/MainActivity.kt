package com.avxiid.harmonia

import android.Manifest
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import android.graphics.Shader
import android.net.Uri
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
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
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
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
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
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.MoreExecutors
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

// Smooth fade-in AND fade-out at both ends (0.0 and 1.0) so reverse unfavorite NEVER snaps!
private const val LIQUID_WAVE_AGSL = """
uniform shader content;
uniform float2 resolution;
uniform float2 center;
uniform float progress;
uniform float strength;
uniform float radiusScale;

half4 main(float2 fragCoord) {
    float2 uv = fragCoord / resolution;
    float2 dir = uv - center;
    dir.x *= resolution.x / max(resolution.y, 1.0);
    float dist = length(dir);
    float radius = progress * radiusScale;
    float ringWidth = 0.11;
    float delta = dist - radius;
    float wave = exp(-(delta * delta) / (ringWidth * ringWidth));
    float edgeFade = smoothstep(0.0, 0.24, progress) * (1.0 - smoothstep(0.76, 1.0, progress));
    float env = edgeFade * wave * strength;
    float ripple = sin(delta * 20.0) * env;
    float2 offset = normalize(dir + float2(0.0001, 0.0001)) * ripple * resolution.y * 0.015;
    float2 sampleCoord = clamp(fragCoord + offset, float2(0.0), resolution);
    float b = env * 2.6;
    half4 c0 = content.eval(sampleCoord);
    if (b < 0.10) return c0;
    half4 c1 = content.eval(clamp(sampleCoord + float2(b, 0.0), float2(0.0), resolution));
    half4 c2 = content.eval(clamp(sampleCoord - float2(b, 0.0), float2(0.0), resolution));
    half4 c3 = content.eval(clamp(sampleCoord + float2(0.0, b), float2(0.0), resolution));
    half4 c4 = content.eval(clamp(sampleCoord - float2(0.0, b), float2(0.0), resolution));
    return (c0 * 2.0 + c1 + c2 + c3 + c4) / 6.0;
}
"""

private val AccentSwatches = listOf(
    Color(0xFF7C3AED), // Violet
    Color(0xFF38BDF8), // Sky
    Color(0xFF34D399), // Mint
    Color(0xFFF59E0B), // Amber
    Color(0xFFEC4899), // Pink
    Color(0xFFFB7185), // Coral
    Color(0xFF22D3EE), // Cyan
    Color(0xFF94A3B8)  // Monochrome placeholder (adapts to pure white on dark / pure black on light!)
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

object HarmoniaPrefs {
    private const val PREF_NAME = "harmonia_prefs_v7"
    fun prefs(context: Context) = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    fun saveFavorites(context: Context, ids: Set<Long>) {
        prefs(context).edit().putStringSet("fav_ids", ids.map { it.toString() }.toSet()).apply()
    }
    fun loadFavorites(context: Context): Set<Long> =
        prefs(context).getStringSet("fav_ids", emptySet())?.mapNotNull { it.toLongOrNull() }?.toSet() ?: emptySet()

    fun saveEqBands(context: Context, profileId: String, bands: List<EqBand>) {
        val raw = bands.joinToString(",") { it.gainDb.toString() }
        prefs(context).edit().putString("eq_gains_$profileId", raw).apply()
    }

    fun loadEqBandsForProfile(context: Context, profile: OutputProfile): List<EqBand> {
        val defaults = when (profile) {
            OutputProfile.REDMI_BUDS -> redmiBudsBands()
            OutputProfile.EDIFIER -> edifierBands()
            else -> defaultS21UltraBands()
        }
        val raw = prefs(context).getString("eq_gains_${profile.id}", null) ?: return defaults
        val parsed = raw.split(",").mapNotNull { it.toFloatOrNull() }
        return if (parsed.size == defaults.size) {
            defaults.mapIndexed { i, b -> b.copy(gainDb = parsed[i].coerceIn(-6f, 6f)) }
        } else defaults
    }
}

object HarmoniaHaptics {
    fun tick(context: Context, level: Int, heavy: Boolean = false) {
        if (level <= 0) return
        try {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager).defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            }
            if (!vibrator.hasVibrator()) return
            val effect = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val id = when {
                    heavy || level == 3 -> VibrationEffect.EFFECT_HEAVY_CLICK
                    level == 2 -> VibrationEffect.EFFECT_CLICK
                    else -> VibrationEffect.EFFECT_TICK
                }
                VibrationEffect.createPredefined(id)
            } else {
                VibrationEffect.createOneShot(if (heavy) 28L else 10L, VibrationEffect.DEFAULT_AMPLITUDE)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                vibrator.vibrate(effect, VibrationAttributes.Builder().setUsage(VibrationAttributes.USAGE_TOUCH).build())
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(effect)
            }
        } catch (_: Throwable) {}
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { HarmoniaRootApp() }
    }
}

@Composable
private fun resolveAccent(mode: AppThemeMode, index: Int): Color {
    if (index == AccentSwatches.lastIndex) {
        // Pure monochrome: white on dark themes, deep black on light/sepia themes
        return when (mode) {
            AppThemeMode.OLED, AppThemeMode.TONAL -> Color(0xFFFFFFFF)
            AppThemeMode.LIGHT, AppThemeMode.SEPIA -> Color(0xFF141416)
        }
    }
    return AccentSwatches[index]
}

@Composable
private fun buildColorScheme(mode: AppThemeMode, accent: Color) = when (mode) {
    AppThemeMode.OLED -> {
        val isMonoWhite = accent == Color(0xFFFFFFFF)
        darkColorScheme(
            primary = accent,
            onPrimary = if (isMonoWhite) Color.Black else Color.White,
            primaryContainer = accent.copy(if (isMonoWhite) 0.16f else 0.24f),
            onPrimaryContainer = Color(0xFFF8F7FC),
            background = Color.Black,
            onBackground = Color(0xFFF8F7FC),
            surface = Color(0xFF0B0A10),
            onSurface = Color(0xFFF8F7FC),
            surfaceVariant = Color(0xFF171521),
            onSurfaceVariant = Color(0xFFBDB8CC)
        )
    }
    AppThemeMode.TONAL -> {
        val isMonoWhite = accent == Color(0xFFFFFFFF)
        darkColorScheme(
            primary = accent,
            onPrimary = if (isMonoWhite) Color.Black else Color.White,
            primaryContainer = accent.copy(if (isMonoWhite) 0.18f else 0.28f),
            onPrimaryContainer = Color(0xFFF6F4FC),
            background = Color(0xFF13111C),
            onBackground = Color(0xFFF6F4FC),
            surface = Color(0xFF1B1826),
            onSurface = Color(0xFFF6F4FC),
            surfaceVariant = Color(0xFF262235),
            onSurfaceVariant = Color(0xFFC2BCD4)
        )
    }
    AppThemeMode.LIGHT -> lightColorScheme(
        primary = accent,
        onPrimary = Color.White,
        primaryContainer = accent.copy(0.14f),
        onPrimaryContainer = Color(0xFF14111E),
        background = Color(0xFFF7F5FB),
        onBackground = Color(0xFF14111E),
        surface = Color.White,
        onSurface = Color(0xFF14111E),
        surfaceVariant = Color(0xFFECE7F4),
        onSurfaceVariant = Color(0xFF564F68)
    )
    AppThemeMode.SEPIA -> lightColorScheme(
        primary = accent,
        onPrimary = Color.White,
        primaryContainer = accent.copy(0.16f),
        onPrimaryContainer = Color(0xFF221813),
        background = Color(0xFFF6EFE4),
        onBackground = Color(0xFF221813),
        surface = Color(0xFFFFFAF2),
        onSurface = Color(0xFF221813),
        surfaceVariant = Color(0xFFEBE0CE),
        onSurfaceVariant = Color(0xFF6B5A4E)
    )
}

@Composable
fun HarmoniaRootApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefs = remember { HarmoniaPrefs.prefs(context) }

    var lang by remember { mutableStateOf(AppLang.entries.firstOrNull { it.code == prefs.getString("lang", "ru") } ?: AppLang.RU) }
    var themeMode by remember { mutableStateOf(AppThemeMode.entries.firstOrNull { it.id == prefs.getString("theme", "oled") } ?: AppThemeMode.OLED) }
    var accentIndex by remember { mutableIntStateOf(prefs.getInt("accent_idx", 0).coerceIn(0, AccentSwatches.lastIndex)) }
    var playerStyle by remember { mutableStateOf(PlayerStyle.entries.firstOrNull { it.id == prefs.getString("player_style", "classic") } ?: PlayerStyle.CLASSIC) }
    var buttonStyle by remember { mutableStateOf(ButtonStyle.entries.firstOrNull { it.id == prefs.getString("btn_style", "expressive") } ?: ButtonStyle.EXPRESSIVE) }
    var seekbarStyle by remember { mutableStateOf(SeekbarStyle.entries.firstOrNull { it.id == prefs.getString("seek_style", "waveform") } ?: SeekbarStyle.WAVEFORM) }
    var animPreset by remember { mutableStateOf(AnimPreset.entries.firstOrNull { it.id == prefs.getString("anim_preset", "spring") } ?: AnimPreset.SPRING) }
    var visMode by remember { mutableStateOf(VisualizerMode.entries.firstOrNull { it.id == prefs.getString("vis_mode", "spectrum") } ?: VisualizerMode.SPECTRUM) }
    var outputProfile by remember { mutableStateOf(OutputProfile.entries.firstOrNull { it.id == prefs.getString("output_profile", "s21u") } ?: OutputProfile.S21U_SPEAKERS) }
    var trackSort by remember { mutableStateOf(TrackSort.entries.firstOrNull { it.id == prefs.getString("track_sort", "az") } ?: TrackSort.AZ) }
    var hapticLevel by remember { mutableIntStateOf(prefs.getInt("haptic_level", 1)) }
    var blurIntensity by remember { mutableFloatStateOf(prefs.getFloat("blur_dp", 22f)) }
    var beatGradientEnabled by remember { mutableStateOf(prefs.getBoolean("beat_gradient", true)) }
    var warmBassEnabled by remember { mutableStateOf(prefs.getBoolean("warm_bass", false)) }
    var topBalance by remember { mutableFloatStateOf(prefs.getFloat("top_bal", 1.18f)) }
    var bottomBalance by remember { mutableFloatStateOf(prefs.getFloat("bot_bal", 0.96f)) }
    var eqBands by remember { mutableStateOf(HarmoniaPrefs.loadEqBandsForProfile(context, outputProfile)) }
    var favoriteIds by remember { mutableStateOf(HarmoniaPrefs.loadFavorites(context)) }

    var activeTab by remember { mutableStateOf(MainTab.TRACKS) }
    var settingsSubpage by remember { mutableStateOf(SettingsSubpage.NONE) }
    var showFavoritesOnly by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var showSearch by remember { mutableStateOf(false) }
    var isPlayerExpanded by remember { mutableStateOf(false) }
    val sheetProgress = remember { Animatable(0f) }

    val tracksListState = rememberLazyListState()
    val favsListState = rememberLazyListState()

    val currentNavIndex = when {
        activeTab == MainTab.TRACKS && !showFavoritesOnly -> 0
        activeTab == MainTab.TRACKS && showFavoritesOnly -> 1
        activeTab == MainTab.SETTINGS -> 2
        else -> 3
    }

    val tracks = remember { mutableStateListOf<AudioTrack>() }
    var currentTrack by remember { mutableStateOf<AudioTrack?>(null) }
    var isPlaying by remember { mutableStateOf(false) }
    var shuffleEnabled by remember { mutableStateOf(false) }
    var repeatEnabled by remember { mutableStateOf(false) }
    var positionMs by remember { mutableLongStateOf(0L) }
    var durationMs by remember { mutableLongStateOf(1L) }
    var currentBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var currentWaveform by remember { mutableStateOf<FloatArray?>(null) }

    var hasAudioPerm by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(context, Manifest.permission.READ_MEDIA_AUDIO) == PackageManager.PERMISSION_GRANTED
            } else {
                ContextCompat.checkSelfPermission(context, Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED
            }
        )
    }
    var hasMicPerm by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED)
    }

    val audioPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
        val audioKey = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) Manifest.permission.READ_MEDIA_AUDIO else Manifest.permission.READ_EXTERNAL_STORAGE
        hasAudioPerm = result[audioKey] == true
    }
    val micPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        hasMicPerm = granted
        if (granted) HarmoniaAudioHub.startVisualizer(true)
    }

    LaunchedEffect(Unit) {
        val needed = mutableListOf<String>()
        val audioKey = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) Manifest.permission.READ_MEDIA_AUDIO else Manifest.permission.READ_EXTERNAL_STORAGE
        if (!hasAudioPerm) needed.add(audioKey)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) needed.add(Manifest.permission.POST_NOTIFICATIONS)
        if (needed.isNotEmpty()) audioPermLauncher.launch(needed.toTypedArray())
    }

    LaunchedEffect(hasAudioPerm) {
        if (hasAudioPerm) {
            val found = HarmoniaMediaScanner.scanTracksAsync(context)
            tracks.clear()
            tracks.addAll(found)
            if (currentTrack == null && found.isNotEmpty()) currentTrack = found.first()
        }
    }

    var controller by remember { mutableStateOf<MediaController?>(null) }
    DisposableEffect(Unit) {
        val token = SessionToken(context, ComponentName(context, PlaybackService::class.java))
        val future: ListenableFuture<MediaController> = MediaController.Builder(context, token).buildAsync()
        future.addListener({ try { controller = future.get() } catch (_: Throwable) {} }, MoreExecutors.directExecutor())
        onDispose { MediaController.releaseFuture(future) }
    }

    LaunchedEffect(controller, tracks.size) {
        val mc = controller ?: return@LaunchedEffect
        if (tracks.isNotEmpty() && mc.mediaItemCount == 0) {
            val allItems = tracks.map { t ->
                MediaItem.Builder().setMediaId(t.id.toString()).setUri(t.uri)
                    .setMediaMetadata(MediaMetadata.Builder().setTitle(t.title).setArtist(t.artist).build())
                    .build()
            }
            val startIdx = tracks.indexOfFirst { it.id == currentTrack?.id }.coerceAtLeast(0)
            mc.setMediaItems(allItems, startIdx, 0L)
            mc.repeatMode = if (repeatEnabled) Player.REPEAT_MODE_ALL else Player.REPEAT_MODE_OFF
            mc.shuffleModeEnabled = shuffleEnabled
            mc.prepare()
        }
    }

    DisposableEffect(controller) {
        val mc = controller ?: return@DisposableEffect onDispose {}
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
                if (playing && hasMicPerm) HarmoniaAudioHub.startVisualizer(true)
            }
            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                val id = mediaItem?.mediaId?.toLongOrNull()
                if (id != null) tracks.firstOrNull { it.id == id }?.let { currentTrack = it }
            }
        }
        mc.addListener(listener)
        isPlaying = mc.isPlaying
        onDispose { mc.removeListener(listener) }
    }

    LaunchedEffect(controller, isPlaying) {
        while (isActive) {
            val mc = controller
            if (mc != null) {
                positionMs = mc.currentPosition.coerceAtLeast(0L)
                if (mc.duration > 0L) durationMs = mc.duration
            }
            if (!isPlaying) HarmoniaAudioHub.decayWhenPaused()
            delay(if (isPlaying) 60L else 180L)
        }
    }

    val realSessionId by HarmoniaAudioHub.sessionId.collectAsState()
    val dspActive by HarmoniaAudioHub.dspActive.collectAsState()
    LaunchedEffect(realSessionId, warmBassEnabled, topBalance, bottomBalance, eqBands) {
        HarmoniaAudioHub.applyDsp(DspConfig(warmBassEnabled = warmBassEnabled, topGain = topBalance, bottomGain = bottomBalance, eqBands = eqBands))
        if (hasMicPerm && isPlaying) HarmoniaAudioHub.startVisualizer(true)
    }

    LaunchedEffect(currentTrack?.id) {
        val t = currentTrack ?: return@LaunchedEffect
        currentBitmap = HarmoniaMediaScanner.loadAlbumArt(context, t)
        currentWaveform = HarmoniaMediaScanner.getCachedWaveform(context, t.id)
        if (currentWaveform == null) currentWaveform = HarmoniaMediaScanner.extractRealWaveform(context, t)
        if (t.durationMs > 0) durationMs = t.durationMs
    }

    LaunchedEffect(
        lang, themeMode, accentIndex, playerStyle, buttonStyle, seekbarStyle,
        animPreset, visMode, outputProfile, trackSort, hapticLevel, blurIntensity, beatGradientEnabled,
        warmBassEnabled, topBalance, bottomBalance
    ) {
        prefs.edit()
            .putString("lang", lang.code).putString("theme", themeMode.id).putInt("accent_idx", accentIndex)
            .putString("player_style", playerStyle.id).putString("btn_style", buttonStyle.id)
            .putString("seek_style", seekbarStyle.id).putString("anim_preset", animPreset.id)
            .putString("vis_mode", visMode.id).putString("output_profile", outputProfile.id)
            .putString("track_sort", trackSort.id).putInt("haptic_level", hapticLevel)
            .putFloat("blur_dp", blurIntensity).putBoolean("beat_gradient", beatGradientEnabled)
            .putBoolean("warm_bass", warmBassEnabled).putFloat("top_bal", topBalance).putFloat("bot_bal", bottomBalance)
            .apply()
    }

    fun playTrack(track: AudioTrack, autoPlay: Boolean = true) {
        val mc = controller
        currentTrack = track
        if (mc != null) {
            val idx = tracks.indexOfFirst { it.id == track.id }
            if (idx >= 0 && mc.mediaItemCount == tracks.size) {
                mc.seekTo(idx, 0L)
            } else {
                val allItems = tracks.map { t ->
                    MediaItem.Builder().setMediaId(t.id.toString()).setUri(t.uri)
                        .setMediaMetadata(MediaMetadata.Builder().setTitle(t.title).setArtist(t.artist).build())
                        .build()
                }
                mc.setMediaItems(allItems, idx.coerceAtLeast(0), 0L)
                mc.prepare()
            }
            if (autoPlay) mc.play()
        }
        HarmoniaHaptics.tick(context, hapticLevel)
    }

    val pauseImpulse = remember { Animatable(0f) }
    fun triggerPauseImpulse() {
        scope.launch {
            pauseImpulse.snapTo(1f)
            pauseImpulse.animateTo(0f, tween(300, easing = FastOutSlowInEasing))
        }
    }

    fun togglePlayPause() {
        val mc = controller ?: return
        if (mc.mediaItemCount == 0 && tracks.isNotEmpty()) {
            playTrack(currentTrack ?: tracks.first(), true)
        } else if (mc.isPlaying) {
            mc.pause()
        } else {
            mc.play()
        }
        triggerPauseImpulse()
        HarmoniaHaptics.tick(context, hapticLevel, heavy = true)
    }

    fun skipNext() {
        val mc = controller
        if (mc != null && mc.mediaItemCount > 0) {
            mc.seekToNextMediaItem()
            triggerPauseImpulse()
            HarmoniaHaptics.tick(context, hapticLevel)
        }
    }

    fun skipPrev() {
        val mc = controller
        if (mc != null && mc.mediaItemCount > 0) {
            mc.seekToPreviousMediaItem()
            triggerPauseImpulse()
            HarmoniaHaptics.tick(context, hapticLevel)
        }
    }

    // Silky smooth Favorite wave + zero-cutoff reverse unfavorite exhale (1250 ms!)
    val liquidWave = remember { Animatable(0f) }
    var liquidActive by remember { mutableStateOf(false) }
    var liquidRemoving by remember { mutableStateOf(false) }
    var lastRemovedPulse by remember { mutableIntStateOf(0) }

    fun toggleFavorite(track: AudioTrack) {
        val updated = favoriteIds.toMutableSet()
        val adding = if (updated.contains(track.id)) { updated.remove(track.id); false } else { updated.add(track.id); true }
        favoriteIds = updated
        HarmoniaPrefs.saveFavorites(context, updated)
        HarmoniaHaptics.tick(context, hapticLevel, heavy = adding)
        scope.launch {
            liquidRemoving = !adding
            liquidActive = true
            if (adding) {
                liquidWave.snapTo(0f)
                liquidWave.animateTo(1f, tween(820, easing = FastOutSlowInEasing))
            } else {
                lastRemovedPulse++
                liquidWave.snapTo(1f)
                liquidWave.animateTo(0f, tween(1250, easing = FastOutSlowInEasing))
            }
            liquidActive = false
            liquidWave.snapTo(0f)
        }
    }

    fun openFullPlayer() {
        isPlayerExpanded = true
        scope.launch { sheetProgress.animateTo(1f, spring(animPreset.dampingRatio, animPreset.stiffness)) }
    }

    fun closeFullPlayer() {
        scope.launch {
            sheetProgress.animateTo(0f, spring(0.86f, 310f))
            isPlayerExpanded = false
        }
    }

    fun navigateToNavIndex(index: Int) {
        when (index.coerceIn(0, 3)) {
            0 -> { activeTab = MainTab.TRACKS; showFavoritesOnly = false }
            1 -> { activeTab = MainTab.TRACKS; showFavoritesOnly = true }
            2 -> { activeTab = MainTab.SETTINGS }
            3 -> { activeTab = MainTab.INFO; settingsSubpage = SettingsSubpage.NONE }
        }
        if (isPlayerExpanded) closeFullPlayer()
        HarmoniaHaptics.tick(context, hapticLevel)
    }

    BackHandler(enabled = showSearch || isPlayerExpanded || settingsSubpage != SettingsSubpage.NONE || activeTab != MainTab.TRACKS || showFavoritesOnly) {
        when {
            showSearch -> { showSearch = false; searchQuery = "" }
            isPlayerExpanded -> closeFullPlayer()
            settingsSubpage != SettingsSubpage.NONE -> settingsSubpage = SettingsSubpage.NONE
            activeTab != MainTab.TRACKS -> activeTab = MainTab.TRACKS
            showFavoritesOnly -> showFavoritesOnly = false
        }
    }

    val accent = resolveAccent(themeMode, accentIndex)
    val dynamicSwatches = AccentSwatches.dropLast(1) + listOf(
        when (themeMode) {
            AppThemeMode.OLED, AppThemeMode.TONAL -> Color(0xFFFFFFFF)
            AppThemeMode.LIGHT, AppThemeMode.SEPIA -> Color(0xFF141416)
        }
    )
    val colors = buildColorScheme(themeMode, accent)
    val friendlyDevice = remember { resolveFriendlyDeviceName(Build.MODEL) }
    val bassEnergy by HarmoniaAudioHub.bassEnergy.collectAsState()
    val midEnergy by HarmoniaAudioHub.midEnergy.collectAsState()
    val highEnergy by HarmoniaAudioHub.highEnergy.collectAsState()
    val fftBars by HarmoniaAudioHub.fftBars.collectAsState()

    val agslShader = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            try { RuntimeShader(LIQUID_WAVE_AGSL) } catch (_: Throwable) { null }
        } else null
    }

    MaterialTheme(colorScheme = colors, typography = HarmoniaTypography) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.background)
                .graphicsLayer {
                    val imp = pauseImpulse.value
                    val s = 1f - imp * 0.014f
                    scaleX = s; scaleY = s
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && liquidActive && agslShader != null && size.width > 0f && size.height > 0f) {
                        agslShader.setFloatUniform("resolution", size.width, size.height)
                        agslShader.setFloatUniform("center", 0.84f, 0.56f)
                        agslShader.setFloatUniform("progress", liquidWave.value)
                        agslShader.setFloatUniform("strength", (if (liquidRemoving) 0.52f else 0.78f) * (blurIntensity / 22f).coerceIn(0.4f, 1.25f))
                        agslShader.setFloatUniform("radiusScale", 0.58f)
                        renderEffect = RenderEffect.createRuntimeShaderEffect(agslShader, "content").asComposeRenderEffect()
                    } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        val b = (imp * 5.8f * (blurIntensity / 22f)) + (if (liquidActive) sin(liquidWave.value * PI).toFloat() * 3.8f else 0f)
                        renderEffect = if (b > 0.35f) RenderEffect.createBlurEffect(b, b, Shader.TileMode.CLAMP).asComposeRenderEffect() else null
                    }
                }
        ) {
            if (beatGradientEnabled && currentTrack != null) {
                val g = currentTrack!!.gradientColors
                val c1 = Color(g.first); val c2 = Color(g.second)
                Box(
                    modifier = Modifier.fillMaxSize().drawBehind {
                        val b = if (isPlaying) bassEnergy else 0f
                        val m = if (isPlaying) midEnergy else 0f
                        val h = if (isPlaying) highEnergy else 0f
                        drawRect(
                            brush = Brush.radialGradient(
                                listOf(c1.copy(0.08f + b * 0.24f), c2.copy(0.04f + m * 0.14f), Color.Transparent),
                                center = Offset(size.width * (0.35f + m * 0.3f), size.height * (0.28f + h * 0.18f)),
                                radius = size.maxDimension * (0.55f + b * 0.28f)
                            )
                        )
                    }
                )
            }

            Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
                Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(44.dp).clip(RoundedCornerShape(16.dp)).background(MaterialTheme.colorScheme.primaryContainer), contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.GraphicEq, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(26.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Harmonia for S21U", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        val rightLabel = if (outputProfile == OutputProfile.S21U_SPEAKERS) "Speakers" else outputProfile.label
                        Text("$friendlyDevice × $rightLabel", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    IconButtonCircle(Icons.Rounded.Language) {
                        lang = AppLang.entries[(lang.ordinal + 1) % AppLang.entries.size]
                        HarmoniaHaptics.tick(context, hapticLevel)
                    }
                    Spacer(Modifier.width(8.dp))
                    IconButtonCircle(if (themeMode == AppThemeMode.LIGHT || themeMode == AppThemeMode.SEPIA) Icons.Rounded.DarkMode else Icons.Rounded.LightMode) {
                        themeMode = AppThemeMode.entries[(themeMode.ordinal + 1) % AppThemeMode.entries.size]
                        HarmoniaHaptics.tick(context, hapticLevel)
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    AnimatedContent(
                        targetState = currentNavIndex,
                        transitionSpec = {
                            val dir = if (targetState > initialState) 1 else -1
                            (slideInHorizontally(tween(animPreset.durationMs.coerceAtMost(260))) { it / 8 * dir } + fadeIn(tween(220))) togetherWith
                                (slideOutHorizontally(tween(animPreset.durationMs.coerceAtMost(220))) { -it / 10 * dir } + fadeOut(tween(180)))
                        },
                        label = "nav_slide"
                    ) { navIdx ->
                        when (navIdx) {
                            0, 1 -> TracksScreen(
                                tracks = tracks,
                                currentTrack = currentTrack,
                                favoriteIds = favoriteIds,
                                showFavoritesOnly = navIdx == 1,
                                trackSort = trackSort,
                                showSearch = showSearch,
                                searchQuery = searchQuery,
                                listState = if (navIdx == 1) favsListState else tracksListState,
                                lang = lang,
                                accent = accent,
                                onSortChange = { trackSort = it; HarmoniaHaptics.tick(context, hapticLevel) },
                                onToggleSearch = { showSearch = !showSearch; if (!showSearch) searchQuery = "" },
                                onSearchChange = { searchQuery = it },
                                onRescan = {
                                    scope.launch {
                                        val found = HarmoniaMediaScanner.scanTracksAsync(context)
                                        tracks.clear(); tracks.addAll(found)
                                        HarmoniaHaptics.tick(context, hapticLevel)
                                    }
                                },
                                onTrackClick = { playTrack(it, true) },
                                onToggleFavorite = { toggleFavorite(it) }
                            )
                            2 -> SettingsScreen(
                                subpage = settingsSubpage,
                                onNavigate = { settingsSubpage = it; HarmoniaHaptics.tick(context, hapticLevel) },
                                lang = lang,
                                themeMode = themeMode,
                                accentIndex = accentIndex,
                                accentSwatches = dynamicSwatches,
                                playerStyle = playerStyle,
                                buttonStyle = buttonStyle,
                                seekbarStyle = seekbarStyle,
                                animPreset = animPreset,
                                outputProfile = outputProfile,
                                hapticLevel = hapticLevel,
                                blurIntensity = blurIntensity,
                                beatGradientEnabled = beatGradientEnabled,
                                warmBassEnabled = warmBassEnabled,
                                dspActive = dspActive,
                                realSessionId = realSessionId,
                                hasMicPerm = hasMicPerm,
                                topBalance = topBalance,
                                bottomBalance = bottomBalance,
                                eqBands = eqBands,
                                fftBars = fftBars,
                                onThemeChange = { themeMode = it },
                                onAccentChange = { accentIndex = it },
                                onPlayerStyleChange = { playerStyle = it },
                                onButtonStyleChange = { buttonStyle = it },
                                onSeekbarStyleChange = { seekbarStyle = it },
                                onAnimPresetChange = { animPreset = it },
                                onOutputChange = { profile ->
                                    outputProfile = profile
                                    eqBands = HarmoniaPrefs.loadEqBandsForProfile(context, profile)
                                },
                                onHapticChange = { hapticLevel = it; HarmoniaHaptics.tick(context, it, heavy = it == 3) },
                                onBlurChange = { blurIntensity = it },
                                onBeatGradientChange = { beatGradientEnabled = it },
                                onWarmBassToggle = { warmBassEnabled = !warmBassEnabled; HarmoniaHaptics.tick(context, hapticLevel, heavy = true) },
                                onBalanceChange = { t, b -> topBalance = t; bottomBalance = b },
                                onEqBandChange = { idx, gain ->
                                    val updated = eqBands.toMutableList().also { it[idx] = it[idx].copy(gainDb = gain) }
                                    eqBands = updated
                                    HarmoniaPrefs.saveEqBands(context, outputProfile.id, updated)
                                },
                                onEqPreset = { preset ->
                                    eqBands = preset
                                    HarmoniaPrefs.saveEqBands(context, outputProfile.id, preset)
                                },
                                onRequestMic = { micPermLauncher.launch(Manifest.permission.RECORD_AUDIO) }
                            )
                            else -> InfoScreen(lang = lang, friendlyDevice = friendlyDevice, accent = accent) {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://instagram.com/avxiid")))
                            }
                        }
                    }
                }

                currentTrack?.let { ct ->
                    MiniPlayerBar(
                        track = ct,
                        bitmap = currentBitmap,
                        isPlaying = isPlaying,
                        progressProvider = { (positionMs.toFloat() / durationMs.coerceAtLeast(1L)).coerceIn(0f, 1f) },
                        accent = accent,
                        onOpen = { openFullPlayer() },
                        onTogglePlay = { togglePlayPause() },
                        onNext = { skipNext() },
                        onPrev = { skipPrev() }
                    )
                }

                HarmoniaBottomNav(currentNavIndex = currentNavIndex, favCount = favoriteIds.size, lang = lang, onSelectIndex = { navigateToNavIndex(it) })
            }

            if (isPlayerExpanded || sheetProgress.value > 0.01f) {
                currentTrack?.let { track ->
                    FullPlayerScreen(
                        track = track,
                        bitmap = currentBitmap,
                        waveform = currentWaveform,
                        isPlaying = isPlaying,
                        isFavorite = favoriteIds.contains(track.id),
                        removePulse = lastRemovedPulse,
                        shuffleEnabled = shuffleEnabled,
                        repeatEnabled = repeatEnabled,
                        positionProvider = { positionMs },
                        durationMs = durationMs,
                        playerStyle = playerStyle,
                        buttonStyle = buttonStyle,
                        seekbarStyle = seekbarStyle,
                        visMode = visMode,
                        fftBars = fftBars,
                        friendlyDevice = friendlyDevice,
                        outputProfile = outputProfile,
                        accent = accent,
                        dspActive = dspActive,
                        warmBassEnabled = warmBassEnabled,
                        lang = lang,
                        blurIntensity = blurIntensity,
                        sheetProgress = sheetProgress.value,
                        currentNavIndex = currentNavIndex,
                        favCount = favoriteIds.size,
                        onSelectNavIndex = { navigateToNavIndex(it) },
                        onVisModeChange = { visMode = it },
                        onSeekTo = { targetMs -> positionMs = targetMs; controller?.seekTo(targetMs) },
                        onTogglePlay = { togglePlayPause() },
                        onNext = { skipNext() },
                        onPrev = { skipPrev() },
                        onToggleShuffle = {
                            shuffleEnabled = !shuffleEnabled
                            controller?.shuffleModeEnabled = shuffleEnabled
                        },
                        onToggleRepeat = {
                            repeatEnabled = !repeatEnabled
                            controller?.repeatMode = if (repeatEnabled) Player.REPEAT_MODE_ALL else Player.REPEAT_MODE_OFF
                        },
                        onToggleFavorite = { toggleFavorite(track) },
                        onCollapse = { closeFullPlayer() },
                        onQuickOpenSettings = { target ->
                            closeFullPlayer()
                            activeTab = MainTab.SETTINGS
                            settingsSubpage = target
                        },
                        onDragFraction = { delta -> scope.launch { sheetProgress.snapTo((sheetProgress.value - delta).coerceIn(0f, 1f)) } },
                        onDragEnd = { if (sheetProgress.value < 0.72f) closeFullPlayer() else openFullPlayer() }
                    )
                }
            }
        }
    }
}
