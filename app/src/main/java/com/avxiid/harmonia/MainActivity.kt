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
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import kotlinx.coroutines.delay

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
                    surface = Color(0xFF0E0E13),
                    surfaceVariant = Color(0xFF1A1A22),
                    primary = Color(0xFFCBB6FF),
                    onPrimary = Color(0xFF1D0D40)
                )
            } else {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    dynamicLightColorScheme(this)
                } else {
                    lightColorScheme()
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
    val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    } ?: return
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        vibrator.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE))
    }
}

@Composable
fun HarmoniaApp(
    player: ExoPlayer,
    dspEngine: AudioDspEngine,
    oledDark: Boolean,
    onToggleTheme: () -> Unit
) {
    val context = LocalContext.current
    var tab by remember { mutableIntStateOf(0) }
    var tracks by remember { mutableStateOf<List<AudioTrack>>(emptyList()) }
    var currentTrack by remember { mutableStateOf<AudioTrack?>(null) }
    var isPlaying by remember { mutableStateOf(false) }
    var positionMs by remember { mutableLongStateOf(0L) }
    var durationMs by remember { mutableLongStateOf(1L) }
    var activePreset by remember { mutableStateOf(DevicePresets.S21U_WARM_BASS) }
    var bypassAll by remember { mutableStateOf(false) }
    var hapticMs by remember { mutableLongStateOf(10L) }
    var favIds by remember { mutableStateOf<Set<Long>>(emptySet()) }
    var showFavOnly by remember { mutableStateOf(false) }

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

    DisposableEffect(player) {
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) { isPlaying = playing }
            override fun onAudioSessionIdChanged(audioSessionId: Int) {
                dspEngine.attachToSession(audioSessionId, activePreset, bypassAll)
            }
        }
        player.addListener(listener)
        onDispose { player.removeListener(listener) }
    }

    LaunchedEffect(activePreset, bypassAll) {
        dspEngine.attachToSession(player.audioSessionId, activePreset, bypassAll)
    }

    LaunchedEffect(isPlaying) {
        while (isPlaying) {
            positionMs = player.currentPosition
            durationMs = player.duration.coerceAtLeast(1L)
            delay(250L)
        }
    }

    fun playTrack(track: AudioTrack) {
        currentTrack = track
        player.setMediaItem(MediaItem.fromUri(track.uri))
        player.prepare()
        player.play()
        vibratePulse(context, hapticMs)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                NavigationBarItem(selected = tab == 0, onClick = { tab = 0; vibratePulse(context, hapticMs) },
                    icon = { Icon(Icons.Rounded.MusicNote, null) }, label = { Text("Плеер") })
                NavigationBarItem(selected = tab == 1, onClick = { tab = 1; vibratePulse(context, hapticMs) },
                    icon = { Icon(Icons.Rounded.QueueMusic, null) }, label = { Text("Треки") })
                NavigationBarItem(selected = tab == 2, onClick = { tab = 2; vibratePulse(context, hapticMs) },
                    icon = { Icon(Icons.Rounded.Tune, null) }, label = { Text("Опции") })
                NavigationBarItem(selected = tab == 3, onClick = { tab = 3; vibratePulse(context, hapticMs) },
                    icon = { Icon(Icons.Rounded.Info, null) }, label = { Text("Инфо") })
            }
        }
    ) { pad ->
        Column(Modifier.fillMaxSize().padding(pad).padding(horizontal = 18.dp)) {
            Row(
                Modifier.fillMaxWidth().padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Harmonia for S21U", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                    Text("${friendlyDeviceName()} × ${activePreset.name.substringBefore(" (")}", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                }
                IconButton(onClick = { onToggleTheme(); vibratePulse(context, hapticMs) }) {
                    Icon(if (oledDark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode, null)
                }
            }

            when (tab) {
                0 -> {
                    val tr = currentTrack
                    Surface(
                        shape = RoundedCornerShape(30.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth().height(250.dp)
                    ) {
                        Column(
                            Modifier.fillMaxSize().padding(24.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Rounded.GraphicEq, null, modifier = Modifier.size(64.dp), tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.height(10.dp))
                            Text(tr?.qualityLabel ?: "READY · LOSSLESS ENGINE", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                    Spacer(Modifier.height(18.dp))
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(tr?.title ?: "Выбери трек во вкладке «Треки»", fontSize = 20.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(tr?.artist ?: "MP3 · FLAC · WAV · AAC · OGG", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                        }
                        if (tr != null) {
                            val fav = tr.id in favIds
                            IconButton(onClick = {
                                favIds = if (fav) favIds - tr.id else favIds + tr.id
                                vibratePulse(context, 18L)
                            }) {
                                Icon(if (fav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder, null, tint = if (fav) Color(0xFFFF5E8A) else MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Slider(
                        value = (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f),
                        onValueChange = { player.seekTo((it * durationMs).toLong()) }
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = {
                            val idx = tracks.indexOf(currentTrack)
                            if (idx > 0) playTrack(tracks[idx - 1])
                        }) { Icon(Icons.Rounded.SkipPrevious, null, modifier = Modifier.size(34.dp)) }

                        FloatingActionButton(
                            onClick = {
                                if (currentTrack == null && tracks.isNotEmpty()) playTrack(tracks.first())
                                else if (player.isPlaying) player.pause() else player.play()
                                vibratePulse(context, hapticMs)
                            },
                            shape = RoundedCornerShape(24.dp),
                            containerColor = MaterialTheme.colorScheme.primary
                        ) {
                            Icon(if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, null, modifier = Modifier.size(36.dp))
                        }

                        IconButton(onClick = {
                            val idx = tracks.indexOf(currentTrack)
                            if (idx >= 0 && idx + 1 < tracks.size) playTrack(tracks[idx + 1])
                        }) { Icon(Icons.Rounded.SkipNext, null, modifier = Modifier.size(34.dp)) }
                    }
                }

                1 -> {
                    Row(Modifier.fillMaxWidth().padding(bottom = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = !showFavOnly, onClick = { showFavOnly = false }, label = { Text("Все (${tracks.size})") })
                        FilterChip(selected = showFavOnly, onClick = { showFavOnly = true }, label = { Text("♥ Избранное (${favIds.size})") })
                        Spacer(Modifier.weight(1f))
                        TextButton(onClick = { tracks = scanLocalMusic(context); vibratePulse(context, hapticMs) }) { Text("Скан") }
                    }
                    val list = if (showFavOnly) tracks.filter { it.id in favIds } else tracks
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(list, key = { it.id }) { t ->
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = if (t.id == currentTrack?.id) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.fillMaxWidth().clickable { playTrack(t); tab = 0 }
                            ) {
                                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text(t.title, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(t.artist, fontSize = 12.sp, maxLines = 1)
                                    }
                                    Text(t.qualityLabel, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (t.isLossless) Color(0xFF34D399) else MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }
                }

                2 -> {
                    val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
                    val mem = ActivityManager.MemoryInfo().also { am.getMemoryInfo(it) }
                    val ramGb = (mem.totalMem / (1024L * 1024L * 1024L)).coerceAtLeast(1)

                    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        item {
                            Surface(shape = RoundedCornerShape(22.dp), color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth()) {
                                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text("Чистый тракт (Bypass)", fontWeight = FontWeight.Bold)
                                        Text("Отключает DynamicsProcessing DSP", fontSize = 12.sp)
                                    }
                                    Switch(checked = bypassAll, onCheckedChange = { bypassAll = it; vibratePulse(context, hapticMs) })
                                }
                            }
                        }
                        item { Text("Профили устройств (No Root)", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary) }
                        items(DevicePresets.ALL) { preset ->
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = if (preset.id == activePreset.id) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.fillMaxWidth().clickable { activePreset = preset; bypassAll = false; vibratePulse(context, hapticMs) }
                            ) {
                                Column(Modifier.padding(14.dp)) {
                                    Text(preset.name, fontWeight = FontWeight.Bold)
                                    Text(preset.meta, fontSize = 12.sp)
                                }
                            }
                        }
                        item {
                            Text("Тактильный отклик", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("Выкл" to 0L, "Мягк." to 8L, "Баланс" to 14L, "Средн." to 22L).forEach { (label, ms) ->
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

                3 -> {
                    Surface(shape = RoundedCornerShape(28.dp), color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Harmonia for S21U", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                            Spacer(Modifier.height(6.dp))
                            Text("От Avxiid (by Helium & Gemini)", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.height(6.dp))
                            Text("Полностью бесплатный нативный аудиоплеер (Material 3 · Media3 · DynamicsProcessing)", fontSize = 12.sp)
                            Spacer(Modifier.height(14.dp))
                            Button(onClick = {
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
