package com.avxiid.harmonia

import android.Manifest
import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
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
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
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
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

class MainActivity : ComponentActivity() {
    private lateinit var player: ExoPlayer
    private val dspEngine = AudioDspEngine()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        player = ExoPlayer.Builder(this).build()

        setContent {
            var themeMode by remember { mutableIntStateOf(0) } // 0=OLED, 1=Tonal, 2=Light, 3=Sepia
            var seedHue by remember { mutableFloatStateOf(265f) }

            val scheme = remember(themeMode, seedHue) {
                when (themeMode) {
                    0 -> darkColorScheme(
                        background = Color.Black,
                        surface = Color(0xFF0C0C10),
                        surfaceVariant = Color(0xFF17171F),
                        primary = Color.hsl(seedHue, 0.80f, 0.78f),
                        onPrimary = Color.hsl(seedHue, 0.55f, 0.14f),
                        primaryContainer = Color.hsl(seedHue, 0.44f, 0.22f),
                        onPrimaryContainer = Color.hsl(seedHue, 0.85f, 0.91f)
                    )
                    1 -> darkColorScheme(
                        background = Color.hsl(seedHue, 0.18f, 0.08f),
                        surface = Color.hsl(seedHue, 0.18f, 0.12f),
                        surfaceVariant = Color.hsl(seedHue, 0.16f, 0.19f),
                        primary = Color.hsl(seedHue, 0.78f, 0.78f),
                        onPrimary = Color.hsl(seedHue, 0.52f, 0.14f),
                        primaryContainer = Color.hsl(seedHue, 0.42f, 0.24f),
                        onPrimaryContainer = Color.hsl(seedHue, 0.85f, 0.92f)
                    )
                    3 -> lightColorScheme(
                        background = Color(0xFFF4EFE6),
                        surface = Color(0xFFFBF8F3),
                        surfaceVariant = Color(0xFFE7DEC9),
                        primary = Color.hsl(seedHue, 0.55f, 0.36f),
                        onPrimary = Color.White,
                        primaryContainer = Color.hsl(seedHue, 0.44f, 0.85f),
                        onPrimaryContainer = Color.hsl(seedHue, 0.52f, 0.16f)
                    )
                    else -> lightColorScheme(
                        background = Color(0xFFF8F5FB),
                        surface = Color.White,
                        surfaceVariant = Color(0xFFECE6F4),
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
                    dspEngine = dspEngine,
                    themeMode = themeMode,
                    onThemeChange = { themeMode = it },
                    seedHue = seedHue,
                    onSeedChange = { seedHue = it }
                )
            }
        }
    }

    override fun onDestroy() {
        dspEngine.release()
        player.release()
        super.onDestroy()
    }
}

