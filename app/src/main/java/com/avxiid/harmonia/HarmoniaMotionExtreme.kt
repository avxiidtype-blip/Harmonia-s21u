package com.avxiid.harmonia

import android.app.Activity
import android.content.Context
import android.content.Intent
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
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Physical squash & stretch modifier for Harmonia Motion Extreme (runs strictly in GPU graphicsLayer).
 */
@Composable
fun Modifier.harmoniaPhysicalPress(enabled: Boolean): Modifier {
    if (!enabled) return this
    var pressed by remember { mutableStateOf(false) }
    val scaleX by animateFloatAsState(
        targetValue = if (pressed) 1.07f else 1f,
        animationSpec = spring(dampingRatio = 0.48f, stiffness = 520f),
        label = "ext_sx"
    )
    val scaleY by animateFloatAsState(
        targetValue = if (pressed) 0.90f else 1f,
        animationSpec = spring(dampingRatio = 0.48f, stiffness = 520f),
        label = "ext_sy"
    )
    return this
        .pointerInput(Unit) {
            detectTapGestures(
                onPress = {
                    pressed = true
                    tryAwaitRelease()
                    pressed = false
                }
            )
        }
        .graphicsLayer {
            this.scaleX = scaleX
            this.scaleY = scaleY
        }
}

/**
 * Dedicated live showcase preview for Harmonia Motion Extreme:
 * elastic squash-stretch orb, orbital light ring, and silky trailing wave.
 */
