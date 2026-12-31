package com.avxiid.harmonia

import androidx.compose.foundation.layout.aspectRatio

import androidx.compose.foundation.layout.widthIn

import androidx.compose.foundation.layout.fillMaxHeight

import kotlin.math.abs

import androidx.compose.ui.graphics.graphicsLayer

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
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.OfflineBolt
import androidx.compose.material.icons.rounded.Speaker
import androidx.compose.material.icons.rounded.TouchApp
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
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun HarmoniaSplashScreen(lang: AppLang, accent: Color) {
    val pulse by rememberInfiniteTransition(label = "splash_pulse").animateFloat(
        0.94f, 1.04f,
        infiniteRepeatable(tween(720, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "splash_scale"
    )
    val barWave by rememberInfiniteTransition(label = "splash_wave").animateFloat(
        0.45f, 1f,
        infiniteRepeatable(tween(640, easing = FastOutSlowInEasing), RepeatMode.Reverse),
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
                            accent,
                            Offset(idx * (bw + gap), (size.height - h) / 2f),
                            Size(bw, h),
                            CornerRadius(bw / 2f, bw / 2f)
                        )
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
            AvxHarmoniaWordmark(
                mainColor = MaterialTheme.colorScheme.onBackground,
                mainSize = 26.sp
            )
            Spacer(Modifier.height(6.dp))
            Text(
                tr(lang, "От Avxiid", "Від Avxiid", "From Avxiid"),
                style = MaterialTheme.typography.labelLarge,
                color = accent
            )
        }
    }
}

@Composable
private fun OnboardingAmbientBackground(accent: Color) {
    // Static lush radial mesh backdrop so step transitions stay locked at 120 Hz with zero jank
    val bgColor = MaterialTheme.colorScheme.background
    val softSecondary = MaterialTheme.colorScheme.primaryContainer

    Canvas(modifier = Modifier.fillMaxSize().background(bgColor)) {
        val w = size.width
        val h = size.height
        val c1 = Offset(w * 0.22f, h * 0.15f)
        val c2 = Offset(w * 0.86f, h * 0.44f)
        val c3 = Offset(w * 0.34f, h * 0.88f)

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(accent.copy(alpha = 0.22f), Color.Transparent),
                center = c1,
                radius = w * 0.88f
            ),
            radius = w * 0.88f,
            center = c1
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(softSecondary.copy(alpha = 0.55f), Color.Transparent),
                center = c2,
                radius = w * 0.92f
            ),
            radius = w * 0.92f,
            center = c2
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(accent.copy(alpha = 0.14f), Color.Transparent),
                center = c3,
                radius = w * 0.78f
            ),
            radius = w * 0.78f,
            center = c3
        )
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
        val w = size.width
        val h = size.height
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

