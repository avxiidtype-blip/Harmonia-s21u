package com.avxiid.harmonia

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.min

/**
 * Дорогая золотая палитра для Harmonia Premium (адаптивная под светлую и тёмную темы).
 */
object HarmoniaPremiumPalette {
    fun headerBrush(isDark: Boolean): Brush = if (isDark) {
        Brush.linearGradient(
            colors = listOf(
                Color(0xFFFFF2C6), // шампанское
                Color(0xFFE0B454), // сатиновое золото
                Color(0xFFA87C28), // глубокая медь
                Color(0xFFF3D78B)
            )
        )
    } else {
        // Контрастная бронзово-золотая фольга, чтобы не терялась на светлом фоне
        Brush.linearGradient(
            colors = listOf(
                Color(0xFF6B4A10),
                Color(0xFFB88628),
                Color(0xFF8C6219),
                Color(0xFF5A3D0B)
            )
        )
    }

    fun accentBorder(isDark: Boolean): Brush = if (isDark) {
        Brush.linearGradient(listOf(Color(0x88FFE6A3), Color(0x44C89535), Color(0x88E5B85A)))
    } else {
        Brush.linearGradient(listOf(Color(0x88C89B3C), Color(0x448A6218), Color(0x88D4A848)))
    }

    fun surfaceBrush(isDark: Boolean): Brush = if (isDark) {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFF14110B),
                Color(0xFF1E170C),
                Color(0xFF0E0C08)
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFFFFFDF7),
                Color(0xFFF6ECD4),
                Color(0xFFFCF6E6)
            )
        )
    }

    fun goldFillBrush(): Brush = Brush.linearGradient(
        colors = listOf(
            Color(0xFFB58122),
            Color(0xFFE8C66E),
            Color(0xFFF7E4AC),
            Color(0xFFC89432)
        )
    )

    fun textPrimary(isDark: Boolean): Color = if (isDark) Color(0xFFFAF4E4) else Color(0xFF231A0A)
    fun textSecondary(isDark: Boolean): Color = if (isDark) Color(0xFFC9B996) else Color(0xFF665331)
    fun cardColor(isDark: Boolean): Color = if (isDark) Color(0xFF1C160C).copy(alpha = 0.88f) else Color.White.copy(alpha = 0.80f)
}

/**
 * Готовый заголовок "AvX Harmonia Premium" с дорогим золотым градиентом для шапки списка треков.
 */
@Composable
fun AvxHarmoniaWordmark(
    modifier: Modifier = Modifier,
    prefix: String = "AvX",
    mainText: String = "Harmonia",
    mainColor: Color = MaterialTheme.colorScheme.onBackground,
    prefixColor: Color = mainColor.copy(alpha = 0.72f),
    mainSize: TextUnit = 18.sp,
    prefixSize: TextUnit = (mainSize.value * 0.62f).sp,
    brush: Brush? = null
) {
    Row(modifier = modifier, verticalAlignment = Alignment.Bottom) {
        Text(
            text = prefix,
            maxLines = 1,
            style = if (brush != null) {
                TextStyle(
                    brush = brush,
                    fontFamily = FontFamily.Serif,
                    fontStyle = FontStyle.Italic,
                    fontWeight = FontWeight.Light,
                    fontSize = prefixSize,
                    letterSpacing = 1.6.sp
                )
            } else {
                TextStyle(
                    color = prefixColor,
                    fontFamily = FontFamily.Serif,
                    fontStyle = FontStyle.Italic,
                    fontWeight = FontWeight.Light,
                    fontSize = prefixSize,
                    letterSpacing = 1.6.sp
                )
            },
            modifier = Modifier.padding(end = 5.dp, bottom = 1.dp)
        )
        Text(
            text = mainText,
            maxLines = 1,
            style = if (brush != null) {
                TextStyle(
                    brush = brush,
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Black,
                    fontSize = mainSize,
                    letterSpacing = (-0.5).sp
                )
            } else {
                TextStyle(
                    color = mainColor,
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Black,
                    fontSize = mainSize,
                    letterSpacing = (-0.5).sp
                )
            }
        )
    }
}

@Composable
fun HarmoniaPremiumTitle(
    isDark: Boolean,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 19.sp
) {
    AvxHarmoniaWordmark(
        modifier = modifier,
        prefix = "AvX",
        mainText = "Harmonia Premium",
        mainSize = fontSize,
        brush = HarmoniaPremiumPalette.headerBrush(isDark)
    )
}

