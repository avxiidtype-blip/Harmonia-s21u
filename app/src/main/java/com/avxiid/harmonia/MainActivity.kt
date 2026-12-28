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
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Sort
import androidx.compose.material.icons.rounded.Speaker
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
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
import kotlin.math.roundToInt
import kotlin.math.sin

private enum class TrackSort(val id: String, val ru: String, val uk: String, val en: String) {
    AZ("az", "А–Я", "А–Я", "A–Z"),
    ZA("za", "Я–А", "Я–А", "Z–A"),
    ARTIST("artist", "Артист", "Артист", "Artist"),
    LONGEST("longest", "Дольше", "Довше", "Longest"),
    SHORTEST("shortest", "Короче", "Коротше", "Shortest")
}

private const val LIQUID_WAVE_AGSL = """
uniform shader content;
uniform float2 resolution;
uniform float2 center;
uniform float progress;
uniform float strength;

half4 main(float2 fragCoord) {
    float2 uv = fragCoord / resolution;
    float2 dir = uv - center;
    dir.x *= resolution.x / max(resolution.y, 1.0);
    float dist = length(dir);
    float radius = progress * 1.45;
    float ringWidth = 0.22;
    float delta = dist - radius;
    float wave = exp(-(delta * delta) / (ringWidth * ringWidth));
    float env = (1.0 - progress) * wave * strength;
    float ripple = sin(delta * 26.0) * env;
    float2 offset = normalize(dir + float2(0.0001, 0.0001)) * ripple * resolution.y * 0.024;
    float2 sampleCoord = clamp(fragCoord + offset, float2(0.0), resolution);
    float b = env * 3.8;
    half4 c0 = content.eval(sampleCoord);
    if (b < 0.15) return c0;
    half4 c1 = content.eval(clamp(sampleCoord + float2(b, 0.0), float2(0.0), resolution));
    half4 c2 = content.eval(clamp(sampleCoord - float2(b, 0.0), float2(0.0), resolution));
    half4 c3 = content.eval(clamp(sampleCoord + float2(0.0, b), float2(0.0), resolution));
    half4 c4 = content.eval(clamp(sampleCoord - float2(0.0, b), float2(0.0), resolution));
    return (c0 * 2.0 + c1 + c2 + c3 + c4) / 6.0;
}
"""

private val AccentSwatches = listOf(
    Color(0xFF7C3AED),
    Color(0xFF38BDF8),
    Color(0xFF34D399),
    Color(0xFFF59E0B),
    Color(0xFFEC4899),
    Color(0xFFFB7185),
    Color(0xFF22D3EE)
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
    fun loadFavorites(context: Context): Set<Long> {
        return prefs(context).getStringSet("fav_ids", emptySet())
            ?.mapNotNull { it.toLongOrNull() }?.toSet() ?: emptySet()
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
                val ms = when {
                    heavy -> 28L
                    level == 3 -> 24L
                    level == 2 -> 14L
                    else -> 8L
                }
                VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE)
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val attrs = VibrationAttributes.Builder()
                    .setUsage(VibrationAttributes.USAGE_TOUCH)
                    .build()
                vibrator.vibrate(effect, attrs)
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
        setContent {
            HarmoniaRootApp()
        }
    }
}

