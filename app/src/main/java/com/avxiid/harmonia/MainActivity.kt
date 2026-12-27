package com.avxiid.harmonia

import android.Manifest
import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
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
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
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
import kotlin.math.cos
import kotlin.math.sin

class MainActivity : ComponentActivity() {
    private lateinit var player: ExoPlayer
    private val dspEngine = AudioDspEngine()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        player = ExoPlayer.Builder(this).build()

        setContent {
            var oledDark by remember { mutableStateOf(true) }
            val scheme = if (oledDark) {
                darkColorScheme(
                    background = Color.Black,
                    surface = Color(0xFF0E0E14),
                    surfaceVariant = Color(0xFF191922),
                    primary = Color(0xFFCBB6FF),
                    onPrimary = Color(0xFF1E0B4A),
                    primaryContainer = Color(0xFF2D214A),
                    onPrimaryContainer = Color(0xFFEBDDFF)
                )
            } else {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    dynamicLightColorScheme(this)
                } else {
                    lightColorScheme(
                        background = Color(0xFFF8F5FB),
                        surface = Color.White,
                        surfaceVariant = Color(0xFFEDE7F5),
                        primary = Color(0xFF6B42C4),
                        onPrimary = Color.White,
                        primaryContainer = Color(0xFFE7DDFF),
                        onPrimaryContainer = Color(0xFF240F59)
                    )
                }
            }

            MaterialTheme(colorScheme = scheme) {
                HarmoniaApp(
                    player = player,
                    dspEngine = dspEngine,
                    oledDark = oledDark,
                    onToggleTheme = { oledDark = !oledDark }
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

private fun vibratePulse(context: Context, ms: Long) {
    if (ms <= 0L) return
    try {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        } ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE))
        }
    } catch (_: Throwable) { }
}

private fun formatTime(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    return "%d:%02d".format(totalSec / 60L, totalSec % 60L)
}

