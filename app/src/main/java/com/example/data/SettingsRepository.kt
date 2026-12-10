package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AiProvider
import com.example.model.AiThinkingDepth
import com.example.model.AiTone
import com.example.model.AnimationLevel
import com.example.model.AppFontChoice
import com.example.model.AppLanguageTone
import com.example.model.CardStyle
import com.example.model.ColorPalette
import com.example.model.CornerStyle
import com.example.model.EconomyState
import com.example.model.FullUserPreferences
import com.example.model.GoalSortOrder
import com.example.model.GraphicsQuality
import com.example.model.MusicGenre
import com.example.model.SfxPack
import com.example.model.SpeedPreset
import com.example.model.ThemeMode
import com.example.model.TtsAccent
import com.example.model.TtsVoiceGender
import com.example.model.WeatherEnvironment
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "goals_settings")

class SettingsRepository(private val context: Context) {
    private val appContext = context.applicationContext

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val LANGUAGE_TONE = stringPreferencesKey("language_tone")
        val USE_PERSIAN_DIGITS = booleanPreferencesKey("use_persian_digits")
        val SHOW_COMPLETED = booleanPreferencesKey("show_completed_goals")
        val SHOW_BANNER = booleanPreferencesKey("show_motivational_banner")
        val SORT_ORDER = stringPreferencesKey("goal_sort_order")

        val ENABLE_3D_CARDS = booleanPreferencesKey("enable_3d_cards")
        val CARD_STYLE = stringPreferencesKey("card_style")
        val CORNER_STYLE = stringPreferencesKey("corner_style")
        val COLOR_PALETTE = stringPreferencesKey("color_palette")
        val CUSTOM_ACCENT_ARGB = longPreferencesKey("custom_accent_argb")
        val WEATHER_ENV = stringPreferencesKey("weather_environment")
        val FONT_CHOICE = stringPreferencesKey("font_choice")
        val FONT_SCALE = floatPreferencesKey("font_scale")
        val CUSTOM_FONT_PATH = stringPreferencesKey("custom_font_path")

        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val MUSIC_ENABLED = booleanPreferencesKey("music_enabled")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val SFX_VOLUME = floatPreferencesKey("sfx_volume")
        val MUSIC_VOLUME = floatPreferencesKey("music_volume")
        val MUSIC_GENRE = stringPreferencesKey("music_genre")
        val MUSIC_TRACK_INDEX = intPreferencesKey("music_track_index")
        val SFX_PACK = stringPreferencesKey("sfx_pack")

        val SPEED_PRESET = stringPreferencesKey("speed_preset")
        val ANIMATION_LEVEL = stringPreferencesKey("animation_level")
        val GRAPHICS_QUALITY = stringPreferencesKey("graphics_quality")
        val BATTERY_SAVER = booleanPreferencesKey("battery_saver")

        val AI_PROVIDER = stringPreferencesKey("ai_provider")
        val OPENAI_API_KEY = stringPreferencesKey("openai_api_key")
        val AI_TONE = stringPreferencesKey("ai_tone")
        val AI_THINKING_DEPTH = stringPreferencesKey("ai_thinking_depth")
        val AI_CREATIVITY = floatPreferencesKey("ai_creativity")
        val TTS_ENABLED = booleanPreferencesKey("tts_enabled")
        val TTS_ACCENT = stringPreferencesKey("tts_accent")
        val TTS_GENDER = stringPreferencesKey("tts_gender")
        val TTS_SPEED = floatPreferencesKey("tts_speed")
        val TTS_PAUSE_LINES = booleanPreferencesKey("tts_pause_lines")

