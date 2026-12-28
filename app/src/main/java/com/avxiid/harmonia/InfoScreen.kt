package com.avxiid.harmonia

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.sin

/**
 * Exact Galaxy S21 Ultra matte slate back + front pair used in Device & Output settings.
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
        Canvas(modifier = Modifier.size(width = 66.dp, height = 134.dp)) {
            val w = size.width
            val h = size.height
            drawRoundRect(Color(0xFF7D8A99), Offset.Zero, Size(w, h), CornerRadius(10f, 10f))
            val iw = w * 0.44f
            val ih = h * 0.31f
            drawRoundRect(Color(0xFF5A6775), Offset.Zero, Size(iw, ih), CornerRadius(9f, 9f))
            drawRect(Color(0xFF5A6775), Offset.Zero, Size(iw * 0.55f, ih * 0.45f))
            drawRect(Color(0xFF5A6775), Offset(0f, ih * 0.55f), Size(iw * 0.35f, ih * 0.45f))

            val cx = w * 0.145f
            val r = w * 0.068f
            listOf(0.078f, 0.165f, 0.252f).forEachIndexed { idx, fy ->
                drawCircle(Color(0xFF1E2630), radius = r, center = Offset(cx, h * fy))
                if (idx == 2) {
                    drawRoundRect(Color(0xFF394552), Offset(cx - r * 0.52f, h * fy - r * 0.38f), Size(r * 1.04f, r * 0.76f), CornerRadius(2f, 2f))
                } else {
                    drawCircle(Color(0xFF2B3642), radius = r * 0.45f, center = Offset(cx, h * fy))
                }
            }
            val rx = w * 0.335f
            drawCircle(Color(0xFF1E2630), radius = w * 0.024f, center = Offset(rx, h * 0.078f))
            drawCircle(Color(0xFFCBD5E1), radius = w * 0.020f, center = Offset(rx, h * 0.122f))
            drawCircle(Color(0xFF1E2630), radius = w * 0.036f, center = Offset(rx, h * 0.165f))
            drawRoundRect(Color(0xFF5A6775), Offset.Zero, Size(w, h), CornerRadius(10f, 10f), style = Stroke(width = 1.2f))
        }

        Canvas(modifier = Modifier.size(width = 66.dp, height = 152.dp)) {
            val w = size.width
            val h = size.height
            val bodyTop = h * 0.058f
            val bodyH = h * 0.884f
            drawRoundRect(Color(0xFFDCE2E8), Offset(0f, bodyTop), Size(w, bodyH), CornerRadius(10f, 10f))
            drawRoundRect(Color(0xFFA0ACB8), Offset(0f, bodyTop), Size(w, bodyH), CornerRadius(10f, 10f), style = Stroke(width = 2.2f))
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
                drawPath(topArc, color = accent.copy(0.85f), style = Stroke(width = 3.2f, cap = StrokeCap.Round))
                drawPath(botArc, color = accent.copy(0.85f), style = Stroke(width = 3.2f, cap = StrokeCap.Round))
            }
        }
    }
}

/**
 * Looping premium harmonic audio-track hero animation adapting to the selected accent palette.
 */
@Composable
private fun HeroAudioTrackAnimation(accent: Color) {
    val phase by rememberInfiniteTransition(label = "hero_wave").animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing), RepeatMode.Restart),
        label = "hero_phase"
    )

    Canvas(modifier = Modifier.fillMaxWidth().height(112.dp).padding(horizontal = 8.dp)) {
        val midY = size.height / 2f
        val barCount = 22
        val gap = size.width / (barCount * 2.2f)
        val bw = (size.width - gap * (barCount - 1)) / barCount

        // Soft glowing capsules in background
        for (i in 0 until barCount) {
            val t = i / (barCount - 1f)
            val env = sin(t * PI).toFloat()
            val wave = (0.45f + 0.55f * sin(phase * 2f + i * 0.55f)) * env
            val bh = (size.height * 0.72f * wave).coerceAtLeast(10f)
            drawRoundRect(
                color = accent.copy(alpha = 0.20f + 0.42f * wave),
                topLeft = Offset(i * (bw + gap), midY - bh / 2f),
                size = Size(bw, bh),
                cornerRadius = CornerRadius(bw / 2f, bw / 2f)
            )
        }

        // Primary flowing sine curve
        val path1 = Path()
        val path2 = Path()
        val steps = 80
        for (s in 0..steps) {
            val t = s / steps.toFloat()
            val x = size.width * t
            val env = sin(t * PI).toFloat()
            val y1 = midY + sin(t * 10f + phase) * (size.height * 0.30f) * env
            val y2 = midY + sin(t * 7f - phase * 1.2f) * (size.height * 0.20f) * env
            if (s == 0) {
                path1.moveTo(x, y1)
                path2.moveTo(x, y2)
            } else {
                path1.lineTo(x, y1)
                path2.lineTo(x, y2)
            }
        }
        drawPath(
            path = path2,
            brush = Brush.horizontalGradient(listOf(Color.Transparent, accent.copy(0.45f), Color.Transparent)),
            style = Stroke(width = 4f, cap = StrokeCap.Round)
        )
        drawPath(
            path = path1,
            brush = Brush.horizontalGradient(listOf(Color.Transparent, accent, accent.copy(0.85f), Color.Transparent)),
            style = Stroke(width = 5.5f, cap = StrokeCap.Round)
        )
    }
}