private data class PremiumCopy(
    val eyebrow: String,
    val title: String,
    val subtitle: String,
    val price: String,
    val priceCaption: String,
    val features: List<Triple<ImageVector, String, String>>,
    val holdLabel: String,
    val tapHint: String,
    val stayFree: String,
    val unlockedTitle: String,
    val unlockedSub: String,
    val unlockedDone: String
)

private fun getPremiumCopy(langCode: String): PremiumCopy = when (langCode.lowercase()) {
    "uk" -> PremiumCopy(
        eyebrow = "HARMONIA • SPECIAL EDITION",
        title = "AvX Harmonia Premium",
        subtitle = "Ексклюзивне оформлення для тих, хто помітив більше за інших.",
        price = "2 400 ₴",
        priceCaption = "Разовий платіж • Назавжди",
        features = listOf(
            Triple(Icons.Rounded.Palette, "Золоте оформлення", "Темно-золота та біло-золота теми під систему."),
            Triple(Icons.Rounded.AutoAwesome, "Заголовок у шапці", "Переливчасте Harmonia Premium замість звичайної назви."),
            Triple(Icons.Rounded.Verified, "Статус в «Інфо»", "Офіційний бейдж «Преміум версія» у вкладці про плеєр."),
            Triple(Icons.Rounded.GraphicEq, "Тактильний ритуал", "М'яка наростаюча вібрація під Galaxy S21 Ultra.")
        ),
        holdLabel = "Купити • 2 400 ₴",
        tapHint = "Затисни й тримай кнопку приблизно 2 секунди 😉",
        stayFree = "Залишитись на безкоштовній",
        unlockedTitle = "Преміум активовано",
        unlockedSub = "Списано: 0 ₴ • Harmonia завжди безкоштовний",
        unlockedDone = "Забрати стиль"
    )
    "en" -> PremiumCopy(
        eyebrow = "HARMONIA • SPECIAL EDITION",
        title = "AvX Harmonia Premium",
        subtitle = "Exclusive gold styling for those who look a little closer.",
        price = "$53.22",
        priceCaption = "One-time purchase • Forever",
        features = listOf(
            Triple(Icons.Rounded.Palette, "Gold edition theme", "Dark-gold and pearl-gold gradients tuned for your theme."),
            Triple(Icons.Rounded.AutoAwesome, "Metallic header", "Brushed gold Harmonia Premium title in your library."),
            Triple(Icons.Rounded.Verified, "Info badge", "Premium version badge inside the Info screen."),
            Triple(Icons.Rounded.GraphicEq, "Velvet haptics", "Slow-rise tactile swell crafted for Galaxy S21 Ultra.")
        ),
        holdLabel = "Buy • $53.22",
        tapHint = "Press and hold the button for ~2 seconds 😉",
        stayFree = "Stay on Free",
        unlockedTitle = "Premium Unlocked",
        unlockedSub = "Charged: $0.00 • Harmonia is free forever",
        unlockedDone = "Apply Gold Style"
    )
    else -> PremiumCopy(
        eyebrow = "HARMONIA • SPECIAL EDITION",
        title = "AvX Harmonia Premium",
        subtitle = "Эксклюзивное оформление для тех, кто смотрит внимательнее остальных.",
        price = "4 364 ₽",
        priceCaption = "Разовый платёж • Навсегда",
        features = listOf(
            Triple(Icons.Rounded.Palette, "Золотое оформление", "Тёмно-золотой и бело-золотой градиенты под тему."),
            Triple(Icons.Rounded.AutoAwesome, "Металлическая шапка", "Переливающийся заголовок Harmonia Premium в треках."),
            Triple(Icons.Rounded.Verified, "Статус в «Инфо»", "Бейдж «Премиум версия» прямо во вкладке о плеере."),
            Triple(Icons.Rounded.GraphicEq, "Мягкий отклик", "Нарастающая вибрация в стиле Dubstep под S21 Ultra.")
        ),
        holdLabel = "Купить • 4 364 ₽",
        tapHint = "Зажми и держи кнопку примерно 2 секунды 😉",
        stayFree = "Остаться на бесплатной",
        unlockedTitle = "Премиум активирован",
        unlockedSub = "Списано: 0 ₽ • Harmonia всегда бесплатный",
        unlockedDone = "Применить стиль"
    )
}

