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
import androidx.compose.material.icons.rounded.Lock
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
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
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
    onRefreshWidget: () -> Unit
) {
    val accent = accentSwatches[accentIndex]
    val isS21U = isRealGalaxyS21Ultra()

    AnimatedContent(
        targetState = subpage,
        transitionSpec = {
            val dir = if (targetState != SettingsSubpage.NONE) 1 else -1
            (slideInHorizontally(tween(animPreset.durationMs.coerceIn(180, 320), easing = FastOutSlowInEasing)) { (it / 5) * dir } +
                fadeIn(tween(220))) togetherWith
                (slideOutHorizontally(tween(200)) { -(it / 8) * dir } + fadeOut(tween(150)))
        },
        label = "settings_subpage"
    ) { page ->
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (page != SettingsSubpage.NONE) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clip(CircleShape).clickable { onNavigate(SettingsSubpage.NONE) }.padding(vertical = 6.dp, horizontal = 4.dp)) {
                    Icon(Icons.Rounded.ArrowBack, null, tint = MaterialTheme.colorScheme.onBackground)
                    Spacer(Modifier.width(8.dp))
                    Text(tr(lang, "Назад к опциям", "Назад до опцій", "Back to Options"), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
                }
            }

            when (page) {
                SettingsSubpage.NONE -> {
                    Text(tr(lang, "Опции", "Опції", "Options"), style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.onBackground)
                    SettingsHubCard(Icons.Rounded.Equalizer, tr(lang, "Звук и Harmonia Engine", "Звук і Harmonia Engine", "Sound & Harmonia Engine"), if (engine.enabled) tr(lang, "32-bit float Engine активен • эффекты и EQ", "32-bit float Engine активний • ефекти та EQ", "32-bit float Engine active • FX & EQ") else tr(lang, "Эквалайзер, Reverb, Stereo, Sub-Bass и спектр", "Еквалайзер, Reverb, Stereo, Sub-Bass і спектр", "EQ, Reverb, Stereo, Sub-Bass & FFT"), if (engine.enabled) "ON" else if (dspActive) "DSP" else null) { onNavigate(SettingsSubpage.AUDIO_EQ) }
                    SettingsHubCard(Icons.Rounded.Speaker, tr(lang, "Устройство и вывод", "Пристрій і вивід", "Device & Output"), if (isS21U) tr(lang, "Galaxy S21 Ultra • виброотклик и движки BETA", "Galaxy S21 Ultra • вібровідгук і рушії BETA", "Galaxy S21 Ultra • haptics & BETA engines") else tr(lang, "Профиль S21U заблокирован • вибро и вывод", "Профіль S21U заблоковано • вібро і вивід", "S21U locked • haptics & output"), if (warmBassEnabled && isS21U) "WARM" else null) { onNavigate(SettingsSubpage.DEVICE_OUTPUT) }
                    SettingsHubCard(Icons.Rounded.Palette, tr(lang, "Внешний вид", "Зовнішній вигляд", "Appearance"), tr(lang, "12 цветов, системная тема, 6 кнопок и дорожек", "12 кольорів, системна тема, 6 кнопок і доріжок", "12 colors, system theme, 6 styles w/ previews")) { onNavigate(SettingsSubpage.APPEARANCE) }
                    SettingsHubCard(Icons.Rounded.AutoAwesome, tr(lang, "Анимации и физика", "Анімації і фізика", "Animations & Physics"), tr(lang, "Режимы блюра, зернистость и 6 пресетов", "Режими блюру, зернистість і 6 пресетів", "Blur modes, grain & 6 motion presets")) { onNavigate(SettingsSubpage.ANIMATIONS) }
                    SettingsHubCard(Icons.Rounded.Widgets, tr(lang, "Виджет", "Віджет", "Widget"), tr(lang, "Адаптивный Music 11 (2×2 / 4×1 / 4×2)", "Адаптивний Music 11 (2×2 / 4×1 / 4×2)", "Adaptive Music 11 (2×2 / 4×1 / 4×2)"), "NEW") { onNavigate(SettingsSubpage.WIDGET) }
                }

                SettingsSubpage.WIDGET -> {
                    ExpressiveSectionCard(tr(lang, "Предпросмотр Music 11", "Попередній перегляд Music 11", "Music 11 Preview")) {
                        val previewBg = when (widgetStyle) {
                            "accent" -> accent.copy(alpha = widgetOpacity)
                            "cover" -> Color(0xFF1F2937).copy(alpha = widgetOpacity)
                            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = widgetOpacity)
                        }
                        val onPrev = if (widgetStyle == "accent" || widgetStyle == "cover") Color.White else MaterialTheme.colorScheme.onSurface
                        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Surface(shape = RoundedCornerShape(widgetCorner.dp), color = previewBg, modifier = Modifier.size(width = 210.dp, height = 190.dp)) {
                                Column(modifier = Modifier.fillMaxSize().padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.SpaceBetween) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("Not Like Us", style = MaterialTheme.typography.titleMedium, color = onPrev, maxLines = 1)
                                        if (widgetShowArtist) Text("Kendrick Lamar", style = MaterialTheme.typography.bodySmall, color = onPrev.copy(0.7f), maxLines = 1)
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(18.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Rounded.SkipPrevious, null, tint = onPrev, modifier = Modifier.size(26.dp))
                                        Box(modifier = Modifier.size(48.dp).clip(CircleShape).background(if (widgetStyle == "accent" || widgetStyle == "cover") Color.White else accent), contentAlignment = Alignment.Center) {
                                            Icon(Icons.Rounded.PlayArrow, null, tint = if (widgetStyle == "accent" || widgetStyle == "cover") Color.Black else MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(28.dp))
                                        }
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
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(tr(lang, "Прозрачность / матовость", "Прозорість / матовість", "Opacity / frosted"), style = MaterialTheme.typography.titleSmall)
                            Text("${(widgetOpacity * 100).roundToInt()}%", style = MaterialTheme.typography.labelLarge, color = accent)
                        }
                        M3ExpressiveSlider(widgetOpacity, 0.25f..1f, accent, onWidgetOpacityChange)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(tr(lang, "Скругление углов", "Заокруглення кутів", "Corner radius"), style = MaterialTheme.typography.titleSmall)
                            Text("${widgetCorner.roundToInt()} dp", style = MaterialTheme.typography.labelLarge, color = accent)
                        }
                        M3ExpressiveSlider(widgetCorner, 10f..44f, accent, onWidgetCornerChange)
                    }
                    ExpressiveSectionCard(tr(lang, "Элементы виджета", "Елементи віджета", "Widget Elements")) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(tr(lang, "Показывать артиста", "Показувати виконавця", "Show artist"), style = MaterialTheme.typography.titleSmall)
                            Switch(checked = widgetShowArtist, onCheckedChange = onWidgetShowArtistChange, colors = SwitchDefaults.colors(checkedTrackColor = accent))
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(tr(lang, "Полоса прогресса", "Смуга прогресу", "Progress bar"), style = MaterialTheme.typography.titleSmall)
                            Switch(checked = widgetShowProg, onCheckedChange = onWidgetShowProgChange, colors = SwitchDefaults.colors(checkedTrackColor = accent))
                        }
                        Spacer(Modifier.height(10.dp))
                        Button(onClick = onRefreshWidget, shape = CircleShape, colors = ButtonDefaults.buttonColors(containerColor = accent), modifier = Modifier.fillMaxWidth().height(48.dp)) {
                            Text(tr(lang, "Обновить виджет на экране", "Оновити віджет на екрані", "Refresh home widget"), color = MaterialTheme.colorScheme.onPrimary)
                        }
                    }
                }

                SettingsSubpage.AUDIO_EQ -> {
                    // NEW: Full 32-bit float Harmonia Engine inside ExoPlayer!
                    ExpressiveSectionCard(tr(lang, "Harmonia Engine (32-bit Float)", "Harmonia Engine (32-bit Float)", "Harmonia Engine (32-bit Float)")) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(tr(lang, "Включить Harmonia Engine", "Увімкнути Harmonia Engine", "Enable Harmonia Engine"), style = MaterialTheme.typography.titleSmall)
                                Text(tr(lang, "Обработка звука в реальном времени без root", "Обробка звуку в реальному часі без root", "Real-time pure Kotlin DSP path"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Switch(checked = engine.enabled, onCheckedChange = { onEngineChange(engine.copy(enabled = it)) }, colors = SwitchDefaults.colors(checkedTrackColor = accent))
                        }
                        Spacer(Modifier.height(10.dp))
                        Column(modifier = Modifier.fillMaxWidth().alpha(if (engine.enabled) 1f else 0.45f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            EngineSliderRow(tr(lang, "Preamp", "Preamp", "Preamp"), tr(lang, "Запас громкости перед обработкой, убирает хрип", "Запас гучності перед обробкою, прибирає хрип", "Headroom before DSP to avoid clipping"), "%+.1f dB".format(engine.preampDb), engine.preampDb, -12f..6f, accent) { onEngineChange(engine.copy(preampDb = it)) }
                            EngineSliderRow(tr(lang, "Sub-Bass (85 Hz)", "Sub-Bass (85 Hz)", "Sub-Bass (85 Hz)"), tr(lang, "Глубокий нижний бас через Low-Shelf фильтр", "Глибокий нижній бас через Low-Shelf фільтр", "Deep low-end via biquad low-shelf"), "+%.1f dB".format(engine.subBassDb), engine.subBassDb, 0f..10f, accent) { onEngineChange(engine.copy(subBassDb = it)) }
                            EngineSliderRow(tr(lang, "Warmth (Лампа)", "Warmth (Лампа)", "Warmth (Tube)"), tr(lang, "Мягкое tanh-насыщение и защитный лимитер", "М’яке tanh-насичення і захисний лімітер", "Warm tanh saturation & soft limiter"), "${(engine.warmth * 100).roundToInt()}%", engine.warmth, 0f..1f, accent) { onEngineChange(engine.copy(warmth = it)) }
                            EngineSliderRow(tr(lang, "Расширенное стерео", "Розширене стерео", "Stereo Widener"), tr(lang, "Делает сцену шире через Mid/Side матрицу", "Робить сцену ширшою через Mid/Side матрицю", "Widens soundstage via Mid/Side"), "${(engine.stereoWidth * 100).roundToInt()}%", engine.stereoWidth, 0f..1f, accent) { onEngineChange(engine.copy(stereoWidth = it)) }
                            EngineSliderRow(tr(lang, "Crossfeed", "Crossfeed", "Crossfeed"), tr(lang, "Мягкое смешение каналов для ощущения колонок", "М’яке змішування каналів для ефекту колонок", "Speaker-like blend for headphones"), "${(engine.crossfeed * 100).roundToInt()}%", engine.crossfeed, 0f..1f, accent) { onEngineChange(engine.copy(crossfeed = it)) }
                            EngineSliderRow(tr(lang, "Реверберация (Reverb)", "Реверберація (Reverb)", "Reverb"), tr(lang, "Объёмное эхо помещения и акустика пространства", "Об’ємна луна приміщення і акустика простору", "Spatial room/studio/hall ambience"), "${(engine.reverbMix * 100).roundToInt()}%", engine.reverbMix, 0f..1f, accent) { onEngineChange(engine.copy(reverbMix = it)) }
                            SegmentedChoiceRow(HarmoniaReverbPreset.entries.map { it to tr(lang, it.labelRu, it.labelUk, it.labelEn) }, engine.reverbPreset, accent) { onEngineChange(engine.copy(reverbPreset = it)) }
                            Spacer(Modifier.height(4.dp))
                            EngineSwitchRow(tr(lang, "Тонкомпенсация (Loudness)", "Тонкомпенсація (Loudness)", "Loudness Compensation"), tr(lang, "Усиливает бас и верха на тихой громкости", "Підсилює бас і верхи на тихій гучності", "Boosts lows & highs at low volume"), engine.loudnessEnabled, accent) { onEngineChange(engine.copy(loudnessEnabled = it)) }
                            EngineSwitchRow(tr(lang, "Моно-режим (Mono)", "Моно-режим (Mono)", "Mono Mode"), tr(lang, "Сводит левый и правый каналы в один", "Зводить лівий і правий канали в один", "Folds stereo into centered mono"), engine.monoEnabled, accent) { onEngineChange(engine.copy(monoEnabled = it)) }
                            EngineSwitchRow(tr(lang, "Смена каналов (L ↔ R)", "Зміна каналів (L ↔ R)", "Swap L ↔ R"), tr(lang, "Меняет левый и правый каналы местами", "Міняє лівий і правий канали місцями", "Flips left and right stereo channels"), engine.swapChannels, accent) { onEngineChange(engine.copy(swapChannels = it)) }
                        }
                    }

                    // Speed, Pitch & Sleep Timer
                    ExpressiveSectionCard(tr(lang, "Скорость, тон и таймер сна", "Швидкість, тон і таймер сну", "Speed, Pitch & Sleep Timer")) {
                        EngineSliderRow(tr(lang, "Скорость (Speed)", "Швидкість (Speed)", "Speed"), tr(lang, "Ускорение или замедление без искажений", "Прискорення або уповільнення без спотворень", "Time-stretched playback speed"), "%.2f×".format(engine.speed), engine.speed, 0.5f..2.0f, accent) { onEngineChange(engine.copy(speed = it)) }
                        EngineSliderRow(tr(lang, "Высота тона (Pitch)", "Висота тону (Pitch)", "Pitch"), tr(lang, "Сдвиг тональности трека и вокала", "Зсув тональності треку та вокалу", "Shift pitch of track and vocals"), "%.2f×".format(engine.pitch), engine.pitch, 0.5f..2.0f, accent) { onEngineChange(engine.copy(pitch = it)) }
                        Spacer(Modifier.height(6.dp))
                        Text(tr(lang, "Таймер сна (плавное затухание 10 с)", "Таймер сну (плавне згасання 10 с)", "Sleep timer (10 s smooth fade-out)"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(6.dp))
                        SegmentedChoiceRow(listOf(0 to tr(lang, "Выкл", "Вимк", "Off"), 15 to "15м", 30 to "30м", 45 to "45м", 60 to "60м"), engine.sleepTimerMin, accent) { onEngineChange(engine.copy(sleepTimerMin = it)) }
                    }

                    // Smooth EMA-interpolated FFT Spectrum (no lag!)
                    ExpressiveSectionCard(tr(lang, "Лёгкий спектр (FFT)", "Легкий спектр (FFT)", "Light Spectrum (FFT)")) {
                        if (!hasMicPerm) {
                            Text(tr(lang, "Для живых частот Android требует разрешение RECORD_AUDIO (запись звука не ведётся).", "Для живих частот Android потребує дозвіл RECORD_AUDIO (запис звуку не ведеться).", "Android requires RECORD_AUDIO permission for live frequencies."), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.height(10.dp))
                            Button(onClick = onRequestMic, shape = CircleShape, colors = ButtonDefaults.buttonColors(containerColor = accent)) {
                                Icon(Icons.Rounded.Mic, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(tr(lang, "Разрешить спектр", "Дозволити спектр", "Enable spectrum"), color = MaterialTheme.colorScheme.onPrimary)
                            }
                        } else {
                            SmoothSpectrumBarCanvas(fftBars = fftBars, accent = accent)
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
                        eqBands.forEachIndexed { idx, band ->
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("${band.label} Hz", style = MaterialTheme.typography.labelLarge)
                                    Text("%+.1f dB".format(band.gainDb), style = MaterialTheme.typography.labelMedium, color = accent)
                                }
                                M3ExpressiveSlider(band.gainDb, -6f..6f, accent) { onEqBandChange(idx, it) }
                            }
                        }
                    }

                    // Stereo balance OFF by default (100% / 100%)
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
                            Text("${tr(lang, "Верхний", "Верхній", "Top")}: ${(topBalance * 100).roundToInt()}%", style = MaterialTheme.typography.labelLarge)
                            M3ExpressiveSlider(topBalance, 0.5f..1.35f, accent) { if (stereoBalanceEnabled) onBalanceChange(it, bottomBalance) }
                            Text("${tr(lang, "Нижний", "Нижній", "Bottom")}: ${(bottomBalance * 100).roundToInt()}%", style = MaterialTheme.typography.labelLarge)
                            M3ExpressiveSlider(bottomBalance, 0.5f..1.35f, accent) { if (stereoBalanceEnabled) onBalanceChange(topBalance, it) }
                        }
                    }
                }

                SettingsSubpage.DEVICE_OUTPUT -> {
                    ExpressiveSectionCard(if (isS21U) tr(lang, "Galaxy S21 Ultra • Без root", "Galaxy S21 Ultra • Без root", "Galaxy S21 Ultra • No Root") else tr(lang, "Режим S21 Ultra (ограничен)", "Режим S21 Ultra (обмежений)", "S21 Ultra Mode (Locked)")) {
                        Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            AcousticPulseAnimation(accent = accent, active = warmBassEnabled && isS21U)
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
                        Button(
                            onClick = { if (isS21U) onWarmBassToggle() },
                            enabled = isS21U,
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (warmBassEnabled && isS21U) Color(0xFF10B981) else accent,
                                disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant
                            ),
                            modifier = Modifier.fillMaxWidth().height(52.dp)
                        ) {
                            Icon(if (!isS21U) Icons.Rounded.Lock else if (warmBassEnabled) Icons.Rounded.Check else Icons.Rounded.GraphicEq, null, tint = if (!isS21U) MaterialTheme.colorScheme.onSurfaceVariant else if (warmBassEnabled) Color.White else MaterialTheme.colorScheme.onPrimary)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                if (!isS21U) tr(lang, "Доступно только на S21 Ultra", "Доступно лише на S21 Ultra", "Galaxy S21 Ultra only")
                                else if (warmBassEnabled) tr(lang, "S21 Ultra Warm Bass — Активно", "S21 Ultra Warm Bass — Активно", "S21 Ultra Warm Bass — Active")
                                else tr(lang, "Включить S21 Ultra Warm Bass", "Увімкнути S21 Ultra Warm Bass", "Enable S21 Ultra Warm Bass"),
                                style = MaterialTheme.typography.labelLarge,
                                color = if (!isS21U) MaterialTheme.colorScheme.onSurfaceVariant else if (warmBassEnabled) Color.White else MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }

                    ExpressiveSectionCard(tr(lang, "Виброотклик", "Вібровідгук", "Haptics")) {
                        SegmentedChoiceRow(listOf(0 to tr(lang, "Выкл", "Вимк", "Off"), 1 to tr(lang, "Мягко", "М’яко", "Soft"), 2 to tr(lang, "Средне", "Середньо", "Med"), 3 to tr(lang, "Чётко", "Чітко", "Crisp")), hapticLevel, accent, onHapticChange)
                    }

                    ExpressiveSectionCard(tr(lang, "Аудиовыход и движки", "Аудіовивід і рушії", "Audio Output & Engines")) {
                        OutputProfile.entries.forEach { p ->
                            val sel = p == outputProfile
                            Surface(onClick = { onOutputChange(p) }, shape = RoundedCornerShape(22.dp), color = if (sel) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
                                Row(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(if (p == OutputProfile.S21U_SPEAKERS) Icons.Rounded.Speaker else Icons.Rounded.Headphones, null, tint = if (sel) accent else MaterialTheme.colorScheme.onSurfaceVariant)
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(p.label, style = MaterialTheme.typography.titleSmall)
                                        Text(p.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    if (p.isBeta) Surface(shape = CircleShape, color = accent.copy(0.2f)) {
                                        Text("BETA", style = MaterialTheme.typography.labelSmall, color = accent, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                SettingsSubpage.APPEARANCE -> {
                    ExpressiveSectionCard(tr(lang, "Тема и 12 акцентов (включая ч/б)", "Тема та 12 акцентів (включно з ч/б)", "Theme & 12 Accents (incl. B/W)")) {
                        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AppThemeMode.entries.forEach { m ->
                                FilterPill(tr(lang, m.labelRu, m.labelUk, m.labelEn), m == themeMode) { onThemeChange(m) }
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                        accentSwatches.chunked(6).forEachIndexed { rowIdx, rowColors ->
                            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                rowColors.forEachIndexed { colIdx, col ->
                                    val idx = rowIdx * 6 + colIdx
                                    val sel = idx == accentIndex
                                    Box(
                                        modifier = Modifier.size(40.dp).clip(CircleShape).background(col)
                                            .border(if (sel) 2.5.dp else 1.dp, if (sel) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.onSurfaceVariant.copy(0.28f), CircleShape)
                                            .clickable { onAccentChange(idx) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (sel) Icon(Icons.Rounded.Check, null, tint = if (col == Color.White) Color.Black else Color.White, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }

                    ExpressiveSectionCard(tr(lang, "Стиль плеера", "Стиль плеєра", "Player Style")) {
                        PlayerStyle.entries.forEach { st -> OptionRowCard(st.label, tr(lang, st.descRu, st.descUk, st.descEn), st == playerStyle, accent) { onPlayerStyleChange(st) } }
                    }

                    ExpressiveSectionCard(tr(lang, "Стиль кнопок (6 вариантов)", "Стиль кнопок (6 варіантів)", "Button Style (6 options)")) {
                        ButtonStyle.entries.forEach { st ->
                            val sel = st == buttonStyle
                            Surface(onClick = { onButtonStyleChange(st) }, shape = RoundedCornerShape(22.dp), color = if (sel) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(0.5f), modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
                                Row(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                                    ButtonStyleMiniPreview(st, accent)
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(st.label, style = MaterialTheme.typography.titleSmall, color = if (sel) accent else MaterialTheme.colorScheme.onSurface)
                                        Text(tr(lang, st.descRu, st.descUk, st.descEn), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    if (sel) Icon(Icons.Rounded.Check, null, tint = accent, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }

                    ExpressiveSectionCard(tr(lang, "Стиль дорожки (6 вариантов)", "Стиль доріжки (6 варіантів)", "Seekbar Style (6 options)")) {
                        SeekbarStyle.entries.forEach { st ->
                            val sel = st == seekbarStyle
                            Surface(onClick = { onSeekbarStyleChange(st) }, shape = RoundedCornerShape(22.dp), color = if (sel) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(0.5f), modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
                                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(st.label, style = MaterialTheme.typography.titleSmall, color = if (sel) accent else MaterialTheme.colorScheme.onSurface)
                                            Text(tr(lang, st.descRu, st.descUk, st.descEn), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        if (sel) Icon(Icons.Rounded.Check, null, tint = accent, modifier = Modifier.size(18.dp))
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    SeekbarStyleMiniPreview(st, accent)
                                }
                            }
                        }
                    }
                }

                SettingsSubpage.ANIMATIONS -> {
                    ExpressiveSectionCard(tr(lang, "Физика и пресеты (6 вариантов)", "Фізика і пресети (6 варіантів)", "Motion Presets (6 options)")) {
                        AnimPreset.entries.forEach { p -> OptionRowCard(p.label, tr(lang, p.descRu, p.descUk, p.descEn), p == animPreset, accent) { onAnimPresetChange(p) } }
                        Spacer(Modifier.height(10.dp))
                        AnimationPreviewCard(animPreset, accent)
                    }
                    ExpressiveSectionCard(tr(lang, "Режимы блюра и зернистость", "Режими блюру та зернистість", "Blur Modes & Grain")) {
                        SegmentedChoiceRow(BlurMode.entries.map { it to tr(lang, it.ru, it.uk, it.en) }, blurMode, accent, onBlurModeChange)
                        Spacer(Modifier.height(12.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(tr(lang, "Сила блюра и жидкости", "Сила блюру та рідини", "Blur & liquid strength"), style = MaterialTheme.typography.titleSmall)
                            Text("${blurIntensity.roundToInt()} dp", style = MaterialTheme.typography.labelLarge, color = accent)
                        }
                        M3ExpressiveSlider(blurIntensity, 4f..36f, accent, onBlurChange)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(tr(lang, "Матовость и зернистость", "Матовість і зернистість", "Matte frosted grain"), style = MaterialTheme.typography.titleSmall)
                            Text("${(grainIntensity * 100).roundToInt()}%", style = MaterialTheme.typography.labelLarge, color = accent)
                        }
                        M3ExpressiveSlider(grainIntensity, 0f..1f, accent, onGrainChange)
                        Spacer(Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(tr(lang, "Градиент в такт музыке", "Градієнт в такт музиці", "Beat-reactive gradient"), style = MaterialTheme.typography.titleSmall)
                                Text(tr(lang, "Реагирует на бас, середину и верха", "Реагує на бас, середину та верхи", "Reacts to bass, mids & highs"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Switch(checked = beatGradientEnabled, onCheckedChange = onBeatGradientChange, colors = SwitchDefaults.colors(checkedTrackColor = accent))
                        }
                    }
                }
            }
            Spacer(Modifier.height(148.dp))
        }
    }
}

@Composable
private fun EngineSliderRow(title: String, desc: String, valueText: String, value: Float, range: ClosedFloatingPointRange<Float>, accent: Color, onChange: (Float) -> Unit) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(title, style = MaterialTheme.typography.labelLarge)
            Text(valueText, style = MaterialTheme.typography.labelMedium, color = accent)
        }
        Text(desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        M3ExpressiveSlider(value, range, accent, onChange)
    }
}

@Composable
private fun EngineSwitchRow(title: String, desc: String, checked: Boolean, accent: Color, onChange: (Boolean) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onChange, colors = SwitchDefaults.colors(checkedTrackColor = accent))
    }
}

@Composable
private fun SmoothSpectrumBarCanvas(fftBars: FloatArray, accent: Color) {
    val smoothed = remember { FloatArray(12) { 0.08f } }
    var frameTick by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        while (isActive) {
            withFrameNanos {
                val src = fftBars
                for (i in 0 until 12) {
                    val target = if (src.isNotEmpty()) src[(i * src.size) / 12].coerceIn(0.06f, 1f) else 0.06f
                    // Fast attack, silky smooth release
                    val factor = if (target > smoothed[i]) 0.34f else 0.14f
                    smoothed[i] = smoothed[i] + (target - smoothed[i]) * factor
                }
                frameTick++
            }
        }
    }
    Canvas(modifier = Modifier.fillMaxWidth().height(76.dp)) {
        val _t = frameTick // read tick to redraw only this Canvas at display refresh rate
        val count = 12; val gap = 10f; val bw = ((size.width - gap * (count - 1)) / count).coerceAtLeast(6f)
        for (i in 0 until count) {
            val v = smoothed[i].coerceIn(0.06f, 1f)
            val bh = size.height * v
            drawRoundRect(accent.copy((0.35f + v * 0.65f).coerceIn(0f, 1f)), Offset(i * (bw + gap), size.height - bh), Size(bw, bh), CornerRadius(bw / 2f, bw / 2f))
        }
    }
}

@Composable
private fun AcousticPulseAnimation(accent: Color, active: Boolean) {
    val phase by rememberInfiniteTransition(label = "ac_pulse").animateFloat(0f, (2 * PI).toFloat(), infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart), label = "ac_ph")
    val inactiveColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(0.28f)
    Canvas(modifier = Modifier.fillMaxWidth().height(72.dp)) {
        val midY = size.height / 2f; val bars = 18; val gap = 10f; val bw = ((size.width - gap * (bars - 1)) / bars).coerceAtLeast(6f)
        for (i in 0 until bars) {
            val t = i / (bars - 1f); val env = sin(t * PI).toFloat()
            val amp = if (active) (0.35f + 0.65f * sin(phase * 2f + i * 0.55f)) * env else 0.25f * env + 0.1f
            val h = (size.height * 0.78f * amp).coerceAtLeast(10f)
            val alpha = (0.35f + 0.65f * amp).coerceIn(0f, 1f)
            drawRoundRect(if (active) accent.copy(alpha = alpha) else inactiveColor, Offset(i * (bw + gap), midY - h / 2f), Size(bw, h), CornerRadius(bw / 2f, bw / 2f))
        }
    }
}

@Composable
private fun ButtonStyleMiniPreview(style: ButtonStyle, accent: Color) {
    val shape: Shape = when (style) {
        ButtonStyle.SOFT -> RoundedCornerShape(12.dp)
        ButtonStyle.SQUIRCLE -> RoundedCornerShape(9.dp)
        else -> CircleShape
    }
    val bg = if (style == ButtonStyle.OUTLINED || style == ButtonStyle.MINIMAL) Color.Transparent else accent
    val fg = if (style == ButtonStyle.OUTLINED || style == ButtonStyle.MINIMAL) accent else MaterialTheme.colorScheme.onPrimary
    val borderMod = if (style == ButtonStyle.OUTLINED) Modifier.border(2.dp, accent, shape) else Modifier
    Box(modifier = Modifier.size(38.dp).clip(shape).then(borderMod).background(bg), contentAlignment = Alignment.Center) {
        Icon(Icons.Rounded.PlayArrow, null, tint = fg, modifier = Modifier.size(20.dp))
    }
}

@Composable
private fun SeekbarStyleMiniPreview(style: SeekbarStyle, accent: Color) {
    Canvas(modifier = Modifier.fillMaxWidth().height(18.dp)) {
        val midY = size.height / 2f; val inactive = accent.copy(0.24f); val p = 0.58f
        when (style) {
            SeekbarStyle.WAVEFORM -> {
                val n = 26; val step = size.width / n
                for (i in 0 until n) {
                    val h = (0.35f + 0.6f * kotlin.math.abs(sin(i * 0.65f))) * size.height
                    drawRoundRect(if (i / n.toFloat() <= p) accent else inactive, Offset(i * step + 1f, midY - h / 2f), Size(step * 0.55f, h), CornerRadius(3f, 3f))
                }
            }
            SeekbarStyle.WAVY -> {
                val path = Path()
                for (i in 0..40) { val x = size.width * p * (i / 40f); val y = midY + sin(x * 0.14f) * 5f; if (i == 0) path.moveTo(x, y) else path.lineTo(x, y) }
                drawPath(path, accent, style = Stroke(4.5f, cap = StrokeCap.Round))
                drawLine(inactive, Offset(size.width * p + 4f, midY), Offset(size.width, midY), 4.5f, StrokeCap.Round)
            }
            SeekbarStyle.PILL -> {
                drawRoundRect(inactive, Offset(0f, midY - 5f), Size(size.width, 10f), CornerRadius(5f, 5f))
                drawRoundRect(accent, Offset(0f, midY - 5f), Size(size.width * p, 10f), CornerRadius(5f, 5f))
            }
            SeekbarStyle.THIN -> {
                drawLine(inactive, Offset(0f, midY), Offset(size.width, midY), 3.5f, StrokeCap.Round)
                drawLine(accent, Offset(0f, midY), Offset(size.width * p, midY), 3.5f, StrokeCap.Round)
                drawCircle(accent, 6f, Offset(size.width * p, midY))
            }
            SeekbarStyle.BLOCKS -> {
                val n = 18; val gap = 4f; val sw = (size.width - gap * (n - 1)) / n
                for (i in 0 until n) drawRoundRect(if (i / n.toFloat() <= p) accent else inactive, Offset(i * (sw + gap), midY - 5f), Size(sw, 10f), CornerRadius(3f, 3f))
            }
            SeekbarStyle.DOTTED -> {
                val n = 18; val step = size.width / (n - 1)
                for (i in 0 until n) drawCircle(if (i / (n - 1f) <= p) accent else inactive, 4f, Offset(i * step, midY))
            }
        }
    }
}

@Composable
private fun SettingsHubCard(icon: ImageVector, title: String, subtitle: String, badge: String? = null, onClick: () -> Unit) {
    Surface(onClick = onClick, shape = RoundedCornerShape(26.dp), color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(48.dp).clip(RoundedCornerShape(16.dp)).background(MaterialTheme.colorScheme.primaryContainer), contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) { Text(title, style = MaterialTheme.typography.titleMedium); Spacer(Modifier.height(2.dp)); Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            if (badge != null) Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primary) { Text(badge, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)) }
        }
    }
}

@Composable
private fun ExpressiveSectionCard(title: String, content: @Composable () -> Unit) {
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
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 9.dp)) {
                        Text(label, style = MaterialTheme.typography.labelMedium, color = if (isSel) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}

@Composable
private fun M3ExpressiveSlider(value: Float, valueRange: ClosedFloatingPointRange<Float>, accent: Color, onValueChange: (Float) -> Unit) {
    val norm = ((value - valueRange.start) / (valueRange.endInclusive - valueRange.start)).coerceIn(0f, 1f)
    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth().height(34.dp)) {
        Canvas(modifier = Modifier.fillMaxWidth().height(12.dp)) {
            drawRoundRect(accent.copy(0.22f), size = size, cornerRadius = CornerRadius(size.height / 2f, size.height / 2f))
            drawRoundRect(accent, size = Size(size.width * norm, size.height), cornerRadius = CornerRadius(size.height / 2f, size.height / 2f))
        }
        Slider(value = value, onValueChange = onValueChange, valueRange = valueRange, colors = SliderDefaults.colors(thumbColor = accent, activeTrackColor = Color.Transparent, inactiveTrackColor = Color.Transparent), modifier = Modifier.fillMaxWidth())
    }
}

@Composable
private fun AnimationPreviewCard(preset: AnimPreset, accent: Color) {
    val t by rememberInfiniteTransition(label = "preview").animateFloat(0f, 1f, infiniteRepeatable(tween(preset.durationMs * 3 + 350, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "preview_t")
    Surface(shape = RoundedCornerShape(22.dp), color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth().height(64.dp)) {
        Box(contentAlignment = Alignment.CenterStart, modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val x = (size.width - 36f) * t + 18f; val y = size.height / 2f
                drawLine(accent.copy(0.22f), Offset(18f, y), Offset(size.width - 18f, y), 10f, StrokeCap.Round)
                drawCircle(accent, 16f, Offset(x, y))
            }
        }
    }
}
