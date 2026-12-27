package com.avxiid.harmonia

import android.Manifest
import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.media.audiofx.DynamicsProcessing
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.ln
import kotlin.math.sin

class HarmoniaPrefs(context: Context) {
    private val sp = context.getSharedPreferences("harmonia_prefs_v5", Context.MODE_PRIVATE)
    var onboardingDone: Boolean get() = sp.getBoolean("onb_done", false); set(v) = sp.edit().putBoolean("onb_done", v).apply()
    var lang: String get() = sp.getString("lang", "ru") ?: "ru"; set(v) = sp.edit().putString("lang", v).apply()
    var themeMode: Int get() = sp.getInt("theme", 0); set(v) = sp.edit().putInt("theme", v).apply()
    var seedHue: Float get() = sp.getFloat("hue", 265f); set(v) = sp.edit().putFloat("hue", v).apply()
    var blurDp: Float get() = sp.getFloat("blur", 12f); set(v) = sp.edit().putFloat("blur", v).apply()
    var seekStyle: Int get() = sp.getInt("seek", 0); set(v) = sp.edit().putInt("seek", v).apply()
    var vizMode: Int get() = sp.getInt("viz", 0); set(v) = sp.edit().putInt("viz", v).apply()
    var reactiveGrad: Boolean get() = sp.getBoolean("rgrad", true); set(v) = sp.edit().putBoolean("rgrad", v).apply()
    var hapticLevel: Int get() = sp.getInt("hap", 2); set(v) = sp.edit().putInt("hap", v).apply()
    var immersionOn: Boolean get() = sp.getBoolean("imm", false); set(v) = sp.edit().putBoolean("imm", v).apply()
    var bypassAll: Boolean get() = sp.getBoolean("bypass", false); set(v) = sp.edit().putBoolean("bypass", v).apply()
    var hpfOn: Boolean get() = sp.getBoolean("hpf", true); set(v) = sp.edit().putBoolean("hpf", v).apply()
    var crystalOn: Boolean get() = sp.getBoolean("crys", true); set(v) = sp.edit().putBoolean("crys", v).apply()
    var autoSpkOn: Boolean get() = sp.getBoolean("aspk", true); set(v) = sp.edit().putBoolean("aspk", v).apply()
    var topSpk: Float get() = sp.getFloat("tspk", 1.22f); set(v) = sp.edit().putFloat("tspk", v).apply()
    var botSpk: Float get() = sp.getFloat("bspk", 0.94f); set(v) = sp.edit().putFloat("bspk", v).apply()
    var preampDb: Float get() = sp.getFloat("preamp", -2.0f); set(v) = sp.edit().putFloat("preamp", v).apply()
    var presetId: String get() = sp.getString("preset", "s21u") ?: "s21u"; set(v) = sp.edit().putString("preset", v).apply()
    var sampleRate: String get() = sp.getString("sr", "96 kHz") ?: "96 kHz"; set(v) = sp.edit().putString("sr", v).apply()
    var ramBuffer: String get() = sp.getString("ram", "128 MB") ?: "128 MB"; set(v) = sp.edit().putString("ram", v).apply()
    var engineName: String get() = sp.getString("eng", "Harmonia DSP") ?: "Harmonia DSP"; set(v) = sp.edit().putString("eng", v).apply()
    var favIds: Set<Long>
        get() = sp.getStringSet("favs", emptySet())?.mapNotNull { it.toLongOrNull() }?.toSet() ?: emptySet()
        set(v) = sp.edit().putStringSet("favs", v.map { it.toString() }.toSet()).apply()
    var eqBands: List<Float>
        get() {
            val raw = sp.getString("eq", null) ?: return DevicePresets.S21U_WARM_BASS.bandGains.toList()
            val parsed = raw.split(",").mapNotNull { it.toFloatOrNull() }
            return if (parsed.size == 6) parsed else DevicePresets.S21U_WARM_BASS.bandGains.toList()
        }
        set(v) = sp.edit().putString("eq", v.joinToString(",")).apply()
}

/**
 * Dual-channel native DSP (independent L/Top & R/Bottom gain balance + 6-band EQ + Limiter)
 * using Android DynamicsProcessing API (no root required).
 */
class HarmoniaStereoDsp {
    private var dp: DynamicsProcessing? = null
    private val freqs = floatArrayOf(85f, 135f, 280f, 2100f, 4800f, 10500f)

    fun apply(
        sessionId: Int,
        gains: FloatArray,
        preampDb: Float,
        leftScale: Float,
        rightScale: Float,
        bypass: Boolean
    ) {
        if (sessionId == 0) return
        try {
            release()
            val cfg = DynamicsProcessing.Config.Builder(
                DynamicsProcessing.VARIANT_FAVOR_FREQUENCY_RESOLUTION,
                2,
                true, freqs.size,
                false, 0,
                false, 0,
                true
            ).build()
            val proc = DynamicsProcessing(0, sessionId, cfg)

            val leftDb = if (bypass) 0f else (20f * ln(leftScale.coerceIn(0.3f, 1.8f)) / ln(10f))
            val rightDb = if (bypass) 0f else (20f * ln(rightScale.coerceIn(0.3f, 1.8f)) / ln(10f))
            val basePre = if (bypass) 0f else preampDb

            proc.setInputGainByChannelIndex(0, basePre + leftDb)
            proc.setInputGainByChannelIndex(1, basePre + rightDb)

            val eq = DynamicsProcessing.Eq(true, true, freqs.size)
            freqs.forEachIndexed { idx, f ->
                val g = if (bypass) 0f else gains.getOrElse(idx) { 0f }
                eq.setBand(idx, DynamicsProcessing.EqBand(true, f, g))
            }
            proc.setPreEqAllChannelsTo(eq)

            val lim = DynamicsProcessing.Limiter(!bypass, !bypass, 0, 2f, 45f, 12f, -1.5f, 0f)
            proc.setLimiterAllChannelsTo(lim)
            proc.enabled = !bypass
            dp = proc
        } catch (_: Throwable) { }
    }

    fun release() {
        try { dp?.release() } catch (_: Throwable) { }
        dp = null
    }
}

class MainActivity : ComponentActivity() {
    private lateinit var player: ExoPlayer
    private val stereoDsp = HarmoniaStereoDsp()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        player = ExoPlayer.Builder(this).build()
        val prefs = HarmoniaPrefs(this)