@Composable
fun HarmoniaMotionExtremeShowcase(accent: Color) {
    val ballPos = remember { Animatable(0f) }
    val squash = remember { Animatable(1f) }
    val haloPhase by rememberInfiniteTransition(label = "ext_halo").animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(2600, easing = LinearEasing), RepeatMode.Restart),
        label = "ext_halo_p"
    )

    LaunchedEffect(Unit) {
        while (isActive) {
            val target = if (ballPos.value < 0.5f) 1f else 0f
            squash.snapTo(1.38f)
            squash.animateTo(1f, spring(dampingRatio = 0.42f, stiffness = 280f))
            ballPos.animateTo(target, spring(dampingRatio = 0.48f, stiffness = 220f))
            squash.snapTo(0.76f)
            squash.animateTo(1f, spring(dampingRatio = 0.44f, stiffness = 300f))
            delay(360L)
        }
    }

    val surfaceBg = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(112.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.linearGradient(
                    listOf(surfaceBg, Color(0xFFEF4444).copy(alpha = 0.10f), accent.copy(alpha = 0.16f))
                )
            )
            .border(1.dp, Color(0xFFEF4444).copy(alpha = 0.35f), RoundedCornerShape(24.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.align(Alignment.TopStart)) {
            Icon(Icons.Rounded.Warning, null, tint = Color(0xFFEF4444), modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(5.dp))
            Text(
                text = "EXTREME • Squash & Stretch • Elastic Morph",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Canvas(modifier = Modifier.fillMaxSize().padding(top = 18.dp)) {
            val midY = size.height / 2f
            val pad = 32f
            val span = (size.width - pad * 2f).coerceAtLeast(10f)
            val cx = (pad + span * ballPos.value).coerceIn(14f, size.width - 14f)

            // Trailing elastic ribbon wave
            val wavePath = Path()
            for (i in 0..48) {
                val t = i / 48f
                val x = pad + span * t
                val env = sin(t * PI).toFloat()
                val y = midY + sin(t * 10f - haloPhase) * 14f * env
                if (i == 0) wavePath.moveTo(x, y) else wavePath.lineTo(x, y)
            }
            drawPath(
                wavePath,
                Brush.horizontalGradient(listOf(accent.copy(0.18f), accent.copy(0.65f), Color(0xFFEF4444).copy(0.45f))),
                style = Stroke(width = 5f, cap = StrokeCap.Round)
            )

            // Orbital shimmer dots
            for (k in 0..2) {
                val a = haloPhase + k * (2f * PI.toFloat() / 3f)
                val ox = cx + cos(a) * 30f
                val oy = midY + sin(a) * 18f
                drawCircle(accent.copy(alpha = 0.55f), 4.5f, Offset(ox, oy))
            }

            // Physical squash & stretch glowing sphere
            val sq = squash.value.coerceIn(0.70f, 1.45f)
            val rx = 20f * sq
            val ry = 20f / sq
            drawCircle(
                Brush.radialGradient(listOf(accent.copy(0.42f), Color.Transparent), Offset(cx, midY), 44f),
                radius = 44f,
                center = Offset(cx, midY)
            )
            drawOval(
                color = accent,
                topLeft = Offset(cx - rx, midY - ry),
                size = androidx.compose.ui.geometry.Size(rx * 2f, ry * 2f)
            )
            drawOval(
                color = Color.White.copy(alpha = 0.45f),
                topLeft = Offset(cx - rx * 0.45f, midY - ry * 0.55f),
                size = androidx.compose.ui.geometry.Size(rx * 0.55f, ry * 0.35f)
            )
        }
    }
}

/**
 * Polite instability warning dialog with 3-second countdown before enabling Motion Extreme + clean restart.
 */
@Composable
fun HarmoniaExtremeWarningDialog(
    lang: AppLang,
    accent: Color,
    onConfirmAndRestart: () -> Unit,
    onDismiss: () -> Unit
) {
    var secondsLeft by remember { mutableIntStateOf(3) }

    LaunchedEffect(Unit) {
        while (secondsLeft > 0) {
            delay(1000L)
            secondsLeft--
        }
    }

    val unlocked = secondsLeft == 0

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, dismissOnClickOutside = true)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .clip(RoundedCornerShape(30.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(1.5.dp, Color(0xFFEF4444).copy(alpha = 0.48f), RoundedCornerShape(30.dp))
                .padding(22.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFEF4444).copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Warning, null, tint = Color(0xFFEF4444), modifier = Modifier.size(30.dp))
                }

                Text(
                    text = tr(lang, "Harmonia Motion Extreme", "Harmonia Motion Extreme", "Harmonia Motion Extreme"),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = tr(
                        lang,
                        "Ранний доступ / Экспериментальный движок.\nЭтот глобальный режим добавляет физическое сжатие-растяжение и упругий морф ко всему интерфейсу. Возможны редкие визуальные артефакты или повышенная нагрузка на батарею. Для применения потребуется перезапуск плеера.",
                        "Ранній доступ / Експериментальний рушій.\nЦей глобальний режим додає фізичне стискання-розтягування та пружний морф до всього інтерфейсу. Можливі рідкісні візуальні артефакти або вище навантаження на батарею. Для застосування потрібен перезапуск плеєра.",
                        "Early Access / Experimental Engine.\nThis global mode adds physical squash-and-stretch and elastic morphing across the UI. Rare visual glitches or extra battery usage may occur. Applying requires a quick app restart."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Button(
                    onClick = { if (unlocked) onConfirmAndRestart() },
                    enabled = unlocked,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFEF4444),
                        disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant
                    ),
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Text(
                        text = if (!unlocked) {
                            tr(lang, "Подождите $secondsLeft с…", "Зачекайте $secondsLeft с…", "Wait $secondsLeft s…")
                        } else {
                            tr(lang, "Активировать и перезапустить", "Активувати і перезапустити", "Activate & Restart")
                        },
                        color = if (unlocked) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp
                    )
                }

                TextButton(onClick = onDismiss) {
                    Text(
                        text = tr(lang, "Оставить стабильный", "Залишити стабільний", "Keep Stable"),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

/**
 * Cleanly restarts the app without killing the process harshly (avoids Android crash detection).
 */
fun restartHarmoniaApp(context: Context) {
    try {
        val pkgIntent = context.packageManager.getLaunchIntentForPackage(context.packageName)
        val component = pkgIntent?.component
        if (component != null) {
            val restartIntent = Intent.makeRestartActivityTask(component)
            context.startActivity(restartIntent)
        } else {
            val fallback = Intent(context, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            }
            context.startActivity(fallback)
        }
        if (context is Activity) {
            context.finishAffinity()
        }
    } catch (_: Throwable) {
        if (context is Activity) context.recreate()
    }
}
