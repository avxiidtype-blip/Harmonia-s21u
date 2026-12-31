package com.avxiid.harmonia

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.graphics.Brush

import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Style

import kotlin.math.abs

import androidx.compose.ui.zIndex

import androidx.compose.foundation.pager.rememberPagerState

import androidx.compose.foundation.pager.HorizontalPager

import androidx.compose.foundation.ExperimentalFoundationApi

import android.widget.Toast
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.platform.LocalContext

import com.avxiid.harmonia.skins.HarmoniaSkin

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
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Speaker
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.isActive
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin


@Composable
private fun HarmoniaOnlyLock(
    locked: Boolean,
    lang: AppLang,
    onLockedTap: (String) -> Unit,
    content: @Composable () -> Unit
) {
    if (!locked) {
        content()
        return
    }
    val msg = tr(
        lang,
        "Только в родном оформлении Harmonia",
        "Лише в рідному оформленні Harmonia",
        "Only in native Harmonia skin"
    )
    Box(modifier = Modifier.fillMaxWidth()) {
        Box(modifier = Modifier.fillMaxWidth().alpha(0.36f)) {
            content()
        }
        Box(
            modifier = Modifier
                .matchParentSize()
                .pointerInput(msg) {
                    detectTapGestures { onLockedTap(msg) }
                }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SettingsScreen(
    subpage: SettingsSubpage,
    onNavigate: (SettingsSubpage) -> Unit,
    lang: AppLang,
    themeMode: AppThemeMode,
    accentIndex: Int,
    accentSwatches: List<Color>,
    playerStyle: PlayerStyle,
    buttonStyle: ButtonStyle,
    seekbarStyle: SeekbarStyle,
    blurMode: BlurMode,
    animPreset: AnimPreset,
    outputProfile: OutputProfile,
    hapticLevel: Int,
    blurIntensity: Float,
    grainIntensity: Float,
    beatGradientEnabled: Boolean,
    warmBassEnabled: Boolean,
    dspActive: Boolean,
    realSessionId: Int,
    hasMicPerm: Boolean,
    stereoBalanceEnabled: Boolean,
    topBalance: Float,
    bottomBalance: Float,
    eqBands: List<EqBand>,
    fftBars: FloatArray,
    engine: HarmoniaEngineState,
    widgetStyle: String,
    widgetOpacity: Float,
    widgetCorner: Float,
    widgetShowProg: Boolean,
    widgetShowArtist: Boolean,
    onThemeChange: (AppThemeMode) -> Unit,
    onAccentChange: (Int) -> Unit,
    onPlayerStyleChange: (PlayerStyle) -> Unit,
    onButtonStyleChange: (ButtonStyle) -> Unit,
    onSeekbarStyleChange: (SeekbarStyle) -> Unit,
    onBlurModeChange: (BlurMode) -> Unit,
    onAnimPresetChange: (AnimPreset) -> Unit,
    onOutputChange: (OutputProfile) -> Unit,
    onHapticChange: (Int) -> Unit,
    onBlurChange: (Float) -> Unit,
    onGrainChange: (Float) -> Unit,
    onBeatGradientChange: (Boolean) -> Unit,
    onWarmBassToggle: () -> Unit,
    onStereoBalanceToggle: (Boolean) -> Unit,
    onBalanceChange: (Float, Float) -> Unit,
    onEqBandChange: (Int, Float) -> Unit,
    onEqPreset: (List<EqBand>) -> Unit,
    onEngineChange: (HarmoniaEngineState) -> Unit,
    onRequestMic: () -> Unit,
    onWidgetStyleChange: (String) -> Unit,
    onWidgetOpacityChange: (Float) -> Unit,
    onWidgetCornerChange: (Float) -> Unit,
    onWidgetShowProgChange: (Boolean) -> Unit,
    onWidgetShowArtistChange: (Boolean) -> Unit,
    onRefreshWidget: () -> Unit,
    onSliderResetHaptic: () -> Unit = {},
    isPlaying: Boolean = true,
    resolvedAccent: Color? = null,
    hapticStyle: HapticStyle = HapticStyle.THUD,
    onHapticStyleChange: (HapticStyle) -> Unit = {},
    totalTracksCount: Int = 0,
    losslessCount: Int = 0,
    favCount: Int = 0,
    totalDurationHours: Float = 0f,
    minDurationSec: Int = 4,
    onMinDurationChange: (Int) -> Unit = {},
    showQualityBadge: Boolean = true,
    onShowQualityBadgeChange: (Boolean) -> Unit = {},
    keepScreenOn: Boolean = false,
    onKeepScreenOnChange: (Boolean) -> Unit = {},
    cardCornerDp: Float = 24f,
    onCardCornerChange: (Float) -> Unit = {},
    artCornerDp: Float = 16f,
    onArtCornerChange: (Float) -> Unit = {},
    oledDimCovers: Boolean = false,
    onOledDimCoversChange: (Boolean) -> Unit = {},
    onClearCaches: () -> Unit = {},
    useMaterialYou: Boolean = false,
    onMaterialYouChange: (Boolean) -> Unit = {},
    activeSkin: HarmoniaSkin = HarmoniaSkin.HARMONIA,
    onActiveSkinChange: (HarmoniaSkin) -> Unit = {},
    onLockedNotice: (String) -> Unit = {},
    onApplyDeviceTier: (DeviceTier) -> Unit = {},
    isPremiumUnlocked: Boolean = false,
    premiumGoldEnabled: Boolean = true,
    onPremiumGoldChange: (Boolean) -> Unit = {},
    onOpenPremiumSheet: () -> Unit = {},
    useGradientPalette: Boolean = false,
    onUseGradientChange: (Boolean) -> Unit = {},
    gradientIndex: Int = 0,
    onGradientIndexChange: (Int) -> Unit = {},
    motionExtreme: Boolean = false,
    onRequestExtremeMode: () -> Unit = {},
    onDisableExtremeMode: () -> Unit = {},
    invertWaveformSeek: Boolean = false,
    onInvertWaveformSeekChange: (Boolean) -> Unit = {},
    autoSwitchOutput: Boolean = true,
    onAutoSwitchOutputChange: (Boolean) -> Unit = {},
    fontPreset: FontPreset = FontPreset.DEFAULT,
    onFontPresetChange: (FontPreset) -> Unit = {},
    textScale: Float = 1.0f,
    onTextScaleChange: (Float) -> Unit = {},
    uiScale: Float = 1.0f,
    onUiScaleChange: (Float) -> Unit = {},
    listDensity: ListDensity = ListDensity.STANDARD,
    onListDensityChange: (ListDensity) -> Unit = {},
    showAlbumInList: Boolean = false,
    onShowAlbumInListChange: (Boolean) -> Unit = {},
    onApplyLookProfile: (LookProfile) -> Unit = {},
    onResetAppearance: () -> Unit = {}
) {
    val accent = resolvedAccent ?: accentSwatches[accentIndex]
    val isS21U = isRealGalaxyS21Ultra()

    AnimatedContent(
        targetState = subpage,
        transitionSpec = {
            val dir = if (targetState != SettingsSubpage.NONE) 1 else -1
            (slideInHorizontally(tween(animPreset.durationMs.coerceIn(130, 380), easing = FastOutSlowInEasing)) { (it / 5) * dir } + fadeIn(tween(220))) togetherWith
                (slideOutHorizontally(tween(190)) { -(it / 8) * dir } + fadeOut(tween(140)))
        },
        label = "settings_subpage"
    ) { page ->
        Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(start = 16.dp, end = 16.dp, top = 74.dp, bottom = 168.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (page != SettingsSubpage.NONE) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clip(CircleShape).clickable { onNavigate(SettingsSubpage.NONE) }.padding(vertical = 6.dp, horizontal = 4.dp)) {
                    Icon(Icons.Rounded.ArrowBack, null, tint = MaterialTheme.colorScheme.onBackground)
                    Spacer(Modifier.width(8.dp))
                    Text(tr(lang, "Назад к опциям", "Назад до опцій", "Back to Options"), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
                }
            }

            when (page) {
                SettingsSubpage.NONE -> {
                    val isNativeSkin = activeSkin == HarmoniaSkin.HARMONIA
                    if (isPremiumUnlocked) {
                        ExpressiveSectionCard(tr(lang, "Премиум-оформление", "Преміум-оформлення", "Premium Look")) {
                            EngineSwitchRow(
                                tr(lang, "Золотая тема Premium", "Золота тема Premium", "Gold Premium Theme"),
                                tr(lang, "Можно выключить, чтобы не перекрывать другие скины", "Можна вимкнути, щоб не перекривати інші скіни", "Disable to keep custom skin colors"),
                                premiumGoldEnabled,
                                accent,
                                onPremiumGoldChange
                            )
                        }
                    }
                    SettingsHubCard(
                        Icons.Rounded.Style,
                        tr(lang, "Оформления плеера (5 стилей)", "Оформлення плеєра (5 стилів)", "Player Skins (5 Styles)"),
                        tr(lang, "Текущий: ${activeSkin.label} • стопка карточек", "Поточний: ${activeSkin.label} • стопка карток", "Active: ${activeSkin.label} • stacked cards"),
                        "NEW"
                    ) { onNavigate(SettingsSubpage.SKINS) }

                    Text(tr(lang, "Опции", "Опції", "Options"), style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.onBackground)
                    SettingsHubCard(Icons.Rounded.Equalizer, tr(lang, "Звук и Harmonia Engine", "Звук і Harmonia Engine", "Sound & Harmonia Engine"), if (engine.enabled) tr(lang, "Активен • ${engine.preset.labelRu} • BETA", "Активний • ${engine.preset.labelUk} • BETA", "Active • ${engine.preset.labelEn} • BETA") else tr(lang, "Эквалайзер, Reverb, Stereo, Sub-Bass и спектр", "Еквалайзер, Reverb, Stereo, Sub-Bass і спектр", "EQ, Reverb, Stereo, Sub-Bass & FFT"), if (engine.enabled) "ON" else "BETA") { onNavigate(SettingsSubpage.AUDIO_EQ) }
                    SettingsHubCard(Icons.Rounded.GraphicEq, tr(lang, "Продвинутый звук (PRO DSP)", "Просунутий звук (PRO DSP)", "Advanced Audio (PRO DSP)"), tr(lang, "7 студийных профилей, HPF реверба и Fade-in", "7 студійних профілів, HPF ревербу і Fade-in", "7 studio profiles, reverb HPF & Fade-in"), "PRO") { onNavigate(SettingsSubpage.PRO_DSP) }
                    SettingsHubCard(Icons.Rounded.Speaker, tr(lang, "Устройство и вывод", "Пристрій і вивід", "Device & Output"), if (isS21U) tr(lang, "Galaxy S21 Ultra • виброотклик и движки BETA", "Galaxy S21 Ultra • вібровідгук і рушії BETA", "Galaxy S21 Ultra • haptics & BETA engines") else tr(lang, "Профиль S21U заблокирован • вибро и вывод", "Профіль S21U заблоковано • вібро і вивід", "S21U locked • haptics & output"), if (warmBassEnabled && isS21U) "WARM" else null) { onNavigate(SettingsSubpage.DEVICE_OUTPUT) }
                    SettingsHubCard(Icons.Rounded.Palette, tr(lang, "Внешний вид и стекло", "Зовнішній вигляд і скло", "Appearance & Glass"), tr(lang, "Темы, акценты, блюр, зерно и стили плеера", "Теми, акценти, блюр, зерно і стилі плеєра", "Themes, blur, grain & player styles")) { onNavigate(SettingsSubpage.APPEARANCE) }
                    HarmoniaOnlyLock(locked = !isNativeSkin, lang = lang, onLockedTap = onLockedNotice) { SettingsHubCard(Icons.Rounded.AutoAwesome, tr(lang, "Анимации и Harmonia Motion", "Анімації та Harmonia Motion", "Animations & Harmonia Motion"), tr(lang, "Единый движок физики, блюр и 6 пресетов", "Єдиний рушій фізики, блюр і 6 пресетів", "Motion engine, blur modes & 6 presets")) { onNavigate(SettingsSubpage.ANIMATIONS) } }
                    SettingsHubCard(Icons.Rounded.Widgets, tr(lang, "Виджет", "Віджет", "Widget"), tr(lang, "Адаптивный Material You (2×2 / 4×1 / 4×2)", "Адаптивний Material You (2×2 / 4×1 / 4×2)", "Adaptive Material You (2×2 / 4×1 / 4×2)"), "NEW") { onNavigate(SettingsSubpage.WIDGET) }
                    SettingsHubCard(Icons.Rounded.LibraryMusic, tr(lang, "Библиотека и воспроизведение", "Бібліотека та відтворення", "Library & Playback"), tr(lang, "Статистика, фильтр длительности, Keep Screen On", "Статистика, фільтр тривалості, Keep Screen On", "Stats, duration filter & Keep Screen On")) { onNavigate(SettingsSubpage.LIBRARY) }
                    HarmoniaOnlyLock(locked = !isNativeSkin, lang = lang, onLockedTap = onLockedNotice) { SettingsHubCard(Icons.Rounded.Tune, tr(lang, "Тонкая кастомизация", "Тонка кастомізація", "Fine Customization"), tr(lang, "Скругления карточек, обложек и ночной диммер", "Заокруглення карток, обкладинок і нічний диммер", "Card/cover radii & OLED dimmer")) { onNavigate(SettingsSubpage.CUSTOMIZE) } }
                    SettingsHubCard(Icons.Rounded.Science, tr(lang, "Экспериментальные (LAB)", "Експериментальні (LAB)", "Experimental (LAB)"), tr(lang, "Direct Bypass, очистка кэша волн и обложек", "Direct Bypass, очищення кешу хвиль і обкладинок", "Direct Bypass & cache tools"), "LAB") { onNavigate(SettingsSubpage.LAB) }
                }

                SettingsSubpage.SKINS -> {
                    val skins = HarmoniaSkin.entries
                    val initialIdx = skins.indexOf(activeSkin).coerceAtLeast(0)
                    val pagerState = rememberPagerState(initialPage = initialIdx) { skins.size }
                    Text(
                        tr(lang, "Листай карточки как недавние приложения", "Гортай картки як нещодавні програми", "Swipe stacked cards like Recents"),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                    Spacer(Modifier.height(10.dp))
                    HorizontalPager(
                        state = pagerState,
                        contentPadding = PaddingValues(horizontal = 52.dp),
                        pageSpacing = (-28).dp,
                        modifier = Modifier.fillMaxWidth().height(340.dp)
                    ) { page ->
                        val sk = skins[page]
                        val off = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction).coerceIn(-2f, 2f)
                        val absOff = abs(off).coerceIn(0f, 1.5f)
                        val scale = (1f - absOff * 0.12f).coerceIn(0.80f, 1f)
                        val isLocked = sk == HarmoniaSkin.CRIMSON_SPIRIT && !isPremiumUnlocked
                        val isActive = sk == activeSkin
                        val cardBg = when (sk) {
                            HarmoniaSkin.HARMONIA -> MaterialTheme.colorScheme.surface
                            HarmoniaSkin.IMMERSED -> Color(0xFF141820)
                            HarmoniaSkin.MATERIAL_EXPRESSIVE -> MaterialTheme.colorScheme.primaryContainer
                            HarmoniaSkin.RETRO_CLASSIC -> Color.White
                            HarmoniaSkin.CRIMSON_SPIRIT -> Color(0xFF12090D)
                        }
                        val cardFg = when (sk) {
                            HarmoniaSkin.RETRO_CLASSIC -> Color.Black
                            HarmoniaSkin.IMMERSED, HarmoniaSkin.CRIMSON_SPIRIT -> Color(0xFFF6E9DA)
                            HarmoniaSkin.MATERIAL_EXPRESSIVE -> MaterialTheme.colorScheme.onPrimaryContainer
                            else -> MaterialTheme.colorScheme.onSurface
                        }
                        val chipCol = when (sk) {
                            HarmoniaSkin.IMMERSED -> Color(0xFFFA2D48)
                            HarmoniaSkin.RETRO_CLASSIC -> Color(0xFF007AFF)
                            HarmoniaSkin.CRIMSON_SPIRIT -> Color(0xFFD63344)
                            else -> accent
                        }
                        Surface(
                            onClick = {
                                if (isLocked) onOpenPremiumSheet()
                                else onActiveSkinChange(sk)
                            },
                            shape = RoundedCornerShape(30.dp),
                            color = cardBg,
                            shadowElevation = (12f * (1f - absOff.coerceIn(0f, 1f))).dp,
                            modifier = Modifier
                                .fillMaxSize()
                                .zIndex(10f - absOff)
                                .graphicsLayer {
                                    scaleX = scale
                                    scaleY = scale
                                    alpha = (1f - absOff * 0.28f).coerceIn(0.55f, 1f)
                                    rotationY = off * -6f
                                    cameraDistance = 12f * density
                                }
                                .border(
                                    if (isActive) 2.5.dp else 1.dp,
                                    if (isActive) chipCol else cardFg.copy(alpha = 0.14f),
                                    RoundedCornerShape(30.dp)
                                )
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize().padding(18.dp),
                                verticalArrangement = Arrangement.SpaceBetween,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Surface(shape = RoundedCornerShape(10.dp), color = chipCol.copy(alpha = 0.18f)) {
                                        Text(
                                            when (sk) {
                                                HarmoniaSkin.CRIMSON_SPIRIT -> "ANIME • PRO"
                                                HarmoniaSkin.IMMERSED -> "CLEAN"
                                                HarmoniaSkin.RETRO_CLASSIC -> "CLASSIC"
                                                HarmoniaSkin.MATERIAL_EXPRESSIVE -> "M3"
                                                HarmoniaSkin.HARMONIA -> "NATIVE"
                                            },
                                            color = chipCol,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                    if (isLocked) Icon(Icons.Rounded.Lock, null, tint = Color(0xFFE8B86D), modifier = Modifier.size(18.dp))
                                    else if (isActive) Icon(Icons.Rounded.CheckCircle, null, tint = chipCol, modifier = Modifier.size(20.dp))
                                }
                                // Clean minimalist schematic preview (no heavy photos!)
                                Box(
                                    modifier = Modifier
                                        .size(116.dp)
                                        .clip(RoundedCornerShape(22.dp))
                                        .background(chipCol.copy(alpha = 0.18f))
                                        .border(1.dp, chipCol.copy(alpha = 0.35f), RoundedCornerShape(22.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        when (sk) {
                                            HarmoniaSkin.CRIMSON_SPIRIT -> "ANIME"
                                            HarmoniaSkin.IMMERSED -> "FULL"
                                            HarmoniaSkin.RETRO_CLASSIC -> "1×"
                                            HarmoniaSkin.MATERIAL_EXPRESSIVE -> "WAVE"
                                            HarmoniaSkin.HARMONIA -> "AvX"
                                        },
                                        color = chipCol,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 20.sp
                                    )
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(sk.label, style = MaterialTheme.typography.titleLarge, color = cardFg, fontWeight = FontWeight.Bold)
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        tr(lang, sk.descRu, sk.descUk, sk.descEn),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = cardFg.copy(alpha = 0.72f),
                                        maxLines = 2
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        if (isLocked) tr(lang, "Открыть Premium", "Відкрити Premium", "Unlock Premium")
                                        else if (isActive) tr(lang, "Активен", "Активний", "Active")
                                        else tr(lang, "Нажми, чтобы выбрать", "Натисни, щоб обрати", "Tap to apply"),
                                        color = if (isLocked) Color(0xFFE8B86D) else chipCol,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }

                SettingsSubpage.WIDGET -> {
                    ExpressiveSectionCard(tr(lang, "Предпросмотр виджета", "Попередній перегляд віджета", "Widget Preview")) {
                        val previewBg = when (widgetStyle) { "accent" -> accent.copy(alpha = widgetOpacity); "cover" -> Color(0xFF1F2937).copy(alpha = widgetOpacity); else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = widgetOpacity) }
                        val onPrev = if (widgetStyle == "accent" || widgetStyle == "cover") Color.White else MaterialTheme.colorScheme.onSurface
                        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Surface(shape = RoundedCornerShape(widgetCorner.dp), color = previewBg, modifier = Modifier.size(width = 210.dp, height = 190.dp)) {
                                Column(modifier = Modifier.fillMaxSize().padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.SpaceBetween) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("Leave me Alone", style = MaterialTheme.typography.titleMedium, color = onPrev, maxLines = 1)
                                        if (widgetShowArtist) Text("Avxiid", style = MaterialTheme.typography.bodySmall, color = onPrev.copy(0.7f), maxLines = 1)
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(18.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Rounded.SkipPrevious, null, tint = onPrev, modifier = Modifier.size(26.dp))
                                        Box(modifier = Modifier.size(48.dp).clip(CircleShape).background(if (widgetStyle == "accent" || widgetStyle == "cover") Color.White else accent), contentAlignment = Alignment.Center) { Icon(Icons.Rounded.PlayArrow, null, tint = if (widgetStyle == "accent" || widgetStyle == "cover") Color.Black else MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(28.dp)) }
                                        Icon(Icons.Rounded.SkipNext, null, tint = onPrev, modifier = Modifier.size(26.dp))
                                    }
                                    if (widgetShowProg) {
                                        Canvas(modifier = Modifier.fillMaxWidth().height(18.dp)) {
                                            val fill = if (widgetStyle == "accent" || widgetStyle == "cover") Color.White else accent
                                            drawRoundRect(fill.copy(0.28f), size = size, cornerRadius = CornerRadius(size.height / 2f, size.height / 2f))
                                            drawRoundRect(fill, size = Size(size.width * 0.42f, size.height), cornerRadius = CornerRadius(size.height / 2f, size.height / 2f))
                                        }
                                    } else Spacer(Modifier.height(6.dp))
                                }
                            }
                        }
                    }
                    ExpressiveSectionCard(tr(lang, "Стиль и форма", "Стиль і форма", "Style & Shape")) {
                        SegmentedChoiceRow(listOf("music11" to tr(lang, "Тема", "Тема", "Theme"), "cover" to tr(lang, "Обложка", "Обкладинка", "Cover"), "accent" to tr(lang, "Градиент", "Градієнт", "Gradient")), widgetStyle, accent, onWidgetStyleChange)
                        Spacer(Modifier.height(12.dp))
                        EngineSliderRow(tr(lang, "Прозрачность / матовость", "Прозорість / матовість", "Opacity / frosted"), tr(lang, "Двойной тап сбрасывает на 92%", "Подвійний тап скидає на 92%", "Double-tap resets to 92%"), "${(widgetOpacity * 100).roundToInt()}%", widgetOpacity, 0.25f..1f, 0.92f, accent, onWidgetOpacityChange, onSliderResetHaptic)
                        EngineSliderRow(tr(lang, "Скругление углов", "Заокруглення кутів", "Corner radius"), tr(lang, "Двойной тап сбрасывает на 28 dp", "Подвійний тап скидає на 28 dp", "Double-tap resets to 28 dp"), "${widgetCorner.roundToInt()} dp", widgetCorner, 10f..44f, 28f, accent, onWidgetCornerChange, onSliderResetHaptic)
                    }
                    ExpressiveSectionCard(tr(lang, "Элементы виджета", "Елементи віджета", "Widget Elements")) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Text(tr(lang, "Показывать артиста", "Показувати виконавця", "Show artist"), style = MaterialTheme.typography.titleSmall); Switch(checked = widgetShowArtist, onCheckedChange = onWidgetShowArtistChange, colors = SwitchDefaults.colors(checkedTrackColor = accent)) }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Text(tr(lang, "Полоса прогресса", "Смуга прогресу", "Progress bar"), style = MaterialTheme.typography.titleSmall); Switch(checked = widgetShowProg, onCheckedChange = onWidgetShowProgChange, colors = SwitchDefaults.colors(checkedTrackColor = accent)) }
                        Spacer(Modifier.height(10.dp))
                        Button(onClick = onRefreshWidget, shape = CircleShape, colors = ButtonDefaults.buttonColors(containerColor = accent), modifier = Modifier.fillMaxWidth().height(48.dp)) { Text(tr(lang, "Обновить виджет на экране", "Оновити віджет на екрані", "Refresh home widget"), color = MaterialTheme.colorScheme.onPrimary) }
                    }
                }

                SettingsSubpage.AUDIO_EQ -> {
                    ExpressiveSectionCard(tr(lang, "Harmonia Engine (BETA)", "Harmonia Engine (BETA)", "Harmonia Engine (BETA)")) {
                        HarmoniaEngineWaveBanner(accent = accent, active = engine.enabled && isPlaying)
                        Spacer(Modifier.height(10.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(tr(lang, "Включить Harmonia Engine", "Увімкнути Harmonia Engine", "Enable Harmonia Engine"), style = MaterialTheme.typography.titleSmall)
                                Text(tr(lang, "При первом включении ставится Flagship-профиль", "При першому ввімкненні ставиться Flagship-профіль", "Auto-applies Flagship tuning for instant effect"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Switch(checked = engine.enabled, onCheckedChange = { turningOn -> if (turningOn) onEngineChange(applyEnginePreset(engine, engine.preset)) else onEngineChange(engine.copy(enabled = false)); onSliderResetHaptic() }, colors = SwitchDefaults.colors(checkedTrackColor = accent))
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterPill(
                                if (engine.enabled) tr(lang, "A/B: Обработка", "A/B: Обробка", "A/B: Wet") else tr(lang, "A/B: Чистый", "A/B: Чистий", "A/B: Bypass"),
                                engine.enabled
                            ) { onEngineChange(engine.copy(enabled = !engine.enabled)); onSliderResetHaptic() }
                            HarmoniaEnginePreset.entries.forEach { p -> FilterPill(tr(lang, p.labelRu, p.labelUk, p.labelEn), engine.enabled && engine.preset == p) { onEngineChange(applyEnginePreset(engine, p)); onSliderResetHaptic() } }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(tr(lang, "Подсказка: двойной тап по любому ползунку сбрасывает его", "Підказка: подвійний тап по повзунку скидає його", "Tip: double-tap any slider to reset it"), style = MaterialTheme.typography.labelSmall, color = accent)
                        Spacer(Modifier.height(8.dp))
                        Column(modifier = Modifier.fillMaxWidth().alpha(if (engine.enabled) 1f else 0.45f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            EngineSliderRow("Preamp", tr(lang, "Запас громкости против хрипа (авто-лимитер ВКЛ)", "Запас гучності проти хрипу (авто-лімітер УВІМК)", "Headroom before DSP (auto-limiter ON)"), "%+.1f dB".format(engine.preampDb), engine.preampDb, -10f..4f, -1.5f, accent, { onEngineChange(engine.copy(preampDb = it)) }, onSliderResetHaptic)
                            EngineSliderRow("Sub-Bass (85 Hz)", tr(lang, "Глубокий нижний бас через Low-Shelf фильтр", "Глибокий нижній бас через Low-Shelf фільтр", "Deep low-end via biquad low-shelf"), "+%.1f dB".format(engine.subBassDb), engine.subBassDb, 0f..9f, 4.0f, accent, { onEngineChange(engine.copy(subBassDb = it)) }, onSliderResetHaptic)
                            EngineSliderRow(tr(lang, "Warmth (Лампа)", "Warmth (Лампа)", "Warmth (Tube)"), tr(lang, "Тёплое аналоговое насыщение без перегруза", "Тепле аналогове насичення без перевантаження", "Warm tanh saturation & soft limiter"), "${(engine.warmth * 100).roundToInt()}%", engine.warmth, 0f..1f, 0.28f, accent, { onEngineChange(engine.copy(warmth = it)) }, onSliderResetHaptic)
                            EngineSliderRow(tr(lang, "Расширенное стерео", "Розширене стерео", "Stereo Widener"), tr(lang, "Ширина сцены через Mid/Side матрицу", "Ширина сцени через Mid/Side матрицю", "Widens soundstage via Mid/Side"), "${(engine.stereoWidth * 100).roundToInt()}%", engine.stereoWidth, 0f..1f, 0.42f, accent, { onEngineChange(engine.copy(stereoWidth = it)) }, onSliderResetHaptic)
                            EngineSliderRow("Crossfeed", tr(lang, "Смешение каналов для эффекта колонок", "Змішування каналів для ефекту колонок", "Speaker-like blend for headphones"), "${(engine.crossfeed * 100).roundToInt()}%", engine.crossfeed, 0f..1f, 0.18f, accent, { onEngineChange(engine.copy(crossfeed = it)) }, onSliderResetHaptic)
                            EngineSliderRow(tr(lang, "Реверберация (Reverb)", "Реверберація (Reverb)", "Reverb"), tr(lang, "Объём помещения и акустика пространства", "Об’єм приміщення і акустика простору", "Spatial room/studio/hall ambience"), "${(engine.reverbMix * 100).roundToInt()}%", engine.reverbMix, 0f..1f, 0.14f, accent, { onEngineChange(engine.copy(reverbMix = it)) }, onSliderResetHaptic)
                            SegmentedChoiceRow(HarmoniaReverbPreset.entries.map { it to tr(lang, it.labelRu, it.labelUk, it.labelEn) }, engine.reverbPreset, accent) { onEngineChange(engine.copy(reverbPreset = it)) }
                            Spacer(Modifier.height(4.dp))
                            EngineSwitchRow(tr(lang, "Тонкомпенсация (Loudness)", "Тонкомпенсація (Loudness)", "Loudness Compensation"), tr(lang, "Усиливает бас и верха на тихой громкости", "Підсилює бас і верхи на тихій гучності", "Boosts lows & highs at low volume"), engine.loudnessEnabled, accent) { onEngineChange(engine.copy(loudnessEnabled = it)) }
                            EngineSwitchRow(tr(lang, "Моно-режим (Mono)", "Моно-режим (Mono)", "Mono Mode"), tr(lang, "Сводит левый и правый каналы в один", "Зводить лівий і правий канали в один", "Folds stereo into centered mono"), engine.monoEnabled, accent) { onEngineChange(engine.copy(monoEnabled = it)) }
                            EngineSwitchRow(tr(lang, "Смена каналов (L ↔ R)", "Зміна каналів (L ↔ R)", "Swap L ↔ R"), tr(lang, "Меняет левый и правый каналы местами", "Міняє лівий і правий канали місцями", "Flips left and right stereo channels"), engine.swapChannels, accent) { onEngineChange(engine.copy(swapChannels = it)) }
                        }
                    }

                    ExpressiveSectionCard(tr(lang, "Скорость, тон и таймер сна", "Швидкість, тон і таймер сну", "Speed, Pitch & Sleep Timer")) {
                        EngineSliderRow(tr(lang, "Скорость (Speed)", "Швидкість (Speed)", "Speed"), tr(lang, "Двойной тап — вернуть 1.00×", "Подвійний тап — повернути 1.00×", "Double-tap resets to 1.00×"), "%.2f×".format(engine.speed), engine.speed, 0.5f..2.0f, 1.0f, accent, { onEngineChange(engine.copy(speed = it)) }, onSliderResetHaptic)
                        EngineSliderRow(tr(lang, "Высота тона (Pitch)", "Висота тону (Pitch)", "Pitch"), tr(lang, "Двойной тап — вернуть 1.00×", "Подвійний тап — повернути 1.00×", "Double-tap resets to 1.00×"), "%.2f×".format(engine.pitch), engine.pitch, 0.5f..2.0f, 1.0f, accent, { onEngineChange(engine.copy(pitch = it)) }, onSliderResetHaptic)
                        Spacer(Modifier.height(6.dp))
                        Text(tr(lang, "Таймер сна (плавное затухание 10 с)", "Таймер сну (плавне згасання 10 с)", "Sleep timer (10 s smooth fade-out)"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(6.dp))
                        SegmentedChoiceRow(listOf(0 to tr(lang, "Выкл", "Вимк", "Off"), 15 to "15м", 30 to "30м", 45 to "45м", 60 to "60м"), engine.sleepTimerMin, accent) { onEngineChange(engine.copy(sleepTimerMin = it)) }
                    }

                    ExpressiveSectionCard(tr(lang, "Лёгкий спектр (FFT)", "Легкий спектр (FFT)", "Light Spectrum (FFT)")) {
                        if (!hasMicPerm) {
                            Text(tr(lang, "Для живых частот Android требует разрешение RECORD_AUDIO (запись звука не ведётся).", "Для живих частот Android потребує дозвіл RECORD_AUDIO (запис звуку не веддеться).", "Android requires RECORD_AUDIO permission for live frequencies."), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.height(10.dp))
                            Button(onClick = onRequestMic, shape = CircleShape, colors = ButtonDefaults.buttonColors(containerColor = accent)) {
                                Icon(Icons.Rounded.Mic, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(tr(lang, "Разрешить спектр", "Дозволити спектр", "Enable spectrum"), color = MaterialTheme.colorScheme.onPrimary)
                            }
                        } else {
                            SmoothSpectrumBarCanvas(fftBars = fftBars, accent = accent, isPlaying = isPlaying)
                        }
                    }

                    ExpressiveSectionCard(tr(lang, "Пресеты эквалайзера", "Пресети еквалайзера", "EQ Presets")) {
                        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterPill("S21U Warm", outputProfile == OutputProfile.S21U_SPEAKERS) { onEqPreset(defaultS21UltraBands()) }
                            FilterPill("Redmi 5 Pro", outputProfile == OutputProfile.REDMI_BUDS) { onEqPreset(redmiBudsBands()) }
                            FilterPill("Edifier", outputProfile == OutputProfile.EDIFIER) { onEqPreset(edifierBands()) }
                            FilterPill("Flat", false) { onEqPreset(flatBands()) }
                        }
                        Spacer(Modifier.height(12.dp))
                        eqBands.forEachIndexed { idx, band -> EngineSliderRow("${band.label} Hz", "", "%+.1f dB".format(band.gainDb), band.gainDb, -6f..6f, 0f, accent, { onEqBandChange(idx, it) }, onSliderResetHaptic) }
                    }

                    ExpressiveSectionCard(tr(lang, "Баланс стереодинамиков", "Баланс стереодинаміків", "Stereo Speaker Balance")) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(tr(lang, "Ручной баланс динамиков", "Ручний баланс динаміків", "Manual speaker balance"), style = MaterialTheme.typography.titleSmall)
                                Text(tr(lang, "По умолчанию выключен (100% / 100%)", "За замовчуванням вимкнено (100% / 100%)", "Disabled by default (100% / 100%)"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Switch(checked = stereoBalanceEnabled, onCheckedChange = onStereoBalanceToggle, colors = SwitchDefaults.colors(checkedTrackColor = accent))
                        }
                        Spacer(Modifier.height(8.dp))
                        Column(modifier = Modifier.fillMaxWidth().alpha(if (stereoBalanceEnabled) 1f else 0.45f)) {
                            EngineSliderRow(tr(lang, "Верхний динамик", "Верхній динамік", "Top speaker"), "", "${(topBalance * 100).roundToInt()}%", topBalance, 0.5f..1.35f, 1.0f, accent, { if (stereoBalanceEnabled) onBalanceChange(it, bottomBalance) }, onSliderResetHaptic)
                            EngineSliderRow(tr(lang, "Нижний динамик", "Нижній динамік", "Bottom speaker"), "", "${(bottomBalance * 100).roundToInt()}%", bottomBalance, 0.5f..1.35f, 1.0f, accent, { if (stereoBalanceEnabled) onBalanceChange(topBalance, it) }, onSliderResetHaptic)
                        }
                    }
                }

                SettingsSubpage.DEVICE_OUTPUT -> {
                    val devCtx = LocalContext.current
                    DeviceProfilePreviewCard(context = devCtx, lang = lang, accent = accent, onApplyProfile = onApplyDeviceTier)
                    ExpressiveSectionCard(if (isS21U) tr(lang, "Galaxy S21 Ultra • Без root", "Galaxy S21 Ultra • Без root", "Galaxy S21 Ultra • No Root") else tr(lang, "Режим S21 Ultra (ограничен)", "Режим S21 Ultra (обмежений)", "S21 Ultra Mode (Locked)")) {
                        Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            AcousticPulseAnimation(accent = accent, active = warmBassEnabled && isS21U && isPlaying)
                            Surface(shape = CircleShape, color = if (!isS21U) MaterialTheme.colorScheme.surfaceVariant else if (warmBassEnabled && dspActive) Color(0xFF10B981).copy(0.2f) else MaterialTheme.colorScheme.surfaceVariant) {
                                Text(
                                    text = if (!isS21U) tr(lang, "🔒 Только для Galaxy S21 Ultra", "🔒 Лише для Galaxy S21 Ultra", "🔒 Galaxy S21 Ultra only")
                                    else if (warmBassEnabled && dspActive) tr(lang, "● Активно", "● Активно", "● Active")
                                    else if (warmBassEnabled) tr(lang, "● Ожидает трек", "● Очікує трек", "● Waiting track")
                                    else tr(lang, "○ Выкл", "○ Вимк", "○ Off"),
                                    color = if (isS21U && warmBassEnabled && dspActive) Color(0xFF10B981) else MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = MaterialTheme.typography.labelLarge,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                )
                            }
                            Text("Session #$realSessionId • ${tr(lang, "Бас 135 Hz • Лимитер ВКЛ", "Бас 135 Hz • Лімітер УВІМК", "Bass 135 Hz • Limiter ON")}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Spacer(Modifier.height(14.dp))
                        Button(onClick = { if (isS21U) onWarmBassToggle() }, enabled = isS21U, shape = CircleShape, colors = ButtonDefaults.buttonColors(containerColor = if (warmBassEnabled && isS21U) Color(0xFF10B981) else accent, disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant), modifier = Modifier.fillMaxWidth().height(52.dp)) {
                            Icon(if (!isS21U) Icons.Rounded.Lock else if (warmBassEnabled) Icons.Rounded.Check else Icons.Rounded.GraphicEq, null, tint = if (!isS21U) MaterialTheme.colorScheme.onSurfaceVariant else if (warmBassEnabled) Color.White else MaterialTheme.colorScheme.onPrimary)
                            Spacer(Modifier.width(8.dp))
                            Text(if (!isS21U) tr(lang, "Доступно только на S21 Ultra", "Доступно лише на S21 Ultra", "Galaxy S21 Ultra only") else if (warmBassEnabled) tr(lang, "S21 Ultra Warm Bass — Активно", "S21 Ultra Warm Bass — Активно", "S21 Ultra Warm Bass — Active") else tr(lang, "Включить S21 Ultra Warm Bass", "Увімкнути S21 Ultra Warm Bass", "Enable S21 Ultra Warm Bass"), style = MaterialTheme.typography.labelLarge, color = if (!isS21U) MaterialTheme.colorScheme.onSurfaceVariant else if (warmBassEnabled) Color.White else MaterialTheme.colorScheme.onPrimary)
                        }
                    }
                    ExpressiveSectionCard(tr(lang, "Виброотклик и стиль", "Вібровідгук і стиль", "Haptics & Feel")) {
                        SegmentedChoiceRow(listOf(0 to tr(lang, "Выкл", "Вимк", "Off"), 1 to tr(lang, "Мягко", "М’яко", "Soft"), 2 to tr(lang, "Средне", "Середньо", "Med"), 3 to tr(lang, "Чётко", "Чітко", "Crisp")), hapticLevel, accent, onHapticChange)
                        Spacer(Modifier.height(10.dp))
                        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            HapticStyle.entries.forEach { hs ->
                                FilterPill(tr(lang, hs.ru, hs.uk, hs.en), hs == hapticStyle) { onHapticStyleChange(hs) }
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(tr(lang, "Лайк и регулировка вейвформ всегда используют мягкий Dubstep Swell; пауза — глухой стук.", "Лайк і вейвформа завжди використовують м'який Dubstep Swell; пауза — глухий стук.", "Favorite & waveform always use soft Dubstep Swell; Play/Pause uses Soft Thud."), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    ExpressiveSectionCard(tr(lang, "Автопереключение вывода", "Автоперемикання виводу", "Auto Output Switching")) {
                        EngineSwitchRow(
                            tr(lang, "Динамики ↔ Наушники", "Динаміки ↔ Навушники", "Speakers ↔ Headphones"),
                            tr(lang, "Автоматически переключает профиль EQ и движка при подключении Bluetooth", "Автоматично перемикає профіль EQ і рушія при підключенні Bluetooth", "Auto-switches EQ & engine profile when Bluetooth connects"),
                            autoSwitchOutput,
                            accent,
                            onAutoSwitchOutputChange
                        )
                    }
                    ExpressiveSectionCard(tr(lang, "Аудиовыход и движки", "Аудіовивід і рушії", "Audio Output & Engines")) {
                        OutputProfile.entries.forEach { p ->
                            val sel = p == outputProfile
                            Surface(onClick = { onOutputChange(p) }, shape = RoundedCornerShape(22.dp), color = if (sel) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
                                Row(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(if (p == OutputProfile.S21U_SPEAKERS) Icons.Rounded.Speaker else Icons.Rounded.Headphones, null, tint = if (sel) accent else MaterialTheme.colorScheme.onSurfaceVariant)
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) { Text(p.label, style = MaterialTheme.typography.titleSmall); Text(p.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                                    if (p.isBeta) Surface(shape = CircleShape, color = accent.copy(0.2f)) { Text("BETA", style = MaterialTheme.typography.labelSmall, color = accent, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)) }
                                }
                            }
                        }
                    }
                }

                SettingsSubpage.APPEARANCE -> {
                    val isNativeSkin = activeSkin == HarmoniaSkin.HARMONIA
                    ExpressiveSectionCard(tr(lang, "Тема и 12 акцентов (включая ч/б)", "Тема та 12 акцентів (включно з ч/б)", "Theme & 12 Accents (incl. B/W)")) {
                        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AppThemeMode.entries.forEach { m ->
                                val allowed = activeSkin.allowsMaterialYou || m == AppThemeMode.AUTO || m == AppThemeMode.LIGHT || m == AppThemeMode.OLED
                                Box(modifier = Modifier.alpha(if (allowed) 1f else 0.36f)) {
                                    FilterPill(tr(lang, m.labelRu, m.labelUk, m.labelEn), m == themeMode) {
                                        if (allowed) onThemeChange(m)
                                        else onLockedNotice(tr(lang, "Эта тема недоступна для ${activeSkin.label}", "Ця тема недоступна для ${activeSkin.label}", "Unavailable in ${activeSkin.label} skin"))
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        HarmoniaOnlyLock(locked = !activeSkin.allowsMaterialYou, lang = lang, onLockedTap = onLockedNotice) {
                        EngineSwitchRow(
                            tr(lang, "Адаптивный Material You ★ Рекомендуем", "Адаптивний Material You ★ Рекомендуємо", "Adaptive Material You ★ Recommended"),
                            if (activeSkin.allowsMaterialYou) {
                                tr(lang, "Берёт палитру прямо из обоев Android 12+", "Бере палітру прямо зі шпалер Android 12+", "Syncs colors directly from your wallpaper")
                            } else {
                                tr(lang, "Отключён для скина ${activeSkin.label}", "Вимкнено для скіна ${activeSkin.label}", "Disabled for ${activeSkin.label} skin")
                            },
                            useMaterialYou && activeSkin.allowsMaterialYou,
                            accent,
                            { enabled -> if (activeSkin.allowsMaterialYou) onMaterialYouChange(enabled) }
                        )
                        }
                        Spacer(Modifier.height(14.dp))
                        val swatchesLocked = !activeSkin.allowsMaterialYou
                        Row(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterPill(tr(lang, "Сплошной", "Суцільний", "Solid"), !useGradientPalette) { onUseGradientChange(false) }
                            FilterPill(tr(lang, "Градиент (12)", "Градієнт (12)", "Gradient (12)"), useGradientPalette) {
                                if (!swatchesLocked) {
                                    if (useMaterialYou) onMaterialYouChange(false)
                                    onUseGradientChange(true)
                                } else onLockedNotice(tr(lang, "Цвета фиксированы для ${activeSkin.label}", "Кольори фіксовані для ${activeSkin.label}", "Colors are fixed for ${activeSkin.label}"))
                            }
                        }
                        if (useGradientPalette && !swatchesLocked) {
                            Column(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                                HarmoniaGradientSwatches.chunked(6).forEachIndexed { rIdx, rowG ->
                                    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                        rowG.forEachIndexed { cIdx, pair ->
                                            val gIdx = rIdx * 6 + cIdx
                                            val sel = gIdx == gradientIndex
                                            Box(
                                                modifier = Modifier
                                                    .size(40.dp)
                                                    .clip(CircleShape)
                                                    .background(androidx.compose.ui.graphics.Brush.linearGradient(listOf(pair.first, pair.second)))
                                                    .border(if (sel) 2.5.dp else 1.dp, if (sel) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.onSurfaceVariant.copy(0.28f), CircleShape)
                                                    .clickable { onGradientIndexChange(gIdx) },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (sel) Icon(Icons.Rounded.Check, null, tint = Color.White, modifier = Modifier.size(18.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        val swatchesDimmed = swatchesLocked || useMaterialYou
                        Column(modifier = Modifier.fillMaxWidth().alpha(if (swatchesDimmed) 0.38f else 1f)) {
                            accentSwatches.chunked(6).forEachIndexed { rowIdx, rowColors ->
                                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                    rowColors.forEachIndexed { colIdx, col ->
                                        val idx = rowIdx * 6 + colIdx; val sel = idx == accentIndex && !useMaterialYou && !swatchesLocked
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(CircleShape)
                                                .background(col)
                                                .border(
                                                    if (sel) 2.5.dp else 1.dp,
                                                    if (sel) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.onSurfaceVariant.copy(0.28f),
                                                    CircleShape
                                                )
                                                .clickable {
                                                    if (swatchesLocked) {
                                                        onLockedNotice(tr(lang, "Цвета фиксированы для ${activeSkin.label}", "Кольори фіксовані для ${activeSkin.label}", "Colors are fixed for ${activeSkin.label}"))
                                                    } else {
                                                        if (useMaterialYou) onMaterialYouChange(false)
                                                        onAccentChange(idx)
                                                    }
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (sel) Icon(Icons.Rounded.Check, null, tint = if (col == Color.White) Color.Black else Color.White, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                    HarmoniaOnlyLock(locked = !isNativeSkin, lang = lang, onLockedTap = onLockedNotice) {
                    ExpressiveSectionCard(tr(lang, "Стиль плеера", "Стиль плеєра", "Player Style")) {
                        PlayerStyle.entries.forEach { st ->
                            val sel = st == playerStyle
                            Surface(onClick = { onPlayerStyleChange(st) }, shape = RoundedCornerShape(22.dp), color = if (sel) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(0.5f), modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
                                Row(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                                    PlayerStyleMiniPreview(st, accent); Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) { Text(st.label, style = MaterialTheme.typography.titleSmall, color = if (sel) accent else MaterialTheme.colorScheme.onSurface); Text(tr(lang, st.descRu, st.descUk, st.descEn), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                                    if (sel) Icon(Icons.Rounded.Check, null, tint = accent, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                    }
                    HarmoniaOnlyLock(locked = !isNativeSkin, lang = lang, onLockedTap = onLockedNotice) {
                    ExpressiveSectionCard(tr(lang, "Режимы блюра и зернистость", "Режими блюру та зернистість", "Blur Modes & Grain")) {
                        SegmentedChoiceRow(BlurMode.entries.map { it to tr(lang, it.ru, it.uk, it.en) }, blurMode, accent, onBlurModeChange)
                        Spacer(Modifier.height(12.dp))
                        EngineSliderRow(tr(lang, "Сила блюра и жидкости", "Сила блюру та рідини", "Blur & liquid strength"), tr(lang, "0 dp полностью выключает блюр", "0 dp повністю вимикає блюр", "0 dp fully disables blur"), "${blurIntensity.roundToInt()} dp", blurIntensity, 0f..44f, 28f, accent, onBlurChange, onSliderResetHaptic)
                        EngineSliderRow(tr(lang, "Матовость и зернистость", "Матовість і зернистість", "Matte frosted grain"), tr(lang, "Двойной тап сбрасывает на 62%", "Подвійний тап скидає на 62%", "Double-tap resets to 62%"), "${(grainIntensity * 100).roundToInt()}%", grainIntensity, 0f..1f, 0.62f, accent, onGrainChange, onSliderResetHaptic)
                        Spacer(Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) { Text(tr(lang, "Градиент в такт музыке", "Градієнт в такт музиці", "Beat-reactive gradient"), style = MaterialTheme.typography.titleSmall); Text(tr(lang, "Реагирует на бас, середину и верха", "Реагує на бас, середину та верхи", "Reacts to bass, mids & highs"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                            Switch(checked = beatGradientEnabled, onCheckedChange = onBeatGradientChange, colors = SwitchDefaults.colors(checkedTrackColor = accent))
                        }
                    }
                    }
                    HarmoniaOnlyLock(locked = !isNativeSkin, lang = lang, onLockedTap = onLockedNotice) {
                    ExpressiveSectionCard(tr(lang, "Стиль кнопок (6 вариантов)", "Стиль кнопок (6 варіантів)", "Button Style (6 options)")) {
                        ButtonStyle.entries.forEach { st ->
                            val sel = st == buttonStyle
                            Surface(onClick = { onButtonStyleChange(st) }, shape = RoundedCornerShape(22.dp), color = if (sel) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(0.5f), modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
                                Row(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                                    ButtonStyleMiniPreview(st, accent); Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) { Text(st.label, style = MaterialTheme.typography.titleSmall, color = if (sel) accent else MaterialTheme.colorScheme.onSurface); Text(tr(lang, st.descRu, st.descUk, st.descEn), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                                    if (sel) Icon(Icons.Rounded.Check, null, tint = accent, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                    }
                    HarmoniaOnlyLock(locked = !isNativeSkin, lang = lang, onLockedTap = onLockedNotice) {
                    ExpressiveSectionCard(tr(lang, "Стиль дорожки (6 вариантов)", "Стиль доріжки (6 варіантів)", "Seekbar Style (6 options)")) {
                        SeekbarStyle.entries.forEach { st ->
                            val sel = st == seekbarStyle
                            Surface(onClick = { onSeekbarStyleChange(st) }, shape = RoundedCornerShape(22.dp), color = if (sel) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(0.5f), modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
                                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Column(modifier = Modifier.weight(1f)) { Text(st.label, style = MaterialTheme.typography.titleSmall, color = if (sel) accent else MaterialTheme.colorScheme.onSurface); Text(tr(lang, st.descRu, st.descUk, st.descEn), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                                        if (sel) Icon(Icons.Rounded.Check, null, tint = accent, modifier = Modifier.size(18.dp))
                                    }
                                    Spacer(Modifier.height(6.dp)); SeekbarStyleMiniPreview(st, accent)
                                }
                            }
                        }
                    }
                    }
                }

                SettingsSubpage.ANIMATIONS -> {
                    ExpressiveSectionCard(tr(lang, "Движок Harmonia Motion (2 режима)", "Рушій Harmonia Motion (2 режими)", "Harmonia Motion (2 Modes)")) {
                        SegmentedChoiceRow(
                            listOf(
                                false to tr(lang, "Стабильный ★", "Стабільний ★", "Stable ★"),
                                true to tr(lang, "Экстрим (BETA)", "Екстрим (BETA)", "Extreme (BETA)")
                            ),
                            motionExtreme,
                            if (motionExtreme) Color(0xFFEF4444) else accent
                        ) { wantExtreme ->
                            if (wantExtreme && !motionExtreme) onRequestExtremeMode()
                            else if (!wantExtreme && motionExtreme) onDisableExtremeMode()
                        }
                        Spacer(Modifier.height(12.dp))
                        if (motionExtreme) {
                            HarmoniaMotionExtremeShowcase(accent = accent)
                        } else {
                            HarmoniaMotionShowcaseBanner(accent = accent, preset = animPreset)
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFFEF4444).copy(alpha = 0.12f))
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Icon(Icons.Rounded.Warning, null, tint = Color(0xFFEF4444), modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                tr(lang, "Ранний доступ / Экспериментальные: глобальный физический морф (требуется перезапуск).", "Ранній доступ / Експериментальні: глобальний фізичний морф (потрібен перезапуск).", "Early Access / Experimental: global physical morph (restart required)."),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                    ExpressiveSectionCard(tr(lang, "Физика и пресеты (6 вариантов)", "Фізика і пресети (6 варіантів)", "Motion Presets (6 options)")) { AnimPreset.entries.forEach { p -> OptionRowCard(p.label, tr(lang, p.descRu, p.descUk, p.descEn), p == animPreset, accent) { onAnimPresetChange(p); onSliderResetHaptic() } } }

                }

                SettingsSubpage.LIBRARY -> {
                    val losslessPct = if (totalTracksCount > 0) ((losslessCount * 100f) / totalTracksCount).roundToInt() else 0
                    ExpressiveSectionCard(tr(lang, "Статистика медиатеки", "Статистика медіатеки", "Library Stats")) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                                Text("$totalTracksCount", style = MaterialTheme.typography.headlineSmall, color = accent)
                                Text(tr(lang, "треков", "треків", "tracks"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                                Text("$losslessPct%", style = MaterialTheme.typography.headlineSmall, color = accent)
                                Text("LOSSLESS", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                                Text("%.1fч".format(totalDurationHours), style = MaterialTheme.typography.headlineSmall, color = accent)
                                Text(tr(lang, "длительность", "тривалість", "duration"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                                Text("$favCount", style = MaterialTheme.typography.headlineSmall, color = accent)
                                Text(tr(lang, "избранных", "обраних", "favorites"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                    ExpressiveSectionCard(tr(lang, "Фильтры и поведение", "Фільтри та поведінка", "Filters & Behavior")) {
                        Text(tr(lang, "Скрывать аудио короче", "Приховувати аудіо коротші", "Hide audio shorter than"), style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(8.dp))
                        SegmentedChoiceRow(listOf(4 to "4с", 15 to "15с", 30 to "30с", 60 to "60с"), minDurationSec, accent, onMinDurationChange)
                        Spacer(Modifier.height(12.dp))
                        EngineSwitchRow(tr(lang, "Показывать формат в списке", "Показувати формат у списку", "Show quality badge"), tr(lang, "Бейдж FLAC · LOSSLESS справа", "Бейдж FLAC · LOSSLESS праворуч", "FLAC · LOSSLESS chip on rows"), showQualityBadge, accent, onShowQualityBadgeChange)
                        EngineSwitchRow(tr(lang, "Не выключать экран в плеере", "Не вимикати екран у плеєрі", "Keep screen on"), tr(lang, "Экран не гаснет, пока открыт плеер", "Екран не гасне, поки відкритий плеєр", "Screen stays awake on full player"), keepScreenOn, accent, onKeepScreenOnChange)
                    }
                }

                SettingsSubpage.CUSTOMIZE -> {
                    ExpressiveSectionCard(tr(lang, "Готовые образы (1 тап)", "Готові образи (1 тап)", "Look Profiles (1-Tap)")) {
                        LookProfile.entries.forEach { lp ->
                            OptionRowCard(lp.label, tr(lang, lp.descRu, lp.descUk, lp.descEn), false, accent) {
                                onApplyLookProfile(lp)
                                onSliderResetHaptic()
                            }
                        }
                    }
                    ExpressiveSectionCard(tr(lang, "Живое превью стиля", "Живе прев'ю стилю", "Live Style Preview")) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(cardCornerDp.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f))
                                .border(1.dp, accent.copy(0.28f), RoundedCornerShape(cardCornerDp.dp))
                                .padding(horizontal = 14.dp, vertical = listDensity.vPadDp.dp)
                        ) {
                            Text("Leave me Alone", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                            Text(if (showAlbumInList) "Avxiid · Studio Tape" else "Avxiid", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    ExpressiveSectionCard(tr(lang, "Масштаб и шрифт (10 стилей)", "Масштаб і шрифт (10 стилів)", "Scale & Typography (10 Fonts)")) {
                        EngineSliderRow(tr(lang, "Масштаб текста", "Масштаб тексту", "Text scale"), tr(lang, "Двойной тап — 1.00×", "Подвійний тап — 1.00×", "Double-tap resets to 1.00×"), "%.2f×".format(textScale), textScale, 0.85f..1.15f, 1.0f, accent, onTextScaleChange, onSliderResetHaptic)
                        EngineSliderRow(tr(lang, "Общий масштаб интерфейса", "Загальний масштаб інтерфейсу", "Global UI scale"), tr(lang, "Двойной тап — 1.00×", "Подвійний тап — 1.00×", "Double-tap resets to 1.00×"), "%.2f×".format(uiScale), uiScale, 0.88f..1.12f, 1.0f, accent, onUiScaleChange, onSliderResetHaptic)
                        Spacer(Modifier.height(10.dp))
                        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FontPreset.entries.forEach { fp ->
                                FilterPill(fp.label, fp == fontPreset) { onFontPresetChange(fp); onSliderResetHaptic() }
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(tr(lang, "Плотность списка треков", "Щільність списку треків", "Track list density"), style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(6.dp))
                        SegmentedChoiceRow(ListDensity.entries.map { it to tr(lang, it.ru, it.uk, it.en) }, listDensity, accent, onListDensityChange)
                        Spacer(Modifier.height(8.dp))
                        EngineSwitchRow(tr(lang, "Показывать альбом в списке", "Показувати альбом у списку", "Show album in list"), tr(lang, "Формат: Исполнитель · Альбом", "Формат: Виконавець · Альбом", "Artist · Album subtitle"), showAlbumInList, accent, onShowAlbumInListChange)
                    }
                    ExpressiveSectionCard(tr(lang, "Геометрия и OLED-режим", "Геометрія та OLED-режим", "Geometry & OLED")) {
                        EngineSliderRow(tr(lang, "Скругление карточек", "Заокруглення карток", "Card corner radius"), tr(lang, "Двойной тап сбрасывает на 24 dp", "Подвійний тап скидає на 24 dp", "Double-tap resets to 24 dp"), "${cardCornerDp.roundToInt()} dp", cardCornerDp, 14f..32f, 24f, accent, onCardCornerChange, onSliderResetHaptic)
                        EngineSliderRow(tr(lang, "Скругление обложек", "Заокруглення обкладинок", "Cover corner radius"), tr(lang, "Двойной тап сбрасывает на 16 dp", "Подвійний тап скидає на 16 dp", "Double-tap resets to 16 dp"), "${artCornerDp.roundToInt()} dp", artCornerDp, 6f..26f, 16f, accent, onArtCornerChange, onSliderResetHaptic)
                        Spacer(Modifier.height(8.dp))
                        EngineSwitchRow(tr(lang, "Ночной диммер обложек", "Нічний диммер обкладинок", "OLED cover dimmer"), tr(lang, "Слегка приглушает яркие обложки ночью", "Злегка приглушає яскраві обкладинки вночі", "Softly dims bright album art at night"), oledDimCovers, accent, onOledDimCoversChange)
                        Spacer(Modifier.height(4.dp))
                        EngineSwitchRow(
                            tr(lang, "Инверсия перемотки вейвформ", "Інверсія перемотування вейвформи", "Invert waveform scrub"),
                            tr(lang, "Меняет направление протяжки на дорожке (запрос бета-тестера)", "Змінює напрямок прокрутки на доріжці (запит бета-тестера)", "Flips left/right drag direction on waveform seekbar"),
                            invertWaveformSeek,
                            accent,
                            onInvertWaveformSeekChange
                        )
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = { onResetAppearance(); onSliderResetHaptic() },
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            modifier = Modifier.fillMaxWidth().height(46.dp)
                        ) {
                            Text(tr(lang, "Сбросить оформление", "Скинути оформлення", "Reset appearance"), color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }

                SettingsSubpage.LAB -> {
                    ExpressiveSectionCard(tr(lang, "Экспериментальные функции", "Експериментальні функції", "Experimental Lab")) {
                        EngineSwitchRow(tr(lang, "Чистый тракт (Direct Bypass)", "Чистий тракт (Direct Bypass)", "Direct Bypass"), tr(lang, "Мгновенно отключает весь Harmonia Engine", "Миттєво вимикає весь Harmonia Engine", "Bypass all Harmonia Engine DSP"), !engine.enabled, accent) { bypass -> onEngineChange(engine.copy(enabled = !bypass)) }
                        Spacer(Modifier.height(10.dp))
                        Text(tr(lang, "Если обновил обложку или теги в файле — очисти кэш, и плеер перечитает всё заново.", "Якщо оновив обкладинку або теги у файлі — очисти кеш, і плеєр перечитає все заново.", "If you updated cover art or tags, clear cache to force a clean rescan."), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(10.dp))
                        Button(onClick = { onClearCaches(); onSliderResetHaptic() }, shape = CircleShape, colors = ButtonDefaults.buttonColors(containerColor = accent), modifier = Modifier.fillMaxWidth().height(48.dp)) {
                            Icon(Icons.Rounded.DeleteSweep, null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(tr(lang, "Очистить кэш обложек и волн", "Очистити кеш обкладинок і хвиль", "Clear cover & waveform cache"), color = MaterialTheme.colorScheme.onPrimary)
                        }
                    }
                }

                SettingsSubpage.PRO_DSP -> {
                    ExpressiveSectionCard(tr(lang, "PRO-профили звука (7 режимов)", "PRO-профілі звуку (7 режимів)", "PRO Sound Profiles (7 Modes)")) {
                        ProDspProfile.entries.forEach { prof ->
                            OptionRowCard(prof.label, tr(lang, prof.descRu, prof.descUk, prof.descEn), false, accent) {
                                onEngineChange(applyProDspProfile(engine, prof))
                                onSliderResetHaptic()
                            }
                        }
                    }
                    ExpressiveSectionCard(tr(lang, "Точная настройка реверба и старта", "Точне налаштування ревербу і старту", "Reverb HPF & Fade-In")) {
                        Text(tr(lang, "Срез баса (HPF) перед реверберацией", "Зріз басу (HPF) перед реверберацією", "Reverb High-Pass Filter (HPF)"), style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(6.dp))
                        SegmentedChoiceRow(
                            listOf(0f to tr(lang, "Выкл", "Вимк", "Off"), 120f to "120", 180f to "180★", 280f to "280", 400f to "400"),
                            engine.reverbHpfHz,
                            accent
                        ) { onEngineChange(engine.copy(reverbHpfHz = it)) }
                        Spacer(Modifier.height(14.dp))
                        Text(tr(lang, "Плавный старт (Fade-in на Play)", "Плавний старт (Fade-in на Play)", "Play Fade-In Duration"), style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(6.dp))
                        SegmentedChoiceRow(
                            listOf(0f to "0мс", 120f to "120★", 280f to "280", 500f to "500"),
                            engine.fadeInMs,
                            accent
                        ) { onEngineChange(engine.copy(fadeInMs = it)) }
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = { onEngineChange(HarmoniaEngineState(enabled = engine.enabled)); onSliderResetHaptic() },
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            modifier = Modifier.fillMaxWidth().height(46.dp)
                        ) {
                            Text(tr(lang, "Сбросить PRO-настройки", "Скинути PRO-налаштування", "Reset PRO settings"), color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }

            }
        }
    }
}

@Composable
private fun EngineSliderRow(title: String, desc: String, valueText: String, value: Float, range: ClosedFloatingPointRange<Float>, defaultValue: Float, accent: Color, onChange: (Float) -> Unit, onResetHaptic: () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text(title, style = MaterialTheme.typography.labelLarge); Text(valueText, style = MaterialTheme.typography.labelMedium, color = accent) }
        if (desc.isNotEmpty()) Text(desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        HarmoniaWaveformSlider(value, range, defaultValue, accent, valueText, onChange, onResetHaptic)
    }
}

@Composable
private fun EngineSwitchRow(title: String, desc: String, checked: Boolean, accent: Color, onChange: (Boolean) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) { Text(title, style = MaterialTheme.typography.titleSmall); Text(desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        Switch(checked = checked, onCheckedChange = onChange, colors = SwitchDefaults.colors(checkedTrackColor = accent))
    }
}

// LTPO-friendly: sleeps completely when paused & bars have settled to rest!
@Composable
private fun SmoothSpectrumBarCanvas(fftBars: FloatArray, accent: Color, isPlaying: Boolean) {
    val smoothed = remember { FloatArray(12) { 0.06f } }
    val latestBars by rememberUpdatedState(fftBars)
    var frameTick by remember { mutableIntStateOf(0) }

    LaunchedEffect(isPlaying) {
        while (isActive) {
            var anyMoving = false
            withFrameNanos {
                val src = latestBars
                for (i in 0 until 12) {
                    val target = if (isPlaying && src.isNotEmpty()) src[(i * src.size) / 12].coerceIn(0.06f, 1f) else 0.06f
                    val factor = if (target > smoothed[i]) 0.34f else 0.14f
                    val next = smoothed[i] + (target - smoothed[i]) * factor
                    if (kotlin.math.abs(next - smoothed[i]) > 0.004f || next > 0.068f) anyMoving = true
                    smoothed[i] = if (!isPlaying && next < 0.068f) 0.06f else next
                }
                frameTick++
            }
            if (!isPlaying && !anyMoving) break
        }
    }

    Canvas(modifier = Modifier.fillMaxWidth().height(76.dp)) {
        val _t = frameTick
        val count = 12; val gap = 10f; val bw = ((size.width - gap * (count - 1)) / count).coerceAtLeast(6f)
        for (i in 0 until count) {
            val v = smoothed[i].coerceIn(0.06f, 1f); val bh = size.height * v
            drawRoundRect(accent.copy((0.35f + v * 0.65f).coerceIn(0f, 1f)), Offset(i * (bw + gap), size.height - bh), Size(bw, bh), CornerRadius(bw / 2f, bw / 2f))
        }
    }
}

// LTPO-friendly: only animates when active == true!
@Composable
private fun AcousticPulseAnimation(accent: Color, active: Boolean) {
    val phase = if (active) {
        rememberInfiniteTransition(label = "ac_pulse").animateFloat(0f, (2 * PI).toFloat(), infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart), label = "ac_ph").value
    } else 0f
    val inactiveColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(0.28f)
    Canvas(modifier = Modifier.fillMaxWidth().height(72.dp)) {
        val midY = size.height / 2f; val bars = 18; val gap = 10f; val bw = ((size.width - gap * (bars - 1)) / bars).coerceAtLeast(6f)
        for (i in 0 until bars) {
            val t = i / (bars - 1f); val env = sin(t * PI).toFloat()
            val amp = if (active) (0.35f + 0.65f * sin(phase * 2f + i * 0.55f)) * env else 0.25f * env + 0.1f
            val h = (size.height * 0.78f * amp).coerceAtLeast(10f)
            drawRoundRect(if (active) accent.copy((0.35f + 0.65f * amp).coerceIn(0f, 1f)) else inactiveColor, Offset(i * (bw + gap), midY - h / 2f), Size(bw, h), CornerRadius(bw / 2f, bw / 2f))
        }
    }
}

@Composable
private fun ButtonStyleMiniPreview(style: ButtonStyle, accent: Color) {
    val shape: Shape = when (style) { ButtonStyle.SOFT -> RoundedCornerShape(12.dp); ButtonStyle.SQUIRCLE -> RoundedCornerShape(9.dp); else -> CircleShape }
    val bg = if (style == ButtonStyle.OUTLINED || style == ButtonStyle.MINIMAL) Color.Transparent else accent
    val fg = if (style == ButtonStyle.OUTLINED || style == ButtonStyle.MINIMAL) accent else MaterialTheme.colorScheme.onPrimary
    val borderMod = if (style == ButtonStyle.OUTLINED) Modifier.border(2.dp, accent, shape) else Modifier
    Box(modifier = Modifier.size(38.dp).clip(shape).then(borderMod).background(bg), contentAlignment = Alignment.Center) { Icon(Icons.Rounded.PlayArrow, null, tint = fg, modifier = Modifier.size(20.dp)) }
}

@Composable
private fun SeekbarStyleMiniPreview(style: SeekbarStyle, accent: Color) {
    Canvas(modifier = Modifier.fillMaxWidth().height(18.dp)) {
        val midY = size.height / 2f; val inactive = accent.copy(0.24f); val p = 0.58f
        when (style) {
            SeekbarStyle.WAVEFORM -> { val n = 26; val step = size.width / n; for (i in 0 until n) { val h = (0.35f + 0.6f * kotlin.math.abs(sin(i * 0.65f))) * size.height; drawRoundRect(if (i / n.toFloat() <= p) accent else inactive, Offset(i * step + 1f, midY - h / 2f), Size(step * 0.55f, h), CornerRadius(3f, 3f)) } }
            SeekbarStyle.WAVY -> { val path = Path(); for (i in 0..40) { val x = size.width * p * (i / 40f); val y = midY + sin(x * 0.14f) * 5f; if (i == 0) path.moveTo(x, y) else path.lineTo(x, y) }; drawPath(path, accent, style = Stroke(4.5f, cap = StrokeCap.Round)); drawLine(inactive, Offset(size.width * p + 4f, midY), Offset(size.width, midY), 4.5f, StrokeCap.Round) }
            SeekbarStyle.PILL -> { drawRoundRect(inactive, Offset(0f, midY - 5f), Size(size.width, 10f), CornerRadius(5f, 5f)); drawRoundRect(accent, Offset(0f, midY - 5f), Size(size.width * p, 10f), CornerRadius(5f, 5f)) }
            SeekbarStyle.THIN -> { drawLine(inactive, Offset(0f, midY), Offset(size.width, midY), 3.5f, StrokeCap.Round); drawLine(accent, Offset(0f, midY), Offset(size.width * p, midY), 3.5f, StrokeCap.Round); drawCircle(accent, 6f, Offset(size.width * p, midY)) }
            SeekbarStyle.BLOCKS -> { val n = 18; val gap = 4f; val sw = (size.width - gap * (n - 1)) / n; for (i in 0 until n) drawRoundRect(if (i / n.toFloat() <= p) accent else inactive, Offset(i * (sw + gap), midY - 5f), Size(sw, 10f), CornerRadius(3f, 3f)) }
            SeekbarStyle.DOTTED -> { val n = 18; val step = size.width / (n - 1); for (i in 0 until n) drawCircle(if (i / (n - 1f) <= p) accent else inactive, 4f, Offset(i * step, midY)) }
        }
    }
}

@Composable
private fun SettingsHubCard(icon: ImageVector, title: String, subtitle: String, badge: String? = null, onClick: () -> Unit) {
    Surface(onClick = onClick, shape = RoundedCornerShape(26.dp), color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(48.dp).clip(RoundedCornerShape(16.dp)).background(MaterialTheme.colorScheme.primaryContainer), contentAlignment = Alignment.Center) { Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp)) }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) { Text(title, style = MaterialTheme.typography.titleMedium); Spacer(Modifier.height(2.dp)); Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            if (badge != null) Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primary) { Text(badge, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)) }
        }
    }
}

@Composable
internal fun ExpressiveSectionCard(title: String, content: @Composable () -> Unit) {
    Surface(shape = RoundedCornerShape(28.dp), color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) { Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface); Spacer(Modifier.height(10.dp)); content() }
    }
}

@Composable
private fun OptionRowCard(title: String, desc: String, selected: Boolean, accent: Color, onClick: () -> Unit) {
    Surface(onClick = onClick, shape = RoundedCornerShape(22.dp), color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(0.5f), modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
        Row(modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) { Text(title, style = MaterialTheme.typography.titleSmall, color = if (selected) accent else MaterialTheme.colorScheme.onSurface); Text(desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            if (selected) Box(modifier = Modifier.size(26.dp).clip(CircleShape).background(accent), contentAlignment = Alignment.Center) { Icon(Icons.Rounded.Check, null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(16.dp)) }
        }
    }
}

@Composable
private fun <T> SegmentedChoiceRow(items: List<Pair<T, String>>, selected: T, accent: Color, onSelect: (T) -> Unit) {
    Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(4.dp)) {
            items.forEach { (value, label) ->
                val isSel = value == selected
                Surface(onClick = { onSelect(value) }, shape = CircleShape, color = if (isSel) accent else Color.Transparent, modifier = Modifier.weight(1f)) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 9.dp)) { Text(label, style = MaterialTheme.typography.labelMedium, color = if (isSel) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                }
            }
        }
    }
}


@Composable
private fun PlayerStyleMiniPreview(style: PlayerStyle, accent: Color) {
    val shape: Shape = if (style == PlayerStyle.VINYL) CircleShape else RoundedCornerShape(10.dp)
    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)),
        contentAlignment = Alignment.Center
    ) {
        val innerSize = when (style) {
            PlayerStyle.FULL_BLEED -> 34.dp
            PlayerStyle.COMPACT -> 20.dp
            PlayerStyle.VINYL -> 28.dp
            PlayerStyle.CLASSIC -> 26.dp
        }
        Box(
            modifier = Modifier
                .size(innerSize)
                .clip(shape)
                .background(accent.copy(alpha = 0.78f))
                .then(if (style == PlayerStyle.VINYL) Modifier.border(2.dp, Color.White.copy(0.6f), CircleShape) else Modifier)
        )
    }
}
