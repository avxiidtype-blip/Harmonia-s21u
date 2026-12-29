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
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.draw.clip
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
import kotlin.math.cos
import kotlin.math.sin

@Composable
private fun GeminiSparkIcon(accent: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(18.dp)) {
        val c = Offset(size.width / 2f, size.height / 2f)
        val r = size.minDimension * 0.48f
        val p = Path().apply {
            moveTo(c.x, c.y - r)
            quadraticBezierTo(c.x, c.y, c.x + r, c.y)
            quadraticBezierTo(c.x, c.y, c.x, c.y + r)
            quadraticBezierTo(c.x, c.y, c.x - r, c.y)
            quadraticBezierTo(c.x, c.y, c.x, c.y - r)
            close()
        }
        drawPath(p, color = accent)
    }
}

@Composable
private fun ChatGptHexIcon(accent: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(18.dp)) {
        val c = Offset(size.width / 2f, size.height / 2f)
        val r = size.minDimension * 0.34f
        for (k in 0 until 6) {
            val a = k * (PI / 3.0)
            val px = c.x + (cos(a) * r * 0.55f).toFloat()
            val py = c.y + (sin(a) * r * 0.55f).toFloat()
            drawCircle(color = accent, radius = r * 0.72f, center = Offset(px, py), style = Stroke(width = 2.0f))
        }
    }
}

@Composable
private fun HeroAudioTrackAnimation(accent: Color) {
    val phase by rememberInfiniteTransition(label = "hero_wave").animateFloat(0f, (2 * PI).toFloat(), infiniteRepeatable(tween(4200, easing = LinearEasing), RepeatMode.Restart), label = "hero_phase")

    Canvas(modifier = Modifier.fillMaxWidth().height(108.dp).padding(horizontal = 8.dp)) {
        val midY = size.height / 2f
        val barCount = 22
        val gap = size.width / (barCount * 2.2f)
        val bw = (size.width - gap * (barCount - 1)) / barCount
        for (i in 0 until barCount) {
            val t = i / (barCount - 1f); val env = sin(t * PI).toFloat()
            val wave = (0.45f + 0.55f * sin(phase * 2f + i * 0.55f)) * env
            val bh = (size.height * 0.72f * wave).coerceAtLeast(10f)
            drawRoundRect(accent.copy(alpha = 0.20f + 0.42f * wave), Offset(i * (bw + gap), midY - bh / 2f), Size(bw, bh), CornerRadius(bw / 2f, bw / 2f))
        }
        val path1 = Path(); val path2 = Path()
        for (s in 0..80) {
            val t = s / 80f; val x = size.width * t; val env = sin(t * PI).toFloat()
            val y1 = midY + sin(t * 10f + phase) * (size.height * 0.30f) * env
            val y2 = midY + sin(t * 7f - phase * 1.2f) * (size.height * 0.20f) * env
            if (s == 0) { path1.moveTo(x, y1); path2.moveTo(x, y2) } else { path1.lineTo(x, y1); path2.lineTo(x, y2) }
        }
        drawPath(path2, Brush.horizontalGradient(listOf(Color.Transparent, accent.copy(0.45f), Color.Transparent)), style = Stroke(4f, cap = StrokeCap.Round))
        drawPath(path1, Brush.horizontalGradient(listOf(Color.Transparent, accent, accent.copy(0.85f), Color.Transparent)), style = Stroke(5.5f, cap = StrokeCap.Round))
    }
}

private data class ChangelogEntry(val version: String, val itemsRu: List<String>, val itemsUk: List<String>, val itemsEn: List<String>)

