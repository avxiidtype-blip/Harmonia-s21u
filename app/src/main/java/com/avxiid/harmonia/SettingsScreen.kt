package com.avxiid.harmonia

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Speaker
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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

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
    animPreset: AnimPreset,
    outputProfile: OutputProfile,
    hapticLevel: Int,
    blurIntensity: Float,
    beatGradientEnabled: Boolean,
    warmBassEnabled: Boolean,
    dspActive: Boolean,
    realSessionId: Int,
    hasMicPerm: Boolean,
    topBalance: Float,
    bottomBalance: Float,
    eqBands: List<EqBand>,
    fftBars: FloatArray,
    onThemeChange: (AppThemeMode) -> Unit,
    onAccentChange: (Int) -> Unit,
    onPlayerStyleChange: (PlayerStyle) -> Unit,
    onButtonStyleChange: (ButtonStyle) -> Unit,
    onSeekbarStyleChange: (SeekbarStyle) -> Unit,
    onAnimPresetChange: (AnimPreset) -> Unit,
    onOutputChange: (OutputProfile) -> Unit,
    onHapticChange: (Int) -> Unit,
    onBlurChange: (Float) -> Unit,
    onBeatGradientChange: (Boolean) -> Unit,
    onWarmBassToggle: () -> Unit,
    onBalanceChange: (Float, Float) -> Unit,
    onEqBandChange: (Int, Float) -> Unit,
    onEqPreset: (List<EqBand>) -> Unit,
    onRequestMic: () -> Unit
) {
    val accent = accentSwatches[accentIndex]

    AnimatedContent(
        targetState = subpage,
        transitionSpec = {
            val entering = targetState != SettingsSubpage.NONE
            val dir = if (entering) 1 else -1
            (slideInHorizontally(tween(animPreset.durationMs.coerceIn(180, 320), easing = FastOutSlowInEasing)) { (it / 5) * dir } +
                fadeIn(tween(220))) togetherWith
                (slideOutHorizontally(tween(200)) { -(it / 8) * dir } + fadeOut(tween(150)))
        },
        label = "settings_subpage"
    ) { page ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (page != SettingsSubpage.NONE) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable { onNavigate(SettingsSubpage.NONE) }
                        .padding(vertical = 6.dp, horizontal = 4.dp)
                ) {
                    Icon(Icons.Rounded.ArrowBack, null, tint = MaterialTheme.colorScheme.onBackground)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = tr(lang, "Назад к опциям", "Назад до опцій", "Back to Options"),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }

            when (page) {
                SettingsSubpage.NONE -> {
                    Text(
                        text = tr(lang, "Опции", "Опції", "Options"),
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    SettingsHubCard(
                        icon = Icons.Rounded.Equalizer,
                        title = tr(lang, "Звук и эквалайзер", "Звук і еквалайзер", "Sound & Equalizer"),
                        subtitle = if (dspActive && warmBassEnabled) {
                            tr(lang, "DSP активно • Warm Bass включён", "DSP активно • Warm Bass увімкнено", "DSP active • Warm Bass on")
                        } else {
                            tr(lang, "Живой FFT-спектр, пресеты и баланс", "Живий FFT-спектр, пресети та баланс", "Live FFT spectrum, presets & balance")
                        },
                        badge = if (dspActive) "ON" else null,
                        onClick = { onNavigate(SettingsSubpage.AUDIO_EQ) }
                    )
                    SettingsHubCard(
                        icon = Icons.Rounded.Speaker,
                        title = tr(lang, "Устройство и вывод", "Пристрій і вивід", "Device & Output"),
                        subtitle = tr(lang, "Galaxy S21 Ultra • виброотклик и движки BETA", "Galaxy S21 Ultra • вібровідгук і рушії BETA", "Galaxy S21 Ultra • haptics & BETA engines"),
                        badge = if (warmBassEnabled) "WARM" else null,
                        onClick = { onNavigate(SettingsSubpage.DEVICE_OUTPUT) }
                    )
                    SettingsHubCard(
                        icon = Icons.Rounded.Palette,
                        title = tr(lang, "Внешний вид", "Зовнішній вигляд", "Appearance"),
                        subtitle = tr(lang, "Тема, акценты, стиль плеера, кнопок и дорожки", "Тема, акценти, стиль плеєра, кнопок і доріжки", "Theme, accents, player, buttons & seekbar"),
                        onClick = { onNavigate(SettingsSubpage.APPEARANCE) }
                    )
                    SettingsHubCard(
                        icon = Icons.Rounded.AutoAwesome,
                        title = tr(lang, "Анимации и физика", "Анімації і фізика", "Animations & Physics"),
                        subtitle = tr(lang, "Волна Избранного, импульс паузы и блюр", "Хвиля Обраного, імпульс паузи та блюр", "Favorite wave, pause impulse & blur"),
                        onClick = { onNavigate(SettingsSubpage.ANIMATIONS) }
                    )
                }

                SettingsSubpage.AUDIO_EQ -> {
                    ExpressiveSectionCard(tr(lang, "Живой спектр (FFT)", "Живий спектр (FFT)", "Live Spectrum (FFT)")) {
                        if (!hasMicPerm) {
                            Text(
                                tr(
                                    lang,
                                    "Для живых частот и градиента в такт Android требует разрешение RECORD_AUDIO (запись звука не ведётся).",
                                    "Для живих частот і градієнта в такт Android потребує дозвіл RECORD_AUDIO (запис звуку не ведеться).",
                                    "Android requires RECORD_AUDIO permission for live frequencies & beat gradient (no audio is recorded)."
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(10.dp))
                            Button(
                                onClick = onRequestMic,
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(containerColor = accent)
                            ) {
                                Icon(Icons.Rounded.Mic, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(tr(lang, "Разрешить спектр", "Дозволити спектр", "Enable spectrum"))
                            }
                        } else {
                            Canvas(modifier = Modifier.fillMaxWidth().height(92.dp)) {
                                val count = fftBars.size.coerceAtLeast(1)
                                val gap = 6f
                                val bw = ((size.width - gap * (count - 1)) / count).coerceAtLeast(4f)
                                for (i in 0 until count) {
                                    val v = fftBars[i].coerceIn(0.06f, 1f)
                                    val h = size.height * v
                                    drawRoundRect(
                                        color = accent.copy(alpha = 0.35f + v * 0.65f),
                                        topLeft = Offset(i * (bw + gap), size.height - h),
                                        size = Size(bw, h),
                                        cornerRadius = CornerRadius(bw / 2f, bw / 2f)
                                    )
                                }
                            }
                        }
                    }

                    ExpressiveSectionCard(tr(lang, "Пресеты эквалайзера", "Пресети еквалайзера", "EQ Presets")) {
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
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

                    ExpressiveSectionCard(tr(lang, "Баланс стереодинамиков", "Баланс стереодинаміків", "Stereo Speaker Balance")) {
                        Text("${tr(lang, "Верхний", "Верхній", "Top")}: ${(topBalance * 100).roundToInt()}%", style = MaterialTheme.typography.labelLarge)
                        M3ExpressiveSlider(topBalance, 0.5f..1.35f, accent) { onBalanceChange(it, bottomBalance) }
                        Spacer(Modifier.height(6.dp))
                        Text("${tr(lang, "Нижний", "Нижній", "Bottom")}: ${(bottomBalance * 100).roundToInt()}%", style = MaterialTheme.typography.labelLarge)
                        M3ExpressiveSlider(bottomBalance, 0.5f..1.35f, accent) { onBalanceChange(topBalance, it) }
                    }
                }

                SettingsSubpage.DEVICE_OUTPUT -> {
                    ExpressiveSectionCard(tr(lang, "Galaxy S21 Ultra • Без root", "Galaxy S21 Ultra • Без root", "Galaxy S21 Ultra • No Root")) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            S21UltraPairSilhouette(accent = accent, showStereoArcs = warmBassEnabled)
                            Surface(
                                shape = CircleShape,
                                color = if (warmBassEnabled && dspActive) Color(0xFF10B981).copy(alpha = 0.2f)
                                else MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Text(
                                    text = if (warmBassEnabled && dspActive) tr(lang, "● Активно", "● Активно", "● Active")
                                    else if (warmBassEnabled) tr(lang, "● Ожидает трек", "● Очікує трек", "● Waiting track")
                                    else tr(lang, "○ Выкл", "○ Вимк", "○ Off"),
                                    color = if (warmBassEnabled && dspActive) Color(0xFF10B981) else MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = MaterialTheme.typography.labelLarge,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                )
                            }
                            Text(
                                "Session #$realSessionId • ${tr(lang, "Бас 135 Hz • Лимитер ВКЛ", "Бас 135 Hz • Лімітер УВІМК", "Bass 135 Hz • Limiter ON")}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.height(14.dp))
                        Button(
                            onClick = onWarmBassToggle,
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(containerColor = if (warmBassEnabled) Color(0xFF10B981) else accent),
                            modifier = Modifier.fillMaxWidth().height(52.dp)
                        ) {
                            Icon(if (warmBassEnabled) Icons.Rounded.Check else Icons.Rounded.GraphicEq, null)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                if (warmBassEnabled) tr(lang, "S21 Ultra Warm Bass — Активно", "S21 Ultra Warm Bass — Активно", "S21 Ultra Warm Bass — Active")
                                else tr(lang, "Включить S21 Ultra Warm Bass", "Увімкнути S21 Ultra Warm Bass", "Enable S21 Ultra Warm Bass"),
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }

                    ExpressiveSectionCard(tr(lang, "Виброотклик", "Вібровідгук", "Haptics")) {
                        SegmentedChoiceRow(
                            items = listOf(
                                0 to tr(lang, "Выкл", "Вимк", "Off"),
                                1 to tr(lang, "Мягко", "М’яко", "Soft"),
                                2 to tr(lang, "Средне", "Середньо", "Med"),
                                3 to tr(lang, "Чётко", "Чітко", "Crisp")
                            ),
                            selected = hapticLevel,
                            accent = accent,
                            onSelect = onHapticChange
                        )
                    }

                    ExpressiveSectionCard(tr(lang, "Аудиовыход и движки", "Аудіовивід і рушії", "Audio Output & Engines")) {
                        OutputProfile.entries.forEach { p ->
                            val sel = p == outputProfile
                            Surface(
                                onClick = { onOutputChange(p) },
                                shape = RoundedCornerShape(22.dp),
                                color = if (sel) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.background,
                                modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        if (p == OutputProfile.S21U_SPEAKERS) Icons.Rounded.Speaker else Icons.Rounded.Headphones,
                                        null,
                                        tint = if (sel) accent else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(p.label, style = MaterialTheme.typography.titleSmall)
                                        Text(p.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    if (p.isBeta) {
                                        Surface(shape = CircleShape, color = accent.copy(alpha = 0.2f)) {
                                            Text("BETA", style = MaterialTheme.typography.labelSmall, color = accent, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                SettingsSubpage.APPEARANCE -> {
                    ExpressiveSectionCard(tr(lang, "Тема и акценты", "Тема та акценти", "Theme & Accents")) {
                        SegmentedChoiceRow(
                            items = AppThemeMode.entries.map { it to tr(lang, it.labelRu, it.labelUk, it.labelEn) },
                            selected = themeMode,
                            accent = accent,
                            onSelect = onThemeChange
                        )
                        Spacer(Modifier.height(14.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            accentSwatches.forEachIndexed { i, col ->
                                val sel = i == accentIndex
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(col)
                                        .clickable { onAccentChange(i) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (sel) Icon(Icons.Rounded.Check, null, tint = Color.White, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }

                    ExpressiveSectionCard(tr(lang, "Стиль плеера", "Стиль плеєра", "Player Style")) {
                        PlayerStyle.entries.forEach { st ->
                            OptionRowCard(st.label, tr(lang, st.descRu, st.descUk, st.descEn), st == playerStyle, accent) { onPlayerStyleChange(st) }
                        }
                    }

                    ExpressiveSectionCard(tr(lang, "Стиль кнопок", "Стиль кнопок", "Button Style")) {
                        ButtonStyle.entries.forEach { st ->
                            OptionRowCard(st.label, tr(lang, st.descRu, st.descUk, st.descEn), st == buttonStyle, accent) { onButtonStyleChange(st) }
                        }
                    }

                    ExpressiveSectionCard(tr(lang, "Стиль дорожки перемотки", "Стиль доріжки перемотування", "Seekbar Style")) {
                        SeekbarStyle.entries.forEach { st ->
                            OptionRowCard(st.label, tr(lang, st.descRu, st.descUk, st.descEn), st == seekbarStyle, accent) { onSeekbarStyleChange(st) }
                        }
                    }
                }

                SettingsSubpage.ANIMATIONS -> {
                    ExpressiveSectionCard(tr(lang, "Физика и пресеты движения", "Фізика і пресети руху", "Physics & Motion Presets")) {
                        AnimPreset.entries.forEach { p ->
                            OptionRowCard(p.label, tr(lang, p.descRu, p.descUk, p.descEn), p == animPreset, accent) { onAnimPresetChange(p) }
                        }
                        Spacer(Modifier.height(10.dp))
                        AnimationPreviewCard(preset = animPreset, accent = accent)
                    }

                    ExpressiveSectionCard(tr(lang, "Эффекты и блюр", "Ефекти та блюр", "Effects & Blur")) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(tr(lang, "Сила блюра и жидкости", "Сила блюру та рідини", "Blur & liquid strength"), style = MaterialTheme.typography.titleSmall)
                            Text("${blurIntensity.roundToInt()} dp", style = MaterialTheme.typography.labelLarge, color = accent)
                        }
                        M3ExpressiveSlider(blurIntensity, 4f..32f, accent, onBlurChange)
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(tr(lang, "Градиент в такт музыке", "Градієнт в такт музиці", "Beat-reactive gradient"), style = MaterialTheme.typography.titleSmall)
                                Text(tr(lang, "Реагирует на бас, середину и верха (FFT)", "Реагує на бас, середину та верхи (FFT)", "Reacts to bass, mids & highs (FFT)"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Switch(
                                checked = beatGradientEnabled,
                                onCheckedChange = onBeatGradientChange,
                                colors = SwitchDefaults.colors(checkedTrackColor = accent)
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun SettingsHubCard(icon: ImageVector, title: String, subtitle: String, badge: String? = null, onClick: () -> Unit) {
    Surface(onClick = onClick, shape = RoundedCornerShape(26.dp), color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(48.dp).clip(RoundedCornerShape(16.dp)).background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(2.dp))
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (badge != null) {
                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primary) {
                    Text(badge, style = MaterialTheme.typography.labelSmall, color = Color.White, modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp))
                }
            }
        }
    }
}

@Composable
private fun ExpressiveSectionCard(title: String, content: @Composable () -> Unit) {
    Surface(shape = RoundedCornerShape(28.dp), color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            Spacer(Modifier.height(10.dp))
            content()
        }
    }
}

@Composable
private fun OptionRowCard(title: String, desc: String, selected: Boolean, accent: Color, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)
    ) {
        Row(modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = if (selected) accent else MaterialTheme.colorScheme.onSurface)
                Text(desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (selected) {
                Box(modifier = Modifier.size(26.dp).clip(CircleShape).background(accent), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.Check, null, tint = Color.White, modifier = Modifier.size(16.dp))
                }
            }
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
                        Text(label, style = MaterialTheme.typography.labelMedium, color = if (isSel) Color.White else MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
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
            drawRoundRect(color = accent.copy(alpha = 0.22f), size = size, cornerRadius = CornerRadius(size.height / 2f, size.height / 2f))
            drawRoundRect(color = accent, size = Size(size.width * norm, size.height), cornerRadius = CornerRadius(size.height / 2f, size.height / 2f))
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            colors = SliderDefaults.colors(thumbColor = accent, activeTrackColor = Color.Transparent, inactiveTrackColor = Color.Transparent),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun AnimationPreviewCard(preset: AnimPreset, accent: Color) {
    val t by rememberInfiniteTransition(label = "preview").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(preset.durationMs * 3 + 350, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "preview_t"
    )
    Surface(shape = RoundedCornerShape(22.dp), color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth().height(64.dp)) {
        Box(contentAlignment = Alignment.CenterStart, modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val x = (size.width - 36f) * t + 18f
                val y = size.height / 2f
                drawLine(accent.copy(alpha = 0.22f), Offset(18f, y), Offset(size.width - 18f, y), strokeWidth = 10f, cap = StrokeCap.Round)
                drawCircle(accent, radius = 16f, center = Offset(x, y))
            }
        }
    }
}