@Composable
fun HarmoniaApp(
    player: ExoPlayer,
    dspEngine: AudioDspEngine,
    oledDark: Boolean,
    onToggleTheme: () -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current

    var tab by remember { mutableIntStateOf(0) }
    var tracks by remember { mutableStateOf<List<AudioTrack>>(emptyList()) }
    var currentTrack by remember { mutableStateOf<AudioTrack?>(null) }
    var isPlaying by remember { mutableStateOf(false) }
    var shuffleOn by remember { mutableStateOf(false) }
    var repeatOn by remember { mutableStateOf(false) }
    var vizMode by remember { mutableIntStateOf(0) } // 0=Спектр, 1=Волна, 2=Аура, 3=Выкл
    var positionMs by remember { mutableLongStateOf(0L) }
    var durationMs by remember { mutableLongStateOf(1L) }

    var activePreset by remember { mutableStateOf(DevicePresets.S21U_WARM_BASS) }
    var customBands by remember { mutableStateOf(DevicePresets.S21U_WARM_BASS.bandGains.toList()) }
    var customPreamp by remember { mutableFloatStateOf(DevicePresets.S21U_WARM_BASS.preampDb) }
    var bypassAll by remember { mutableStateOf(false) }
    var hapticMs by remember { mutableLongStateOf(18L) }
    var favIds by remember { mutableStateOf<Set<Long>>(emptySet()) }
    var showFavOnly by remember { mutableStateOf(false) }

    fun tapHaptic(strong: Boolean = false) {
        if (hapticMs <= 0L) return
        haptic.performHapticFeedback(
            if (strong) HapticFeedbackType.LongPress else HapticFeedbackType.TextHandleMove
        )
        vibratePulse(context, if (strong) (hapticMs + 14L) else hapticMs)
    }

    val permName = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        Manifest.permission.READ_MEDIA_AUDIO
    } else {
        Manifest.permission.READ_EXTERNAL_STORAGE
    }

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) tracks = scanLocalMusic(context)
    }

    LaunchedEffect(Unit) {
        if (ContextCompat.checkSelfPermission(context, permName) == PackageManager.PERMISSION_GRANTED) {
            tracks = scanLocalMusic(context)
        } else {
            launcher.launch(permName)
        }
    }

    fun applyCurrentDsp() {
        val effective = DevicePreset(
            id = activePreset.id,
            name = activePreset.name,
            meta = activePreset.meta,
            preampDb = customPreamp,
            bandGains = customBands.toFloatArray()
        )
        dspEngine.attachToSession(player.audioSessionId, effective, bypassAll)
    }

    DisposableEffect(player) {
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) { isPlaying = playing }
            override fun onAudioSessionIdChanged(audioSessionId: Int) { applyCurrentDsp() }
            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                durationMs = player.duration.coerceAtLeast(1L)
            }
        }
        player.addListener(listener)
        onDispose { player.removeListener(listener) }
    }

    LaunchedEffect(activePreset, customBands, customPreamp, bypassAll) { applyCurrentDsp() }

    LaunchedEffect(isPlaying) {
        while (isPlaying) {
            positionMs = player.currentPosition
            durationMs = player.duration.coerceAtLeast(1L)
            delay(80L)
        }
    }

    fun playTrack(track: AudioTrack) {
        currentTrack = track
        player.setMediaItem(MediaItem.fromUri(track.uri))
        player.prepare()
        player.play()
        tapHaptic()
    }

    fun playNext() {
        if (tracks.isEmpty()) return
        val next = if (shuffleOn && tracks.size > 1) tracks.random()
        else {
            val idx = tracks.indexOf(currentTrack)
            tracks[(idx + 1).mod(tracks.size)]
        }
        playTrack(next)
    }

    fun playPrev() {
        if (tracks.isEmpty()) return
        val idx = tracks.indexOf(currentTrack)
        playTrack(tracks[(idx - 1).mod(tracks.size)])
    }

    val inf = rememberInfiniteTransition(label = "harmoniaAnim")
    val phase by inf.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing)),
        label = "phase"
    )
    val gradShift by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(6500, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "grad"
    )

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            Surface(
                shape = RoundedCornerShape(30.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                tonalElevation = 6.dp,
                shadowElevation = 10.dp,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp).fillMaxWidth()
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(vertical = 8.dp, horizontal = 6.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    val items = listOf(
                        Triple(0, Icons.Rounded.MusicNote, "Плеер"),
                        Triple(1, Icons.Rounded.QueueMusic, "Треки"),
                        Triple(2, Icons.Rounded.Tune, "Опции"),
                        Triple(3, Icons.Rounded.Info, "Инфо")
                    )
                    items.forEach { (i, icon, label) ->
                        val active = tab == i
                        val bg by animateColorAsState(
                            if (active) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                            label = "navBg"
                        )
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clip(RoundedCornerShape(18.dp))
                                .clickable { tab = i; tapHaptic() }
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.width(52.dp).height(30.dp)
                                    .clip(CircleShape).background(bg)
                            ) {
                                Icon(icon, null, tint = if (active) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(label, fontSize = 11.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Medium)
                        }
                    }
                }
            }
        }
    ) { pad ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(pad)
                .pointerInput(tab) {
                    var totalDx = 0f
                    detectHorizontalDragGestures(
                        onDragStart = { totalDx = 0f },
                        onHorizontalDrag = { _, d -> totalDx += d },
                        onDragEnd = {
                            if (totalDx < -120f && tab < 3) { tab++; tapHaptic() }
                            else if (totalDx > 120f && tab > 0) { tab--; tapHaptic() }
                        }
                    )
                }
        ) {
            Column(Modifier.fillMaxSize().padding(horizontal = 18.dp)) {
                // Header
                Row(
                    Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.size(38.dp).clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer)
                        ) {
                            Icon(Icons.Rounded.MusicNote, null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
                        }
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("Harmonia for S21U", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                            Text(
                                "${friendlyDeviceName()} × ${if (bypassAll) "Bypass" else activePreset.name.substringBefore(" (")}",
                                fontSize = 11.sp, color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    IconButton(
                        onClick = { onToggleTheme(); tapHaptic() },
                        modifier = Modifier.clip(CircleShape).background(MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Icon(if (oledDark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode, null)
                    }
                }

                when (tab) {
                    // PLAYER SCREEN
                    0 -> {
                        val tr = currentTrack
                        Column(
                            Modifier.fillMaxSize().pointerInput(Unit) {
                                var dy = 0f
                                detectVerticalDragGestures(
                                    onDragStart = { dy = 0f },
                                    onVerticalDrag = { _, d -> dy += d },
                                    onDragEnd = { if (dy > 110f) { tab = 1; tapHaptic() } }
                                )
                            }
                        ) {
                            Text(
                                "Свайп вниз — к трекам",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.align(Alignment.CenterHorizontally).padding(bottom = 6.dp)
                            )

                            // Animated Gradient + Visualizer Stage
                            Box(
                                modifier = Modifier.fillMaxWidth().height(270.dp)
                                    .clip(RoundedCornerShape(36.dp))
                            ) {
                                Canvas(Modifier.fillMaxSize()) {
                                    val c1 = Color.hsl((285f + gradShift * 45f) % 360f, 0.78f, 0.56f)
                                    val c2 = Color.hsl((250f - gradShift * 35f + 360f) % 360f, 0.72f, 0.34f)
                                    drawRect(
                                        Brush.linearGradient(
                                            listOf(c1, c2),
                                            start = Offset(size.width * gradShift, 0f),
                                            end = Offset(size.width * (1f - gradShift), size.height)
                                        )
                                    )
                                    if (vizMode == 0) { // Спектр
                                        val count = 26
                                        val gap = 6f
                                        val totalW = size.width * 0.78f
                                        val startX = (size.width - totalW) / 2f
                                        val bw = (totalW - gap * (count - 1)) / count
                                        for (i in 0 until count) {
                                            val raw = if (isPlaying) abs(sin(phase * 2f + i * 0.48f)) else 0.14f
                                            val bh = (18f + raw * size.height * 0.46f)
                                            drawRoundRect(
                                                color = Color.White.copy(alpha = 0.35f + raw * 0.55f),
                                                topLeft = Offset(startX + i * (bw + gap), size.height / 2f - bh / 2f),
                                                size = Size(bw, bh),
                                                cornerRadius = CornerRadius(999f, 999f)
                                            )
                                        }
                                    } else if (vizMode == 1) { // Волна
                                        val path = Path()
                                        val steps = 48
                                        for (i in 0..steps) {
                                            val x = (i.toFloat() / steps) * size.width * 0.86f + size.width * 0.07f
                                            val amp = if (isPlaying) size.height * 0.18f else size.height * 0.03f
                                            val y = size.height / 2f + sin(i * 0.32f + phase * 2f) * amp
                                            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                                        }
                                        drawPath(path, Color.White.copy(alpha = 0.9f), style = Stroke(7f, cap = StrokeCap.Round))
                                    } else if (vizMode == 2) { // Аура
                                        val base = size.minDimension * 0.18f
                                        val pulse = if (isPlaying) abs(sin(phase * 1.5f)) * 42f else 6f
                                        repeat(3) { r ->
                                            drawCircle(
                                                color = Color.White.copy(alpha = 0.55f - r * 0.15f),
                                                radius = base + r * 36f + pulse,
                                                style = Stroke(width = 6f - r * 1.2f)
                                            )
                                        }
                                    }
                                }

                                // Floating quality badge
                                Surface(
                                    shape = CircleShape,
                                    color = Color.Black.copy(alpha = 0.45f),
                                    modifier = Modifier.align(Alignment.TopEnd).padding(14.dp)
                                ) {
                                    Text(
                                        tr?.qualityLabel ?: "LDAC · 24/96",
                                        color = Color.White,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }

                                // Visualizer switcher pill
                                Surface(
                                    shape = CircleShape,
                                    color = Color.Black.copy(alpha = 0.42f),
                                    modifier = Modifier.align(Alignment.BottomCenter).padding(12.dp)
                                ) {
                                    Row(Modifier.padding(4.dp), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                        listOf("Спектр", "Волна", "Аура", "Выкл").forEachIndexed { i, title ->
                                            val sel = vizMode == i
                                            Box(
                                                Modifier.clip(CircleShape)
                                                    .background(if (sel) MaterialTheme.colorScheme.primary else Color.Transparent)
                                                    .clickable { vizMode = i; tapHaptic() }
                                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                                            ) {
                                                Text(title, fontSize = 10.sp, fontWeight = FontWeight.Bold,
                                                    color = if (sel) MaterialTheme.colorScheme.onPrimary else Color.White)
                                            }
                                        }
                                    }
                                }
                            }

                            Spacer(Modifier.height(14.dp))
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(tr?.title ?: "Выбери трек во вкладке «Треки»", fontSize = 21.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(tr?.artist ?: "MP3 · FLAC · WAV · AAC · OGG", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                                }
                                if (tr != null) {
                                    val fav = tr.id in favIds
                                    IconButton(
                                        onClick = {
                                            favIds = if (fav) favIds - tr.id else favIds + tr.id
                                            tapHaptic(strong = true)
                                        },
                                        modifier = Modifier.clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer)
                                    ) {
                                        Icon(if (fav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder, null,
                                            tint = if (fav) Color(0xFFFF4D80) else MaterialTheme.colorScheme.onPrimaryContainer)
                                    }
                                }
                            }

                            Spacer(Modifier.height(10.dp))
                            // Wavy Material You Seekbar
                            val progress = (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
                            val primaryColor = MaterialTheme.colorScheme.primary
                            val trackColor = MaterialTheme.colorScheme.surfaceVariant
                            Canvas(
                                Modifier.fillMaxWidth().height(34.dp).pointerInput(durationMs) {
                                    detectTapGestures { offset ->
                                        val r = (offset.x / size.width).coerceIn(0f, 1f)
                                        player.seekTo((r * durationMs).toLong())
                                        positionMs = (r * durationMs).toLong()
                                        tapHaptic()
                                    }
                                }.pointerInput(durationMs) {
                                    detectHorizontalDragGestures { change, _ ->
                                        val r = (change.position.x / size.width).coerceIn(0f, 1f)
                                        player.seekTo((r * durationMs).toLong())
                                        positionMs = (r * durationMs).toLong()
                                    }
                                }
                            ) {
                                val midY = size.height / 2f
                                val knobX = 14f + (size.width - 28f) * progress
                                drawLine(trackColor, Offset(knobX, midY), Offset(size.width - 14f, midY), strokeWidth = 10f, cap = StrokeCap.Round)
                                val wp = Path()
                                val amp = if (isPlaying) 10f else 0f
                                var x = 14f
                                var first = true
                                while (x <= knobX) {
                                    val y = midY + sin((x * 0.08f) - phase * 2.5f) * amp
                                    if (first) { wp.moveTo(x, y); first = false } else wp.lineTo(x, y)
                                    x += 4f
                                }
                                drawPath(wp, primaryColor, style = Stroke(10f, cap = StrokeCap.Round))
                                drawRoundRect(primaryColor, topLeft = Offset(knobX - 5f, midY - 22f), size = Size(10f, 44f), cornerRadius = CornerRadius(999f, 999f))
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(formatTime(positionMs), fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(formatTime(durationMs), fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }

                            Spacer(Modifier.height(10.dp))
                            // Connected Expressive Transport
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { shuffleOn = !shuffleOn; tapHaptic() },
                                    modifier = Modifier.size(46.dp).clip(CircleShape)
                                        .background(if (shuffleOn) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant)
                                ) { Icon(Icons.Rounded.Shuffle, null) }

                                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surfaceVariant) {
                                    Row(Modifier.padding(5.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        IconButton(onClick = { playPrev() }) { Icon(Icons.Rounded.SkipPrevious, null, modifier = Modifier.size(30.dp)) }
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier.size(width = 72.dp, height = 58.dp)
                                                .clip(RoundedCornerShape(if (isPlaying) 32.dp else 22.dp))
                                                .background(MaterialTheme.colorScheme.primary)
                                                .clickable {
                                                    if (currentTrack == null && tracks.isNotEmpty()) playTrack(tracks.first())
                                                    else if (player.isPlaying) player.pause() else player.play()
                                                    tapHaptic(strong = true)
                                                }
                                        ) {
                                            Icon(if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, null,
                                                tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(34.dp))
                                        }
                                        IconButton(onClick = { playNext() }) { Icon(Icons.Rounded.SkipNext, null, modifier = Modifier.size(30.dp)) }
                                    }
                                }

                                IconButton(
                                    onClick = {
                                        repeatOn = !repeatOn
                                        player.repeatMode = if (repeatOn) Player.REPEAT_MODE_ONE else Player.REPEAT_MODE_OFF
                                        tapHaptic()
                                    },
                                    modifier = Modifier.size(46.dp).clip(CircleShape)
                                        .background(if (repeatOn) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant)
                                ) { Icon(Icons.Rounded.Repeat, null) }
                            }

                            Spacer(Modifier.height(12.dp))
                            // 3 quick spec cards
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(
                                    "ДВИЖОК" to "Harmonia DSP",
                                    "EQ" to (if (bypassAll) "Bypass" else activePreset.name.substringBefore(" ")),
                                    "УСТРОЙСТВО" to friendlyDeviceName().substringAfter(" ")
                                ).forEach { (k, v) ->
                                    Surface(
                                        shape = RoundedCornerShape(18.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        modifier = Modifier.weight(1f).clickable { tab = 2; tapHaptic() }
                                    ) {
                                        Column(Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(k, fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
                                            Text(v, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // TRACKS SCREEN
                    1 -> {
                        Row(Modifier.fillMaxWidth().padding(bottom = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            FilterChip(selected = !showFavOnly, onClick = { showFavOnly = false; tapHaptic() }, label = { Text("Все (${tracks.size})") })
                            FilterChip(selected = showFavOnly, onClick = { showFavOnly = true; tapHaptic() }, label = { Text("♥ Избранное (${favIds.size})") })
                            Spacer(Modifier.weight(1f))
                            TextButton(onClick = { tracks = scanLocalMusic(context); tapHaptic() }) { Text("Автопоиск") }
                        }
                        val list = if (showFavOnly) tracks.filter { it.id in favIds } else tracks
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(list, key = { it.id }) { t ->
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = if (t.id == currentTrack?.id) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier.fillMaxWidth().clickable { playTrack(t); tab = 0 }
                                ) {
                                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Column(Modifier.weight(1f)) {
                                            Text(t.title + if (t.id in favIds) " ♥" else "", fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Text(t.artist, fontSize = 12.sp, maxLines = 1)
                                        }
                                        Text(t.qualityLabel, fontSize = 10.sp, fontWeight = FontWeight.Bold,
                                            color = if (t.isLossless) Color(0xFF10B981) else MaterialTheme.colorScheme.primary)
                                    }
                                }
                            }
                        }
                    }

                    // OPTIONS: LIVE 6-BAND EQ + PRESETS + HAPTICS + COMPATIBILITY
                    2 -> {
                        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
                        val mem = ActivityManager.MemoryInfo().also { am.getMemoryInfo(it) }
                        val ramGb = (mem.totalMem / (1024L * 1024L * 1024L)).coerceAtLeast(1)
                        val freqs = listOf("85Hz", "135Hz", "280Hz", "2.1k", "4.8k", "10.5k")

                        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 16.dp)) {
                            item {
                                Surface(shape = RoundedCornerShape(22.dp), color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth()) {
                                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Column(Modifier.weight(1f)) {
                                            Text("Чистый тракт (Bypass)", fontWeight = FontWeight.Bold)
                                            Text("Отключает DynamicsProcessing DSP", fontSize = 12.sp)
                                        }
                                        Switch(checked = bypassAll, onCheckedChange = { bypassAll = it; tapHaptic(true) })
                                    }
                                }
                            }
                            item {
                                Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth()) {
                                    Column(Modifier.padding(16.dp)) {
                                        Text("6-полосный EQ (Live · DynamicsProcessing)", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                        Spacer(Modifier.height(8.dp))
                                        // Live EQ curve
                                        val eqColor = if (bypassAll) Color.Gray else MaterialTheme.colorScheme.primary
                                        Canvas(Modifier.fillMaxWidth().height(90.dp).clip(RoundedCornerShape(14.dp)).background(Color(0xFF0A0A10))) {
                                            val mid = size.height / 2f
                                            drawLine(Color.White.copy(0.14f), Offset(0f, mid), Offset(size.width, mid), 2f)
                                            val p = Path()
                                            customBands.forEachIndexed { i, db ->
                                                val x = (i + 0.5f) / customBands.size * size.width
                                                val y = mid - (db / 12f) * (size.height * 0.42f)
                                                if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
                                            }
                                            drawPath(p, eqColor, style = Stroke(5f, cap = StrokeCap.Round))
                                            customBands.forEachIndexed { i, db ->
                                                val x = (i + 0.5f) / customBands.size * size.width
                                                val y = mid - (db / 12f) * (size.height * 0.42f)
                                                drawCircle(eqColor, 8f, Offset(x, y))
                                            }
                                        }
                                        Spacer(Modifier.height(8.dp))
                                        customBands.forEachIndexed { idx, gain ->
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(freqs[idx], fontSize = 11.sp, modifier = Modifier.width(46.dp))
                                                Slider(
                                                    value = gain,
                                                    onValueChange = { v ->
                                                        customBands = customBands.toMutableList().also { it[idx] = v }
                                                    },
                                                    valueRange = -10f..10f,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                Text("%+.1f".format(gain), fontSize = 11.sp, modifier = Modifier.width(40.dp))
                                            }
                                        }
                                        Text("Preamp: %+.1f dB".format(customPreamp), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        Slider(value = customPreamp, onValueChange = { customPreamp = it }, valueRange = -8f..6f)
                                    }
                                }
                            }
                            item { Text("Профили устройств (No Root)", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary) }
                            items(DevicePresets.ALL) { preset ->
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = if (preset.id == activePreset.id) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier.fillMaxWidth().clickable {
                                        activePreset = preset
                                        customBands = preset.bandGains.toList()
                                        customPreamp = preset.preampDb
                                        bypassAll = false
                                        tapHaptic(true)
                                    }
                                ) {
                                    Column(Modifier.padding(14.dp)) {
                                        Text(preset.name, fontWeight = FontWeight.Bold)
                                        Text(preset.meta, fontSize = 12.sp)
                                    }
                                }
                            }
                            item {
                                Text("Тактильный отклик (S21 Ultra)", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf("Выкл" to 0L, "Мягк." to 12L, "Баланс" to 20L, "Средн." to 32L).forEach { (label, ms) ->
                                        FilterChip(selected = hapticMs == ms, onClick = { hapticMs = ms; vibratePulse(context, ms) }, label = { Text(label) })
                                    }
                                }
                            }
                            item {
                                Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth()) {
                                    Column(Modifier.padding(14.dp)) {
                                        Text("Режим совместимости", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                        Text("Устройство: ${friendlyDeviceName()}", fontSize = 12.sp)
                                        Text("Android ${Build.VERSION.RELEASE} (SDK ${Build.VERSION.SDK_INT}) · RAM ~${ramGb} GB", fontSize = 12.sp)
                                        Text("DSP: DynamicsProcessing (No Root)", fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }

                    // ABOUT
                    3 -> {
                        Surface(shape = RoundedCornerShape(28.dp), color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Harmonia for S21U", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                                Spacer(Modifier.height(6.dp))
                                Text("От Avxiid (by Helium & Gemini)", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.height(6.dp))
                                Text("Полностью бесплатный нативный аудиоплеер · 120 Hz Material 3 · Media3 · DynamicsProcessing", fontSize = 12.sp)
                                Spacer(Modifier.height(14.dp))
                                Button(onClick = {
                                    tapHaptic()
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://instagram.com/avxiid")))
                                }) {
                                    Text("Instagram @avxiid")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
