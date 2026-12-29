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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun HarmoniaSplashScreen(lang: AppLang, accent: Color) {
    val pulse by rememberInfiniteTransition(label = "splash_pulse").animateFloat(
        initialValue = 0.94f, targetValue = 1.04f,
        animationSpec = infiniteRepeatable(tween(720, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "splash_scale"
    )
    val barWave by rememberInfiniteTransition(label = "splash_wave").animateFloat(
        initialValue = 0.45f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(640, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "splash_bars"
    )

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier.size(92.dp).scale(pulse).clip(RoundedCornerShape(30.dp)).background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(48.dp)) {
                    val heights = listOf(0.45f * barWave, 1f, 0.72f * barWave, 0.5f)
                    val gap = size.width * 0.12f
                    val bw = (size.width - gap * 3) / 4f
                    heights.forEachIndexed { idx, hf ->
                        val h = (size.height * hf).coerceAtLeast(size.height * 0.25f)
                        drawRoundRect(accent, Offset(idx * (bw + gap), (size.height - h) / 2f), Size(bw, h), CornerRadius(bw / 2f, bw / 2f))
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
            Text("Harmonia for S21U", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onBackground)
            Spacer(Modifier.height(6.dp))
            Text(tr(lang, "От Avxiid", "Від Avxiid", "From Avxiid"), style = MaterialTheme.typography.labelLarge, color = accent)
        }
    }
}

@Composable
private fun VectorFlag(lang: AppLang, modifier: Modifier = Modifier) {
    Canvas(
        modifier = modifier
            .size(width = 44.dp, height = 30.dp)
            .clip(RoundedCornerShape(8.dp))
            .border(1.dp, MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.28f), RoundedCornerShape(8.dp))
    ) {
        val w = size.width; val h = size.height
        when (lang) {
            AppLang.UK -> {
                drawRect(Color(0xFF0057B7), Offset.Zero, Size(w, h / 2f))
                drawRect(Color(0xFFFFD700), Offset(0f, h / 2f), Size(w, h / 2f))
            }
            AppLang.RU -> {
                drawRect(Color(0xFFFFFFFF), Offset.Zero, Size(w, h / 3f))
                drawRect(Color(0xFF0057B7), Offset(0f, h / 3f), Size(w, h / 3f))
                drawRect(Color(0xFFFFFFFF), Offset(0f, (h / 3f) * 2f), Size(w, h / 3f))
            }
            AppLang.EN -> {
                drawRect(Color(0xFF012169), Offset.Zero, size)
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
 * Seamless looping harmonic wave ribbon replacing the old linear BETA bar.
 */
@Composable
private fun SeamlessBetaWaveRibbon(accent: Color) {
    val phase by rememberInfiniteTransition(label = "beta_ribbon").animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(2600, easing = LinearEasing), RepeatMode.Restart),
        label = "beta_ribbon_phase"
    )
    Canvas(modifier = Modifier.fillMaxWidth().height(18.dp)) {
        val midY = size.height / 2f
        val path = Path()
        val backPath = Path()
        for (i in 0..64) {
            val t = i / 64f
            val x = size.width * t
            val env = sin(t * PI).toFloat()
            val y1 = midY + sin(t * 14f + phase) * 5.2f * env
            val y2 = midY + sin(t * 10f - phase) * 3.8f * env
            if (i == 0) {
                path.moveTo(x, y1)
                backPath.moveTo(x, y2)
            } else {
                path.lineTo(x, y1)
                backPath.lineTo(x, y2)
            }
        }
        drawLine(accent.copy(0.16f), Offset(0f, midY), Offset(size.width, midY), strokeWidth = 5f, cap = StrokeCap.Round)
        drawPath(backPath, Brush.horizontalGradient(listOf(Color.Transparent, accent.copy(0.45f), Color.Transparent)), style = Stroke(3.2f, cap = StrokeCap.Round))
        drawPath(path, Brush.horizontalGradient(listOf(Color.Transparent, accent, accent.copy(0.85f), Color.Transparent)), style = Stroke(4.2f, cap = StrokeCap.Round))
    }
}

/**
 * First-launch device detection radar animation (~1.8 s) before onboarding steps.
 */
@Composable
private fun DeviceScanIntro(lang: AppLang, friendlyDevice: String, accent: Color) {
    val phase by rememberInfiniteTransition(label = "dev_scan").animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1500, easing = LinearEasing), RepeatMode.Restart),
        label = "dev_scan_p"
    )
    val isS21U = isRealGalaxyS21Ultra()

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(horizontal = 32.dp)) {
            Box(modifier = Modifier.size(168.dp), contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val rMax = size.minDimension / 2f
                    for (k in 0..2) {
                        val p = (phase + k * 0.33f) % 1f
                        drawCircle(
                            color = accent.copy(alpha = (1f - p) * 0.45f),
                            radius = rMax * (0.28f + p * 0.72f),
                            style = Stroke(width = 4f)
                        )
                    }
                    drawCircle(color = accent.copy(alpha = 0.16f), radius = rMax * 0.36f)
                }
                Icon(Icons.Rounded.GraphicEq, null, tint = accent, modifier = Modifier.size(40.dp))
            }
            Spacer(Modifier.height(20.dp))
            Text(
                text = tr(lang, "Определяем устройство…", "Визначаємо пристрій…", "Detecting device…"),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))
            Surface(shape = CircleShape, color = accent.copy(0.14f)) {
                Text(
                    text = "$friendlyDevice • ${if (isS21U) "S21U Profile" else "Universal Audio"}",
                    style = MaterialTheme.typography.labelLarge,
                    color = accent,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp)
                )
            }
        }
    }
}

