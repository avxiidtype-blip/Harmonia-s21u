package com.avxiid.harmonia

import android.Manifest
import android.app.ActivityManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaExtractor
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
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.nio.ByteBuffer
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.ln
import kotlin.math.sin

private val HarmoniaTypography = Typography(
    displaySmall = TextStyle(fontSize = 30.sp, fontWeight = FontWeight.Black, letterSpacing = (-0.5).sp),
    headlineSmall = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.3).sp),
    titleLarge = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.ExtraBold),
    titleMedium = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.ExtraBold),
    bodyLarge = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.Bold),
    bodyMedium = TextStyle(fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold),
    labelLarge = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.ExtraBold),
    labelMedium = TextStyle(fontSize = 11.5.sp, fontWeight = FontWeight.Bold),
    labelSmall = TextStyle(fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
)

class HarmoniaPrefs(context: Context) {
    private val sp = context.getSharedPreferences("harmonia_prefs_v6", Context.MODE_PRIVATE)
    var onboardingDone: Boolean get() = sp.getBoolean("onb_done", false); set(v) = sp.edit().putBoolean("onb_done", v).apply()
    var lang: String get() = sp.getString("lang", "ru") ?: "ru"; set(v) = sp.edit().putString("lang", v).apply()
    var themeMode: Int get() = sp.getInt("theme", 0); set(v) = sp.edit().putInt("theme", v).apply()
    var seedHue: Float get() = sp.getFloat("hue", 265f); set(v) = sp.edit().putFloat("hue", v).apply()
    var blurDp: Float get() = sp.getFloat("blur", 14f); set(v) = sp.edit().putFloat("blur", v).apply()
    var seekStyle: Int get() = sp.getInt("seek", 0); set(v) = sp.edit().putInt("seek", v).apply()
    var playerStyle: Int get() = sp.getInt("pstyle", 0); set(v) = sp.edit().putInt("pstyle", v).apply()
    var btnStyle: Int get() = sp.getInt("bstyle", 0); set(v) = sp.edit().putInt("bstyle", v).apply()
    var animStyle: Int get() = sp.getInt("astyle", 0); set(v) = sp.edit().putInt("astyle", v).apply()
    var vizMode: Int get() = sp.getInt("viz", 0); set(v) = sp.edit().putInt("viz", v).apply()
    var reactiveGrad: Boolean get() = sp.getBoolean("rgrad", true); set(v) = sp.edit().putBoolean("rgrad", v).apply()
    var hapticLevel: Int get() = sp.getInt("hap", 1); set(v) = sp.edit().putInt("hap", v).apply()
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

class HarmoniaStereoDsp {
    private var dp: DynamicsProcessing? = null
    private val freqs = floatArrayOf(85f, 135f, 280f, 2100f, 4800f, 10500f)

    fun apply(sessionId: Int, gains: FloatArray, preampDb: Float, leftScale: Float, rightScale: Float, bypass: Boolean) {
        if (sessionId == 0) return
        try {
            release()
            val cfg = DynamicsProcessing.Config.Builder(
                DynamicsProcessing.VARIANT_FAVOR_FREQUENCY_RESOLUTION,
                2, true, freqs.size, false, 0, false, 0, true
            ).build()
            val proc = DynamicsProcessing(0, sessionId, cfg)
            val leftDb = if (bypass) 0f else (20f * ln(leftScale.coerceIn(0.3f, 1.8f)) / ln(10f))
            val rightDb = if (bypass) 0f else (20f * ln(rightScale.coerceIn(0.3f, 1.8f)) / ln(10f))
            val basePre = if (bypass) 0f else preampDb
            proc.setInputGainbyChannel(0, basePre + leftDb)
            proc.setInputGainbyChannel(1, basePre + rightDb)
            val eq = DynamicsProcessing.Eq(true, true, freqs.size)
            freqs.forEachIndexed { idx, f -> eq.setBand(idx, DynamicsProcessing.EqBand(true, f, if (bypass) 0f else gains.getOrElse(idx) { 0f })) }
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
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = HarmoniaPrefs(this)

        setContent {
            var themeMode by remember { mutableIntStateOf(prefs.themeMode) }
            var seedHue by remember { mutableFloatStateOf(prefs.seedHue) }

            val scheme = remember(themeMode, seedHue) {
                when (themeMode) {
                    0 -> darkColorScheme(
                        background = Color.Black, onBackground = Color(0xFFF5F3F7),
                        surface = Color(0xFF0E0E14), onSurface = Color(0xFFF5F3F7),
                        surfaceVariant = Color(0xFF1A1A23), onSurfaceVariant = Color(0xFFB3ACC2),
                        primary = Color.hsl(seedHue, 0.80f, 0.78f), onPrimary = Color.hsl(seedHue, 0.55f, 0.14f),
                        primaryContainer = Color.hsl(seedHue, 0.44f, 0.24f), onPrimaryContainer = Color.hsl(seedHue, 0.85f, 0.92f)
                    )
                    1 -> darkColorScheme(
                        background = Color.hsl(seedHue, 0.18f, 0.08f), onBackground = Color(0xFFF5F3F7),
                        surface = Color.hsl(seedHue, 0.18f, 0.13f), onSurface = Color(0xFFF5F3F7),
                        surfaceVariant = Color.hsl(seedHue, 0.16f, 0.20f), onSurfaceVariant = Color(0xFFB8B0C8),
                        primary = Color.hsl(seedHue, 0.78f, 0.78f), onPrimary = Color.hsl(seedHue, 0.52f, 0.14f),
                        primaryContainer = Color.hsl(seedHue, 0.42f, 0.26f), onPrimaryContainer = Color.hsl(seedHue, 0.85f, 0.92f)
                    )
                    3 -> lightColorScheme(
                        background = Color(0xFFF4EFE6), onBackground = Color(0xFF272017),
                        surface = Color(0xFFFBF8F3), onSurface = Color(0xFF272017),
                        surfaceVariant = Color(0xFFE7DEC9), onSurfaceVariant = Color(0xFF625646),
                        primary = Color.hsl(seedHue, 0.55f, 0.36f), onPrimary = Color.White,
                        primaryContainer = Color.hsl(seedHue, 0.44f, 0.85f), onPrimaryContainer = Color.hsl(seedHue, 0.52f, 0.16f)
                    )
                    else -> lightColorScheme(
                        background = Color(0xFFF8F5FB), onBackground = Color(0xFF1B1822),
                        surface = Color.White, onSurface = Color(0xFF1B1822),
                        surfaceVariant = Color(0xFFECE6F4), onSurfaceVariant = Color(0xFF564F62),
                        primary = Color.hsl(seedHue, 0.64f, 0.42f), onPrimary = Color.White,
                        primaryContainer = Color.hsl(seedHue, 0.70f, 0.90f), onPrimaryContainer = Color.hsl(seedHue, 0.60f, 0.16f)
                    )
                }
            }

            MaterialTheme(colorScheme = scheme, typography = HarmoniaTypography) {
                HarmoniaRoot(
                    prefs = prefs,
                    themeMode = themeMode,
                    onThemeChange = { themeMode = it; prefs.themeMode = it },
                    seedHue = seedHue,
                    onSeedChange = { seedHue = it; prefs.seedHue = it }
                )
            }
        }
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
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && !strong && level == 1 -> VibrationEffect.createPredefined(VibrationEffect.EFFECT_TICK)
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && !strong && level == 2 -> VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK)
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && strong -> VibrationEffect.createPredefined(VibrationEffect.EFFECT_HEAVY_CLICK)
            else -> VibrationEffect.createOneShot(if (strong) 34L else 18L, when (level) { 1 -> 150; 2 -> 210; else -> 255 })
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            vibrator.vibrate(effect, VibrationAttributes.createForUsage(VibrationAttributes.USAGE_TOUCH))
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(effect)
        }
    } catch (_: Throwable) { }
}

