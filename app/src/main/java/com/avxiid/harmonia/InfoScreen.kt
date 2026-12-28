package com.avxiid.harmonia

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/**
 * Clean One UI style Galaxy S21 Ultra back + front pair
 * closely matching the approved reference (photo 5 / 151641.jpg).
 */
@Composable
fun S21UltraPairSilhouette(
    accent: Color,
    showStereoArcs: Boolean = true,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(32.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Back panel: slim slate gray body + flush top-left Contour Cut island
        Canvas(modifier = Modifier.size(width = 66.dp, height = 134.dp)) {
            val w = size.width
            val h = size.height
            // Body
            drawRoundRect(
                color = Color(0xFF7D8A99),
                topLeft = Offset.Zero,
                size = Size(w, h),
                cornerRadius = CornerRadius(10f, 10f)
            )
            // Flush Contour Cut island anchored directly at top-left (no gap!)
            val iw = w * 0.44f
            val ih = h * 0.31f
            drawRoundRect(
                color = Color(0xFF5A6775),
                topLeft = Offset.Zero,
                size = Size(iw, ih),
                cornerRadius = CornerRadius(9f, 9f)
            )
            // Square off top-left, top-right, bottom-left corners flush with the phone edge
            drawRect(color = Color(0xFF5A6775), topLeft = Offset.Zero, size = Size(iw * 0.55f, ih * 0.45f))
            drawRect(color = Color(0xFF5A6775), topLeft = Offset(0f, ih * 0.55f), size = Size(iw * 0.35f, ih * 0.45f))
            // Keep outer phone top-left corner softly rounded via thin body outline stroke later

            // 3 spaced-out equal camera rings on the left
            val cx = w * 0.145f
            val r = w * 0.068f
            listOf(0.078f, 0.165f, 0.252f).forEachIndexed { idx, fy ->
                drawCircle(Color(0xFF1E2630), radius = r, center = Offset(cx, h * fy))
                if (idx == 2) {
                    drawRoundRect(
                        color = Color(0xFF394552),
                        topLeft = Offset(cx - r * 0.52f, h * fy - r * 0.38f),
                        size = Size(r * 1.04f, r * 0.76f),
                        cornerRadius = CornerRadius(2f, 2f)
                    )
                } else {
                    drawCircle(Color(0xFF2B3642), radius = r * 0.45f, center = Offset(cx, h * fy))
                }
            }
            // Right micro column: Laser AF, Flash, 3x telephoto
            val rx = w * 0.335f
            drawCircle(Color(0xFF1E2630), radius = w * 0.024f, center = Offset(rx, h * 0.078f))
            drawCircle(Color(0xFFCBD5E1), radius = w * 0.020f, center = Offset(rx, h * 0.122f))
            drawCircle(Color(0xFF1E2630), radius = w * 0.036f, center = Offset(rx, h * 0.165f))
            drawRoundRect(
                color = Color(0xFF5A6775),
                topLeft = Offset.Zero,
                size = Size(w, h),
                cornerRadius = CornerRadius(10f, 10f),
                style = Stroke(width = 1.2f)
            )
        }

        // Front panel: cool light slate screen + centered punch-hole + delicate stereo arcs
        Canvas(modifier = Modifier.size(width = 66.dp, height = 152.dp)) {
            val w = size.width
            val h = size.height
            val bodyTop = h * 0.058f
            val bodyH = h * 0.884f
            drawRoundRect(
                color = Color(0xFFDCE2E8),
                topLeft = Offset(0f, bodyTop),
                size = Size(w, bodyH),
                cornerRadius = CornerRadius(10f, 10f)
            )
            drawRoundRect(
                color = Color(0xFFA0ACB8),
                topLeft = Offset(0f, bodyTop),
                size = Size(w, bodyH),
                cornerRadius = CornerRadius(10f, 10f),
                style = Stroke(width = 2.2f)
            )
            drawCircle(Color(0xFF9AA7B4), radius = w * 0.036f, center = Offset(w * 0.5f, bodyTop + bodyH * 0.052f))

            if (showStereoArcs) {
                val topArc = Path().apply {
                    moveTo(w * 0.22f, bodyTop - 9f)
                    quadraticBezierTo(w * 0.5f, bodyTop - 20f, w * 0.78f, bodyTop - 9f)
                }
                val botArc = Path().apply {
                    moveTo(w * 0.22f, bodyTop + bodyH + 9f)
                    quadraticBezierTo(w * 0.5f, bodyTop + bodyH + 20f, w * 0.78f, bodyTop + bodyH + 9f)
                }
                drawPath(topArc, color = accent.copy(alpha = 0.85f), style = Stroke(width = 3.2f, cap = StrokeCap.Round))
                drawPath(botArc, color = accent.copy(alpha = 0.85f), style = Stroke(width = 3.2f, cap = StrokeCap.Round))
            }
        }
    }
}