@Composable
private fun DeviceScanIntro(lang: AppLang, friendlyDevice: String, accent: Color) {
    val phase by rememberInfiniteTransition(label = "dev_scan").animateFloat(
        0f, 1f,
        infiniteRepeatable(tween(1500, easing = LinearEasing), RepeatMode.Restart),
        label = "dev_scan_p"
    )
    val isS21U = isRealGalaxyS21Ultra()

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        OnboardingAmbientBackground(accent = accent)
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 32.dp)
        ) {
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
                tr(lang, "Определяем устройство…", "Визначаємо пристрій…", "Detecting device…"),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))
            Surface(shape = CircleShape, color = accent.copy(0.16f)) {
                Text(
                    "$friendlyDevice • ${if (isS21U) "S21U Profile" else "Universal Audio"}",
                    style = MaterialTheme.typography.labelLarge,
                    color = accent,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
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
    playerStyle: PlayerStyle = PlayerStyle.CLASSIC,
    onPlayerStyleChange: (PlayerStyle) -> Unit = {},
    onFinish: () -> Unit
) {
    var scanning by remember { mutableStateOf(true) }
    var step by remember { mutableIntStateOf(0) }
    val totalSteps = 5

    LaunchedEffect(Unit) {
        delay(1750L)
        scanning = false
    }

    if (scanning) {
        DeviceScanIntro(lang = lang, friendlyDevice = friendlyDevice, accent = accent)
        return
    }

    Box(modifier = Modifier.fillMaxSize()) {
        OnboardingAmbientBackground(accent = accent)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 22.dp, vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (i in 0 until totalSteps) {
                        Box(
                            modifier = Modifier
                                .height(8.dp)
                                .width(if (i == step) 28.dp else 10.dp)
                                .clip(CircleShape)
                                .background(
                                    if (i == step) accent
                                    else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.24f)
                                )
                        )
                    }
                }
                TextButton(onClick = { onHaptic(); onFinish() }) {
                    Text(
                        tr(lang, "Пропустить", "Пропустити", "Skip"),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                AnimatedContent(
                    targetState = step,
                    transitionSpec = {
                        fadeIn(tween(180, easing = FastOutSlowInEasing)) togetherWith
                            fadeOut(tween(120, easing = FastOutSlowInEasing))
                    },
                    label = "onboarding_step"
                ) { s ->
                    when (s) {
                        0 -> Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                tr(lang, "Выбери язык", "Обери мову", "Choose language"),
                                style = MaterialTheme.typography.displaySmall,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                tr(lang, "Интерфейс мгновенно переключится.", "Інтерфейс миттєво перемкнеться.", "Interface updates immediately."),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(12.dp))
                            AppLang.entries.forEach { item ->
                                val selected = item == lang
                                Surface(
                                    onClick = { onHaptic(); onLangChange(item) },
                                    shape = RoundedCornerShape(26.dp),
                                    color = if (selected) {
                                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.86f)
                                    } else {
                                        MaterialTheme.colorScheme.surface.copy(alpha = 0.72f)
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(
                                            width = if (selected) 1.5.dp else 1.dp,
                                            color = if (selected) accent.copy(alpha = 0.55f)
                                            else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f),
                                            shape = RoundedCornerShape(26.dp)
                                        )
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        VectorFlag(item)
                                        Spacer(Modifier.width(16.dp))
                                        Text(
                                            item.label,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.weight(1f)
                                        )
                                        if (selected) {
                                            Box(
                                                modifier = Modifier
                                                    .size(28.dp)
                                                    .clip(CircleShape)
                                                    .background(accent),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    Icons.Rounded.Check,
                                                    null,
                                                    tint = MaterialTheme.colorScheme.onPrimary,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        1 -> Column(
                            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                tr(lang, "Тема и цвет", "Тема та колір", "Theme & color"),
                                style = MaterialTheme.typography.displaySmall,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            AppThemeMode.entries.forEach { m ->
                                val sel = m == themeMode
                                val cardBg = if (sel) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surface.copy(alpha = 0.82f)
                                }
                                val isDarkCard = cardBg.luminance() < 0.45f
                                val cardFg = if (isDarkCard) Color(0xFFF6F2EC) else Color(0xFF171513)
                                val checkTint = if (sel) {
                                    if (accent.luminance() < 0.25f && isDarkCard) Color(0xFFF6F2EC)
                                    else if (accent.luminance() > 0.75f && !isDarkCard) Color(0xFF171513)
                                    else accent
                                } else accent
                                Surface(
                                    onClick = { onHaptic(); onThemeChange(m) },
                                    shape = RoundedCornerShape(22.dp),
                                    color = cardBg,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(
                                            width = 1.dp,
                                            color = if (sel) checkTint.copy(0.55f) else MaterialTheme.colorScheme.onSurface.copy(0.08f),
                                            shape = RoundedCornerShape(22.dp)
                                        )
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            tr(lang, m.labelRu, m.labelUk, m.labelEn),
                                            style = MaterialTheme.typography.titleSmall,
                                            color = cardFg,
                                            modifier = Modifier.weight(1f)
                                        )
                                        if (sel) Icon(Icons.Rounded.Check, null, tint = checkTint, modifier = Modifier.size(20.dp))
                                    }
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                tr(lang, "Акцент (включая ч/б)", "Акцент (включаючи ч/б)", "Accent (incl. B/W)"),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            accentSwatches.chunked(6).forEachIndexed { rowIdx, rowColors ->
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    rowColors.forEachIndexed { colIdx, col ->
                                        val idx = rowIdx * 6 + colIdx
                                        val sel = idx == accentIndex
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(CircleShape)
                                                .background(col)
                                                .border(
                                                    if (sel) 2.5.dp else 1.dp,
                                                    if (sel) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.onSurfaceVariant.copy(0.25f),
                                                    CircleShape
                                                )
                                                .clickable { onHaptic(); onAccentChange(idx) },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (sel) Icon(
                                                Icons.Rounded.Check,
                                                null,
                                                tint = if (col == Color.White) Color.Black else Color.White,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        2 -> {
                            val styles = PlayerStyle.entries
                            val initialIdx = styles.indexOf(playerStyle).coerceAtLeast(0)
                            val pagerState = rememberPagerState(initialPage = initialIdx, pageCount = { styles.size })
                            LaunchedEffect(pagerState.currentPage) {
                                val st = styles[pagerState.currentPage]
                                if (st != playerStyle) onPlayerStyleChange(st)
                            }
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    Text(
                                        tr(lang, "Стиль плеера", "Стиль плеєра", "Player Style"),
                                        style = MaterialTheme.typography.displaySmall,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                    Text(
                                        tr(lang, "Листай вбок и выбирай макет главного экрана.", "Гортай вбік і обирай макет головного екрана.", "Swipe sideways to pick your player layout."),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                HorizontalPager(
                                    state = pagerState,
                                    contentPadding = PaddingValues(horizontal = 36.dp),
                                    pageSpacing = 14.dp,
                                    modifier = Modifier.weight(1f).fillMaxWidth()
                                ) { page ->
                                    val st = styles[page]
                                    val sel = page == pagerState.currentPage
                                    val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction).coerceIn(-1.5f, 1.5f)
                                    val absOff = abs(pageOffset).coerceIn(0f, 1f)
                                    val cardScale = 0.88f + (1f - absOff) * 0.12f
                                    val cardAlpha = 0.58f + (1f - absOff) * 0.42f
                                    val stretchX = 1f + (absOff * 0.035f)
                                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Surface(
                                        onClick = { onHaptic(); onPlayerStyleChange(st) },
                                        shape = RoundedCornerShape(30.dp),
                                        color = MaterialTheme.colorScheme.surface.copy(alpha = if (sel) 0.92f else 0.60f),
                                        modifier = Modifier
                                            .fillMaxHeight(0.86f)
                                            .widthIn(max = 260.dp)
                                            .aspectRatio(0.50f, matchHeightConstraintsFirst = true)
                                            .graphicsLayer {
                                                scaleX = cardScale * stretchX
                                                scaleY = cardScale
                                                alpha = cardAlpha
                                                rotationY = -pageOffset * 8f
                                                cameraDistance = 14f * density
                                            }
                                            .border(
                                                if (sel) 2.dp else 1.dp,
                                                if (sel) accent else MaterialTheme.colorScheme.onSurface.copy(0.08f),
                                                RoundedCornerShape(30.dp)
                                            )
                                    ) {
                                        Column(
                                            modifier = Modifier.fillMaxSize().padding(16.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            // Crisp lightweight vector phone wireframe showing exact layout geometry
                                            Canvas(modifier = Modifier.weight(1f).fillMaxWidth().padding(vertical = 6.dp)) {
                                                val w = size.width; val h = size.height
                                                val artCol = accent.copy(alpha = 0.72f)
                                                val softCol = accent.copy(alpha = 0.22f)
                                                val barCol = accent.copy(alpha = 0.42f)
                                                // Top spec pill
                                                drawRoundRect(softCol, Offset(w * 0.14f, h * 0.03f), Size(w * 0.72f, h * 0.055f), CornerRadius(20f, 20f))

                                                when (st) {
                                                    PlayerStyle.CLASSIC -> {
                                                        val sq = kotlin.math.min(w * 0.72f, h * 0.42f)
                                                        drawRoundRect(artCol, Offset((w - sq) / 2f, h * 0.13f), Size(sq, sq), CornerRadius(28f, 28f))
                                                    }
                                                    PlayerStyle.FULL_BLEED -> {
                                                        drawRoundRect(softCol, Offset(0f, 0f), Size(w, h), CornerRadius(28f, 28f))
                                                        drawRoundRect(artCol, Offset(w * 0.08f, h * 0.12f), Size(w * 0.84f, h * 0.46f), CornerRadius(26f, 26f))
                                                    }
                                                    PlayerStyle.VINYL -> {
                                                        val r = kotlin.math.min(w * 0.34f, h * 0.21f)
                                                        val cy = h * 0.34f
                                                        drawCircle(artCol, radius = r, center = Offset(w / 2f, cy))
                                                        drawCircle(Color.Black.copy(0.28f), radius = r * 0.72f, center = Offset(w / 2f, cy), style = Stroke(width = 3f))
                                                        drawCircle(Color.Black.copy(0.55f), radius = r * 0.18f, center = Offset(w / 2f, cy))
                                                    }
                                                    PlayerStyle.COMPACT -> {
                                                        drawRoundRect(softCol, Offset(0f, 0f), Size(w, h * 0.56f), CornerRadius(28f, 28f))
                                                        val sq = kotlin.math.min(w * 0.42f, h * 0.24f)
                                                        drawRoundRect(artCol, Offset((w - sq) / 2f, h * 0.31f), Size(sq, sq), CornerRadius(22f, 22f))
                                                    }
                                                }
                                                // Title + heart
                                                drawRoundRect(barCol, Offset(w * 0.10f, h * 0.63f), Size(w * 0.48f, h * 0.045f), CornerRadius(12f, 12f))
                                                drawRoundRect(softCol, Offset(w * 0.10f, h * 0.69f), Size(w * 0.30f, h * 0.03f), CornerRadius(10f, 10f))
                                                drawCircle(softCol, radius = w * 0.075f, center = Offset(w * 0.82f, h * 0.665f))
                                                // Waveform
                                                for (i in 0..16) {
                                                    val bx = w * (0.10f + i * 0.048f)
                                                    val bh = h * (0.03f + 0.05f * kotlin.math.abs(sin(i * 0.9f)))
                                                    drawRoundRect(if (i < 9) artCol else softCol, Offset(bx, h * 0.78f - bh / 2f), Size(w * 0.025f, bh), CornerRadius(6f, 6f))
                                                }
                                                // Transport buttons
                                                drawCircle(softCol, radius = w * 0.07f, center = Offset(w * 0.30f, h * 0.90f))
                                                drawCircle(artCol, radius = w * 0.10f, center = Offset(w * 0.50f, h * 0.90f))
                                                drawCircle(softCol, radius = w * 0.07f, center = Offset(w * 0.70f, h * 0.90f))
                                            }
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Text(st.label, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                                                Text(tr(lang, st.descRu, st.descUk, st.descEn), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
                                            }
                                        }
                                    }
                                    }
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    styles.forEachIndexed { idx, _ ->
                                        val active = idx == pagerState.currentPage
                                        Box(modifier = Modifier.height(7.dp).width(if (active) 22.dp else 7.dp).clip(CircleShape).background(if (active) accent else MaterialTheme.colorScheme.onSurfaceVariant.copy(0.28f)))
                                    }
                                }
                            }
                        }

                        // Отдельный чистый шаг — только анимации и физика
                        3 -> Column(
                            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Text(
                                tr(lang, "Анимации и физика", "Анімації та фізика", "Motion & Physics"),
                                style = MaterialTheme.typography.displaySmall,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                tr(
                                    lang,
                                    "Единый модуль Harmonia Motion отвечает за плавность переходов, карточек и ползунков.",
                                    "Єдиний модуль Harmonia Motion відповідає за плавність переходів, карток і повзунків.",
                                    "One unified Harmonia Motion engine drives transitions, cards & sliders."
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Surface(
                                shape = RoundedCornerShape(28.dp),
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.80f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, accent.copy(0.22f), RoundedCornerShape(28.dp))
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        tr(lang, "Движок Harmonia Motion", "Рушій Harmonia Motion", "Harmonia Motion Engine"),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        tr(lang, "6 пресетов физики • 120 Гц с автосном LTPO", "6 пресетів фізики • 120 Гц з автосном LTPO", "6 physics presets • 120 Hz LTPO-friendly"),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(Modifier.height(14.dp))
                                    HarmoniaMotionShowcaseBanner(accent = accent)
                                }
                            }

                            FeatureMiniCard(
                                Icons.Rounded.TouchApp,
                                tr(lang, "Мягкий отклик S21 Ultra", "М'який відгук S21 Ultra", "Velvet S21 Ultra Haptics"),
                                tr(lang, "Плавная нарастающая вибрация вместо резких щелчков.", "Плавна наростаюча вібрація замість різких клацань.", "Slow-rise tactile swell instead of harsh clicks."),
                                accent
                            )
                            FeatureMiniCard(
                                Icons.Rounded.AutoAwesome,
                                tr(lang, "Анимации спят на паузе", "Анімації сплять на паузі", "Idle-aware rendering"),
                                tr(lang, "Экономит батарею и не греет телефон в фоне.", "Економить батарею і не гріє телефон у фоні.", "Saves battery and keeps thermals cool."),
                                accent
                            )
                        }

                        // Отдельный чистый шаг — звуковой движок
                        else -> {
                            val betaPulse by rememberInfiniteTransition(label = "beta_pulse").animateFloat(
                                0.45f, 1f,
                                infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
                                label = "beta_alpha"
                            )
                            Column(
                                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    tr(lang, "Звуковой движок", "Звуковий рушій", "Audio Engine"),
                                    style = MaterialTheme.typography.displaySmall,
                                    color = MaterialTheme.colorScheme.onBackground
                                )

                                Surface(
                                    shape = RoundedCornerShape(28.dp),
                                    color = accent.copy(0.14f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, accent.copy(0.28f), RoundedCornerShape(28.dp))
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
                                                "HARMONIA ENGINE • BETA",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = accent
                                            )
                                        }
                                        Spacer(Modifier.height(6.dp))
                                        Text(
                                            tr(
                                                lang,
                                                "Собственный 32-bit float аудиодвижок: Sub-Bass, Warmth, Stereo Widener, Crossfeed и Reverb с защитой от хрипов.",
                                                "Власний 32-bit float аудіорушій: Sub-Bass, Warmth, Stereo Widener, Crossfeed та Reverb із захистом від хрипів.",
                                                "Custom 32-bit float DSP: Sub-Bass, Warmth, Stereo Widener, Crossfeed & Reverb with soft-knee limiter."
                                            ),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Spacer(Modifier.height(12.dp))
                                        HarmoniaEngineWaveBanner(accent = accent, active = true)
                                    }
                                }

                                FeatureMiniCard(
                                    Icons.Rounded.MusicNote,
                                    tr(lang, "Честная карта громкости", "Чесна карта гучності", "Real RMS Waveform"),
                                    tr(lang, "Плавный зум при удержании и кэш на диске.", "Плавний зум при утриманні та кеш на диску.", "Smooth hold-to-zoom waveform cached to disk."),
                                    accent
                                )
                                FeatureMiniCard(
                                    Icons.Rounded.Speaker,
                                    tr(lang, "Профили устройств", "Профілі пристроїв", "Device Profiles"),
                                    tr(lang, "Режим S21 Ultra активируется только на S21 Ultra.", "Режим S21 Ultra активується лише на S21 Ultra.", "S21 Ultra profile locks exclusively to S21 Ultra."),
                                    accent
                                )
                                FeatureMiniCard(
                                    Icons.Rounded.OfflineBolt,
                                    tr(lang, "100% оффлайн и бесплатно", "100% офлайн і безкоштовно", "100% offline & free"),
                                    tr(lang, "Без рекламы, трекеров и лишнего мусора.", "Без реклами, трекерів і зайвого сміття.", "Zero ads, zero trackers, smooth 120 Hz."),
                                    accent
                                )
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (step > 0) {
                    Surface(
                        onClick = { onHaptic(); step-- },
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f),
                        modifier = Modifier.height(54.dp)
                    ) {
                        Box(modifier = Modifier.padding(horizontal = 22.dp), contentAlignment = Alignment.Center) {
                            Text(
                                tr(lang, "Назад", "Назад", "Back"),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
                Button(
                    onClick = { onHaptic(); if (step < totalSteps - 1) step++ else onFinish() },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = accent),
                    modifier = Modifier.weight(1f).height(54.dp)
                ) {
                    Text(
                        if (step < totalSteps - 1) tr(lang, "Далее", "Далі", "Next")
                        else tr(lang, "Сохранить и начать", "Зберегти і почати", "Save & Start"),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}

@Composable
private fun FeatureMiniCard(icon: ImageVector, title: String, desc: String, accent: Color) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.78f),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f), RoundedCornerShape(24.dp))
    ) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(accent.copy(0.16f)),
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