private fun Context.playSoftSwellHaptic(strong: Boolean = false) {
    try {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        } ?: return
        if (!vibrator.hasVibrator()) return

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val comp = VibrationEffect.startComposition()
            if (strong) {
                comp.addPrimitive(VibrationEffect.Composition.PRIMITIVE_SLOW_RISE, 0.9f)
                comp.addPrimitive(VibrationEffect.Composition.PRIMITIVE_THUD, 0.65f, 40)
            } else {
                comp.addPrimitive(VibrationEffect.Composition.PRIMITIVE_SLOW_RISE, 0.5f)
            }
            vibrator.vibrate(comp.compose())
        } else {
            val timings = if (strong) longArrayOf(0, 35, 20, 75, 20, 45) else longArrayOf(0, 45, 35, 25)
            val amps = if (strong) intArrayOf(0, 70, 0, 140, 0, 60) else intArrayOf(0, 35, 0, 65)
            vibrator.vibrate(VibrationEffect.createWaveform(timings, amps, -1))
        }
    } catch (_: Throwable) {
    }
}

/**
 * Полноэкранный диалог-пасхалка Harmonia Premium.
 * Без скучного крестика — выход по тексту "Остаться на бесплатной".
 * Активация: зажать кнопку покупки на ~2 секунды.
 */
