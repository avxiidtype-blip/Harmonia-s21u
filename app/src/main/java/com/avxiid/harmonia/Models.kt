package com.avxiid.harmonia

import androidx.compose.ui.graphics.Color

import android.net.Uri
import android.os.Build

enum class AppLang(val code: String, val label: String, val flag: String) {
    UK("uk", "Українська", "🇺🇦"),
    RU("ru", "Русский", "⬜🟦⬜"),
    EN("en", "English", "🇬🇧")
}

enum class AppThemeMode(val id: String, val labelRu: String, val labelUk: String, val labelEn: String) {
    AUTO("auto", "Системная", "Системна", "System"),
    OLED("oled", "OLED Чёрный", "OLED Чорний", "OLED Black"),
    TONAL("tonal", "Тональная", "Тональна", "Tonal"),
    LIGHT("light", "Светлая", "Світла", "Light"),
    SEPIA("sepia", "Сепия", "Сепія", "Sepia"),
    TINTED("tinted", "Тональный акцент", "Тональний акцент", "Tinted Accent")
}

enum class BlurMode(val id: String, val ru: String, val uk: String, val en: String, val mult: Float) {
    SOFT("soft", "Мягкое стекло", "М’яке скло", "Soft Frosted", 0.85f),
    LIQUID("liquid", "Глубокое", "Глибоке", "Liquid Depth", 1.45f),
    CRISP("crisp", "Чёткое", "Чітке", "Crisp Glass", 0.40f)
}

enum class PlayerStyle(val id: String, val label: String, val descRu: String, val descUk: String, val descEn: String) {
    CLASSIC("classic", "Classic", "Квадратная обложка и воздух", "Квадратна обкладинка та простір", "Classic card layout"),
    FULL_BLEED("full", "Full-Bleed", "Широкая обложка на всю ширину", "Широка обкладинка на всю ширину", "Wide immersive art"),
    VINYL("vinyl", "Vinyl", "Вращающийся диск с обложкой", "Диск, що обертається", "Spinning vinyl disc"),
    COMPACT("compact", "Compact", "Больше места под управление", "Більше місця для керування", "Compact art, big controls")
}

enum class ButtonStyle(val id: String, val label: String, val descRu: String, val descUk: String, val descEn: String) {
    EXPRESSIVE("expressive", "Expressive", "Соединённая капсула M3", "З’єднана капсула M3", "Connected M3 pill"),
    PILL("pill", "Pill", "Круглые контрастные кнопки", "Круглі контрастні кнопки", "Bold circular buttons"),
    SOFT("soft", "Soft", "Мягкие скруглённые кнопки", "М’які заокруглені кнопки", "Gentle rounded controls"),
    SQUIRCLE("squircle", "Squircle", "Современные квадраты One UI", "Сучасні квадрати One UI", "Modern One UI squircles"),
    OUTLINED("outlined", "Outlined", "Тонкий контур без заливки", "Тонкий контур без заливки", "Clean outlined ring"),
    MINIMAL("minimal", "Minimal", "Воздушный плоский стиль", "Повітряний плоский стиль", "Flat airy controls")
}

enum class SeekbarStyle(val id: String, val label: String, val descRu: String, val descUk: String, val descEn: String) {
    WAVEFORM("waveform", "Waveform", "Реальная карта громкости", "Реальна карта гучності", "Real RMS waveform"),
    WAVY("wavy", "Wavy M3", "Живая волна Material 3", "Жива хвиля Material 3", "Animated M3 wave"),
    PILL("pill", "Pill", "Толстая капсульная полоса", "Товста капсульна смуга", "Chunky pill slider"),
    THIN("thin", "Minimal", "Тонкая чистая линия", "Тонка чиста лінія", "Clean minimal line"),
    BLOCKS("blocks", "Blocks", "Плотные сегменты эквалайзера", "Щільні сегменти еквалайзера", "EQ segment blocks"),
    DOTTED("dotted", "Dotted", "Аккуратная пунктирная дорожка", "Акуратна пунктирна доріжка", "Clean dotted track")
}