@Composable
fun InfoScreen(
    lang: AppLang,
    friendlyDevice: String,
    accent: Color,
    onOpenInstagram: () -> Unit
) {
    val credit = tr(
        lang,
        "От Avxiid (by Helium & Gemini)",
        "Від Avxiid (by Helium & Gemini)",
        "From Avxiid (by Helium & Gemini)"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Soft airy lavender hero card matching photo 5 (alpha = 0.14f!)
        Surface(
            shape = RoundedCornerShape(30.dp),
            color = accent.copy(alpha = 0.12f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 26.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                S21UltraPairSilhouette(accent = accent, showStereoArcs = true)
                Spacer(Modifier.height(18.dp))
                Text(
                    text = "Harmonia for S21U",
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = credit,
                    style = MaterialTheme.typography.titleSmall,
                    color = accent,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "${tr(lang, "Полностью бесплатный", "Повністю безкоштовний", "Completely free")} • v7.5",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = onOpenInstagram,
                    shape = CircleShape,
                    modifier = Modifier.height(46.dp)
                ) {
                    Text("Instagram @avxiid", modifier = Modifier.padding(horizontal = 16.dp))
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(tr(lang, "О проекте", "Про проєкт", "About"), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                Spacer(Modifier.height(8.dp))
                Text(
                    text = tr(
                        lang,
                        "Нативный Android-плеер в стиле Material 3 Expressive, созданный под акустику $friendlyDevice без root, плавные 120 Гц, реальный DynamicsProcessing DSP и кэшированную карту громкости треков.",
                        "Нативний Android-плеєр у стилі Material 3 Expressive, створений під акустику $friendlyDevice без root, плавні 120 Гц, реальний DynamicsProcessing DSP і кешовану карту гучності треків.",
                        "A native Material 3 Expressive Android player tuned for $friendlyDevice acoustics without root, focused on smooth 120 Hz, real DynamicsProcessing DSP, and cached RMS waveforms."
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(tr(lang, "Что нового в v7.5", "Що нового в v7.5", "What's new in v7.5"), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                Spacer(Modifier.height(8.dp))
                Text(tr(lang, "• Матовое размытие и зернистость на шапке и мини-плеере", "• Матове розмиття і зернистість на шапці та міні-плеєрі", "• Matte frosted grain overlay on header & mini-player"), style = MaterialTheme.typography.bodyMedium)
                Text(tr(lang, "• Лёгкий спектр (по умолчанию Выкл, без лагов)", "• Легкий спектр (за замовчуванням Вимк, без лагів)", "• Lightweight spectrum (defaults to Off, lag-free)"), style = MaterialTheme.typography.bodyMedium)
                Text(tr(lang, "• Волна и импульс паузы — только на главном плеере", "• Хвиля та імпульс паузи — лише на головному плеєрі", "• Liquid wave & pause impulse isolated to full player"), style = MaterialTheme.typography.bodyMedium)
                Text(tr(lang, "• Растяжение кнопок Next/Prev и мягкая смена обложки", "• Розтягнення кнопок Next/Prev і м’яка зміна обкладинки", "• M3 stretch on Next/Prev & soft cover crossfade"), style = MaterialTheme.typography.bodyMedium)
            }
        }

        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(tr(lang, "Пометка о BETA", "Примітка про BETA", "BETA Note"), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = tr(
                        lang,
                        "Профили AAudio, OpenSL ES и USB Direct помечены как BETA — они переключают профиль интерфейса и готовятся к подключению нативного C++ аудиомодуля.",
                        "Профілі AAudio, OpenSL ES і USB Direct позначені як BETA — вони перемикають профіль інтерфейсу та готуються до підключення нативного C++ аудіомодуля.",
                        "AAudio, OpenSL ES, and USB Direct are marked BETA — they prepare UI profiles for a future native C++ audio engine."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}