        setContent {
            var themeMode by remember { mutableIntStateOf(prefs.themeMode) }
            var seedHue by remember { mutableFloatStateOf(prefs.seedHue) }

            val scheme = remember(themeMode, seedHue) {
                when (themeMode) {
                    0 -> darkColorScheme(
                        background = Color.Black,
                        onBackground = Color(0xFFF5F3F7),
                        surface = Color(0xFF0E0E13),
                        onSurface = Color(0xFFF5F3F7),
                        surfaceVariant = Color(0xFF1A1A23),
                        onSurfaceVariant = Color(0xFFB3ACC2),
                        primary = Color.hsl(seedHue, 0.80f, 0.78f),
                        onPrimary = Color.hsl(seedHue, 0.55f, 0.14f),
                        primaryContainer = Color.hsl(seedHue, 0.44f, 0.24f),
                        onPrimaryContainer = Color.hsl(seedHue, 0.85f, 0.92f)
                    )
                    1 -> darkColorScheme(
                        background = Color.hsl(seedHue, 0.18f, 0.08f),
                        onBackground = Color(0xFFF5F3F7),
                        surface = Color.hsl(seedHue, 0.18f, 0.13f),
                        onSurface = Color(0xFFF5F3F7),
                        surfaceVariant = Color.hsl(seedHue, 0.16f, 0.20f),
                        onSurfaceVariant = Color(0xFFB8B0C8),
                        primary = Color.hsl(seedHue, 0.78f, 0.78f),
                        onPrimary = Color.hsl(seedHue, 0.52f, 0.14f),
                        primaryContainer = Color.hsl(seedHue, 0.42f, 0.26f),
                        onPrimaryContainer = Color.hsl(seedHue, 0.85f, 0.92f)
                    )
                    3 -> lightColorScheme(
                        background = Color(0xFFF4EFE6),
                        onBackground = Color(0xFF272017),
                        surface = Color(0xFFFBF8F3),
                        onSurface = Color(0xFF272017),
                        surfaceVariant = Color(0xFFE7DEC9),
                        onSurfaceVariant = Color(0xFF625646),
                        primary = Color.hsl(seedHue, 0.55f, 0.36f),
                        onPrimary = Color.White,
                        primaryContainer = Color.hsl(seedHue, 0.44f, 0.85f),
                        onPrimaryContainer = Color.hsl(seedHue, 0.52f, 0.16f)
                    )
                    else -> lightColorScheme(
                        background = Color(0xFFF8F5FB),
                        onBackground = Color(0xFF1B1822),
                        surface = Color.White,
                        onSurface = Color(0xFF1B1822),
                        surfaceVariant = Color(0xFFECE6F4),
                        onSurfaceVariant = Color(0xFF564F62),
                        primary = Color.hsl(seedHue, 0.64f, 0.42f),
                        onPrimary = Color.White,
                        primaryContainer = Color.hsl(seedHue, 0.70f, 0.90f),
                        onPrimaryContainer = Color.hsl(seedHue, 0.60f, 0.16f)
                    )
                }
            }

            MaterialTheme(colorScheme = scheme) {
                HarmoniaRoot(
                    player = player,
                    dsp = stereoDsp,
                    prefs = prefs,
                    themeMode = themeMode,
                    onThemeChange = { themeMode = it; prefs.themeMode = it },
                    seedHue = seedHue,
                    onSeedChange = { seedHue = it; prefs.seedHue = it }
                )
            }
        }
    }

    override fun onDestroy() {
        stereoDsp.release()
        player.release()
        super.onDestroy()
    }
}

private fun s21Haptic(context: Context, level: Int, strong: Boolean = false) {
    if (level <= 0) return
    try {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        } ?: return

        val effect = when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && !strong && level == 1 ->
                VibrationEffect.createPredefined(VibrationEffect.EFFECT_TICK)
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && !strong && level == 2 ->
                VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK)
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && strong ->
                VibrationEffect.createPredefined(VibrationEffect.EFFECT_HEAVY_CLICK)
            else -> {
                val ms = when (level) { 1 -> 14L; 2 -> 24L; else -> 36L } + if (strong) 18L else 0L
                val amp = when (level) { 1 -> 165; 2 -> 215; else -> 255 }
                VibrationEffect.createOneShot(ms, amp)
            }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            vibrator.vibrate(effect, VibrationAttributes.createForUsage(VibrationAttributes.USAGE_TOUCH))
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(effect)
        }
    } catch (_: Throwable) { }
}

private fun loadAlbumArt(context: Context, uri: Uri): Bitmap? {
    return try {
        val mmr = MediaMetadataRetriever()
        mmr.setDataSource(context, uri)
        val pic = mmr.embeddedPicture
        mmr.release()
        if (pic != null) BitmapFactory.decodeByteArray(pic, 0, pic.size) else null
    } catch (_: Throwable) { null }
}

private fun fmtTime(ms: Long): String {
    val s = (ms / 1000L).coerceAtLeast(0L)
    return "%d:%02d".format(s / 60L, s % 60L)
}

@Composable
private fun S21UltraVector(mode: Int, primary: Color, phase: Float, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val sx = size.width / 280f
        val sy = size.height / 210f
        val vx = if (mode == 1) sin(phase * 12f) * 3.2f else 0f

        if (mode == 0) {
            val drift = (sin(phase * 2.5f) * 0.5f + 0.5f) * 8f
            val alpha = 1f - (drift / 10f).coerceIn(0f, 0.85f)
            val topP = Path().apply {
                moveTo(188f * sx, (22f - drift) * sy)
                quadraticBezierTo(208f * sx, (12f - drift) * sy, 228f * sx, (22f - drift) * sy)
            }
            val botP = Path().apply {
                moveTo(188f * sx, (186f + drift) * sy)
                quadraticBezierTo(208f * sx, (196f + drift) * sy, 228f * sx, (186f + drift) * sy)
            }
            drawPath(topP, primary.copy(alpha), style = Stroke(3.5f, cap = StrokeCap.Round))
            drawPath(botP, primary.copy(alpha), style = Stroke(3.5f, cap = StrokeCap.Round))
        }

        if (mode == 1) {
            val grow = (sin(phase * 3f) * 0.5f + 0.5f) * 14f
            drawRoundRect(
                color = primary.copy(alpha = (0.75f - grow / 22f).coerceIn(0f, 1f)),
                topLeft = Offset((38f - grow) * sx, (32f - grow) * sy),
                size = Size((68f + grow * 2f) * sx, (148f + grow * 2f) * sy),
                cornerRadius = CornerRadius(24f, 24f),
                style = Stroke(3f)
            )
        }

        val bx = (38f + vx) * sx
        val by = 32f * sy
        drawRoundRect(Color(0xFF7D8895), Offset(bx, by), Size(68f * sx, 148f * sy), CornerRadius(14f, 14f))
        drawRoundRect(Color(0xFF56606B), Offset(bx, by), Size(31f * sx, 50f * sy), CornerRadius(10f, 10f))
        listOf(41.8f, 56.5f, 71.2f).forEachIndexed { idx, cy ->
            drawCircle(Color(0xFF23272E), 5.1f * sx, Offset(bx + 9.5f * sx, cy * sy))
            if (idx == 2) {
                drawRoundRect(Color(0xFF0C0F14), Offset(bx + 7.2f * sx, (cy - 3f) * sy), Size(4.6f * sx, 6f * sy), CornerRadius(2f, 2f))
            } else {
                drawCircle(Color(0xFF101318), 2.9f * sx, Offset(bx + 9.5f * sx, cy * sy))
            }
        }
        drawCircle(Color(0xFF23272E), 3.4f * sx, Offset(bx + 22.8f * sx, 41.8f * sy))
        drawCircle(Color(0xFF0C0F14), 1.0f * sx, Offset(bx + 22.8f * sx, 40.3f * sy))
        drawCircle(Color(0xFF0C0F14), 1.0f * sx, Offset(bx + 22.8f * sx, 43.3f * sy))
        drawCircle(Color(0xFFECEAE0), 1.85f * sx, Offset(bx + 22.8f * sx, 49.2f * sy))
        drawCircle(Color(0xFF23272E), 3.4f * sx, Offset(bx + 22.8f * sx, 56.5f * sy))
        drawCircle(Color(0xFF101318), 1.9f * sx, Offset(bx + 22.8f * sx, 56.5f * sy))

        if (mode == 2) {
            val sPulse = 0.8f + (sin(phase * 3f) * 0.5f + 0.5f) * 0.35f
            listOf(56f, 106f, 156f).forEach { cy ->
                drawCircle(primary.copy(alpha = 0.28f), 11f * sPulse * sx, Offset(140f * sx, cy * sy))
                drawCircle(primary, 11f * sPulse * sx, Offset(140f * sx, cy * sy), style = Stroke(2.2f))
            }
        }

        val fx = 174f * sx
        drawRoundRect(Color(0xFFDDE2E9), Offset(fx, by), Size(68f * sx, 148f * sy), CornerRadius(14f, 14f))
        drawRoundRect(Color(0xFF9AA4B0), Offset(fx, by), Size(68f * sx, 148f * sy), CornerRadius(14f, 14f), style = Stroke(3f))
        drawCircle(Color(0xFF8F9AA6), 2.3f * sx, Offset(fx + 34f * sx, (by / sy + 10f) * sy))
    }
}