@Composable
fun HarmoniaPremiumSheet(
    languageCode: String,
    isDark: Boolean,
    alreadyPremium: Boolean,
    onUnlock: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val copy = remember(languageCode) { getPremiumCopy(languageCode) }

    var isHolding by remember { mutableStateOf(false) }
    var showHint by remember { mutableStateOf(false) }
    var unlocked by remember { mutableStateOf(alreadyPremium) }

    val holdProgress = remember { Animatable(if (alreadyPremium) 1f else 0f) }
    val wobbleX = remember { Animatable(0f) }
    val waveExpand = remember { Animatable(if (alreadyPremium) 1f else 0f) }
    val successScale = remember { Animatable(if (alreadyPremium) 1f else 0.72f) }

    var holdJob by remember { mutableStateOf<Job?>(null) }

    val infiniteTransition = rememberInfiniteTransition(label = "premiumShimmer")
    val shimmerShift by infiniteTransition.animateFloat(
        initialValue = -0.6f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmerShift"
    )

    val btnScale by animateFloatAsState(
        targetValue = if (isHolding) 0.96f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 420f),
        label = "btnScale"
    )

    LaunchedEffect(unlocked) {
        if (unlocked && !alreadyPremium) {
            onUnlock()
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false, dismissOnClickOutside = true)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(HarmoniaPremiumPalette.surfaceBrush(isDark))
        ) {
            // Мягкие золотые орбы (GPU radial gradients без тормозов от blur)
            Canvas(modifier = Modifier.fillMaxSize()) {
                val topGlow = if (isDark) Color(0x38D4A43C) else Color(0x45E9C975)
                val bottomGlow = if (isDark) Color(0x289B6E1F) else Color(0x38DFB75A)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(topGlow, Color.Transparent),
                        center = Offset(size.width * 0.85f, size.height * 0.14f),
                        radius = size.width * 0.85f
                    ),
                    radius = size.width * 0.85f,
                    center = Offset(size.width * 0.85f, size.height * 0.14f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(bottomGlow, Color.Transparent),
                        center = Offset(size.width * 0.15f, size.height * 0.82f),
                        radius = size.width * 0.78f
                    ),
                    radius = size.width * 0.78f,
                    center = Offset(size.width * 0.15f, size.height * 0.82f)
                )

                // Расходящаяся золотая волна в момент "оплаты"
                val w = waveExpand.value
                if (w > 0f && w < 1f) {
                    val maxR = size.maxDimension * 1.1f
                    drawCircle(
                        color = Color(0xFFE6C268).copy(alpha = (1f - w) * 0.55f),
                        radius = maxR * w,
                        center = Offset(size.width * 0.5f, size.height * 0.74f),
                        style = Stroke(width = (18.dp.toPx() * (1f - w)).coerceAtLeast(2f))
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0x55F7DF9B).copy(alpha = (1f - w) * 0.5f), Color.Transparent),
                            center = Offset(size.width * 0.5f, size.height * 0.74f),
                            radius = maxR * w * 0.9f
                        ),
                        radius = maxR * w * 0.9f,
                        center = Offset(size.width * 0.5f, size.height * 0.74f)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.height(14.dp))

                // Верхний бейдж
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (isDark) Color(0x28E2B95A) else Color(0x28B88628))
                        .border(1.dp, HarmoniaPremiumPalette.accentBorder(isDark), RoundedCornerShape(999.dp))
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = copy.eyebrow,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        color = if (isDark) Color(0xFFF3D587) else Color(0xFF7D5812)
                    )
                }

                Spacer(Modifier.height(22.dp))

                // Волновая золотая эмблема
                Box(
                    modifier = Modifier
                        .size(88.dp)
                        .graphicsLayer {
                            val s = if (unlocked) successScale.value else 1f
                            scaleX = s
                            scaleY = s
                        }
                        .clip(RoundedCornerShape(28.dp))
                        .background(
                            if (isDark) Color(0xFF191309) else Color(0xFFFFFBF0)
                        )
                        .border(1.5.dp, HarmoniaPremiumPalette.accentBorder(isDark), RoundedCornerShape(28.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(54.dp)) {
                        val w = size.width
                        val h = size.height
                        val brush = Brush.linearGradient(
                            colors = listOf(Color(0xFF9E711D), Color(0xFFF5DC96), Color(0xFFD1A13B)),
                            start = Offset(w * (shimmerShift - 0.5f), 0f),
                            end = Offset(w * (shimmerShift + 0.5f), h)
                        )
                        val p1 = Path().apply {
                            moveTo(0f, h * 0.50f)
                            cubicTo(w * 0.25f, h * 0.24f, w * 0.45f, h * 0.62f, w * 0.72f, h * 0.30f)
                            cubicTo(w * 0.85f, h * 0.16f, w * 0.94f, h * 0.28f, w, h * 0.36f)
                        }
                        val p2 = Path().apply {
                            moveTo(0f, h * 0.68f)
                            cubicTo(w * 0.26f, h * 0.44f, w * 0.48f, h * 0.82f, w * 0.74f, h * 0.50f)
                            cubicTo(w * 0.86f, h * 0.36f, w * 0.94f, h * 0.46f, w, h * 0.54f)
                        }
                        drawPath(p1, brush = brush, style = Stroke(width = 4.5.dp.toPx(), cap = StrokeCap.Round))
                        drawPath(p2, brush = brush, alpha = 0.55f, style = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Round))
                    }
                }

                Spacer(Modifier.height(18.dp))

                Text(
                    text = if (unlocked) copy.unlockedTitle else copy.title,
                    textAlign = TextAlign.Center,
                    style = TextStyle(
                        brush = HarmoniaPremiumPalette.headerBrush(isDark),
                        fontSize = 30.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-0.6).sp
                    )
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    text = if (unlocked) copy.unlockedSub else copy.subtitle,
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyMedium,
                    color = HarmoniaPremiumPalette.textSecondary(isDark),
                    modifier = Modifier.padding(horizontal = 8.dp)
                )

                Spacer(Modifier.height(22.dp))

                // Карточка цены
                if (!unlocked) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .background(HarmoniaPremiumPalette.cardColor(isDark))
                            .border(1.dp, HarmoniaPremiumPalette.accentBorder(isDark), RoundedCornerShape(24.dp))
                            .padding(vertical = 18.dp, horizontal = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = copy.price,
                            style = TextStyle(
                                brush = HarmoniaPremiumPalette.headerBrush(isDark),
                                fontSize = 36.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = (-0.8).sp
                            )
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = copy.priceCaption,
                            fontSize = 13.sp,
                            color = HarmoniaPremiumPalette.textSecondary(isDark)
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                }

                // Список возможностей
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(26.dp))
                        .background(HarmoniaPremiumPalette.cardColor(isDark))
                        .border(1.dp, HarmoniaPremiumPalette.accentBorder(isDark), RoundedCornerShape(26.dp))
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    copy.features.forEach { (icon, title, desc) ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(if (isDark) Color(0x2AE2B95A) else Color(0x26C49430)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = if (isDark) Color(0xFFF3D587) else Color(0xFF8C6219),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = title,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = HarmoniaPremiumPalette.textPrimary(isDark)
                                )
                                Text(
                                    text = desc,
                                    fontSize = 12.sp,
                                    lineHeight = 16.sp,
                                    color = HarmoniaPremiumPalette.textSecondary(isDark)
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(22.dp))

                // Кнопка-пасхалка с удержанием ~2 секунды
                if (!unlocked) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(62.dp)
                            .graphicsLayer {
                                scaleX = btnScale
                                scaleY = btnScale
                                translationX = wobbleX.value
                            }
                            .clip(RoundedCornerShape(999.dp))
                            .background(if (isDark) Color(0xFF281F10) else Color(0xFFEAD9B4))
                            .border(1.2.dp, HarmoniaPremiumPalette.accentBorder(isDark), RoundedCornerShape(999.dp))
                            .pointerInput(Unit) {
                                awaitEachGesture {
                                    awaitFirstDown(requireUnconsumed = false)
                                    val downTime = System.currentTimeMillis()
                                    isHolding = true
                                    context.playSoftSwellHaptic(strong = false)

                                    holdJob?.cancel()
                                    holdJob = scope.launch {
                                        holdProgress.animateTo(
                                            targetValue = 1f,
                                            animationSpec = tween(
                                                durationMillis = 1950,
                                                easing = FastOutSlowInEasing
                                            )
                                        )
                                        if (holdProgress.value >= 0.99f) {
                                            context.playSoftSwellHaptic(strong = true)
                                            unlocked = true
                                            launch {
                                                waveExpand.snapTo(0.02f)
                                                waveExpand.animateTo(1f, tween(850, easing = FastOutSlowInEasing))
                                            }
                                            launch {
                                                successScale.snapTo(0.75f)
                                                successScale.animateTo(1f, spring(dampingRatio = 0.52f, stiffness = 260f))
                                            }
                                        }
                                    }

                                    waitForUpOrCancellation()
                                    isHolding = false
                                    val heldMs = System.currentTimeMillis() - downTime
                                    if (!unlocked) {
                                        holdJob?.cancel()
                                        scope.launch {
                                            holdProgress.animateTo(0f, tween(320))
                                        }
                                        if (heldMs < 600L) {
                                            showHint = true
                                            scope.launch {
                                                for (dx in listOf(-10f, 10f, -6f, 6f, 0f)) {
                                                    wobbleX.animateTo(dx, tween(55))
                                                }
                                            }
                                        }
                                    }
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        // Заполнение жидким золотом
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val fillW = size.width * holdProgress.value
                            if (fillW > 0f) {
                                drawRect(
                                    brush = HarmoniaPremiumPalette.goldFillBrush(),
                                    size = size.copy(width = fillW)
                                )
                                // Мягкий бегущий блик
                                val shimmerX = fillW * ((shimmerShift + 0.6f) / 2.2f)
                                drawRect(
                                    brush = Brush.horizontalGradient(
                                        colors = listOf(Color.Transparent, Color(0x66FFFFFF), Color.Transparent),
                                        startX = shimmerX - 60f,
                                        endX = shimmerX + 60f
                                    ),
                                    size = size.copy(width = fillW)
                                )
                            }
                        }

                        Text(
                            text = copy.holdLabel,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (holdProgress.value > 0.45f) Color(0xFF1F1606) else HarmoniaPremiumPalette.textPrimary(isDark)
                        )
                    }

                    AnimatedVisibility(
                        visible = showHint,
                        enter = fadeIn(tween(220)),
                        exit = fadeOut(tween(220))
                    ) {
                        Text(
                            text = copy.tapHint,
                            fontSize = 12.sp,
                            color = HarmoniaPremiumPalette.textSecondary(isDark),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(top = 10.dp)
                        )
                    }

                    Spacer(Modifier.height(14.dp))

                    // Аккуратный выход вместо скучного крестика
                    Text(
                        text = copy.stayFree,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = HarmoniaPremiumPalette.textSecondary(isDark),
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .clickable(onClick = onDismiss)
                            .padding(horizontal = 20.dp, vertical = 10.dp)
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(58.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(HarmoniaPremiumPalette.goldFillBrush())
                            .clickable(onClick = onDismiss),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = copy.unlockedDone,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF1E1505)
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))
            }
        }
    }
}