enum class AnimPreset(
    val id: String,
    val label: String,
    val descRu: String,
    val descUk: String,
    val descEn: String,
    val durationMs: Int,
    val dampingRatio: Float,
    val stiffness: Float
) {
    SPRING("spring", "Spring", "Упругая живая физика", "Пружна жива фізика", "Bouncy expressive physics", 340, 0.72f, 360f),
    SMOOTH("smooth", "Smooth", "Мягко и без отскока", "М’яко та без відскоку", "Fluid silky transitions", 380, 0.94f, 260f),
    CRISP("crisp", "Crisp", "Быстро и собрано", "Швидко та зібрано", "Snappy tight response", 190, 0.88f, 620f),
    BOUNCE("bounce", "Expressive+", "Выразительный мягкий отскок", "Виразний м’який відскік", "Playful elastic motion", 360, 0.56f, 300f),
    GLIDE("glide", "Glide", "Плавное скольжение без спешки", "Плавне ковзання без поспіху", "Slow calm glide", 500, 0.98f, 190f),
    REDUCED("reduced", "Reduced", "Минимум движения", "Мінімум руху", "Minimal motion", 110, 1.0f, 920f)
}

enum class VisualizerMode(val id: String, val ru: String, val uk: String, val en: String) {
    SPECTRUM("spectrum", "Спектр", "Спектр", "Spectrum"),
    WAVE("wave", "Волна", "Хвиля", "Wave"),
    AURA("aura", "Аура", "Аура", "Aura"),
    OFF("off", "Выкл", "Вимк", "Off")
}

enum class OutputProfile(
    val id: String,
    val label: String,
    val subtitle: String,
    val isBeta: Boolean = false
) {
    S21U_SPEAKERS("s21u", "Galaxy S21 Ultra", "Stereo Speakers", false),
    REDMI_BUDS("redmi", "Redmi Buds 5 Pro", "LDAC Profile", false),
    EDIFIER("edifier", "Edifier W820NB Plus", "LDAC Profile", false),
    AAUDIO("aaudio", "AAudio Direct", "Low-latency path", true),
    OPENSL("opensl", "OpenSL ES", "Legacy audio path", true),
    USB_DIRECT("usb", "USB Direct DAC", "Bit-perfect target", true)
}

enum class TrackSort(val id: String, val ru: String, val uk: String, val en: String) {
    RECENT("recent", "Недавно добавлены", "Нещодавно додані", "Recently added"),
    AZ("az", "А–Я", "А–Я", "A–Z"),
    ZA("za", "Я–А", "Я–А", "Z–A"),
    ARTIST("artist", "Артист", "Виконавець", "Artist"),
    LONGEST("longest", "Дольше", "Довше", "Longest"),
    SHORTEST("shortest", "Короче", "Коротше", "Shortest")
}

enum class MainTab { TRACKS, SETTINGS, INFO }

enum class SettingsSubpage {
    NONE,
    SKINS,
    AUDIO_EQ,
    DEVICE_OUTPUT,
    APPEARANCE,
    ANIMATIONS,
    WIDGET,
    LIBRARY,
    CUSTOMIZE,
    LAB,
    PRO_DSP
}

enum class HarmoniaEnginePreset(val id: String, val labelRu: String, val labelUk: String, val labelEn: String) {
    FLAGSHIP("flagship", "Flagship", "Flagship", "Flagship"),
    BASS_WARM("bass", "Bass Warm", "Bass Warm", "Bass Warm"),
    STUDIO_WIDE("studio", "Studio Wide", "Studio Wide", "Studio Wide"),
    NIGHT("night", "Ночь", "Ніч", "Night")
}

data class HarmoniaEngineState(
    val enabled: Boolean = false,
    val preset: HarmoniaEnginePreset = HarmoniaEnginePreset.FLAGSHIP,
    val preampDb: Float = -1.5f,
    val subBassDb: Float = 4.0f,
    val warmth: Float = 0.28f,
    val stereoWidth: Float = 0.42f,
    val crossfeed: Float = 0.18f,
    val reverbMix: Float = 0.14f,
    val reverbPreset: HarmoniaReverbPreset = HarmoniaReverbPreset.STUDIO,
    val loudnessEnabled: Boolean = true,
    val monoEnabled: Boolean = false,
    val swapChannels: Boolean = false,
    val speed: Float = 1.0f,
    val pitch: Float = 1.0f,
    val sleepTimerMin: Int = 0,
    val reverbHpfHz: Float = 180f,
    val fadeInMs: Float = 120f
)