@Composable
fun HarmoniaRoot(
    player: ExoPlayer,
    dsp: HarmoniaStereoDsp,
    prefs: HarmoniaPrefs,
    themeMode: Int,
    onThemeChange: (Int) -> Unit,
    seedHue: Float,
    onSeedChange: (Float) -> Unit
) {
    val context = LocalContext.current
    var lang by remember { mutableStateOf(prefs.lang) }
    var showOnboarding by remember { mutableStateOf(!prefs.onboardingDone) }
    var onbStep by remember { mutableIntStateOf(0) }
    var showcaseIdx by remember { mutableIntStateOf(0) }

    var tab by remember { mutableIntStateOf(0) }
    var settingsSub by remember { mutableIntStateOf(0) }
    var aboutTab by remember { mutableIntStateOf(0) }

    var tracks by remember { mutableStateOf<List<AudioTrack>>(emptyList()) }
    var currentTrack by remember { mutableStateOf<AudioTrack?>(null) }
    var albumArt by remember { mutableStateOf<Bitmap?>(null) }
    var isPlaying by remember { mutableStateOf(false) }
    var shuffleOn by remember { mutableStateOf(false) }
    var repeatOn by remember { mutableStateOf(false) }
    var vizMode by remember { mutableIntStateOf(prefs.vizMode) }
    var seekStyle by remember { mutableIntStateOf(prefs.seekStyle) }
    var reactiveGrad by remember { mutableStateOf(prefs.reactiveGrad) }
    var blurDp by remember { mutableFloatStateOf(prefs.blurDp) }
    var positionMs by remember { mutableLongStateOf(0L) }
    var durationMs by remember { mutableLongStateOf(1L) }
    var favIds by remember { mutableStateOf(prefs.favIds) }
    var showFavOnly by remember { mutableStateOf(false) }

    var activePreset by remember { mutableStateOf(DevicePresets.ALL.find { it.id == prefs.presetId } ?: DevicePresets.S21U_WARM_BASS) }
    var customBands by remember { mutableStateOf(prefs.eqBands) }
    var customPreamp by remember { mutableFloatStateOf(prefs.preampDb) }
    var bypassAll by remember { mutableStateOf(prefs.bypassAll) }
    var hpfOn by remember { mutableStateOf(prefs.hpfOn) }
    var crystalOn by remember { mutableStateOf(prefs.crystalOn) }
    var autoSpkOn by remember { mutableStateOf(prefs.autoSpkOn) }
    var topSpk by remember { mutableFloatStateOf(prefs.topSpk) }
    var botSpk by remember { mutableFloatStateOf(prefs.botSpk) }
    var sampleRate by remember { mutableStateOf(prefs.sampleRate) }
    var ramBuffer by remember { mutableStateOf(prefs.ramBuffer) }
    var selectedEngine by remember { mutableStateOf(prefs.engineName) }
    var hapticLevel by remember { mutableIntStateOf(prefs.hapticLevel) }
    var immersionOn by remember { mutableStateOf(prefs.immersionOn) }
    var s21AnimMode by remember { mutableIntStateOf(0) }
    var showHpSheet by remember { mutableStateOf(false) }
    var hpOverEar by remember { mutableStateOf(false) }
    var liquidWaveTick by remember { mutableIntStateOf(0) }
    var liquidWaveOrigin by remember { mutableStateOf(Offset.Zero) }

    fun pulse(strong: Boolean = false) = s21Haptic(context, hapticLevel, strong)

    val permName = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) Manifest.permission.READ_MEDIA_AUDIO else Manifest.permission.READ_EXTERNAL_STORAGE
    val permLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok -> if (ok) tracks = scanLocalMusic(context) }

    LaunchedEffect(Unit) {
        if (ContextCompat.checkSelfPermission(context, permName) == PackageManager.PERMISSION_GRANTED) tracks = scanLocalMusic(context)
        else permLauncher.launch(permName)
    }

    LaunchedEffect(currentTrack?.id) {
        albumArt = currentTrack?.let { tr -> withContext(Dispatchers.IO) { loadAlbumArt(context, tr.uri) } }
    }

    fun applyDsp() {
        val gains = customBands.mapIndexed { i, g ->
            when {
                i == 0 && hpfOn -> (g - 1.5f).coerceAtLeast(-12f)
                i == 5 && crystalOn -> (g + 1.5f).coerceAtMost(12f)
                else -> g
            }
        }.toFloatArray()
        dsp.apply(player.audioSessionId, gains, customPreamp, topSpk, botSpk, bypassAll)
    }

    DisposableEffect(player) {
        val l = object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) { isPlaying = playing }
            override fun onAudioSessionIdChanged(audioSessionId: Int) { applyDsp() }
            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) { durationMs = player.duration.coerceAtLeast(1L) }
        }
        player.addListener(l)
        onDispose { player.removeListener(l) }
    }
    LaunchedEffect(customBands, customPreamp, topSpk, botSpk, bypassAll, hpfOn, crystalOn) { applyDsp() }
    LaunchedEffect(isPlaying, immersionOn) {
        var lastBeat = 0L
        while (isPlaying) {
            positionMs = player.currentPosition
            durationMs = player.duration.coerceAtLeast(1L)
            if (immersionOn && System.currentTimeMillis() - lastBeat > 480L) {
                lastBeat = System.currentTimeMillis()
                s21Haptic(context, 1, false)
            }
            delay(80L)
        }
    }

    fun playTrack(t: AudioTrack) {
        currentTrack = t
        player.setMediaItem(MediaItem.fromUri(t.uri))
        player.prepare()
        player.play()
        pulse()
    }
    fun playNext() {
        if (tracks.isEmpty()) return
        val idx = tracks.indexOf(currentTrack)
        playTrack(if (shuffleOn && tracks.size > 1) tracks.random() else tracks[(idx + 1).mod(tracks.size)])
    }
    fun playPrev() {
        if (tracks.isEmpty()) return
        val idx = tracks.indexOf(currentTrack)
        playTrack(tracks[(idx - 1).mod(tracks.size)])
    }

    val inf = rememberInfiniteTransition(label = "hInf")
    val phase by inf.animateFloat(0f, (2 * PI).toFloat(), infiniteRepeatable(tween(4200, easing = LinearEasing)), label = "ph")
    val gradShift by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(6400, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "gr")
    val liquidAnim = remember { Animatable(1f) }
    LaunchedEffect(liquidWaveTick) {
        if (liquidWaveTick > 0) { liquidAnim.snapTo(0f); liquidAnim.animateTo(1f, tween(700, easing = FastOutSlowInEasing)) }
    }

    fun t(ru: String, uk: String, en: String) = when (lang) { "uk" -> uk; "en" -> en; else -> ru }

    val primary = MaterialTheme.colorScheme.primary
    val onBg = MaterialTheme.colorScheme.onBackground
    val surfaceVar = MaterialTheme.colorScheme.surfaceVariant
    val creditText = t("От Avxiid (by Helium & Gemini)", "Від Avxiid (by Helium & Gemini)", "From Avxiid (by Helium & Gemini)")
    val overlayActive = showOnboarding || showHpSheet
    val shellBlur = if (overlayActive && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) blurDp.dp else 0.dp
    val pairedRight = if (activePreset.id == "s21u" || activePreset.id == "flat") "Speakers" else activePreset.name.substringBefore(" (")

    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Scaffold(
            modifier = Modifier.fillMaxSize().blur(shellBlur),
            containerColor = Color.Transparent,
            bottomBar = {
                Surface(
                    shape = RoundedCornerShape(30.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                    tonalElevation = 6.dp,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp).fillMaxWidth()
                ) {
                    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                        listOf(
                            Triple(0, Icons.Rounded.MusicNote, t("Плеер", "Плеєр", "Player")),
                            Triple(1, Icons.Rounded.QueueMusic, t("Треки", "Треки", "Tracks")),
                            Triple(2, Icons.Rounded.Tune, t("Опции", "Опції", "Options")),
                            Triple(3, Icons.Rounded.Info, t("Инфо", "Інфо", "Info"))
                        ).forEach { (i, ic, lbl) ->
                            val active = tab == i
                            val bg by animateColorAsState(if (active) MaterialTheme.colorScheme.primaryContainer else Color.Transparent, label = "nb")
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.clip(RoundedCornerShape(18.dp)).clickable { tab = i; pulse() }.padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Box(Modifier.width(52.dp).height(30.dp).clip(CircleShape).background(bg), contentAlignment = Alignment.Center) {
                                    Icon(ic, null, tint = if (active) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text(lbl, fontSize = 11.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Medium, color = if (active) onBg else MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        ) { pad ->
            Box(
                Modifier.fillMaxSize().padding(pad).pointerInput(tab) {
                    var dx = 0f
                    detectHorizontalDragGestures(
                        onDragStart = { dx = 0f },
                        onHorizontalDrag = { _, d -> dx += d },
                        onDragEnd = {
                            if (dx < -130f && tab < 3) { tab++; pulse() }
                            else if (dx > 130f && tab > 0) { tab--; pulse() }
                        }
                    )
                }
            ) {
                Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
                    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(36.dp).clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.primaryContainer), contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.MusicNote, null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
                            }
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text("Harmonia for S21U", fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = onBg)
                                Text("${friendlyDeviceName()} × $pairedRight", fontSize = 10.5.sp, color = primary)
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            IconButton(onClick = { showOnboarding = true; onbStep = 0; pulse() }, modifier = Modifier.size(38.dp).clip(CircleShape).background(surfaceVar)) {
                                Icon(Icons.Rounded.Language, null, tint = onBg, modifier = Modifier.size(18.dp))
                            }
                            IconButton(onClick = { onThemeChange(if (themeMode == 2) 0 else 2); pulse() }, modifier = Modifier.size(38.dp).clip(CircleShape).background(surfaceVar)) {
                                Icon(if (themeMode == 2) Icons.Rounded.DarkMode else Icons.Rounded.LightMode, null, tint = onBg, modifier = Modifier.size(18.dp))
                            }
                        }
                    }

                    AnimatedContent(
                        targetState = tab,
                        transitionSpec = { fadeIn(tween(240)) togetherWith fadeOut(tween(180)) },
                        label = "tabAnim",
                        modifier = Modifier.weight(1f)
                    ) { activeTab ->
                        when (activeTab) {
                            0 -> {
                                val tr = currentTrack
                                Column(
                                    Modifier.fillMaxSize().pointerInput(Unit) {
                                        var dy = 0f
                                        detectVerticalDragGestures(
                                            onDragStart = { dy = 0f },
                                            onVerticalDrag = { _, d -> dy += d },
                                            onDragEnd = { if (dy > 110f) { tab = 1; pulse() } }
                                        )
                                    }
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = surfaceVar,
                                        modifier = Modifier.fillMaxWidth().clickable {
                                            hpOverEar = activePreset.id == "edifier"
                                            showHpSheet = true
                                            pulse(true)
                                        }
                                    ) {
                                        Row(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                            Text("${friendlyDeviceName()} × $pairedRight", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = onBg)
                                            Text(tr?.qualityLabel ?: "LDAC · $sampleRate", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = if (tr?.isLossless == true) Color(0xFF10B981) else primary)
                                        }
                                    }
                                    Spacer(Modifier.height(10.dp))

                                    Box(Modifier.fillMaxWidth().height(250.dp).clip(RoundedCornerShape(34.dp))) {
                                        if (albumArt != null) {
                                            Image(albumArt!!.asImageBitmap(), null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                                            Box(Modifier.fillMaxSize().background(Color.Black.copy(0.28f)))
                                        } else {
                                            Canvas(Modifier.fillMaxSize()) {
                                                val shift = if (reactiveGrad && isPlaying) gradShift else 0.3f
                                                val c1 = Color.hsl((seedHue + shift * 55f) % 360f, 0.80f, 0.54f)
                                                val c2 = Color.hsl((seedHue - 35f - shift * 30f + 360f) % 360f, 0.72f, 0.30f)
                                                drawRect(Brush.linearGradient(listOf(c1, c2), Offset(size.width * shift, 0f), Offset(size.width * (1f - shift), size.height)))
                                            }
                                        }
                                        Canvas(Modifier.fillMaxSize()) {
                                            when (vizMode) {
                                                0 -> {
                                                    val n = 26; val gap = 6f; val tw = size.width * 0.78f; val sx = (size.width - tw) / 2f; val bw = (tw - gap * (n - 1)) / n
                                                    for (i in 0 until n) {
                                                        val raw = if (isPlaying) abs(sin(phase * 2f + i * 0.48f)) else 0.14f
                                                        val bh = 16f + raw * size.height * 0.46f
                                                        drawRoundRect(Color.White.copy(0.35f + raw * 0.55f), Offset(sx + i * (bw + gap), size.height / 2f - bh / 2f), Size(bw, bh), CornerRadius(999f, 999f))
                                                    }
                                                }
                                                1 -> {
                                                    val p = Path()
                                                    for (i in 0..48) {
                                                        val x = (i / 48f) * size.width * 0.86f + size.width * 0.07f
                                                        val y = size.height / 2f + sin(i * 0.32f + phase * 2f) * (if (isPlaying) size.height * 0.18f else 10f)
                                                        if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
                                                    }
                                                    drawPath(p, Color.White.copy(0.9f), style = Stroke(7f, cap = StrokeCap.Round))
                                                }
                                                2 -> {
                                                    val base = size.minDimension * 0.18f; val pulseR = if (isPlaying) abs(sin(phase * 1.5f)) * 40f else 6f
                                                    repeat(3) { r -> drawCircle(Color.White.copy(0.55f - r * 0.15f), base + r * 34f + pulseR, style = Stroke(5.5f - r)) }
                                                }
                                            }
                                        }
                                        Surface(shape = CircleShape, color = Color.Black.copy(0.45f), modifier = Modifier.align(Alignment.BottomCenter).padding(12.dp)) {
                                            Row(Modifier.padding(4.dp), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                                listOf(t("Спектр","Спектр","Bars"), t("Волна","Хвиля","Wave"), t("Аура","Аура","Aura"), t("Выкл","Вимк","Off")).forEachIndexed { i, l ->
                                                    val sel = vizMode == i
                                                    Box(Modifier.clip(CircleShape).background(if (sel) primary else Color.Transparent).clickable { vizMode = i; prefs.vizMode = i; pulse() }.padding(horizontal = 10.dp, vertical = 5.dp)) {
                                                        Text(l, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (sel) MaterialTheme.colorScheme.onPrimary else Color.White)
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    Spacer(Modifier.height(14.dp))
                                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                        Column(Modifier.weight(1f)) {
                                            Text(tr?.title ?: t("Выбери трек", "Обери трек", "Pick a track"), fontSize = 21.sp, fontWeight = FontWeight.ExtraBold, color = onBg, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Text(tr?.artist ?: "MP3 · FLAC · WAV · AAC · OGG", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                                        }
                                        if (tr != null) {
                                            val fav = tr.id in favIds
                                            IconButton(
                                                onClick = {
                                                    val next = if (fav) favIds - tr.id else favIds + tr.id
                                                    favIds = next; prefs.favIds = next
                                                    liquidWaveOrigin = Offset(820f, 1280f); liquidWaveTick++; pulse(true)
                                                },
                                                modifier = Modifier.clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer)
                                            ) {
                                                Icon(if (fav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder, null, tint = if (fav) Color(0xFFFF4D80) else MaterialTheme.colorScheme.onPrimaryContainer)
                                            }
                                        }
                                    }

                                    Spacer(Modifier.height(8.dp))
                                    val prog = (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
                                    val trackSeed = ((tr?.id ?: 7L) % 97L).toFloat()
                                    Canvas(
                                        Modifier.fillMaxWidth().height(42.dp).pointerInput(durationMs) {
                                            detectTapGestures { o ->
                                                val r = (o.x / size.width).coerceIn(0f, 1f)
                                                player.seekTo((r * durationMs).toLong()); positionMs = (r * durationMs).toLong(); pulse()
                                            }
                                        }.pointerInput(durationMs) {
                                            detectHorizontalDragGestures { ch, _ ->
                                                val r = (ch.position.x / size.width).coerceIn(0f, 1f)
                                                player.seekTo((r * durationMs).toLong()); positionMs = (r * durationMs).toLong()
                                            }
                                        }
                                    ) {
                                        val midY = size.height / 2f
                                        when (seekStyle) {
                                            0 -> {
                                                val bars = 120; val step = 14f; val cx = size.width / 2f; val offset = prog * (bars - 1) * step
                                                for (i in 0 until bars) {
                                                    val x = cx + (i * step - offset)
                                                    if (x < -12f || x > size.width + 12f) continue
                                                    val amp = 0.20f + 0.76f * abs(sin(i * 0.37f + trackSeed * 0.5f) * sin(i * 0.14f + trackSeed))
                                                    val bh = amp * (size.height - 10f)
                                                    drawRoundRect((if (x <= cx) primary else surfaceVar).copy(alpha = (1f - abs(x - cx) / (size.width * 0.55f)).coerceIn(0.2f, 1f)), Offset(x - 3f, midY - bh / 2f), Size(6f, bh), CornerRadius(999f, 999f))
                                                }
                                                drawRoundRect(onBg, Offset(cx - 2f, 4f), Size(4f, size.height - 8f), CornerRadius(999f, 999f))
                                            }
                                            1 -> {
                                                val kx = 14f + (size.width - 28f) * prog
                                                drawLine(surfaceVar, Offset(kx, midY), Offset(size.width - 14f, midY), 10f, StrokeCap.Round)
                                                val wp = Path(); var x = 14f; var first = true
                                                while (x <= kx) { val y = midY + sin(x * 0.08f - phase * 2.5f) * (if (isPlaying) 10f else 0f); if (first) { wp.moveTo(x, y); first = false } else wp.lineTo(x, y); x += 4f }
                                                drawPath(wp, primary, style = Stroke(10f, cap = StrokeCap.Round))
                                                drawRoundRect(primary, Offset(kx - 5f, midY - 22f), Size(10f, 44f), CornerRadius(999f, 999f))
                                            }
                                            else -> {
                                                val lh = if (seekStyle == 2) 18f else 7f
                                                drawRoundRect(surfaceVar, Offset(8f, midY - lh / 2f), Size(size.width - 16f, lh), CornerRadius(999f, 999f))
                                                drawRoundRect(primary, Offset(8f, midY - lh / 2f), Size((size.width - 16f) * prog, lh), CornerRadius(999f, 999f))
                                            }
                                        }
                                    }
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(fmtTime(positionMs), fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(fmtTime(durationMs), fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }

                                    Spacer(Modifier.height(10.dp))
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(onClick = { shuffleOn = !shuffleOn; pulse() }, modifier = Modifier.size(46.dp).clip(CircleShape).background(if (shuffleOn) MaterialTheme.colorScheme.primaryContainer else surfaceVar)) { Icon(Icons.Rounded.Shuffle, null, tint = onBg) }
                                        Surface(shape = CircleShape, color = surfaceVar) {
                                            Row(Modifier.padding(5.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                IconButton(onClick = { playPrev() }) { Icon(Icons.Rounded.SkipPrevious, null, tint = onBg, modifier = Modifier.size(30.dp)) }
                                                Box(Modifier.size(width = 72.dp, height = 58.dp).clip(RoundedCornerShape(if (isPlaying) 32.dp else 22.dp)).background(primary).clickable {
                                                    if (currentTrack == null && tracks.isNotEmpty()) playTrack(tracks.first())
                                                    else if (player.isPlaying) player.pause() else player.play()
                                                    pulse(true)
                                                }, contentAlignment = Alignment.Center) {
                                                    Icon(if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(34.dp))
                                                }
                                                IconButton(onClick = { playNext() }) { Icon(Icons.Rounded.SkipNext, null, tint = onBg, modifier = Modifier.size(30.dp)) }
                                            }
                                        }
                                        IconButton(onClick = { repeatOn = !repeatOn; player.repeatMode = if (repeatOn) Player.REPEAT_MODE_ONE else Player.REPEAT_MODE_OFF; pulse() }, modifier = Modifier.size(46.dp).clip(CircleShape).background(if (repeatOn) MaterialTheme.colorScheme.primaryContainer else surfaceVar)) { Icon(Icons.Rounded.Repeat, null, tint = onBg) }
                                    }

                                    Spacer(Modifier.height(12.dp))
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        listOf("ENGINE" to selectedEngine.substringBefore(" "), "EQ" to (if (bypassAll) "Bypass" else activePreset.name.substringBefore(" ")), "DEVICE" to friendlyDeviceName().substringAfter(" ")).forEach { (k, v) ->
                                            Surface(shape = RoundedCornerShape(18.dp), color = surfaceVar, modifier = Modifier.weight(1f).clickable { tab = 2; pulse() }) {
                                                Column(Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                                    Text(k, fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
                                                    Text(v, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = onBg, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            1 -> {
                                Column(Modifier.fillMaxSize()) {
                                    Row(Modifier.fillMaxWidth().padding(bottom = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                        FilterChip(selected = !showFavOnly, onClick = { showFavOnly = false; pulse() }, label = { Text("${t("Все","Усі","All")} (${tracks.size})") })
                                        FilterChip(selected = showFavOnly, onClick = { showFavOnly = true; pulse() }, label = { Text("♥ ${favIds.size}") })
                                        Spacer(Modifier.weight(1f))
                                        TextButton(onClick = { tracks = scanLocalMusic(context); pulse() }) { Text(t("Автопоиск","Автопошук","Scan")) }
                                    }
                                    val list = if (showFavOnly) tracks.filter { it.id in favIds } else tracks
                                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        items(list, key = { it.id }) { trk ->
                                            Surface(shape = RoundedCornerShape(20.dp), color = if (trk.id == currentTrack?.id) MaterialTheme.colorScheme.primaryContainer else surfaceVar, modifier = Modifier.fillMaxWidth().clickable { playTrack(trk); tab = 0 }) {
                                                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                                    Column(Modifier.weight(1f)) {
                                                        Text(trk.title + if (trk.id in favIds) " ♥" else "", fontWeight = FontWeight.Bold, color = onBg, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                        Text(trk.artist, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                                                    }
                                                    Text(trk.qualityLabel, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (trk.isLossless) Color(0xFF10B981) else primary)
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            2 -> {
                                val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
                                val mem = ActivityManager.MemoryInfo().also { am.getMemoryInfo(it) }
                                val ramGb = (mem.totalMem / (1024L * 1024L * 1024L)).coerceAtLeast(1)

                                AnimatedContent(settingsSub, transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(150)) }, label = "subAnim") { sub ->
                                    if (sub == 0) {
                                        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                                            Surface(shape = RoundedCornerShape(22.dp), color = surfaceVar, modifier = Modifier.fillMaxWidth()) {
                                                Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                                                    Column(Modifier.weight(1f)) { Text(t("Чистый тракт (Bypass)","Чистий тракт (Bypass)","Pure Bypass"), fontWeight = FontWeight.Bold, color = onBg); Text(t("Отключает EQ и DSP","Вимикає EQ і DSP","Disables EQ & DSP"), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                                                    Switch(checked = bypassAll, onCheckedChange = { bypassAll = it; prefs.bypassAll = it; pulse(true) })
                                                }
                                            }
                                            val hubItems = listOf(
                                                Triple(1, Icons.Rounded.Smartphone, "Galaxy S21 Ultra" to t("Модель, стерео, вибро","Модель, стерео, вібро","Model, stereo & haptics")),
                                                Triple(2, Icons.Rounded.Equalizer, t("Параметрический EQ","Параметричний EQ","Parametric EQ") to t("6 полос с живым графиком","6 смуг з живим графіком","6 bands + live curve")),
                                                Triple(3, Icons.Rounded.Memory, t("Аудиовыходы (BETA)","Аудіовиходи (BETA)","Audio Outputs (BETA)") to selectedEngine),
                                                Triple(4, Icons.Rounded.AutoAwesome, t("Кристаллизатор и стерео","Кристалізатор і стерео","Crystalizer & Stereo") to "HPF 80Hz · Balance L/R"),
                                                Triple(5, Icons.Rounded.GraphicEq, t("Адаптивный звук (BETA)","Адаптивний звук (BETA)","Adaptive Sound (BETA)") to "$sampleRate · RAM $ramBuffer"),
                                                Triple(6, Icons.Rounded.Vibration, t("Тактильный отклик (BETA)","Тактильний відгук (BETA)","Haptics (BETA)") to t("Вибромотор S21 Ultra","Вібромотор S21 Ultra","S21 Ultra linear motor")),
                                                Triple(7, Icons.Rounded.Verified, t("Режим совместимости","Режим сумісності","Compatibility") to "${friendlyDeviceName()} · SDK ${Build.VERSION.SDK_INT}"),
                                                Triple(8, Icons.Rounded.Headphones, t("Устройства (BETA)","Пристрої (BETA)","Devices (BETA)") to "S21U · Redmi Buds 5 Pro · Edifier"),
                                                Triple(9, Icons.Rounded.Palette, t("Оформление и блюр","Оформлення і блюр","Appearance & Blur") to t("Темы, палитры, перемотка","Теми, палітри, перемотка","Themes, blur, seekbar"))
                                            )
                                            hubItems.forEach { (id, icon, pair) ->
                                                Surface(shape = RoundedCornerShape(22.dp), color = surfaceVar, modifier = Modifier.fillMaxWidth().clickable { settingsSub = id; pulse() }) {
                                                    Row(Modifier.padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                                                        Box(Modifier.size(42.dp).clip(RoundedCornerShape(14.dp)).background(MaterialTheme.colorScheme.primaryContainer), contentAlignment = Alignment.Center) {
                                                            Icon(icon, null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
                                                        }
                                                        Spacer(Modifier.width(12.dp))
                                                        Column(Modifier.weight(1f)) {
                                                            Text(pair.first, fontWeight = FontWeight.Bold, color = onBg)
                                                            Text(pair.second, fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                        }
                                                        Icon(Icons.Rounded.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                                    }
                                                }
                                            }
                                            Spacer(Modifier.height(14.dp))
                                        }
                                    } else {
                                        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                IconButton(onClick = { settingsSub = 0; pulse() }) { Icon(Icons.Rounded.ArrowBack, null, tint = onBg) }
                                                Text(t("Назад к опциям","Назад до опцій","Back"), fontWeight = FontWeight.Bold, fontSize = 16.sp, color = onBg)
                                            }
                                            when (sub) {
                                                1 -> {
                                                    Surface(shape = RoundedCornerShape(26.dp), color = surfaceVar, modifier = Modifier.fillMaxWidth()) {
                                                        Column(Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                                            S21UltraVector(s21AnimMode, primary, phase, Modifier.fillMaxWidth().height(190.dp))
                                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                                listOf(t("Стерео","Стерео","Stereo"), t("Вибро","Вібро","Haptics"), t("Драйвер","Драйвер","Driver")).forEachIndexed { i, l ->
                                                                    FilterChip(selected = s21AnimMode == i, onClick = { s21AnimMode = i; pulse(true) }, label = { Text(l) })
                                                                }
                                                            }
                                                        }
                                                    }
                                                    Button(onClick = {
                                                        activePreset = DevicePresets.S21U_WARM_BASS; prefs.presetId = activePreset.id
                                                        customBands = activePreset.bandGains.toList(); prefs.eqBands = customBands
                                                        customPreamp = activePreset.preampDb; prefs.preampDb = customPreamp
                                                        hpfOn = true; prefs.hpfOn = true; bypassAll = false; prefs.bypassAll = false
                                                        topSpk = 1.22f; botSpk = 0.94f; prefs.topSpk = topSpk; prefs.botSpk = botSpk
                                                        pulse(true)
                                                    }, modifier = Modifier.fillMaxWidth()) { Text("Apply S21 Ultra Warm Bass (No Root)") }
                                                }
                                                2 -> {
                                                    val freqs = listOf("85Hz", "135Hz", "280Hz", "2.1k", "4.8k", "10.5k")
                                                    Canvas(Modifier.fillMaxWidth().height(120.dp).clip(RoundedCornerShape(18.dp)).background(Color(0xFF0A0A10))) {
                                                        val mid = size.height / 2f
                                                        drawLine(Color.White.copy(0.16f), Offset(0f, mid), Offset(size.width, mid), 2f)
                                                        val p = Path()
                                                        customBands.forEachIndexed { i, db ->
                                                            val x = (i + 0.5f) / 6f * size.width; val y = mid - (db / 12f) * (size.height * 0.42f)
                                                            if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
                                                        }
                                                        drawPath(p, if (bypassAll) Color.Gray else primary, style = Stroke(5f, cap = StrokeCap.Round))
                                                        customBands.forEachIndexed { i, db ->
                                                            val x = (i + 0.5f) / 6f * size.width; val y = mid - (db / 12f) * (size.height * 0.42f)
                                                            drawCircle(if (bypassAll) Color.Gray else primary, 8f, Offset(x, y))
                                                        }
                                                    }
                                                    customBands.forEachIndexed { i, g ->
                                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                                            Text(freqs[i], fontSize = 11.sp, color = onBg, modifier = Modifier.width(44.dp))
                                                            Slider(g, { v -> val nl = customBands.toMutableList().also { it[i] = v }; customBands = nl; prefs.eqBands = nl }, valueRange = -10f..10f, modifier = Modifier.weight(1f))
                                                            Text("%+.1f".format(g), fontSize = 11.sp, color = primary, modifier = Modifier.width(40.dp))
                                                        }
                                                    }
                                                    Text("Preamp: %+.1f dB".format(customPreamp), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = onBg)
                                                    Slider(customPreamp, { customPreamp = it; prefs.preampDb = it }, valueRange = -8f..6f)
                                                }
                                                3 -> {
                                                    listOf("Harmonia DSP" to "32-bit Float · No Root DynamicsProcessing", "AAudio Direct" to "BETA · Low-latency C++ API", "OpenSL ES" to "BETA · Legacy C++ Audio", "AudioTrack (Java)" to "BETA · Max compatibility", "USB Direct DAC" to "BETA · Bit-Perfect UAC 2.0").forEach { (n, d) ->
                                                        Surface(shape = RoundedCornerShape(18.dp), color = if (selectedEngine == n) MaterialTheme.colorScheme.primaryContainer else surfaceVar, modifier = Modifier.fillMaxWidth().clickable { selectedEngine = n; prefs.engineName = n; pulse() }) {
                                                            Column(Modifier.padding(14.dp)) { Text(n, fontWeight = FontWeight.Bold, color = onBg); Text(d, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                                                        }
                                                    }
                                                }
                                                4 -> {
                                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Text("Sub-bass Shield (80 Hz HPF)", color = onBg); Switch(hpfOn, { hpfOn = it; prefs.hpfOn = it; pulse() }) }
                                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Text(t("Кристаллизатор ВЧ","Кристалізатор ВЧ","HF Crystalizer"), color = onBg); Switch(crystalOn, { crystalOn = it; prefs.crystalOn = it; pulse() }) }
                                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Text(t("Авто-баланс динамиков","Авто-баланс динаміків","Auto speaker balance"), color = onBg); Switch(autoSpkOn, { autoSpkOn = it; prefs.autoSpkOn = it; if (it) { topSpk = 1.22f; botSpk = 0.94f; prefs.topSpk = topSpk; prefs.botSpk = botSpk }; pulse() }) }
                                                    Text("${t("Верхний / левый","Верхній / лівий","Top / Left")}: ${(topSpk * 100).toInt()}%", fontSize = 12.sp, color = onBg)
                                                    Slider(topSpk, { topSpk = it; prefs.topSpk = it }, valueRange = 0.4f..1.5f)
                                                    Text("${t("Нижний / правый","Нижній / правий","Bottom / Right")}: ${(botSpk * 100).toInt()}%", fontSize = 12.sp, color = onBg)
                                                    Slider(botSpk, { botSpk = it; prefs.botSpk = it }, valueRange = 0.4f..1.5f)
                                                }
                                                5 -> {
                                                    Text(t("Частота дискретизации","Частота дискретизації","Sample rate"), fontWeight = FontWeight.Bold, color = onBg)
                                                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                        listOf("44.1 kHz","48 kHz","96 kHz","192 kHz","384 kHz").forEach { sr -> FilterChip(sampleRate == sr, { sampleRate = sr; prefs.sampleRate = sr; pulse() }, { Text(sr) }) }
                                                    }
                                                    Text(t("Буфер ОЗУ (RAM)","Буфер ОЗП (RAM)","RAM Buffer"), fontWeight = FontWeight.Bold, color = onBg)
                                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                        listOf("64 MB","128 MB","256 MB","512 MB").forEach { rb -> FilterChip(ramBuffer == rb, { ramBuffer = rb; prefs.ramBuffer = rb; pulse() }, { Text(rb) }) }
                                                    }
                                                }
                                                6 -> {
                                                    Text(t("Сила отклика (S21 Ultra)","Сила відгуку (S21 Ultra)","Haptic strength"), fontWeight = FontWeight.Bold, color = onBg)
                                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                        listOf(0 to t("Выкл","Вимк","Off"), 1 to t("Мягк.","М’яка","Soft"), 2 to t("Баланс","Баланс","Bal."), 3 to t("Средн.","Середн.","Med.")).forEach { (lv, lb) ->
                                                            FilterChip(hapticLevel == lv, { hapticLevel = lv; prefs.hapticLevel = lv; s21Haptic(context, lv, false) }, { Text(lb) })
                                                        }
                                                    }
                                                    Button(onClick = { s21Haptic(context, if (hapticLevel == 0) 2 else hapticLevel, true) }) { Text(t("Проверить вибро","Перевірити вібро","Test vibration")) }
                                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                                        Column(Modifier.weight(1f)) { Text("Deep Immersion (BETA)", fontWeight = FontWeight.Bold, color = onBg); Text(t("Стерео × вибро в такт музыке","Стерео × вібро в такт музиці","Stereo × bass haptics"), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                                                        Switch(immersionOn, { immersionOn = it; prefs.immersionOn = it; pulse(true) })
                                                    }
                                                }
                                                7 -> {
                                                    Surface(shape = RoundedCornerShape(20.dp), color = surfaceVar, modifier = Modifier.fillMaxWidth()) {
                                                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                            Text("${friendlyDeviceName()} (Флагман)", fontWeight = FontWeight.Bold, color = onBg)
                                                            Text("Android ${Build.VERSION.RELEASE} (SDK ${Build.VERSION.SDK_INT})", fontSize = 12.sp, color = onBg)
                                                            Text("RAM: ~${ramGb} GB · CPU: ${Runtime.getRuntime().availableProcessors()} cores", fontSize = 12.sp, color = onBg)
                                                            Text("DSP: Dual-Channel DynamicsProcessing", fontSize = 12.sp, color = primary)
                                                        }
                                                    }
                                                }
                                                8 -> {
                                                    DevicePresets.ALL.forEach { preset ->
                                                        Surface(shape = RoundedCornerShape(20.dp), color = if (preset.id == activePreset.id) MaterialTheme.colorScheme.primaryContainer else surfaceVar, modifier = Modifier.fillMaxWidth().clickable {
                                                            activePreset = preset; prefs.presetId = preset.id
                                                            customBands = preset.bandGains.toList(); prefs.eqBands = customBands
                                                            customPreamp = preset.preampDb; prefs.preampDb = customPreamp
                                                            bypassAll = false; prefs.bypassAll = false; pulse(true)
                                                            if (preset.id == "redmi") { hpOverEar = false; showHpSheet = true }
                                                            if (preset.id == "edifier") { hpOverEar = true; showHpSheet = true }
                                                        }) { Column(Modifier.padding(14.dp)) { Text(preset.name, fontWeight = FontWeight.Bold, color = onBg); Text(preset.meta, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant) } }
                                                    }
                                                }
                                                9 -> {
                                                    Text(t("Тема поверхности","Тема поверхні","Surface theme"), fontWeight = FontWeight.Bold, color = onBg)
                                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                        listOf("OLED","Tonal","Light","Sepia").forEachIndexed { i, nm -> FilterChip(themeMode == i, { onThemeChange(i); pulse() }, { Text(nm) }) }
                                                    }
                                                    Text(t("Цвет акцента","Колір акценту","Accent color"), fontWeight = FontWeight.Bold, color = onBg)
                                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                        listOf(265f, 205f, 156f, 36f, 338f, 14f, 184f).forEach { hue ->
                                                            Box(Modifier.size(32.dp).clip(CircleShape).background(Color.hsl(hue, 0.8f, 0.7f)).clickable { onSeedChange(hue); pulse() })
                                                        }
                                                    }
                                                    Text("${t("Сила блюра (Android 12+)","Сила блюру","Blur intensity")}: ${blurDp.toInt()} dp", fontSize = 12.sp, color = onBg)
                                                    Slider(blurDp, { blurDp = it; prefs.blurDp = it }, valueRange = 0f..24f)
                                                    Text(t("Стиль перемотки","Стиль перемотки","Seekbar style"), fontWeight = FontWeight.Bold, color = onBg)
                                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                        listOf("Waveform","Wavy","Pill","Thin").forEachIndexed { i, nm -> FilterChip(seekStyle == i, { seekStyle = i; prefs.seekStyle = i; pulse() }, { Text(nm) }) }
                                                    }
                                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                                        Text(t("Градиент в такт музыке","Градієнт у такт музиці","Reactive gradient"), color = onBg)
                                                        Switch(reactiveGrad, { reactiveGrad = it; prefs.reactiveGrad = it; pulse() })
                                                    }
                                                }
                                            }
                                            Spacer(Modifier.height(14.dp))
                                        }
                                    }
                                }
                            }

                            3 -> {
                                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        FilterChip(aboutTab == 0, { aboutTab = 0; pulse() }, { Text(t("О плеере","Про плеєр","About")) })
                                        FilterChip(aboutTab == 1, { aboutTab = 1; pulse() }, { Text(t("Изменения","Зміни","Changelog")) })
                                    }
                                    if (aboutTab == 0) {
                                        Surface(shape = RoundedCornerShape(28.dp), color = surfaceVar, modifier = Modifier.fillMaxWidth()) {
                                            Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                                S21UltraVector(0, primary, phase, Modifier.width(210.dp).height(155.dp))
                                                Text("Harmonia for S21U", fontSize = 23.sp, fontWeight = FontWeight.ExtraBold, color = onBg)
                                                Spacer(Modifier.height(6.dp))
                                                Text(creditText, fontWeight = FontWeight.Bold, color = primary)
                                                Text(t("Полностью бесплатный · Prototype v5.0","Повністю безкоштовний · Prototype v5.0","Completely free · Prototype v5.0"), fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                Spacer(Modifier.height(12.dp))
                                                Button(onClick = { pulse(); context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://instagram.com/avxiid"))) }) { Text("Instagram @avxiid") }
                                            }
                                        }
                                    } else {
                                        listOf(
                                            "v5.0.0" to "Исправлен белый шрифт на OLED, сохранение всех настроек, реальные обложки, аппаратный блюр + ползунок, иконки в настройках, анимированные превью и 2-канальный баланс DynamicsProcessing.",
                                            "v4.0.0" to "Полный перенос в нативный Kotlin + фикс вибрации USAGE_TOUCH.",
                                            "v3.3.0" to "Бейджи качества, адаптивный звук, буфер ОЗУ, Galaxy S21 Ultra.",
                                            "v1.0.0" to "Первый прототип Material You."
                                        ).forEach { (v, txt) ->
                                            Surface(shape = RoundedCornerShape(20.dp), color = surfaceVar, modifier = Modifier.fillMaxWidth()) {
                                                Column(Modifier.padding(14.dp)) { Text(v, fontWeight = FontWeight.ExtraBold, color = primary); Text(txt, fontSize = 12.sp, color = onBg) }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (liquidAnim.value < 0.99f) {
            Canvas(Modifier.fillMaxSize()) {
                val r = liquidAnim.value * size.maxDimension * 1.15f
                drawCircle(primary.copy((1f - liquidAnim.value) * 0.65f), r, liquidWaveOrigin, style = Stroke(24f * (1f - liquidAnim.value) + 4f))
            }
        }

        if (showHpSheet) {
            Box(Modifier.fillMaxSize().background(Color.Black.copy(0.45f)).clickable { showHpSheet = false }, contentAlignment = Alignment.BottomCenter) {
                Surface(shape = RoundedCornerShape(32.dp), color = MaterialTheme.colorScheme.surface, modifier = Modifier.padding(14.dp).fillMaxWidth().clickable(enabled = false) {}) {
                    Column(Modifier.padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Bluetooth · LDAC", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = primary)
                        Text(if (hpOverEar) "Edifier W820NB Plus" else "Redmi Buds 5 Pro", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = onBg)
                        Spacer(Modifier.height(10.dp))
                        Icon(if (hpOverEar) Icons.Rounded.Headphones else Icons.Rounded.Earbuds, null, modifier = Modifier.size(64.dp), tint = primary)
                        Spacer(Modifier.height(8.dp))
                        Text(if (hpOverEar) "Battery · 84% (DEMO)" else "L 92% · R 90% (DEMO)", fontSize = 12.sp, color = onBg)
                        Spacer(Modifier.height(14.dp))
                        Button(onClick = { showHpSheet = false; pulse() }, modifier = Modifier.fillMaxWidth()) { Text("OK") }
                    }
                }
            }
        }

        if (showOnboarding) {
            Box(Modifier.fillMaxSize().background(Color.Black.copy(0.55f)), contentAlignment = Alignment.Center) {
                Surface(shape = RoundedCornerShape(32.dp), color = MaterialTheme.colorScheme.surface, modifier = Modifier.padding(20.dp).fillMaxWidth()) {
                    Column(Modifier.padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        when (onbStep) {
                            0 -> {
                                Text("Harmonia for S21U", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = onBg)
                                Text("Оберіть мову / Выберите язык / Language", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
                                Spacer(Modifier.height(14.dp))
                                listOf("uk" to "🇺🇦 Українська", "ru" to "⚪🔵⚪ Русский", "en" to "🇬🇧 English").forEach { (code, lbl) ->
                                    Surface(shape = RoundedCornerShape(18.dp), color = if (lang == code) MaterialTheme.colorScheme.primaryContainer else surfaceVar, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable { lang = code; prefs.lang = code; pulse() }) {
                                        Text(lbl, Modifier.padding(14.dp), fontWeight = FontWeight.Bold, color = onBg)
                                    }
                                }
                                Spacer(Modifier.height(12.dp))
                                Button(onClick = { onbStep = 1; pulse() }, modifier = Modifier.fillMaxWidth()) { Text(t("Далее","Далі","Next")) }
                            }
                            1 -> {
                                Text(t("Выберите тему","Оберіть тему","Pick theme"), fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = onBg)
                                Spacer(Modifier.height(12.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    listOf("OLED","Tonal","Light","Sepia").forEachIndexed { i, nm -> FilterChip(themeMode == i, { onThemeChange(i); pulse() }, { Text(nm) }) }
                                }
                                Spacer(Modifier.height(10.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf(265f, 205f, 156f, 36f, 338f).forEach { hue -> Box(Modifier.size(30.dp).clip(CircleShape).background(Color.hsl(hue, 0.8f, 0.7f)).clickable { onSeedChange(hue); pulse() }) }
                                }
                                Spacer(Modifier.height(14.dp))
                                Button(onClick = { onbStep = 2; showcaseIdx = 0; pulse() }, modifier = Modifier.fillMaxWidth()) { Text(t("Далее","Далі","Next")) }
                            }
                            2 -> {
                                // Animated Mini-Preview Canvas inside Onboarding!
                                Canvas(Modifier.fillMaxWidth().height(110.dp).clip(RoundedCornerShape(20.dp)).background(Color(0xFF0A0A12))) {
                                    when (showcaseIdx) {
                                        0 -> repeat(3) { r -> drawCircle(primary.copy(0.55f - r * 0.14f), 26f + r * 24f + abs(sin(phase * 1.5f)) * 18f, style = Stroke(4f)) }
                                        1 -> {
                                            val p = Path()
                                            for (i in 0..32) {
                                                val x = (i / 32f) * size.width
                                                val y = size.height / 2f + sin(i * 0.4f + phase * 2f) * 26f
                                                if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
                                            }
                                            drawPath(p, primary, style = Stroke(6f, cap = StrokeCap.Round))
                                        }
                                        else -> {
                                            val bars = 18; val bw = (size.width - 60f) / bars
                                            for (i in 0 until bars) {
                                                val bh = 16f + abs(sin(phase * 2.5f + i * 0.4f)) * 62f
                                                drawRoundRect(primary, Offset(30f + i * bw, size.height / 2f - bh / 2f), Size(bw * 0.6f, bh), CornerRadius(999f, 999f))
                                            }
                                        }
                                    }
                                }
                                Spacer(Modifier.height(12.dp))
                                val slides = listOf(
                                    t("Полностью бесплатный плеер","Повністю безкоштовний плеєр","Completely free player") to "$creditText · Material 3 Expressive · 120 Hz",
                                    "Parametric EQ · DynamicsProcessing" to t("6 полос, стерео-баланс и Warm Bass для S21 Ultra без root","6 смуг, стерео-баланс і Warm Bass для S21 Ultra","6 bands, balance & no-root S21 Ultra Warm Bass"),
                                    "Waveform & Album Art" to t("Уникальная дорожка, обложки и живой градиент","Унікальна доріжка, обкладинки і градієнт","Unique waveform, album art & reactive gradients")
                                )
                                Text(slides[showcaseIdx].first, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = onBg, textAlign = TextAlign.Center)
                                Spacer(Modifier.height(6.dp))
                                Text(slides[showcaseIdx].second, fontSize = 12.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
                                Spacer(Modifier.height(16.dp))
                                Button(onClick = {
                                    pulse()
                                    if (showcaseIdx < slides.lastIndex) showcaseIdx++
                                    else { prefs.onboardingDone = true; showOnboarding = false }
                                }, modifier = Modifier.fillMaxWidth()) {
                                    Text(if (showcaseIdx < slides.lastIndex) t("Далее","Далі","Next") else t("Запустить","Запустити","Launch"))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
