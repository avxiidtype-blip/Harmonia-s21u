package com.avxiid.harmonia

import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.Shader
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

/**
 * Cached 128x128 tileable photographic grain shader (~0% GPU overhead vs drawing hundreds of circles per frame).
 */
private object HarmoniaGrainCache {
    // Coarser 2x2 photographic matte grain tile (256x256) for tactile frosted glass feel
    private val tileBitmap: Bitmap by lazy {
        val size = 256
        val pixels = IntArray(size * size)
        val rng = Random(2026)
        var y = 0
        while (y < size) {
            var x = 0
            while (x < size) {
                val v = rng.nextInt(256)
                val a = rng.nextInt(32, 108)
                val px = (a shl 24) or (v shl 16) or (v shl 8) or v
                pixels[y * size + x] = px
                if (x + 1 < size) pixels[y * size + x + 1] = px
                if (y + 1 < size) pixels[(y + 1) * size + x] = px
                if (x + 1 < size && y + 1 < size) pixels[(y + 1) * size + x + 1] = px
                x += 2
            }
            y += 2
        }
        Bitmap.createBitmap(pixels, size, size, Bitmap.Config.ARGB_8888)
    }

    val brush: ShaderBrush by lazy {
        ShaderBrush(BitmapShader(tileBitmap, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT))
    }
}

@Composable
fun Modifier.matteGrainOverlay(intensity: Float, tintColor: Color): Modifier {
    val strength = intensity.coerceIn(0f, 1f)
    return this.drawWithContent {
        drawContent()
        if (strength > 0.02f) {
            drawRect(color = tintColor.copy(alpha = strength * 0.08f))
            drawRect(brush = HarmoniaGrainCache.brush, alpha = (strength * 0.34f).coerceIn(0f, 0.38f))
        }
    }
}

data class HarmoniaMotionProfile(
    val preset: AnimPreset,
    val blurMode: BlurMode,
    val blurDp: Float,
    val isExtreme: Boolean = false
) {
    val effectiveBlurDp: Float = (blurDp * blurMode.mult).coerceIn(0f, 44f)
    val navBlurPeakDp: Float = if (effectiveBlurDp <= 0.1f) 0f else (effectiveBlurDp * if (isExtreme) 0.72f else 0.42f).coerceIn(0f, if (isExtreme) 20f else 12f)
    val glassAlpha: Float = when (blurMode) {
        BlurMode.CRISP -> 0.78f
        BlurMode.SOFT -> 0.56f
        BlurMode.LIQUID -> 0.42f
    }
    val hazeNoiseFactor: Float = when (blurMode) {
        BlurMode.CRISP -> 0.14f
        BlurMode.SOFT -> 0.24f
        BlurMode.LIQUID -> 0.34f
    }
    val durationMs: Int = preset.durationMs
    private val usesTween: Boolean = preset == AnimPreset.SMOOTH || preset == AnimPreset.GLIDE || preset == AnimPreset.REDUCED

    val tabScaleInSpec: FiniteAnimationSpec<Float> = when {
        isExtreme -> spring(dampingRatio = 0.42f, stiffness = 270f)
        usesTween -> tween(durationMillis = preset.durationMs, easing = FastOutSlowInEasing)
        else -> spring(dampingRatio = preset.dampingRatio.coerceIn(0.55f, 1f), stiffness = preset.stiffness)
    }
    val tabScaleOutSpec: FiniteAnimationSpec<Float> = tween(
        durationMillis = (preset.durationMs * 0.62f).toInt().coerceIn(80, 320),
        easing = FastOutSlowInEasing
    )
    val fadeInSpec: FiniteAnimationSpec<Float> = tween(
        durationMillis = (preset.durationMs * 0.75f).toInt().coerceIn(80, 380),
        easing = FastOutSlowInEasing
    )
    val fadeOutSpec: FiniteAnimationSpec<Float> = tween(
        durationMillis = (preset.durationMs * 0.48f).toInt().coerceIn(60, 220),
        easing = FastOutSlowInEasing
    )
    val searchExpandSpec: FiniteAnimationSpec<IntSize> = tween(
        durationMillis = (preset.durationMs * 0.88f).toInt().coerceIn(90, 420),
        easing = FastOutSlowInEasing
    )
    val searchCollapseSpec: FiniteAnimationSpec<IntSize> = tween(
        durationMillis = (preset.durationMs * 0.68f).toInt().coerceIn(80, 320),
        easing = FastOutSlowInEasing
    )
    val sortOpenSpec: FiniteAnimationSpec<Float> = when {
        isExtreme -> spring(dampingRatio = 0.44f, stiffness = 310f)
        usesTween -> tween(durationMillis = preset.durationMs, easing = FastOutSlowInEasing)
        else -> spring(dampingRatio = preset.dampingRatio.coerceIn(0.68f, 1f), stiffness = preset.stiffness)
    }
    val sortCloseSpec: FiniteAnimationSpec<Float> = tween(
        durationMillis = (preset.durationMs * 0.65f).toInt().coerceIn(80, 300),
        easing = FastOutSlowInEasing
    )
    val navBlurOutSpec: FiniteAnimationSpec<Float> = tween(
        durationMillis = (preset.durationMs * 0.85f).toInt().coerceIn(100, 420),
        easing = FastOutSlowInEasing
    )
}

