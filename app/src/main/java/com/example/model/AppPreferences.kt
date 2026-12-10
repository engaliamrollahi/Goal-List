package com.example.model

import androidx.compose.ui.graphics.Color

enum class AppLanguageTone(val label: String, val isRtl: Boolean) {
    PERSIAN_FORMAL("فارسی رسمی", true),
    PERSIAN_FRIENDLY("فارسی خودمونی", true),
    ENGLISH("English", false);

    companion object {
        fun safeFromName(raw: String?): AppLanguageTone =
            entries.firstOrNull { it.name == raw } ?: PERSIAN_FORMAL
    }
}

enum class CardStyle(
    val persianLabel: String,
    val englishLabel: String
) {
    QUIZ_BLUE("آبی کوییز", "Quiz Blue"),
    SKY_BLUE("آبی آسمانی", "Sky Blue"),
    NAVY_GOLD("آبی سرمه‌ای طلایی", "Navy Gold"),
    LIGHT_GLASS("شیشه‌ای روشن", "Light Glass"),
    THEME_MATCH("هماهنگ با تم", "Theme Match");

    companion object {
        fun safeFromName(raw: String?): CardStyle =
            entries.firstOrNull { it.name == raw } ?: QUIZ_BLUE
    }
}

enum class CornerStyle(
    val persianLabel: String,
    val smallDp: Int,
    val mediumDp: Int,
    val largeDp: Int
) {
    ROUNDED("گرد متعادل", 10, 16, 22),
    PILL_SOFT("بسیار نرم", 16, 24, 30),
    SHARP_TECH("تکنیکال تیز", 4, 8, 12);

    companion object {
        fun safeFromName(raw: String?): CornerStyle =
            entries.firstOrNull { it.name == raw } ?: ROUNDED
    }
}

enum class ColorPalette(
    val persianLabel: String,
    val primary: Color,
    val secondary: Color,
    val tertiary: Color
) {
    QUIZ_BLUE("آبی کوییز", Color(0xFF1D4ED8), Color(0xFFF59E0B), Color(0xFF10B981)),
    ROYAL_INDIGO("نیلی سلطنتی", Color(0xFF1E3A8A), Color(0xFFD97706), Color(0xFF059669)),
    EMERALD_FOREST("جنگل زمردی", Color(0xFF047857), Color(0xFFF59E0B), Color(0xFF0284C7)),
    AMBER_SUNSET("غروب طلایی", Color(0xFFD97706), Color(0xFFEA580C), Color(0xFF0D9488)),
    CRIMSON_RUBY("یاقوت سرخ", Color(0xFFBE123C), Color(0xFFF59E0B), Color(0xFF059669)),
    VIOLET_GALAXY("کهکشان بنفش", Color(0xFF6D28D9), Color(0xFFEC4899), Color(0xFF10B981)),
    TEAL_OCEAN("اقیانوس فیروزه‌ای", Color(0xFF0F766E), Color(0xFFF59E0B), Color(0xFF2563EB)),
    ROSE_GOLD("رزگلد مدرن", Color(0xFF9D174D), Color(0xFFD97706), Color(0xFF059669)),
    MIDNIGHT_SLATE("سرمه‌ای شب", Color(0xFF334155), Color(0xFF38BDF8), Color(0xFF10B981)),
    MINT_FRESH("نعنایی تازه", Color(0xFF059669), Color(0xFF14B8A6), Color(0xFF3B82F6)),
    CUSTOM("رنگ دلخواه", Color(0xFF2563EB), Color(0xFFF59E0B), Color(0xFF10B981));

    companion object {
        fun safeFromName(raw: String?): ColorPalette =
            entries.firstOrNull { it.name == raw } ?: QUIZ_BLUE
    }
}

enum class WeatherEnvironment(val persianLabel: String, val englishLabel: String) {
    LEAVES("ریزش برگ", "Falling Leaves"),
    SUNSHINE("درخشش آفتاب", "Warm Sunshine"),
    RAIN("باران با آسمان ابری", "Cloudy Rain"),
    SNOW("برف زمستانی", "Winter Snow"),
    MOONLIGHT("نور ماه در شب", "Moonlight"),
    OFF("خاموش", "Off");

    companion object {
        fun safeFromName(raw: String?): WeatherEnvironment =
            entries.firstOrNull { it.name == raw } ?: LEAVES
    }
}

enum class AppFontChoice(val persianLabel: String) {
    VAZIRMATN("وزیرمتن (استاندارد)"),
    LALEZAR("لاله‌زار (تیتر جذاب)"),
    CAIRO("قاهره (مدرن)"),
    READEX_PRO("ریدکس پرو"),
    RUBIK("روبیک (خوانا)"),
    PLUS_JAKARTA_SANS("جاکارتا (انگلیسی)"),
    CUSTOM("فونت دلخواه کاربر");