private fun loadAlbumArt(context: Context, uri: Uri): Bitmap? = try {
    val mmr = MediaMetadataRetriever()
    mmr.setDataSource(context, uri)
    val pic = mmr.embeddedPicture
    mmr.release()
    if (pic != null) BitmapFactory.decodeByteArray(pic, 0, pic.size) else null
} catch (_: Throwable) { null }

private fun extractTrackPeaks(context: Context, uri: Uri, bins: Int = 110): FloatArray {
    return try {
        val ex = MediaExtractor()
        ex.setDataSource(context, uri, null)
        var trackIdx = -1
        for (i in 0 until ex.trackCount) {
            val mime = ex.getTrackFormat(i).getString("mime") ?: ""
            if (mime.startsWith("audio/")) { trackIdx = i; break }
        }
        if (trackIdx < 0) { ex.release(); return FloatArray(bins) { 0.45f } }
        ex.selectTrack(trackIdx)
        val buf = ByteBuffer.allocate(16384)
        val rawSizes = ArrayList<Float>(512)
        var count = 0
        while (count < 2400) {
            val sz = ex.readSampleData(buf, 0)
            if (sz < 0) break
            rawSizes.add(sz.toFloat())
            ex.advance()
            count++
        }
        ex.release()
        if (rawSizes.isEmpty()) return FloatArray(bins) { 0.45f }
        val step = (rawSizes.size.toFloat() / bins).coerceAtLeast(1f)
        val out = FloatArray(bins)
        var maxV = 0.01f
        for (b in 0 until bins) {
            val s = (b * step).toInt()
            val e = ((b + 1) * step).toInt().coerceAtMost(rawSizes.size)
            var sum = 0f
            for (k in s until e) sum += rawSizes[k]
            val avg = if (e > s) sum / (e - s) else 0f
            out[b] = avg
            if (avg > maxV) maxV = avg
        }
        FloatArray(bins) { (0.18f + 0.82f * (out[it] / maxV)).coerceIn(0.16f, 1f) }
    } catch (_: Throwable) {
        FloatArray(bins) { i -> (0.28f + 0.65f * abs(sin(i * 0.31f))).coerceIn(0.2f, 1f) }
    }
}

private fun fmtTime(ms: Long): String {
    val s = (ms / 1000L).coerceAtLeast(0L)
    return "%d:%02d".format(s / 60L, s % 60L)
}

@Composable
private fun Modifier.bounceClick(onClick: () -> Unit): Modifier {
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.91f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "btnBounce"
    )
    return this.graphicsLayer { scaleX = scale; scaleY = scale }.clickable(interactionSource = src, indication = null, onClick = onClick)
}

