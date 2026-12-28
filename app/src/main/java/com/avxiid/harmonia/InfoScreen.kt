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
 * Exact matte slate One UI style Galaxy S21 Ultra back + front pair
 * matching the approved reference (151641.jpg).
 */
@Composable
fun S21UltraPairSilhouette(
    accent: Color,
    showStereoArcs: Boolean = true,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(26.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Back panel (matte slate gray + Contour Cut island + 3 equal rings + periscope + laser AF/flash/3x)
        Canvas(modifier = Modifier.size(width = 76.dp, height = 148.dp)) {
            val w = size.width
            val h = size.height
            drawRoundRect(
                color = Color(0xFF7B8794),
                topLeft = Offset.Zero,
                size = Size(w, h),
                cornerRadius = CornerRadius(14f, 14f)
            )
            // Contour Cut island (~45% width x ~34% height)
            val iw = w * 0.45f
            val ih = h * 0.34f
            drawRoundRect(
                color = Color(0xFF52606D),
                topLeft = Offset(w * 0.04f, h * 0.025f),
                size = Size(iw, ih),
                cornerRadius = CornerRadius(10f, 10f)
            )
            val cx = w * 0.195f
            val r = w * 0.088f
            listOf(0.105f, 0.195f, 0.285f).forEachIndexed { idx, fy ->
                drawCircle(Color(0xFF1F2933), radius = r, center = Offset(cx, h * fy))
                if (idx == 2) {
                    drawRoundRect(
                        color = Color(0xFF3E4C59),
                        topLeft = Offset(cx - r * 0.56f, h * fy - r * 0.42f),
                        size = Size(r * 1.12f, r * 0.84f),
                        cornerRadius = CornerRadius(2.5f, 2.5f)
                    )
                }
            }
            // Laser AF, LED Flash, 3x telephoto aligned with middle 108MP ring
            val rx = w * 0.385f
            drawCircle(Color(0xFF1F2933), radius = w * 0.032f, center = Offset(rx, h * 0.105f))
            drawCircle(Color(0xFFCBD2D9), radius = w * 0.026f, center = Offset(rx, h * 0.15f))
            drawCircle(Color(0xFF1F2933), radius = w * 0.044f, center = Offset(rx, h * 0.195f))
        }

        // Front panel (cool light gray + centered punch-hole + subtle stereo arcs)
        Canvas(modifier = Modifier.size(width = 76.dp, height = 166.dp)) {
            val w = size.width
            val h = size.height
            val bodyTop = h * 0.055f
            val bodyH = h * 0.89f
            drawRoundRect(
                color = Color(0xFFDCE1E7),
                topLeft = Offset(0f, bodyTop),
                size = Size(w, bodyH),
                cornerRadius = CornerRadius(14f, 14f)
            )
            drawRoundRect(
                color = Color(0xFF9AA5B1),
                topLeft = Offset(0f, bodyTop),
                size = Size(w, bodyH),
                cornerRadius = CornerRadius(14f, 14f),
                style = Stroke(width = 2.5f)
            )
            // Punch-hole selfie camera
            drawCircle(Color(0xFF9AA5B1), radius = w * 0.04f, center = Offset(w * 0.5f, bodyTop + bodyH * 0.055f))

            if (showStereoArcs) {
                val topArc = Path().apply {
                    moveTo(w * 0.22f, bodyTop - 10f)
                    quadraticBezierTo(w * 0.5f, bodyTop - 22f, w * 0.78f, bodyTop - 10f)
                }
                val botArc = Path().apply {
                    moveTo(w * 0.22f, bodyTop + bodyH + 10f)
                    quadraticBezierTo(w * 0.5f, bodyTop + bodyH + 22f, w * 0.78f, bodyTop + bodyH + 10f)
                }
                drawPath(topArc, color = accent, style = Stroke(width = 4f, cap = StrokeCap.Round))
                drawPath(botArc, color = accent, style = Stroke(width = 4f, cap = StrokeCap.Round))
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
        // Hero card matching 151641.jpg!
        Surface(
            shape = RoundedCornerShape(30.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                S21UltraPairSilhouette(accent = accent, showStereoArcs = true)
                Spacer(Modifier.height(14.dp))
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
                    text = "${tr(lang, "Полностью бесплатный", "Повністю безкоштовний", "Completely free")} • v7.3",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = onOpenInstagram,
                    shape = CircleShape,
                    modifier = Modifier.height(46.dp)
                ) {
                    Text("Instagram @avxiid", modifier = Modifier.padding(horizontal = 14.dp))
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = tr(lang, "О проекте", "Про проєкт", "About"),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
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
                Text(
                    text = tr(lang, "Что нового в v7.3", "Що нового в v7.3", "What's new in v7.3"),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(8.dp))
                Text(tr(lang, "• Код разделён на удобные файлы по экранам", "• Код розділено на зручні файли по екранах", "• Split into clean screen files"), style = MaterialTheme.typography.bodyMedium)
                Text(tr(lang, "• Очередь первого трека, настоящие Repeat/Shuffle и сохранение EQ", "• Черга першого треку, справжні Repeat/Shuffle і збереження EQ", "• First-track queue, real Repeat/Shuffle & saved EQ"), style = MaterialTheme.typography.bodyMedium)
                Text(tr(lang, "• Профили S21 Ultra, Redmi Buds 5 Pro и Edifier связаны с EQ", "• Профілі S21 Ultra, Redmi Buds 5 Pro і Edifier зв’язані з EQ", "• Device profiles linked to EQ presets"), style = MaterialTheme.typography.bodyMedium)
                Text(tr(lang, "• Точный силуэт S21 Ultra, сохранение скролла и плавный откат лайка", "• Точний силует S21 Ultra, збереження скролу та плавний відкат лайку", "• Exact S21 Ultra vector, preserved scroll & smooth unfavorite"), style = MaterialTheme.typography.bodyMedium)
            }
        }

        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = tr(lang, "Пометка о BETA", "Примітка про BETA", "BETA Note"),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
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