@Composable
private fun buildColorScheme(mode: AppThemeMode, accent: Color) = when (mode) {
    AppThemeMode.OLED -> darkColorScheme(
        primary = accent,
        onPrimary = Color.White,
        primaryContainer = accent.copy(alpha = 0.24f),
        onPrimaryContainer = Color(0xFFF3EEFF),
        background = Color(0xFF000000),
        onBackground = Color(0xFFF8F7FC),
        surface = Color(0xFF0B0A10),
        onSurface = Color(0xFFF8F7FC),
        surfaceVariant = Color(0xFF171521),
        onSurfaceVariant = Color(0xFFBDB8CC)
    )
    AppThemeMode.TONAL -> darkColorScheme(
        primary = accent,
        onPrimary = Color.White,
        primaryContainer = accent.copy(alpha = 0.28f),
        onPrimaryContainer = Color(0xFFF5F1FF),
        background = Color(0xFF13111C),
        onBackground = Color(0xFFF6F4FC),
        surface = Color(0xFF1B1826),
        onSurface = Color(0xFFF6F4FC),
        surfaceVariant = Color(0xFF262235),
        onSurfaceVariant = Color(0xFFC2BCD4)
    )
    AppThemeMode.LIGHT -> lightColorScheme(
        primary = accent,
        onPrimary = Color.White,
        primaryContainer = accent.copy(alpha = 0.16f),
        onPrimaryContainer = Color(0xFF26124A),
        background = Color(0xFFF7F5FB),
        onBackground = Color(0xFF14111E),
        surface = Color(0xFFFFFFFF),
        onSurface = Color(0xFF14111E),
        surfaceVariant = Color(0xFFECE7F4),
        onSurfaceVariant = Color(0xFF564F68)
    )
    AppThemeMode.SEPIA -> lightColorScheme(
        primary = accent,
        onPrimary = Color.White,
        primaryContainer = accent.copy(alpha = 0.18f),
        onPrimaryContainer = Color(0xFF2D1A12),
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

    var lang by remember {
        mutableStateOf(AppLang.entries.firstOrNull { it.code == prefs.getString("lang", "ru") } ?: AppLang.RU)
    }
    var themeMode by remember {
        mutableStateOf(AppThemeMode.entries.firstOrNull { it.id == prefs.getString("theme", "oled") } ?: AppThemeMode.OLED)
    }
    var accentIndex by remember { mutableIntStateOf(prefs.getInt("accent_idx", 0).coerceIn(0, AccentSwatches.lastIndex)) }
    var playerStyle by remember {
        mutableStateOf(PlayerStyle.entries.firstOrNull { it.id == prefs.getString("player_style", "classic") } ?: PlayerStyle.CLASSIC)
    }
    var buttonStyle by remember {
        mutableStateOf(ButtonStyle.entries.firstOrNull { it.id == prefs.getString("btn_style", "expressive") } ?: ButtonStyle.EXPRESSIVE)
    }
    var seekbarStyle by remember {
        mutableStateOf(SeekbarStyle.entries.firstOrNull { it.id == prefs.getString("seek_style", "waveform") } ?: SeekbarStyle.WAVEFORM)
    }
    var animPreset by remember {
        mutableStateOf(AnimPreset.entries.firstOrNull { it.id == prefs.getString("anim_preset", "spring") } ?: AnimPreset.SPRING)
    }
    var visMode by remember {
        mutableStateOf(VisualizerMode.entries.firstOrNull { it.id == prefs.getString("vis_mode", "spectrum") } ?: VisualizerMode.SPECTRUM)
    }
    var outputProfile by remember {
        mutableStateOf(OutputProfile.entries.firstOrNull { it.id == prefs.getString("output_profile", "s21u") } ?: OutputProfile.S21U_SPEAKERS)
    }
    var trackSort by remember {
        mutableStateOf(TrackSort.entries.firstOrNull { it.id == prefs.getString("track_sort", "az") } ?: TrackSort.AZ)
    }
    var hapticLevel by remember { mutableIntStateOf(prefs.getInt("haptic_level", 1)) }
    var blurIntensity by remember { mutableFloatStateOf(prefs.getFloat("blur_dp", 22f)) }
    var beatGradientEnabled by remember { mutableStateOf(prefs.getBoolean("beat_gradient", true)) }
    var warmBassEnabled by remember { mutableStateOf(prefs.getBoolean("warm_bass", false)) }
    var topBalance by remember { mutableFloatStateOf(prefs.getFloat("top_bal", 1.18f)) }
    var bottomBalance by remember { mutableFloatStateOf(prefs.getFloat("bot_bal", 0.96f)) }
    var eqBands by remember { mutableStateOf(defaultS21UltraBands()) }
    var favoriteIds by remember { mutableStateOf(HarmoniaPrefs.loadFavorites(context)) }

    var activeTab by remember { mutableStateOf(MainTab.TRACKS) }
    var settingsSubpage by remember { mutableStateOf(SettingsSubpage.NONE) }
    var showFavoritesOnly by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var showSearch by remember { mutableStateOf(false) }
    var isPlayerExpanded by remember { mutableStateOf(false) }
    val sheetProgress = remember { Animatable(0f) }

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
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        )
    }

    val audioPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
        val audioKey = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_AUDIO
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }
        hasAudioPerm = result[audioKey] == true
        hasMicPerm = result[Manifest.permission.RECORD_AUDIO] == true ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        if (hasMicPerm) {
            HarmoniaAudioHub.startVisualizer(true)
        }
    }

    val micPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        hasMicPerm = granted
        if (granted) {
            HarmoniaAudioHub.startVisualizer(true)
        }
    }

    LaunchedEffect(Unit) {
        val needed = mutableListOf<String>()
        val audioKey = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_AUDIO
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }
        if (!hasAudioPerm) needed.add(audioKey)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            needed.add(Manifest.permission.POST_NOTIFICATIONS)
        }
        if (!hasMicPerm) needed.add(Manifest.permission.RECORD_AUDIO)
        if (needed.isNotEmpty()) {
            audioPermLauncher.launch(needed.toTypedArray())
        }
    }

    LaunchedEffect(hasAudioPerm) {
        if (hasAudioPerm) {
            val found = HarmoniaMediaScanner.scanTracks(context)
            tracks.clear()
            tracks.addAll(found)
            if (currentTrack == null && found.isNotEmpty()) {
                currentTrack = found.first()
            }
            scope.launch {
                for (t in found) {
                    if (HarmoniaMediaScanner.getCachedWaveform(context, t.id) == null) {
                        val peaks = HarmoniaMediaScanner.extractRealWaveform(context, t)
                        if (currentTrack?.id == t.id && peaks != null) {
                            currentWaveform = peaks
                        }
                    }
                }
            }
        }
    }

    var controller by remember { mutableStateOf<MediaController?>(null) }
    DisposableEffect(Unit) {
        val token = SessionToken(context, ComponentName(context, PlaybackService::class.java))
        val future: ListenableFuture<MediaController> = MediaController.Builder(context, token).buildAsync()
        future.addListener({
            try { controller = future.get() } catch (_: Throwable) {}
        }, MoreExecutors.directExecutor())
        onDispose { MediaController.releaseFuture(future) }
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
                if (id != null) {
                    tracks.firstOrNull { it.id == id }?.let { currentTrack = it }
                }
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
                val d = mc.duration
                if (d > 0L) durationMs = d
            }
            if (!isPlaying) HarmoniaAudioHub.decayWhenPaused()
            delay(if (isPlaying) 60L else 180L)
        }
    }

    val realSessionId by HarmoniaAudioHub.sessionId.collectAsState()
    val dspActive by HarmoniaAudioHub.dspActive.collectAsState()
    LaunchedEffect(realSessionId, warmBassEnabled, topBalance, bottomBalance, eqBands) {
        val cfg = DspConfig(
            warmBassEnabled = warmBassEnabled,
            topGain = topBalance,
            bottomGain = bottomBalance,
            eqBands = eqBands
        )
        HarmoniaAudioHub.applyDsp(cfg)
        if (hasMicPerm && isPlaying) HarmoniaAudioHub.startVisualizer(true)
    }

    LaunchedEffect(currentTrack?.id) {
        val t = currentTrack ?: return@LaunchedEffect
        currentBitmap = HarmoniaMediaScanner.loadAlbumArt(context, t)
        currentWaveform = HarmoniaMediaScanner.getCachedWaveform(context, t.id)
        if (currentWaveform == null) {
            currentWaveform = HarmoniaMediaScanner.extractRealWaveform(context, t)
        }
        if (t.durationMs > 0) durationMs = t.durationMs
    }

    LaunchedEffect(
        lang, themeMode, accentIndex, playerStyle, buttonStyle, seekbarStyle,
        animPreset, visMode, outputProfile, trackSort, hapticLevel, blurIntensity, beatGradientEnabled,
        warmBassEnabled, topBalance, bottomBalance
    ) {
        prefs.edit()
            .putString("lang", lang.code)
            .putString("theme", themeMode.id)
            .putInt("accent_idx", accentIndex)
            .putString("player_style", playerStyle.id)
            .putString("btn_style", buttonStyle.id)
            .putString("seek_style", seekbarStyle.id)
            .putString("anim_preset", animPreset.id)
            .putString("vis_mode", visMode.id)
            .putString("output_profile", outputProfile.id)
            .putString("track_sort", trackSort.id)
            .putInt("haptic_level", hapticLevel)
            .putFloat("blur_dp", blurIntensity)
            .putBoolean("beat_gradient", beatGradientEnabled)
            .putBoolean("warm_bass", warmBassEnabled)
            .putFloat("top_bal", topBalance)
            .putFloat("bot_bal", bottomBalance)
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
                    MediaItem.Builder()
                        .setMediaId(t.id.toString())
                        .setUri(t.uri)
                        .setMediaMetadata(
                            MediaMetadata.Builder()
                                .setTitle(t.title)
                                .setArtist(t.artist)
                                .build()
                        ).build()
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
            pauseImpulse.animateTo(
                0f,
                animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing)
            )
        }
    }

    fun togglePlayPause() {
        val mc = controller ?: return
        if (currentTrack == null && tracks.isNotEmpty()) {
            playTrack(tracks.first(), true)
        } else if (mc.isPlaying) {
            mc.pause()
        } else {
            mc.play()
        }
        triggerPauseImpulse()
        HarmoniaHaptics.tick(context, hapticLevel, heavy = true)
    }

    fun skipNext() {
        if (tracks.isEmpty()) return
        val idx = tracks.indexOfFirst { it.id == currentTrack?.id }
        val next = if (shuffleEnabled) tracks.random() else tracks[(idx + 1) % tracks.size]
        playTrack(next, true)
        triggerPauseImpulse()
    }

    fun skipPrev() {
        if (tracks.isEmpty()) return
        val idx = tracks.indexOfFirst { it.id == currentTrack?.id }
        val prevIdx = if (idx <= 0) tracks.lastIndex else idx - 1
        playTrack(tracks[prevIdx], true)
        triggerPauseImpulse()
    }

    val liquidWave = remember { Animatable(0f) }
    var liquidActive by remember { mutableStateOf(false) }
    var liquidCenter by remember { mutableStateOf(Offset(0.85f, 0.56f)) }
    fun toggleFavorite(track: AudioTrack) {
        val updated = favoriteIds.toMutableSet()
        val adding = if (updated.contains(track.id)) {
            updated.remove(track.id); false
        } else {
            updated.add(track.id); true
        }
        favoriteIds = updated
        HarmoniaPrefs.saveFavorites(context, updated)
        HarmoniaHaptics.tick(context, hapticLevel, heavy = adding)
        if (adding) {
            scope.launch {
                liquidActive = true
                liquidWave.snapTo(0.01f)
                liquidWave.animateTo(
                    1f,
                    animationSpec = tween(durationMillis = 1250, easing = FastOutSlowInEasing)
                )
                liquidActive = false
                liquidWave.snapTo(0f)
            }
        }
    }

    fun openFullPlayer() {
        isPlayerExpanded = true
        scope.launch {
            sheetProgress.animateTo(
                1f,
                spring(dampingRatio = animPreset.dampingRatio, stiffness = animPreset.stiffness)
            )
        }
    }

    fun closeFullPlayer() {
        scope.launch {
            sheetProgress.animateTo(
                0f,
                spring(dampingRatio = animPreset.dampingRatio, stiffness = animPreset.stiffness)
            )
            isPlayerExpanded = false
        }
    }

    BackHandler(
        enabled = showSearch || isPlayerExpanded || settingsSubpage != SettingsSubpage.NONE || activeTab != MainTab.TRACKS || showFavoritesOnly
    ) {
        when {
            showSearch -> { showSearch = false; searchQuery = "" }
            isPlayerExpanded -> closeFullPlayer()
            settingsSubpage != SettingsSubpage.NONE -> settingsSubpage = SettingsSubpage.NONE
            activeTab != MainTab.TRACKS -> activeTab = MainTab.TRACKS
            showFavoritesOnly -> showFavoritesOnly = false
        }
    }

    val accent = AccentSwatches[accentIndex]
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
                    val s = 1f - imp * 0.015f
                    scaleX = s
                    scaleY = s

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && liquidActive && agslShader != null && size.width > 0f && size.height > 0f) {
                        agslShader.setFloatUniform("resolution", size.width, size.height)
                        agslShader.setFloatUniform("center", liquidCenter.x, liquidCenter.y)
                        agslShader.setFloatUniform("progress", liquidWave.value)
                        agslShader.setFloatUniform("strength", (blurIntensity / 22f).coerceIn(0.4f, 1.5f))
                        renderEffect = RenderEffect
                            .createRuntimeShaderEffect(agslShader, "content")
                            .asComposeRenderEffect()
                    } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        val b = (imp * 6.5f * (blurIntensity / 22f)) +
                            (if (liquidActive) sin(liquidWave.value * PI).toFloat() * 5.5f else 0f)
                        renderEffect = if (b > 0.35f) {
                            RenderEffect.createBlurEffect(b, b, Shader.TileMode.CLAMP).asComposeRenderEffect()
                        } else null
                    }
                }
        ) {
            if (beatGradientEnabled && currentTrack != null) {
                val trackGrad = currentTrack!!.gradientColors
                val c1 = Color(trackGrad.first)
                val c2 = Color(trackGrad.second)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .drawBehind {
                            val b = if (isPlaying) bassEnergy else 0f
                            val m = if (isPlaying) midEnergy else 0f
                            val h = if (isPlaying) highEnergy else 0f
                            drawRect(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        c1.copy(alpha = 0.08f + b * 0.24f),
                                        c2.copy(alpha = 0.04f + m * 0.14f),
                                        Color.Transparent
                                    ),
                                    center = Offset(
                                        size.width * (0.35f + m * 0.3f),
                                        size.height * (0.28f + h * 0.18f)
                                    ),
                                    radius = size.maxDimension * (0.55f + b * 0.28f)
                                )
                            )
                        }
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
            ) {
                HarmoniaHeader(
                    friendlyDevice = friendlyDevice,
                    outputProfile = outputProfile,
                    themeMode = themeMode,
                    lang = lang,
                    onToggleLang = {
                        val next = AppLang.entries[(lang.ordinal + 1) % AppLang.entries.size]
                        lang = next
                        HarmoniaHaptics.tick(context, hapticLevel)
                    },
                    onToggleTheme = {
                        val next = AppThemeMode.entries[(themeMode.ordinal + 1) % AppThemeMode.entries.size]
                        themeMode = next
                        HarmoniaHaptics.tick(context, hapticLevel)
                    }
                )

                Box(modifier = Modifier.weight(1f)) {
                    AnimatedContent(
                        targetState = activeTab,
                        transitionSpec = {
                            fadeIn(tween(animPreset.durationMs.coerceAtMost(240))) togetherWith
                                fadeOut(tween(animPreset.durationMs.coerceAtMost(180)))
                        },
                        label = "tab_switch"
                    ) { tab ->
                        when (tab) {
                            MainTab.TRACKS -> TracksScreen(
                                tracks = tracks,
                                currentTrack = currentTrack,
                                favoriteIds = favoriteIds,
                                showFavoritesOnly = showFavoritesOnly,
                                trackSort = trackSort,
                                showSearch = showSearch,
                                searchQuery = searchQuery,
                                lang = lang,
                                accent = accent,
                                onSortChange = {
                                    trackSort = it
                                    HarmoniaHaptics.tick(context, hapticLevel)
                                },
                                onToggleSearch = {
                                    showSearch = !showSearch
                                    if (!showSearch) searchQuery = ""
                                },
                                onSearchChange = { searchQuery = it },
                                onRescan = {
                                    val found = HarmoniaMediaScanner.scanTracks(context)
                                    tracks.clear(); tracks.addAll(found)
                                    HarmoniaHaptics.tick(context, hapticLevel)
                                },
                                onTrackClick = { t -> playTrack(t, true) },
                                onToggleFavorite = { t -> toggleFavorite(t) }
                            )
                            MainTab.SETTINGS -> SettingsScreen(
                                subpage = settingsSubpage,
                                onNavigate = { settingsSubpage = it },
                                lang = lang,
                                themeMode = themeMode,
                                accentIndex = accentIndex,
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
                                onOutputChange = { outputProfile = it },
                                onHapticChange = {
                                    hapticLevel = it
                                    HarmoniaHaptics.tick(context, it, heavy = it == 3)
                                },
                                onBlurChange = { blurIntensity = it },
                                onBeatGradientChange = { beatGradientEnabled = it },
                                onWarmBassToggle = {
                                    warmBassEnabled = !warmBassEnabled
                                    HarmoniaHaptics.tick(context, hapticLevel, heavy = true)
                                },
                                onBalanceChange = { t, b -> topBalance = t; bottomBalance = b },
                                onEqBandChange = { idx, gain ->
                                    eqBands = eqBands.toMutableList().also {
                                        it[idx] = it[idx].copy(gainDb = gain)
                                    }
                                },
                                onEqPreset = { eqBands = it },
                                onRequestMic = { micPermLauncher.launch(Manifest.permission.RECORD_AUDIO) }
                            )
                            MainTab.INFO -> InfoScreen(
                                lang = lang,
                                friendlyDevice = friendlyDevice,
                                onOpenInstagram = {
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://instagram.com/avxiid"))
                                    context.startActivity(intent)
                                }
                            )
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

                HarmoniaBottomNav(
                    activeTab = activeTab,
                    showFavoritesOnly = showFavoritesOnly,
                    favCount = favoriteIds.size,
                    lang = lang,
                    onSelectTracks = {
                        activeTab = MainTab.TRACKS
                        showFavoritesOnly = false
                        HarmoniaHaptics.tick(context, hapticLevel)
                    },
                    onSelectFavorites = {
                        activeTab = MainTab.TRACKS
                        showFavoritesOnly = true
                        HarmoniaHaptics.tick(context, hapticLevel)
                    },
                    onSelectSettings = {
                        activeTab = MainTab.SETTINGS
                        HarmoniaHaptics.tick(context, hapticLevel)
                    },
                    onSelectInfo = {
                        activeTab = MainTab.INFO
                        settingsSubpage = SettingsSubpage.NONE
                        HarmoniaHaptics.tick(context, hapticLevel)
                    }
                )
            }

            if (isPlayerExpanded || sheetProgress.value > 0.01f) {
                val track = currentTrack
                if (track != null) {
                    FullPlayerScreen(
                        track = track,
                        bitmap = currentBitmap,
                        waveform = currentWaveform,
                        isPlaying = isPlaying,
                        isFavorite = favoriteIds.contains(track.id),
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
                        sheetProgress = sheetProgress.value,
                        onVisModeChange = { visMode = it },
                        onSeekTo = { targetMs ->
                            positionMs = targetMs
                            controller?.seekTo(targetMs)
                        },
                        onTogglePlay = { togglePlayPause() },
                        onNext = { skipNext() },
                        onPrev = { skipPrev() },
                        onToggleShuffle = { shuffleEnabled = !shuffleEnabled },
                        onToggleRepeat = { repeatEnabled = !repeatEnabled },
                        onToggleFavorite = { toggleFavorite(track) },
                        onCollapse = { closeFullPlayer() },
                        onQuickOpenSettings = { target ->
                            closeFullPlayer()
                            activeTab = MainTab.SETTINGS
                            settingsSubpage = target
                        },
                        onDragFraction = { deltaFraction ->
                            scope.launch {
                                val target = (sheetProgress.value - deltaFraction).coerceIn(0f, 1f)
                                sheetProgress.snapTo(target)
                            }
                        },
                        onDragEnd = {
                            if (sheetProgress.value < 0.72f) closeFullPlayer() else openFullPlayer()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun HarmoniaHeader(
    friendlyDevice: String,
    outputProfile: OutputProfile,
    themeMode: AppThemeMode,
    lang: AppLang,
    onToggleLang: () -> Unit,
    onToggleTheme: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.GraphicEq,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(26.dp)
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Harmonia for S21U",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            val rightLabel = if (outputProfile == OutputProfile.S21U_SPEAKERS) "Speakers" else outputProfile.label
            Text(
                text = "$friendlyDevice × $rightLabel",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        IconButtonCircle(icon = Icons.Rounded.Language, onClick = onToggleLang)
        Spacer(Modifier.width(8.dp))
        IconButtonCircle(
            icon = if (themeMode == AppThemeMode.LIGHT || themeMode == AppThemeMode.SEPIA) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
            onClick = onToggleTheme
        )
    }
}

@Composable
private fun IconButtonCircle(icon: ImageVector, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.size(42.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
private fun TrackCoverArt(
    track: AudioTrack,
    bitmap: Bitmap?,
    sizeDp: Int,
    cornerDp: Int = 16
) {
    val shape = RoundedCornerShape(cornerDp.dp)
    if (bitmap != null) {
        Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = track.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(sizeDp.dp)
                .clip(shape)
        )
    } else {
        Box(
            modifier = Modifier
                .size(sizeDp.dp)
                .clip(shape)
                .background(
                    Brush.linearGradient(
                        listOf(Color(track.gradientColors.first), Color(track.gradientColors.second))
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = track.initials,
                color = Color.White,
                fontWeight = FontWeight.Black,
                fontSize = (sizeDp * 0.36f).sp
            )
        }
    }
}

@Composable
private fun TracksScreen(
    tracks: List<AudioTrack>,
    currentTrack: AudioTrack?,
    favoriteIds: Set<Long>,
    showFavoritesOnly: Boolean,
    trackSort: TrackSort,
    showSearch: Boolean,
    searchQuery: String,
    lang: AppLang,
    accent: Color,
    onSortChange: (TrackSort) -> Unit,
    onToggleSearch: () -> Unit,
    onSearchChange: (String) -> Unit,
    onRescan: () -> Unit,
    onTrackClick: (AudioTrack) -> Unit,
    onToggleFavorite: (AudioTrack) -> Unit
) {
    val context = LocalContext.current
    var sortMenuOpen by remember { mutableStateOf(false) }

    val filtered = remember(tracks.size, showFavoritesOnly, searchQuery, favoriteIds, trackSort) {
        val base = tracks.filter { t ->
            val okFav = !showFavoritesOnly || favoriteIds.contains(t.id)
            val q = searchQuery.trim().lowercase()
            val okQ = q.isEmpty() || t.title.lowercase().contains(q) || t.artist.lowercase().contains(q)
            okFav && okQ
        }
        when (trackSort) {
            TrackSort.AZ -> base.sortedBy { it.title.lowercase() }
            TrackSort.ZA -> base.sortedByDescending { it.title.lowercase() }
            TrackSort.ARTIST -> base.sortedBy { it.artist.lowercase() }
            TrackSort.LONGEST -> base.sortedByDescending { it.durationMs }
            TrackSort.SHORTEST -> base.sortedBy { it.durationMs }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Clean header bar: Section count + Sort dropdown + Search + Refresh (Favorites moved to bottom!)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (showFavoritesOnly) {
                        when (lang) { AppLang.UK -> "Обране"; AppLang.EN -> "Favorites"; else -> "Избранное" }
                    } else {
                        when (lang) { AppLang.UK -> "Всі треки"; AppLang.EN -> "All tracks"; else -> "Все треки" }
                    },
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "${filtered.size}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Box {
                Surface(
                    onClick = { sortMenuOpen = true },
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Sort, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = when (lang) { AppLang.UK -> trackSort.uk; AppLang.EN -> trackSort.en; else -> trackSort.ru },
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                DropdownMenu(
                    expanded = sortMenuOpen,
                    onDismissRequest = { sortMenuOpen = false }
                ) {
                    TrackSort.entries.forEach { s ->
                        val label = when (lang) { AppLang.UK -> s.uk; AppLang.EN -> s.en; else -> s.ru }
                        DropdownMenuItem(
                            text = { Text(label, fontWeight = if (s == trackSort) FontWeight.ExtraBold else FontWeight.SemiBold) },
                            trailingIcon = {
                                if (s == trackSort) Icon(Icons.Rounded.Check, null, tint = accent, modifier = Modifier.size(18.dp))
                            },
                            onClick = {
                                onSortChange(s)
                                sortMenuOpen = false
                            }
                        )
                    }
                }
            }
            Spacer(Modifier.width(8.dp))
            IconButtonCircle(icon = Icons.Rounded.Search, onClick = onToggleSearch)
            Spacer(Modifier.width(8.dp))
            IconButtonCircle(icon = Icons.Rounded.Refresh, onClick = onRescan)
        }

        if (showSearch) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text(if (lang == AppLang.EN) "Search tracks..." else "Поиск треков...") },
                singleLine = true,
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = accent,
                    unfocusedBorderColor = MaterialTheme.colorScheme.surfaceVariant
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            )
        }

        if (filtered.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        if (showFavoritesOnly) Icons.Rounded.FavoriteBorder else Icons.Rounded.MusicNote,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.size(44.dp)
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = if (showFavoritesOnly) {
                            when (lang) { AppLang.UK -> "Поки немає обраних"; AppLang.EN -> "No favorites yet"; else -> "Пока нет избранных" }
                        } else {
                            if (lang == AppLang.EN) "No tracks found" else "Треки не найдены"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(
                    items = filtered,
                    key = { it.id },
                    contentType = { "track_row" }
                ) { track ->
                    val isSelected = currentTrack?.id == track.id
                    val isFav = favoriteIds.contains(track.id)
                    var rowBmp by remember(track.id) { mutableStateOf<Bitmap?>(null) }
                    LaunchedEffect(track.id) {
                        rowBmp = HarmoniaMediaScanner.loadAlbumArt(context, track)
                    }

                    Surface(
                        onClick = { onTrackClick(track) },
                        shape = RoundedCornerShape(24.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TrackCoverArt(track = track, bitmap = rowBmp, sizeDp = 52, cornerDp = 16)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = track.title,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = track.artist,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(horizontalAlignment = Alignment.End) {
                                Surface(
                                    shape = CircleShape,
                                    color = if (track.qualityLabel == "LOSSLESS") accent.copy(alpha = 0.22f)
                                    else MaterialTheme.colorScheme.surfaceVariant
                                ) {
                                    Text(
                                        text = "${track.extension} · ${track.qualityLabel}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (track.qualityLabel == "LOSSLESS") accent else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                Spacer(Modifier.height(4.dp))
                                Icon(
                                    imageVector = if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                    contentDescription = null,
                                    tint = if (isFav) accent else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                    modifier = Modifier
                                        .size(19.dp)
                                        .clickable { onToggleFavorite(track) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterPill(label: String, active: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (active) Color.White else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp)
        )
    }
}

@Composable
private fun MiniPlayerBar(
    track: AudioTrack,
    bitmap: Bitmap?,
    isPlaying: Boolean,
    progressProvider: () -> Float,
    accent: Color,
    onOpen: () -> Unit,
    onTogglePlay: () -> Unit,
    onNext: () -> Unit,
    onPrev: () -> Unit
) {
    var dragAccum by remember { mutableFloatStateOf(0f) }

    Surface(
        onClick = onOpen,
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 6.dp)
            .pointerInput(track.id) {
                detectHorizontalDragGestures(
                    onDragStart = { dragAccum = 0f },
                    onHorizontalDrag = { _, dragAmount -> dragAccum += dragAmount },
                    onDragEnd = {
                        when {
                            dragAccum < -90f -> onNext()
                            dragAccum > 90f -> onPrev()
                        }
                        dragAccum = 0f
                    }
                )
            }
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TrackCoverArt(track = track, bitmap = bitmap, sizeDp = 46, cornerDp = 14)
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = track.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = track.artist,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(8.dp))
                Surface(
                    onClick = onTogglePlay,
                    shape = CircleShape,
                    color = accent,
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Spacer(Modifier.width(4.dp))
                Surface(
                    onClick = onNext,
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.SkipNext, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(20.dp))
                    }
                }
            }
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
            ) {
                val p = progressProvider().coerceIn(0f, 1f)
                drawRect(color = accent.copy(alpha = 0.2f), size = size)
                drawRect(color = accent, size = Size(size.width * p, size.height))
            }
        }
    }
}

@Composable
private fun HarmoniaBottomNav(
    activeTab: MainTab,
    showFavoritesOnly: Boolean,
    favCount: Int,
    lang: AppLang,
    onSelectTracks: () -> Unit,
    onSelectFavorites: () -> Unit,
    onSelectSettings: () -> Unit,
    onSelectInfo: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(32.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            NavPill(
                icon = Icons.Rounded.MusicNote,
                label = when (lang) { AppLang.UK -> "Треки"; AppLang.EN -> "Tracks"; else -> "Треки" },
                selected = activeTab == MainTab.TRACKS && !showFavoritesOnly,
                onClick = onSelectTracks
            )
            NavPill(
                icon = Icons.Rounded.Favorite,
                label = if (favCount > 0) "$favCount" else when (lang) { AppLang.UK -> "Обране"; AppLang.EN -> "Fav"; else -> "Любимые" },
                selected = activeTab == MainTab.TRACKS && showFavoritesOnly,
                onClick = onSelectFavorites
            )
            NavPill(
                icon = Icons.Rounded.Tune,
                label = when (lang) { AppLang.UK -> "Опції"; AppLang.EN -> "Options"; else -> "Опции" },
                selected = activeTab == MainTab.SETTINGS,
                onClick = onSelectSettings
            )
            NavPill(
                icon = Icons.Rounded.Info,
                label = when (lang) { AppLang.UK -> "Інфо"; AppLang.EN -> "Info"; else -> "Инфо" },
                selected = activeTab == MainTab.INFO,
                onClick = onSelectInfo
            )
        }
    }
}

@Composable
private fun NavPill(icon: ImageVector, label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 15.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
            if (selected) {
                Spacer(Modifier.width(6.dp))
                Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
private fun FullPlayerScreen(
    track: AudioTrack,
    bitmap: Bitmap?,
    waveform: FloatArray?,
    isPlaying: Boolean,
    isFavorite: Boolean,
    shuffleEnabled: Boolean,
    repeatEnabled: Boolean,
    positionProvider: () -> Long,
    durationMs: Long,
    playerStyle: PlayerStyle,
    buttonStyle: ButtonStyle,
    seekbarStyle: SeekbarStyle,
    visMode: VisualizerMode,
    fftBars: FloatArray,
    friendlyDevice: String,
    outputProfile: OutputProfile,
    accent: Color,
    dspActive: Boolean,
    warmBassEnabled: Boolean,
    lang: AppLang,
    sheetProgress: Float,
    onVisModeChange: (VisualizerMode) -> Unit,
    onSeekTo: (Long) -> Unit,
    onTogglePlay: () -> Unit,
    onNext: () -> Unit,
    onPrev: () -> Unit,
    onToggleShuffle: () -> Unit,
    onToggleRepeat: () -> Unit,
    onToggleFavorite: () -> Unit,
    onCollapse: () -> Unit,
    onQuickOpenSettings: (SettingsSubpage) -> Unit,
    onDragFraction: (Float) -> Unit,
    onDragEnd: () -> Unit
) {
    val density = LocalDensity.current
    val maxHeightPx = with(density) { 820.dp.toPx() }
    val vinylTransition = rememberInfiniteTransition(label = "vinyl")
    val vinylAngle by vinylTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(14000, easing = LinearEasing), RepeatMode.Restart),
        label = "vinyl_rot"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                translationY = (1f - sheetProgress) * maxHeightPx
                alpha = (0.35f + sheetProgress * 0.65f).coerceIn(0f, 1f)
            }
            .background(MaterialTheme.colorScheme.background)
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onVerticalDrag = { _, dragAmount -> onDragFraction(dragAmount / maxHeightPx) },
                    onDragEnd = { onDragEnd() },
                    onDragCancel = { onDragEnd() }
                )
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .padding(top = 10.dp, bottom = 10.dp)
                    .width(46.dp)
                    .height(5.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f))
                    .clickable { onCollapse() }
            )

            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val rightName = if (outputProfile == OutputProfile.S21U_SPEAKERS) "Speakers" else outputProfile.label
                    Text(
                        text = "$friendlyDevice × $rightName",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${track.extension} · ${track.qualityLabel}",
                        style = MaterialTheme.typography.labelMedium,
                        color = accent
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            val artSizeMod = when (playerStyle) {
                PlayerStyle.FULL_BLEED -> Modifier.fillMaxWidth().aspectRatio(1.02f)
                PlayerStyle.COMPACT -> Modifier.size(210.dp)
                PlayerStyle.VINYL -> Modifier.size(265.dp)
                PlayerStyle.CLASSIC -> Modifier.fillMaxWidth().aspectRatio(1.08f)
            }
            Box(
                modifier = artSizeMod
                    .clip(if (playerStyle == PlayerStyle.VINYL) CircleShape else RoundedCornerShape(32.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(Color(track.gradientColors.first), Color(track.gradientColors.second))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (bitmap != null) {
                    Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = track.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                if (playerStyle == PlayerStyle.VINYL && isPlaying) rotationZ = vinylAngle
                            }
                    )
                } else {
                    Text(
                        text = track.initials,
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = 64.sp,
                        modifier = Modifier.graphicsLayer {
                            if (playerStyle == PlayerStyle.VINYL && isPlaying) rotationZ = vinylAngle
                        }
                    )
                }

                if (visMode != VisualizerMode.OFF) {
                    Canvas(modifier = Modifier.fillMaxSize().padding(20.dp)) {
                        when (visMode) {
                            VisualizerMode.SPECTRUM -> {
                                val count = fftBars.size.coerceAtLeast(1)
                                val step = size.width / count
                                for (i in 0 until count) {
                                    val v = if (isPlaying) fftBars[i].coerceAtLeast(0.08f) else 0.08f
                                    val bh = size.height * 0.5f * v
                                    drawRoundRect(
                                        color = Color.White.copy(alpha = 0.85f),
                                        topLeft = Offset(i * step + step * 0.2f, size.height * 0.52f - bh / 2f),
                                        size = Size(step * 0.6f, bh),
                                        cornerRadius = CornerRadius(10f, 10f)
                                    )
                                }
                            }
                            VisualizerMode.WAVE -> {
                                val path = Path()
                                val count = 48
                                for (i in 0..count) {
                                    val x = size.width * (i / count.toFloat())
                                    val amp = if (isPlaying) (fftBars[i % fftBars.size] * 48f + 12f) else 10f
                                    val y = size.height * 0.5f + sin(i * 0.45f) * amp
                                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                                }
                                drawPath(path, color = Color.White.copy(alpha = 0.9f), style = Stroke(width = 6f, cap = StrokeCap.Round))
                            }
                            VisualizerMode.AURA -> {
                                val avg = if (isPlaying) fftBars.average().toFloat() else 0.1f
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        listOf(accent.copy(alpha = 0.45f + avg * 0.4f), Color.Transparent)
                                    ),
                                    radius = size.minDimension * (0.28f + avg * 0.28f)
                                )
                            }
                            VisualizerMode.OFF -> Unit
                        }
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.62f),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 14.dp)
                ) {
                    Row(modifier = Modifier.padding(4.dp)) {
                        VisualizerMode.entries.forEach { m ->
                            val active = m == visMode
                            val label = when (lang) { AppLang.UK -> m.uk; AppLang.EN -> m.en; else -> m.ru }
                            Surface(
                                onClick = { onVisModeChange(m) },
                                shape = CircleShape,
                                color = if (active) accent else Color.Transparent
                            ) {
                                Text(
                                    text = label,
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = track.title,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = track.artist,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(12.dp))
                val heartScale by animateFloatAsState(
                    targetValue = if (isFavorite) 1.12f else 1f,
                    animationSpec = spring(dampingRatio = 0.55f, stiffness = 420f),
                    label = "heart_scale"
                )
                Surface(
                    onClick = onToggleFavorite,
                    shape = CircleShape,
                    color = if (isFavorite) accent.copy(alpha = 0.24f) else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .size(50.dp)
                        .scale(heartScale)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = null,
                            tint = if (isFavorite) accent else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            HarmoniaPrecisionSeekbar(
                positionProvider = positionProvider,
                durationMs = durationMs,
                waveform = waveform,
                style = seekbarStyle,
                isPlaying = isPlaying,
                accent = accent,
                onSeekTo = onSeekTo
            )

            Spacer(Modifier.height(14.dp))

            TransportControls(
                isPlaying = isPlaying,
                shuffleEnabled = shuffleEnabled,
                repeatEnabled = repeatEnabled,
                buttonStyle = buttonStyle,
                accent = accent,
                onTogglePlay = onTogglePlay,
                onNext = onNext,
                onPrev = onPrev,
                onToggleShuffle = onToggleShuffle,
                onToggleRepeat = onToggleRepeat
            )

            Spacer(Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickSpecCard(
                    modifier = Modifier.weight(1f),
                    label = "ENGINE",
                    value = if (outputProfile.isBeta) "${outputProfile.label}*" else "Harmonia",
                    onClick = { onQuickOpenSettings(SettingsSubpage.DEVICE_OUTPUT) }
                )
                QuickSpecCard(
                    modifier = Modifier.weight(1f),
                    label = "EQ",
                    value = if (dspActive && warmBassEnabled) "Warm ON" else "Custom",
                    onClick = { onQuickOpenSettings(SettingsSubpage.AUDIO_EQ) }
                )
                QuickSpecCard(
                    modifier = Modifier.weight(1f),
                    label = "DEVICE",
                    value = "S21 Ultra",
                    onClick = { onQuickOpenSettings(SettingsSubpage.DEVICE_OUTPUT) }
                )
            }
        }
    }
}

@Composable
private fun QuickSpecCard(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(3.dp))
            Text(value, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun HarmoniaPrecisionSeekbar(
    positionProvider: () -> Long,
    durationMs: Long,
    waveform: FloatArray?,
    style: SeekbarStyle,
    isPlaying: Boolean,
    accent: Color,
    onSeekTo: (Long) -> Unit
) {
    val safeDur = durationMs.coerceAtLeast(1L)
    val latestPos by rememberUpdatedState(positionProvider())
    var isDragging by remember { mutableStateOf(false) }
    var dragProgress by remember { mutableFloatStateOf(0f) }
    var dragStartProg by remember { mutableFloatStateOf(0f) }
    var dragAccumX by remember { mutableFloatStateOf(0f) }

    val zoom by animateFloatAsState(
        targetValue = if (isDragging) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 340f),
        label = "seek_zoom"
    )

    val displayProgress = if (isDragging) dragProgress else (latestPos.toFloat() / safeDur).coerceIn(0f, 1f)
    val displayMs = (displayProgress * safeDur).toLong()

    val wavePhase by rememberInfiniteTransition(label = "m3wave").animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(2200, easing = LinearEasing), RepeatMode.Restart),
        label = "m3phase"
    )

    Column(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(28.dp),
            contentAlignment = Alignment.Center
        ) {
            if (zoom > 0.05f) {
                Surface(
                    shape = CircleShape,
                    color = accent,
                    modifier = Modifier.alpha(zoom).scale(0.85f + zoom * 0.15f)
                ) {
                    Text(
                        text = formatTimeMs(displayMs, showTenths = true),
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height((46 + zoom * 16).dp)
                .pointerInput(safeDur) {
                    detectHorizontalDragGestures(
                        onDragStart = {
                            val p = (latestPos.toFloat() / safeDur).coerceIn(0f, 1f)
                            dragStartProg = p
                            dragProgress = p
                            dragAccumX = 0f
                            isDragging = true
                        },
                        onHorizontalDrag = { _, dragAmount ->
                            dragAccumX += dragAmount
                            val sensitivity = if (style == SeekbarStyle.WAVEFORM) 1.6f else 1.0f
                            val delta = (dragAccumX / size.width.coerceAtLeast(1)) / sensitivity
                            dragProgress = (dragStartProg + delta).coerceIn(0f, 1f)
                        },
                        onDragEnd = {
                            onSeekTo((dragProgress * safeDur).toLong())
                            isDragging = false
                        },
                        onDragCancel = { isDragging = false }
                    )
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val midY = size.height / 2f
                val activeColor = accent
                val inactiveColor = accent.copy(alpha = 0.24f)

                when (style) {
                    SeekbarStyle.WAVEFORM -> {
                        val peaks = waveform
                        if (peaks != null && peaks.isNotEmpty()) {
                            val total = peaks.size
                            val barSpacing = (size.width / 54f) * (1f + zoom * 0.65f)
                            val barW = (barSpacing * 0.56f).coerceIn(4f, 11f)
                            val halfBars = (size.width / barSpacing / 2f).toInt() + 2
                            val centerFloat = displayProgress * (total - 1)

                            for (offsetIdx in -halfBars..halfBars) {
                                val barIdx = centerFloat.roundToInt() + offsetIdx
                                if (barIdx in 0 until total) {
                                    val x = size.width / 2f + (barIdx - centerFloat) * barSpacing
                                    val amp = peaks[barIdx].coerceIn(0.12f, 1f)
                                    val h = amp * size.height * (0.72f + zoom * 0.2f)
                                    val isPlayed = barIdx <= centerFloat
                                    drawRoundRect(
                                        color = if (isPlayed) activeColor else inactiveColor,
                                        topLeft = Offset(x - barW / 2f, midY - h / 2f),
                                        size = Size(barW, h),
                                        cornerRadius = CornerRadius(barW / 2f, barW / 2f)
                                    )
                                }
                            }
                            drawRoundRect(
                                color = activeColor,
                                topLeft = Offset(size.width / 2f - 2.5f, midY - size.height * 0.44f),
                                size = Size(5f, size.height * 0.88f),
                                cornerRadius = CornerRadius(4f, 4f)
                            )
                        } else {
                            drawWavyM3(displayProgress, if (isPlaying) wavePhase else 0f, activeColor, inactiveColor)
                        }
                    }
                    SeekbarStyle.WAVY -> drawWavyM3(displayProgress, if (isPlaying) wavePhase else 0f, activeColor, inactiveColor)
                    SeekbarStyle.PILL -> {
                        val h = 14f + zoom * 6f
                        drawRoundRect(inactiveColor, Offset(0f, midY - h / 2f), Size(size.width, h), CornerRadius(h, h))
                        drawRoundRect(activeColor, Offset(0f, midY - h / 2f), Size(size.width * displayProgress, h), CornerRadius(h, h))
                        val tx = size.width * displayProgress
                        drawRoundRect(activeColor, Offset(tx - 5f, midY - h - 8f), Size(10f, h * 2 + 16f), CornerRadius(6f, 6f))
                    }
                    SeekbarStyle.THIN -> {
                        drawLine(inactiveColor, Offset(0f, midY), Offset(size.width, midY), strokeWidth = 6f, cap = StrokeCap.Round)
                        drawLine(activeColor, Offset(0f, midY), Offset(size.width * displayProgress, midY), strokeWidth = 6f, cap = StrokeCap.Round)
                        drawCircle(activeColor, radius = 12f + zoom * 6f, center = Offset(size.width * displayProgress, midY))
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(formatTimeMs(displayMs), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(formatTimeMs(safeDur), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawWavyM3(
    progress: Float,
    phase: Float,
    activeColor: Color,
    inactiveColor: Color
) {
    val midY = size.height / 2f
    val splitX = size.width * progress
    val path = Path()
    val steps = 72
    for (i in 0..steps) {
        val x = splitX * (i / steps.toFloat())
        val y = midY + sin(x * 0.045f + phase) * 9f
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    drawPath(path, color = activeColor, style = Stroke(width = 8f, cap = StrokeCap.Round))
    drawLine(inactiveColor, Offset(splitX + 6f, midY), Offset(size.width, midY), strokeWidth = 8f, cap = StrokeCap.Round)
    drawRoundRect(activeColor, Offset(splitX - 4f, midY - 18f), Size(8f, 36f), CornerRadius(6f, 6f))
}

@Composable
private fun TransportControls(
    isPlaying: Boolean,
    shuffleEnabled: Boolean,
    repeatEnabled: Boolean,
    buttonStyle: ButtonStyle,
    accent: Color,
    onTogglePlay: () -> Unit,
    onNext: () -> Unit,
    onPrev: () -> Unit,
    onToggleShuffle: () -> Unit,
    onToggleRepeat: () -> Unit
) {
    val playShape = when (buttonStyle) {
        ButtonStyle.SOFT -> RoundedCornerShape(26.dp)
        else -> CircleShape
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            onClick = onToggleShuffle,
            shape = CircleShape,
            color = if (shuffleEnabled) accent.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.size(48.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.Shuffle, null, tint = if (shuffleEnabled) accent else MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        if (buttonStyle == ButtonStyle.EXPRESSIVE) {
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surfaceVariant) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButtonCircle(icon = Icons.Rounded.SkipPrevious, onClick = onPrev)
                    Surface(
                        onClick = onTogglePlay,
                        shape = playShape,
                        color = accent,
                        modifier = Modifier.size(66.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                    }
                    IconButtonCircle(icon = Icons.Rounded.SkipNext, onClick = onNext)
                }
            }
        } else {
            IconButtonCircle(icon = Icons.Rounded.SkipPrevious, onClick = onPrev)
            Surface(
                onClick = onTogglePlay,
                shape = playShape,
                color = accent,
                modifier = Modifier.size(68.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(34.dp)
                    )
                }
            }
            IconButtonCircle(icon = Icons.Rounded.SkipNext, onClick = onNext)
        }

        Surface(
            onClick = onToggleRepeat,
            shape = CircleShape,
            color = if (repeatEnabled) accent.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.size(48.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.Repeat, null, tint = if (repeatEnabled) accent else MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun SettingsScreen(
    subpage: SettingsSubpage,
    onNavigate: (SettingsSubpage) -> Unit,
    lang: AppLang,
    themeMode: AppThemeMode,
    accentIndex: Int,
    playerStyle: PlayerStyle,
    buttonStyle: ButtonStyle,
    seekbarStyle: SeekbarStyle,
    animPreset: AnimPreset,
    outputProfile: OutputProfile,
    hapticLevel: Int,
    blurIntensity: Float,
    beatGradientEnabled: Boolean,
    warmBassEnabled: Boolean,
    dspActive: Boolean,
    realSessionId: Int,
    hasMicPerm: Boolean,
    topBalance: Float,
    bottomBalance: Float,
    eqBands: List<EqBand>,
    fftBars: FloatArray,
    onThemeChange: (AppThemeMode) -> Unit,
    onAccentChange: (Int) -> Unit,
    onPlayerStyleChange: (PlayerStyle) -> Unit,
    onButtonStyleChange: (ButtonStyle) -> Unit,
    onSeekbarStyleChange: (SeekbarStyle) -> Unit,
    onAnimPresetChange: (AnimPreset) -> Unit,
    onOutputChange: (OutputProfile) -> Unit,
    onHapticChange: (Int) -> Unit,
    onBlurChange: (Float) -> Unit,
    onBeatGradientChange: (Boolean) -> Unit,
    onWarmBassToggle: () -> Unit,
    onBalanceChange: (Float, Float) -> Unit,
    onEqBandChange: (Int, Float) -> Unit,
    onEqPreset: (List<EqBand>) -> Unit,
    onRequestMic: () -> Unit
) {
    val accent = AccentSwatches[accentIndex]
    val scroll = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scroll)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (subpage != SettingsSubpage.NONE) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable { onNavigate(SettingsSubpage.NONE) }
                    .padding(vertical = 6.dp, horizontal = 4.dp)
            ) {
                Icon(Icons.Rounded.ArrowBack, null, tint = MaterialTheme.colorScheme.onBackground)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (lang == AppLang.EN) "Back to Options" else "Назад к опциям",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        }

        when (subpage) {
            SettingsSubpage.NONE -> {
                Text(
                    text = if (lang == AppLang.EN) "Options" else "Опции",
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                SettingsHubCard(
                    icon = Icons.Rounded.Equalizer,
                    title = "Звук и эквалайзер",
                    subtitle = if (dspActive && warmBassEnabled) "DSP активно • Warm Bass включён" else "Живой FFT-спектр, пресеты и баланс",
                    badge = if (dspActive) "ON" else null,
                    onClick = { onNavigate(SettingsSubpage.AUDIO_EQ) }
                )
                SettingsHubCard(
                    icon = Icons.Rounded.Speaker,
                    title = "Устройство и вывод",
                    subtitle = "Galaxy S21 Ultra • виброотклик и движки BETA",
                    badge = if (warmBassEnabled) "WARM" else null,
                    onClick = { onNavigate(SettingsSubpage.DEVICE_OUTPUT) }
                )
                SettingsHubCard(
                    icon = Icons.Rounded.Palette,
                    title = "Внешний вид",
                    subtitle = "Тема, акценты, стиль плеера, кнопок и дорожки",
                    onClick = { onNavigate(SettingsSubpage.APPEARANCE) }
                )
                SettingsHubCard(
                    icon = Icons.Rounded.AutoAwesome,
                    title = "Анимации и физика",
                    subtitle = "Волна Избранного, импульс паузы и блюр",
                    onClick = { onNavigate(SettingsSubpage.ANIMATIONS) }
                )
            }

            SettingsSubpage.AUDIO_EQ -> {
                ExpressiveSectionCard("Живой спектр (FFT)") {
                    if (!hasMicPerm) {
                        Text(
                            "Для живых частот и градиента в такт Android требует разрешение RECORD_AUDIO (запись звука не ведётся).",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(10.dp))
                        Button(
                            onClick = onRequestMic,
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(containerColor = accent)
                        ) {
                            Icon(Icons.Rounded.Mic, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Разрешить спектр")
                        }
                    } else {
                        Canvas(modifier = Modifier.fillMaxWidth().height(92.dp)) {
                            val count = fftBars.size.coerceAtLeast(1)
                            val gap = 6f
                            val bw = ((size.width - gap * (count - 1)) / count).coerceAtLeast(4f)
                            for (i in 0 until count) {
                                val v = fftBars[i].coerceIn(0.06f, 1f)
                                val h = size.height * v
                                drawRoundRect(
                                    color = accent.copy(alpha = 0.35f + v * 0.65f),
                                    topLeft = Offset(i * (bw + gap), size.height - h),
                                    size = Size(bw, h),
                                    cornerRadius = CornerRadius(bw / 2f, bw / 2f)
                                )
                            }
                        }
                    }
                }

                ExpressiveSectionCard("Пресеты эквалайзера") {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterPill("S21U Warm", false) { onEqPreset(defaultS21UltraBands()) }
                        FilterPill("Redmi 5 Pro", false) { onEqPreset(redmiBudsBands()) }
                        FilterPill("Flat", false) { onEqPreset(flatBands()) }
                    }
                    Spacer(Modifier.height(12.dp))
                    eqBands.forEachIndexed { idx, band ->
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("${band.label} Hz", style = MaterialTheme.typography.labelLarge)
                                Text("%+.1f dB".format(band.gainDb), style = MaterialTheme.typography.labelMedium, color = accent)
                            }
                            M3ExpressiveSlider(band.gainDb, -6f..6f, accent) { onEqBandChange(idx, it) }
                        }
                    }
                }

                ExpressiveSectionCard("Баланс стереодинамиков") {
                    Text("Верхний: ${(topBalance * 100).roundToInt()}%", style = MaterialTheme.typography.labelLarge)
                    M3ExpressiveSlider(topBalance, 0.5f..1.35f, accent) { onBalanceChange(it, bottomBalance) }
                    Spacer(Modifier.height(6.dp))
                    Text("Нижний: ${(bottomBalance * 100).roundToInt()}%", style = MaterialTheme.typography.labelLarge)
                    M3ExpressiveSlider(bottomBalance, 0.5f..1.35f, accent) { onBalanceChange(topBalance, it) }
                }
            }

            SettingsSubpage.DEVICE_OUTPUT -> {
                ExpressiveSectionCard("Galaxy S21 Ultra • Без root") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        S21UltraSilhouette(accent = accent, active = warmBassEnabled)
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Surface(
                                shape = CircleShape,
                                color = if (warmBassEnabled && dspActive) Color(0xFF10B981).copy(alpha = 0.2f)
                                else MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Text(
                                    text = if (warmBassEnabled && dspActive) "● Активно" else if (warmBassEnabled) "● Ожидает трек" else "○ Выкл",
                                    color = if (warmBassEnabled && dspActive) Color(0xFF10B981) else MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = MaterialTheme.typography.labelLarge,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                )
                            }
                            Text("Session ID: #$realSessionId", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("Стереодинамики • Бас 135 Hz", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("Лимитер защиты: ВКЛ", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Button(
                        onClick = onWarmBassToggle,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = if (warmBassEnabled) Color(0xFF10B981) else accent),
                        modifier = Modifier.fillMaxWidth().height(52.dp)
                    ) {
                        Icon(if (warmBassEnabled) Icons.Rounded.Check else Icons.Rounded.GraphicEq, null)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            if (warmBassEnabled) "S21 Ultra Warm Bass — Активно" else "Включить S21 Ultra Warm Bass",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }

                ExpressiveSectionCard("Виброотклик") {
                    SegmentedChoiceRow(
                        items = listOf(0 to "Выкл", 1 to "Мягко", 2 to "Средне", 3 to "Чётко"),
                        selected = hapticLevel,
                        accent = accent,
                        onSelect = onHapticChange
                    )
                }

                ExpressiveSectionCard("Аудиовыход и движки") {
                    OutputProfile.entries.forEach { p ->
                        val sel = p == outputProfile
                        Surface(
                            onClick = { onOutputChange(p) },
                            shape = RoundedCornerShape(22.dp),
                            color = if (sel) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.background,
                            modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    if (p == OutputProfile.S21U_SPEAKERS) Icons.Rounded.Speaker else Icons.Rounded.Headphones,
                                    null,
                                    tint = if (sel) accent else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(p.label, style = MaterialTheme.typography.titleSmall)
                                    Text(p.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                if (p.isBeta) {
                                    Surface(shape = CircleShape, color = accent.copy(alpha = 0.2f)) {
                                        Text("BETA", style = MaterialTheme.typography.labelSmall, color = accent, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            SettingsSubpage.APPEARANCE -> {
                ExpressiveSectionCard("Тема и акценты") {
                    SegmentedChoiceRow(
                        items = AppThemeMode.entries.map { it to when (lang) { AppLang.UK -> it.labelUk; AppLang.EN -> it.labelEn; else -> it.labelRu } },
                        selected = themeMode,
                        accent = accent,
                        onSelect = onThemeChange
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        AccentSwatches.forEachIndexed { i, col ->
                            val sel = i == accentIndex
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(col)
                                    .clickable { onAccentChange(i) },
                                contentAlignment = Alignment.Center
                            ) {
                                if (sel) Icon(Icons.Rounded.Check, null, tint = Color.White, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }

                ExpressiveSectionCard("Стиль плеера") {
                    PlayerStyle.entries.forEach { st ->
                        OptionRowCard(
                            title = st.label,
                            desc = when (lang) { AppLang.UK -> st.descUk; AppLang.EN -> st.descEn; else -> st.descRu },
                            selected = st == playerStyle,
                            accent = accent,
                            onClick = { onPlayerStyleChange(st) }
                        )
                    }
                }

                ExpressiveSectionCard("Стиль кнопок") {
                    ButtonStyle.entries.forEach { st ->
                        OptionRowCard(
                            title = st.label,
                            desc = when (lang) { AppLang.UK -> st.descUk; AppLang.EN -> st.descEn; else -> st.descRu },
                            selected = st == buttonStyle,
                            accent = accent,
                            onClick = { onButtonStyleChange(st) }
                        )
                    }
                }

                ExpressiveSectionCard("Стиль дорожки перемотки") {
                    SeekbarStyle.entries.forEach { st ->
                        OptionRowCard(
                            title = st.label,
                            desc = when (lang) { AppLang.UK -> st.descUk; AppLang.EN -> st.descEn; else -> st.descRu },
                            selected = st == seekbarStyle,
                            accent = accent,
                            onClick = { onSeekbarStyleChange(st) }
                        )
                    }
                }
            }

            SettingsSubpage.ANIMATIONS -> {
                ExpressiveSectionCard("Физика и пресеты движения") {
                    AnimPreset.entries.forEach { p ->
                        OptionRowCard(
                            title = p.label,
                            desc = when (lang) { AppLang.UK -> p.descUk; AppLang.EN -> p.descEn; else -> p.descRu },
                            selected = p == animPreset,
                            accent = accent,
                            onClick = { onAnimPresetChange(p) }
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    AnimationPreviewCard(preset = animPreset, accent = accent)
                }

                ExpressiveSectionCard("Эффекты и блюр") {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Сила блюра и жидкости", style = MaterialTheme.typography.titleSmall)
                        Text("${blurIntensity.roundToInt()} dp", style = MaterialTheme.typography.labelLarge, color = accent)
                    }
                    M3ExpressiveSlider(blurIntensity, 4f..32f, accent, onBlurChange)
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Градиент в такт музыке", style = MaterialTheme.typography.titleSmall)
                            Text("Реагирует на бас, середину и верха (FFT)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = beatGradientEnabled,
                            onCheckedChange = onBeatGradientChange,
                            colors = SwitchDefaults.colors(checkedTrackColor = accent)
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun SettingsHubCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    badge: String? = null,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(26.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(2.dp))
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (badge != null) {
                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primary) {
                    Text(badge, style = MaterialTheme.typography.labelSmall, color = Color.White, modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp))
                }
            }
        }
    }
}

@Composable
private fun ExpressiveSectionCard(title: String, content: @Composable () -> Unit) {
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            Spacer(Modifier.height(10.dp))
            content()
        }
    }
}

@Composable
private fun OptionRowCard(title: String, desc: String, selected: Boolean, accent: Color, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = if (selected) accent else MaterialTheme.colorScheme.onSurface)
                Text(desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (selected) {
                Box(
                    modifier = Modifier.size(26.dp).clip(CircleShape).background(accent),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Check, null, tint = Color.White, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@Composable
private fun <T> SegmentedChoiceRow(
    items: List<Pair<T, String>>,
    selected: T,
    accent: Color,
    onSelect: (T) -> Unit
) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.padding(4.dp)) {
            items.forEach { (value, label) ->
                val isSel = value == selected
                Surface(
                    onClick = { onSelect(value) },
                    shape = CircleShape,
                    color = if (isSel) accent else Color.Transparent,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 9.dp)) {
                        Text(
                            label,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isSel) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun M3ExpressiveSlider(
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    accent: Color,
    onValueChange: (Float) -> Unit
) {
    val norm = ((value - valueRange.start) / (valueRange.endInclusive - valueRange.start)).coerceIn(0f, 1f)
    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth().height(34.dp)) {
        Canvas(modifier = Modifier.fillMaxWidth().height(12.dp)) {
            drawRoundRect(
                color = accent.copy(alpha = 0.22f),
                size = size,
                cornerRadius = CornerRadius(size.height / 2f, size.height / 2f)
            )
            drawRoundRect(
                color = accent,
                size = Size(size.width * norm, size.height),
                cornerRadius = CornerRadius(size.height / 2f, size.height / 2f)
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            colors = SliderDefaults.colors(
                thumbColor = accent,
                activeTrackColor = Color.Transparent,
                inactiveTrackColor = Color.Transparent
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun AnimationPreviewCard(preset: AnimPreset, accent: Color) {
    val anim = rememberInfiniteTransition(label = "preview")
    val t by anim.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = preset.durationMs * 3 + 350, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "preview_t"
    )
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.fillMaxWidth().height(64.dp)
    ) {
        Box(contentAlignment = Alignment.CenterStart, modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val x = (size.width - 36f) * t + 18f
                val y = size.height / 2f
                drawLine(accent.copy(alpha = 0.22f), Offset(18f, y), Offset(size.width - 18f, y), strokeWidth = 10f, cap = StrokeCap.Round)
                drawCircle(accent, radius = 16f, center = Offset(x, y))
            }
        }
    }
}

@Composable
private fun S21UltraSilhouette(accent: Color, active: Boolean) {
    Canvas(modifier = Modifier.size(width = 86.dp, height = 164.dp)) {
        val w = size.width
        val h = size.height
        drawRoundRect(
            color = if (active) accent.copy(alpha = 0.22f) else Color(0xFF475569),
            topLeft = Offset.Zero,
            size = Size(w, h),
            cornerRadius = CornerRadius(18f, 18f)
        )
        drawRoundRect(
            color = if (active) accent else Color(0xFF64748B),
            topLeft = Offset.Zero,
            size = Size(w, h),
            cornerRadius = CornerRadius(18f, 18f),
            style = Stroke(width = 3f)
        )
        val iw = w * 0.45f
        val ih = h * 0.34f
        drawRoundRect(
            color = Color(0xFF1E293B),
            topLeft = Offset(w * 0.06f, h * 0.03f),
            size = Size(iw, ih),
            cornerRadius = CornerRadius(10f, 10f)
        )
        val cx = w * 0.21f
        val r = w * 0.085f
        listOf(0.11f, 0.20f, 0.295f).forEachIndexed { idx, fy ->
            drawCircle(Color(0xFF0F172A), radius = r, center = Offset(cx, h * fy))
            if (idx == 2) {
                drawRoundRect(
                    color = Color(0xFF334155),
                    topLeft = Offset(cx - r * 0.55f, h * fy - r * 0.42f),
                    size = Size(r * 1.1f, r * 0.84f),
                    cornerRadius = CornerRadius(3f, 3f)
                )
            }
        }
        val rx = w * 0.40f
        drawCircle(Color(0xFF0F172A), radius = w * 0.035f, center = Offset(rx, h * 0.11f))
        drawCircle(Color(0xFFFDE68A), radius = w * 0.03f, center = Offset(rx, h * 0.155f))
        drawCircle(Color(0xFF0F172A), radius = w * 0.048f, center = Offset(rx, h * 0.20f))
    }
}

@Composable
private fun InfoScreen(
    lang: AppLang,
    friendlyDevice: String,
    onOpenInstagram: () -> Unit
) {
    val credit = when (lang) {
        AppLang.UK -> "Від Avxiid (by Helium & Gemini)"
        AppLang.EN -> "From Avxiid (by Helium & Gemini)"
        else -> "От Avxiid (by Helium & Gemini)"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ExpressiveSectionCard("Harmonia for S21U • v7.1") {
            Text(
                text = "Полностью бесплатный плеер без рекламы.",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = credit,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Нативный Android-плеер в стиле Material 3 Expressive, созданный с фокусом на акустику $friendlyDevice без root, плавные 120 Гц, реальную обработку звука через DynamicsProcessing и честную карту громкости треков.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(12.dp))
            Button(
                onClick = onOpenInstagram,
                shape = CircleShape,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Instagram @avxiid")
            }
        }

        ExpressiveSectionCard("Что нового в v7.1") {
            Text("• Избранное перенесено вниз под большой палец (векторное сердце)", style = MaterialTheme.typography.bodyMedium)
            Text("• Добавлена сортировка: А–Я, Я–А, Артист, Дольше, Короче", style = MaterialTheme.typography.bodyMedium)
            Text("• Сохранена вся база v7.0: 120 Гц Release, DSP, FFT, AGSL", style = MaterialTheme.typography.bodyMedium)
        }

        ExpressiveSectionCard("Пометка о BETA") {
            Text(
                text = "Профили AAudio, OpenSL ES и USB Direct помечены как BETA — они переключают профиль интерфейса и готовятся к подключению нативного C++ аудиомодуля.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.height(16.dp))
    }
}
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
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Sort
import androidx.compose.material.icons.rounded.Speaker
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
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
import kotlin.math.roundToInt
import kotlin.math.sin

private enum class TrackSort(val id: String, val ru: String, val uk: String, val en: String) {
    AZ("az", "А–Я", "А–Я", "A–Z"),
    ZA("za", "Я–А", "Я–А", "Z–A"),
    ARTIST("artist", "Артист", "Артист", "Artist"),
    LONGEST("longest", "Дольше", "Довше", "Longest"),
    SHORTEST("shortest", "Короче", "Коротше", "Shortest")
}

private const val LIQUID_WAVE_AGSL = """
uniform shader content;
uniform float2 resolution;
uniform float2 center;
uniform float progress;
uniform float strength;

half4 main(float2 fragCoord) {
    float2 uv = fragCoord / resolution;
    float2 dir = uv - center;
    dir.x *= resolution.x / max(resolution.y, 1.0);
    float dist = length(dir);
    float radius = progress * 1.45;
    float ringWidth = 0.22;
    float delta = dist - radius;
    float wave = exp(-(delta * delta) / (ringWidth * ringWidth));
    float env = (1.0 - progress) * wave * strength;
    float ripple = sin(delta * 26.0) * env;
    float2 offset = normalize(dir + float2(0.0001, 0.0001)) * ripple * resolution.y * 0.024;
    float2 sampleCoord = clamp(fragCoord + offset, float2(0.0), resolution);
    float b = env * 3.8;
    half4 c0 = content.eval(sampleCoord);
    if (b < 0.15) return c0;
    half4 c1 = content.eval(clamp(sampleCoord + float2(b, 0.0), float2(0.0), resolution));
    half4 c2 = content.eval(clamp(sampleCoord - float2(b, 0.0), float2(0.0), resolution));
    half4 c3 = content.eval(clamp(sampleCoord + float2(0.0, b), float2(0.0), resolution));
    half4 c4 = content.eval(clamp(sampleCoord - float2(0.0, b), float2(0.0), resolution));
    return (c0 * 2.0 + c1 + c2 + c3 + c4) / 6.0;
}
"""

private val AccentSwatches = listOf(
    Color(0xFF7C3AED),
    Color(0xFF38BDF8),
    Color(0xFF34D399),
    Color(0xFFF59E0B),
    Color(0xFFEC4899),
    Color(0xFFFB7185),
    Color(0xFF22D3EE)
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
    fun loadFavorites(context: Context): Set<Long> {
        return prefs(context).getStringSet("fav_ids", emptySet())
            ?.mapNotNull { it.toLongOrNull() }?.toSet() ?: emptySet()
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
                val ms = when {
                    heavy -> 28L
                    level == 3 -> 24L
                    level == 2 -> 14L
                    else -> 8L
                }
                VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE)
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val attrs = VibrationAttributes.Builder()
                    .setUsage(VibrationAttributes.USAGE_TOUCH)
                    .build()
                vibrator.vibrate(effect, attrs)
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
        setContent {
            HarmoniaRootApp()
        }
    }
}

@Composable
private fun buildColorScheme(mode: AppThemeMode, accent: Color) = when (mode) {
    AppThemeMode.OLED -> darkColorScheme(
        primary = accent,
        onPrimary = Color.White,
        primaryContainer = accent.copy(alpha = 0.24f),
        onPrimaryContainer = Color(0xFFF3EEFF),
        background = Color(0xFF000000),
        onBackground = Color(0xFFF8F7FC),
        surface = Color(0xFF0B0A10),
        onSurface = Color(0xFFF8F7FC),
        surfaceVariant = Color(0xFF171521),
        onSurfaceVariant = Color(0xFFBDB8CC)
    )
    AppThemeMode.TONAL -> darkColorScheme(
        primary = accent,
        onPrimary = Color.White,
        primaryContainer = accent.copy(alpha = 0.28f),
        onPrimaryContainer = Color(0xFFF5F1FF),
        background = Color(0xFF13111C),
        onBackground = Color(0xFFF6F4FC),
        surface = Color(0xFF1B1826),
        onSurface = Color(0xFFF6F4FC),
        surfaceVariant = Color(0xFF262235),
        onSurfaceVariant = Color(0xFFC2BCD4)
    )
    AppThemeMode.LIGHT -> lightColorScheme(
        primary = accent,
        onPrimary = Color.White,
        primaryContainer = accent.copy(alpha = 0.16f),
        onPrimaryContainer = Color(0xFF26124A),
        background = Color(0xFFF7F5FB),
        onBackground = Color(0xFF14111E),
        surface = Color(0xFFFFFFFF),
        onSurface = Color(0xFF14111E),
        surfaceVariant = Color(0xFFECE7F4),
        onSurfaceVariant = Color(0xFF564F68)
    )
    AppThemeMode.SEPIA -> lightColorScheme(
        primary = accent,
        onPrimary = Color.White,
        primaryContainer = accent.copy(alpha = 0.18f),
        onPrimaryContainer = Color(0xFF2D1A12),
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

    var lang by remember {
        mutableStateOf(AppLang.entries.firstOrNull { it.code == prefs.getString("lang", "ru") } ?: AppLang.RU)
    }
    var themeMode by remember {
        mutableStateOf(AppThemeMode.entries.firstOrNull { it.id == prefs.getString("theme", "oled") } ?: AppThemeMode.OLED)
    }
    var accentIndex by remember { mutableIntStateOf(prefs.getInt("accent_idx", 0).coerceIn(0, AccentSwatches.lastIndex)) }
    var playerStyle by remember {
        mutableStateOf(PlayerStyle.entries.firstOrNull { it.id == prefs.getString("player_style", "classic") } ?: PlayerStyle.CLASSIC)
    }
    var buttonStyle by remember {
        mutableStateOf(ButtonStyle.entries.firstOrNull { it.id == prefs.getString("btn_style", "expressive") } ?: ButtonStyle.EXPRESSIVE)
    }
    var seekbarStyle by remember {
        mutableStateOf(SeekbarStyle.entries.firstOrNull { it.id == prefs.getString("seek_style", "waveform") } ?: SeekbarStyle.WAVEFORM)
    }
    var animPreset by remember {
        mutableStateOf(AnimPreset.entries.firstOrNull { it.id == prefs.getString("anim_preset", "spring") } ?: AnimPreset.SPRING)
    }
    var visMode by remember {
        mutableStateOf(VisualizerMode.entries.firstOrNull { it.id == prefs.getString("vis_mode", "spectrum") } ?: VisualizerMode.SPECTRUM)
    }
    var outputProfile by remember {
        mutableStateOf(OutputProfile.entries.firstOrNull { it.id == prefs.getString("output_profile", "s21u") } ?: OutputProfile.S21U_SPEAKERS)
    }
    var trackSort by remember {
        mutableStateOf(TrackSort.entries.firstOrNull { it.id == prefs.getString("track_sort", "az") } ?: TrackSort.AZ)
    }
    var hapticLevel by remember { mutableIntStateOf(prefs.getInt("haptic_level", 1)) }
    var blurIntensity by remember { mutableFloatStateOf(prefs.getFloat("blur_dp", 22f)) }
    var beatGradientEnabled by remember { mutableStateOf(prefs.getBoolean("beat_gradient", true)) }
    var warmBassEnabled by remember { mutableStateOf(prefs.getBoolean("warm_bass", false)) }
    var topBalance by remember { mutableFloatStateOf(prefs.getFloat("top_bal", 1.18f)) }
    var bottomBalance by remember { mutableFloatStateOf(prefs.getFloat("bot_bal", 0.96f)) }
    var eqBands by remember { mutableStateOf(defaultS21UltraBands()) }
    var favoriteIds by remember { mutableStateOf(HarmoniaPrefs.loadFavorites(context)) }

    var activeTab by remember { mutableStateOf(MainTab.TRACKS) }
    var settingsSubpage by remember { mutableStateOf(SettingsSubpage.NONE) }
    var showFavoritesOnly by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var showSearch by remember { mutableStateOf(false) }
    var isPlayerExpanded by remember { mutableStateOf(false) }
    val sheetProgress = remember { Animatable(0f) }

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
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        )
    }

    val audioPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
        val audioKey = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_AUDIO
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }
        hasAudioPerm = result[audioKey] == true
        hasMicPerm = result[Manifest.permission.RECORD_AUDIO] == true ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        if (hasMicPerm) {
            HarmoniaAudioHub.startVisualizer(true)
        }
    }

    val micPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        hasMicPerm = granted
        if (granted) {
            HarmoniaAudioHub.startVisualizer(true)
        }
    }

    LaunchedEffect(Unit) {
        val needed = mutableListOf<String>()
        val audioKey = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_AUDIO
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }
        if (!hasAudioPerm) needed.add(audioKey)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            needed.add(Manifest.permission.POST_NOTIFICATIONS)
        }
        if (!hasMicPerm) needed.add(Manifest.permission.RECORD_AUDIO)
        if (needed.isNotEmpty()) {
            audioPermLauncher.launch(needed.toTypedArray())
        }
    }

    LaunchedEffect(hasAudioPerm) {
        if (hasAudioPerm) {
            val found = HarmoniaMediaScanner.scanTracks(context)
            tracks.clear()
            tracks.addAll(found)
            if (currentTrack == null && found.isNotEmpty()) {
                currentTrack = found.first()
            }
            scope.launch {
                for (t in found) {
                    if (HarmoniaMediaScanner.getCachedWaveform(context, t.id) == null) {
                        val peaks = HarmoniaMediaScanner.extractRealWaveform(context, t)
                        if (currentTrack?.id == t.id && peaks != null) {
                            currentWaveform = peaks
                        }
                    }
                }
            }
        }
    }

    var controller by remember { mutableStateOf<MediaController?>(null) }
    DisposableEffect(Unit) {
        val token = SessionToken(context, ComponentName(context, PlaybackService::class.java))
        val future: ListenableFuture<MediaController> = MediaController.Builder(context, token).buildAsync()
        future.addListener({
            try { controller = future.get() } catch (_: Throwable) {}
        }, MoreExecutors.directExecutor())
        onDispose { MediaController.releaseFuture(future) }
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
                if (id != null) {
                    tracks.firstOrNull { it.id == id }?.let { currentTrack = it }
                }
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
                val d = mc.duration
                if (d > 0L) durationMs = d
            }
            if (!isPlaying) HarmoniaAudioHub.decayWhenPaused()
            delay(if (isPlaying) 60L else 180L)
        }
    }

    val realSessionId by HarmoniaAudioHub.sessionId.collectAsState()
    val dspActive by HarmoniaAudioHub.dspActive.collectAsState()
    LaunchedEffect(realSessionId, warmBassEnabled, topBalance, bottomBalance, eqBands) {
        val cfg = DspConfig(
            warmBassEnabled = warmBassEnabled,
            topGain = topBalance,
            bottomGain = bottomBalance,
            eqBands = eqBands
        )
        HarmoniaAudioHub.applyDsp(cfg)
        if (hasMicPerm && isPlaying) HarmoniaAudioHub.startVisualizer(true)
    }

    LaunchedEffect(currentTrack?.id) {
        val t = currentTrack ?: return@LaunchedEffect
        currentBitmap = HarmoniaMediaScanner.loadAlbumArt(context, t)
        currentWaveform = HarmoniaMediaScanner.getCachedWaveform(context, t.id)
        if (currentWaveform == null) {
            currentWaveform = HarmoniaMediaScanner.extractRealWaveform(context, t)
        }
        if (t.durationMs > 0) durationMs = t.durationMs
    }

    LaunchedEffect(
        lang, themeMode, accentIndex, playerStyle, buttonStyle, seekbarStyle,
        animPreset, visMode, outputProfile, trackSort, hapticLevel, blurIntensity, beatGradientEnabled,
        warmBassEnabled, topBalance, bottomBalance
    ) {
        prefs.edit()
            .putString("lang", lang.code)
            .putString("theme", themeMode.id)
            .putInt("accent_idx", accentIndex)
            .putString("player_style", playerStyle.id)
            .putString("btn_style", buttonStyle.id)
            .putString("seek_style", seekbarStyle.id)
            .putString("anim_preset", animPreset.id)
            .putString("vis_mode", visMode.id)
            .putString("output_profile", outputProfile.id)
            .putString("track_sort", trackSort.id)
            .putInt("haptic_level", hapticLevel)
            .putFloat("blur_dp", blurIntensity)
            .putBoolean("beat_gradient", beatGradientEnabled)
            .putBoolean("warm_bass", warmBassEnabled)
            .putFloat("top_bal", topBalance)
            .putFloat("bot_bal", bottomBalance)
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
                    MediaItem.Builder()
                        .setMediaId(t.id.toString())
                        .setUri(t.uri)
                        .setMediaMetadata(
                            MediaMetadata.Builder()
                                .setTitle(t.title)
                                .setArtist(t.artist)
                                .build()
                        ).build()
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
            pauseImpulse.animateTo(
                0f,
                animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing)
            )
        }
    }

    fun togglePlayPause() {
        val mc = controller ?: return
        if (currentTrack == null && tracks.isNotEmpty()) {
            playTrack(tracks.first(), true)
        } else if (mc.isPlaying) {
            mc.pause()
        } else {
            mc.play()
        }
        triggerPauseImpulse()
        HarmoniaHaptics.tick(context, hapticLevel, heavy = true)
    }

    fun skipNext() {
        if (tracks.isEmpty()) return
        val idx = tracks.indexOfFirst { it.id == currentTrack?.id }
        val next = if (shuffleEnabled) tracks.random() else tracks[(idx + 1) % tracks.size]
        playTrack(next, true)
        triggerPauseImpulse()
    }

    fun skipPrev() {
        if (tracks.isEmpty()) return
        val idx = tracks.indexOfFirst { it.id == currentTrack?.id }
        val prevIdx = if (idx <= 0) tracks.lastIndex else idx - 1
        playTrack(tracks[prevIdx], true)
        triggerPauseImpulse()
    }

    val liquidWave = remember { Animatable(0f) }
    var liquidActive by remember { mutableStateOf(false) }
    var liquidCenter by remember { mutableStateOf(Offset(0.85f, 0.56f)) }
    fun toggleFavorite(track: AudioTrack) {
        val updated = favoriteIds.toMutableSet()
        val adding = if (updated.contains(track.id)) {
            updated.remove(track.id); false
        } else {
            updated.add(track.id); true
        }
        favoriteIds = updated
        HarmoniaPrefs.saveFavorites(context, updated)
        HarmoniaHaptics.tick(context, hapticLevel, heavy = adding)
        if (adding) {
            scope.launch {
                liquidActive = true
                liquidWave.snapTo(0.01f)
                liquidWave.animateTo(
                    1f,
                    animationSpec = tween(durationMillis = 1250, easing = FastOutSlowInEasing)
                )
                liquidActive = false
                liquidWave.snapTo(0f)
            }
        }
    }

    fun openFullPlayer() {
        isPlayerExpanded = true
        scope.launch {
            sheetProgress.animateTo(
                1f,
                spring(dampingRatio = animPreset.dampingRatio, stiffness = animPreset.stiffness)
            )
        }
    }

    fun closeFullPlayer() {
        scope.launch {
            sheetProgress.animateTo(
                0f,
                spring(dampingRatio = animPreset.dampingRatio, stiffness = animPreset.stiffness)
            )
            isPlayerExpanded = false
        }
    }

    BackHandler(
        enabled = showSearch || isPlayerExpanded || settingsSubpage != SettingsSubpage.NONE || activeTab != MainTab.TRACKS || showFavoritesOnly
    ) {
        when {
            showSearch -> { showSearch = false; searchQuery = "" }
            isPlayerExpanded -> closeFullPlayer()
            settingsSubpage != SettingsSubpage.NONE -> settingsSubpage = SettingsSubpage.NONE
            activeTab != MainTab.TRACKS -> activeTab = MainTab.TRACKS
            showFavoritesOnly -> showFavoritesOnly = false
        }
    }

    val accent = AccentSwatches[accentIndex]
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
                    val s = 1f - imp * 0.015f
                    scaleX = s
                    scaleY = s

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && liquidActive && agslShader != null && size.width > 0f && size.height > 0f) {
                        agslShader.setFloatUniform("resolution", size.width, size.height)
                        agslShader.setFloatUniform("center", liquidCenter.x, liquidCenter.y)
                        agslShader.setFloatUniform("progress", liquidWave.value)
                        agslShader.setFloatUniform("strength", (blurIntensity / 22f).coerceIn(0.4f, 1.5f))
                        renderEffect = RenderEffect
                            .createRuntimeShaderEffect(agslShader, "content")
                            .asComposeRenderEffect()
                    } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        val b = (imp * 6.5f * (blurIntensity / 22f)) +
                            (if (liquidActive) sin(liquidWave.value * PI).toFloat() * 5.5f else 0f)
                        renderEffect = if (b > 0.35f) {
                            RenderEffect.createBlurEffect(b, b, Shader.TileMode.CLAMP).asComposeRenderEffect()
                        } else null
                    }
                }
        ) {
            if (beatGradientEnabled && currentTrack != null) {
                val trackGrad = currentTrack!!.gradientColors
                val c1 = Color(trackGrad.first)
                val c2 = Color(trackGrad.second)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .drawBehind {
                            val b = if (isPlaying) bassEnergy else 0f
                            val m = if (isPlaying) midEnergy else 0f
                            val h = if (isPlaying) highEnergy else 0f
                            drawRect(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        c1.copy(alpha = 0.08f + b * 0.24f),
                                        c2.copy(alpha = 0.04f + m * 0.14f),
                                        Color.Transparent
                                    ),
                                    center = Offset(
                                        size.width * (0.35f + m * 0.3f),
                                        size.height * (0.28f + h * 0.18f)
                                    ),
                                    radius = size.maxDimension * (0.55f + b * 0.28f)
                                )
                            )
                        }
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
            ) {
                HarmoniaHeader(
                    friendlyDevice = friendlyDevice,
                    outputProfile = outputProfile,
                    themeMode = themeMode,
                    lang = lang,
                    onToggleLang = {
                        val next = AppLang.entries[(lang.ordinal + 1) % AppLang.entries.size]
                        lang = next
                        HarmoniaHaptics.tick(context, hapticLevel)
                    },
                    onToggleTheme = {
                        val next = AppThemeMode.entries[(themeMode.ordinal + 1) % AppThemeMode.entries.size]
                        themeMode = next
                        HarmoniaHaptics.tick(context, hapticLevel)
                    }
                )

                Box(modifier = Modifier.weight(1f)) {
                    AnimatedContent(
                        targetState = activeTab,
                        transitionSpec = {
                            fadeIn(tween(animPreset.durationMs.coerceAtMost(240))) togetherWith
                                fadeOut(tween(animPreset.durationMs.coerceAtMost(180)))
                        },
                        label = "tab_switch"
                    ) { tab ->
                        when (tab) {
                            MainTab.TRACKS -> TracksScreen(
                                tracks = tracks,
                                currentTrack = currentTrack,
                                favoriteIds = favoriteIds,
                                showFavoritesOnly = showFavoritesOnly,
                                trackSort = trackSort,
                                showSearch = showSearch,
                                searchQuery = searchQuery,
                                lang = lang,
                                accent = accent,
                                onSortChange = {
                                    trackSort = it
                                    HarmoniaHaptics.tick(context, hapticLevel)
                                },
                                onToggleSearch = {
                                    showSearch = !showSearch
                                    if (!showSearch) searchQuery = ""
                                },
                                onSearchChange = { searchQuery = it },
                                onRescan = {
                                    val found = HarmoniaMediaScanner.scanTracks(context)
                                    tracks.clear(); tracks.addAll(found)
                                    HarmoniaHaptics.tick(context, hapticLevel)
                                },
                                onTrackClick = { t -> playTrack(t, true) },
                                onToggleFavorite = { t -> toggleFavorite(t) }
                            )
                            MainTab.SETTINGS -> SettingsScreen(
                                subpage = settingsSubpage,
                                onNavigate = { settingsSubpage = it },
                                lang = lang,
                                themeMode = themeMode,
                                accentIndex = accentIndex,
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
                                onOutputChange = { outputProfile = it },
                                onHapticChange = {
                                    hapticLevel = it
                                    HarmoniaHaptics.tick(context, it, heavy = it == 3)
                                },
                                onBlurChange = { blurIntensity = it },
                                onBeatGradientChange = { beatGradientEnabled = it },
                                onWarmBassToggle = {
                                    warmBassEnabled = !warmBassEnabled
                                    HarmoniaHaptics.tick(context, hapticLevel, heavy = true)
                                },
                                onBalanceChange = { t, b -> topBalance = t; bottomBalance = b },
                                onEqBandChange = { idx, gain ->
                                    eqBands = eqBands.toMutableList().also {
                                        it[idx] = it[idx].copy(gainDb = gain)
                                    }
                                },
                                onEqPreset = { eqBands = it },
                                onRequestMic = { micPermLauncher.launch(Manifest.permission.RECORD_AUDIO) }
                            )
                            MainTab.INFO -> InfoScreen(
                                lang = lang,
                                friendlyDevice = friendlyDevice,
                                onOpenInstagram = {
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://instagram.com/avxiid"))
                                    context.startActivity(intent)
                                }
                            )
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

                HarmoniaBottomNav(
                    activeTab = activeTab,
                    showFavoritesOnly = showFavoritesOnly,
                    favCount = favoriteIds.size,
                    lang = lang,
                    onSelectTracks = {
                        activeTab = MainTab.TRACKS
                        showFavoritesOnly = false
                        HarmoniaHaptics.tick(context, hapticLevel)
                    },
                    onSelectFavorites = {
                        activeTab = MainTab.TRACKS
                        showFavoritesOnly = true
                        HarmoniaHaptics.tick(context, hapticLevel)
                    },
                    onSelectSettings = {
                        activeTab = MainTab.SETTINGS
                        HarmoniaHaptics.tick(context, hapticLevel)
                    },
                    onSelectInfo = {
                        activeTab = MainTab.INFO
                        settingsSubpage = SettingsSubpage.NONE
                        HarmoniaHaptics.tick(context, hapticLevel)
                    }
                )
            }

            if (isPlayerExpanded || sheetProgress.value > 0.01f) {
                val track = currentTrack
                if (track != null) {
                    FullPlayerScreen(
                        track = track,
                        bitmap = currentBitmap,
                        waveform = currentWaveform,
                        isPlaying = isPlaying,
                        isFavorite = favoriteIds.contains(track.id),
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
                        sheetProgress = sheetProgress.value,
                        onVisModeChange = { visMode = it },
                        onSeekTo = { targetMs ->
                            positionMs = targetMs
                            controller?.seekTo(targetMs)
                        },
                        onTogglePlay = { togglePlayPause() },
                        onNext = { skipNext() },
                        onPrev = { skipPrev() },
                        onToggleShuffle = { shuffleEnabled = !shuffleEnabled },
                        onToggleRepeat = { repeatEnabled = !repeatEnabled },
                        onToggleFavorite = { toggleFavorite(track) },
                        onCollapse = { closeFullPlayer() },
                        onQuickOpenSettings = { target ->
                            closeFullPlayer()
                            activeTab = MainTab.SETTINGS
                            settingsSubpage = target
                        },
                        onDragFraction = { deltaFraction ->
                            scope.launch {
                                val target = (sheetProgress.value - deltaFraction).coerceIn(0f, 1f)
                                sheetProgress.snapTo(target)
                            }
                        },
                        onDragEnd = {
                            if (sheetProgress.value < 0.72f) closeFullPlayer() else openFullPlayer()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun HarmoniaHeader(
    friendlyDevice: String,
    outputProfile: OutputProfile,
    themeMode: AppThemeMode,
    lang: AppLang,
    onToggleLang: () -> Unit,
    onToggleTheme: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.GraphicEq,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(26.dp)
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Harmonia for S21U",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            val rightLabel = if (outputProfile == OutputProfile.S21U_SPEAKERS) "Speakers" else outputProfile.label
            Text(
                text = "$friendlyDevice × $rightLabel",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        IconButtonCircle(icon = Icons.Rounded.Language, onClick = onToggleLang)
        Spacer(Modifier.width(8.dp))
        IconButtonCircle(
            icon = if (themeMode == AppThemeMode.LIGHT || themeMode == AppThemeMode.SEPIA) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
            onClick = onToggleTheme
        )
    }
}

@Composable
private fun IconButtonCircle(icon: ImageVector, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.size(42.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
private fun TrackCoverArt(
    track: AudioTrack,
    bitmap: Bitmap?,
    sizeDp: Int,
    cornerDp: Int = 16
) {
    val shape = RoundedCornerShape(cornerDp.dp)
    if (bitmap != null) {
        Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = track.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(sizeDp.dp)
                .clip(shape)
        )
    } else {
        Box(
            modifier = Modifier
                .size(sizeDp.dp)
                .clip(shape)
                .background(
                    Brush.linearGradient(
                        listOf(Color(track.gradientColors.first), Color(track.gradientColors.second))
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = track.initials,
                color = Color.White,
                fontWeight = FontWeight.Black,
                fontSize = (sizeDp * 0.36f).sp
            )
        }
    }
}

@Composable
private fun TracksScreen(
    tracks: List<AudioTrack>,
    currentTrack: AudioTrack?,
    favoriteIds: Set<Long>,
    showFavoritesOnly: Boolean,
    trackSort: TrackSort,
    showSearch: Boolean,
    searchQuery: String,
    lang: AppLang,
    accent: Color,
    onSortChange: (TrackSort) -> Unit,
    onToggleSearch: () -> Unit,
    onSearchChange: (String) -> Unit,
    onRescan: () -> Unit,
    onTrackClick: (AudioTrack) -> Unit,
    onToggleFavorite: (AudioTrack) -> Unit
) {
    val context = LocalContext.current
    var sortMenuOpen by remember { mutableStateOf(false) }

    val filtered = remember(tracks.size, showFavoritesOnly, searchQuery, favoriteIds, trackSort) {
        val base = tracks.filter { t ->
            val okFav = !showFavoritesOnly || favoriteIds.contains(t.id)
            val q = searchQuery.trim().lowercase()
            val okQ = q.isEmpty() || t.title.lowercase().contains(q) || t.artist.lowercase().contains(q)
            okFav && okQ
        }
        when (trackSort) {
            TrackSort.AZ -> base.sortedBy { it.title.lowercase() }
            TrackSort.ZA -> base.sortedByDescending { it.title.lowercase() }
            TrackSort.ARTIST -> base.sortedBy { it.artist.lowercase() }
            TrackSort.LONGEST -> base.sortedByDescending { it.durationMs }
            TrackSort.SHORTEST -> base.sortedBy { it.durationMs }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Clean header bar: Section count + Sort dropdown + Search + Refresh (Favorites moved to bottom!)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (showFavoritesOnly) {
                        when (lang) { AppLang.UK -> "Обране"; AppLang.EN -> "Favorites"; else -> "Избранное" }
                    } else {
                        when (lang) { AppLang.UK -> "Всі треки"; AppLang.EN -> "All tracks"; else -> "Все треки" }
                    },
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "${filtered.size}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Box {
                Surface(
                    onClick = { sortMenuOpen = true },
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Sort, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = when (lang) { AppLang.UK -> trackSort.uk; AppLang.EN -> trackSort.en; else -> trackSort.ru },
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                DropdownMenu(
                    expanded = sortMenuOpen,
                    onDismissRequest = { sortMenuOpen = false }
                ) {
                    TrackSort.entries.forEach { s ->
                        val label = when (lang) { AppLang.UK -> s.uk; AppLang.EN -> s.en; else -> s.ru }
                        DropdownMenuItem(
                            text = { Text(label, fontWeight = if (s == trackSort) FontWeight.ExtraBold else FontWeight.SemiBold) },
                            trailingIcon = {
                                if (s == trackSort) Icon(Icons.Rounded.Check, null, tint = accent, modifier = Modifier.size(18.dp))
                            },
                            onClick = {
                                onSortChange(s)
                                sortMenuOpen = false
                            }
                        )
                    }
                }
            }
            Spacer(Modifier.width(8.dp))
            IconButtonCircle(icon = Icons.Rounded.Search, onClick = onToggleSearch)
            Spacer(Modifier.width(8.dp))
            IconButtonCircle(icon = Icons.Rounded.Refresh, onClick = onRescan)
        }

        if (showSearch) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text(if (lang == AppLang.EN) "Search tracks..." else "Поиск треков...") },
                singleLine = true,
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = accent,
                    unfocusedBorderColor = MaterialTheme.colorScheme.surfaceVariant
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            )
        }

        if (filtered.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        if (showFavoritesOnly) Icons.Rounded.FavoriteBorder else Icons.Rounded.MusicNote,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.size(44.dp)
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = if (showFavoritesOnly) {
                            when (lang) { AppLang.UK -> "Поки немає обраних"; AppLang.EN -> "No favorites yet"; else -> "Пока нет избранных" }
                        } else {
                            if (lang == AppLang.EN) "No tracks found" else "Треки не найдены"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(
                    items = filtered,
                    key = { it.id },
                    contentType = { "track_row" }
                ) { track ->
                    val isSelected = currentTrack?.id == track.id
                    val isFav = favoriteIds.contains(track.id)
                    var rowBmp by remember(track.id) { mutableStateOf<Bitmap?>(null) }
                    LaunchedEffect(track.id) {
                        rowBmp = HarmoniaMediaScanner.loadAlbumArt(context, track)
                    }

                    Surface(
                        onClick = { onTrackClick(track) },
                        shape = RoundedCornerShape(24.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TrackCoverArt(track = track, bitmap = rowBmp, sizeDp = 52, cornerDp = 16)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = track.title,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = track.artist,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(horizontalAlignment = Alignment.End) {
                                Surface(
                                    shape = CircleShape,
                                    color = if (track.qualityLabel == "LOSSLESS") accent.copy(alpha = 0.22f)
                                    else MaterialTheme.colorScheme.surfaceVariant
                                ) {
                                    Text(
                                        text = "${track.extension} · ${track.qualityLabel}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (track.qualityLabel == "LOSSLESS") accent else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                Spacer(Modifier.height(4.dp))
                                Icon(
                                    imageVector = if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                    contentDescription = null,
                                    tint = if (isFav) accent else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                    modifier = Modifier
                                        .size(19.dp)
                                        .clickable { onToggleFavorite(track) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterPill(label: String, active: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (active) Color.White else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp)
        )
    }
}

@Composable
private fun MiniPlayerBar(
    track: AudioTrack,
    bitmap: Bitmap?,
    isPlaying: Boolean,
    progressProvider: () -> Float,
    accent: Color,
    onOpen: () -> Unit,
    onTogglePlay: () -> Unit,
    onNext: () -> Unit,
    onPrev: () -> Unit
) {
    var dragAccum by remember { mutableFloatStateOf(0f) }

    Surface(
        onClick = onOpen,
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 6.dp)
            .pointerInput(track.id) {
                detectHorizontalDragGestures(
                    onDragStart = { dragAccum = 0f },
                    onHorizontalDrag = { _, dragAmount -> dragAccum += dragAmount },
                    onDragEnd = {
                        when {
                            dragAccum < -90f -> onNext()
                            dragAccum > 90f -> onPrev()
                        }
                        dragAccum = 0f
                    }
                )
            }
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TrackCoverArt(track = track, bitmap = bitmap, sizeDp = 46, cornerDp = 14)
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = track.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = track.artist,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(8.dp))
                Surface(
                    onClick = onTogglePlay,
                    shape = CircleShape,
                    color = accent,
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Spacer(Modifier.width(4.dp))
                Surface(
                    onClick = onNext,
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.SkipNext, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(20.dp))
                    }
                }
            }
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
            ) {
                val p = progressProvider().coerceIn(0f, 1f)
                drawRect(color = accent.copy(alpha = 0.2f), size = size)
                drawRect(color = accent, size = Size(size.width * p, size.height))
            }
        }
    }
}

@Composable
private fun HarmoniaBottomNav(
    activeTab: MainTab,
    showFavoritesOnly: Boolean,
    favCount: Int,
    lang: AppLang,
    onSelectTracks: () -> Unit,
    onSelectFavorites: () -> Unit,
    onSelectSettings: () -> Unit,
    onSelectInfo: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(32.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            NavPill(
                icon = Icons.Rounded.MusicNote,
                label = when (lang) { AppLang.UK -> "Треки"; AppLang.EN -> "Tracks"; else -> "Треки" },
                selected = activeTab == MainTab.TRACKS && !showFavoritesOnly,
                onClick = onSelectTracks
            )
            NavPill(
                icon = Icons.Rounded.Favorite,
                label = if (favCount > 0) "$favCount" else when (lang) { AppLang.UK -> "Обране"; AppLang.EN -> "Fav"; else -> "Любимые" },
                selected = activeTab == MainTab.TRACKS && showFavoritesOnly,
                onClick = onSelectFavorites
            )
            NavPill(
                icon = Icons.Rounded.Tune,
                label = when (lang) { AppLang.UK -> "Опції"; AppLang.EN -> "Options"; else -> "Опции" },
                selected = activeTab == MainTab.SETTINGS,
                onClick = onSelectSettings
            )
            NavPill(
                icon = Icons.Rounded.Info,
                label = when (lang) { AppLang.UK -> "Інфо"; AppLang.EN -> "Info"; else -> "Инфо" },
                selected = activeTab == MainTab.INFO,
                onClick = onSelectInfo
            )
        }
    }
}

@Composable
private fun NavPill(icon: ImageVector, label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 15.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
            if (selected) {
                Spacer(Modifier.width(6.dp))
                Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
private fun FullPlayerScreen(
    track: AudioTrack,
    bitmap: Bitmap?,
    waveform: FloatArray?,
    isPlaying: Boolean,
    isFavorite: Boolean,
    shuffleEnabled: Boolean,
    repeatEnabled: Boolean,
    positionProvider: () -> Long,
    durationMs: Long,
    playerStyle: PlayerStyle,
    buttonStyle: ButtonStyle,
    seekbarStyle: SeekbarStyle,
    visMode: VisualizerMode,
    fftBars: FloatArray,
    friendlyDevice: String,
    outputProfile: OutputProfile,
    accent: Color,
    dspActive: Boolean,
    warmBassEnabled: Boolean,
    lang: AppLang,
    sheetProgress: Float,
    onVisModeChange: (VisualizerMode) -> Unit,
    onSeekTo: (Long) -> Unit,
    onTogglePlay: () -> Unit,
    onNext: () -> Unit,
    onPrev: () -> Unit,
    onToggleShuffle: () -> Unit,
    onToggleRepeat: () -> Unit,
    onToggleFavorite: () -> Unit,
    onCollapse: () -> Unit,
    onQuickOpenSettings: (SettingsSubpage) -> Unit,
    onDragFraction: (Float) -> Unit,
    onDragEnd: () -> Unit
) {
    val density = LocalDensity.current
    val maxHeightPx = with(density) { 820.dp.toPx() }
    val vinylTransition = rememberInfiniteTransition(label = "vinyl")
    val vinylAngle by vinylTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(14000, easing = LinearEasing), RepeatMode.Restart),
        label = "vinyl_rot"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                translationY = (1f - sheetProgress) * maxHeightPx
                alpha = (0.35f + sheetProgress * 0.65f).coerceIn(0f, 1f)
            }
            .background(MaterialTheme.colorScheme.background)
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onVerticalDrag = { _, dragAmount -> onDragFraction(dragAmount / maxHeightPx) },
                    onDragEnd = { onDragEnd() },
                    onDragCancel = { onDragEnd() }
                )
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .padding(top = 10.dp, bottom = 10.dp)
                    .width(46.dp)
                    .height(5.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f))
                    .clickable { onCollapse() }
            )

            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val rightName = if (outputProfile == OutputProfile.S21U_SPEAKERS) "Speakers" else outputProfile.label
                    Text(
                        text = "$friendlyDevice × $rightName",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${track.extension} · ${track.qualityLabel}",
                        style = MaterialTheme.typography.labelMedium,
                        color = accent
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            val artSizeMod = when (playerStyle) {
                PlayerStyle.FULL_BLEED -> Modifier.fillMaxWidth().aspectRatio(1.02f)
                PlayerStyle.COMPACT -> Modifier.size(210.dp)
                PlayerStyle.VINYL -> Modifier.size(265.dp)
                PlayerStyle.CLASSIC -> Modifier.fillMaxWidth().aspectRatio(1.08f)
            }
            Box(
                modifier = artSizeMod
                    .clip(if (playerStyle == PlayerStyle.VINYL) CircleShape else RoundedCornerShape(32.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(Color(track.gradientColors.first), Color(track.gradientColors.second))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (bitmap != null) {
                    Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = track.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                if (playerStyle == PlayerStyle.VINYL && isPlaying) rotationZ = vinylAngle
                            }
                    )
                } else {
                    Text(
                        text = track.initials,
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = 64.sp,
                        modifier = Modifier.graphicsLayer {
                            if (playerStyle == PlayerStyle.VINYL && isPlaying) rotationZ = vinylAngle
                        }
                    )
                }

                if (visMode != VisualizerMode.OFF) {
                    Canvas(modifier = Modifier.fillMaxSize().padding(20.dp)) {
                        when (visMode) {
                            VisualizerMode.SPECTRUM -> {
                                val count = fftBars.size.coerceAtLeast(1)
                                val step = size.width / count
                                for (i in 0 until count) {
                                    val v = if (isPlaying) fftBars[i].coerceAtLeast(0.08f) else 0.08f
                                    val bh = size.height * 0.5f * v
                                    drawRoundRect(
                                        color = Color.White.copy(alpha = 0.85f),
                                        topLeft = Offset(i * step + step * 0.2f, size.height * 0.52f - bh / 2f),
                                        size = Size(step * 0.6f, bh),
                                        cornerRadius = CornerRadius(10f, 10f)
                                    )
                                }
                            }
                            VisualizerMode.WAVE -> {
                                val path = Path()
                                val count = 48
                                for (i in 0..count) {
                                    val x = size.width * (i / count.toFloat())
                                    val amp = if (isPlaying) (fftBars[i % fftBars.size] * 48f + 12f) else 10f
                                    val y = size.height * 0.5f + sin(i * 0.45f) * amp
                                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                                }
                                drawPath(path, color = Color.White.copy(alpha = 0.9f), style = Stroke(width = 6f, cap = StrokeCap.Round))
                            }
                            VisualizerMode.AURA -> {
                                val avg = if (isPlaying) fftBars.average().toFloat() else 0.1f
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        listOf(accent.copy(alpha = 0.45f + avg * 0.4f), Color.Transparent)
                                    ),
                                    radius = size.minDimension * (0.28f + avg * 0.28f)
                                )
                            }
                            VisualizerMode.OFF -> Unit
                        }
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.62f),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 14.dp)
                ) {
                    Row(modifier = Modifier.padding(4.dp)) {
                        VisualizerMode.entries.forEach { m ->
                            val active = m == visMode
                            val label = when (lang) { AppLang.UK -> m.uk; AppLang.EN -> m.en; else -> m.ru }
                            Surface(
                                onClick = { onVisModeChange(m) },
                                shape = CircleShape,
                                color = if (active) accent else Color.Transparent
                            ) {
                                Text(
                                    text = label,
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = track.title,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = track.artist,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(12.dp))
                val heartScale by animateFloatAsState(
                    targetValue = if (isFavorite) 1.12f else 1f,
                    animationSpec = spring(dampingRatio = 0.55f, stiffness = 420f),
                    label = "heart_scale"
                )
                Surface(
                    onClick = onToggleFavorite,
                    shape = CircleShape,
                    color = if (isFavorite) accent.copy(alpha = 0.24f) else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .size(50.dp)
                        .scale(heartScale)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = null,
                            tint = if (isFavorite) accent else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            HarmoniaPrecisionSeekbar(
                positionProvider = positionProvider,
                durationMs = durationMs,
                waveform = waveform,
                style = seekbarStyle,
                isPlaying = isPlaying,
                accent = accent,
                onSeekTo = onSeekTo
            )

            Spacer(Modifier.height(14.dp))

            TransportControls(
                isPlaying = isPlaying,
                shuffleEnabled = shuffleEnabled,
                repeatEnabled = repeatEnabled,
                buttonStyle = buttonStyle,
                accent = accent,
                onTogglePlay = onTogglePlay,
                onNext = onNext,
                onPrev = onPrev,
                onToggleShuffle = onToggleShuffle,
                onToggleRepeat = onToggleRepeat
            )

            Spacer(Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickSpecCard(
                    modifier = Modifier.weight(1f),
                    label = "ENGINE",
                    value = if (outputProfile.isBeta) "${outputProfile.label}*" else "Harmonia",
                    onClick = { onQuickOpenSettings(SettingsSubpage.DEVICE_OUTPUT) }
                )
                QuickSpecCard(
                    modifier = Modifier.weight(1f),
                    label = "EQ",
                    value = if (dspActive && warmBassEnabled) "Warm ON" else "Custom",
                    onClick = { onQuickOpenSettings(SettingsSubpage.AUDIO_EQ) }
                )
                QuickSpecCard(
                    modifier = Modifier.weight(1f),
                    label = "DEVICE",
                    value = "S21 Ultra",
                    onClick = { onQuickOpenSettings(SettingsSubpage.DEVICE_OUTPUT) }
                )
            }
        }
    }
}

@Composable
private fun QuickSpecCard(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(3.dp))
            Text(value, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun HarmoniaPrecisionSeekbar(
    positionProvider: () -> Long,
    durationMs: Long,
    waveform: FloatArray?,
    style: SeekbarStyle,
    isPlaying: Boolean,
    accent: Color,
    onSeekTo: (Long) -> Unit
) {
    val safeDur = durationMs.coerceAtLeast(1L)
    val latestPos by rememberUpdatedState(positionProvider())
    var isDragging by remember { mutableStateOf(false) }
    var dragProgress by remember { mutableFloatStateOf(0f) }
    var dragStartProg by remember { mutableFloatStateOf(0f) }
    var dragAccumX by remember { mutableFloatStateOf(0f) }

    val zoom by animateFloatAsState(
        targetValue = if (isDragging) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 340f),
        label = "seek_zoom"
    )

    val displayProgress = if (isDragging) dragProgress else (latestPos.toFloat() / safeDur).coerceIn(0f, 1f)
    val displayMs = (displayProgress * safeDur).toLong()

    val wavePhase by rememberInfiniteTransition(label = "m3wave").animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(2200, easing = LinearEasing), RepeatMode.Restart),
        label = "m3phase"
    )

    Column(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(28.dp),
            contentAlignment = Alignment.Center
        ) {
            if (zoom > 0.05f) {
                Surface(
                    shape = CircleShape,
                    color = accent,
                    modifier = Modifier.alpha(zoom).scale(0.85f + zoom * 0.15f)
                ) {
                    Text(
                        text = formatTimeMs(displayMs, showTenths = true),
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height((46 + zoom * 16).dp)
                .pointerInput(safeDur) {
                    detectHorizontalDragGestures(
                        onDragStart = {
                            val p = (latestPos.toFloat() / safeDur).coerceIn(0f, 1f)
                            dragStartProg = p
                            dragProgress = p
                            dragAccumX = 0f
                            isDragging = true
                        },
                        onHorizontalDrag = { _, dragAmount ->
                            dragAccumX += dragAmount
                            val sensitivity = if (style == SeekbarStyle.WAVEFORM) 1.6f else 1.0f
                            val delta = (dragAccumX / size.width.coerceAtLeast(1)) / sensitivity
                            dragProgress = (dragStartProg + delta).coerceIn(0f, 1f)
                        },
                        onDragEnd = {
                            onSeekTo((dragProgress * safeDur).toLong())
                            isDragging = false
                        },
                        onDragCancel = { isDragging = false }
                    )
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val midY = size.height / 2f
                val activeColor = accent
                val inactiveColor = accent.copy(alpha = 0.24f)

                when (style) {
                    SeekbarStyle.WAVEFORM -> {
                        val peaks = waveform
                        if (peaks != null && peaks.isNotEmpty()) {
                            val total = peaks.size
                            val barSpacing = (size.width / 54f) * (1f + zoom * 0.65f)
                            val barW = (barSpacing * 0.56f).coerceIn(4f, 11f)
                            val halfBars = (size.width / barSpacing / 2f).toInt() + 2
                            val centerFloat = displayProgress * (total - 1)

                            for (offsetIdx in -halfBars..halfBars) {
                                val barIdx = centerFloat.roundToInt() + offsetIdx
                                if (barIdx in 0 until total) {
                                    val x = size.width / 2f + (barIdx - centerFloat) * barSpacing
                                    val amp = peaks[barIdx].coerceIn(0.12f, 1f)
                                    val h = amp * size.height * (0.72f + zoom * 0.2f)
                                    val isPlayed = barIdx <= centerFloat
                                    drawRoundRect(
                                        color = if (isPlayed) activeColor else inactiveColor,
                                        topLeft = Offset(x - barW / 2f, midY - h / 2f),
                                        size = Size(barW, h),
                                        cornerRadius = CornerRadius(barW / 2f, barW / 2f)
                                    )
                                }
                            }
                            drawRoundRect(
                                color = activeColor,
                                topLeft = Offset(size.width / 2f - 2.5f, midY - size.height * 0.44f),
                                size = Size(5f, size.height * 0.88f),
                                cornerRadius = CornerRadius(4f, 4f)
                            )
                        } else {
                            drawWavyM3(displayProgress, if (isPlaying) wavePhase else 0f, activeColor, inactiveColor)
                        }
                    }
                    SeekbarStyle.WAVY -> drawWavyM3(displayProgress, if (isPlaying) wavePhase else 0f, activeColor, inactiveColor)
                    SeekbarStyle.PILL -> {
                        val h = 14f + zoom * 6f
                        drawRoundRect(inactiveColor, Offset(0f, midY - h / 2f), Size(size.width, h), CornerRadius(h, h))
                        drawRoundRect(activeColor, Offset(0f, midY - h / 2f), Size(size.width * displayProgress, h), CornerRadius(h, h))
                        val tx = size.width * displayProgress
                        drawRoundRect(activeColor, Offset(tx - 5f, midY - h - 8f), Size(10f, h * 2 + 16f), CornerRadius(6f, 6f))
                    }
                    SeekbarStyle.THIN -> {
                        drawLine(inactiveColor, Offset(0f, midY), Offset(size.width, midY), strokeWidth = 6f, cap = StrokeCap.Round)
                        drawLine(activeColor, Offset(0f, midY), Offset(size.width * displayProgress, midY), strokeWidth = 6f, cap = StrokeCap.Round)
                        drawCircle(activeColor, radius = 12f + zoom * 6f, center = Offset(size.width * displayProgress, midY))
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(formatTimeMs(displayMs), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(formatTimeMs(safeDur), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawWavyM3(
    progress: Float,
    phase: Float,
    activeColor: Color,
    inactiveColor: Color
) {
    val midY = size.height / 2f
    val splitX = size.width * progress
    val path = Path()
    val steps = 72
    for (i in 0..steps) {
        val x = splitX * (i / steps.toFloat())
        val y = midY + sin(x * 0.045f + phase) * 9f
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    drawPath(path, color = activeColor, style = Stroke(width = 8f, cap = StrokeCap.Round))
    drawLine(inactiveColor, Offset(splitX + 6f, midY), Offset(size.width, midY), strokeWidth = 8f, cap = StrokeCap.Round)
    drawRoundRect(activeColor, Offset(splitX - 4f, midY - 18f), Size(8f, 36f), CornerRadius(6f, 6f))
}

@Composable
private fun TransportControls(
    isPlaying: Boolean,
    shuffleEnabled: Boolean,
    repeatEnabled: Boolean,
    buttonStyle: ButtonStyle,
    accent: Color,
    onTogglePlay: () -> Unit,
    onNext: () -> Unit,
    onPrev: () -> Unit,
    onToggleShuffle: () -> Unit,
    onToggleRepeat: () -> Unit
) {
    val playShape = when (buttonStyle) {
        ButtonStyle.SOFT -> RoundedCornerShape(26.dp)
        else -> CircleShape
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            onClick = onToggleShuffle,
            shape = CircleShape,
            color = if (shuffleEnabled) accent.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.size(48.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.Shuffle, null, tint = if (shuffleEnabled) accent else MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        if (buttonStyle == ButtonStyle.EXPRESSIVE) {
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surfaceVariant) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButtonCircle(icon = Icons.Rounded.SkipPrevious, onClick = onPrev)
                    Surface(
                        onClick = onTogglePlay,
                        shape = playShape,
                        color = accent,
                        modifier = Modifier.size(66.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                    }
                    IconButtonCircle(icon = Icons.Rounded.SkipNext, onClick = onNext)
                }
            }
        } else {
            IconButtonCircle(icon = Icons.Rounded.SkipPrevious, onClick = onPrev)
            Surface(
                onClick = onTogglePlay,
                shape = playShape,
                color = accent,
                modifier = Modifier.size(68.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(34.dp)
                    )
                }
            }
            IconButtonCircle(icon = Icons.Rounded.SkipNext, onClick = onNext)
        }

        Surface(
            onClick = onToggleRepeat,
            shape = CircleShape,
            color = if (repeatEnabled) accent.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.size(48.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.Repeat, null, tint = if (repeatEnabled) accent else MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun SettingsScreen(
    subpage: SettingsSubpage,
    onNavigate: (SettingsSubpage) -> Unit,
    lang: AppLang,
    themeMode: AppThemeMode,
    accentIndex: Int,
    playerStyle: PlayerStyle,
    buttonStyle: ButtonStyle,
    seekbarStyle: SeekbarStyle,
    animPreset: AnimPreset,
    outputProfile: OutputProfile,
    hapticLevel: Int,
    blurIntensity: Float,
    beatGradientEnabled: Boolean,
    warmBassEnabled: Boolean,
    dspActive: Boolean,
    realSessionId: Int,
    hasMicPerm: Boolean,
    topBalance: Float,
    bottomBalance: Float,
    eqBands: List<EqBand>,
    fftBars: FloatArray,
    onThemeChange: (AppThemeMode) -> Unit,
    onAccentChange: (Int) -> Unit,
    onPlayerStyleChange: (PlayerStyle) -> Unit,
    onButtonStyleChange: (ButtonStyle) -> Unit,
    onSeekbarStyleChange: (SeekbarStyle) -> Unit,
    onAnimPresetChange: (AnimPreset) -> Unit,
    onOutputChange: (OutputProfile) -> Unit,
    onHapticChange: (Int) -> Unit,
    onBlurChange: (Float) -> Unit,
    onBeatGradientChange: (Boolean) -> Unit,
    onWarmBassToggle: () -> Unit,
    onBalanceChange: (Float, Float) -> Unit,
    onEqBandChange: (Int, Float) -> Unit,
    onEqPreset: (List<EqBand>) -> Unit,
    onRequestMic: () -> Unit
) {
    val accent = AccentSwatches[accentIndex]
    val scroll = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scroll)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (subpage != SettingsSubpage.NONE) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable { onNavigate(SettingsSubpage.NONE) }
                    .padding(vertical = 6.dp, horizontal = 4.dp)
            ) {
                Icon(Icons.Rounded.ArrowBack, null, tint = MaterialTheme.colorScheme.onBackground)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (lang == AppLang.EN) "Back to Options" else "Назад к опциям",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        }

        when (subpage) {
            SettingsSubpage.NONE -> {
                Text(
                    text = if (lang == AppLang.EN) "Options" else "Опции",
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                SettingsHubCard(
                    icon = Icons.Rounded.Equalizer,
                    title = "Звук и эквалайзер",
                    subtitle = if (dspActive && warmBassEnabled) "DSP активно • Warm Bass включён" else "Живой FFT-спектр, пресеты и баланс",
                    badge = if (dspActive) "ON" else null,
                    onClick = { onNavigate(SettingsSubpage.AUDIO_EQ) }
                )
                SettingsHubCard(
                    icon = Icons.Rounded.Speaker,
                    title = "Устройство и вывод",
                    subtitle = "Galaxy S21 Ultra • виброотклик и движки BETA",
                    badge = if (warmBassEnabled) "WARM" else null,
                    onClick = { onNavigate(SettingsSubpage.DEVICE_OUTPUT) }
                )
                SettingsHubCard(
                    icon = Icons.Rounded.Palette,
                    title = "Внешний вид",
                    subtitle = "Тема, акценты, стиль плеера, кнопок и дорожки",
                    onClick = { onNavigate(SettingsSubpage.APPEARANCE) }
                )
                SettingsHubCard(
                    icon = Icons.Rounded.AutoAwesome,
                    title = "Анимации и физика",
                    subtitle = "Волна Избранного, импульс паузы и блюр",
                    onClick = { onNavigate(SettingsSubpage.ANIMATIONS) }
                )
            }

            SettingsSubpage.AUDIO_EQ -> {
                ExpressiveSectionCard("Живой спектр (FFT)") {
                    if (!hasMicPerm) {
                        Text(
                            "Для живых частот и градиента в такт Android требует разрешение RECORD_AUDIO (запись звука не ведётся).",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(10.dp))
                        Button(
                            onClick = onRequestMic,
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(containerColor = accent)
                        ) {
                            Icon(Icons.Rounded.Mic, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Разрешить спектр")
                        }
                    } else {
                        Canvas(modifier = Modifier.fillMaxWidth().height(92.dp)) {
                            val count = fftBars.size.coerceAtLeast(1)
                            val gap = 6f
                            val bw = ((size.width - gap * (count - 1)) / count).coerceAtLeast(4f)
                            for (i in 0 until count) {
                                val v = fftBars[i].coerceIn(0.06f, 1f)
                                val h = size.height * v
                                drawRoundRect(
                                    color = accent.copy(alpha = 0.35f + v * 0.65f),
                                    topLeft = Offset(i * (bw + gap), size.height - h),
                                    size = Size(bw, h),
                                    cornerRadius = CornerRadius(bw / 2f, bw / 2f)
                                )
                            }
                        }
                    }
                }

                ExpressiveSectionCard("Пресеты эквалайзера") {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterPill("S21U Warm", false) { onEqPreset(defaultS21UltraBands()) }
                        FilterPill("Redmi 5 Pro", false) { onEqPreset(redmiBudsBands()) }
                        FilterPill("Flat", false) { onEqPreset(flatBands()) }
                    }
                    Spacer(Modifier.height(12.dp))
                    eqBands.forEachIndexed { idx, band ->
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("${band.label} Hz", style = MaterialTheme.typography.labelLarge)
                                Text("%+.1f dB".format(band.gainDb), style = MaterialTheme.typography.labelMedium, color = accent)
                            }
                            M3ExpressiveSlider(band.gainDb, -6f..6f, accent) { onEqBandChange(idx, it) }
                        }
                    }
                }

                ExpressiveSectionCard("Баланс стереодинамиков") {
                    Text("Верхний: ${(topBalance * 100).roundToInt()}%", style = MaterialTheme.typography.labelLarge)
                    M3ExpressiveSlider(topBalance, 0.5f..1.35f, accent) { onBalanceChange(it, bottomBalance) }
                    Spacer(Modifier.height(6.dp))
                    Text("Нижний: ${(bottomBalance * 100).roundToInt()}%", style = MaterialTheme.typography.labelLarge)
                    M3ExpressiveSlider(bottomBalance, 0.5f..1.35f, accent) { onBalanceChange(topBalance, it) }
                }
            }

            SettingsSubpage.DEVICE_OUTPUT -> {
                ExpressiveSectionCard("Galaxy S21 Ultra • Без root") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        S21UltraSilhouette(accent = accent, active = warmBassEnabled)
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Surface(
                                shape = CircleShape,
                                color = if (warmBassEnabled && dspActive) Color(0xFF10B981).copy(alpha = 0.2f)
                                else MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Text(
                                    text = if (warmBassEnabled && dspActive) "● Активно" else if (warmBassEnabled) "● Ожидает трек" else "○ Выкл",
                                    color = if (warmBassEnabled && dspActive) Color(0xFF10B981) else MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = MaterialTheme.typography.labelLarge,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                )
                            }
                            Text("Session ID: #$realSessionId", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("Стереодинамики • Бас 135 Hz", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("Лимитер защиты: ВКЛ", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Button(
                        onClick = onWarmBassToggle,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = if (warmBassEnabled) Color(0xFF10B981) else accent),
                        modifier = Modifier.fillMaxWidth().height(52.dp)
                    ) {
                        Icon(if (warmBassEnabled) Icons.Rounded.Check else Icons.Rounded.GraphicEq, null)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            if (warmBassEnabled) "S21 Ultra Warm Bass — Активно" else "Включить S21 Ultra Warm Bass",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }

                ExpressiveSectionCard("Виброотклик") {
                    SegmentedChoiceRow(
                        items = listOf(0 to "Выкл", 1 to "Мягко", 2 to "Средне", 3 to "Чётко"),
                        selected = hapticLevel,
                        accent = accent,
                        onSelect = onHapticChange
                    )
                }

                ExpressiveSectionCard("Аудиовыход и движки") {
                    OutputProfile.entries.forEach { p ->
                        val sel = p == outputProfile
                        Surface(
                            onClick = { onOutputChange(p) },
                            shape = RoundedCornerShape(22.dp),
                            color = if (sel) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.background,
                            modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    if (p == OutputProfile.S21U_SPEAKERS) Icons.Rounded.Speaker else Icons.Rounded.Headphones,
                                    null,
                                    tint = if (sel) accent else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(p.label, style = MaterialTheme.typography.titleSmall)
                                    Text(p.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                if (p.isBeta) {
                                    Surface(shape = CircleShape, color = accent.copy(alpha = 0.2f)) {
                                        Text("BETA", style = MaterialTheme.typography.labelSmall, color = accent, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            SettingsSubpage.APPEARANCE -> {
                ExpressiveSectionCard("Тема и акценты") {
                    SegmentedChoiceRow(
                        items = AppThemeMode.entries.map { it to when (lang) { AppLang.UK -> it.labelUk; AppLang.EN -> it.labelEn; else -> it.labelRu } },
                        selected = themeMode,
                        accent = accent,
                        onSelect = onThemeChange
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        AccentSwatches.forEachIndexed { i, col ->
                            val sel = i == accentIndex
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(col)
                                    .clickable { onAccentChange(i) },
                                contentAlignment = Alignment.Center
                            ) {
                                if (sel) Icon(Icons.Rounded.Check, null, tint = Color.White, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }

                ExpressiveSectionCard("Стиль плеера") {
                    PlayerStyle.entries.forEach { st ->
                        OptionRowCard(
                            title = st.label,
                            desc = when (lang) { AppLang.UK -> st.descUk; AppLang.EN -> st.descEn; else -> st.descRu },
                            selected = st == playerStyle,
                            accent = accent,
                            onClick = { onPlayerStyleChange(st) }
                        )
                    }
                }

                ExpressiveSectionCard("Стиль кнопок") {
                    ButtonStyle.entries.forEach { st ->
                        OptionRowCard(
                            title = st.label,
                            desc = when (lang) { AppLang.UK -> st.descUk; AppLang.EN -> st.descEn; else -> st.descRu },
                            selected = st == buttonStyle,
                            accent = accent,
                            onClick = { onButtonStyleChange(st) }
                        )
                    }
                }

                ExpressiveSectionCard("Стиль дорожки перемотки") {
                    SeekbarStyle.entries.forEach { st ->
                        OptionRowCard(
                            title = st.label,
                            desc = when (lang) { AppLang.UK -> st.descUk; AppLang.EN -> st.descEn; else -> st.descRu },
                            selected = st == seekbarStyle,
                            accent = accent,
                            onClick = { onSeekbarStyleChange(st) }
                        )
                    }
                }
            }

            SettingsSubpage.ANIMATIONS -> {
                ExpressiveSectionCard("Физика и пресеты движения") {
                    AnimPreset.entries.forEach { p ->
                        OptionRowCard(
                            title = p.label,
                            desc = when (lang) { AppLang.UK -> p.descUk; AppLang.EN -> p.descEn; else -> p.descRu },
                            selected = p == animPreset,
                            accent = accent,
                            onClick = { onAnimPresetChange(p) }
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    AnimationPreviewCard(preset = animPreset, accent = accent)
                }

                ExpressiveSectionCard("Эффекты и блюр") {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Сила блюра и жидкости", style = MaterialTheme.typography.titleSmall)
                        Text("${blurIntensity.roundToInt()} dp", style = MaterialTheme.typography.labelLarge, color = accent)
                    }
                    M3ExpressiveSlider(blurIntensity, 4f..32f, accent, onBlurChange)
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Градиент в такт музыке", style = MaterialTheme.typography.titleSmall)
                            Text("Реагирует на бас, середину и верха (FFT)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = beatGradientEnabled,
                            onCheckedChange = onBeatGradientChange,
                            colors = SwitchDefaults.colors(checkedTrackColor = accent)
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun SettingsHubCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    badge: String? = null,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(26.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(2.dp))
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (badge != null) {
                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primary) {
                    Text(badge, style = MaterialTheme.typography.labelSmall, color = Color.White, modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp))
                }
            }
        }
    }
}

@Composable
private fun ExpressiveSectionCard(title: String, content: @Composable () -> Unit) {
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            Spacer(Modifier.height(10.dp))
            content()
        }
    }
}

@Composable
private fun OptionRowCard(title: String, desc: String, selected: Boolean, accent: Color, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = if (selected) accent else MaterialTheme.colorScheme.onSurface)
                Text(desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (selected) {
                Box(
                    modifier = Modifier.size(26.dp).clip(CircleShape).background(accent),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Check, null, tint = Color.White, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@Composable
private fun <T> SegmentedChoiceRow(
    items: List<Pair<T, String>>,
    selected: T,
    accent: Color,
    onSelect: (T) -> Unit
) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.padding(4.dp)) {
            items.forEach { (value, label) ->
                val isSel = value == selected
                Surface(
                    onClick = { onSelect(value) },
                    shape = CircleShape,
                    color = if (isSel) accent else Color.Transparent,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 9.dp)) {
                        Text(
                            label,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isSel) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun M3ExpressiveSlider(
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    accent: Color,
    onValueChange: (Float) -> Unit
) {
    val norm = ((value - valueRange.start) / (valueRange.endInclusive - valueRange.start)).coerceIn(0f, 1f)
    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth().height(34.dp)) {
        Canvas(modifier = Modifier.fillMaxWidth().height(12.dp)) {
            drawRoundRect(
                color = accent.copy(alpha = 0.22f),
                size = size,
                cornerRadius = CornerRadius(size.height / 2f, size.height / 2f)
            )
            drawRoundRect(
                color = accent,
                size = Size(size.width * norm, size.height),
                cornerRadius = CornerRadius(size.height / 2f, size.height / 2f)
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            colors = SliderDefaults.colors(
                thumbColor = accent,
                activeTrackColor = Color.Transparent,
                inactiveTrackColor = Color.Transparent
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun AnimationPreviewCard(preset: AnimPreset, accent: Color) {
    val anim = rememberInfiniteTransition(label = "preview")
    val t by anim.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = preset.durationMs * 3 + 350, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "preview_t"
    )
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.fillMaxWidth().height(64.dp)
    ) {
        Box(contentAlignment = Alignment.CenterStart, modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val x = (size.width - 36f) * t + 18f
                val y = size.height / 2f
                drawLine(accent.copy(alpha = 0.22f), Offset(18f, y), Offset(size.width - 18f, y), strokeWidth = 10f, cap = StrokeCap.Round)
                drawCircle(accent, radius = 16f, center = Offset(x, y))
            }
        }
    }
}

@Composable
private fun S21UltraSilhouette(accent: Color, active: Boolean) {
    Canvas(modifier = Modifier.size(width = 86.dp, height = 164.dp)) {
        val w = size.width
        val h = size.height
        drawRoundRect(
            color = if (active) accent.copy(alpha = 0.22f) else Color(0xFF475569),
            topLeft = Offset.Zero,
            size = Size(w, h),
            cornerRadius = CornerRadius(18f, 18f)
        )
        drawRoundRect(
            color = if (active) accent else Color(0xFF64748B),
            topLeft = Offset.Zero,
            size = Size(w, h),
            cornerRadius = CornerRadius(18f, 18f),
            style = Stroke(width = 3f)
        )
        val iw = w * 0.45f
        val ih = h * 0.34f
        drawRoundRect(
            color = Color(0xFF1E293B),
            topLeft = Offset(w * 0.06f, h * 0.03f),
            size = Size(iw, ih),
            cornerRadius = CornerRadius(10f, 10f)
        )
        val cx = w * 0.21f
        val r = w * 0.085f
        listOf(0.11f, 0.20f, 0.295f).forEachIndexed { idx, fy ->
            drawCircle(Color(0xFF0F172A), radius = r, center = Offset(cx, h * fy))
            if (idx == 2) {
                drawRoundRect(
                    color = Color(0xFF334155),
                    topLeft = Offset(cx - r * 0.55f, h * fy - r * 0.42f),
                    size = Size(r * 1.1f, r * 0.84f),
                    cornerRadius = CornerRadius(3f, 3f)
                )
            }
        }
        val rx = w * 0.40f
        drawCircle(Color(0xFF0F172A), radius = w * 0.035f, center = Offset(rx, h * 0.11f))
        drawCircle(Color(0xFFFDE68A), radius = w * 0.03f, center = Offset(rx, h * 0.155f))
        drawCircle(Color(0xFF0F172A), radius = w * 0.048f, center = Offset(rx, h * 0.20f))
    }
}

@Composable
private fun InfoScreen(
    lang: AppLang,
    friendlyDevice: String,
    onOpenInstagram: () -> Unit
) {
    val credit = when (lang) {
        AppLang.UK -> "Від Avxiid (by Helium & Gemini)"
        AppLang.EN -> "From Avxiid (by Helium & Gemini)"
        else -> "От Avxiid (by Helium & Gemini)"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ExpressiveSectionCard("Harmonia for S21U • v7.1") {
            Text(
                text = "Полностью бесплатный плеер без рекламы.",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = credit,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Нативный Android-плеер в стиле Material 3 Expressive, созданный с фокусом на акустику $friendlyDevice без root, плавные 120 Гц, реальную обработку звука через DynamicsProcessing и честную карту громкости треков.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(12.dp))
            Button(
                onClick = onOpenInstagram,
                shape = CircleShape,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Instagram @avxiid")
            }
        }

        ExpressiveSectionCard("Что нового в v7.1") {
            Text("• Избранное перенесено вниз под большой палец (векторное сердце)", style = MaterialTheme.typography.bodyMedium)
            Text("• Добавлена сортировка: А–Я, Я–А, Артист, Дольше, Короче", style = MaterialTheme.typography.bodyMedium)
            Text("• Сохранена вся база v7.0: 120 Гц Release, DSP, FFT, AGSL", style = MaterialTheme.typography.bodyMedium)
        }

        ExpressiveSectionCard("Пометка о BETA") {
            Text(
                text = "Профили AAudio, OpenSL ES и USB Direct помечены как BETA — они переключают профиль интерфейса и готовятся к подключению нативного C++ аудиомодуля.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.height(16.dp))
    }
}