private val FullChangelog = listOf(
    ChangelogEntry(
        "v8.0",
        listOf("Свой 32-bit float аудиодвижок Harmonia Engine (BETA) с пресетами", "Модуль анимаций HarmoniaMotion.kt и толстые вейвформ-ползунки", "Авто-компенсация headroom против хрипа + soft-knee лимитер", "Ускоренное переключение треков и GPU-анимация сортировки", "Расширенный раздел «Инфо» и новые превью в онбординге"),
        listOf("Власний 32-bit float аудіорушій Harmonia Engine (BETA) з пресетами", "Модуль анімацій HarmoniaMotion.kt і товсті вейвформ-повзунки", "Авто-компенсація headroom проти хрипу + soft-knee лімітер", "Прискорене перемикання треків і GPU-анімація сортування", "Розширений розділ «Інфо» і нові прев’ю в онбордингу"),
        listOf("Custom 32-bit float Harmonia Engine (BETA) with presets", "Unified HarmoniaMotion.kt module & thick waveform sliders", "Auto headroom guard against clipping + soft-knee limiter", "Faster track skips & GPU-accelerated sort sheet", "Expanded Info tab & new onboarding engine previews")
    ),
    ChangelogEntry(
        "v7.7",
        listOf("Адаптивный виджет Music 11 (2×2 / 4×1 / 4×2)", "Отдельная вкладка «Виджет» с превью и настройками", "Круглый клик на сердечке и вкладка «Изменения»"),
        listOf("Адаптивний віджет Music 11 (2×2 / 4×1 / 4×2)", "Окрема вкладка «Віджет» з прев’ю та налаштуваннями", "Круглий клік на сердечку і вкладка «Зміни»"),
        listOf("Adaptive Music 11 widget (2×2 / 4×1 / 4×2)", "Dedicated Widget settings tab with live preview", "Circular heart ripple & full Changelog tab")
    ),
    ChangelogEntry(
        "v7.6",
        listOf("Полноэкранный онбординг с векторными флагами", "Отложенный запрос разрешений после настройки", "Мягкий Splash-экран при каждом полном запуске"),
        listOf("Повноекранний онбординг з векторними прапорами", "Відкладений запит дозволів після налаштування", "М’який Splash-екран при кожному повному запуску"),
        listOf("Full-screen onboarding with vector flags", "Permissions deferred until after setup", "Smooth Splash screen on cold launch")
    ),
    ChangelogEntry(
        "v7.5",
        listOf("Матовое размытие с зернистостью и ползунком", "Облегчённый спектр (по умолчанию Выкл)", "Растяжение Next/Prev и мягкая смена обложки"),
        listOf("Матове розмиття з зернистістю та повзунком", "Полегшений спектр (за замовчуванням Вимк)", "Розтягнення Next/Prev і м’яка зміна обкладинки"),
        listOf("Matte frosted grain overlay with slider", "Lightweight spectrum (defaults to Off)", "M3 stretch on Next/Prev & soft cover crossfade")
    ),
    ChangelogEntry(
        "v7.0 – v7.4",
        listOf("Release-сборка R8 (~2–5 МБ, 120 Гц), DynamicsProcessing DSP", "Кэшированная RMS-волна, сохранение EQ по устройствам"),
        listOf("Release-збірка R8 (~2–5 МБ, 120 Гц), DynamicsProcessing DSP", "Кешована RMS-хвиля, збереження EQ по пристроях"),
        listOf("Release R8 build (~2–5 MB, 120 Hz), DynamicsProcessing DSP", "Cached RMS waveform & per-device EQ persistence")
    )
)

