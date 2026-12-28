package com.avxiid.harmonia

import android.graphics.Bitmap
import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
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
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun FullPlayerScreen(
    track: AudioTrack,
    bitmap: Bitmap?,
    waveform: FloatArray?,
    isPlaying: Boolean,
    isFavorite: Boolean,
    removePulse: Int,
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

    // Smooth extended exhale on unfavorite (no abrupt cutoff!)
    val removeScale = remember { Animatable(1f) }
    LaunchedEffect(removePulse) {
        if (removePulse > 0) {
            removeScale.snapTo(1f)
            removeScale.animateTo(0.76f, tween(260))
            removeScale.animateTo(1f, spring(dampingRatio = 0.62f, stiffness = 260f))
        }
    }

    val collapseBlur = (1f - sheetProgress).coerceIn(0f, 1f)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                translationY = collapseBlur * maxHeightPx * 0.24f
                scaleX = 1f - collapseBlur * 0.05f
                scaleY = 1f - collapseBlur * 0.05f
                alpha = (sheetProgress * 1.15f).coerceIn(0f, 1f)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    val b = collapseBlur * 18f * (blurIntensity / 22f).coerceIn(0.4f, 1.3f)
                    renderEffect = if (b > 0.4f) {
                        RenderEffect.createBlurEffect(b, b, Shader.TileMode.CLAMP).asComposeRenderEffect()
                    } else null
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .padding(top = 8.dp, bottom = 8.dp)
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
                            .padding(horizontal = 16.dp, vertical = 9.dp),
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
                            fontSize = 62.sp,
                            modifier = Modifier.graphicsLayer {
                                if (playerStyle == PlayerStyle.VINYL && isPlaying) rotationZ = vinylAngle
                            }
                        )
                    }

                    if (visMode != VisualizerMode.OFF) {
                        Canvas(modifier = Modifier.fillMaxSize().padding(18.dp)) {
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
                            .padding(bottom = 12.dp)
                    ) {
                        Row(modifier = Modifier.padding(4.dp)) {
                            VisualizerMode.entries.forEach { m ->
                                val active = m == visMode
                                Surface(
                                    onClick = { onVisModeChange(m) },
                                    shape = CircleShape,
                                    color = if (active) accent else Color.Transparent
                                ) {
                                    Text(
                                        text = tr(lang, m.ru, m.uk, m.en),
                                        color = Color.White,
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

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
                        targetValue = if (isFavorite) 1.1f else 1f,
                        animationSpec = spring(dampingRatio = 0.6f, stiffness = 360f),
                        label = "heart_scale"
                    )
                    Surface(
                        onClick = onToggleFavorite,
                        shape = CircleShape,
                        color = if (isFavorite) accent.copy(alpha = 0.24f) else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .size(50.dp)
                            .scale(heartScale * removeScale.value)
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

                Spacer(Modifier.height(8.dp))

                HarmoniaPrecisionSeekbar(
                    positionProvider = positionProvider,
                    durationMs = durationMs,
                    waveform = waveform,
                    style = seekbarStyle,
                    isPlaying = isPlaying,
                    accent = accent,
                    onSeekTo = onSeekTo
                )

                Spacer(Modifier.height(10.dp))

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

                Spacer(Modifier.height(14.dp))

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

            HarmoniaBottomNav(
                currentNavIndex = currentNavIndex,
                favCount = favCount,
                lang = lang,
                onSelectIndex = onSelectNavIndex
            )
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
                .height(26.dp),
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
                .height((44 + zoom * 14).dp)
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

private fun DrawScope.drawWavyM3(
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
                        modifier = Modifier.size(64.dp)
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
