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
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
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
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.cos
import kotlin.math.sin

// UNTOUCHED favorite/unfavorite AGSL liquid wave shader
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
    blurMode: BlurMode,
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
    sheetProgressProvider: () -> Float,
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
    onDragEnd: () -> Unit,
    onSoftHaptic: () -> Unit = {},
    onPlayHaptic: () -> Unit = onSoftHaptic,
    audioSpecs: String? = null,
    keepScreenOn: Boolean = false,
    oledDimCovers: Boolean = false,
    invertWaveformSeek: Boolean = false,
    motionExtreme: Boolean = false
) {
    val scope = rememberCoroutineScope()
    val hostView = LocalView.current
    DisposableEffect(keepScreenOn) {
        if (keepScreenOn) hostView.keepScreenOn = true
        onDispose { if (keepScreenOn) hostView.keepScreenOn = false }
    }
    var realHeightPx by remember { mutableFloatStateOf(2000f) }
    var realWidthPx by remember { mutableFloatStateOf(1080f) }
    var rootTopLeftX by remember { mutableFloatStateOf(0f) }
    var rootTopLeftY by remember { mutableFloatStateOf(0f) }
    var heartNormX by remember { mutableFloatStateOf(0.84f) }
    var heartNormY by remember { mutableFloatStateOf(0.56f) }

    // LTPO-friendly: vinyl rotation only runs when VINYL style is visible AND playing!
    val vinylAngle = if (playerStyle == PlayerStyle.VINYL && isPlaying) {
        rememberInfiniteTransition(label = "vinyl").animateFloat(0f, 360f, infiniteRepeatable(tween(14000, easing = LinearEasing), RepeatMode.Restart), label = "vinyl_rot").value
    } else 0f
    val coverScale by animateFloatAsState(if (isPlaying) 1f else 0.94f, spring(0.78f, 320f), label = "cover_breath")

    val trackSwitchBlur = remember { Animatable(0f) }
    LaunchedEffect(track.id) { trackSwitchBlur.snapTo(1f); trackSwitchBlur.animateTo(0f, tween(340, easing = FastOutSlowInEasing)) }

    val pauseImpulse = remember { Animatable(0f) }
    val liquidWave = remember { Animatable(0f) }
    var liquidActive by remember { mutableStateOf(false) }
    var liquidRemoving by remember { mutableStateOf(false) }
    val heartExhale = remember { Animatable(1f) }

    val agslShader = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) { try { RuntimeShader(PLAYER_LIQUID_AGSL) } catch (_: Throwable) { null } } else null
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onSizeChanged { if (it.height > 0) realHeightPx = it.height.toFloat(); if (it.width > 0) realWidthPx = it.width.toFloat() }
            .onGloballyPositioned { c -> val p = c.positionInRoot(); rootTopLeftX = p.x; rootTopLeftY = p.y }
            .graphicsLayer {
                val p = sheetProgressProvider().coerceIn(0f, 1f)
                val collapse = (1f - p).coerceIn(0f, 1f)
                val imp = pauseImpulse.value
                transformOrigin = TransformOrigin(0.5f, 1f)
                scaleX = (0.92f + p * 0.08f) * (1f - imp * 0.015f)
                scaleY = (0.94f + p * 0.06f) * (1f - imp * 0.015f)
                translationY = collapse * realHeightPx * 0.84f
                alpha = ((p - 0.02f) / 0.24f).coerceIn(0f, 1f)
                shape = RoundedCornerShape((collapse * 28f).dp)
                clip = collapse > 0.005f

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && liquidActive && agslShader != null && size.width > 0f && size.height > 0f) {
                    agslShader.setFloatUniform("resolution", size.width, size.height)
                    agslShader.setFloatUniform("center", heartNormX.coerceIn(0.05f, 0.95f), heartNormY.coerceIn(0.05f, 0.95f))
                    agslShader.setFloatUniform("progress", liquidWave.value)
                    agslShader.setFloatUniform("strength", (if (liquidRemoving) 0.52f else 0.78f) * (blurIntensity / 22f) * blurMode.mult)
                    agslShader.setFloatUniform("radiusScale", 0.58f)
                    renderEffect = RenderEffect.createRuntimeShaderEffect(agslShader, "content").asComposeRenderEffect()
                } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    val morphWave = kotlin.math.sin((p * PI).toDouble()).toFloat()
                    val b = (morphWave * 14f + imp * 5.2f) * (blurIntensity / 22f) * blurMode.mult
                    renderEffect = if (blurIntensity > 0.1f && b > 0.35f) RenderEffect.createBlurEffect(b, b, Shader.TileMode.CLAMP).asComposeRenderEffect() else null
                }
            }
            .background(MaterialTheme.colorScheme.background)
            .pointerInput(Unit) { detectVerticalDragGestures(onVerticalDrag = { _, d -> onDragFraction(d / realHeightPx.coerceAtLeast(1f)) }, onDragEnd = { onDragEnd() }, onDragCancel = { onDragEnd() }) }
    ) {
        // Seamless looping matte grainy accent backdrop (never resets or jumps on play/pause)
        val bgPhase by rememberInfiniteTransition(label = "player_bg_orb").animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(tween(14000, easing = LinearEasing), RepeatMode.Restart),
            label = "player_bg_phase"
        )
        val bgIntensity by animateFloatAsState(
            targetValue = if (isPlaying) 1f else 0.58f,
            animationSpec = tween(1100, easing = FastOutSlowInEasing),
            label = "player_bg_intensity"
        )
        val baseBg = MaterialTheme.colorScheme.background
        Box(
            modifier = Modifier
                .fillMaxSize()
                .matteGrainOverlay(grainIntensity.coerceAtLeast(0.62f), MaterialTheme.colorScheme.surfaceVariant)
        ) {
            if ((playerStyle == PlayerStyle.FULL_BLEED || playerStyle == PlayerStyle.COMPACT) && bitmap != null) {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = 1.18f
                            scaleY = 1.18f
                            if (playerStyle == PlayerStyle.FULL_BLEED && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                renderEffect = RenderEffect.createBlurEffect(62f, 62f, Shader.TileMode.CLAMP).asComposeRenderEffect()
                            }
                        }
                )
                Box(modifier = Modifier.fillMaxSize().background(if (playerStyle == PlayerStyle.COMPACT) Brush.verticalGradient(listOf(Color.Transparent, baseBg.copy(alpha = 0.55f), baseBg.copy(alpha = 0.96f), baseBg)) else Brush.verticalGradient(listOf(baseBg.copy(alpha = 0.56f), baseBg.copy(alpha = 0.56f)))))
            }
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width; val h = size.height
                if (!((playerStyle == PlayerStyle.FULL_BLEED || playerStyle == PlayerStyle.COMPACT) && bitmap != null)) {
                    drawRect(baseBg)
                }
                val orbAlpha = if ((playerStyle == PlayerStyle.FULL_BLEED || playerStyle == PlayerStyle.COMPACT) && bitmap != null) 0.20f else 0.38f
                val c1 = Offset(w * (0.28f + 0.16f * cos(bgPhase)), h * (0.20f + 0.08f * sin(bgPhase)))
                val c2 = Offset(w * (0.76f - 0.15f * sin(bgPhase)), h * (0.70f - 0.10f * cos(bgPhase)))
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(accent.copy(alpha = orbAlpha * bgIntensity), Color.Transparent),
                        center = c1,
                        radius = w * 0.95f
                    ),
                    radius = w * 0.95f,
                    center = c1
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(accent.copy(alpha = orbAlpha * 0.72f * bgIntensity), Color.Transparent),
                        center = c2,
                        radius = w * 0.88f
                    ),
                    radius = w * 0.88f,
                    center = c2
                )
            }
        }
        Column(modifier = Modifier.fillMaxSize().statusBarsPadding(), horizontalAlignment = Alignment.CenterHorizontally) {
            Column(modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(modifier = Modifier.padding(top = 8.dp, bottom = 8.dp).width(46.dp).height(5.dp).clip(CircleShape).background(MaterialTheme.colorScheme.onSurfaceVariant.copy(0.4f)).clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onCollapse() })

                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 9.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        val leftName = if (isRealGalaxyS21Ultra()) "S21 Ultra" else friendlyDevice.take(12)
                        val rightName = if (outputProfile == OutputProfile.S21U_SPEAKERS) "Speakers" else outputProfile.label
                        Text("$leftName × $rightName", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                        Spacer(Modifier.width(10.dp))
                        Text(if (!audioSpecs.isNullOrBlank()) "${track.extension} · $audioSpecs" else "${track.extension} · ${track.qualityLabel}", style = MaterialTheme.typography.labelMedium, color = accent, maxLines = 1, softWrap = false)
                    }
                }

                if (playerStyle == PlayerStyle.COMPACT) Spacer(Modifier.weight(1f)) else Spacer(Modifier.height(12.dp))

                val artSizeMod = when (playerStyle) { PlayerStyle.FULL_BLEED -> Modifier.fillMaxWidth().aspectRatio(1.06f); PlayerStyle.COMPACT -> Modifier.size(200.dp); PlayerStyle.VINYL -> Modifier.size(252.dp); PlayerStyle.CLASSIC -> Modifier.fillMaxWidth().aspectRatio(1.12f) }

                Box(
                    modifier = artSizeMod.scale(coverScale).clip(if (playerStyle == PlayerStyle.VINYL) CircleShape else RoundedCornerShape(30.dp))
                        .graphicsLayer { if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) { val tb = trackSwitchBlur.value * 14f * blurMode.mult; renderEffect = if (blurIntensity > 0.1f && tb > 0.35f) RenderEffect.createBlurEffect(tb, tb, Shader.TileMode.CLAMP).asComposeRenderEffect() else null } }
                        .background(Brush.linearGradient(listOf(accent.copy(alpha = 0.26f), MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.92f)))),
                    contentAlignment = Alignment.Center
                ) {
                    AnimatedContent(targetState = Pair(track.id, bitmap), transitionSpec = { fadeIn(tween(260)) togetherWith fadeOut(tween(180)) }, label = "cover_swap") { (_, bmp) ->
                        if (bmp != null) Box(Modifier.fillMaxSize()) { Image(bmp.asImageBitmap(), track.title, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize().graphicsLayer { if (playerStyle == PlayerStyle.VINYL && isPlaying) rotationZ = vinylAngle }); if (oledDimCovers) Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.28f))) }
                        else if (visMode == VisualizerMode.OFF || playerStyle == PlayerStyle.VINYL) Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Canvas(modifier = Modifier.size(96.dp).graphicsLayer { if (playerStyle == PlayerStyle.VINYL && isPlaying) rotationZ = vinylAngle }) { val gap = size.width * 0.14f; val bw = (size.width - gap * 3) / 4f; val hs = floatArrayOf(0.42f, 0.96f, 0.68f, 0.36f); for (i in 0 until 4) { val h = size.height * hs[i]; drawRoundRect(accent.copy(alpha = 0.86f), Offset(i * (bw + gap), (size.height - h) / 2f), Size(bw, h), CornerRadius(bw / 2f, bw / 2f)) } } }
                    }

                    if (visMode != VisualizerMode.OFF && playerStyle != PlayerStyle.VINYL) {
                        val smoothBars = remember { FloatArray(12) { 0.08f } }
                        val latestFft by rememberUpdatedState(fftBars)
                        var visTick by remember { mutableIntStateOf(0) }
                        LaunchedEffect(isPlaying, visMode) {
                            while (isActive) {
                                var moving = false
                                withFrameNanos {
                                    val srcArr = latestFft
                                    for (i in 0 until 12) {
                                        val target = if (isPlaying && srcArr.isNotEmpty()) srcArr[(i * srcArr.size) / 12].coerceIn(0.08f, 1f) else 0.08f
                                        val rate = if (target > smoothBars[i]) 0.30f else 0.12f
                                        val next = smoothBars[i] + (target - smoothBars[i]) * rate
                                        if (kotlin.math.abs(next - smoothBars[i]) > 0.004f || next > 0.088f) moving = true
                                        smoothBars[i] = if (!isPlaying && next < 0.088f) 0.08f else next
                                    }
                                    visTick++
                                }
                                if (!isPlaying && !moving) break
                            }
                        }
                        Canvas(modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 20.dp)) {
                            val _vt = visTick
                            when (visMode) {
                                VisualizerMode.SPECTRUM -> { val count = 12; val step = size.width / count; for (i in 0 until count) { val v = smoothBars[i]; val bh = size.height * 0.44f * v; drawRoundRect(Color.White.copy(0.82f), Offset(i * step + step * 0.22f, size.height * 0.48f - bh / 2f), Size(step * 0.56f, bh), CornerRadius(12f, 12f)) } }
                                VisualizerMode.WAVE -> { val wp = visTick * 0.14f; val p = Path(); for (i in 0..48) { val t = i / 48f; val x = size.width * t; val env = sin(t * PI).toFloat(); val energy = smoothBars[(t * 11).toInt().coerceIn(0, 11)]; val amp = (14f + energy * 56f) * env; val y = size.height * 0.48f + sin(t * 11f + wp) * amp + sin(t * 6f - wp * 0.6f) * amp * 0.35f; if (i == 0) p.moveTo(x, y) else p.lineTo(x, y) }; drawPath(p, Color.White.copy(0.88f), style = Stroke(5.5f, cap = StrokeCap.Round)) }
                                VisualizerMode.AURA -> { var sum = 0f; for (v in smoothBars) sum += v; val avg = sum / 12f; drawCircle(Brush.radialGradient(listOf(accent.copy(0.42f + avg * 0.35f), Color.Transparent)), radius = size.minDimension * (0.28f + avg * 0.24f)) }
                                VisualizerMode.OFF -> Unit
                            }
                        }
                    }

                    if (playerStyle != PlayerStyle.VINYL && playerStyle != PlayerStyle.COMPACT) Surface(shape = CircleShape, color = Color.Black.copy(0.60f), modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 12.dp)) {
                        Row(modifier = Modifier.padding(4.dp)) {
                            VisualizerMode.entries.forEach { m ->
                                val active = m == visMode
                                Surface(onClick = { onSoftHaptic(); onVisModeChange(m) }, shape = CircleShape, color = if (active) accent else Color.Transparent) {
                                    Text(tr(lang, m.ru, m.uk, m.en), color = if (active) MaterialTheme.colorScheme.onPrimary else Color.White, style = MaterialTheme.typography.labelSmall, maxLines = 1, softWrap = false, modifier = Modifier.padding(horizontal = if (playerStyle == PlayerStyle.COMPACT) 8.dp else 12.dp, vertical = 6.dp))
                                }
                            }
                        }
                    }
                }


                if (playerStyle == PlayerStyle.COMPACT) {
                    Spacer(Modifier.height(10.dp))
                    Surface(shape = CircleShape, color = Color.Black.copy(0.54f)) {
                        Row(modifier = Modifier.padding(4.dp)) {
                            VisualizerMode.entries.forEach { m ->
                                val active = m == visMode
                                Surface(onClick = { onSoftHaptic(); onVisModeChange(m) }, shape = CircleShape, color = if (active) accent else Color.Transparent) {
                                    Text(tr(lang, m.ru, m.uk, m.en), color = if (active) MaterialTheme.colorScheme.onPrimary else Color.White, style = MaterialTheme.typography.labelSmall, maxLines = 1, softWrap = false, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(track.title, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onBackground, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Spacer(Modifier.height(2.dp))
                        Text(track.artist, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Spacer(Modifier.width(12.dp))
                    val heartScale by animateFloatAsState(if (isFavorite) 1.1f else 1f, spring(0.6f, 360f), label = "heart_scale")
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .onGloballyPositioned { c ->
                                val pos = c.positionInRoot()
                                val cx = (pos.x - rootTopLeftX) + c.size.width / 2f
                                val cy = (pos.y - rootTopLeftY) + c.size.height / 2f
                                if (realWidthPx > 1f && realHeightPx > 1f) {
                                    heartNormX = (cx / realWidthPx).coerceIn(0.05f, 0.95f)
                                    heartNormY = (cy / realHeightPx).coerceIn(0.05f, 0.95f)
                                }
                            }
                            .scale(heartScale * heartExhale.value)
                            .clip(CircleShape)
                            .background(if (isFavorite) accent.copy(0.24f) else MaterialTheme.colorScheme.surfaceVariant)
                            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                                val adding = !isFavorite
                                onToggleFavorite()
                                scope.launch {
                                    liquidRemoving = !adding; liquidActive = true
                                    if (adding) { liquidWave.snapTo(0f); liquidWave.animateTo(1f, tween(820, easing = FastOutSlowInEasing)) }
                                    else {
                                        launch { heartExhale.snapTo(1f); heartExhale.animateTo(0.76f, tween(240)); heartExhale.animateTo(1f, spring(0.6f, 260f)) }
                                        liquidWave.snapTo(1f); liquidWave.animateTo(0f, tween(1250, easing = FastOutSlowInEasing))
                                    }
                                    liquidActive = false; liquidWave.snapTo(0f)
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) { Icon(if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder, null, tint = if (isFavorite) accent else MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(24.dp)) }
                }

                Spacer(Modifier.height(8.dp))
                HarmoniaPrecisionSeekbar(positionProvider, durationMs, waveform, seekbarStyle, isPlaying, accent, onSeekTo, invertWaveformSeek = invertWaveformSeek)
                Spacer(Modifier.height(10.dp))

                TransportControls(
                    isPlaying, shuffleEnabled, repeatEnabled, buttonStyle, accent,
                    onTogglePlay = { onPlayHaptic(); onTogglePlay(); scope.launch { pauseImpulse.snapTo(1f); pauseImpulse.animateTo(0f, tween(300, easing = FastOutSlowInEasing)) } },
                    onNext, onPrev,
                    onToggleShuffle = { onSoftHaptic(); onToggleShuffle() },
                    onToggleRepeat = { onSoftHaptic(); onToggleRepeat() }
                )

                Spacer(Modifier.height(14.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    QuickSpecCard(Modifier.weight(1f).harmoniaPhysicalPress(motionExtreme), "ENGINE", if (outputProfile.isBeta) "${outputProfile.label}*" else "Harmonia", onSoftHaptic) { onQuickOpenSettings(SettingsSubpage.DEVICE_OUTPUT) }
                    QuickSpecCard(Modifier.weight(1f).harmoniaPhysicalPress(motionExtreme), "EQ", if (dspActive && warmBassEnabled) "Warm ON" else "Custom", onSoftHaptic) { onQuickOpenSettings(SettingsSubpage.AUDIO_EQ) }
                    QuickSpecCard(Modifier.weight(1f).harmoniaPhysicalPress(motionExtreme), "DEVICE", if (isRealGalaxyS21Ultra()) "S21 Ultra" else friendlyDevice.take(10), onSoftHaptic) { onQuickOpenSettings(SettingsSubpage.DEVICE_OUTPUT) }
                }
            }

            HarmoniaBottomNav(currentNavIndex, favCount, lang, grainIntensity, onSelectIndex = onSelectNavIndex)
        }
    }
}

@Composable
private fun QuickSpecCard(modifier: Modifier = Modifier, label: String, value: String, onSoftHaptic: () -> Unit, onClick: () -> Unit) {
    val scope = rememberCoroutineScope(); val pop = remember { Animatable(1f) }
    Box(
        modifier = modifier.scale(pop.value).clip(RoundedCornerShape(22.dp)).background(MaterialTheme.colorScheme.surfaceVariant)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                onSoftHaptic()
                onClick(); scope.launch { pop.animateTo(0.91f, tween(70)); pop.animateTo(1.0f, spring(0.62f, 420f)) }
            }.padding(vertical = 12.dp, horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(3.dp))
            Text(value, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun HarmoniaPrecisionSeekbar(positionProvider: () -> Long, durationMs: Long, waveform: FloatArray?, style: SeekbarStyle, isPlaying: Boolean, accent: Color, onSeekTo: (Long) -> Unit, invertWaveformSeek: Boolean = false) {
    val safeDur = durationMs.coerceAtLeast(1L)
    val latestProvider by rememberUpdatedState(positionProvider)
    var isDragging by remember { mutableStateOf(false) }; var dragProgress by remember { mutableFloatStateOf(0f) }
    var dragStartProg by remember { mutableFloatStateOf(0f) }; var dragAccumX by remember { mutableFloatStateOf(0f) }
    val zoom by animateFloatAsState(if (isDragging) 1f else 0f, spring(0.78f, 340f), label = "seek_zoom")

    // LTPO-friendly: wavy phase only runs when WAVY style is active AND music is playing!
    val wavePhase = if ((style == SeekbarStyle.WAVY || (style == SeekbarStyle.WAVEFORM && (waveform == null || waveform.isEmpty()))) && isPlaying) {
        rememberInfiniteTransition(label = "m3wave").animateFloat(0f, (2 * PI).toFloat(), infiniteRepeatable(tween(2200, easing = LinearEasing), RepeatMode.Restart), label = "m3phase").value
    } else 0f

    Column(modifier = Modifier.fillMaxWidth()) {
        Box(modifier = Modifier.fillMaxWidth().height(26.dp), contentAlignment = Alignment.Center) {
            if (zoom > 0.05f) {
                val bubbleMs = (dragProgress * safeDur).toLong()
                Surface(shape = CircleShape, color = accent, modifier = Modifier.alpha(zoom).scale(0.85f + zoom * 0.15f)) {
                    Text(formatTimeMs(bubbleMs, true), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp))
                }
            }
        }
        Box(modifier = Modifier.fillMaxWidth().height((44 + zoom * 14).dp).pointerInput(safeDur) {
            detectHorizontalDragGestures(
                onDragStart = { val p = (latestProvider().toFloat() / safeDur).coerceIn(0f, 1f); dragStartProg = p; dragProgress = p; dragAccumX = 0f; isDragging = true },
                onHorizontalDrag = { _, d -> val dir = if (invertWaveformSeek && style == SeekbarStyle.WAVEFORM) -1f else 1f; dragAccumX += d * dir; dragProgress = (dragStartProg + (dragAccumX / size.width.coerceAtLeast(1)) / (if (style == SeekbarStyle.WAVEFORM) 1.6f else 1f)).coerceIn(0f, 1f) },
                onDragEnd = { onSeekTo((dragProgress * safeDur).toLong()); isDragging = false },
                onDragCancel = { isDragging = false }
            )
        }) {
            // Read positionProvider() strictly in Canvas draw phase -> zero recomposition while playing!
            Canvas(modifier = Modifier.fillMaxSize()) {
                val displayProgress = if (isDragging) dragProgress else (latestProvider().toFloat() / safeDur).coerceIn(0f, 1f)
                val midY = size.height / 2f; val inactive = accent.copy(0.24f)
                when (style) {
                    SeekbarStyle.WAVEFORM -> {
                        val peaks = waveform
                        if (peaks != null && peaks.isNotEmpty()) {
                            val total = peaks.size; val barSpacing = (size.width / 54f) * (1f + zoom * 0.65f)
                            val barW = (barSpacing * 0.56f).coerceIn(4f, 11f); val halfBars = (size.width / barSpacing / 2f).toInt() + 2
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
                        } else {
                            val total = 44; val barSpacing = size.width / total; val barW = (barSpacing * 0.54f).coerceIn(3f, 8f)
                            for (i in 0 until total) {
                                val t = i / (total - 1f)
                                val shimmer = 0.22f + 0.32f * kotlin.math.abs(sin(t * 7.5f + wavePhase))
                                val h = size.height * shimmer
                                drawRoundRect(if (t <= displayProgress) accent.copy(0.75f) else inactive, Offset(i * barSpacing, midY - h / 2f), Size(barW, h), CornerRadius(barW / 2f, barW / 2f))
                            }
                        }
                    }
                    SeekbarStyle.WAVY -> drawWavyM3(displayProgress, wavePhase, accent, inactive)
                    SeekbarStyle.PILL -> { val h = 14f + zoom * 6f; drawRoundRect(inactive, Offset(0f, midY - h / 2f), Size(size.width, h), CornerRadius(h, h)); drawRoundRect(accent, Offset(0f, midY - h / 2f), Size(size.width * displayProgress, h), CornerRadius(h, h)); drawRoundRect(accent, Offset(size.width * displayProgress - 5f, midY - h - 8f), Size(10f, h * 2 + 16f), CornerRadius(6f, 6f)) }
                    SeekbarStyle.THIN -> { drawLine(inactive, Offset(0f, midY), Offset(size.width, midY), 6f, StrokeCap.Round); drawLine(accent, Offset(0f, midY), Offset(size.width * displayProgress, midY), 6f, StrokeCap.Round); drawCircle(accent, 12f + zoom * 6f, Offset(size.width * displayProgress, midY)) }
                    SeekbarStyle.BLOCKS -> { val segs = 28; val gap = 6f; val sw = (size.width - gap * (segs - 1)) / segs; val h = 18f + zoom * 6f; for (i in 0 until segs) drawRoundRect(if ((i / segs.toFloat()) <= displayProgress) accent else inactive, Offset(i * (sw + gap), midY - h / 2f), Size(sw, h), CornerRadius(4f, 4f)) }
                    SeekbarStyle.DOTTED -> { val dots = 32; val step = size.width / (dots - 1); for (i in 0 until dots) { val active = (i / (dots - 1f)) <= displayProgress; drawCircle(if (active) accent else inactive, if (active) 6.5f + zoom * 2f else 5f, Offset(i * step, midY)) } }
                }
            }
        }
        var showRemaining by remember { mutableStateOf(false) }
        val labelMs = if (isDragging) (dragProgress * safeDur).toLong() else positionProvider().coerceIn(0L, safeDur)
        val rightTime = if (showRemaining) "-${formatTimeMs((safeDur - labelMs).coerceAtLeast(0L))}" else formatTimeMs(safeDur)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(formatTimeMs(labelMs), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                rightTime,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { showRemaining = !showRemaining }
            )
        }
    }
}

private fun DrawScope.drawWavyM3(progress: Float, phase: Float, activeColor: Color, inactiveColor: Color) {
    val midY = size.height / 2f; val splitX = size.width * progress; val path = Path()
    for (i in 0..72) { val x = splitX * (i / 72f); val y = midY + sin(x * 0.045f + phase) * 9f; if (i == 0) path.moveTo(x, y) else path.lineTo(x, y) }
    drawPath(path, activeColor, style = Stroke(8f, cap = StrokeCap.Round))
    drawLine(inactiveColor, Offset(splitX + 6f, midY), Offset(size.width, midY), 8f, StrokeCap.Round)
    drawRoundRect(activeColor, Offset(splitX - 4f, midY - 18f), Size(8f, 36f), CornerRadius(6f, 6f))
}

@Composable
private fun TransportControls(isPlaying: Boolean, shuffleEnabled: Boolean, repeatEnabled: Boolean, buttonStyle: ButtonStyle, accent: Color, onTogglePlay: () -> Unit, onNext: () -> Unit, onPrev: () -> Unit, onToggleShuffle: () -> Unit, onToggleRepeat: () -> Unit) {
    val scope = rememberCoroutineScope()
    val prevStretch = remember { Animatable(1f) }; val nextStretch = remember { Animatable(1f) }
    val shufPop = remember { Animatable(1f) }; val shufRot = remember { Animatable(0f) }
    val repPop = remember { Animatable(1f) }; val repRot = remember { Animatable(0f) }

    // LTPO-friendly: idle pulse only animates when Shuffle OR Repeat is actually enabled!
    val idlePulse = if (shuffleEnabled || repeatEnabled) {
        rememberInfiniteTransition(label = "btn_idle").animateFloat(1f, 1.07f, infiniteRepeatable(tween(1150, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "btn_pulse").value
    } else 1f

    val playShape: Shape = when (buttonStyle) { ButtonStyle.SOFT -> RoundedCornerShape(24.dp); ButtonStyle.SQUIRCLE -> RoundedCornerShape(18.dp); else -> CircleShape }
    val playBg = if (buttonStyle == ButtonStyle.OUTLINED || buttonStyle == ButtonStyle.MINIMAL) Color.Transparent else accent
    val playFg = if (buttonStyle == ButtonStyle.OUTLINED || buttonStyle == ButtonStyle.MINIMAL) accent else MaterialTheme.colorScheme.onPrimary

    fun firePrev() { onPrev(); scope.launch { prevStretch.animateTo(1.22f, tween(90)); prevStretch.animateTo(1f, spring(0.55f, 420f)) } }
    fun fireNext() { onNext(); scope.launch { nextStretch.animateTo(1.22f, tween(90)); nextStretch.animateTo(1f, spring(0.55f, 420f)) } }

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(48.dp).scale(shufPop.value * if (shuffleEnabled) idlePulse else 1f).clip(CircleShape).background(if (shuffleEnabled) accent.copy(0.22f) else MaterialTheme.colorScheme.surfaceVariant).clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
            onToggleShuffle(); scope.launch { launch { shufPop.animateTo(0.84f, tween(75)); shufPop.animateTo(1.12f, spring(0.52f, 420f)); shufPop.animateTo(1f, spring(0.75f, 360f)) }; shufRot.snapTo(0f); shufRot.animateTo(14f, tween(80)); shufRot.animateTo(-10f, tween(90)); shufRot.animateTo(0f, spring(0.6f, 360f)) }
        }, contentAlignment = Alignment.Center) { Icon(Icons.Rounded.Shuffle, null, tint = if (shuffleEnabled) accent else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.graphicsLayer { rotationZ = shufRot.value }) }

        val prevMod = Modifier.size(44.dp).graphicsLayer { scaleX = prevStretch.value; scaleY = 1f - (prevStretch.value - 1f) * 0.28f }
        val nextMod = Modifier.size(44.dp).graphicsLayer { scaleX = nextStretch.value; scaleY = 1f - (nextStretch.value - 1f) * 0.28f }
        val playBorderMod = if (buttonStyle == ButtonStyle.OUTLINED) Modifier.border(2.5.dp, accent, playShape) else Modifier

        if (buttonStyle == ButtonStyle.EXPRESSIVE) {
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surfaceVariant) {
                Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(modifier = prevMod.clip(CircleShape).background(MaterialTheme.colorScheme.surface).clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { firePrev() }, contentAlignment = Alignment.Center) { Icon(Icons.Rounded.SkipPrevious, null, tint = MaterialTheme.colorScheme.onSurface) }
                    Box(modifier = Modifier.size(64.dp).clip(playShape).background(playBg).clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onTogglePlay() }, contentAlignment = Alignment.Center) { Icon(if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, null, tint = playFg, modifier = Modifier.size(34.dp)) }
                    Box(modifier = nextMod.clip(CircleShape).background(MaterialTheme.colorScheme.surface).clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { fireNext() }, contentAlignment = Alignment.Center) { Icon(Icons.Rounded.SkipNext, null, tint = MaterialTheme.colorScheme.onSurface) }
                }
            }
        } else {
            Box(modifier = prevMod.clip(playShape).background(if (buttonStyle == ButtonStyle.MINIMAL) Color.Transparent else MaterialTheme.colorScheme.surfaceVariant).clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { firePrev() }, contentAlignment = Alignment.Center) { Icon(Icons.Rounded.SkipPrevious, null, tint = MaterialTheme.colorScheme.onSurface) }
            Box(modifier = Modifier.size(66.dp).clip(playShape).then(playBorderMod).background(playBg).clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onTogglePlay() }, contentAlignment = Alignment.Center) { Icon(if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, null, tint = playFg, modifier = Modifier.size(34.dp)) }
            Box(modifier = nextMod.clip(playShape).background(if (buttonStyle == ButtonStyle.MINIMAL) Color.Transparent else MaterialTheme.colorScheme.surfaceVariant).clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { fireNext() }, contentAlignment = Alignment.Center) { Icon(Icons.Rounded.SkipNext, null, tint = MaterialTheme.colorScheme.onSurface) }
        }

        Box(modifier = Modifier.size(48.dp).scale(repPop.value * if (repeatEnabled) idlePulse else 1f).clip(CircleShape).background(if (repeatEnabled) accent.copy(0.22f) else MaterialTheme.colorScheme.surfaceVariant).clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
            onToggleRepeat(); scope.launch { launch { repPop.animateTo(0.84f, tween(75)); repPop.animateTo(1.12f, spring(0.52f, 420f)); repPop.animateTo(1f, spring(0.75f, 360f)) }; repRot.animateTo(repRot.value + 360f, spring(0.78f, 300f)) }
        }, contentAlignment = Alignment.Center) { Icon(Icons.Rounded.Repeat, null, tint = if (repeatEnabled) accent else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.graphicsLayer { rotationZ = repRot.value }) }
    }
}
