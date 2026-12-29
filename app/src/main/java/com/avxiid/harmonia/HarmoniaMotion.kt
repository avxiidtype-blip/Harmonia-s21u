package com.avxiid.harmonia

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Единый модуль физики, кривых и фирменных зацикленных анимаций Harmonia.
 */
object HarmoniaMotion {
    fun clamp01(value: Float): Float = value.coerceIn(0f, 1f)

    // Морф «Новые» -> мини-список (плавный, без резкого отскока за 1.0)
    val sortOpenSpec = spring<Float>(dampingRatio = 0.90f, stiffness = 310f)
    val sortCloseSpec = tween<Float>(durationMillis = 250, easing = FastOutSlowInEasing)

    // Плавное вытягивание строки поиска из лупы
    val searchExpandSpec = tween<Int>(durationMillis = 280, easing = FastOutSlowInEasing)
    val searchCollapseSpec = tween<Int>(durationMillis = 220, easing = FastOutSlowInEasing)

    // Переключение вкладок нижней панели
    val tabScaleInSpec = spring<Float>(dampingRatio = 0.86f, stiffness = 310f)
    val tabScaleOutSpec = tween<Float>(durationMillis = 210, easing = FastOutSlowInEasing)
    val tabFadeInSpec = tween<Float>(durationMillis = 260, easing = FastOutSlowInEasing)
    val tabFadeOutSpec = tween<Float>(durationMillis = 160, easing = FastOutSlowInEasing)

    // Импульс мягкого блюра при переключении вкладок
    val navBlurOutSpec = tween<Float>(durationMillis = 300, easing = FastOutSlowInEasing)
}

/**
 * Бесшовная зацикленная анимация для раздела Harmonia Engine:
 * три гармонических волны + плавные узлы резонанса.
 */
@Composable
fun HarmoniaEngineWaveBanner(accent: Color, active: Boolean) {
    val transition = rememberInfiniteTransition(label = "harmonia_engine_orb")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (active) 3600 else 6200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "engine_phase"
    )
    val surfaceBg = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
    val borderCol = accent.copy(alpha = if (active) 0.30f else 0.12f)
    val mutedCol = MaterialTheme.colorScheme.onSurfaceVariant

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(92.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(
                        surfaceBg,
                        accent.copy(alpha = if (active) 0.14f else 0.05f),
                        surfaceBg
                    )
                )
            )
            .border(1.dp, borderCol, RoundedCornerShape(22.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val midY = h / 2f
            val baseColor = if (active) accent else mutedCol
            val ampScale = if (active) 1f else 0.38f

            // Мягкое фоновое свечение
            val glowX = w * (0.5f + 0.24f * cos(phase.toDouble()).toFloat())
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(baseColor.copy(alpha = if (active) 0.26f else 0.08f), Color.Transparent),
                    center = Offset(glowX, midY),
                    radius = h * 1.1f
                ),
                radius = h * 1.1f,
                center = Offset(glowX, midY)
            )

            // Три гармонические волны (идеально бесшовный цикл 0..2π)
            val waves = 3
            val steps = 64
            for (wv in 0 until waves) {
                val path = Path()
                val freq = 1.6f + wv * 0.55f
                val speedMult = (wv + 1).toFloat()
                val phaseOffset = wv * 1.15f
                val amp = (h * (0.28f - wv * 0.05f)) * ampScale
                val alpha = (if (active) 0.85f - wv * 0.24f else 0.34f - wv * 0.08f).coerceIn(0.08f, 1f)
                val strokeW = (4.2f - wv * 1.0f).coerceAtLeast(1.8f)

                for (i in 0..steps) {
                    val t = i / steps.toFloat()
                    val x = w * t
                    val env = sin(t * PI).toFloat() // плавно сходит в ноль к краям
                    val y = midY + sin((t * freq * 2.0 * PI) + phase * speedMult + phaseOffset).toFloat() * amp * env
                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                drawPath(
                    path = path,
                    color = baseColor.copy(alpha = alpha),
                    style = Stroke(width = strokeW, cap = StrokeCap.Round)
                )
            }

            // Орбитальные точки резонанса
            for (k in 0..2) {
                val angle = phase + k * (2f * PI.toFloat() / 3f)
                val nx = w * (0.5f + 0.30f * sin(angle.toDouble()).toFloat())
                val ny = midY + cos((angle * 2f).toDouble()).toFloat() * (h * 0.16f * ampScale)
                drawCircle(
                    color = baseColor.copy(alpha = if (active) 0.90f else 0.30f),
                    radius = if (active) 4.8f else 3.0f,
                    center = Offset(nx, ny)
                )
            }
        }
    }
}
