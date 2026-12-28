package com.avxiid.harmonia

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.OfflineBolt
import androidx.compose.material.icons.rounded.Speaker
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/**
 * Full-screen everyday launch splash (~750 ms) shown on cold start.
 */
@Composable
fun HarmoniaSplashScreen(lang: AppLang, accent: Color) {
    val pulse by rememberInfiniteTransition(label = "splash_pulse").animateFloat(
        initialValue = 0.94f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(tween(720, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "splash_scale"
    )
    val barWave by rememberInfiniteTransition(label = "splash_wave").animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(640, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "splash_bars"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(92.dp)
                    .scale(pulse)
                    .clip(RoundedCornerShape(30.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(48.dp)) {
                    val heights = listOf(0.45f * barWave, 1f, 0.72f * barWave, 0.5f)
                    val gap = size.width * 0.12f
                    val bw = (size.width - gap * 3) / 4f
                    heights.forEachIndexed { idx, hf ->
                        val h = (size.height * hf).coerceAtLeast(size.height * 0.25f)
                        drawRoundRect(
                            color = accent,
                            topLeft = Offset(idx * (bw + gap), (size.height - h) / 2f),
                            size = Size(bw, h),
                            cornerRadius = CornerRadius(bw / 2f, bw / 2f)
                        )
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
            Text(
                text = "Harmonia for S21U",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = tr(lang, "От Avxiid", "Від Avxiid", "From Avxiid"),
                style = MaterialTheme.typography.labelLarge,
                color = accent
            )
        }
    }
}

/**
 * Custom vector Canvas flags (NO emojis!).
 * Russian uses the requested white-blue-white flag.
 */
@Composable
private fun VectorFlag(lang: AppLang, modifier: Modifier = Modifier) {
    Canvas(
        modifier = modifier
            .size(width = 44.dp, height = 30.dp)
            .clip(RoundedCornerShape(8.dp))
            .border(1.dp, MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.28f), RoundedCornerShape(8.dp))
    ) {
        val w = size.width
        val h = size.height
        when (lang) {
            AppLang.UK -> {
                drawRect(color = Color(0xFF0057B7), topLeft = Offset.Zero, size = Size(w, h / 2f))
                drawRect(color = Color(0xFFFFD700), topLeft = Offset(0f, h / 2f), size = Size(w, h / 2f))
            }
            AppLang.RU -> {
                // White-blue-white flag
                drawRect(color = Color(0xFFFFFFFF), topLeft = Offset.Zero, size = Size(w, h / 3f))
                drawRect(color = Color(0xFF0057B7), topLeft = Offset(0f, h / 3f), size = Size(w, h / 3f))
                drawRect(color = Color(0xFFFFFFFF), topLeft = Offset(0f, (h / 3f) * 2f), size = Size(w, h / 3f))
            }
            AppLang.EN -> {
                // Clean minimalist Union Jack
                drawRect(color = Color(0xFF012169), topLeft = Offset.Zero, size = size)
                drawLine(Color.White, Offset(0f, 0f), Offset(w, h), strokeWidth = 8f)
                drawLine(Color.White, Offset(w, 0f), Offset(0f, h), strokeWidth = 8f)
                drawLine(Color(0xFFC8102E), Offset(0f, 0f), Offset(w, h), strokeWidth = 3.5f)
                drawLine(Color(0xFFC8102E), Offset(w, 0f), Offset(0f, h), strokeWidth = 3.5f)
                drawRect(Color.White, Offset(w * 0.40f, 0f), Size(w * 0.20f, h))
                drawRect(Color.White, Offset(0f, h * 0.34f), Size(w, h * 0.32f))
                drawRect(Color(0xFFC8102E), Offset(w * 0.44f, 0f), Size(w * 0.12f, h))
                drawRect(Color(0xFFC8102E), Offset(0f, h * 0.41f), Size(w, h * 0.18f))
            }
        }
    }
}

/**
 * Full-screen 3-step First Launch Onboarding:
 * 1) Language (custom vector flags)
 * 2) Theme & Accent (incl. adaptive monochrome)
 * 3) Mini Feature Overview (NO live spectrum) + animated BETA / in-development card
 */
@Composable
fun OnboardingScreen(
    lang: AppLang,
    themeMode: AppThemeMode,
    accentIndex: Int,
    accentSwatches: List<Color>,
    accent: Color,
    onLangChange: (AppLang) -> Unit,
    onThemeChange: (AppThemeMode) -> Unit,
    onAccentChange: (Int) -> Unit,
    onHaptic: () -> Unit,
    onFinish: () -> Unit
) {
    var step by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 22.dp, vertical = 14.dp)
    ) {
        // Top bar: step dots + Skip button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (i in 0..2) {
                    Box(
                        modifier = Modifier
                            .height(8.dp)
                            .width(if (i == step) 28.dp else 10.dp)
                            .clip(CircleShape)
                            .background(if (i == step) accent else MaterialTheme.colorScheme.surfaceVariant)
                    )
                }
            }
            TextButton(onClick = { onHaptic(); onFinish() }) {
                Text(
                    text = tr(lang, "Пропустить", "Пропустити", "Skip"),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }

        Spacer(Modifier.height(18.dp))

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            AnimatedContent(
                targetState = step,
                transitionSpec = {
                    val dir = if (targetState > initialState) 1 else -1
                    (slideInHorizontally(tween(280, easing = FastOutSlowInEasing)) { (it / 4) * dir } + fadeIn(tween(220))) togetherWith
                        (slideOutHorizontally(tween(220)) { -(it / 6) * dir } + fadeOut(tween(150)))
                },
                label = "onboarding_step"
            ) { s ->
                when (s) {
                    0 -> {
                        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(
                                text = tr(lang, "Выбери язык", "Обери мову", "Choose language"),
                                style = MaterialTheme.typography.displaySmall,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = tr(lang, "Интерфейс Harmonia for S21U мгновенно переключится.", "Інтерфейс Harmonia for S21U миттєво перемкнеться.", "Harmonia for S21U updates immediately."),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(12.dp))
                            AppLang.entries.forEach { item ->
                                val selected = item == lang
                                Surface(
                                    onClick = { onHaptic(); onLangChange(item) },
                                    shape = RoundedCornerShape(26.dp),
                                    color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        VectorFlag(lang = item)
                                        Spacer(Modifier.width(16.dp))
                                        Text(
                                            text = item.label,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.weight(1f)
                                        )
                                        if (selected) {
                                            Box(
                                                modifier = Modifier.size(28.dp).clip(CircleShape).background(accent),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(Icons.Rounded.Check, null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(16.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    1 -> {
                        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Text(
                                text = tr(lang, "Тема и цвет", "Тема та колір", "Theme & color"),
                                style = MaterialTheme.typography.displaySmall,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = tr(lang, "Включая чистый OLED и чёрно-белый акцент.", "Включаючи чистий OLED і чорно-білий акцент.", "Includes true OLED and monochrome accent."),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(4.dp))

                            // Theme cards
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                AppThemeMode.entries.forEach { m ->
                                    val sel = m == themeMode
                                    Surface(
                                        onClick = { onHaptic(); onThemeChange(m) },
                                        shape = RoundedCornerShape(22.dp),
                                        color = if (sel) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 13.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Text(tr(lang, m.labelRu, m.labelUk, m.labelEn), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
                                            if (sel) Icon(Icons.Rounded.Check, null, tint = accent, modifier = Modifier.size(20.dp))
                                        }
                                    }
                                }
                            }

                            Spacer(Modifier.height(6.dp))
                            Text(tr(lang, "Акцент (последний — ч/б)", "Акцент (останній — ч/б)", "Accent (last is B/W)"), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                accentSwatches.forEachIndexed { idx, col ->
                                    val sel = idx == accentIndex
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(col)
                                            .border(
                                                width = if (sel) 2.5.dp else 1.dp,
                                                color = if (sel) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.onSurfaceVariant.copy(0.25f),
                                                shape = CircleShape
                                            )
                                            .clickable { onHaptic(); onAccentChange(idx) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (sel) Icon(Icons.Rounded.Check, null, tint = if (col == Color.White) Color.Black else Color.White, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }

                            // Live preview strip
                            Surface(
                                shape = RoundedCornerShape(24.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Box(modifier = Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(accent), contentAlignment = Alignment.Center) {
                                        Icon(Icons.Rounded.GraphicEq, null, tint = MaterialTheme.colorScheme.onPrimary)
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column {
                                        Text("Harmonia for S21U", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                                        Text(tr(lang, "Предпросмотр стиля", "Попередній перегляд", "Live style preview"), style = MaterialTheme.typography.bodySmall, color = accent)
                                    }
                                }
                            }
                        }
                    }

                    else -> {
                        val betaPulse by rememberInfiniteTransition(label = "beta_pulse").animateFloat(
                            initialValue = 0.45f,
                            targetValue = 1f,
                            animationSpec = infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
                            label = "beta_alpha"
                        )
                        val shimmer by rememberInfiniteTransition(label = "beta_bar").animateFloat(
                            initialValue = 0f,
                            targetValue = 1f,
                            animationSpec = infiniteRepeatable(tween(2200, easing = LinearEasing), RepeatMode.Restart),
                            label = "beta_prog"
                        )

                        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(
                                text = tr(lang, "Что умеет плеер", "Що вміє плеєр", "Highlights"),
                                style = MaterialTheme.typography.displaySmall,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            FeatureMiniCard(
                                icon = Icons.Rounded.MusicNote,
                                title = tr(lang, "Честная карта громкости", "Чесна карта гучності", "Real RMS Waveform"),
                                desc = tr(lang, "Плавный зум при удержании и кэш на диске.", "Плавний зум при утриманні та кеш на диску.", "Smooth hold-to-zoom waveform cached to disk."),
                                accent = accent
                            )
                            FeatureMiniCard(
                                icon = Icons.Rounded.Speaker,
                                title = tr(lang, "Тюнинг под Galaxy S21 Ultra", "Тюнінг під Galaxy S21 Ultra", "Galaxy S21 Ultra Tuning"),
                                desc = tr(lang, "Warm Bass, баланс динамиков и EQ без root.", "Warm Bass, баланс динаміків і EQ без root.", "Warm Bass, speaker balance & EQ without root."),
                                accent = accent
                            )
                            FeatureMiniCard(
                                icon = Icons.Rounded.OfflineBolt,
                                title = tr(lang, "100% оффлайн и бесплатно", "100% офлайн і безкоштовно", "100% offline & free"),
                                desc = tr(lang, "Без рекламы, трекеров и лишнего мусора.", "Без реклами, трекерів і зайвого сміття.", "Zero ads, zero trackers, smooth 120 Hz."),
                                accent = accent
                            )

                            Spacer(Modifier.height(4.dp))

                            // Animated BETA / In Development status card
                            Surface(
                                shape = RoundedCornerShape(26.dp),
                                color = accent.copy(alpha = 0.14f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(10.dp)
                                                .alpha(betaPulse)
                                                .clip(CircleShape)
                                                .background(accent)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = tr(lang, "АКТИВНАЯ РАЗРАБОТКА • BETA", "АКТИВНА РОЗРОБКА • BETA", "ACTIVE DEVELOPMENT • BETA"),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = accent
                                        )
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = tr(
                                            lang,
                                            "Часть функций и аудиодвижков ещё в бете и активно дорабатывается.",
                                            "Частина функцій і аудіорушіїв ще в беті та активно допрацьовується.",
                                            "Several audio engines and features are in active beta development."
                                        ),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(Modifier.height(10.dp))
                                    Canvas(modifier = Modifier.fillMaxWidth().height(6.dp)) {
                                        drawRoundRect(color = accent.copy(0.2f), size = size, cornerRadius = CornerRadius(6f, 6f))
                                        val segW = size.width * 0.36f
                                        val startX = (size.width - segW) * shimmer
                                        drawRoundRect(color = accent, topLeft = Offset(startX, 0f), size = Size(segW, size.height), cornerRadius = CornerRadius(6f, 6f))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Bottom primary button
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (step > 0) {
                Surface(
                    onClick = { onHaptic(); step-- },
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.height(54.dp)
                ) {
                    Box(modifier = Modifier.padding(horizontal = 22.dp), contentAlignment = Alignment.Center) {
                        Text(tr(lang, "Назад", "Назад", "Back"), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
            Button(
                onClick = {
                    onHaptic()
                    if (step < 2) step++ else onFinish()
                },
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = accent),
                modifier = Modifier.weight(1f).height(54.dp)
            ) {
                Text(
                    text = if (step < 2) tr(lang, "Далее", "Далі", "Next") else tr(lang, "Сохранить и начать", "Зберегти і почати", "Save & Start"),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimary,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun FeatureMiniCard(icon: ImageVector, title: String, desc: String, accent: Color) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(44.dp).clip(RoundedCornerShape(15.dp)).background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = accent, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                Text(desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