    companion object {
        fun safeFromName(raw: String?): AppFontChoice =
            entries.firstOrNull { it.name == raw } ?: VAZIRMATN
    }
}

enum class SpeedPreset(val persianLabel: String, val durationScale: Float) {
    NORMAL("عادی", 1.0f),
    FAST("سریع", 0.65f),
    TURBO("توربو", 0.35f);

    companion object {
        fun safeFromName(raw: String?): SpeedPreset =
            entries.firstOrNull { it.name == raw } ?: NORMAL
    }
}

enum class AnimationLevel(val persianLabel: String) {
    FULL("کامل"),
    BALANCED("متعادل"),
    OFF("خاموش");

    companion object {
        fun safeFromName(raw: String?): AnimationLevel =
            entries.firstOrNull { it.name == raw } ?: FULL
    }
}

enum class GraphicsQuality(val persianLabel: String) {
    HIGH("بالا"),
    MEDIUM("متعادل"),
    ECO("اقتصادی");

    companion object {
        fun safeFromName(raw: String?): GraphicsQuality =
            entries.firstOrNull { it.name == raw } ?: HIGH
    }
}

enum class MusicGenre(val persianLabel: String, val tracks: List<String>) {
    RELAXING("آرامش‌بخش", listOf("نسیم صبحگاهی", "آرامش کوهستان", "چشمه‌سار", "غروب آرام")),
    DEEP_FOCUS("تمرکز عمیق", listOf("موج آلفا", "ضربان تمرکز", "سکوت آبی", "جریان کار")),
    EPIC_MOTIVATION("حماسی انگیزشی", listOf("فتح قله", "طلوع قهرمان", "مسیر پیروزی", "شروع طوفانی")),
    NATURE("طبیعت زنده", listOf("باران جنگل", "نغمه برگ‌ها", "دریای آرام", "شب مهتابی")),
    LOFI("لو-فای مدرن", listOf("کافه شبانه", "دفتر اهداف", "باران پنجره", "ریتم نرم"));

    companion object {
        fun safeFromName(raw: String?): MusicGenre =
            entries.firstOrNull { it.name == raw } ?: DEEP_FOCUS
    }
}

enum class SfxPack(val persianLabel: String, val baseHz: Int) {
    QUIZ_CLASSIC("کلاسیک کوییز", 587),
    CRYSTAL("کریستال شفاف", 880),
    WOODEN("چوبی ملایم", 440),
    FUTURISTIC("آینده‌نگر", 740),
    RETRO_GAME("بازی ریترو", 523),
    WATER_DROP("قطره آب", 659),
    MINIMAL("مینیمال", 494),
    POWER_UP("پرقدرت", 698);

    companion object {
        fun safeFromName(raw: String?): SfxPack =
            entries.firstOrNull { it.name == raw } ?: QUIZ_CLASSIC
    }
}

enum class AiProvider(val persianLabel: String) {
    GEMINI("Google Gemini (AI Logic)"),
    CHATGPT("OpenAI ChatGPT");

    companion object {
        fun safeFromName(raw: String?): AiProvider =
            entries.firstOrNull { it.name == raw } ?: GEMINI
    }
}

enum class AiTone(val persianLabel: String, val systemHint: String) {
    FORMAL("رسمی و حرفه‌ای", "لحن رسمی، دقیق، مودبانه و ساختاریافته داشته باش."),
    CREATIVE("خلاقانه و الهام‌بخش", "لحن استعاری، پرانرژی و خلاقانه با ایده‌های تازه داشته باش."),
    EDUCATIONAL("آموزنده و گام‌به‌گام", "مانند یک معلم دلسوز دلیل هر گام را توضیح بده."),
    FUNNY("خنده‌دار و پرانرژی", "با شوخ‌طبعی ملایم و انرژی مثبت کاربر را تشویق کن."),
    CUTE_KID("صمیمی و مهربان", "با لحن بسیار مهربان، لطیف و دلگرم‌کننده صحبت کن."),
    STREET("مشتی و رفیقانه", "با لحن خودمونی، پرانرژی و رفاقتی ایرانی تشویق کن."),
    GEN_Z("دهه هشتادی و باحال", "لحن امروزی، سریع، مدرن و کوتاه با حس انگیزه بالا داشته باش.");

    companion object {
        fun safeFromName(raw: String?): AiTone =
            entries.firstOrNull { it.name == raw } ?: FORMAL
    }
}

enum class AiThinkingDepth(val persianLabel: String) {
    LOW("سریع (کم)"),
    MEDIUM("متعادل (میانه)"),
    HIGH("عمیق (تحلیل کامل)");

    companion object {
        fun safeFromName(raw: String?): AiThinkingDepth =
            entries.firstOrNull { it.name == raw } ?: LOW
    }
}