fun applyEnginePreset(current: HarmoniaEngineState, preset: HarmoniaEnginePreset): HarmoniaEngineState = when (preset) {
    HarmoniaEnginePreset.FLAGSHIP -> current.copy(enabled = true, preset = preset, preampDb = -1.5f, subBassDb = 4.0f, warmth = 0.28f, stereoWidth = 0.42f, crossfeed = 0.18f, reverbMix = 0.14f, reverbPreset = HarmoniaReverbPreset.STUDIO, loudnessEnabled = true)
    HarmoniaEnginePreset.BASS_WARM -> current.copy(enabled = true, preset = preset, preampDb = -2.5f, subBassDb = 6.5f, warmth = 0.48f, stereoWidth = 0.22f, crossfeed = 0.10f, reverbMix = 0.08f, reverbPreset = HarmoniaReverbPreset.ROOM, loudnessEnabled = true)
    HarmoniaEnginePreset.STUDIO_WIDE -> current.copy(enabled = true, preset = preset, preampDb = -1.0f, subBassDb = 1.8f, warmth = 0.12f, stereoWidth = 0.72f, crossfeed = 0.28f, reverbMix = 0.26f, reverbPreset = HarmoniaReverbPreset.HALL, loudnessEnabled = false)
    HarmoniaEnginePreset.NIGHT -> current.copy(enabled = true, preset = preset, preampDb = -3.0f, subBassDb = 3.0f, warmth = 0.35f, stereoWidth = 0.18f, crossfeed = 0.36f, reverbMix = 0.10f, reverbPreset = HarmoniaReverbPreset.ROOM, loudnessEnabled = true)
}

data class AudioTrack(
    val id: Long,
    val rawTitle: String,
    val title: String,
    val artist: String,
    val album: String,
    val durationMs: Long,
    val dateAddedSec: Long,
    val uri: Uri,
    val path: String,
    val extension: String,
    val qualityLabel: String,
    val initials: String,
    val gradientColors: Pair<Long, Long>
)

data class EqBand(
    val freqHz: Float,
    val label: String,
    val gainDb: Float,
    val q: Float = 1.2f
)

data class DspConfig(
    val warmBassEnabled: Boolean = false,
    val preampDb: Float = -2.0f,
    val topGain: Float = 1.0f,
    val bottomGain: Float = 1.0f,
    val limiterEnabled: Boolean = true,
    val eqBands: List<EqBand> = defaultS21UltraBands(),
    val stereoBalanceEnabled: Boolean = false
)

fun defaultS21UltraBands(): List<EqBand> = listOf(
    EqBand(85f, "85", -2.0f, 1.3f),
    EqBand(135f, "135", 4.5f, 1.15f),
    EqBand(280f, "280", 2.0f, 1.2f),
    EqBand(600f, "600", 0.0f, 1.1f),
    EqBand(2100f, "2.1k", -2.0f, 1.6f),
    EqBand(4800f, "4.8k", -1.0f, 1.4f),
    EqBand(10500f, "10.5k", 2.0f, 0.9f)
)

fun redmiBudsBands(): List<EqBand> = listOf(
    EqBand(55f, "55", -1.5f, 1.2f),
    EqBand(140f, "140", 1.5f, 1.15f),
    EqBand(420f, "420", -0.5f, 1.1f),
    EqBand(1800f, "1.8k", 1.5f, 1.3f),
    EqBand(4800f, "4.8k", -2.0f, 1.4f),
    EqBand(13000f, "13k", 2.5f, 0.9f)
)

fun edifierBands(): List<EqBand> = listOf(
    EqBand(45f, "45", 1.5f, 1.1f),
    EqBand(165f, "165", -2.0f, 1.3f),
    EqBand(550f, "550", 0.5f, 1.1f),
    EqBand(2100f, "2.1k", 2.5f, 1.2f),
    EqBand(5600f, "5.6k", 1.0f, 1.3f),
    EqBand(11500f, "11.5k", 3.0f, 0.9f)
)

fun flatBands(): List<EqBand> = listOf(
    EqBand(85f, "85", 0f, 1.2f),
    EqBand(135f, "135", 0f, 1.2f),
    EqBand(280f, "280", 0f, 1.2f),
    EqBand(600f, "600", 0f, 1.2f),
    EqBand(2100f, "2.1k", 0f, 1.2f),
    EqBand(4800f, "4.8k", 0f, 1.2f),
    EqBand(10500f, "10.5k", 0f, 1.2f)
)

fun tr(lang: AppLang, ru: String, uk: String, en: String): String = when (lang) {
    AppLang.UK -> uk
    AppLang.EN -> en
    AppLang.RU -> ru
}