@Composable
fun InfoScreen(
    lang: AppLang,
    friendlyDevice: String,
    accent: Color,
    onOpenInstagram: () -> Unit,
    onOpenThanksInstagram: () -> Unit = {}
) {
    var subTab by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(start = 16.dp, end = 16.dp, top = 74.dp, bottom = 168.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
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
                    Surface(shape = RoundedCornerShape(30.dp), color = accent.copy(alpha = 0.12f), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            HeroAudioTrackAnimation(accent = accent)
                            Spacer(Modifier.height(8.dp))
                            Text("Harmonia for S21U", style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.Center)
                            Spacer(Modifier.height(4.dp))
                            Text("${tr(lang, "Полностью бесплатный", "Повністю безкоштовний", "Completely free")} • v8.0", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
                        }
                    }

                    // Authors + Developer contact directly underneath inside the same card!
                    Surface(shape = RoundedCornerShape(28.dp), color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(tr(lang, "Авторы и о проекте", "Автори та про проєкт", "Credits & Project"), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)

                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Box(modifier = Modifier.size(28.dp).clip(CircleShape).background(accent.copy(0.14f)), contentAlignment = Alignment.Center) { GeminiSparkIcon(accent) }
                                Text(tr(lang, "Создано при помощи Gemini / Helium", "Створено за допомогою Gemini / Helium", "Built with Gemini / Helium"), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Box(modifier = Modifier.size(28.dp).clip(CircleShape).background(accent.copy(0.14f)), contentAlignment = Alignment.Center) { ChatGptHexIcon(accent) }
                                Text(tr(lang, "Правки и фиксы: Helium & ChatGPT", "Правки і фікси: Helium & ChatGPT", "Refinements & fixes: Helium & ChatGPT"), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.clip(RoundedCornerShape(14.dp)).clickable { onOpenThanksInstagram() }.padding(vertical = 4.dp)
                            ) {
                                Text(tr(lang, "Отдельное спасибо: ", "Окрема подяка: ", "Special thanks: "), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("@why_maks.im", style = MaterialTheme.typography.bodyMedium, color = accent, fontWeight = FontWeight.ExtraBold)
                            }

                            Spacer(Modifier.height(2.dp))
                            Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(MaterialTheme.colorScheme.surfaceVariant))
                            Spacer(Modifier.height(2.dp))

                            Text(tr(lang, "Связь с разработчиком", "Зв’язок з розробником", "Contact Developer"), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                            Text(tr(lang, "От Avxiid (by Helium & Gemini) • Нашёл баг или есть идея? Пиши в директ:", "Від Avxiid (by Helium & Gemini) • Знайшов баг або є ідея? Пиши в дірект:", "From Avxiid (by Helium & Gemini) • Found a bug or have an idea? Reach out:"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Button(onClick = onOpenInstagram, shape = CircleShape, modifier = Modifier.height(44.dp)) {
                                Text("Instagram @avxiid", modifier = Modifier.padding(horizontal = 14.dp))
                            }
                        }
                    }

                    Surface(shape = RoundedCornerShape(28.dp), color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(tr(lang, "Движки Harmonia", "Рушії Harmonia", "Harmonia Engines"), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                            Text(
                                tr(lang, "• Harmonia Engine (BETA) — собственный 32-bit float аудиопроцессор внутри ExoPlayer: авто-headroom, soft-knee лимитер, Sub-Bass Low-Shelf, Warmth, Stereo Widener, Crossfeed и Reverb.\n• Harmonia Motion — единый модуль физики, блюра и вейвформ-ползунков для плавных 120 Гц.\n• Устройство: $friendlyDevice (профиль S21 Ultra активируется только на S21 Ultra).",
                                   "• Harmonia Engine (BETA) — власний 32-bit float аудіопроцесор всередині ExoPlayer: авто-headroom, soft-knee лімітер, Sub-Bass Low-Shelf, Warmth, Stereo Widener, Crossfeed та Reverb.\n• Harmonia Motion — єдиний модуль фізики, блюру і вейвформ-повзунків для плавних 120 Гц.\n• Пристрій: $friendlyDevice (профіль S21 Ultra активується лише на S21 Ultra).",
                                   "• Harmonia Engine (BETA) — custom 32-bit float ExoPlayer DSP with auto-headroom, soft-knee limiter, Sub-Bass Low-Shelf, Warmth, Stereo Widener, Crossfeed & Reverb.\n• Harmonia Motion — unified motion, glass blur & waveform slider module for smooth 120 Hz.\n• Device: $friendlyDevice (S21 Ultra profile locks exclusively to S21 Ultra)."),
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
                                val lines = when (lang) { AppLang.UK -> entry.itemsUk; AppLang.EN -> entry.itemsEn; else -> entry.itemsRu }
                                lines.forEach { line -> Text("• $line", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                            }
                        }
                    }
                }
            }
        }
    }
}
