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
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.sin

@Composable
private fun GeminiSparkIcon(accent: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(18.dp)) {
        val c = Offset(size.width / 2f, size.height / 2f); val r = size.minDimension * 0.48f
        val p = Path().apply { moveTo(c.x, c.y - r); quadraticBezierTo(c.x, c.y, c.x + r, c.y); quadraticBezierTo(c.x, c.y, c.x, c.y + r); quadraticBezierTo(c.x, c.y, c.x - r, c.y); quadraticBezierTo(c.x, c.y, c.x, c.y - r); close() }
        drawPath(p, color = accent)
    }
}

@Composable
private fun ChatGptHexIcon(accent: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(18.dp)) {
        val cx = size.width / 2f; val cy = size.height / 2f
        val petalW = size.width * 0.36f; val petalH = size.height * 0.50f
        val sw = (size.minDimension * 0.085f).coerceAtLeast(1.5f)
        for (k in 0 until 6) rotate(k * 60f, Offset(cx, cy)) {
            drawRoundRect(accent, Offset(cx - petalW * 0.18f, cy - petalH * 0.86f), Size(petalW, petalH), CornerRadius(petalW * 0.48f, petalW * 0.48f), style = Stroke(sw, cap = StrokeCap.Round))
        }
    }
}

@Composable
private fun HeroAudioTrackAnimation(accent: Color) {
    val phase by rememberInfiniteTransition(label = "hero_wave").animateFloat(0f, (2 * PI).toFloat(), infiniteRepeatable(tween(4200, easing = LinearEasing), RepeatMode.Restart), label = "hero_phase")
    Canvas(modifier = Modifier.fillMaxWidth().height(108.dp).padding(horizontal = 8.dp)) {
        val midY = size.height / 2f; val barCount = 22
        val gap = size.width / (barCount * 2.2f); val bw = (size.width - gap * (barCount - 1)) / barCount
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
        "v8.1 Stable / BETA",
        listOf("Энергосбережение LTPO 10/120 Гц: анимации спят на паузе и когда не активны", "Оптимизирован виджет (обновление ~раз в 7 с во время игры, сразу на смене трека)", "Полная стабилизация: права, очередь по mediaId, скорость/питч, таймер сна", "120 Гц свайп плеера без лишней перекомпозиции и animateItemPlacement", "Скользящая капсула внизу, каскадная сортировка + BackHandler, лимит 99+"),
        listOf("Енергозбереження LTPO 10/120 Гц: анімації сплять на паузі та коли не активні", "Оптимізований віджет (оновлення ~раз на 7 с під час гри, одразу на зміні треку)", "Повна стабілізація: дозволи, черга за mediaId, швидкість/пітч, таймер сну", "120 Гц свайп плеєра без зайвої перекомпозиції та animateItemPlacement", "Ковзна капсула знизу, каскадне сортування + BackHandler, ліміт 99+"),
        listOf("LTPO 10/120 Hz friendly: idle animations sleep when paused or inactive", "Throttled widget updates (~7 s while playing, instant on track change)", "Stabilization: permissions, mediaId queue sync, speed/pitch & sleep timer", "120 Hz zero-recomposition player swipe & animateItemPlacement", "Gliding bottom capsule, staggered sort + BackHandler, 99+ cap")
    ),
    ChangelogEntry("v8.0", listOf("Свой 32-bit float аудиодвижок Harmonia Engine (BETA) с пресетами", "Модуль анимаций HarmoniaMotion.kt и толстые вейвформ-ползунки", "Мягкое втягивающееся вибро S21 Ultra (PRIMITIVE_SLOW_RISE)"), listOf("Власний 32-bit float аудіорушій Harmonia Engine (BETA) з пресетами", "Модуль анімацій HarmoniaMotion.kt і товсті вейвформ-повзунки", "М’яке вібро S21 Ultra (PRIMITIVE_SLOW_RISE)"), listOf("Custom 32-bit float Harmonia Engine (BETA) with presets", "Unified HarmoniaMotion.kt & thick waveform sliders", "Velvety S21 Ultra swell haptics (PRIMITIVE_SLOW_RISE)")),
    ChangelogEntry("v7.0 – v7.7", listOf("Release R8, виджет Music 11, онбординг, DynamicsProcessing DSP"), listOf("Release R8, віджет Music 11, онбординг, DynamicsProcessing DSP"), listOf("Release R8, Music 11 widget, onboarding & DynamicsProcessing DSP"))
)