fun formatTimeMs(ms: Long, showTenths: Boolean = false): String {
    val safe = ms.coerceAtLeast(0L)
    val totalSec = safe / 1000L
    val m = totalSec / 60L
    val s = totalSec % 60L
    return if (showTenths) {
        val t = (safe % 1000L) / 100L
        "%d:%02d.%d".format(m, s, t)
    } else {
        "%d:%02d".format(m, s)
    }
}

fun isRealGalaxyS21Ultra(): Boolean {
    val upper = Build.MODEL.uppercase()
    return upper.contains("SM-G998") || upper.contains("S21 ULTRA")
}

fun resolveFriendlyDeviceName(rawModel: String): String {
    val upper = rawModel.uppercase()
    return if (upper.contains("SM-G998") || upper.contains("S21 ULTRA")) {
        "Galaxy S21 Ultra"
    } else {
        rawModel.ifBlank { "Android Device" }
    }
}


enum class HapticStyle(val id: String, val ru: String, val uk: String, val en: String) {
    THUD("thud", "Глухой стук", "Глухий стук", "Soft Thud"),
    VELVET("velvet", "Бархат", "Оксамит", "Velvet"),
    DUBSTEP("dubstep", "Dubstep Swell", "Dubstep Swell", "Dubstep Swell"),
    CRISP("crisp", "Щелчок затвора", "Клацання затвора", "Shutter Click"),
    HEARTBEAT("heartbeat", "Сердцебиение", "Серцебиття", "Heartbeat"),
    SPRING("spring", "Мягкая пружина", "М'яка пружина", "Soft Spring"),
    SUB_BASS("sub_bass", "Басовый саб", "Басовий саб", "Sub Bass"),
    VINYL("vinyl", "Щётка / Винил", "Щітка / Вініл", "Vinyl Brush")
}


enum class ProDspProfile(
    val id: String,
    val label: String,
    val descRu: String,
    val descUk: String,
    val descEn: String
) {
    REFERENCE("ref", "Reference Flat", "Чистая ровная подача без украшений", "Чиста рівна подача без прикрас", "Neutral reference tuning"),
    CINEMA("cinema", "S21U Cinema", "Плотный бас 135 Гц и объём сцены", "Щільний бас 135 Гц і об'єм сцени", "Punchy low-end & wide stage"),
    PHONK("phonk", "Phonk / Basshead", "Глубокий саб-бас и защита от хрипов", "Глибокий саб-бас і захист від хрипів", "Deep sub-bass + tight limiter"),
    VOCAL("vocal", "Vocal & Acoustic", "Прозрачный голос и воздух сверху", "Прозорий голос і повітря зверху", "Clear vocals & airy highs"),
    NIGHT("night", "Late Night", "Комфорт на тихой громкости", "Комфорт на тихій гучності", "Loudness for quiet listening"),
    CLUB("club", "Club / Live", "Широкое стерео и зал HALL", "Широке стерео і зал HALL", "Wide stereo + clean HALL reverb"),
    WARM_TAPE("tape", "Warm Tape", "Тёплое ламповое насыщение", "Тепле лампове насичення", "Analog tube warmth & soft highs")
}