private data class ChangelogEntry(val version: String, val itemsRu: List<String>, val itemsUk: List<String>, val itemsEn: List<String>)

private val FullChangelog = listOf(
    ChangelogEntry(
        "v7.7",
        listOf("Адаптивный виджет Music 11 (2×2 / 4×1 / 4×2)", "Отдельная вкладка «Виджет» с превью и настройками", "Круглый клик на сердечке и вкладка «Изменения»", "Зацикленная премиум-анимация в разделе «Инфо»"),
        listOf("Адаптивний віджет Music 11 (2×2 / 4×1 / 4×2)", "Окрема вкладка «Віджет» з прев’ю та налаштуваннями", "Круглий клік на сердечку і вкладка «Зміни»", "Зациклена преміум-анімація у розділі «Інфо»"),
        listOf("Adaptive Music 11 widget (2×2 / 4×1 / 4×2)", "Dedicated Widget settings tab with live preview", "Circular heart ripple & full Changelog tab", "Looping audio-track hero animation in Info")
    ),
    ChangelogEntry(
        "v7.6",
        listOf("Полноэкранный онбординг с векторными флагами", "Отложенный запрос разрешений после настройки", "Анимация статуса BETA / разработки", "Мягкий Splash-экран при каждом полном запуске"),
        listOf("Повноекранний онбординг з векторними прапорами", "Відкладений запит дозволів після налаштування", "Анімація статусу BETA / розробки", "М’який Splash-екран при кожному повному запуску"),
        listOf("Full-screen onboarding with vector flags", "Permissions deferred until after setup", "Animated BETA development card", "Smooth Splash screen on cold launch")
    ),
    ChangelogEntry(
        "v7.5",
        listOf("Матовое размытие с зернистостью и ползунком", "Облегчённый спектр (по умолчанию Выкл)", "Волна и импульс паузы изолированы в главном плеере", "Растяжение Next/Prev и мягкая смена обложки"),
        listOf("Матове розмиття з зернистістю та повзунком", "Полегшений спектр (за замовчуванням Вимк)", "Хвиля та імпульс паузи ізольовані у головному плеєрі", "Розтягнення Next/Prev і м’яка зміна обкладинки"),
        listOf("Matte frosted grain overlay with slider", "Lightweight spectrum (defaults to Off)", "Liquid wave & pause impulse isolated to player", "M3 stretch on Next/Prev & soft cover crossfade")
    ),
    ChangelogEntry(
        "v7.4",
        listOf("Плавный откат лайка без обрыва (1250 мс)", "Адаптивное чёрно-белое (монохром) оформление"),
        listOf("Плавний відкат лайку без обриву (1250 мс)", "Адаптивне чорно-біле (монохром) оформлення"),
        listOf("Seamless unfavorite wave fade (1250 ms)", "Adaptive monochrome (B/W) accent swatch")
    ),
    ChangelogEntry(
        "v7.3",
        listOf("Разделение кода на удобные файлы экранов", "Очередь первого трека, настоящие Repeat/Shuffle", "Сохранение EQ и привязка к S21U / Redmi / Edifier", "Сортировка по DATE_ADDED и скан в Dispatchers.IO"),
        listOf("Розділення коду на зручні файли екранів", "Черга першого треку, справжні Repeat/Shuffle", "Збереження EQ та прив’язка до S21U / Redmi / Edifier", "Сортування за DATE_ADDED і скан у Dispatchers.IO"),
        listOf("Split into modular screen files", "First-track queue & real Repeat/Shuffle", "Saved EQ linked to S21U / Redmi / Edifier", "DATE_ADDED sorting & IO library scan")
    ),
    ChangelogEntry(
        "v7.0 – v7.2",
        listOf("Переход на Release-сборку (R8, ~2 МБ, 120 Гц)", "Реальный DynamicsProcessing на audioSessionId", "Кэшированная карта громкости (MediaCodec RMS)", "Адаптивная иконка One UI и свайпы по нижней панели"),
        listOf("Перехід на Release-збірку (R8, ~2 МБ, 120 Гц)", "Реальний DynamicsProcessing на audioSessionId", "Кешована карта гучності (MediaCodec RMS)", "Адаптивна іконка One UI та свайпи по нижній панелі"),
        listOf("Release build with R8 (~2 MB, 120 Hz)", "Real DynamicsProcessing on audioSessionId", "Cached MediaCodec RMS waveform", "Adaptive One UI icon & bottom nav swipes")
    ),
    ChangelogEntry(
        "v1.0 – v6.1",
        listOf("Старт прототипа в вебе и переход на нативный Kotlin", "Material 3 Expressive, темы OLED/Tonal/Light/Sepia", "Уведомление в шторке (PlaybackService / Media3)"),
        listOf("Старт прототипу у вебі та перехід на нативний Kotlin", "Material 3 Expressive, теми OLED/Tonal/Light/Sepia", "Сповіщення у шторці (PlaybackService / Media3)"),
        listOf("Web prototype origin → native Kotlin app", "Material 3 Expressive & OLED/Tonal/Light/Sepia", "Notification shade controls (Media3)")
    )
)

