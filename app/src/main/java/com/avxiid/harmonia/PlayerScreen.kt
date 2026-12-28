package com.avxiid.harmonia

import android.graphics.Bitmap
import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import android.graphics.Shader
import android.os.Build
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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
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
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

private const val PLAYER_LIQUID_AGSL = """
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

@Composable
fun FullPlayerScreen(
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
    blurIntensity: Float,
    grainIntensity: Float,
    sheetProgress: Float,
    currentNavIndex: Int,
    favCount: Int,
    onSelectNavIndex: (Int) -> Unit,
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
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val maxHeightPx = with(density) { 820.dp.toPx() }

    val vinylAngle by rememberInfiniteTransition(label = "vinyl").animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(14000, easing = LinearEasing), RepeatMode.Restart),
        label = "vinyl_rot"
    )
    val coverScale by animateFloatAsState(
        targetValue = if (isPlaying) 1f else 0.94f,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 320f),
        label = "cover_breath"
    )

    // Soft blur pulse ONLY on cover when track switches
    val trackSwitchBlur = remember { Animatable(0f) }
    LaunchedEffect(track.id) {
        trackSwitchBlur.snapTo(1f)
        trackSwitchBlur.animateTo(0f, tween(340, easing = FastOutSlowInEasing))
    }

    // Isolated Play/Pause glass impulse (never triggered by Next/Prev!)
    val pauseImpulse = remember { Animatable(0f) }

    // Isolated Favorite liquid wave (smooth fade on both ends, never leaks to TracksScreen!)
    val liquidWave = remember { Animatable(0f) }
    var liquidActive by remember { mutableStateOf(false) }
    var liquidRemoving by remember { mutableStateOf(false) }
    val heartExhale = remember { Animatable(1f) }

    val agslShader = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            try { RuntimeShader(PLAYER_LIQUID_AGSL) } catch (_: Throwable) { null }
        } else null
    }

    val collapseBlur = (1f - sheetProgress).coerceIn(0f, 1f)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                translationY = collapseBlur * maxHeightPx * 0.24f
                val imp = pauseImpulse.value
                val baseScale = (1f - collapseBlur * 0.05f) * (1f - imp * 0.015f)
                scaleX = baseScale
                scaleY = baseScale
                alpha = (sheetProgress * 1.15f).coerceIn(0f, 1f)

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && liquidActive && agslShader != null && size.width > 0f && size.height > 0f) {
                    agslShader.setFloatUniform("resolution", size.width, size.height)
                    agslShader.setFloatUniform("center", 0.84f, 0.56f)
                    agslShader.setFloatUniform("progress", liquidWave.value)
                    agslShader.setFloatUniform("strength", (if (liquidRemoving) 0.52f else 0.78f) * (blurIntensity / 22f).coerceIn(0.4f, 1.25f))
                    agslShader.setFloatUniform("radiusScale", 0.58f)
                    renderEffect = RenderEffect.createRuntimeShaderEffect(agslShader, "content").asComposeRenderEffect()
                } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    val b = (collapseBlur * 18f * (blurIntensity / 22f).coerceIn(0.4f, 1.3f)) + (imp * 5.8f * (blurIntensity / 22f))
                    renderEffect = if (b > 0.4f) RenderEffect.createBlurEffect(b, b, Shader.TileMode.CLAMP).asComposeRenderEffect() else null
                }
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
        Column(modifier = Modifier.fillMaxSize().statusBarsPadding(), horizontalAlignment = Alignment.CenterHorizontally) {
            Column(modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier.padding(top = 8.dp, bottom = 8.dp).width(46.dp).height(5.dp).clip(CircleShape)
                        .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)).clickable { onCollapse() }
                )

                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 9.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        val rightName = if (outputProfile == OutputProfile.S21U_SPEAKERS) "Speakers" else outputProfile.label
                        Text("$friendlyDevice × $rightName", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
                        Text("${track.extension} ·${track.qualityLabel}", style = MaterialTheme.typography.labelMedium, color = accent)
                    }
                }

                Spacer(Modifier.height(12.dp))

                val artSizeMod = when (playerStyle) {
                    PlayerStyle.FULL_BLEED -> Modifier.fillMaxWidth().aspectRatio(1.06f)
                    PlayerStyle.COMPACT -> Modifier.size(200.dp)
                    PlayerStyle.VINYL -> Modifier.size(252.dp)
                    PlayerStyle.CLASSIC -> Modifier.fillMaxWidth().aspectRatio(1.12f)
                }

                Box(
                    modifier = artSizeMod
                        .scale(coverScale)
                        .clip(if (playerStyle == PlayerStyle.VINYL) CircleShape else RoundedCornerShape(30.dp))
                        .graphicsLayer {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                val tb = trackSwitchBlur.value * 14f
                                renderEffect = if (tb > 0.35f) RenderEffect.createBlurEffect(tb, tb, Shader.TileMode.CLAMP).asComposeRenderEffect() else null
                            }
                        }
                        .background(Brush.linearGradient(listOf(Color(track.gradientColors.first), Color(track.gradientColors.second)))),
                    contentAlignment = Alignment.Center
                ) {
                    AnimatedContent(
                        targetState = Pair(track.id, bitmap),
                        transitionSpec = { fadeIn(tween(260)) togetherWith fadeOut(tween(180)) },
                        label = "cover_swap"
                    ) { (_, bmp) ->
                        if (bmp != null) {
                            Image(
                                bitmap = bmp.asImageBitmap(),
                                contentDescription = track.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize().graphicsLayer {
                                    if (playerStyle == PlayerStyle.VINYL && isPlaying) rotationZ = vinylAngle
                                }
                            )
                        } else {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text(
                                    text = track.initials,
                                    color = Color.White,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 62.sp,
                                    modifier = Modifier.graphicsLayer {
                                        if (playerStyle == PlayerStyle.VINYL && isPlaying) rotationZ = vinylAngle
                                    }
                                )
                            }
                        }
                    }

                    // Lightweight 12-bar Visualizer overlay (only drawn when user turns it on!)
                    if (visMode != VisualizerMode.OFF) {
                        Canvas(modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 20.dp)) {
                            when (visMode) {
                                VisualizerMode.SPECTRUM -> {
                                    val count = 12
                                    val step = size.width / count
                                    for (i in 0 until count) {
                                        val srcIdx = (i * fftBars.size) / count
                                        val v = if (isPlaying && fftBars.isNotEmpty()) fftBars[srcIdx].coerceAtLeast(0.08f) else 0.08f
                                        val bh = size.height * 0.42f * v
                                        drawRoundRect(
                                            color = Color.White.copy(alpha = 0.78f),
                                            topLeft = Offset(i * step + step * 0.22f, size.height * 0.52f - bh / 2f),
                                            size = Size(step * 0.56f, bh),
                                            cornerRadius = CornerRadius(12f, 12f)
                                        )
                                    }
                                }
                                VisualizerMode.WAVE -> {
                                    val path = Path()
                                    val count = 36
                                    for (i in 0..count) {
                                        val x = size.width * (i / count.toFloat())
                                        val amp = if (isPlaying && fftBars.isNotEmpty()) (fftBars[i % fftBars.size] * 36f + 10f) else 10f
                                        val y = size.height * 0.5f + sin(i * 0.45f) * amp
                                        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                                    }
                                    drawPath(path, color = Color.White.copy(0.85f), style = Stroke(width = 5f, cap = StrokeCap.Round))
                                }
                                VisualizerMode.AURA -> {
                                    val avg = if (isPlaying && fftBars.isNotEmpty()) fftBars.average().toFloat() else 0.1f
                                    drawCircle(
                                        brush = Brush.radialGradient(listOf(accent.copy(0.42f + avg * 0.35f), Color.Transparent)),
                                        radius = size.minDimension * (0.28f + avg * 0.24f)
                                    )
                                }
                                VisualizerMode.OFF -> Unit
                            }
                        }
                    }

                    Surface(shape = CircleShape, color = Color.Black.copy(0.60f), modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 12.dp)) {
                        Row(modifier = Modifier.padding(4.dp)) {
                            VisualizerMode.entries.forEach { m ->
                                val active = m == visMode
                                Surface(onClick = { onVisModeChange(m) }, shape = CircleShape, color = if (active) accent else Color.Transparent) {
                                    Text(tr(lang, m.ru, m.uk, m.en), color = if (active) MaterialTheme.colorScheme.onPrimary else Color.White, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(track.title, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onBackground, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Spacer(Modifier.height(2.dp))
                        Text(track.artist, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Spacer(Modifier.width(12.dp))
                    val heartScale by animateFloatAsState(if (isFavorite) 1.1f else 1f, spring(0.6f, 360f), label = "heart_scale")
                    Surface(
                        onClick = {
                            val adding = !isFavorite
                            onToggleFavorite()
                            scope.launch {
                                liquidRemoving = !adding
                                liquidActive = true
                                if (adding) {
                                    liquidWave.snapTo(0f)
                                    liquidWave.animateTo(1f, tween(820, easing = FastOutSlowInEasing))
                                } else {
                                    launch {
                                        heartExhale.snapTo(1f)
                                        heartExhale.animateTo(0.76f, tween(240))
                                        heartExhale.animateTo(1f, spring(0.6f, 260f))
                                    }
                                    liquidWave.snapTo(1f)
                                    liquidWave.animateTo(0f, tween(1250, easing = FastOutSlowInEasing))
                                }
                                liquidActive = false
                                liquidWave.snapTo(0f)
                            }
                        },
                        shape = CircleShape,
                        color = if (isFavorite) accent.copy(0.24f) else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.size(50.dp).scale(heartScale * heartExhale.value)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder, null, tint = if (isFavorite) accent else MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(24.dp))
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))

                HarmoniaPrecisionSeekbar(positionProvider, durationMs, waveform, seekbarStyle, isPlaying, accent, onSeekTo)

                Spacer(Modifier.height(10.dp))

                TransportControls(
                    isPlaying = isPlaying,
                    shuffleEnabled = shuffleEnabled,
                    repeatEnabled = repeatEnabled,
                    buttonStyle = buttonStyle,
                    accent = accent,
                    onTogglePlay = {
                        onTogglePlay()
                        scope.launch {
                            pauseImpulse.snapTo(1f)
                            pauseImpulse.animateTo(0f, tween(300, easing = FastOutSlowInEasing))
                        }
                    },
                    onNext = onNext,
                    onPrev = onPrev,
                    onToggleShuffle = onToggleShuffle,
                    onToggleRepeat = onToggleRepeat
                )

                Spacer(Modifier.height(14.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    QuickSpecCard(Modifier.weight(1f), "ENGINE", if (outputProfile.isBeta) "${outputProfile.label}*" else "Harmonia") { onQuickOpenSettings(SettingsSubpage.DEVICE_OUTPUT) }
                    QuickSpecCard(Modifier.weight(1f), "EQ", if (dspActive && warmBassEnabled) "Warm ON" else "Custom") { onQuickOpenSettings(SettingsSubpage.AUDIO_EQ) }
                    QuickSpecCard(Modifier.weight(1f), "DEVICE", "S21 Ultra") { onQuickOpenSettings(SettingsSubpage.DEVICE_OUTPUT) }
                }
            }

            HarmoniaBottomNav(currentNavIndex, favCount, lang, grainIntensity, onSelectNavIndex)
        }
    }
}

@Composable
private fun QuickSpecCard(modifier: Modifier = Modifier, label: String, value: String, onClick: () -> Unit) {
    Surface(onClick = onClick, shape = RoundedCornerShape(22.dp), color = MaterialTheme.colorScheme.surfaceVariant, modifier = modifier) {
        Column(modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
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

    val zoom by animateFloatAsState(if (isDragging) 1f else 0f, spring(0.78f, 340f), label = "seek_zoom")
    val displayProgress = if (isDragging) dragProgress else (latestPos.toFloat() / safeDur).coerceIn(0f, 1f)
    val displayMs = (displayProgress * safeDur).toLong()
    val wavePhase by rememberInfiniteTransition(label = "m3wave").animateFloat(0f, (2 * PI).toFloat(), infiniteRepeatable(tween(2200, easing = LinearEasing), RepeatMode.Restart), label = "m3phase")

    Column(modifier = Modifier.fillMaxWidth()) {
        Box(modifier = Modifier.fillMaxWidth().height(26.dp), contentAlignment = Alignment.Center) {
            if (zoom > 0.05f) {
                Surface(shape = CircleShape, color = accent, modifier = Modifier.alpha(zoom).scale(0.85f + zoom * 0.15f)) {
                    Text(formatTimeMs(displayMs, true), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp))
                }
            }
        }
        Box(
            modifier = Modifier.fillMaxWidth().height((44 + zoom * 14).dp).pointerInput(safeDur) {
                detectHorizontalDragGestures(
                    onDragStart = {
                        val p = (latestPos.toFloat() / safeDur).coerceIn(0f, 1f)
                        dragStartProg = p; dragProgress = p; dragAccumX = 0f; isDragging = true
                    },
                    onHorizontalDrag = { _, dragAmount ->
                        dragAccumX += dragAmount
                        val sensitivity = if (style == SeekbarStyle.WAVEFORM) 1.6f else 1.0f
                        dragProgress = (dragStartProg + (dragAccumX / size.width.coerceAtLeast(1)) / sensitivity).coerceIn(0f, 1f)
                    },
                    onDragEnd = { onSeekTo((dragProgress * safeDur).toLong()); isDragging = false },
                    onDragCancel = { isDragging = false }
                )
            }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val midY = size.height / 2f
                val inactive = accent.copy(0.24f)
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
                                    val h = peaks[barIdx].coerceIn(0.12f, 1f) * size.height * (0.72f + zoom * 0.2f)
                                    drawRoundRect(if (barIdx <= centerFloat) accent else inactive, Offset(x - barW / 2f, midY - h / 2f), Size(barW, h), CornerRadius(barW / 2f, barW / 2f))
                                }
                            }
                            drawRoundRect(accent, Offset(size.width / 2f - 2.5f, midY - size.height * 0.44f), Size(5f, size.height * 0.88f), CornerRadius(4f, 4f))
                        } else drawWavyM3(displayProgress, if (isPlaying) wavePhase else 0f, accent, inactive)
                    }
                    SeekbarStyle.WAVY -> drawWavyM3(displayProgress, if (isPlaying) wavePhase else 0f, accent, inactive)
                    SeekbarStyle.PILL -> {
                        val h = 14f + zoom * 6f
                        drawRoundRect(inactive, Offset(0f, midY - h / 2f), Size(size.width, h), CornerRadius(h, h))
                        drawRoundRect(accent, Offset(0f, midY - h / 2f), Size(size.width * displayProgress, h), CornerRadius(h, h))
                        drawRoundRect(accent, Offset(size.width * displayProgress - 5f, midY - h - 8f), Size(10f, h * 2 + 16f), CornerRadius(6f, 6f))
                    }
                    SeekbarStyle.THIN -> {
                        drawLine(inactive, Offset(0f, midY), Offset(size.width, midY), strokeWidth = 6f, cap = StrokeCap.Round)
                        drawLine(accent, Offset(0f, midY), Offset(size.width * displayProgress, midY), strokeWidth = 6f, cap = StrokeCap.Round)
                        drawCircle(accent, radius = 12f + zoom * 6f, center = Offset(size.width * displayProgress, midY))
                    }
                }
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(formatTimeMs(displayMs), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(formatTimeMs(safeDur), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

private fun DrawScope.drawWavyM3(progress: Float, phase: Float, activeColor: Color, inactiveColor: Color) {
    val midY = size.height / 2f
    val splitX = size.width * progress
    val path = Path()
    for (i in 0..72) {
        val x = splitX * (i / 72f)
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
    val scope = rememberCoroutineScope()
    val prevStretch = remember { Animatable(1f) }
    val nextStretch = remember { Animatable(1f) }
    val playShape = if (buttonStyle == ButtonStyle.SOFT) RoundedCornerShape(26.dp) else CircleShape

    fun firePrev() {
        onPrev()
        scope.launch {
            prevStretch.animateTo(1.22f, tween(90))
            prevStretch.animateTo(1f, spring(dampingRatio = 0.55f, stiffness = 420f))
        }
    }

    fun fireNext() {
        onNext()
        scope.launch {
            nextStretch.animateTo(1.22f, tween(90))
            nextStretch.animateTo(1f, spring(dampingRatio = 0.55f, stiffness = 420f))
        }
    }

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Surface(onClick = onToggleShuffle, shape = CircleShape, color = if (shuffleEnabled) accent.copy(0.22f) else MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.size(48.dp)) {
            Box(contentAlignment = Alignment.Center) { Icon(Icons.Rounded.Shuffle, null, tint = if (shuffleEnabled) accent else MaterialTheme.colorScheme.onSurfaceVariant) }
        }

        if (buttonStyle == ButtonStyle.EXPRESSIVE) {
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surfaceVariant) {
                Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(onClick = { firePrev() }, shape = CircleShape, color = MaterialTheme.colorScheme.surface, modifier = Modifier.size(44.dp).graphicsLayer { scaleX = prevStretch.value; scaleY = 1f - (prevStretch.value - 1f) * 0.28f }) {
                        Box(contentAlignment = Alignment.Center) { Icon(Icons.Rounded.SkipPrevious, null, tint = MaterialTheme.colorScheme.onSurface) }
                    }
                    Surface(onClick = onTogglePlay, shape = playShape, color = accent, modifier = Modifier.size(64.dp)) {
                        Box(contentAlignment = Alignment.Center) { Icon(if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(34.dp)) }
                    }
                    Surface(onClick = { fireNext() }, shape = CircleShape, color = MaterialTheme.colorScheme.surface, modifier = Modifier.size(44.dp).graphicsLayer { scaleX = nextStretch.value; scaleY = 1f - (nextStretch.value - 1f) * 0.28f }) {
                        Box(contentAlignment = Alignment.Center) { Icon(Icons.Rounded.SkipNext, null, tint = MaterialTheme.colorScheme.onSurface) }
                    }
                }
            }
        } else {
            Surface(onClick = { firePrev() }, shape = CircleShape, color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.size(46.dp).graphicsLayer { scaleX = prevStretch.value; scaleY = 1f - (prevStretch.value - 1f) * 0.28f }) {
                Box(contentAlignment = Alignment.Center) { Icon(Icons.Rounded.SkipPrevious, null, tint = MaterialTheme.colorScheme.onSurface) }
            }
            Surface(onClick = onTogglePlay, shape = playShape, color = accent, modifier = Modifier.size(66.dp)) {
                Box(contentAlignment = Alignment.Center) { Icon(if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(34.dp)) }
            }
            Surface(onClick = { fireNext() }, shape = CircleShape, color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.size(46.dp).graphicsLayer { scaleX = nextStretch.value; scaleY = 1f - (nextStretch.value - 1f) * 0.28f }) {
                Box(contentAlignment = Alignment.Center) { Icon(Icons.Rounded.SkipNext, null, tint = MaterialTheme.colorScheme.onSurface) }
            }
        }

        Surface(onClick = onToggleRepeat, shape = CircleShape, color = if (repeatEnabled) accent.copy(0.22f) else MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.size(48.dp)) {
            Box(contentAlignment = Alignment.Center) { Icon(Icons.Rounded.Repeat, null, tint = if (repeatEnabled) accent else MaterialTheme.colorScheme.onSurfaceVariant) }
        }
    }
}