fun applyProDspProfile(current: HarmoniaEngineState, profile: ProDspProfile): HarmoniaEngineState = when (profile) {
    ProDspProfile.REFERENCE -> current.copy(enabled = true, preampDb = 0f, subBassDb = 0f, warmth = 0f, stereoWidth = 0f, crossfeed = 0f, reverbMix = 0f, loudnessEnabled = false, reverbHpfHz = 0f)
    ProDspProfile.CINEMA -> current.copy(enabled = true, preampDb = -1.8f, subBassDb = 4.5f, warmth = 0.24f, stereoWidth = 0.56f, crossfeed = 0.22f, reverbMix = 0.18f, reverbPreset = HarmoniaReverbPreset.STUDIO, loudnessEnabled = true, reverbHpfHz = 180f)
    ProDspProfile.PHONK -> current.copy(enabled = true, preampDb = -3.2f, subBassDb = 7.2f, warmth = 0.52f, stereoWidth = 0.28f, crossfeed = 0.10f, reverbMix = 0.08f, reverbPreset = HarmoniaReverbPreset.ROOM, loudnessEnabled = true, reverbHpfHz = 280f)
    ProDspProfile.VOCAL -> current.copy(enabled = true, preampDb = -0.8f, subBassDb = 1.0f, warmth = 0.14f, stereoWidth = 0.34f, crossfeed = 0.26f, reverbMix = 0.16f, reverbPreset = HarmoniaReverbPreset.ROOM, loudnessEnabled = false, reverbHpfHz = 280f)
    ProDspProfile.NIGHT -> current.copy(enabled = true, preampDb = -3.0f, subBassDb = 3.0f, warmth = 0.36f, stereoWidth = 0.18f, crossfeed = 0.38f, reverbMix = 0.10f, reverbPreset = HarmoniaReverbPreset.ROOM, loudnessEnabled = true, reverbHpfHz = 180f)
    ProDspProfile.CLUB -> current.copy(enabled = true, preampDb = -2.2f, subBassDb = 4.8f, warmth = 0.22f, stereoWidth = 0.78f, crossfeed = 0.20f, reverbMix = 0.28f, reverbPreset = HarmoniaReverbPreset.HALL, loudnessEnabled = true, reverbHpfHz = 180f)
    ProDspProfile.WARM_TAPE -> current.copy(enabled = true, preampDb = -2.0f, subBassDb = 3.2f, warmth = 0.72f, stereoWidth = 0.26f, crossfeed = 0.18f, reverbMix = 0.12f, reverbPreset = HarmoniaReverbPreset.STUDIO, loudnessEnabled = true, reverbHpfHz = 120f)
}


enum class FontPreset(val id: String, val label: String) {
    DEFAULT("default", "Default"),
    SERIF("serif", "Editorial Serif"),
    MONO("mono", "Studio Mono"),
    AIRY("airy", "Airy Light"),
    HEAVY("heavy", "Brutal Heavy"),
    WIDE("wide", "Wide Tracking"),
    COMPACT_BOLD("compact", "Compact Bold"),
    ITALIC("italic", "Classic Italic"),
    THIN("thin", "Minimal Thin"),
    CONTRAST("contrast", "High Contrast")
}

enum class ListDensity(val id: String, val ru: String, val uk: String, val en: String, val vPadDp: Int, val coverDp: Int) {
    COMPACT("compact", "Компактно", "Компактно", "Compact", 6, 42),
    STANDARD("standard", "Стандарт", "Стандарт", "Standard", 10, 52),
    SPACIOUS("spacious", "Свободно", "Вільно", "Spacious", 14, 60)
}

enum class LookProfile(val id: String, val label: String, val descRu: String, val descUk: String, val descEn: String) {
    MATTE_OBSIDIAN("obsidian", "Matte Obsidian", "Ч/б OLED + крупное зерно и блюр", "Ч/б OLED + крупне зерно і блюр", "B/W OLED + coarse grain & blur"),
    PEARL_STUDIO("pearl", "Pearl Studio", "Светлое матовое стекло", "Світле матове скло", "Clean light frosted glass"),
    CINEMA_GLASS("cinema", "Cinema Glass", "Full-Bleed + глубокий блюр", "Full-Bleed + глибокий блюр", "Full-Bleed + deep frosted blur"),
    MINIMAL_RAW("raw", "Minimal Raw", "Ноль блюра и максимум скорости", "Нуль блюру і максимум швидкості", "Zero blur, pure crisp speed")
}


val HarmoniaGradientSwatches: List<Pair<Color, Color>> = listOf(
    Color(0xFFFF6B6B) to Color(0xFFFFD93D), // Sunset
    Color(0xFF4FACFE) to Color(0xFF00F2FE), // Aurora
    Color(0xFFFA2D48) to Color(0xFF7B2CBF), // Cherry Plum
    Color(0xFF00C6FF) to Color(0xFF0072FF), // Cyan Indigo
    Color(0xFFF7971E) to Color(0xFFFFD200), // Amber Gold
    Color(0xFF11998E) to Color(0xFF38EF7D), // Mint Lime
    Color(0xFFFF758C) to Color(0xFFFF7EB3), // Rose Berry
    Color(0xFF2193B0) to Color(0xFF6DD5ED), // Deep Sea
    Color(0xFFFF9A9E) to Color(0xFFFAD0C4), // Peach Coral
    Color(0xFF8E2DE2) to Color(0xFF4A00E0), // Violet Fuchsia
    Color(0xFF434343) to Color(0xFF9EA5B1), // Obsidian Silver
    Color(0xFFD63344) to Color(0xFFE8B86D)  // Crimson Gold
)