@Composable
fun InfoScreen(lang: AppLang, friendlyDevice: String, accent: Color, onOpenInstagram: () -> Unit, onOpenThanksInstagram: () -> Unit = {}) {
    var subTab by remember { mutableIntStateOf(0) }

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(start = 16.dp, end = 16.dp, top = 74.dp, bottom = 168.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterPill(tr(lang, "О плеере", "Про плеєр", "About"), subTab == 0) { subTab = 0 }
            FilterPill(tr(lang, "Изменения", "Зміни", "Changelog"), subTab == 1) { subTab = 1 }
        }

        AnimatedContent(
            targetState = subTab,
            transitionSpec = {
                val dir = if (targetState > initialState) 1 else -1
                (slideInHorizontally(tween(240)) { (it / 6) * dir } + fadeIn(tween(200))) togetherWith (slideOutHorizontally(tween(180)) { -(it / 8) * dir } + fadeOut(tween(140)))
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
                            Spacer(Modifier.height(8.dp))
                            Surface(shape = CircleShape, color = accent.copy(alpha = 0.20f)) {
                                Text("Stable version / BETA", style = MaterialTheme.typography.labelLarge, color = accent, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp))
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(tr(lang, "Идёт активная стабилизация проекта • Полностью бесплатный • v8.1", "Йде активна стабілізація проєкту • Повністю безкоштовний • v8.1", "Active project stabilization in progress • Completely free • v8.1"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
                        }
                    }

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
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clip(RoundedCornerShape(14.dp)).clickable { onOpenThanksInstagram() }.padding(vertical = 2.dp)) {
                                Text(tr(lang, "Отдельное спасибо: ", "Окрема подяка: ", "Special thanks: "), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("@why_maks.im", style = MaterialTheme.typography.bodyMedium, color = accent, fontWeight = FontWeight.ExtraBold)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(tr(lang, "Спасибо: ", "Дякую: ", "Thanks: "), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("@gogy19", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.ExtraBold)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(tr(lang, "Спасибо: ", "Дякую: ", "Thanks: "), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("@WillieWille78", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.ExtraBold)
                            }

                            Spacer(Modifier.height(2.dp))
                            Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(MaterialTheme.colorScheme.surfaceVariant))
                            Spacer(Modifier.height(2.dp))

                            Text(tr(lang, "Связь с разработчиком", "Зв’язок з розробником", "Contact Developer"), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                            Text(tr(lang, "От Avxiid (by Helium & Gemini) • Нашёл баг или есть идея? Пиши в директ:", "Від Avxiid (by Helium & Gemini) • Знайшов баг або є ідея? Пиши в дірект:", "From Avxiid (by Helium & Gemini) • Found a bug or have an idea? Reach out:"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Button(onClick = onOpenInstagram, shape = CircleShape, modifier = Modifier.height(44.dp)) { Text("Instagram @avxiid", modifier = Modifier.padding(horizontal = 14.dp)) }
                        }
                    }

                    Surface(shape = RoundedCornerShape(28.dp), color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(tr(lang, "Движки Harmonia", "Рушії Harmonia", "Harmonia Engines"), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                            Text(
                                tr(lang, "• Harmonia Engine (BETA) — собственный 32-bit float аудиопроцессор внутри ExoPlayer: авто-headroom, soft-knee лимитер, Sub-Bass Low-Shelf, Warmth, Stereo Widener, Crossfeed и Reverb.\n• Harmonia Motion — единый модуль физики, блюра и вейвформ-ползунков (LTPO 10–120 Гц).\n• Устройство: $friendlyDevice (профиль S21 Ultra активируется только на S21 Ultra).",
                                   "• Harmonia Engine (BETA) — власний 32-bit float аудіопроцесор всередині ExoPlayer: авто-headroom, soft-knee лімітер, Sub-Bass Low-Shelf, Warmth, Stereo Widener, Crossfeed та Reverb.\n• Harmonia Motion — єдиний модуль фізики, блюру і вейвформ-повзунків (LTPO 10–120 Гц).\n• Пристрій: $friendlyDevice (профіль S21 Ultra активується лише на S21 Ultra).",
                                   "• Harmonia Engine (BETA) — custom 32-bit float ExoPlayer DSP with auto-headroom, soft-knee limiter, Sub-Bass Low-Shelf, Warmth, Stereo Widener, Crossfeed & Reverb.\n• Harmonia Motion — unified motion, glass blur & waveform slider module (LTPO 10–120 Hz).\n• Device: $friendlyDevice (S21 Ultra profile locks exclusively to S21 Ultra)."),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    FullChangelog.forEach { entry ->
                        Surface(shape = RoundedCornerShape(26.dp), color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Surface(shape = CircleShape, color = accent.copy(0.16f)) { Text(entry.version, style = MaterialTheme.typography.labelLarge, color = accent, modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)) }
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