        // Economy & Profile
        val COINS = intPreferencesKey("econ_coins")
        val HEARTS = intPreferencesKey("econ_hearts")
        val COFFEE = intPreferencesKey("econ_coffee")
        val XP = intPreferencesKey("econ_xp")
        val LAST_COFFEE_MILLIS = longPreferencesKey("econ_last_coffee_millis")
        val LAST_DAILY_DATE = stringPreferencesKey("econ_last_daily_date")
        val CLAIMED_DAILY_PACKS = stringSetPreferencesKey("econ_claimed_daily_packs")
        val REDEEMED_PROMO_CODES = stringSetPreferencesKey("econ_redeemed_promos")
        val UNLOCKED_ACHIEVEMENTS = stringSetPreferencesKey("econ_achievements")
        val FOCUS_MINUTES = intPreferencesKey("econ_focus_minutes")
        val FOCUS_SESSIONS = intPreferencesKey("econ_focus_sessions")
        val BEST_STREAK = intPreferencesKey("econ_best_streak")
        val SELECTED_HERO = stringPreferencesKey("profile_hero_id")
        val CUSTOM_AVATAR_PATH = stringPreferencesKey("profile_avatar_path")
        val SHAMSI_YEAR = intPreferencesKey("profile_shamsi_year")
        val SHAMSI_MONTH = intPreferencesKey("profile_shamsi_month")
        val SHAMSI_DAY = intPreferencesKey("profile_shamsi_day")
        val NICKNAME = stringPreferencesKey("profile_nickname")
        val LOCAL_CONTACT = stringPreferencesKey("profile_local_contact")
        val LOCAL_VERIFIED = booleanPreferencesKey("profile_local_verified")
        // Version 2 Statistics & Color Coding
        val SHOW_COLOR_CODING = booleanPreferencesKey("ui_show_color_coding")
        val SHOW_STREAK_WIDGET = booleanPreferencesKey("ui_show_streak_widget")
        val CURRENT_STREAK = intPreferencesKey("econ_current_streak")
        val LAST_ACTIVE_DATE = stringPreferencesKey("econ_last_active_date")
        val DAILY_ACTIVITY_JSON = stringPreferencesKey("econ_daily_activity_json")
    }

    val fullPreferencesFlow: Flow<FullUserPreferences> = appContext.dataStore.data.map { prefs ->
        FullUserPreferences(
            themeMode = ThemeMode.safeFromName(prefs[Keys.THEME_MODE]),
            languageTone = AppLanguageTone.safeFromName(prefs[Keys.LANGUAGE_TONE]),
            usePersianDigits = prefs[Keys.USE_PERSIAN_DIGITS] ?: true,
            showCompletedGoals = prefs[Keys.SHOW_COMPLETED] ?: true,
            showMotivationalBanner = prefs[Keys.SHOW_BANNER] ?: true,
            sortOrder = GoalSortOrder.safeFromName(prefs[Keys.SORT_ORDER]),
            enable3DCards = prefs[Keys.ENABLE_3D_CARDS] ?: true,
            cardStyle = CardStyle.safeFromName(prefs[Keys.CARD_STYLE]),
            cornerStyle = CornerStyle.safeFromName(prefs[Keys.CORNER_STYLE]),
            colorPalette = ColorPalette.safeFromName(prefs[Keys.COLOR_PALETTE]),
            customAccentArgb = prefs[Keys.CUSTOM_ACCENT_ARGB] ?: 0xFF1D4ED8L,
            weatherEnvironment = WeatherEnvironment.safeFromName(prefs[Keys.WEATHER_ENV]),
            fontChoice = AppFontChoice.safeFromName(prefs[Keys.FONT_CHOICE]),
            fontScale = (prefs[Keys.FONT_SCALE] ?: 1.0f).coerceIn(0.85f, 1.25f),
            customFontPath = prefs[Keys.CUSTOM_FONT_PATH].orEmpty(),
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            musicEnabled = prefs[Keys.MUSIC_ENABLED] ?: false,
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
            sfxVolume = (prefs[Keys.SFX_VOLUME] ?: 0.8f).coerceIn(0f, 1f),
            musicVolume = (prefs[Keys.MUSIC_VOLUME] ?: 0.45f).coerceIn(0f, 1f),
            musicGenre = MusicGenre.safeFromName(prefs[Keys.MUSIC_GENRE]),
            musicTrackIndex = (prefs[Keys.MUSIC_TRACK_INDEX] ?: 0).coerceIn(0, 3),
            sfxPack = SfxPack.safeFromName(prefs[Keys.SFX_PACK]),
            speedPreset = SpeedPreset.safeFromName(prefs[Keys.SPEED_PRESET]),
            animationLevel = AnimationLevel.safeFromName(prefs[Keys.ANIMATION_LEVEL]),
            graphicsQuality = GraphicsQuality.safeFromName(prefs[Keys.GRAPHICS_QUALITY]),
            batterySaver = prefs[Keys.BATTERY_SAVER] ?: false,
            aiProvider = AiProvider.safeFromName(prefs[Keys.AI_PROVIDER]),
            openAiApiKey = prefs[Keys.OPENAI_API_KEY].orEmpty(),
            aiTone = AiTone.safeFromName(prefs[Keys.AI_TONE]),
            aiThinkingDepth = AiThinkingDepth.safeFromName(prefs[Keys.AI_THINKING_DEPTH]),
            aiCreativity = (prefs[Keys.AI_CREATIVITY] ?: 0.65f).coerceIn(0.1f, 1.0f),
            ttsEnabled = prefs[Keys.TTS_ENABLED] ?: true,
            ttsAccent = TtsAccent.safeFromName(prefs[Keys.TTS_ACCENT]),
            ttsGender = TtsVoiceGender.safeFromName(prefs[Keys.TTS_GENDER]),
            ttsSpeed = (prefs[Keys.TTS_SPEED] ?: 1.0f).coerceIn(0.6f, 1.75f),
            ttsPauseBetweenLines = prefs[Keys.TTS_PAUSE_LINES] ?: true,
            showCategoryColorCoding = prefs[Keys.SHOW_COLOR_CODING] ?: true,
            showStreakWidget = prefs[Keys.SHOW_STREAK_WIDGET] ?: true
        )
    }

    val economyFlow: Flow<EconomyState> = appContext.dataStore.data.map { prefs ->
        EconomyState(
            coins = prefs[Keys.COINS] ?: 120,
            hearts = prefs[Keys.HEARTS] ?: 5,
            coffee = prefs[Keys.COFFEE] ?: 10,
            xp = prefs[Keys.XP] ?: 150,
            lastCoffeeRecoveryMillis = prefs[Keys.LAST_COFFEE_MILLIS] ?: 0L,
            lastDailyClaimDate = prefs[Keys.LAST_DAILY_DATE].orEmpty(),
            claimedDailyPacks = prefs[Keys.CLAIMED_DAILY_PACKS] ?: emptySet(),
            redeemedPromoCodes = prefs[Keys.REDEEMED_PROMO_CODES] ?: emptySet(),
            unlockedAchievements = prefs[Keys.UNLOCKED_ACHIEVEMENTS] ?: emptySet(),
            totalFocusMinutes = prefs[Keys.FOCUS_MINUTES] ?: 0,
            totalFocusSessions = prefs[Keys.FOCUS_SESSIONS] ?: 0,
            currentStreakDays = prefs[Keys.CURRENT_STREAK] ?: 1,
            bestStreakDays = prefs[Keys.BEST_STREAK] ?: 1,
            lastActiveDate = prefs[Keys.LAST_ACTIVE_DATE].orEmpty(),
            dailyActivityMap = decodeActivityMap(prefs[Keys.DAILY_ACTIVITY_JSON]),
            selectedHeroId = prefs[Keys.SELECTED_HERO] ?: "hero_atlas",
            customAvatarPath = prefs[Keys.CUSTOM_AVATAR_PATH].orEmpty(),
            shamsiBirthYear = prefs[Keys.SHAMSI_YEAR] ?: 1375,
            shamsiBirthMonth = prefs[Keys.SHAMSI_MONTH] ?: 1,
            shamsiBirthDay = prefs[Keys.SHAMSI_DAY] ?: 1,
            nickname = prefs[Keys.NICKNAME].orEmpty(),
            localPhoneOrEmail = prefs[Keys.LOCAL_CONTACT].orEmpty(),
            localAccountVerified = prefs[Keys.LOCAL_VERIFIED] ?: false
        )
    }

    suspend fun updatePreferences(transform: (Preferences.Key<*>) -> Unit = {}, block: (androidx.datastore.preferences.core.MutablePreferences) -> Unit) {
        appContext.dataStore.edit(block)
    }

    suspend fun setThemeMode(mode: ThemeMode) = appContext.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    suspend fun setLanguageTone(tone: AppLanguageTone) = appContext.dataStore.edit { it[Keys.LANGUAGE_TONE] = tone.name }
    suspend fun setUsePersianDigits(use: Boolean) = appContext.dataStore.edit { it[Keys.USE_PERSIAN_DIGITS] = use }
    suspend fun setShowCompletedGoals(show: Boolean) = appContext.dataStore.edit { it[Keys.SHOW_COMPLETED] = show }
    suspend fun setShowMotivationalBanner(show: Boolean) = appContext.dataStore.edit { it[Keys.SHOW_BANNER] = show }
    suspend fun setSortOrder(order: GoalSortOrder) = appContext.dataStore.edit { it[Keys.SORT_ORDER] = order.name }

    suspend fun setEnable3DCards(enabled: Boolean) = appContext.dataStore.edit { it[Keys.ENABLE_3D_CARDS] = enabled }
    suspend fun setCardStyle(style: CardStyle) = appContext.dataStore.edit { it[Keys.CARD_STYLE] = style.name }
    suspend fun setCornerStyle(style: CornerStyle) = appContext.dataStore.edit { it[Keys.CORNER_STYLE] = style.name }
    suspend fun setColorPalette(palette: ColorPalette) = appContext.dataStore.edit { it[Keys.COLOR_PALETTE] = palette.name }
    suspend fun setCustomAccentArgb(argb: Long) = appContext.dataStore.edit {
        it[Keys.CUSTOM_ACCENT_ARGB] = argb
        it[Keys.COLOR_PALETTE] = ColorPalette.CUSTOM.name
    }
    suspend fun setWeatherEnvironment(env: WeatherEnvironment) = appContext.dataStore.edit { it[Keys.WEATHER_ENV] = env.name }
    suspend fun setFontChoice(font: AppFontChoice) = appContext.dataStore.edit { it[Keys.FONT_CHOICE] = font.name }
    suspend fun setFontScale(scale: Float) = appContext.dataStore.edit { it[Keys.FONT_SCALE] = scale.coerceIn(0.85f, 1.25f) }
    suspend fun setCustomFontPath(path: String) = appContext.dataStore.edit {
        it[Keys.CUSTOM_FONT_PATH] = path
        it[Keys.FONT_CHOICE] = AppFontChoice.CUSTOM.name
    }

    suspend fun setSoundEnabled(enabled: Boolean) = appContext.dataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
    suspend fun setMusicEnabled(enabled: Boolean) = appContext.dataStore.edit { it[Keys.MUSIC_ENABLED] = enabled }
    suspend fun setHapticsEnabled(enabled: Boolean) = appContext.dataStore.edit { it[Keys.HAPTICS_ENABLED] = enabled }
    suspend fun setSfxVolume(vol: Float) = appContext.dataStore.edit { it[Keys.SFX_VOLUME] = vol.coerceIn(0f, 1f) }
    suspend fun setMusicVolume(vol: Float) = appContext.dataStore.edit { it[Keys.MUSIC_VOLUME] = vol.coerceIn(0f, 1f) }
    suspend fun setMusicGenre(genre: MusicGenre) = appContext.dataStore.edit { it[Keys.MUSIC_GENRE] = genre.name }
    suspend fun setMusicTrackIndex(index: Int) = appContext.dataStore.edit { it[Keys.MUSIC_TRACK_INDEX] = index.coerceIn(0, 3) }
    suspend fun setSfxPack(pack: SfxPack) = appContext.dataStore.edit { it[Keys.SFX_PACK] = pack.name }

    suspend fun setSpeedPreset(preset: SpeedPreset) = appContext.dataStore.edit { it[Keys.SPEED_PRESET] = preset.name }
    suspend fun setAnimationLevel(level: AnimationLevel) = appContext.dataStore.edit { it[Keys.ANIMATION_LEVEL] = level.name }
    suspend fun setGraphicsQuality(quality: GraphicsQuality) = appContext.dataStore.edit { it[Keys.GRAPHICS_QUALITY] = quality.name }
    suspend fun setBatterySaver(enabled: Boolean) = appContext.dataStore.edit {
        it[Keys.BATTERY_SAVER] = enabled
        if (enabled) {
            it[Keys.ANIMATION_LEVEL] = AnimationLevel.BALANCED.name
            it[Keys.GRAPHICS_QUALITY] = GraphicsQuality.ECO.name
        }
    }

    suspend fun setAiProvider(provider: AiProvider) = appContext.dataStore.edit { it[Keys.AI_PROVIDER] = provider.name }
    suspend fun setOpenAiApiKey(key: String) = appContext.dataStore.edit { it[Keys.OPENAI_API_KEY] = key.trim() }
    suspend fun setAiTone(tone: AiTone) = appContext.dataStore.edit { it[Keys.AI_TONE] = tone.name }
    suspend fun setAiThinkingDepth(depth: AiThinkingDepth) = appContext.dataStore.edit { it[Keys.AI_THINKING_DEPTH] = depth.name }
    suspend fun setAiCreativity(value: Float) = appContext.dataStore.edit { it[Keys.AI_CREATIVITY] = value.coerceIn(0.1f, 1.0f) }

    suspend fun setTtsEnabled(enabled: Boolean) = appContext.dataStore.edit { it[Keys.TTS_ENABLED] = enabled }
    suspend fun setTtsAccent(accent: TtsAccent) = appContext.dataStore.edit { it[Keys.TTS_ACCENT] = accent.name }
    suspend fun setTtsGender(gender: TtsVoiceGender) = appContext.dataStore.edit { it[Keys.TTS_GENDER] = gender.name }
    suspend fun setTtsSpeed(speed: Float) = appContext.dataStore.edit { it[Keys.TTS_SPEED] = speed.coerceIn(0.6f, 1.75f) }
    suspend fun setTtsPauseBetweenLines(pause: Boolean) = appContext.dataStore.edit { it[Keys.TTS_PAUSE_LINES] = pause }

    suspend fun resetDisplayAndAudioDefaults() {
        appContext.dataStore.edit { prefs ->
            prefs.remove(Keys.THEME_MODE)
            prefs.remove(Keys.ENABLE_3D_CARDS)
            prefs.remove(Keys.CARD_STYLE)
            prefs.remove(Keys.CORNER_STYLE)
            prefs.remove(Keys.COLOR_PALETTE)
            prefs.remove(Keys.WEATHER_ENV)
            prefs.remove(Keys.FONT_CHOICE)
            prefs.remove(Keys.FONT_SCALE)
            prefs.remove(Keys.SOUND_ENABLED)
            prefs.remove(Keys.MUSIC_ENABLED)
            prefs.remove(Keys.HAPTICS_ENABLED)
            prefs.remove(Keys.SFX_VOLUME)
            prefs.remove(Keys.MUSIC_VOLUME)
            prefs.remove(Keys.SPEED_PRESET)
            prefs.remove(Keys.ANIMATION_LEVEL)
            prefs.remove(Keys.GRAPHICS_QUALITY)
            prefs.remove(Keys.BATTERY_SAVER)
        }
    }

    // Economy & Profile mutations
    suspend fun addRewards(
        coinsDelta: Int = 0,
        heartsDelta: Int = 0,
        coffeeDelta: Int = 0,
        xpDelta: Int = 0,
        focusMinutesDelta: Int = 0,
        focusSessionIncrement: Int = 0,
        unlockAchievement: String? = null
    ): Boolean {
        var leveledUp = false
        appContext.dataStore.edit { prefs ->
            val oldCoins = prefs[Keys.COINS] ?: 120
            val oldHearts = prefs[Keys.HEARTS] ?: 5
            val oldCoffee = prefs[Keys.COFFEE] ?: 10
            val oldXp = prefs[Keys.XP] ?: 150
            val oldLevel = (oldXp / 200) + 1

            val newXp = (oldXp + xpDelta).coerceAtLeast(0)
            val newLevel = (newXp / 200) + 1
            leveledUp = newLevel > oldLevel

            prefs[Keys.COINS] = (oldCoins + coinsDelta).coerceAtLeast(0)
            prefs[Keys.HEARTS] = (oldHearts + heartsDelta).coerceIn(0, 99)
            val computedCoffee = (oldCoffee + coffeeDelta).coerceIn(0, 25)
            prefs[Keys.COFFEE] = if (leveledUp && computedCoffee < 10) 10 else computedCoffee
            prefs[Keys.XP] = newXp
            if (focusMinutesDelta > 0) {
                prefs[Keys.FOCUS_MINUTES] = (prefs[Keys.FOCUS_MINUTES] ?: 0) + focusMinutesDelta
            }
            if (focusSessionIncrement > 0) {
                prefs[Keys.FOCUS_SESSIONS] = (prefs[Keys.FOCUS_SESSIONS] ?: 0) + focusSessionIncrement
            }
            if (unlockAchievement != null) {
                val current = prefs[Keys.UNLOCKED_ACHIEVEMENTS] ?: emptySet()
                prefs[Keys.UNLOCKED_ACHIEVEMENTS] = current + unlockAchievement
            }
        }
        return leveledUp
    }

    suspend fun claimDailyPack(todayKey: String, packId: String, rewardCoins: Int): Boolean {
        var claimed = false
        appContext.dataStore.edit { prefs ->
            val savedDate = prefs[Keys.LAST_DAILY_DATE].orEmpty()
            val currentClaimed = if (savedDate == todayKey) {
                prefs[Keys.CLAIMED_DAILY_PACKS] ?: emptySet()
            } else {
                emptySet()
            }
            if (packId !in currentClaimed) {
                prefs[Keys.LAST_DAILY_DATE] = todayKey
                prefs[Keys.CLAIMED_DAILY_PACKS] = currentClaimed + packId
                prefs[Keys.COINS] = (prefs[Keys.COINS] ?: 120) + rewardCoins
                claimed = true
            }
        }
        return claimed
    }

    suspend fun redeemPromoCode(code: String): Pair<Boolean, String> {
        val normalized = code.trim().lowercase()
        var success = false
        var message = "کد جایزه نامعتبر است."
        appContext.dataStore.edit { prefs ->
            val redeemed = prefs[Keys.REDEEMED_PROMO_CODES] ?: emptySet()
            if (normalized in redeemed) {
                message = "این کد قبلاً استفاده شده است."
                return@edit
            }
            when (normalized) {
                "new" -> {
                    prefs[Keys.COINS] = (prefs[Keys.COINS] ?: 120) + 150
                    prefs[Keys.HEARTS] = ((prefs[Keys.HEARTS] ?: 5) + 5).coerceAtMost(99)
                    prefs[Keys.COFFEE] = ((prefs[Keys.COFFEE] ?: 10) + 5).coerceAtMost(25)
                    prefs[Keys.XP] = (prefs[Keys.XP] ?: 150) + 120
                    prefs[Keys.REDEEMED_PROMO_CODES] = redeemed + normalized
                    success = true
                    message = "هدیه ویژه «new» فعال شد: +۱۵۰ سکه، +۵ قلب، +۵ قهوه و +۱۲۰ XP!"
                }
                "goals150", "hadaf" -> {
                    prefs[Keys.COINS] = (prefs[Keys.COINS] ?: 120) + 100
                    prefs[Keys.XP] = (prefs[Keys.XP] ?: 150) + 80
                    prefs[Keys.REDEEMED_PROMO_CODES] = redeemed + normalized
                    success = true
                    message = "کد جایزه فعال شد: +۱۰۰ سکه طلا و +۸۰ XP!"
                }
                "coffee" -> {
                    prefs[Keys.COFFEE] = ((prefs[Keys.COFFEE] ?: 10) + 10).coerceAtMost(25)
                    prefs[Keys.REDEEMED_PROMO_CODES] = redeemed + normalized
                    success = true
                    message = "نوش جان! +۱۰ انرژی قهوه اضافه شد."
                }
            }
        }
        return success to message
    }

    suspend fun syncCoffeeRecovery(nowMillis: Long) {
        appContext.dataStore.edit { prefs ->
            val currentCoffee = prefs[Keys.COFFEE] ?: 10
            val lastMillis = prefs[Keys.LAST_COFFEE_MILLIS] ?: 0L
            if (currentCoffee >= 10) {
                prefs[Keys.LAST_COFFEE_MILLIS] = nowMillis
                return@edit
            }
            if (lastMillis <= 0L) {
                prefs[Keys.LAST_COFFEE_MILLIS] = nowMillis
                return@edit
            }
            var coffee = currentCoffee
            var cursor = lastMillis
            while (coffee < 10) {
                val requiredMin = (coffee * 2 + 1).coerceIn(1, 19)
                val stepMs = requiredMin * 60_000L
                if (nowMillis - cursor >= stepMs) {
                    coffee++
                    cursor += stepMs
                } else {
                    break
                }
            }
            if (coffee != currentCoffee) {
                prefs[Keys.COFFEE] = coffee
                prefs[Keys.LAST_COFFEE_MILLIS] = cursor
            }
        }
    }

    suspend fun setSelectedHero(heroId: String) = appContext.dataStore.edit { it[Keys.SELECTED_HERO] = heroId }
    suspend fun setCustomAvatarPath(path: String) = appContext.dataStore.edit { it[Keys.CUSTOM_AVATAR_PATH] = path }
    suspend fun setShamsiBirthDate(year: Int, month: Int, day: Int) = appContext.dataStore.edit {
        it[Keys.SHAMSI_YEAR] = year
        it[Keys.SHAMSI_MONTH] = month
        it[Keys.SHAMSI_DAY] = day
    }
    suspend fun setProfileIdentity(nickname: String, contact: String, verified: Boolean) = appContext.dataStore.edit {
        it[Keys.NICKNAME] = nickname.trim().take(40)
        it[Keys.LOCAL_CONTACT] = contact.trim().take(60)
        it[Keys.LOCAL_VERIFIED] = verified
    }

    suspend fun setShowCategoryColorCoding(enabled: Boolean) = appContext.dataStore.edit {
        it[Keys.SHOW_COLOR_CODING] = enabled
    }

    suspend fun setShowStreakWidget(enabled: Boolean) = appContext.dataStore.edit {
        it[Keys.SHOW_STREAK_WIDGET] = enabled
    }

    suspend fun recordDailyActivity(todayKey: String, yesterdayKey: String, increment: Int = 1) {
        appContext.dataStore.edit { prefs ->
            val lastDate = prefs[Keys.LAST_ACTIVE_DATE].orEmpty()
            val prevStreak = prefs[Keys.CURRENT_STREAK] ?: 1
            val prevBest = prefs[Keys.BEST_STREAK] ?: 1

            val newStreak = when {
                lastDate == todayKey -> prevStreak.coerceAtLeast(1)
                lastDate == yesterdayKey -> prevStreak + 1
                else -> 1
            }
            val newBest = maxOf(prevBest, newStreak)

            val map = decodeActivityMap(prefs[Keys.DAILY_ACTIVITY_JSON]).toMutableMap()
            if (increment > 0) {
                map[todayKey] = (map[todayKey] ?: 0) + increment
            } else if (todayKey !in map) {
                map[todayKey] = 0
            }

            // Keep only the 21 most recent date keys sorted chronologically
            val trimmed = map.entries
                .sortedBy { it.key }
                .takeLast(21)
                .associate { it.key to it.value }

            prefs[Keys.LAST_ACTIVE_DATE] = todayKey
            prefs[Keys.CURRENT_STREAK] = newStreak
            prefs[Keys.BEST_STREAK] = newBest
            prefs[Keys.DAILY_ACTIVITY_JSON] = encodeActivityMap(trimmed)
        }
    }

    private fun decodeActivityMap(raw: String?): Map<String, Int> {
        if (raw.isNullOrBlank()) return emptyMap()
        return try {
            val json = org.json.JSONObject(raw)
            buildMap {
                val keys = json.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    put(k, json.optInt(k, 0).coerceAtLeast(0))
                }
            }
        } catch (_: Exception) {
            emptyMap()
        }
    }

    private fun encodeActivityMap(map: Map<String, Int>): String {
        val json = org.json.JSONObject()
        map.forEach { (k, v) -> json.put(k, v) }
        return json.toString()
    }
}
