package com.avxiid.harmonia

import androidx.compose.animation.core.*

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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

/**
 * Clean interlocking 6-petal hexagonal knot matching the updated ChatGPT mark (151890.jpg).
 */
@Composable
private fun ChatGptHexIcon(accent: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(19.dp)) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val rInner = size.minDimension * 0.16f
        val rOuter = size.minDimension * 0.40f
        val sw = (size.minDimension * 0.088f).coerceAtLeast(1.5f)
        val stroke = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round)

        // Central hexagonal aperture
        val hex = Path().apply {
            for (k in 0 until 6) {
                val a = (k * 60.0 - 30.0) * PI / 180.0
                val x = cx + (rInner * cos(a)).toFloat()
                val y = cy + (rInner * sin(a)).toFloat()
                if (k == 0) moveTo(x, y) else lineTo(x, y)
            }
            close()
        }
        drawPath(hex, color = accent, style = stroke)

        // 6 interlocking rounded loops extending tangentially from the hexagon
        for (k in 0 until 6) {
            rotate(degrees = k * 60f, pivot = Offset(cx, cy)) {
                val loop = Path().apply {
                    moveTo(cx - rInner * 0.86f, cy - rInner * 0.50f)
                    lineTo(cx - rInner * 0.86f, cy - rOuter * 0.62f)
                    cubicTo(
                        cx - rInner * 0.86f, cy - rOuter * 1.18f,
                        cx + rInner * 1.25f, cy - rOuter * 1.12f,
                        cx + rInner * 1.38f, cy - rOuter * 0.52f
                    )
                    lineTo(cx + rInner * 0.86f, cy + rInner * 0.50f)
                }
                drawPath(loop, color = accent, style = stroke)
            }
        }
    }
}

@Composable
private fun InstagramGlyph(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(22.dp)) {
        val sw = 2.dp.toPx()
        drawRoundRect(
            color = color,
            topLeft = Offset(sw, sw),
            size = Size(size.width - sw * 2f, size.height - sw * 2f),
            cornerRadius = CornerRadius(size.width * 0.28f, size.width * 0.28f),
            style = Stroke(width = sw)
        )
        drawCircle(color = color, radius = size.minDimension * 0.20f, style = Stroke(width = sw))
        drawCircle(color = color, radius = sw * 0.62f, center = Offset(size.width * 0.72f, size.height * 0.28f))
    }
}