private fun s21Haptic(context: Context, level: Int, strong: Boolean = false) {
    // level: 0=Off, 1=Soft, 2=Balanced, 3=Medium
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

private fun fmtTime(ms: Long): String {
    val s = (ms / 1000L).coerceAtLeast(0L)
    return "%d:%02d".format(s / 60L, s % 60L)
}

@Composable
private fun S21UltraVector(mode: Int, primary: Color, phase: Float, modifier: Modifier = Modifier) {
    // Proportional Galaxy S21 Ultra Contour Cut (~45% W x ~34% H)
    Canvas(modifier = modifier) {
        val sx = size.width / 280f
        val sy = size.height / 210f
        val vx = if (mode == 1) sin(phase * 12f) * 3.2f else 0f

        // Symmetric stereo wave arcs centered on front panel (x=208)
        if (mode == 0) {
            val drift = (sin(phase * 2.5f) * 0.5f + 0.5f) * 8f
            val alpha = 1f - (drift / 10f).coerceIn(0f, 0.85f)
            val topP = Path().apply {
                moveTo(188f * sx, (22f - drift) * sy)
                quadraticTo(208f * sx, (12f - drift) * sy, 228f * sx, (22f - drift) * sy)
            }
            val botP = Path().apply {
                moveTo(188f * sx, (186f + drift) * sy)
                quadraticTo(208f * sx, (196f + drift) * sy, 228f * sx, (186f + drift) * sy)
            }
            drawPath(topP, primary.copy(alpha), style = Stroke(3.5f, cap = StrokeCap.Round))
            drawPath(botP, primary.copy(alpha), style = Stroke(3.5f, cap = StrokeCap.Round))
        }

        // Haptic ripple rings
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

        // Back body
        val bx = (38f + vx) * sx
        val by = 32f * sy
        drawRoundRect(Color(0xFF7D8895), Offset(bx, by), Size(68f * sx, 148f * sy), CornerRadius(14f, 14f))
        // Compact Contour Cut island (31x50 => 45.5% W x 33.8% H)
        drawRoundRect(Color(0xFF56606B), Offset(bx, by), Size(31f * sx, 50f * sy), CornerRadius(10f, 10f))
        // Left column: 3 equal large circular rings
        listOf(41.8f, 56.5f, 71.2f).forEachIndexed { idx, cy ->
            drawCircle(Color(0xFF23272E), 5.1f * sx, Offset(bx + 9.5f * sx, cy * sy))
            if (idx == 2) {
                // 10x periscope rounded-rect inside circular ring
                drawRoundRect(Color(0xFF0C0F14), Offset(bx + 7.2f * sx, (cy - 3f) * sy), Size(4.6f * sx, 6f * sy), CornerRadius(2f, 2f))
            } else {
                drawCircle(Color(0xFF101318), 2.9f * sx, Offset(bx + 9.5f * sx, cy * sy))
            }
        }
        // Right column: Laser AF, Flash between, 3x Telephoto aligned with middle lens
        drawCircle(Color(0xFF23272E), 3.4f * sx, Offset(bx + 22.8f * sx, 41.8f * sy))
        drawCircle(Color(0xFF0C0F14), 1.0f * sx, Offset(bx + 22.8f * sx, 40.3f * sy))
        drawCircle(Color(0xFF0C0F14), 1.0f * sx, Offset(bx + 22.8f * sx, 43.3f * sy))
        drawCircle(Color(0xFFECEAE0), 1.85f * sx, Offset(bx + 22.8f * sx, 49.2f * sy))
        drawCircle(Color(0xFF23272E), 3.4f * sx, Offset(bx + 22.8f * sx, 56.5f * sy))
        drawCircle(Color(0xFF101318), 1.9f * sx, Offset(bx + 22.8f * sx, 56.5f * sy))

        // Driver low-poly wave hint
        if (mode == 2) {
            val sPulse = 0.8f + (sin(phase * 3f) * 0.5f + 0.5f) * 0.35f
            listOf(56f, 106f, 156f).forEach { cy ->
                drawCircle(primary.copy(alpha = 0.28f), 11f * sPulse * sx, Offset(140f * sx, cy * sy))
                drawCircle(primary, 11f * sPulse * sx, Offset(140f * sx, cy * sy), style = Stroke(2.2f))
            }
        }

        // Front panel
        val fx = 174f * sx
        drawRoundRect(Color(0xFFDDE2E9), Offset(fx, by), Size(68f * sx, 148f * sy), CornerRadius(14f, 14f))
        drawRoundRect(Color(0xFF9AA4B0), Offset(fx, by), Size(68f * sx, 148f * sy), CornerRadius(14f, 14f), style = Stroke(3f))
        drawCircle(Color(0xFF8F9AA6), 2.3f * sx, Offset(fx + 34f * sx, (by / sy + 10f) * sy))
    }
}

@Composable
fun HarmoniaRoot(
    player: ExoPlayer,
    dspEngine: AudioDspEngine,
    themeMode: Int,
    onThemeChange: (Int) -> Unit,
    seedHue: Float,
    onSeedChange: (Float) -> Unit
) {
    val context = LocalContext.current
    var lang by remember { mutableStateOf("ru") } // ru / uk / en
    var showOnboarding by remember { mutableStateOf(true) }
    var onbStep by remember { mutableIntStateOf(0) } // 0=lang, 1=theme, 2=showcase
    var showcaseIdx by remember { mutableIntStateOf(0) }

    var tab by remember { mutableIntStateOf(0) }
    var settingsSub by remember { mutableIntStateOf(0) } // PRESERVED! 0=hub,1=s21u,2=peq,3=out,4=dsp,5=adapt,6=hap,7=compat,8=dev,9=app
    var aboutTab by remember { mutableIntStateOf(0) } // 0=info, 1=changelog

    var tracks by remember { mutableStateOf<List<AudioTrack>>(emptyList()) }
    var currentTrack by remember { mutableStateOf<AudioTrack?>(null) }
    var isPlaying by remember { mutableStateOf(false) }
    var shuffleOn by remember { mutableStateOf(false) }
    var repeatOn by remember { mutableStateOf(false) }
    var vizMode by remember { mutableIntStateOf(0) }
    var seekStyle by remember { mutableIntStateOf(0) } // 0=Waveform, 1=Wavy, 2=Pill, 3=Thin
    var reactiveGrad by remember { mutableStateOf(true) }
    var positionMs by remember { mutableLongStateOf(0L) }
    var durationMs by remember { mutableLongStateOf(1L) }
    var favIds by remember { mutableStateOf<Set<Long>>(emptySet()) }
    var showFavOnly by remember { mutableStateOf(false) }

    var activePreset by remember { mutableStateOf(DevicePresets.S21U_WARM_BASS) }
    var customBands by remember { mutableStateOf(DevicePresets.S21U_WARM_BASS.bandGains.toList()) }
    var customPreamp by remember { mutableFloatStateOf(DevicePresets.S21U_WARM_BASS.preampDb) }
    var bypassAll by remember { mutableStateOf(false) }
    var hpfOn by remember { mutableStateOf(true) }
    var crystalOn by remember { mutableStateOf(true) }
    var stereoOn by remember { mutableStateOf(true) }
    var autoSpkOn by remember { mutableStateOf(true) }
    var topSpk by remember { mutableFloatStateOf(1.22f) }
    var botSpk by remember { mutableFloatStateOf(0.94f) }
    var crossfadeSec by remember { mutableFloatStateOf(2f) }
    var sampleRate by remember { mutableStateOf("96 kHz") }
    var ramBuffer by remember { mutableStateOf("128 MB") }
    var selectedEngine by remember { mutableStateOf("Harmonia DSP") }
    var hapticLevel by remember { mutableIntStateOf(2) } // 0=off,1=soft,2=bal,3=med
    var immersionOn by remember { mutableStateOf(false) }
    var adShieldOn by remember { mutableStateOf(true) }
    var s21AnimMode by remember { mutableIntStateOf(0) } // 0=stereo,1=haptics,2=driver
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

    fun applyDsp() {
        val gains = customBands.mapIndexed { i, g ->
            when {
                i == 0 && hpfOn -> (g - 1.5f).coerceAtLeast(-12f)
                i == 5 && crystalOn -> (g + 1.5f).coerceAtMost(12f)
                else -> g
            }
        }.toFloatArray()
        dspEngine.attachToSession(player.audioSessionId, DevicePreset(activePreset.id, activePreset.name, activePreset.meta, customPreamp, gains), bypassAll)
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
    LaunchedEffect(customBands, customPreamp, bypassAll, hpfOn, crystalOn) { applyDsp() }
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
        if (liquidWaveTick > 0) {
            liquidAnim.snapTo(0f)
            liquidAnim.animateTo(1f, tween(700, easing = FastOutSlowInEasing))
        }
    }

    fun t(ru: String, uk: String, en: String) = when (lang) { "uk" -> uk; "en" -> en; else -> ru }

    val primary = MaterialTheme.colorScheme.primary
    val surfaceVar = MaterialTheme.colorScheme.surfaceVariant
    val creditText = t("От Avxiid (by Helium & Gemini)", "Від Avxiid (by Helium & Gemini)", "From Avxiid (by Helium & Gemini)")

    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Scaffold(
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
                                Text(lbl, fontSize = 11.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Medium)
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
                    // Header
                    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(36.dp).clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.primaryContainer), contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.MusicNote, null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
                            }
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text("Harmonia for S21U", fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                                Text("${friendlyDeviceName()} × ${if (bypassAll) "Bypass" else activePreset.name.substringBefore(" (")}", fontSize = 10.5.sp, color = primary)
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            IconButton(onClick = { showOnboarding = true; onbStep = 0; pulse() }, modifier = Modifier.size(38.dp).clip(CircleShape).background(surfaceVar)) {
                                Icon(Icons.Rounded.Language, null, modifier = Modifier.size(18.dp))
                            }
                            IconButton(onClick = { onThemeChange(if (themeMode == 2) 0 else 2); pulse() }, modifier = Modifier.size(38.dp).clip(CircleShape).background(surfaceVar)) {
                                Icon(if (themeMode == 2) Icons.Rounded.DarkMode else Icons.Rounded.LightMode, null, modifier = Modifier.size(18.dp))
                            }
                        }
                    }

                    when (tab) {
                        // ===== PLAYER =====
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
                                // Paired Device Bar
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
                                        Text("${friendlyDeviceName()} × ${if (activePreset.id == "s21u") "Speakers" else activePreset.name.substringBefore(" (")}", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                        Text(tr?.qualityLabel ?: "LDAC · $sampleRate", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = if (tr?.isLossless == true) Color(0xFF10B981) else primary)
                                    }
                                }
                                Spacer(Modifier.height(10.dp))

                                // Gradient + Visualizer Card
                                Box(Modifier.fillMaxWidth().height(250.dp).clip(RoundedCornerShape(34.dp))) {
                                    Canvas(Modifier.fillMaxSize()) {
                                        val shift = if (reactiveGrad && isPlaying) gradShift else 0.3f
                                        val c1 = Color.hsl((seedHue + shift * 55f) % 360f, 0.80f, 0.56f)
                                        val c2 = Color.hsl((seedHue - 35f - shift * 30f + 360f) % 360f, 0.72f, 0.32f)
                                        drawRect(Brush.linearGradient(listOf(c1, c2), Offset(size.width * shift, 0f), Offset(size.width * (1f - shift), size.height)))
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
                                    Surface(shape = CircleShape, color = Color.Black.copy(0.42f), modifier = Modifier.align(Alignment.BottomCenter).padding(12.dp)) {
                                        Row(Modifier.padding(4.dp), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                            listOf(t("Спектр","Спектр","Bars"), t("Волна","Хвиля","Wave"), t("Аура","Аура","Aura"), t("Выкл","Вимк","Off")).forEachIndexed { i, l ->
                                                val sel = vizMode == i
                                                Box(Modifier.clip(CircleShape).background(if (sel) primary else Color.Transparent).clickable { vizMode = i; pulse() }.padding(horizontal = 10.dp, vertical = 5.dp)) {
                                                    Text(l, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (sel) MaterialTheme.colorScheme.onPrimary else Color.White)
                                                }
                                            }
                                        }
                                    }
                                }

                                Spacer(Modifier.height(14.dp))
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text(tr?.title ?: t("Выбери трек", "Обери трек", "Pick a track"), fontSize = 21.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(tr?.artist ?: "MP3 · FLAC · WAV · AAC · OGG", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                                    }
                                    if (tr != null) {
                                        val fav = tr.id in favIds
                                        IconButton(
                                            onClick = {
                                                favIds = if (fav) favIds - tr.id else favIds + tr.id
                                                liquidWaveOrigin = Offset(820f, 1280f)
                                                liquidWaveTick++
                                                pulse(strong = true)
                                            },
                                            modifier = Modifier.clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer)
                                        ) {
                                            Icon(if (fav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder, null, tint = if (fav) Color(0xFFFF4D80) else MaterialTheme.colorScheme.onPrimaryContainer)
                                        }
                                    }
                                }

                                Spacer(Modifier.height(8.dp))
                                // Zoomed Waveform / Wavy M3 / Pill / Thin Seekbar
                                val prog = (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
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
                                        0 -> { // Zoomed scrolling Waveform
                                            val bars = 120; val step = 14f; val cx = size.width / 2f; val offset = prog * (bars - 1) * step
                                            for (i in 0 until bars) {
                                                val x = cx + (i * step - offset)
                                                if (x < -12f || x > size.width + 12f) continue
                                                val amp = 0.25f + 0.72f * abs(sin(i * 0.43f) * sin(i * 0.17f + 1.1f))
                                                val bh = amp * (size.height - 10f)
                                                val passed = x <= cx
                                                drawRoundRect((if (passed) primary else surfaceVar).copy(alpha = (1f - abs(x - cx) / (size.width * 0.55f)).coerceIn(0.2f, 1f)), Offset(x - 3f, midY - bh / 2f), Size(6f, bh), CornerRadius(999f, 999f))
                                            }
                                            drawRoundRect(Color.White, Offset(cx - 2f, 4f), Size(4f, size.height - 8f), CornerRadius(999f, 999f))
                                        }
                                        1 -> { // Wavy M3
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
                                // Connected Transport
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(onClick = { shuffleOn = !shuffleOn; pulse() }, modifier = Modifier.size(46.dp).clip(CircleShape).background(if (shuffleOn) MaterialTheme.colorScheme.primaryContainer else surfaceVar)) { Icon(Icons.Rounded.Shuffle, null) }
                                    Surface(shape = CircleShape, color = surfaceVar) {
                                        Row(Modifier.padding(5.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            IconButton(onClick = { playPrev() }) { Icon(Icons.Rounded.SkipPrevious, null, modifier = Modifier.size(30.dp)) }
                                            Box(Modifier.size(width = 72.dp, height = 58.dp).clip(RoundedCornerShape(if (isPlaying) 32.dp else 22.dp)).background(primary).clickable {
                                                if (currentTrack == null && tracks.isNotEmpty()) playTrack(tracks.first())
                                                else if (player.isPlaying) player.pause() else player.play()
                                                pulse(true)
                                            }, contentAlignment = Alignment.Center) {
                                                Icon(if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(34.dp))
                                            }
                                            IconButton(onClick = { playNext() }) { Icon(Icons.Rounded.SkipNext, null, modifier = Modifier.size(30.dp)) }
                                        }
                                    }
                                    IconButton(onClick = { repeatOn = !repeatOn; player.repeatMode = if (repeatOn) Player.REPEAT_MODE_ONE else Player.REPEAT_MODE_OFF; pulse() }, modifier = Modifier.size(46.dp).clip(CircleShape).background(if (repeatOn) MaterialTheme.colorScheme.primaryContainer else surfaceVar)) { Icon(Icons.Rounded.Repeat, null) }
                                }

                                Spacer(Modifier.height(12.dp))
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf("ENGINE" to selectedEngine.substringBefore(" "), "EQ" to (if (bypassAll) "Bypass" else activePreset.name.substringBefore(" ")), "DEVICE" to friendlyDeviceName().substringAfter(" ")).forEach { (k, v) ->
                                        Surface(shape = RoundedCornerShape(18.dp), color = surfaceVar, modifier = Modifier.weight(1f).clickable { tab = 2; pulse() }) {
                                            Column(Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                                Text(k, fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
                                                Text(v, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // ===== TRACKS =====
                        1 -> {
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
                                                Text(trk.title + if (trk.id in favIds) " ♥" else "", fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                Text(trk.artist, fontSize = 12.sp, maxLines = 1)
                                            }
                                            Text(trk.qualityLabel, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (trk.isLossless) Color(0xFF10B981) else primary)
                                        }
                                    }
                                }
                            }
                        }

                        // ===== OPTIONS HUB (preserves settingsSub!) =====
                        2 -> {
                            val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
                            val mem = ActivityManager.MemoryInfo().also { am.getMemoryInfo(it) }
                            val ramGb = (mem.totalMem / (1024L * 1024L * 1024L)).coerceAtLeast(1)

                            if (settingsSub == 0) {
                                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                                    Surface(shape = RoundedCornerShape(22.dp), color = surfaceVar, modifier = Modifier.fillMaxWidth()) {
                                        Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Column(Modifier.weight(1f)) { Text(t("Чистый тракт (Bypass)","Чистий тракт (Bypass)","Pure Bypass"), fontWeight = FontWeight.Bold); Text(t("Отключает EQ и DSP","Вимикає EQ і DSP","Disables EQ & DSP"), fontSize = 12.sp) }
                                            Switch(checked = bypassAll, onCheckedChange = { bypassAll = it; pulse(true) })
                                        }
                                    }
                                    listOf(
                                        Triple(1, "Galaxy S21 Ultra", t("Модель, стерео, тактильный отклик","Модель, стерео, тактильний відгук","Model, stereo & haptics")),
                                        Triple(2, t("Параметрический EQ","Параметричний EQ","Parametric EQ"), t("6 полос с живым графиком","6 смуг з живим графіком","6 bands + live curve")),
                                        Triple(3, t("Аудиовыходы (BETA)","Аудіовиходи (BETA)","Audio Outputs (BETA)"), selectedEngine),
                                        Triple(4, t("Кристаллизатор и стерео","Кристалізатор і стерео","Crystalizer & Stereo"), "HPF 80Hz · Crossfade"),
                                        Triple(5, t("Адаптивный звук (BETA)","Адаптивний звук (BETA)","Adaptive Sound (BETA)"), "$sampleRate · RAM $ramBuffer"),
                                        Triple(6, t("Тактильный отклик (BETA)","Тактильний відгук (BETA)","Haptics (BETA)"), t("Вибромотор S21 Ultra","Вібромотор S21 Ultra","S21 Ultra linear motor")),
                                        Triple(7, t("Режим совместимости","Режим сумісності","Compatibility"), "${friendlyDeviceName()} · SDK ${Build.VERSION.SDK_INT}"),
                                        Triple(8, t("Устройства (BETA)","Пристрої (BETA)","Devices (BETA)"), "S21U · Redmi Buds 5 Pro · Edifier"),
                                        Triple(9, t("Оформление","Оформлення","Appearance"), t("Темы, палитры, перемотка","Теми, палітри, перемотка","Themes, colors, seekbar"))
                                    ).forEach { (id, title, sub) ->
                                        Surface(shape = RoundedCornerShape(22.dp), color = surfaceVar, modifier = Modifier.fillMaxWidth().clickable { settingsSub = id; pulse() }) {
                                            Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                                                Column(Modifier.weight(1f)) { Text(title, fontWeight = FontWeight.Bold); Text(sub, fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                                                Icon(Icons.Rounded.ChevronRight, null)
                                            }
                                        }
                                    }
                                    Spacer(Modifier.height(14.dp))
                                }
                            } else {
                                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(onClick = { settingsSub = 0; pulse() }) { Icon(Icons.Rounded.ArrowBack, null) }
                                        Text(t("Назад к опциям","Назад до опцій","Back"), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    }
                                    when (settingsSub) {
                                        1 -> { // S21 Ultra Showcase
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
                                                activePreset = DevicePresets.S21U_WARM_BASS; customBands = activePreset.bandGains.toList(); customPreamp = activePreset.preampDb; hpfOn = true; bypassAll = false; pulse(true)
                                            }, modifier = Modifier.fillMaxWidth()) { Text("Apply S21 Ultra Warm Bass (No Root)") }
                                            Surface(shape = RoundedCornerShape(20.dp), color = surfaceVar, modifier = Modifier.fillMaxWidth()) {
                                                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    Text("• Стереодинамики: баланс верхний 122% / нижний 94%", fontSize = 12.5.sp)
                                                    Text("• Плотный бас: 80 Hz HPF, панч 135 Hz (+4.5 dB), тело 280 Hz (+2 dB)", fontSize = 12.5.sp)
                                                    Text("• Вибромотор: чёткие импульсы линейного привода оси X", fontSize = 12.5.sp)
                                                }
                                            }
                                        }
                                        2 -> { // Parametric EQ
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
                                                    Text(freqs[i], fontSize = 11.sp, modifier = Modifier.width(44.dp))
                                                    Slider(g, { customBands = customBands.toMutableList().also { l -> l[i] = it } }, valueRange = -10f..10f, modifier = Modifier.weight(1f))
                                                    Text("%+.1f".format(g), fontSize = 11.sp, modifier = Modifier.width(40.dp))
                                                }
                                            }
                                            Text("Preamp: %+.1f dB".format(customPreamp), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                            Slider(customPreamp, { customPreamp = it }, valueRange = -8f..6f)
                                        }
                                        3 -> { // Outputs
                                            listOf("Harmonia DSP" to "32-bit Float · No Root DynamicsProcessing", "AAudio Direct" to "BETA · Low-latency C++ API", "OpenSL ES" to "BETA · Legacy C++ Audio", "AudioTrack (Java)" to "BETA · Max compatibility", "USB Direct DAC" to "BETA · Bit-Perfect UAC 2.0").forEach { (n, d) ->
                                                Surface(shape = RoundedCornerShape(18.dp), color = if (selectedEngine == n) MaterialTheme.colorScheme.primaryContainer else surfaceVar, modifier = Modifier.fillMaxWidth().clickable { selectedEngine = n; pulse() }) {
                                                    Column(Modifier.padding(14.dp)) { Text(n, fontWeight = FontWeight.Bold); Text(d, fontSize = 12.sp) }
                                                }
                                            }
                                        }
                                        4 -> { // Crystalizer & Stereo
                                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Text("Sub-bass Shield (80 Hz HPF)"); Switch(hpfOn, { hpfOn = it; pulse() }) }
                                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Text("Кристаллизатор ВЧ"); Switch(crystalOn, { crystalOn = it; pulse() }) }
                                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Text("Расширенное стерео"); Switch(stereoOn, { stereoOn = it; pulse() }) }
                                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Text("Авто-стабилизация 2 динамиков"); Switch(autoSpkOn, { autoSpkOn = it; if (it) { topSpk = 1.22f; botSpk = 0.94f }; pulse() }) }
                                            Text("Верхний динамик: ${(topSpk * 100).toInt()}%", fontSize = 12.sp); Slider(topSpk, { topSpk = it }, valueRange = 0.5f..1.5f)
                                            Text("Нижний динамик: ${(botSpk * 100).toInt()}%", fontSize = 12.sp); Slider(botSpk, { botSpk = it }, valueRange = 0.5f..1.5f)
                                            Text("Кроссфейд: %.1f s".format(crossfadeSec), fontSize = 12.sp); Slider(crossfadeSec, { crossfadeSec = it }, valueRange = 0f..12f)
                                        }
                                        5 -> { // Adaptive & RAM
                                            Text(t("Частота дискретизации","Частота дискретизації","Sample rate"), fontWeight = FontWeight.Bold)
                                            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                listOf("44.1 kHz","48 kHz","96 kHz","192 kHz","384 kHz").forEach { sr -> FilterChip(sampleRate == sr, { sampleRate = sr; pulse() }, { Text(sr) }) }
                                            }
                                            Text(t("Буфер ОЗУ (RAM)","Буфер ОЗП (RAM)","RAM Buffer"), fontWeight = FontWeight.Bold)
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                listOf("64 MB","128 MB","256 MB","512 MB").forEach { rb -> FilterChip(ramBuffer == rb, { ramBuffer = rb; pulse() }, { Text(rb) }) }
                                            }
                                        }
                                        6 -> { // Haptics FIXED!
                                            Text(t("Сила отклика (S21 Ultra Linear Motor)","Сила відгуку (S21 Ultra)","Haptic strength (S21 Ultra)"), fontWeight = FontWeight.Bold)
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                listOf(0 to t("Выкл","Вимк","Off"), 1 to t("Мягк.","М’яка","Soft"), 2 to t("Баланс","Баланс","Bal."), 3 to t("Средн.","Середн.","Med.")).forEach { (lv, lb) ->
                                                    FilterChip(hapticLevel == lv, { hapticLevel = lv; s21Haptic(context, lv, false) }, { Text(lb) })
                                                }
                                            }
                                            Button(onClick = { s21Haptic(context, if (hapticLevel == 0) 2 else hapticLevel, true) }) {
                                                Text(t("Проверить вибро (импульс)","Перевірити вібро","Test vibration"))
                                            }
                                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                                Column(Modifier.weight(1f)) { Text("Deep Immersion (BETA)", fontWeight = FontWeight.Bold); Text(t("Стерео × вибро в такт музыке","Стерео × вібро в такт музиці","Stereo × bass haptics"), fontSize = 12.sp) }
                                                Switch(immersionOn, { immersionOn = it; pulse(true) })
                                            }
                                        }
                                        7 -> { // Compatibility
                                            Surface(shape = RoundedCornerShape(20.dp), color = surfaceVar, modifier = Modifier.fillMaxWidth()) {
                                                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                    Text("Устройство: ${friendlyDeviceName()} (Флагман)", fontWeight = FontWeight.Bold)
                                                    Text("Android ${Build.VERSION.RELEASE} (SDK ${Build.VERSION.SDK_INT})", fontSize = 12.sp)
                                                    Text("RAM: ~${ramGb} GB · CPU Cores: ${Runtime.getRuntime().availableProcessors()}", fontSize = 12.sp)
                                                    Text("DSP: DynamicsProcessing (No Root)", fontSize = 12.sp)
                                                }
                                            }
                                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                                Column(Modifier.weight(1f)) { Text("Ad Shield (BETA)", fontWeight = FontWeight.Bold); Text(t("Плеер полностью без рекламы","Плеєр повністю без реклами","Completely ad-free player"), fontSize = 12.sp) }
                                                Switch(adShieldOn, { adShieldOn = it; pulse() })
                                            }
                                        }
                                        8 -> { // Devices
                                            DevicePresets.ALL.forEach { preset ->
                                                Surface(shape = RoundedCornerShape(20.dp), color = if (preset.id == activePreset.id) MaterialTheme.colorScheme.primaryContainer else surfaceVar, modifier = Modifier.fillMaxWidth().clickable {
                                                    activePreset = preset; customBands = preset.bandGains.toList(); customPreamp = preset.preampDb; bypassAll = false; pulse(true)
                                                    if (preset.id == "redmi") { hpOverEar = false; showHpSheet = true }
                                                    if (preset.id == "edifier") { hpOverEar = true; showHpSheet = true }
                                                }) { Column(Modifier.padding(14.dp)) { Text(preset.name, fontWeight = FontWeight.Bold); Text(preset.meta, fontSize = 12.sp) } }
                                            }
                                        }
                                        9 -> { // Appearance
                                            Text(t("Тема поверхности","Тема поверхні","Surface theme"), fontWeight = FontWeight.Bold)
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                listOf("OLED","Tonal","Light","Sepia").forEachIndexed { i, nm -> FilterChip(themeMode == i, { onThemeChange(i); pulse() }, { Text(nm) }) }
                                            }
                                            Text(t("Цвет акцента","Колір акценту","Accent color"), fontWeight = FontWeight.Bold)
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                listOf(265f, 205f, 156f, 36f, 338f, 14f, 184f).forEach { hue ->
                                                    Box(Modifier.size(32.dp).clip(CircleShape).background(Color.hsl(hue, 0.8f, 0.7f)).clickable { onSeedChange(hue); pulse() })
                                                }
                                            }
                                            Text(t("Стиль перемотки","Стиль перемотки","Seekbar style"), fontWeight = FontWeight.Bold)
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                listOf("Waveform","Wavy","Pill","Thin").forEachIndexed { i, nm -> FilterChip(seekStyle == i, { seekStyle = i; pulse() }, { Text(nm) }) }
                                            }
                                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                                Text(t("Градиент в такт музыке","Градієнт у такт музиці","Reactive gradient"))
                                                Switch(reactiveGrad, { reactiveGrad = it; pulse() })
                                            }
                                        }
                                    }
                                    Spacer(Modifier.height(14.dp))
                                }
                            }
                        }

                        // ===== ABOUT & CHANGELOG =====
                        3 -> {
                            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    FilterChip(aboutTab == 0, { aboutTab = 0; pulse() }, { Text(t("О плеере","Про плеєр","About")) })
                                    FilterChip(aboutTab == 1, { aboutTab = 1; pulse() }, { Text(t("Изменения","Зміни","Changelog")) })
                                }
                                if (aboutTab == 0) {
                                    Surface(shape = RoundedCornerShape(28.dp), color = surfaceVar, modifier = Modifier.fillMaxWidth()) {
                                        Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                            S21UltraVector(0, primary, phase, Modifier.width(210.dp).height(155.dp))
                                            Text("Harmonia for S21U", fontSize = 23.sp, fontWeight = FontWeight.ExtraBold)
                                            Spacer(Modifier.height(6.dp))
                                            Text(creditText, fontWeight = FontWeight.Bold, color = primary)
                                            Text(t("Полностью бесплатный · Prototype v4.0","Повністю безкоштовний · Prototype v4.0","Completely free · Prototype v4.0"), fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            Spacer(Modifier.height(12.dp))
                                            Button(onClick = { pulse(); context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://instagram.com/avxiid"))) }) {
                                                Text("Instagram @avxiid")
                                            }
                                        }
                                    }
                                } else {
                                    listOf(
                                        "v4.0.0" to "Полный перенос функций в нативный Kotlin: 3-шаговое знакомство, S21 Ultra Contour Cut SVG, фикс вибрации VibrationAttributes.USAGE_TOUCH, поп-ап наушников, Waveform, Wavy M3, 6-полосный EQ, 4 темы, 3 языка.",
                                        "v3.3.0" to "Бейджи качества (LOSSLESS/LOSSY), адаптивный звук, буфер ОЗУ, замена SM-G998U1 → Galaxy S21 Ultra.",
                                        "v2.5.0" to "Warm Bass для S21 Ultra (No Root), градиенты в такт музыке.",
                                        "v1.0.0" to "Первый прототип Material You."
                                    ).forEach { (v, txt) ->
                                        Surface(shape = RoundedCornerShape(20.dp), color = surfaceVar, modifier = Modifier.fillMaxWidth()) {
                                            Column(Modifier.padding(14.dp)) { Text(v, fontWeight = FontWeight.ExtraBold, color = primary); Text(txt, fontSize = 12.sp) }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Liquid Water Ripple on Heart Click
        if (liquidAnim.value < 0.99f) {
            Canvas(Modifier.fillMaxSize()) {
                val r = liquidAnim.value * size.maxDimension * 1.15f
                val a = (1f - liquidAnim.value) * 0.65f
                drawCircle(primary.copy(a), r, liquidWaveOrigin, style = Stroke(24f * (1f - liquidAnim.value) + 4f))
            }
        }

        // Apple-style Headphones Popup
        if (showHpSheet) {
            Box(Modifier.fillMaxSize().background(Color.Black.copy(0.55f)).clickable { showHpSheet = false }, contentAlignment = Alignment.BottomCenter) {
                Surface(shape = RoundedCornerShape(32.dp), color = MaterialTheme.colorScheme.surface, modifier = Modifier.padding(14.dp).fillMaxWidth().clickable(enabled = false) {}) {
                    Column(Modifier.padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Bluetooth · LDAC", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = primary)
                        Text(if (hpOverEar) "Edifier W820NB Plus" else "Redmi Buds 5 Pro", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                        Spacer(Modifier.height(10.dp))
                        Icon(if (hpOverEar) Icons.Rounded.Headphones else Icons.Rounded.Earbuds, null, modifier = Modifier.size(64.dp), tint = primary)
                        Spacer(Modifier.height(8.dp))
                        Text(if (hpOverEar) "Battery · 84% (DEMO)" else "L 92% · R 90% (DEMO)", fontSize = 12.sp)
                        Spacer(Modifier.height(14.dp))
                        Button(onClick = { showHpSheet = false; pulse() }, modifier = Modifier.fillMaxWidth()) { Text("OK") }
                    }
                }
            }
        }

        // 3-Step Onboarding Overlay (NO exit animation!)
        if (showOnboarding) {
            Box(Modifier.fillMaxSize().background(Color.Black.copy(0.76f)), contentAlignment = Alignment.Center) {
                Surface(shape = RoundedCornerShape(32.dp), color = MaterialTheme.colorScheme.surface, modifier = Modifier.padding(20.dp).fillMaxWidth()) {
                    Column(Modifier.padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        when (onbStep) {
                            0 -> {
                                Text("Harmonia for S21U", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                                Text("Оберіть мову / Выберите язык / Language", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
                                Spacer(Modifier.height(14.dp))
                                listOf("uk" to "🇺🇦 Українська", "ru" to "⚪🔵⚪ Русский", "en" to "🇬🇧 English").forEach { (code, lbl) ->
                                    Surface(shape = RoundedCornerShape(18.dp), color = if (lang == code) MaterialTheme.colorScheme.primaryContainer else surfaceVar, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable { lang = code; pulse() }) {
                                        Text(lbl, Modifier.padding(14.dp), fontWeight = FontWeight.Bold)
                                    }
                                }
                                Spacer(Modifier.height(12.dp))
                                Button(onClick = { onbStep = 1; pulse() }, modifier = Modifier.fillMaxWidth()) { Text(t("Далее","Далі","Next")) }
                            }
                            1 -> {
                                Text(t("Выберите тему","Оберіть тему","Pick theme"), fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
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
                                val slides = listOf(
                                    t("Полностью бесплатный плеер","Повністю безкоштовний плеєр","Completely free player") to "$creditText · Material 3 Expressive · 120 Hz",
                                    "Parametric EQ · DynamicsProcessing" to t("6 полос и Warm Bass для S21 Ultra без root","6 смуг і Warm Bass для S21 Ultra без root","6 bands & no-root S21 Ultra Warm Bass"),
                                    "Waveform & Liquid Ripple" to t("Приближённая дорожка и живой градиент","Наближена доріжка і живий градієнт","Zoomed waveform & reactive gradients")
                                )
                                Text(slides[showcaseIdx].first, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
                                Spacer(Modifier.height(8.dp))
                                Text(slides[showcaseIdx].second, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
                                Spacer(Modifier.height(18.dp))
                                Button(onClick = {
                                    pulse()
                                    if (showcaseIdx < slides.lastIndex) showcaseIdx++ else showOnboarding = false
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