@Composable
fun InfoScreen(
    lang: AppLang,
    friendlyDevice: String,
    accent: Color,
    onOpenInstagram: () -> Unit
) {
    var subTab by remember { mutableIntStateOf(0) } // 0 = About, 1 = Changelog
    val credit = tr(lang, "От Avxiid (by Helium & Gemini)", "Від Avxiid (by Helium & Gemini)", "From Avxiid (by Helium & Gemini)")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Sub-tab switcher: About / Changelog (matching photo 3!)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterPill(tr(lang, "О плеере", "Про плеєр", "About"), subTab == 0) { subTab = 0 }
            FilterPill(tr(lang, "Изменения", "Зміни", "Changelog"), subTab == 1) { subTab = 1 }
        }

        AnimatedContent(
            targetState = subTab,
            transitionSpec = {
                val dir = if (targetState > initialState) 1 else -1
                (slideInHorizontally(tween(240)) { (it / 6) * dir } + fadeIn(tween(200))) togetherWith
                    (slideOutHorizontally(tween(180)) { -(it / 8) * dir } + fadeOut(tween(140)))
            },
            label = "info_subtab"
        ) { tab ->
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (tab == 0) {
                    Surface(
                        shape = RoundedCornerShape(30.dp),
                        color = accent.copy(alpha = 0.12f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            HeroAudioTrackAnimation(accent = accent)
                            Spacer(Modifier.height(10.dp))
                            Text("Harmonia for S21U", style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.Center)
                            Spacer(Modifier.height(4.dp))
                            Text(credit, style = MaterialTheme.typography.titleSmall, color = accent, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
                            Spacer(Modifier.height(4.dp))
                            Text("${tr(lang, "Полностью бесплатный", "Повністю безкоштовний", "Completely free")} • v7.7", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
                            Spacer(Modifier.height(16.dp))
                            Button(onClick = onOpenInstagram, shape = CircleShape, modifier = Modifier.height(46.dp)) {
                                Text("Instagram @avxiid", modifier = Modifier.padding(horizontal = 16.dp))
                            }
                        }
                    }

                    Surface(shape = RoundedCornerShape(28.dp), color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(tr(lang, "О проекте", "Про проєкт", "About"), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                            Spacer(Modifier.height(8.dp))
                            Text(
                                tr(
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

                    Surface(shape = RoundedCornerShape(28.dp), color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(tr(lang, "Пометка о BETA", "Примітка про BETA", "BETA Note"), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                            Spacer(Modifier.height(6.dp))
                            Text(
                                tr(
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
                } else {
                    FullChangelog.forEach { entry ->
                        Surface(shape = RoundedCornerShape(26.dp), color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Surface(shape = CircleShape, color = accent.copy(0.16f)) {
                                    Text(entry.version, style = MaterialTheme.typography.labelLarge, color = accent, modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp))
                                }
                                Spacer(Modifier.height(2.dp))
                                val lines = when (lang) { AppLang.UK -> entry.itemsUk; AppLang.EN -> entry.itemsEn; else -> entry.itemsRu }
                                lines.forEach { line ->
                                    Text("• $line", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}