enum class TtsAccent(val persianLabel: String, val localeTag: String) {
    PERSIAN("فارسی", "fa-IR"),
    US_ENGLISH("انگلیسی آمریکایی", "en-US"),
    UK_ENGLISH("انگلیسی بریتانیایی", "en-GB"),
    INDIAN_ENGLISH("انگلیسی هندی", "en-IN");

    companion object {
        fun safeFromName(raw: String?): TtsAccent =
            entries.firstOrNull { it.name == raw } ?: PERSIAN
    }
}

enum class TtsVoiceGender(val persianLabel: String, val pitch: Float) {
    FEMALE("صدای خانم", 1.15f),
    MALE("صدای آقا", 0.85f);

    companion object {
        fun safeFromName(raw: String?): TtsVoiceGender =
            entries.firstOrNull { it.name == raw } ?: FEMALE
    }
}

data class FullUserPreferences(
    // Core display & language
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val languageTone: AppLanguageTone = AppLanguageTone.PERSIAN_FORMAL,
    val usePersianDigits: Boolean = true,
    val showCompletedGoals: Boolean = true,
    val showMotivationalBanner: Boolean = true,
    val sortOrder: GoalSortOrder = GoalSortOrder.PRIORITY,
    // 3D UI, Palette & Environment
    val enable3DCards: Boolean = true,
    val cardStyle: CardStyle = CardStyle.QUIZ_BLUE,
    val cornerStyle: CornerStyle = CornerStyle.ROUNDED,
    val colorPalette: ColorPalette = ColorPalette.QUIZ_BLUE,
    val customAccentArgb: Long = 0xFF1D4ED8L,
    val weatherEnvironment: WeatherEnvironment = WeatherEnvironment.LEAVES,
    val fontChoice: AppFontChoice = AppFontChoice.VAZIRMATN,
    val fontScale: Float = 1.0f,
    val customFontPath: String = "",
    // Sound, Music & Haptics
    val soundEnabled: Boolean = true,
    val musicEnabled: Boolean = false,
    val hapticsEnabled: Boolean = true,
    val sfxVolume: Float = 0.8f,
    val musicVolume: Float = 0.45f,
    val musicGenre: MusicGenre = MusicGenre.DEEP_FOCUS,
    val musicTrackIndex: Int = 0,
    val sfxPack: SfxPack = SfxPack.QUIZ_CLASSIC,
    // Speed, Battery & Motion
    val speedPreset: SpeedPreset = SpeedPreset.NORMAL,
    val animationLevel: AnimationLevel = AnimationLevel.FULL,
    val graphicsQuality: GraphicsQuality = GraphicsQuality.HIGH,
    val batterySaver: Boolean = false,
    // AI Studio & Voice TTS
    val aiProvider: AiProvider = AiProvider.GEMINI,
    val openAiApiKey: String = "",
    val aiTone: AiTone = AiTone.FORMAL,
    val aiThinkingDepth: AiThinkingDepth = AiThinkingDepth.LOW,
    val aiCreativity: Float = 0.65f,
    val ttsEnabled: Boolean = true,
    val ttsAccent: TtsAccent = TtsAccent.PERSIAN,
    val ttsGender: TtsVoiceGender = TtsVoiceGender.FEMALE,
    val ttsSpeed: Float = 1.0f,
    val ttsPauseBetweenLines: Boolean = true,
    // Version 2 Statistics & Color Coding controls
    val showCategoryColorCoding: Boolean = true,
    val showStreakWidget: Boolean = true
)

data class EconomyState(
    val coins: Int = 120,
    val hearts: Int = 5,
    val coffee: Int = 10,
    val xp: Int = 150,
    val lastCoffeeRecoveryMillis: Long = 0L,
    val lastDailyClaimDate: String = "",
    val claimedDailyPacks: Set<String> = emptySet(),
    val redeemedPromoCodes: Set<String> = emptySet(),
    val unlockedAchievements: Set<String> = emptySet(),
    val totalFocusMinutes: Int = 0,
    val totalFocusSessions: Int = 0,
    val currentStreakDays: Int = 1,
    val bestStreakDays: Int = 1,
    val lastActiveDate: String = "",
    val dailyActivityMap: Map<String, Int> = emptyMap(),
    val selectedHeroId: String = "hero_atlas",
    val customAvatarPath: String = "",
    val shamsiBirthYear: Int = 1375,
    val shamsiBirthMonth: Int = 1,
    val shamsiBirthDay: Int = 1,
    val nickname: String = "",
    val localPhoneOrEmail: String = "",
    val localAccountVerified: Boolean = false
) {
    val level: Int
        get() = (xp / 200) + 1

    val currentLevelXp: Int
        get() = xp % 200

    val nextLevelXpTarget: Int
        get() = 200

    val coffeeRecoveryMinutesForNextUnit: Int
        get() {
            val missing = (10 - coffee).coerceIn(0, 10)
            return if (missing == 0) 0 else ((10 - missing) * 2 + 1).coerceIn(1, 19)
        }
}