@Composable
private fun S21UltraVector(mode: Int, primary: Color, phase: Float, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val sx = size.width / 280f; val sy = size.height / 210f
        val vx = if (mode == 1) sin(phase * 12f) * 3.2f else 0f
        if (mode == 0) {
            val drift = (sin(phase * 2.5f) * 0.5f + 0.5f) * 8f
            val alpha = 1f - (drift / 10f).coerceIn(0f, 0.85f)
            val topP = Path().apply { moveTo(188f * sx, (22f - drift) * sy); quadraticBezierTo(208f * sx, (12f - drift) * sy, 228f * sx, (22f - drift) * sy) }
            val botP = Path().apply { moveTo(188f * sx, (186f + drift) * sy); quadraticBezierTo(208f * sx, (196f + drift) * sy, 228f * sx, (186f + drift) * sy) }
            drawPath(topP, primary.copy(alpha), style = Stroke(3.5f, cap = StrokeCap.Round))
            drawPath(botP, primary.copy(alpha), style = Stroke(3.5f, cap = StrokeCap.Round))
        }
        if (mode == 1) {
            val grow = (sin(phase * 3f) * 0.5f + 0.5f) * 14f
            drawRoundRect(primary.copy((0.75f - grow / 22f).coerceIn(0f, 1f)), Offset((38f - grow) * sx, (32f - grow) * sy), Size((68f + grow * 2f) * sx, (148f + grow * 2f) * sy), CornerRadius(24f, 24f), style = Stroke(3f))
        }
        val bx = (38f + vx) * sx; val by = 32f * sy
        drawRoundRect(Color(0xFF7D8895), Offset(bx, by), Size(68f * sx, 148f * sy), CornerRadius(14f, 14f))
        drawRoundRect(Color(0xFF56606B), Offset(bx, by), Size(31f * sx, 50f * sy), CornerRadius(10f, 10f))
        listOf(41.8f, 56.5f, 71.2f).forEachIndexed { idx, cy ->
            drawCircle(Color(0xFF23272E), 5.1f * sx, Offset(bx + 9.5f * sx, cy * sy))
            if (idx == 2) drawRoundRect(Color(0xFF0C0F14), Offset(bx + 7.2f * sx, (cy - 3f) * sy), Size(4.6f * sx, 6f * sy), CornerRadius(2f, 2f))
            else drawCircle(Color(0xFF101318), 2.9f * sx, Offset(bx + 9.5f * sx, cy * sy))
        }
        drawCircle(Color(0xFF23272E), 3.4f * sx, Offset(bx + 22.8f * sx, 41.8f * sy))
        drawCircle(Color(0xFF0C0F14), 1.0f * sx, Offset(bx + 22.8f * sx, 40.3f * sy))
        drawCircle(Color(0xFF0C0F14), 1.0f * sx, Offset(bx + 22.8f * sx, 43.3f * sy))
        drawCircle(Color(0xFFECEAE0), 1.85f * sx, Offset(bx + 22.8f * sx, 49.2f * sy))
        drawCircle(Color(0xFF23272E), 3.4f * sx, Offset(bx + 22.8f * sx, 56.5f * sy))
        drawCircle(Color(0xFF101318), 1.9f * sx, Offset(bx + 22.8f * sx, 56.5f * sy))
        if (mode == 2) {
            val sp = 0.8f + (sin(phase * 3f) * 0.5f + 0.5f) * 0.35f
            listOf(56f, 106f, 156f).forEach { cy ->
                drawCircle(primary.copy(0.28f), 11f * sp * sx, Offset(140f * sx, cy * sy))
                drawCircle(primary, 11f * sp * sx, Offset(140f * sx, cy * sy), style = Stroke(2.2f))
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
    prefs: HarmoniaPrefs,
    themeMode: Int,
    onThemeChange: (Int) -> Unit,
    seedHue: Float,
    onSeedChange: (Float) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val dsp = remember { HarmoniaStereoDsp() }

    var controller by remember { mutableStateOf<MediaController?>(null) }
    DisposableEffect(Unit) {
        val token = SessionToken(context, ComponentName(context, PlaybackService::class.java))
        val future = MediaController.Builder(context, token).buildAsync()
        future.addListener({ try { controller = future.get() } catch (_: Throwable) { } }, ContextCompat.getMainExecutor(context))
        onDispose { dsp.release(); controller?.release(); MediaController.releaseFuture(future) }
    }

    var lang by remember { mutableStateOf(prefs.lang) }
    var showOnboarding by remember { mutableStateOf(!prefs.onboardingDone) }
    var onbStep by remember { mutableIntStateOf(0) }
    var showcaseIdx by remember { mutableIntStateOf(0) }

    var tab by remember { mutableIntStateOf(0) }
    var settingsSub by remember { mutableIntStateOf(0) }
    var aboutTab by remember { mutableIntStateOf(0) }
    val playerExpand = remember { Animatable(0f) }

    var tracks by remember { mutableStateOf<List<AudioTrack>>(emptyList()) }
    var currentTrack by remember { mutableStateOf<AudioTrack?>(null) }
    var albumArt by remember { mutableStateOf<Bitmap?>(null) }
    var trackPeaks by remember { mutableStateOf(FloatArray(110) { 0.45f }) }
    var isPlaying by remember { mutableStateOf(false) }
    var shuffleOn by remember { mutableStateOf(false) }
    var repeatOn by remember { mutableStateOf(false) }
    var vizMode by remember { mutableIntStateOf(prefs.vizMode) }
    var seekStyle by remember { mutableIntStateOf(prefs.seekStyle) }
    var playerStyle by remember { mutableIntStateOf(prefs.playerStyle) }
    var btnStyle by remember { mutableIntStateOf(prefs.btnStyle) }
    var animStyle by remember { mutableIntStateOf(prefs.animStyle) }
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
    var liquidTick by remember { mutableIntStateOf(0) }

    fun pulse(strong: Boolean = false) = s21Haptic(context, hapticLevel, strong)
    fun expandPlayer(open: Boolean) {
        val spec = when (animStyle) {
            1 -> tween<Float>(380, easing = FastOutSlowInEasing)
            2 -> tween<Float>(180, easing = FastOutSlowInEasing)
            3 -> snap()
            else -> spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMediumLow)
        }
        scope.launch { playerExpand.animateTo(if (open) 1f else 0f, spec) }
    }

    BackHandler(enabled = showHpSheet || showOnboarding || playerExpand.value > 0.1f || (tab == 1 && settingsSub != 0) || (tab == 2 && aboutTab != 0) || tab != 0) {
        when {
            showHpSheet -> showHpSheet = false
            showOnboarding -> { if (onbStep > 0) onbStep-- else { prefs.onboardingDone = true; showOnboarding = false } }
            playerExpand.value > 0.1f -> { expandPlayer(false); pulse() }
            tab == 1 && settingsSub != 0 -> { settingsSub = 0; pulse() }
            tab == 2 && aboutTab != 0 -> { aboutTab = 0; pulse() }
            tab != 0 -> { tab = 0; pulse() }
        }
    }

    val permList = buildList {
        add(if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) Manifest.permission.READ_MEDIA_AUDIO else Manifest.permission.READ_EXTERNAL_STORAGE)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) add(Manifest.permission.POST_NOTIFICATIONS)
    }.toTypedArray()
    val permLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { tracks = scanLocalMusic(context) }
    LaunchedEffect(Unit) {
        if (ContextCompat.checkSelfPermission(context, permList.first()) == PackageManager.PERMISSION_GRANTED) tracks = scanLocalMusic(context)
        else permLauncher.launch(permList)
    }

    LaunchedEffect(currentTrack?.id) {
        val tr = currentTrack
        albumArt = tr?.let { withContext(Dispatchers.IO) { loadAlbumArt(context, it.uri) } }
        if (tr != null) trackPeaks = withContext(Dispatchers.IO) { extractTrackPeaks(context, tr.uri, 110) }
    }

    fun applyDsp() {
        val gains = customBands.mapIndexed { i, g ->
            when { i == 0 && hpfOn -> (g - 1.5f).coerceAtLeast(-12f); i == 5 && crystalOn -> (g + 1.5f).coerceAtMost(12f); else -> g }
        }.toFloatArray()
        dsp.apply(0, gains, customPreamp, topSpk, botSpk, bypassAll)
    }

    DisposableEffect(controller) {
        val c = controller ?: return@DisposableEffect onDispose { }
        val l = object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) { isPlaying = playing }
            override fun onMediaItemTransition(item: MediaItem?, reason: Int) {
                durationMs = c.duration.coerceAtLeast(1L)
                item?.mediaId?.toLongOrNull()?.let { id -> tracks.find { it.id == id }?.let { currentTrack = it } }
            }
        }
        c.addListener(l); isPlaying = c.isPlaying; durationMs = c.duration.coerceAtLeast(1L)
        onDispose { c.removeListener(l) }
    }
    LaunchedEffect(customBands, customPreamp, topSpk, botSpk, bypassAll, hpfOn, crystalOn) { applyDsp() }
    LaunchedEffect(isPlaying, controller, immersionOn) {
        var lastBeat = 0L
        while (isPlaying) {
            controller?.let { positionMs = it.currentPosition; durationMs = it.duration.coerceAtLeast(1L) }
            if (immersionOn && System.currentTimeMillis() - lastBeat > 480L) { lastBeat = System.currentTimeMillis(); s21Haptic(context, 1, false) }
            delay(80L)
        }
    }

    fun playTrack(t: AudioTrack) {
        currentTrack = t
        val c = controller ?: return
        val item = MediaItem.Builder().setMediaId(t.id.toString()).setUri(t.uri)
            .setMediaMetadata(MediaMetadata.Builder().setTitle(t.title).setArtist(t.artist).build()).build()
        c.setMediaItem(item); c.prepare(); c.play(); pulse()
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
    LaunchedEffect(liquidTick) { if (liquidTick > 0) { liquidAnim.snapTo(0f); liquidAnim.animateTo(1f, tween(680, easing = FastOutSlowInEasing)) } }

    fun t(ru: String, uk: String, en: String) = when (lang) { "uk" -> uk; "en" -> en; else -> ru }

    val primary = MaterialTheme.colorScheme.primary
    val onBg = MaterialTheme.colorScheme.onBackground
    val surfaceVar = MaterialTheme.colorScheme.surfaceVariant
    val creditText = t("От Avxiid (by Helium & Gemini)", "Від Avxiid (by Helium & Gemini)", "From Avxiid (by Helium & Gemini)")
    val overlayActive = showOnboarding || showHpSheet
    val shellBlur = if (overlayActive && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) blurDp.dp else 0.dp
    val pairedRight = if (activePreset.id == "s21u" || activePreset.id == "flat") "Speakers" else activePreset.name.substringBefore(" (")
    val btnRadius = when (btnStyle) { 1 -> 999.dp; 2 -> 12.dp; else -> 20.dp }

    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Scaffold(
            modifier = Modifier.fillMaxSize().blur(shellBlur),
            containerColor = Color.Transparent,
            bottomBar = {
                Column(Modifier.fillMaxWidth().navigationBarsPadding()) {
                    val tr = currentTrack
                    val prog = (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        tonalElevation = 8.dp,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp).fillMaxWidth()
                            .pointerInput(Unit) {
                                var dy = 0f
                                detectVerticalDragGestures(onDragStart = { dy = 0f }, onVerticalDrag = { _, d -> dy += d }, onDragEnd = { if (dy < -40f) { expandPlayer(true); pulse() } })
                            }
                            .bounceClick { expandPlayer(true); pulse() }
                    ) {
                        Column {
                            Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.size(42.dp).clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.primaryContainer), contentAlignment = Alignment.Center) {
                                    if (albumArt != null) Image(albumArt!!.asImageBitmap(), null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                                    else Icon(Icons.Rounded.MusicNote, null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
                                }
                                Spacer(Modifier.width(10.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(tr?.title ?: t("Выбери трек", "Обери трек", "Pick a track"), maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodyLarge, color = onBg)
                                    Text(tr?.artist ?: "Harmonia for S21U", maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                IconButton(onClick = {
                                    val c = controller ?: return@IconButton
                                    if (tr == null && tracks.isNotEmpty()) playTrack(tracks.first())
                                    else if (c.isPlaying) c.pause() else c.play()
                                    pulse()
                                }) { Icon(if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, null, tint = primary) }
                                IconButton(onClick = { playNext() }) { Icon(Icons.Rounded.SkipNext, null, tint = onBg) }
                            }
                            Box(Modifier.fillMaxWidth().height(3.dp).background(Color.Black.copy(0.2f))) {
                                Box(Modifier.fillMaxWidth(prog).fillMaxHeight().background(primary))
                            }
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(30.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                        tonalElevation = 6.dp,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp).fillMaxWidth()
                    ) {
                        Row(Modifier.fillMaxWidth().padding(vertical = 7.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                            listOf(
                                Triple(0, Icons.Rounded.QueueMusic, t("Треки", "Треки", "Tracks")),
                                Triple(1, Icons.Rounded.Tune, t("Опции", "Опції", "Options")),
                                Triple(2, Icons.Rounded.Info, t("Инфо", "Інфо", "Info"))
                            ).forEach { (i, ic, lbl) ->
                                val active = tab == i
                                val bg by animateColorAsState(if (active) MaterialTheme.colorScheme.primaryContainer else Color.Transparent, label = "nb")
                                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.bounceClick { tab = i; pulse() }.padding(horizontal = 12.dp, vertical = 2.dp)) {
                                    Box(Modifier.width(56.dp).height(30.dp).clip(CircleShape).background(bg), contentAlignment = Alignment.Center) {
                                        Icon(ic, null, tint = if (active) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Text(lbl, style = MaterialTheme.typography.labelSmall, color = if (active) onBg else MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        ) { pad ->
            Column(Modifier.fillMaxSize().padding(pad).padding(horizontal = 16.dp)) {
                Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(36.dp).clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.primaryContainer), contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.GraphicEq, null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
                        }
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("Harmonia for S21U", style = MaterialTheme.typography.titleMedium, color = onBg)
                            Text("${friendlyDeviceName()} × $pairedRight", style = MaterialTheme.typography.labelSmall, color = primary)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(Modifier.size(38.dp).clip(RoundedCornerShape(btnRadius)).background(surfaceVar).bounceClick { showOnboarding = true; onbStep = 0; pulse() }, contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Language, null, tint = onBg, modifier = Modifier.size(18.dp))
                        }
                        Box(Modifier.size(38.dp).clip(RoundedCornerShape(btnRadius)).background(surfaceVar).bounceClick { onThemeChange(if (themeMode == 2) 0 else 2); pulse() }, contentAlignment = Alignment.Center) {
                            Icon(if (themeMode == 2) Icons.Rounded.DarkMode else Icons.Rounded.LightMode, null, tint = onBg, modifier = Modifier.size(18.dp))
                        }
                    }
                }

                AnimatedContent(
                    targetState = tab,
                    transitionSpec = { (slideInHorizontally { it / 6 } + fadeIn(tween(220))) togetherWith (slideOutHorizontally { -it / 6 } + fadeOut(tween(160))) },
                    label = "tabAnim",
                    modifier = Modifier.weight(1f)
                ) { activeTab ->
                    when (activeTab) {
                        0 -> Column(Modifier.fillMaxSize()) {
                            Row(Modifier.fillMaxWidth().padding(bottom = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                FilterChip(selected = !showFavOnly, onClick = { showFavOnly = false; pulse() }, label = { Text("${t("Все","Усі","All")} (${tracks.size})") })
                                FilterChip(selected = showFavOnly, onClick = { showFavOnly = true; pulse() }, label = { Text("♥ ${favIds.size}") })
                                Spacer(Modifier.weight(1f))
                                TextButton(onClick = { tracks = scanLocalMusic(context); pulse() }) { Text(t("Автопоиск","Автопошук","Scan")) }
                            }
                            val list = if (showFavOnly) tracks.filter { it.id in favIds } else tracks
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 10.dp)) {
                                items(list, key = { it.id }) { trk ->
                                    Surface(shape = RoundedCornerShape(20.dp), color = if (trk.id == currentTrack?.id) MaterialTheme.colorScheme.primaryContainer else surfaceVar, modifier = Modifier.fillMaxWidth().bounceClick { playTrack(trk) }) {
                                        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Column(Modifier.weight(1f)) {
                                                Text(trk.title + if (trk.id in favIds) " ♥" else "", style = MaterialTheme.typography.bodyLarge, color = onBg, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                Text(trk.artist, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                                            }
                                            Text(trk.qualityLabel, style = MaterialTheme.typography.labelSmall, color = if (trk.isLossless) Color(0xFF10B981) else primary)
                                        }
                                    }
                                }
                            }
                        }

                        1 -> {
                            val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
                            val mem = ActivityManager.MemoryInfo().also { am.getMemoryInfo(it) }
                            val ramGb = (mem.totalMem / (1024L * 1024L * 1024L)).coerceAtLeast(1)

                            AnimatedContent(settingsSub, transitionSpec = { (slideInHorizontally { it / 5 } + fadeIn(tween(200))) togetherWith (slideOutHorizontally { -it / 5 } + fadeOut(tween(150))) }, label = "subAnim") { sub ->
                                if (sub == 0) {
                                    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                                        Surface(shape = RoundedCornerShape(22.dp), color = surfaceVar, modifier = Modifier.fillMaxWidth()) {
                                            Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                                                Column(Modifier.weight(1f)) { Text(t("Чистый тракт (Bypass)","Чистий тракт (Bypass)","Pure Bypass"), style = MaterialTheme.typography.bodyLarge, color = onBg); Text(t("Отключает EQ и DSP","Вимикає EQ і DSP","Disables EQ & DSP"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                                                Switch(checked = bypassAll, onCheckedChange = { bypassAll = it; prefs.bypassAll = it; pulse(true) })
                                            }
                                        }
                                        listOf(
                                            Triple(1, Icons.Rounded.Smartphone, "Galaxy S21 Ultra" to t("Модель, стерео, вибро","Модель, стерео, вібро","Model, stereo & haptics")),
                                            Triple(2, Icons.Rounded.Equalizer, t("Параметрический EQ","Параметричний EQ","Parametric EQ") to t("6 полос с живым графиком","6 смуг з живим графіком","6 bands + live curve")),
                                            Triple(3, Icons.Rounded.Memory, t("Аудиовыходы (BETA)","Аудіовиходи (BETA)","Audio Outputs (BETA)") to selectedEngine),
                                            Triple(4, Icons.Rounded.AutoAwesome, t("Кристаллизатор и стерео","Кристалізатор і стерео","Crystalizer & Stereo") to "HPF 80Hz · Balance L/R"),
                                            Triple(5, Icons.Rounded.GraphicEq, t("Адаптивный звук (BETA)","Адаптивний звук (BETA)","Adaptive Sound (BETA)") to "$sampleRate · RAM $ramBuffer"),
                                            Triple(6, Icons.Rounded.Vibration, t("Тактильный отклик (BETA)","Тактильний відгук (BETA)","Haptics (BETA)") to t("Мягкий по умолчанию","М’який за замовчуванням","Soft by default")),
                                            Triple(7, Icons.Rounded.Verified, t("Режим совместимости","Режим сумісності","Compatibility") to "${friendlyDeviceName()} · SDK ${Build.VERSION.SDK_INT}"),
                                            Triple(8, Icons.Rounded.Headphones, t("Устройства (BETA)","Пристрої (BETA)","Devices (BETA)") to "S21U · Redmi Buds 5 Pro · Edifier"),
                                            Triple(9, Icons.Rounded.Palette, t("Оформление и анимации","Оформлення та анімації","Appearance & Motion") to t("Стили плеера, иконки, блюр","Стилі плеєра, іконки, блюр","Styles, icons, blur"))
                                        ).forEach { (id, icon, pair) ->
                                            Surface(shape = RoundedCornerShape(22.dp), color = surfaceVar, modifier = Modifier.fillMaxWidth().bounceClick { settingsSub = id; pulse() }) {
                                                Row(Modifier.padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                                                    Box(Modifier.size(42.dp).clip(RoundedCornerShape(14.dp)).background(MaterialTheme.colorScheme.primaryContainer), contentAlignment = Alignment.Center) { Icon(icon, null, tint = MaterialTheme.colorScheme.onPrimaryContainer) }
                                                    Spacer(Modifier.width(12.dp))
                                                    Column(Modifier.weight(1f)) { Text(pair.first, style = MaterialTheme.typography.bodyLarge, color = onBg); Text(pair.second, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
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
                                            Text(t("Назад к опциям","Назад до опцій","Back"), style = MaterialTheme.typography.titleMedium, color = onBg)
                                        }
                                        when (sub) {
                                            1 -> {
                                                Surface(shape = RoundedCornerShape(26.dp), color = surfaceVar, modifier = Modifier.fillMaxWidth()) {
                                                    Column(Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                                        S21UltraVector(s21AnimMode, primary, phase, Modifier.fillMaxWidth().height(190.dp))
                                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                            listOf(t("Стерео","Стерео","Stereo"), t("Вибро","Вібро","Haptics"), t("Драйвер","Драйвер","Driver")).forEachIndexed { i, l ->
                                                                FilterChip(s21AnimMode == i, { s21AnimMode = i; pulse(true) }, { Text(l) })
                                                            }
                                                        }
                                                    }
                                                }
                                                Button(onClick = {
                                                    activePreset = DevicePresets.S21U_WARM_BASS; prefs.presetId = activePreset.id
                                                    customBands = activePreset.bandGains.toList(); prefs.eqBands = customBands
                                                    customPreamp = activePreset.preampDb; prefs.preampDb = customPreamp
                                                    hpfOn = true; prefs.hpfOn = true; bypassAll = false; prefs.bypassAll = false; pulse(true)
                                                }, modifier = Modifier.fillMaxWidth()) { Text("Apply S21 Ultra Warm Bass (No Root)") }
                                            }
                                            2 -> {
                                                val freqs = listOf("85Hz", "135Hz", "280Hz", "2.1k", "4.8k", "10.5k")
                                                Canvas(Modifier.fillMaxWidth().height(120.dp).clip(RoundedCornerShape(18.dp)).background(Color(0xFF0A0A10))) {
                                                    val mid = size.height / 2f; drawLine(Color.White.copy(0.16f), Offset(0f, mid), Offset(size.width, mid), 2f)
                                                    val p = Path()
                                                    customBands.forEachIndexed { i, db -> val x = (i + 0.5f) / 6f * size.width; val y = mid - (db / 12f) * (size.height * 0.42f); if (i == 0) p.moveTo(x, y) else p.lineTo(x, y) }
                                                    drawPath(p, if (bypassAll) Color.Gray else primary, style = Stroke(5f, cap = StrokeCap.Round))
                                                    customBands.forEachIndexed { i, db -> drawCircle(if (bypassAll) Color.Gray else primary, 8f, Offset((i + 0.5f) / 6f * size.width, mid - (db / 12f) * (size.height * 0.42f))) }
                                                }
                                                customBands.forEachIndexed { i, g ->
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        Text(freqs[i], style = MaterialTheme.typography.labelMedium, color = onBg, modifier = Modifier.width(46.dp))
                                                        Slider(g, { v -> val nl = customBands.toMutableList().also { it[i] = v }; customBands = nl; prefs.eqBands = nl }, valueRange = -10f..10f, modifier = Modifier.weight(1f))
                                                        Text("%+.1f".format(g), style = MaterialTheme.typography.labelMedium, color = primary, modifier = Modifier.width(42.dp))
                                                    }
                                                }
                                                Text("Preamp: %+.1f dB".format(customPreamp), style = MaterialTheme.typography.bodyMedium, color = onBg)
                                                Slider(customPreamp, { customPreamp = it; prefs.preampDb = it }, valueRange = -8f..6f)
                                            }
                                            3 -> {
                                                listOf("Harmonia DSP" to "32-bit Float · DynamicsProcessing", "AAudio Direct" to "BETA · C++ NDK Oboe", "OpenSL ES" to "BETA · Legacy C++ Audio", "AudioTrack (Java)" to "BETA · Standard", "USB Direct DAC" to "BETA · Bit-Perfect UAC 2.0").forEach { (n, d) ->
                                                    Surface(shape = RoundedCornerShape(18.dp), color = if (selectedEngine == n) MaterialTheme.colorScheme.primaryContainer else surfaceVar, modifier = Modifier.fillMaxWidth().bounceClick { selectedEngine = n; prefs.engineName = n; pulse() }) {
                                                        Column(Modifier.padding(14.dp)) { Text(n, style = MaterialTheme.typography.bodyLarge, color = onBg); Text(d, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                                                    }
                                                }
                                            }
                                            4 -> {
                                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Text("Sub-bass Shield (80 Hz HPF)", color = onBg); Switch(hpfOn, { hpfOn = it; prefs.hpfOn = it; pulse() }) }
                                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Text(t("Кристаллизатор ВЧ","Кристалізатор ВЧ","HF Crystalizer"), color = onBg); Switch(crystalOn, { crystalOn = it; prefs.crystalOn = it; pulse() }) }
                                                Text("${t("Верхний / левый","Верхній / лівий","Top / Left")}: ${(topSpk * 100).toInt()}%", color = onBg)
                                                Slider(topSpk, { topSpk = it; prefs.topSpk = it }, valueRange = 0.4f..1.5f)
                                                Text("${t("Нижний / правый","Нижній / правий","Bottom / Right")}: ${(botSpk * 100).toInt()}%", color = onBg)
                                                Slider(botSpk, { botSpk = it; prefs.botSpk = it }, valueRange = 0.4f..1.5f)
                                            }
                                            5 -> {
                                                Text(t("Частота дискретизации","Частота дискретизації","Sample rate"), color = onBg, style = MaterialTheme.typography.bodyLarge)
                                                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) { listOf("44.1 kHz","48 kHz","96 kHz","192 kHz","384 kHz").forEach { sr -> FilterChip(sampleRate == sr, { sampleRate = sr; prefs.sampleRate = sr; pulse() }, { Text(sr) }) } }
                                                Text(t("Буфер ОЗУ","Буфер ОЗП","RAM Buffer"), color = onBg, style = MaterialTheme.typography.bodyLarge)
                                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) { listOf("64 MB","128 MB","256 MB","512 MB").forEach { rb -> FilterChip(ramBuffer == rb, { ramBuffer = rb; prefs.ramBuffer = rb; pulse() }, { Text(rb) }) } }
                                            }
                                            6 -> {
                                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) { listOf(0 to "Выкл", 1 to "Мягк.", 2 to "Баланс", 3 to "Средн.").forEach { (lv, lb) -> FilterChip(hapticLevel == lv, { hapticLevel = lv; prefs.hapticLevel = lv; s21Haptic(context, lv, false) }, { Text(lb) }) } }
                                                Button(onClick = { s21Haptic(context, if (hapticLevel == 0) 1 else hapticLevel, true) }) { Text(t("Проверить вибро","Перевірити вібро","Test vibration")) }
                                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Text("Deep Immersion (BETA)", color = onBg); Switch(immersionOn, { immersionOn = it; prefs.immersionOn = it; pulse(true) }) }
                                            }
                                            7 -> {
                                                Surface(shape = RoundedCornerShape(20.dp), color = surfaceVar, modifier = Modifier.fillMaxWidth()) {
                                                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                        Text("${friendlyDeviceName()} · Flagship", style = MaterialTheme.typography.bodyLarge, color = onBg)
                                                        Text("Android ${Build.VERSION.RELEASE} (SDK ${Build.VERSION.SDK_INT})", color = onBg)
                                                        Text("RAM: ~${ramGb} GB · CPU: ${Runtime.getRuntime().availableProcessors()} cores", color = onBg)
                                                        Text("Notification Shade: MediaSessionService Active", color = primary)
                                                    }
                                                }
                                            }
                                            8 -> {
                                                DevicePresets.ALL.forEach { preset ->
                                                    Surface(shape = RoundedCornerShape(20.dp), color = if (preset.id == activePreset.id) MaterialTheme.colorScheme.primaryContainer else surfaceVar, modifier = Modifier.fillMaxWidth().bounceClick {
                                                        activePreset = preset; prefs.presetId = preset.id; customBands = preset.bandGains.toList(); prefs.eqBands = customBands; customPreamp = preset.preampDb; prefs.preampDb = customPreamp; bypassAll = false; prefs.bypassAll = false; pulse(true)
                                                        if (preset.id == "redmi") { hpOverEar = false; showHpSheet = true }
                                                        if (preset.id == "edifier") { hpOverEar = true; showHpSheet = true }
                                                    }) { Column(Modifier.padding(14.dp)) { Text(preset.name, style = MaterialTheme.typography.bodyLarge, color = onBg); Text(preset.meta, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) } }
                                                }
                                            }
                                            9 -> {
                                                Text(t("Тема поверхности","Тема поверхні","Theme"), color = onBg, style = MaterialTheme.typography.bodyLarge)
                                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) { listOf("OLED","Tonal","Light","Sepia").forEachIndexed { i, nm -> FilterChip(themeMode == i, { onThemeChange(i); pulse() }, { Text(nm) }) } }
                                                Text(t("Цвет акцента","Колір акценту","Accent"), color = onBg, style = MaterialTheme.typography.bodyLarge)
                                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { listOf(265f, 205f, 156f, 36f, 338f, 14f, 184f).forEach { hue -> Box(Modifier.size(32.dp).clip(CircleShape).background(Color.hsl(hue, 0.8f, 0.7f)).bounceClick { onSeedChange(hue); pulse() }) } }
                                                Text(t("Стиль плеера","Стиль плеєра","Player layout"), color = onBg, style = MaterialTheme.typography.bodyLarge)
                                                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) { listOf("Classic","Full-Bleed","Vinyl","Compact").forEachIndexed { i, nm -> FilterChip(playerStyle == i, { playerStyle = i; prefs.playerStyle = i; pulse() }, { Text(nm) }) } }
                                                Text(t("Стиль кнопок","Стиль кнопок","Button style"), color = onBg, style = MaterialTheme.typography.bodyLarge)
                                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) { listOf("Expressive","Pill","Sharp").forEachIndexed { i, nm -> FilterChip(btnStyle == i, { btnStyle = i; prefs.btnStyle = i; pulse() }, { Text(nm) }) } }
                                                Text(t("Стиль перемотки","Стиль перемотки","Seekbar"), color = onBg, style = MaterialTheme.typography.bodyLarge)
                                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) { listOf("Waveform","Wavy","Pill","Thin").forEachIndexed { i, nm -> FilterChip(seekStyle == i, { seekStyle = i; prefs.seekStyle = i; pulse() }, { Text(nm) }) } }
                                                Text(t("Анимации","Анімації","Motion"), color = onBg, style = MaterialTheme.typography.bodyLarge)
                                                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) { listOf("Spring","Smooth","Crisp","Reduced").forEachIndexed { i, nm -> FilterChip(animStyle == i, { animStyle = i; prefs.animStyle = i; pulse() }, { Text(nm) }) } }
                                                Canvas(Modifier.fillMaxWidth().height(54.dp).clip(RoundedCornerShape(16.dp)).background(Color(0xFF0A0A12))) {
                                                    val x = size.width * (0.15f + 0.7f * (sin(phase * (if (animStyle == 2) 3.5f else 1.8f)) * 0.5f + 0.5f))
                                                    drawCircle(primary, 16f, Offset(x, size.height / 2f))
                                                }
                                                Text("${t("Блюр","Блюр","Blur")}: ${blurDp.toInt()} dp", color = onBg)
                                                Slider(blurDp, { blurDp = it; prefs.blurDp = it }, valueRange = 0f..24f)
                                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Text(t("Градиент в такт","Градієнт у такт","Reactive gradient"), color = onBg); Switch(reactiveGrad, { reactiveGrad = it; prefs.reactiveGrad = it; pulse() }) }
                                            }
                                        }
                                        Spacer(Modifier.height(14.dp))
                                    }
                                }
                            }
                        }

                        2 -> Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilterChip(aboutTab == 0, { aboutTab = 0; pulse() }, { Text(t("О плеере","Про плеєр","About")) })
                                FilterChip(aboutTab == 1, { aboutTab = 1; pulse() }, { Text(t("Изменения","Зміни","Changelog")) })
                            }
                            if (aboutTab == 0) {
                                Surface(shape = RoundedCornerShape(28.dp), color = surfaceVar, modifier = Modifier.fillMaxWidth()) {
                                    Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                        S21UltraVector(0, primary, phase, Modifier.width(210.dp).height(155.dp))
                                        Text("Harmonia for S21U", style = MaterialTheme.typography.headlineSmall, color = onBg)
                                        Text(creditText, style = MaterialTheme.typography.bodyMedium, color = primary)
                                        Text("v6.1 · MediaSessionService · Free", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Spacer(Modifier.height(12.dp))
                                        Button(onClick = { pulse(); context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://instagram.com/avxiid"))) }) { Text("Instagram @avxiid") }
                                    }
                                }
                            } else {
                                listOf(
                                    "v6.1.0" to "В полный плеер возвращены верхняя плашка Galaxy S21 Ultra × Speakers + бейдж качества, переключатель визуализатора (Спектр/Волна/Аура/Выкл), 3 быстрые карточки (ENGINE/EQ/DEVICE) и безопасные отступы от статус-бара.",
                                    "v6.0.0" to "Шторка уведомлений (MediaController), бесшовный мини-плеер ↔ полный плеер с пружиной, BackHandler, реальные пики Waveform (MediaExtractor), жирный шрифт и иконка приложения."
                                ).forEach { (v, txt) ->
                                    Surface(shape = RoundedCornerShape(20.dp), color = surfaceVar, modifier = Modifier.fillMaxWidth()) {
                                        Column(Modifier.padding(14.dp)) { Text(v, color = primary, style = MaterialTheme.typography.titleMedium); Text(txt, color = onBg, style = MaterialTheme.typography.bodyMedium) }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // ===== FULL-SCREEN EXPANDING PLAYER (RESTORED FULL LAYOUT!) =====
        if (playerExpand.value > 0.01f) {
            val ep = playerExpand.value
            val tr = currentTrack
            Box(
                Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        translationY = (1f - ep) * size.height
                        alpha = ep.coerceIn(0f, 1f)
                    }
                    .background(MaterialTheme.colorScheme.background)
                    .pointerInput(Unit) {
                        var dy = 0f
                        detectVerticalDragGestures(
                            onDragStart = { dy = 0f },
                            onVerticalDrag = { _, d ->
                                dy += d
                                val next = (1f - dy / (size.height * 0.7f)).coerceIn(0f, 1f)
                                scope.launch { playerExpand.snapTo(next) }
                            },
                            onDragEnd = {
                                if (playerExpand.value < 0.72f) { expandPlayer(false); pulse() }
                                else expandPlayer(true)
                            }
                        )
                    }
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 18.dp, vertical = 12.dp)
            ) {
                Column(Modifier.fillMaxSize()) {
                    // Drag Handle
                    Box(Modifier.width(44.dp).height(5.dp).clip(CircleShape).background(MaterialTheme.colorScheme.onSurfaceVariant.copy(0.45f)).align(Alignment.CenterHorizontally).clickable { expandPlayer(false); pulse() })
                    Spacer(Modifier.height(12.dp))

                    // Restored Paired Device + Quality Badge Bar
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = surfaceVar,
                        modifier = Modifier.fillMaxWidth().bounceClick {
                            hpOverEar = activePreset.id == "edifier"
                            showHpSheet = true
                            pulse(true)
                        }
                    ) {
                        Row(Modifier.padding(horizontal = 13.dp, vertical = 9.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("${friendlyDeviceName()} × $pairedRight", style = MaterialTheme.typography.labelMedium, color = onBg)
                            Text(tr?.qualityLabel ?: "LDAC · $sampleRate", style = MaterialTheme.typography.labelSmall, color = if (tr?.isLossless == true) Color(0xFF10B981) else primary)
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    // Album Art / Vinyl / Gradient Stage + RESTORED Visualizer Switcher Pill!
                    val artShape = if (playerStyle == 2) CircleShape else RoundedCornerShape(36.dp)
                    Box(Modifier.fillMaxWidth().height(if (playerStyle == 3) 180.dp else 270.dp).clip(artShape)) {
                        Box(Modifier.fillMaxSize().graphicsLayer {
                            if (playerStyle == 2 && isPlaying) rotationZ = (phase * 57.3f) % 360f
                        }) {
                            if (albumArt != null) {
                                Image(albumArt!!.asImageBitmap(), null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                                Box(Modifier.fillMaxSize().background(Color.Black.copy(0.26f)))
                            } else {
                                Canvas(Modifier.fillMaxSize()) {
                                    val shift = if (reactiveGrad && isPlaying) gradShift else 0.3f
                                    drawRect(Brush.linearGradient(listOf(Color.hsl((seedHue + shift * 55f) % 360f, 0.8f, 0.54f), Color.hsl((seedHue - 35f + 360f) % 360f, 0.72f, 0.28f))))
                                }
                            }
                            Canvas(Modifier.fillMaxSize()) {
                                when (vizMode) {
                                    0 -> {
                                        val n = 24; val gap = 6f; val tw = size.width * 0.76f; val sx = (size.width - tw) / 2f; val bw = (tw - gap * (n - 1)) / n
                                        for (i in 0 until n) {
                                            val raw = if (isPlaying) abs(sin(phase * 2f + i * 0.48f)) else 0.14f
                                            val bh = 16f + raw * size.height * 0.42f
                                            drawRoundRect(Color.White.copy(0.35f + raw * 0.55f), Offset(sx + i * (bw + gap), size.height / 2f - bh / 2f), Size(bw, bh), CornerRadius(999f, 999f))
                                        }
                                    }
                                    1 -> {
                                        val p = Path()
                                        for (i in 0..48) { val x = (i / 48f) * size.width; val y = size.height / 2f + sin(i * 0.3f + phase * 2f) * (if (isPlaying) size.height * 0.17f else 8f); if (i == 0) p.moveTo(x, y) else p.lineTo(x, y) }
                                        drawPath(p, Color.White.copy(0.9f), style = Stroke(7f, cap = StrokeCap.Round))
                                    }
                                    2 -> repeat(3) { r -> drawCircle(Color.White.copy(0.55f - r * 0.15f), size.minDimension * 0.16f + r * 34f + (if (isPlaying) abs(sin(phase * 1.5f)) * 34f else 4f), style = Stroke(5f)) }
                                }
                            }
                        }

                        // Restored Visualizer Pill Switcher
                        Surface(shape = CircleShape, color = Color.Black.copy(0.46f), modifier = Modifier.align(Alignment.BottomCenter).padding(12.dp)) {
                            Row(Modifier.padding(4.dp), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                listOf(t("Спектр","Спектр","Bars"), t("Волна","Хвиля","Wave"), t("Аура","Аура","Aura"), t("Выкл","Вимк","Off")).forEachIndexed { i, l ->
                                    val sel = vizMode == i
                                    Box(Modifier.clip(CircleShape).background(if (sel) primary else Color.Transparent).clickable { vizMode = i; prefs.vizMode = i; pulse() }.padding(horizontal = 11.dp, vertical = 5.dp)) {
                                        Text(l, style = MaterialTheme.typography.labelSmall, color = if (sel) MaterialTheme.colorScheme.onPrimary else Color.White)
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(tr?.title ?: t("Выбери трек", "Обери трек", "Pick a track"), style = MaterialTheme.typography.headlineSmall, color = onBg, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(tr?.artist ?: "Harmonia for S21U", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                        }
                        if (tr != null) {
                            val fav = tr.id in favIds
                            Box(Modifier.size(46.dp).clip(RoundedCornerShape(btnRadius)).background(MaterialTheme.colorScheme.primaryContainer).bounceClick {
                                val next = if (fav) favIds - tr.id else favIds + tr.id
                                favIds = next; prefs.favIds = next; liquidTick++; pulse(true)
                            }, contentAlignment = Alignment.Center) {
                                Icon(if (fav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder, null, tint = if (fav) Color(0xFFFF4D80) else MaterialTheme.colorScheme.onPrimaryContainer)
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    val prog = (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
                    var dragStartProg by remember { mutableFloatStateOf(0f) }
                    var dragDeltaX by remember { mutableFloatStateOf(0f) }
                    Canvas(
                        Modifier.fillMaxWidth().height(48.dp)
                            .pointerInput(durationMs, seekStyle) {
                                detectHorizontalDragGestures(
                                    onDragStart = { dragStartProg = prog; dragDeltaX = 0f },
                                    onHorizontalDrag = { _, dx ->
                                        dragDeltaX += dx
                                        val deltaRatio = if (seekStyle == 0) (-dragDeltaX / (size.width * 2.2f)) else (dragDeltaX / size.width)
                                        val target = (dragStartProg + deltaRatio).coerceIn(0f, 1f)
                                        val ms = (target * durationMs).toLong()
                                        positionMs = ms
                                        controller?.seekTo(ms)
                                    }
                                )
                            }
                    ) {
                        val midY = size.height / 2f
                        if (seekStyle == 0) {
                            val n = trackPeaks.size; val step = 14f; val cx = size.width / 2f; val offset = prog * (n - 1) * step
                            for (i in 0 until n) {
                                val x = cx + (i * step - offset)
                                if (x < -12f || x > size.width + 12f) continue
                                val bh = trackPeaks[i] * (size.height - 10f)
                                drawRoundRect((if (x <= cx) primary else surfaceVar).copy((1f - abs(x - cx) / (size.width * 0.56f)).coerceIn(0.2f, 1f)), Offset(x - 3f, midY - bh / 2f), Size(6f, bh), CornerRadius(999f, 999f))
                            }
                            drawRoundRect(onBg, Offset(cx - 2f, 4f), Size(4f, size.height - 8f), CornerRadius(999f, 999f))
                        } else if (seekStyle == 1) {
                            val kx = 14f + (size.width - 28f) * prog
                            drawLine(surfaceVar, Offset(kx, midY), Offset(size.width - 14f, midY), 10f, StrokeCap.Round)
                            val wp = Path(); var x = 14f; var first = true
                            while (x <= kx) { val y = midY + sin(x * 0.08f - phase * 2.5f) * (if (isPlaying) 10f else 0f); if (first) { wp.moveTo(x, y); first = false } else wp.lineTo(x, y); x += 4f }
                            drawPath(wp, primary, style = Stroke(10f, cap = StrokeCap.Round))
                            drawRoundRect(primary, Offset(kx - 5f, midY - 22f), Size(10f, 44f), CornerRadius(999f, 999f))
                        } else {
                            val lh = if (seekStyle == 2) 18f else 7f
                            drawRoundRect(surfaceVar, Offset(8f, midY - lh / 2f), Size(size.width - 16f, lh), CornerRadius(999f, 999f))
                            drawRoundRect(primary, Offset(8f, midY - lh / 2f), Size((size.width - 16f) * prog, lh), CornerRadius(999f, 999f))
                        }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(fmtTime(positionMs), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(fmtTime(durationMs), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }

                    Spacer(Modifier.height(14.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(48.dp).clip(RoundedCornerShape(btnRadius)).background(if (shuffleOn) MaterialTheme.colorScheme.primaryContainer else surfaceVar).bounceClick { shuffleOn = !shuffleOn; pulse() }, contentAlignment = Alignment.Center) { Icon(Icons.Rounded.Shuffle, null, tint = onBg) }
                        Surface(shape = CircleShape, color = surfaceVar) {
                            Row(Modifier.padding(6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Box(Modifier.size(52.dp).clip(CircleShape).bounceClick { playPrev() }, contentAlignment = Alignment.Center) { Icon(Icons.Rounded.SkipPrevious, null, tint = onBg, modifier = Modifier.size(32.dp)) }
                                Box(Modifier.size(width = 76.dp, height = 62.dp).clip(RoundedCornerShape(if (isPlaying) 32.dp else 22.dp)).background(primary).bounceClick {
                                    val c = controller ?: return@bounceClick
                                    if (tr == null && tracks.isNotEmpty()) playTrack(tracks.first())
                                    else if (c.isPlaying) c.pause() else c.play()
                                    pulse(true)
                                }, contentAlignment = Alignment.Center) { Icon(if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(36.dp)) }
                                Box(Modifier.size(52.dp).clip(CircleShape).bounceClick { playNext() }, contentAlignment = Alignment.Center) { Icon(Icons.Rounded.SkipNext, null, tint = onBg, modifier = Modifier.size(32.dp)) }
                            }
                        }
                        Box(Modifier.size(48.dp).clip(RoundedCornerShape(btnRadius)).background(if (repeatOn) MaterialTheme.colorScheme.primaryContainer else surfaceVar).bounceClick { repeatOn = !repeatOn; controller?.repeatMode = if (repeatOn) Player.REPEAT_MODE_ONE else Player.REPEAT_MODE_OFF; pulse() }, contentAlignment = Alignment.Center) { Icon(Icons.Rounded.Repeat, null, tint = onBg) }
                    }

                    Spacer(Modifier.height(16.dp))

                    // Restored 3 Quick Spec Cards (ENGINE / EQ / DEVICE)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                        listOf(
                            Triple(3, "ENGINE", selectedEngine.substringBefore(" ")),
                            Triple(2, "EQ", if (bypassAll) "Bypass" else activePreset.name.substringBefore(" ")),
                            Triple(1, "DEVICE", friendlyDeviceName().substringAfter(" "))
                        ).forEach { (subTarget, label, value) ->
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = surfaceVar,
                                modifier = Modifier.weight(1f).bounceClick {
                                    expandPlayer(false)
                                    tab = 1
                                    settingsSub = subTarget
                                    pulse()
                                }
                            ) {
                                Column(Modifier.padding(vertical = 12.dp, horizontal = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Spacer(Modifier.height(2.dp))
                                    Text(value, style = MaterialTheme.typography.labelLarge, color = onBg, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }
            }
        }

        if (liquidAnim.value < 0.99f) {
            Canvas(Modifier.fillMaxSize()) { drawCircle(primary.copy((1f - liquidAnim.value) * 0.65f), liquidAnim.value * size.maxDimension * 1.1f, Offset(size.width * 0.85f, size.height * 0.56f), style = Stroke(24f * (1f - liquidAnim.value) + 4f)) }
        }

        if (showHpSheet) {
            Box(Modifier.fillMaxSize().background(Color.Black.copy(0.45f)).clickable { showHpSheet = false }, contentAlignment = Alignment.BottomCenter) {
                Surface(shape = RoundedCornerShape(32.dp), color = MaterialTheme.colorScheme.surface, modifier = Modifier.padding(14.dp).fillMaxWidth().clickable(enabled = false) {}) {
                    Column(Modifier.padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Bluetooth · LDAC", style = MaterialTheme.typography.labelSmall, color = primary)
                        Text(if (hpOverEar) "Edifier W820NB Plus" else "Redmi Buds 5 Pro", style = MaterialTheme.typography.titleLarge, color = onBg)
                        Spacer(Modifier.height(10.dp))
                        Icon(if (hpOverEar) Icons.Rounded.Headphones else Icons.Rounded.Earbuds, null, modifier = Modifier.size(64.dp), tint = primary)
                        Text(if (hpOverEar) "Battery · 84% (DEMO)" else "L 92% · R 90% (DEMO)", style = MaterialTheme.typography.bodyMedium, color = onBg)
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
                                Text("Harmonia for S21U", style = MaterialTheme.typography.headlineSmall, color = onBg)
                                Text("Оберіть мову / Выберите язык / Language", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
                                Spacer(Modifier.height(14.dp))
                                listOf("uk" to "🇺🇦 Українська", "ru" to "⚪🔵⚪ Русский", "en" to "🇬🇧 English").forEach { (code, lbl) ->
                                    Surface(shape = RoundedCornerShape(18.dp), color = if (lang == code) MaterialTheme.colorScheme.primaryContainer else surfaceVar, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).bounceClick { lang = code; prefs.lang = code; pulse() }) {
                                        Text(lbl, Modifier.padding(14.dp), style = MaterialTheme.typography.bodyLarge, color = onBg)
                                    }
                                }
                                Spacer(Modifier.height(12.dp))
                                Button(onClick = { onbStep = 1; pulse() }, modifier = Modifier.fillMaxWidth()) { Text(t("Далее","Далі","Next")) }
                            }
                            1 -> {
                                Text(t("Выберите тему","Оберіть тему","Pick theme"), style = MaterialTheme.typography.titleLarge, color = onBg)
                                Spacer(Modifier.height(12.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) { listOf("OLED","Tonal","Light","Sepia").forEachIndexed { i, nm -> FilterChip(themeMode == i, { onThemeChange(i); pulse() }, { Text(nm) }) } }
                                Spacer(Modifier.height(10.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { listOf(265f, 205f, 156f, 36f, 338f).forEach { hue -> Box(Modifier.size(30.dp).clip(CircleShape).background(Color.hsl(hue, 0.8f, 0.7f)).bounceClick { onSeedChange(hue); pulse() }) } }
                                Spacer(Modifier.height(14.dp))
                                Button(onClick = { onbStep = 2; showcaseIdx = 0; pulse() }, modifier = Modifier.fillMaxWidth()) { Text(t("Далее","Далі","Next")) }
                            }
                            else -> {
                                Canvas(Modifier.fillMaxWidth().height(100.dp).clip(RoundedCornerShape(20.dp)).background(Color(0xFF0A0A12))) {
                                    when (showcaseIdx) {
                                        0 -> repeat(3) { r -> drawCircle(primary.copy(0.55f - r * 0.14f), 24f + r * 22f + abs(sin(phase * 1.5f)) * 16f, style = Stroke(4f)) }
                                        1 -> { val p = Path(); for (i in 0..32) { val x = (i / 32f) * size.width; val y = size.height / 2f + sin(i * 0.4f + phase * 2f) * 24f; if (i == 0) p.moveTo(x, y) else p.lineTo(x, y) }; drawPath(p, primary, style = Stroke(6f, cap = StrokeCap.Round)) }
                                        else -> { val bars = 18; val bw = (size.width - 60f) / bars; for (i in 0 until bars) { val bh = 16f + abs(sin(phase * 2.5f + i * 0.4f)) * 56f; drawRoundRect(primary, Offset(30f + i * bw, size.height / 2f - bh / 2f), Size(bw * 0.6f, bh), CornerRadius(999f, 999f)) } }
                                    }
                                }
                                Spacer(Modifier.height(12.dp))
                                val slides = listOf(
                                    t("Полностью бесплатный плеер","Повністю безкоштовний плеєр","Completely free player") to "$creditText · 120 Hz",
                                    t("Бесшовный мини-плеер","Безшовний міні-плеєр","Seamless Mini-Player") to t("Тяни вверх/вниз без склеек","Тягни вгору/вниз без склейок","Drag smoothly up & down"),
                                    "Waveform & Notification Shade" to t("Реальная карта пиков и плеер в шторке","Реальна карта піків і плеєр у шторці","Real peaks & lock-screen controls")
                                )
                                Text(slides[showcaseIdx].first, style = MaterialTheme.typography.titleLarge, color = onBg, textAlign = TextAlign.Center)
                                Text(slides[showcaseIdx].second, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
                                Spacer(Modifier.height(16.dp))
                                Button(onClick = { pulse(); if (showcaseIdx < slides.lastIndex) showcaseIdx++ else { prefs.onboardingDone = true; showOnboarding = false } }, modifier = Modifier.fillMaxWidth()) {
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