@Composable
fun OnboardingScreen(
    lang: AppLang,
    themeMode: AppThemeMode,
    accentIndex: Int,
    accentSwatches: List<Color>,
    accent: Color,
    friendlyDevice: String,
    onLangChange: (AppLang) -> Unit,
    onThemeChange: (AppThemeMode) -> Unit,
    onAccentChange: (Int) -> Unit,
    onHaptic: () -> Unit,
    onFinish: () -> Unit
) {
    var scanning by remember { mutableStateOf(true) }
    var step by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        delay(1850L)
        scanning = false
    }

    if (scanning) {
        DeviceScanIntro(lang = lang, friendlyDevice = friendlyDevice, accent = accent)
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 22.dp, vertical = 14.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (i in 0..2) {
                    Box(modifier = Modifier.height(8.dp).width(if (i == step) 28.dp else 10.dp).clip(CircleShape).background(if (i == step) accent else MaterialTheme.colorScheme.surfaceVariant))
                }
            }
            TextButton(onClick = { onHaptic(); onFinish() }) {
                Text(tr(lang, "Пропустить", "Пропустити", "Skip"), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelLarge)
            }
        }

        Spacer(Modifier.height(14.dp))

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
                    0 -> Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(tr(lang, "Выбери язык", "Обери мову", "Choose language"), style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.onBackground)
                        Text(tr(lang, "Интерфейс мгновенно переключится.", "Інтерфейс миттєво перемкнеться.", "Interface updates immediately."), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(10.dp))
                        AppLang.entries.forEach { item ->
                            val selected = item == lang
                            Surface(onClick = { onHaptic(); onLangChange(item) }, shape = RoundedCornerShape(26.dp), color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
                                Row(modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                                    VectorFlag(item)
                                    Spacer(Modifier.width(16.dp))
                                    Text(item.label, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
                                    if (selected) Box(modifier = Modifier.size(28.dp).clip(CircleShape).background(accent), contentAlignment = Alignment.Center) {
                                        Icon(Icons.Rounded.Check, null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }

                    1 -> Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(tr(lang, "Тема и цвет", "Тема та колір", "Theme & color"), style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.onBackground)
                        AppThemeMode.entries.forEach { m ->
                            val sel = m == themeMode
                            Surface(onClick = { onHaptic(); onThemeChange(m) }, shape = RoundedCornerShape(22.dp), color = if (sel) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
                                Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text(tr(lang, m.labelRu, m.labelUk, m.labelEn), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
                                    if (sel) Icon(Icons.Rounded.Check, null, tint = accent, modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(tr(lang, "Акцент (включая ч/б)", "Акцент (включаючи ч/б)", "Accent (incl. B/W)"), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        accentSwatches.chunked(6).forEachIndexed { rowIdx, rowColors ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                rowColors.forEachIndexed { colIdx, col ->
                                    val idx = rowIdx * 6 + colIdx
                                    val sel = idx == accentIndex
                                    Box(
                                        modifier = Modifier.size(40.dp).clip(CircleShape).background(col)
                                            .border(if (sel) 2.5.dp else 1.dp, if (sel) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.onSurfaceVariant.copy(0.25f), CircleShape)
                                            .clickable { onHaptic(); onAccentChange(idx) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (sel) Icon(Icons.Rounded.Check, null, tint = if (col == Color.White) Color.Black else Color.White, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }

                    else -> {
                        val betaPulse by rememberInfiniteTransition(label = "beta_pulse").animateFloat(0.45f, 1f, infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "beta_alpha")
                        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(tr(lang, "Что умеет плеер", "Що вміє плеєр", "Highlights"), style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.onBackground)
                            FeatureMiniCard(Icons.Rounded.MusicNote, tr(lang, "Честная карта громкости", "Чесна карта гучності", "Real RMS Waveform"), tr(lang, "Плавный зум при удержании и кэш на диске.", "Плавний зум при утриманні та кеш на диску.", "Smooth hold-to-zoom waveform cached to disk."), accent)
                            FeatureMiniCard(Icons.Rounded.Speaker, tr(lang, "Профили устройств", "Профілі пристроїв", "Device Profiles"), tr(lang, "Режим S21 Ultra активируется только на S21 Ultra.", "Режим S21 Ultra активується лише на S21 Ultra.", "S21 Ultra profile locks exclusively to S21 Ultra."), accent)
                            FeatureMiniCard(Icons.Rounded.OfflineBolt, tr(lang, "100% оффлайн и бесплатно", "100% офлайн і безкоштовно", "100% offline & free"), tr(lang, "Без рекламы, трекеров и лишнего мусора.", "Без реклами, трекерів і зайвого сміття.", "Zero ads, zero trackers, smooth 120 Hz."), accent)
                            Surface(shape = RoundedCornerShape(26.dp), color = accent.copy(0.14f), modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(modifier = Modifier.size(10.dp).alpha(betaPulse).clip(CircleShape).background(accent))
                                        Spacer(Modifier.width(8.dp))
                                        Text(tr(lang, "АКТИВНАЯ РАЗРАБОТКА • BETA", "АКТИВНА РОЗРОБКА • BETA", "ACTIVE DEVELOPMENT • BETA"), style = MaterialTheme.typography.labelMedium, color = accent)
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Text(tr(lang, "Часть функций и аудиодвижков ещё в бете и активно дорабатывается.", "Частина функцій і аудіорушіїв ще в беті та активно допрацьовується.", "Several audio engines and features are in active beta development."), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Spacer(Modifier.height(10.dp))
                                    SeamlessBetaWaveRibbon(accent = accent)
                                }
                            }
                        }
                    }
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth().padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            if (step > 0) {
                Surface(onClick = { onHaptic(); step-- }, shape = CircleShape, color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.height(54.dp)) {
                    Box(modifier = Modifier.padding(horizontal = 22.dp), contentAlignment = Alignment.Center) {
                        Text(tr(lang, "Назад", "Назад", "Back"), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
            Button(
                onClick = { onHaptic(); if (step < 2) step++ else onFinish() },
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = accent),
                modifier = Modifier.weight(1f).height(54.dp)
            ) {
                Text(if (step < 2) tr(lang, "Далее", "Далі", "Next") else tr(lang, "Сохранить и начать", "Зберегти і почати", "Save & Start"), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}

@Composable
private fun FeatureMiniCard(icon: ImageVector, title: String, desc: String, accent: Color) {
    Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(44.dp).clip(RoundedCornerShape(15.dp)).background(accent.copy(0.16f)), contentAlignment = Alignment.Center) {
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