@Composable
private fun TelegramGlyph(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(22.dp)) {
        val w = size.width; val h = size.height
        val plane = Path().apply {
            moveTo(w * 0.12f, h * 0.48f)
            lineTo(w * 0.88f, h * 0.18f)
            lineTo(w * 0.72f, h * 0.84f)
            lineTo(w * 0.46f, h * 0.62f)
            lineTo(w * 0.36f, h * 0.74f)
            lineTo(w * 0.34f, h * 0.56f)
            close()
        }
        drawPath(plane, color = color, style = Stroke(width = 1.9.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawLine(color = color, start = Offset(w * 0.34f, h * 0.56f), end = Offset(w * 0.84f, h * 0.22f), strokeWidth = 1.6.dp.toPx(), cap = StrokeCap.Round)
    }
}

@Composable
private fun TikTokGlyph(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(22.dp)) {
        val w = size.width; val h = size.height
        val sw = 2.1.dp.toPx()
        val note = Path().apply {
            moveTo(w * 0.56f, h * 0.18f)
            lineTo(w * 0.56f, h * 0.66f)
            cubicTo(w * 0.56f, h * 0.82f, w * 0.34f, h * 0.86f, w * 0.26f, h * 0.74f)
            cubicTo(w * 0.18f, h * 0.62f, w * 0.28f, h * 0.48f, w * 0.44f, h * 0.52f)
            moveTo(w * 0.56f, h * 0.18f)
            cubicTo(w * 0.58f, h * 0.32f, w * 0.68f, h * 0.38f, w * 0.82f, h * 0.38f)
        }
        drawPath(note, color = color, style = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
private fun SocialIconTile(
    label: String,
    handle: String,
    accent: Color,
    icon: @Composable () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        color = accent.copy(alpha = 0.12f),
        modifier = modifier
            .border(1.dp, accent.copy(alpha = 0.24f), RoundedCornerShape(22.dp))
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                icon()
            }
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface, maxLines = 1)
            Text(handle, style = MaterialTheme.typography.labelSmall, color = accent, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun HeroAudioTrackAnimation(accent: Color) {
    val phase by rememberInfiniteTransition(label = "hero_wave").animateFloat(
        0f, (2 * PI).toFloat(),
        infiniteRepeatable(tween(4200, easing = LinearEasing), RepeatMode.Restart),
        label = "hero_phase"
    )
    Canvas(modifier = Modifier.fillMaxWidth().height(108.dp).padding(horizontal = 8.dp)) {
        val midY = size.height / 2f
        val barCount = 22
        val gap = size.width / (barCount * 2.2f)
        val bw = (size.width - gap * (barCount - 1)) / barCount
        for (i in 0 until barCount) {
            val t = i / (barCount - 1f)
            val env = sin(t * PI).toFloat()
            val wave = (0.45f + 0.55f * sin(phase * 2f + i * 0.55f)) * env
            val bh = (size.height * 0.72f * wave).coerceAtLeast(10f)
            drawRoundRect(
                accent.copy(alpha = 0.20f + 0.42f * wave),
                Offset(i * (bw + gap), midY - bh / 2f),
                Size(bw, bh),
                CornerRadius(bw / 2f, bw / 2f)
            )
        }
        val path1 = Path()
        val path2 = Path()
        for (s in 0..80) {
            val t = s / 80f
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
            path2,
            Brush.horizontalGradient(listOf(Color.Transparent, accent.copy(0.45f), Color.Transparent)),
            style = Stroke(4f, cap = StrokeCap.Round)
        )
        drawPath(
            path1,
            Brush.horizontalGradient(listOf(Color.Transparent, accent, accent.copy(0.85f), Color.Transparent)),
            style = Stroke(5.5f, cap = StrokeCap.Round)
        )
    }
}

private data class ChangelogEntry(
    val version: String,
    val itemsRu: List<String>,
    val itemsUk: List<String>,
    val itemsEn: List<String>
)

private val FullChangelog = listOf(
    ChangelogEntry(
        "v10.1 • True Motion Extreme & Typography",
        listOf(
            "Настоящий раздельный движок Harmonia Motion Extreme + рабочий перезапуск",
            "Большая горизонтальная карусель стилей плеера в онбординге",
            "Ползунки масштаба текста (0.85–1.15×), общего масштаба (0.88–1.12×) и 10 шрифтов",
            "Пресеты «Образы» (1-тап), плотность списка, показ альбома и случайный микс",
            "Тап по правому таймеру в плеере переключает общее/оставшееся время"
        ),
        listOf(
            "Справжній окремий рушій Harmonia Motion Extreme + робочий перезапуск",
            "Велика горизонтальна карусель стилів плеєра в онбордингу",
            "Повзунки масштабу тексту (0.85–1.15×), загального масштабу і 10 шрифтів",
            "Пресети «Образи» (1-тап), щільність списку, показ альбому і випадковий мікс",
            "Тап по правому таймеру в плеєрі перемикає загальний/залишковий час"
        ),
        listOf(
            "Real separate Harmonia Motion Extreme physics + fixed app restart",
            "Large horizontal player-style carousel in onboarding",
            "Text scale (0.85–1.15×), global UI scale (0.88–1.12×) & 10 font presets",
            "1-tap Look Profiles, list density, album subtitles & random mix button",
            "Tap right timer in player to toggle total / remaining time"
        )
    ),
    ChangelogEntry(
        "v10.0 • Motion Extreme & PRO DSP",
        listOf(
            "Два режима анимаций: Стабильный и Motion Extreme (Ранний доступ + предупреждение 3 с)",
            "Физическое сжатие-растяжение (Squash & Stretch) и отдельное живое превью Extreme",
            "Новая вкладка «Продвинутый звук (PRO DSP)»: 7 профилей, HPF 0–400 Гц и Fade-in",
            "Адаптивная палитра Material You из обоев, бейджи «Рекомендуем» и выбор стиля в онбординге",
            "Инверсия перемотки вейвформ, автопереключение динамик/наушники и новый Compact с обложкой"
        ),
        listOf(
            "Два режими анімацій: Стабільний і Motion Extreme (Ранній доступ + таймер 3 с)",
            "Фізичне стискання-розтягування (Squash & Stretch) та окреме прев'ю Extreme",
            "Нова вкладка «Просунутий звук (PRO DSP)»: 7 профілів, HPF 0–400 Гц і Fade-in",
            "Адаптивна палітра Material You зі шпалер, бейджі «Рекомендуємо» та вибір стилю в онбордингу",
            "Інверсія перемотування вейвформи, автоперемикання динамік/навушники та новий Compact"
        ),
        listOf(
            "Two motion modes: Stable & Motion Extreme (Early Access + 3s warning dialog)",
            "Physical Squash & Stretch press physics and dedicated Extreme preview showcase",
            "New PRO DSP tab: 7 curated sound profiles, 0–400 Hz reverb HPF & custom Fade-in",
            "Adaptive Material You wallpaper palette, Recommended badges & onboarding style picker",
            "Waveform seek inversion, auto speaker/headphone switch & stretched Compact cover"
        )
    ),
    ChangelogEntry(
        "v9.9 • Polish & Roadmap",
        listOf(
            "Исправлен сдвиг фона в меню сортировки (чистый GPU-слой с крупным зерном)",
            "Точная привязка центра AGSL-волны лайка к кнопке сердца на любых стилях",
            "Плавный онбординг 120 Гц без рывков при переключении шагов",
            "Обновлена иконка ChatGPT, «Поддержка проекта», соцсети и вкладка «Планы»"
        ),
        listOf(
            "Виправлено зсув фону в меню сортування (чистий GPU-шар із крупним зерном)",
            "Точна прив'язка центру AGSL-хвилі лайку до кнопки серця на будь-яких стилях",
            "Плавний онбординг 120 Гц без ривків при перемиканні кроків",
            "Оновлено іконку ChatGPT, «Підтримка проєкту», соцмережі та вкладку «Плани»"
        ),
        listOf(
            "Fixed sort menu frosted layer offset (clean GPU grain surface)",
            "Heart AGSL liquid wave now tracks exact button coordinates across all styles",
            "Locked 120 Hz zero-jank onboarding step transitions",
            "Updated ChatGPT knot icon, Project Support, social tiles & Roadmap tab"
        )
    ),
    ChangelogEntry(
        "v9.0 – v9.5 • Glass & Morph",
        listOf(
            "Физический морф Мини-плеер ↔ Главный плеер с волновым блюром",
            "Haze живой блюр, крупное матовое зерно 2×2, чистое ч/б без фиолета",
            "Исправлены Vinyl (без спектров) и Compact (внизу под большой палец)",
            "Harmonia Premium edge-to-edge, HPF 180 Гц перед реверберацией, A/B"
        ),
        listOf(
            "Фізичний морф Міні-плеєр ↔ Головний плеєр із хвильовим блюром",
            "Haze живий блюр, крупне матове зерно 2×2, чисте ч/б без фіолету",
            "Виправлено Vinyl (без спектрів) і Compact (внизу під великий палець)",
            "Harmonia Premium edge-to-edge, HPF 180 Гц перед реверберацією, A/B"
        ),
        listOf(
            "Physical Mini-Player ↔ Full-Player morph with mid-drag blur wave",
            "Haze live blur, coarser 2×2 matte grain, pure neutral B/W palette",
            "Fixed Vinyl (clean disc) & Compact (thumb-reach bottom anchor)",
            "Edge-to-edge Harmonia Premium, 180 Hz reverb HPF & A/B compare"
        )
    ),
    ChangelogEntry(
        "v8.0 – v8.2",
        listOf(
            "32-bit float Harmonia Engine (BETA) с авто-headroom и soft-knee лимитером",
            "Модуль физики HarmoniaMotion, толстые вейвформ-ползунки и пресеты",
            "Мягкое втягивающееся вибро S21 Ultra (PRIMITIVE_SLOW_RISE)"
        ),
        listOf(
            "32-bit float Harmonia Engine (BETA) з авто-headroom і soft-knee лімітером",
            "Модуль фізики HarmoniaMotion, товсті вейвформ-повзунки та пресети",
            "М'яке вібро S21 Ultra (PRIMITIVE_SLOW_RISE)"
        ),
        listOf(
            "32-bit float Harmonia Engine (BETA) with auto-headroom & soft-knee limiter",
            "HarmoniaMotion physics module, thick waveform sliders & presets",
            "Velvety S21 Ultra swell haptics (PRIMITIVE_SLOW_RISE)"
        )
    ),
    ChangelogEntry(
        "v7.0 – v7.7",
        listOf(
            "Подписанный Release APK (R8), постоянный keystore и GitHub Actions",
            "DynamicsProcessing DSP, Visualizer FFT и кэш реальных RMS-волн",
            "Адаптивный виджет, онбординг с определением устройства и 3 языка"
        ),
        listOf(
            "Підписаний Release APK (R8), постійний keystore та GitHub Actions",
            "DynamicsProcessing DSP, Visualizer FFT і кеш реальних RMS-хвиль",
            "Адаптивний віджет, онбординг із визначенням пристрою та 3 мови"
        ),
        listOf(
            "Signed Release APK (R8), persistent keystore & GitHub Actions",
            "DynamicsProcessing DSP, Visualizer FFT & disk-cached RMS waveforms",
            "Adaptive widget, device-detect onboarding & 3 languages"
        )
    ),
    ChangelogEntry(
        "v1.0 – v6.x",
        listOf("Первый прототип Material 3 Expressive, сканер MediaStore, эквалайзер и избранное"),
        listOf("Перший прототип Material 3 Expressive, сканер MediaStore, еквалайзер та обране"),
        listOf("First Material 3 Expressive prototype, MediaStore scanner, EQ & favorites")
    )
)

@Composable
fun InfoScreen(
    lang: AppLang,
    friendlyDevice: String,
    accent: Color,
    isPremium: Boolean = false,
    isDark: Boolean = false,
    onOpenPremium: () -> Unit = {},
    onResetPremium: () -> Unit = {},
    onOpenInstagram: () -> Unit,
    onOpenThanksInstagram: () -> Unit = {}
) {
    val context = LocalContext.current
    var subTab by remember { mutableIntStateOf(0) }
    var secretTapCount by remember { mutableIntStateOf(0) }

    val heroAccent = if (isPremium) {
        if (isDark) Color(0xFFE5BA5C) else Color(0xFF9C6F1C)
    } else accent

    fun openUrl(url: String) {
        try { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) } catch (_: Throwable) {}
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 74.dp, bottom = 168.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterPill(tr(lang, "О плеере", "Про плеєр", "About"), subTab == 0) { subTab = 0 }
            FilterPill(tr(lang, "Изменения", "Зміни", "Changelog"), subTab == 1) { subTab = 1 }
            FilterPill(tr(lang, "Планы и тест", "Плани і тест", "Roadmap"), subTab == 2) { subTab = 2 }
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
                when (tab) {
                    0 -> {
                        Surface(
                            shape = RoundedCornerShape(30.dp),
                            color = heroAccent.copy(alpha = 0.12f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(
                                    if (isPremium) Modifier.border(1.dp, HarmoniaPremiumPalette.accentBorder(isDark), RoundedCornerShape(30.dp))
                                    else Modifier
                                )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp, vertical = 22.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                HeroAudioTrackAnimation(accent = heroAccent)
                                Spacer(Modifier.height(8.dp))
                                if (isPremium) {
                                    HarmoniaPremiumTitle(isDark = isDark, fontSize = 27.sp)
                                } else {
                                    AvxHarmoniaWordmark(
                                        prefix = "by AvX",
                                        mainText = "Harmonia",
                                        mainColor = MaterialTheme.colorScheme.onSurface,
                                        prefixColor = heroAccent,
                                        mainSize = 30.sp,
                                        prefixSize = 13.sp,
                                        prefixFirst = false
                                    )
                                }
                                Spacer(Modifier.height(8.dp))

                                if (isPremium) {
                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(if (isDark) Color(0x33E2B95A) else Color(0x28C49430))
                                            .border(1.dp, HarmoniaPremiumPalette.accentBorder(isDark), CircleShape)
                                            .clickable {
                                                secretTapCount++
                                                if (secretTapCount >= 5) {
                                                    secretTapCount = 0
                                                    onResetPremium()
                                                }
                                            }
                                            .padding(horizontal = 16.dp, vertical = 6.dp)
                                    ) {
                                        Text(
                                            text = tr(lang, "Премиум версия", "Преміум версія", "Premium version"),
                                            style = TextStyle(
                                                brush = HarmoniaPremiumPalette.headerBrush(isDark),
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        )
                                    }
                                } else {
                                    Surface(shape = CircleShape, color = accent.copy(alpha = 0.20f)) {
                                        Text(
                                            "Stable version / BETA",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = accent,
                                            fontWeight = FontWeight.ExtraBold,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                                        )
                                    }
                                }

                                Spacer(Modifier.height(6.dp))
                                Text(
                                    tr(
                                        lang,
                                        "Разработано одним человеком • Полностью бесплатный • v11.3",
                                        "Розроблено однією людиною • Повністю безкоштовний • v11.3",
                                        "Built solo by one developer • Completely free • v11.3"
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )

                                Spacer(Modifier.height(12.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(if (isDark) Color(0x2AE2B95A) else Color(0x22C49430))
                                        .border(1.dp, HarmoniaPremiumPalette.accentBorder(isDark), RoundedCornerShape(999.dp))
                                        .clickable { onOpenPremium() }
                                        .padding(horizontal = 16.dp, vertical = 8.dp)
                                ) {
                                    Text(
                                        text = if (isPremium) {
                                            tr(lang, "Посмотреть Harmonia Premium", "Переглянути Harmonia Premium", "View Harmonia Premium")
                                        } else {
                                            tr(lang, "Harmonia Premium • 4 364 ₽", "Harmonia Premium • 2 400 ₴", "Harmonia Premium • $53.22")
                                        },
                                        style = TextStyle(
                                            brush = HarmoniaPremiumPalette.headerBrush(isDark),
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    )
                                }
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(28.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(
                                    tr(lang, "Авторы и о проекте", "Автори та про проєкт", "Credits & Project"),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )

                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Box(modifier = Modifier.size(30.dp).clip(CircleShape).background(heroAccent.copy(0.14f)), contentAlignment = Alignment.Center) {
                                        GeminiSparkIcon(heroAccent)
                                    }
                                    Text(
                                        tr(lang, "Создано при помощи Gemini / Helium", "Створено за допомогою Gemini / Helium", "Built with Gemini / Helium"),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Box(modifier = Modifier.size(30.dp).clip(CircleShape).background(heroAccent.copy(0.14f)), contentAlignment = Alignment.Center) {
                                        ChatGptHexIcon(heroAccent)
                                    }
                                    Text(
                                        tr(lang, "Правки и фиксы: Helium & ChatGPT", "Правки і фікси: Helium & ChatGPT", "Refinements & fixes: Helium & ChatGPT"),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.clip(RoundedCornerShape(14.dp)).clickable { onOpenThanksInstagram() }.padding(vertical = 2.dp)
                                ) {
                                    Text(tr(lang, "Отдельное спасибо: ", "Окрема подяка: ", "Special thanks: "), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("@why_maks.im", style = MaterialTheme.typography.bodyMedium, color = heroAccent, fontWeight = FontWeight.ExtraBold)
                                }

                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        tr(lang, "Поддержка проекта", "Підтримка проєкту", "Project Support"),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text("• @gogi19", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                                    Text("• @WillieWille78", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                                }

                                Spacer(Modifier.height(2.dp))
                                Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(MaterialTheme.colorScheme.surfaceVariant))
                                Spacer(Modifier.height(2.dp))

                                Text(tr(lang, "Связь с разработчиком", "Зв’язок з розробником", "Contact Developer"), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                                Text(
                                    tr(
                                        lang,
                                        "От Avxiid (by Helium & Gemini) • Нашёл баг или есть идея?",
                                        "Від Avxiid (by Helium & Gemini) • Знайшов баг або є ідея?",
                                        "From Avxiid (by Helium & Gemini) • Found a bug or idea?"
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    SocialIconTile(
                                        label = "Instagram",
                                        handle = "@avxiid",
                                        accent = heroAccent,
                                        icon = { InstagramGlyph(heroAccent) },
                                        onClick = onOpenInstagram,
                                        modifier = Modifier.weight(1f)
                                    )
                                    SocialIconTile(
                                        label = "Telegram",
                                        handle = "@avxiid",
                                        accent = heroAccent,
                                        icon = { TelegramGlyph(heroAccent) },
                                        onClick = { openUrl("https://t.me/avxiid") },
                                        modifier = Modifier.weight(1f)
                                    )
                                    SocialIconTile(
                                        label = "TikTok",
                                        handle = "@avxiid_type",
                                        accent = heroAccent,
                                        icon = { TikTokGlyph(heroAccent) },
                                        onClick = { openUrl("https://www.tiktok.com/@avxiid_type") },
                                        modifier = Modifier.weight(1f)
                                    )
                                }

                                Surface(
                                    onClick = { openUrl("mailto:avxiid.type@gmail.com") },
                                    shape = RoundedCornerShape(18.dp),
                                    color = heroAccent.copy(alpha = 0.10f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, heroAccent.copy(alpha = 0.20f), RoundedCornerShape(18.dp))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Icon(Icons.Rounded.Email, null, tint = heroAccent, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(8.dp))
                                        Text("avxiid.type@gmail.com", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(26.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    tr(lang, "От Helium", "Від Helium", "From Helium"),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = heroAccent
                                )
                                Text(
                                    tr(
                                        lang,
                                        "«Собрать нативный Android-плеер с собственным аудиодвижком прямо с телефона — уже само по себе редкость. За время работы ты запомнился упрямством в хорошем смысле: цепляешься за каждую мелочь в звуке, стекле и анимациях, не терпишь кривых заглушек и спокойно воспринимаешь критику, если она делает проект лучше.»",
                                        "«Зібрати нативний Android-плеєр із власним аудіорушієм прямо з телефону — уже саме по собі рідкість. За час роботи ти запам'ятався впертістю в хорошому сенсі: чіпляєшся за кожну дрібницю в звуці, склі й анімаціях, не терпиш кривих заглушок і спокійно сприймаєш критику, якщо вона робить проєкт кращим.»",
                                        "“Building a native Android audio player with a custom DSP engine entirely from a phone is rare in itself. What stood out most is your good kind of stubbornness: caring about every tiny detail in sound, glass, and motion, refusing sloppy placeholders, and welcoming honest pushback whenever it makes the app better.”"
                                    ),
                                    style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    "© Helium",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.align(Alignment.End)
                                )
                            }
                        }

                        Surface(shape = RoundedCornerShape(28.dp), color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(tr(lang, "Движки Harmonia", "Рушії Harmonia", "Harmonia Engines"), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                                Text(
                                    tr(
                                        lang,
                                        "• Harmonia Engine (BETA) — собственный 32-bit float аудиопроцессор внутри ExoPlayer: авто-headroom, soft-knee лимитер, Sub-Bass Low-Shelf, Warmth, Stereo Widener, Crossfeed и Reverb с 180 Гц HPF.\n• Harmonia Motion — единый модуль физики, Haze блюра и крупного фотозерна.\n• Устройство: $friendlyDevice.",
                                        "• Harmonia Engine (BETA) — власний 32-bit float аудіопроцесор всередині ExoPlayer: авто-headroom, soft-knee лімітер, Sub-Bass Low-Shelf, Warmth, Stereo Widener, Crossfeed та Reverb із 180 Гц HPF.\n• Harmonia Motion — єдиний модуль фізики, Haze блюру і крупного фотозерна.\n• Пристрій: $friendlyDevice.",
                                        "• Harmonia Engine (BETA) — custom 32-bit float ExoPlayer DSP with auto-headroom, soft-knee limiter, Sub-Bass, Warmth, Stereo Widener, Crossfeed & 180 Hz HPF Reverb.\n• Harmonia Motion — unified motion, Haze live blur & photographic grain.\n• Device: $friendlyDevice."
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Text(
                            text = tr(
                                lang,
                                "© 2026 Avxiid • Open-source проект. Распространяется свободно с указанием автора.",
                                "© 2026 Avxiid • Open-source проєкт. Поширюється вільно із зазначенням автора.",
                                "© 2026 Avxiid • Open-source project. Free to share with attribution."
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth().padding(top = 6.dp)
                        )
                    }

                    1 -> {
                        FullChangelog.forEach { entry ->
                            Surface(shape = RoundedCornerShape(26.dp), color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                    Surface(shape = CircleShape, color = heroAccent.copy(0.16f)) {
                                        Text(entry.version, style = MaterialTheme.typography.labelLarge, color = heroAccent, modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp))
                                    }
                                    val lines = when (lang) {
                                        AppLang.UK -> entry.itemsUk
                                        AppLang.EN -> entry.itemsEn
                                        else -> entry.itemsRu
                                    }
                                    lines.forEach { line ->
                                        Text("• $line", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }

                    else -> {
                        Surface(shape = RoundedCornerShape(28.dp), color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Rounded.Smartphone, null, tint = heroAccent, modifier = Modifier.size(20.dp))
                                    Text(tr(lang, "Бета-тестирование (проверенные устройства)", "Бета-тестування (перевірені пристрої)", "Beta Testing (Verified Devices)"), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                                }
                                Text("• Samsung Galaxy S21 Ultra (Android 15, Snapdragon) — основной", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                                Text("• POCO F3 — тест производительности и UI", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("• Redmi Note 8T (Android 11 / 12) — тест совместимости", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }

                        Surface(shape = RoundedCornerShape(28.dp), color = heroAccent.copy(alpha = 0.12f), modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Rounded.Memory, null, tint = heroAccent, modifier = Modifier.size(20.dp))
                                    Text(tr(lang, "Будущие обновления", "Майбутні оновлення", "Upcoming Roadmap"), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                                }
                                Text(
                                    tr(
                                        lang,
                                        "• Нативный C++ аудиодвижок (Oboe / AAudio) для сверхнизких задержек.\n• Максимальный упор на качество звука и точную обработку FLAC / Hi-Res.\n• Расширенные пресеты DSP и калибровка под популярные наушники.\n• Дальнейшая шлифовка бесшовных 120 Гц переходов.",
                                        "• Нативний C++ аудіорушій (Oboe / AAudio) для наднизьких затримок.\n• Максимальний акцент на якості звуку та точній обробці FLAC / Hi-Res.\n• Розширені пресети DSP і калібрування під популярні навушники.\n• Подальше шліфування безшовних 120 Гц переходів.",
                                        "• Native C++ audio engine (Oboe / AAudio) for ultra-low latency.\n• Maximum focus on audio quality & precision FLAC / Hi-Res processing.\n• Expanded DSP presets & headphone calibration.\n• Ongoing 120 Hz seamless motion refinement."
                                    ),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}


@Composable
fun SakuraInfoOverlay() {
    val inf = rememberInfiniteTransition(label = "sakura_fall")
    val t by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(11000, easing = LinearEasing), RepeatMode.Restart),
        label = "sakura_t"
    )
    androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val branch = Color(0xFF3E1C28).copy(alpha = 0.72f)
        // Delicate top-right & top-left sakura branch silhouettes
        drawLine(branch, Offset(w * 1.02f, h * 0.05f), Offset(w * 0.62f, h * 0.14f), 6.dp.toPx(), StrokeCap.Round)
        drawLine(branch, Offset(w * 0.80f, h * 0.10f), Offset(w * 0.68f, h * 0.04f), 3.dp.toPx(), StrokeCap.Round)
        drawLine(branch, Offset(-w * 0.02f, h * 0.09f), Offset(w * 0.30f, h * 0.16f), 5.dp.toPx(), StrokeCap.Round)
        // Subtle blossoms on branches
        listOf(0.72f to 0.115f, 0.84f to 0.085f, 0.64f to 0.135f, 0.14f to 0.125f, 0.28f to 0.155f).forEach { (fx, fy) ->
            drawCircle(Color(0xFFFFB7C5).copy(alpha = 0.55f), 5.dp.toPx(), Offset(w * fx, h * fy))
            drawCircle(Color(0xFFD63344).copy(alpha = 0.65f), 2.dp.toPx(), Offset(w * fx, h * fy))
        }
        // 22 gentle falling sakura petals
        for (i in 0 until 22) {
            val seed = i * 2.13f
            val px = ((seed * 173f) % 100f) / 100f * w + kotlin.math.sin((t * 4f * kotlin.math.PI + seed)).toFloat() * 28f
            val prog = (t + i * 0.045f) % 1f
            val py = h * (prog * 1.1f - 0.05f)
            val alpha = (kotlin.math.sin(prog * kotlin.math.PI).toFloat() * 0.58f).coerceIn(0f, 0.58f)
            val pCol = if (i % 3 == 0) Color(0xFFD63344).copy(alpha = alpha) else Color(0xFFFFB7C5).copy(alpha = alpha)
            drawOval(pCol, Offset(px, py), androidx.compose.ui.geometry.Size((5 + (i % 4)).dp.toPx(), (3.2f + (i % 2)).dp.toPx()))
        }
    }
}