@Composable
fun rememberMotionProfile(preset: AnimPreset, blurMode: BlurMode, blurIntensity: Float, isExtreme: Boolean = false): HarmoniaMotionProfile =
    remember(preset, blurMode, blurIntensity, isExtreme) { HarmoniaMotionProfile(preset, blurMode, blurIntensity, isExtreme) }

@Composable
fun HarmoniaWaveformSlider(
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    defaultValue: Float,
    accent: Color,
    labelText: String = "",
    onValueChange: (Float) -> Unit,
    onResetHaptic: () -> Unit = {}
) {
    val span = (valueRange.endInclusive - valueRange.start).coerceAtLeast(0.0001f)
    val norm = ((value - valueRange.start) / span).coerceIn(0f, 1f)
    var dragging by remember { mutableStateOf(false) }
    var widthPx by remember { mutableFloatStateOf(1f) }
    val currentValue by rememberUpdatedState(value)
    val currentOnChange by rememberUpdatedState(onValueChange)
    val currentOnHaptic by rememberUpdatedState(onResetHaptic)

    val zoom by animateFloatAsState(if (dragging) 1.32f else 1f, spring(0.72f, 420f), label = "wf_zoom")
    val barCount = 30

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .onSizeChanged { widthPx = it.width.toFloat().coerceAtLeast(1f) }
            .pointerInput(valueRange, defaultValue) {
                detectTapGestures(
                    onDoubleTap = {
                        currentOnChange(defaultValue.coerceIn(valueRange.start, valueRange.endInclusive))
                        currentOnHaptic()
                    },
                    onTap = { off ->
                        val f = (off.x / widthPx).coerceIn(0f, 1f)
                        currentOnChange(valueRange.start + f * span)
                    }
                )
            }
            .pointerInput(valueRange) {
                detectHorizontalDragGestures(
                    onDragStart = { dragging = true },
                    onDragEnd = { dragging = false },
                    onDragCancel = { dragging = false },
                    onHorizontalDrag = { change, dragAmount ->
                        change.consume()
                        val delta = (dragAmount / widthPx) * span * 0.78f
                        currentOnChange((currentValue + delta).coerceIn(valueRange.start, valueRange.endInclusive))
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxWidth().height(34.dp)) {
            val midY = size.height / 2f; val gap = 4.5f
            val bw = ((size.width - gap * (barCount - 1)) / barCount).coerceAtLeast(3.5f)
            val activeX = size.width * norm
            for (i in 0 until barCount) {
                val t = i / (barCount - 1f); val cx = i * (bw + gap) + bw / 2f
                val dist = abs(cx - activeX) / (size.width * 0.16f).coerceAtLeast(1f)
                val localBoost = if (dragging && dist < 1f) (1f - dist) * 0.34f else 0f
                val shapeH = 0.36f + 0.44f * abs(sin(i * 0.58f + 0.4f))
                val bh = (size.height * (shapeH * zoom + localBoost)).coerceIn(8f, size.height * 1.15f)
                drawRoundRect(if (t <= norm + 0.005f) accent else accent.copy(0.22f), Offset(i * (bw + gap), midY - bh / 2f), Size(bw, bh), CornerRadius(bw / 2f, bw / 2f))
            }
            val thumbH = size.height * if (dragging) 1.12f else 0.92f
            drawRoundRect(accent, Offset((activeX - 3.5f).coerceIn(0f, size.width - 7f), midY - thumbH / 2f), Size(7f, thumbH), CornerRadius(3.5f, 3.5f))
        }

        if (dragging && labelText.isNotEmpty()) {
            val xOff = ((widthPx * norm) - 44f).coerceIn(4f, (widthPx - 88f).coerceAtLeast(4f)).roundToInt()
            Surface(shape = CircleShape, color = accent, modifier = Modifier.align(Alignment.TopStart).offset { IntOffset(xOff, -24) }) {
                Text(labelText, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
            }
        }
    }
}

// LTPO-friendly: infinite wave sleeps completely when active == false
@Composable
fun HarmoniaEngineWaveBanner(accent: Color, active: Boolean) {
    val phase = if (active) {
        rememberInfiniteTransition(label = "harmonia_engine_orb")
            .animateFloat(0f, (2.0 * PI).toFloat(), infiniteRepeatable(tween(3600, easing = LinearEasing), RepeatMode.Restart), label = "engine_phase").value
    } else 0.7f
    val surfaceBg = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
    val borderCol = accent.copy(alpha = if (active) 0.30f else 0.14f)
    val mutedCol = MaterialTheme.colorScheme.onSurfaceVariant

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(92.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(Brush.horizontalGradient(listOf(surfaceBg, accent.copy(alpha = if (active) 0.14f else 0.05f), surfaceBg)))
            .border(1.dp, borderCol, RoundedCornerShape(22.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width; val h = size.height; val midY = h / 2f
            val baseColor = if (active) accent else mutedCol; val ampScale = if (active) 1f else 0.42f
            val glowX = w * (0.5f + 0.24f * cos(phase.toDouble()).toFloat())
            drawCircle(Brush.radialGradient(listOf(baseColor.copy(alpha = if (active) 0.26f else 0.08f), Color.Transparent), Offset(glowX, midY), h * 1.1f), h * 1.1f, Offset(glowX, midY))
            for (wv in 0..2) {
                val path = Path(); val freq = 1.6f + wv * 0.55f
                val amp = (h * (0.28f - wv * 0.05f)) * ampScale
                val alpha = (if (active) 0.85f - wv * 0.24f else 0.36f - wv * 0.08f).coerceIn(0.08f, 1f)
                val strokeW = (4.2f - wv * 1.0f).coerceAtLeast(1.8f)
                for (i in 0..64) {
                    val t = i / 64f; val env = sin(t * PI).toFloat()
                    val y = midY + sin((t * freq * 2.0 * PI) + phase * (wv + 1) + wv * 1.15f).toFloat() * amp * env
                    if (i == 0) path.moveTo(w * t, y) else path.lineTo(w * t, y)
                }
                drawPath(path, baseColor.copy(alpha = alpha), style = Stroke(strokeW, cap = StrokeCap.Round))
            }
            for (k in 0..2) {
                val angle = phase + k * (2f * PI.toFloat() / 3f)
                drawCircle(baseColor.copy(alpha = if (active) 0.90f else 0.32f), if (active) 4.8f else 3.2f, Offset(w * (0.5f + 0.30f * sin(angle.toDouble()).toFloat()), midY + cos((angle * 2f).toDouble()).toFloat() * (h * 0.16f * ampScale)))
            }
        }
    }
}

@Composable
fun HarmoniaMotionShowcaseBanner(accent: Color, preset: AnimPreset = AnimPreset.SPRING) {
    val ballPos = remember { Animatable(if (preset == AnimPreset.REDUCED) 0.5f else 0f) }

    LaunchedEffect(preset) {
        if (preset == AnimPreset.REDUCED) {
            ballPos.animateTo(0.5f, tween(110, easing = FastOutSlowInEasing))
            return@LaunchedEffect
        }
        ballPos.snapTo(0f)
        while (isActive) {
            val target = if (ballPos.value < 0.5f) 1f else 0f
            if (preset == AnimPreset.SMOOTH || preset == AnimPreset.GLIDE) {
                ballPos.animateTo(target, tween(preset.durationMs, easing = FastOutSlowInEasing))
            } else {
                ballPos.animateTo(target, spring(dampingRatio = preset.dampingRatio, stiffness = preset.stiffness))
            }
            delay(380L)
        }
    }

    val trackCol = MaterialTheme.colorScheme.surfaceVariant.copy(0.65f)
    val labelCol = MaterialTheme.colorScheme.onSurfaceVariant

    Box(modifier = Modifier.fillMaxWidth().height(92.dp).clip(RoundedCornerShape(22.dp)).background(trackCol).border(1.dp, accent.copy(0.22f), RoundedCornerShape(22.dp)).padding(horizontal = 14.dp, vertical = 10.dp)) {
        Text(
            text = if (preset == AnimPreset.REDUCED) "${preset.label} • ${preset.durationMs}ms • minimal" else "${preset.label} • ${preset.durationMs}ms • d=${preset.dampingRatio}",
            style = MaterialTheme.typography.labelSmall,
            color = labelCol,
            modifier = Modifier.align(Alignment.TopStart)
        )
        Canvas(modifier = Modifier.fillMaxSize().padding(top = 14.dp)) {
            val midY = size.height / 2f; val pad = 28f; val span = (size.width - pad * 2f).coerceAtLeast(10f)
            val cx = (pad + span * ballPos.value).coerceIn(10f, size.width - 10f)
            drawLine(accent.copy(0.20f), Offset(pad, midY), Offset(size.width - pad, midY), 10f, StrokeCap.Round)
            drawLine(accent.copy(0.55f), Offset(pad, midY), Offset(cx, midY), 10f, StrokeCap.Round)
            drawCircle(accent.copy(0.24f), 26f, Offset(cx, midY))
            drawCircle(accent, 14f, Offset(cx, midY))
        }
    }
}
