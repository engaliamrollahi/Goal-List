package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.audio.SoundEffectsEngine
import com.example.audio.SoundEvent
import com.example.data.SettingsRepository
import com.example.model.AiProvider
import com.example.model.AiThinkingDepth
import com.example.model.AiTone
import com.example.model.AnimationLevel
import com.example.model.AppFontChoice
import com.example.model.CardStyle
import com.example.model.ColorPalette
import com.example.model.CornerStyle
import com.example.model.FullUserPreferences
import com.example.model.GraphicsQuality
import com.example.model.MusicGenre
import com.example.model.SfxPack
import com.example.model.SpeedPreset
import com.example.model.ThemeMode
import com.example.model.TtsAccent
import com.example.model.TtsVoiceGender
import com.example.model.WeatherEnvironment
import com.example.ui.components.Beveled3DCard
import com.example.ui.components.CardPaletteVisual
import com.example.util.LocalizationHelper
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun AccordionSettingsCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    expanded: Boolean,
    onToggle: () -> Unit,
    testTag: String,
    content: @Composable ColumnScope.(CardPaletteVisual) -> Unit
) {
    Beveled3DCard(
        modifier = Modifier.testTag(testTag),
        onClick = onToggle,
        contentPadding = PaddingValues(16.dp)
    ) { palette ->
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(icon, contentDescription = null, tint = palette.accentColor, modifier = Modifier.size(22.dp))
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(title, style = MaterialTheme.typography.titleMedium, color = palette.contentColor)
                    Text(subtitle, style = MaterialTheme.typography.bodySmall, color = palette.secondaryContentColor)
                }
            }
            Icon(
                imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                contentDescription = null,
                tint = palette.accentColor
            )
        }

        AnimatedVisibility(visible = expanded) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                HorizontalDivider(color = Color.White.copy(alpha = 0.2f))
                content(palette)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AppearanceAccordionContent(
    prefs: FullUserPreferences,
    repo: SettingsRepository,
    palette: CardPaletteVisual,
    onImportCustomFontClick: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val usePersian = prefs.usePersianDigits

    Text("حالت رنگ و روشنایی:", style = MaterialTheme.typography.labelLarge, color = palette.accentColor)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        ThemeMode.entries.forEach { mode ->
            FilterChip(
                selected = prefs.themeMode == mode,
                onClick = { scope.launch { repo.setThemeMode(mode) } },
                label = { Text(mode.persianLabel) }
            )
        }
    }

    Text("سبک ۵گانه کادرهای سه‌بعدی:", style = MaterialTheme.typography.labelLarge, color = palette.accentColor)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        CardStyle.entries.forEach { style ->
            FilterChip(
                selected = prefs.cardStyle == style,
                onClick = { scope.launch { repo.setCardStyle(style) } },
                label = { Text(style.persianLabel) }
            )
        }
    }

    Text("پالت ۱۱ رنگه + انتخاب‌گر رنگ دلخواه:", style = MaterialTheme.typography.labelLarge, color = palette.accentColor)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        ColorPalette.entries.forEach { cp ->
            val selected = prefs.colorPalette == cp
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(if (cp == ColorPalette.CUSTOM) Color(prefs.customAccentArgb.toInt()) else cp.primary)
                    .border(
                        width = if (selected) 3.dp else 1.dp,
                        color = if (selected) Color(0xFFFBBF24) else Color.White.copy(alpha = 0.5f),
                        shape = CircleShape
                    )
                    .clickable { scope.launch { repo.setColorPalette(cp) } }
            )
        }
    }

    // Custom live RGB color sliders when CUSTOM is selected (or tap to customize)
    var showCustomSliders by remember { mutableStateOf(prefs.colorPalette == ColorPalette.CUSTOM) }
    if (showCustomSliders || prefs.colorPalette == ColorPalette.CUSTOM) {
        val currentColor = Color(prefs.customAccentArgb.toInt())
        var r by remember(prefs.customAccentArgb) { mutableFloatStateOf(currentColor.red) }
        var g by remember(prefs.customAccentArgb) { mutableFloatStateOf(currentColor.green) }
        var b by remember(prefs.customAccentArgb) { mutableFloatStateOf(currentColor.blue) }
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("تنظیم زنده رنگ دلخواه (RGB):", style = MaterialTheme.typography.labelSmall, color = palette.secondaryContentColor)
            Slider(
                value = r,
                onValueChange = {
                    r = it
                    scope.launch { repo.setCustomAccentArgb(Color(r, g, b, 1f).toArgb().toLong() and 0xFFFFFFFFL) }
                },
                colors = SliderDefaults.colors(thumbColor = Color.Red, activeTrackColor = Color.Red)
            )
            Slider(
                value = g,
                onValueChange = {
                    g = it
                    scope.launch { repo.setCustomAccentArgb(Color(r, g, b, 1f).toArgb().toLong() and 0xFFFFFFFFL) }
                },
                colors = SliderDefaults.colors(thumbColor = Color.Green, activeTrackColor = Color.Green)
            )
            Slider(
                value = b,
                onValueChange = {
                    b = it
                    scope.launch { repo.setCustomAccentArgb(Color(r, g, b, 1f).toArgb().toLong() and 0xFFFFFFFFL) }
                },
                colors = SliderDefaults.colors(thumbColor = Color(0xFF38BDF8), activeTrackColor = Color(0xFF38BDF8))
            )
        }
    } else {
        OutlinedButton(
            onClick = {
                showCustomSliders = true
                scope.launch { repo.setColorPalette(ColorPalette.CUSTOM) }
            },
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.contentColor)
        ) {
            Icon(Icons.Rounded.Palette, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("انتخاب رنگ دلخواه زنده")
        }
    }

    Text("شکل گوشه کارت‌ها:", style = MaterialTheme.typography.labelLarge, color = palette.accentColor)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        CornerStyle.entries.forEach { corner ->
            FilterChip(
                selected = prefs.cornerStyle == corner,
                onClick = { scope.launch { repo.setCornerStyle(corner) } },
                label = { Text(corner.persianLabel) }
            )
        }
    }

    Text("پکیج ۶گانه محیط و آب‌وهوای زنده:", style = MaterialTheme.typography.labelLarge, color = palette.accentColor)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        WeatherEnvironment.entries.forEach { env ->
            FilterChip(
                selected = prefs.weatherEnvironment == env,
                onClick = { scope.launch { repo.setWeatherEnvironment(env) } },
                label = { Text(env.persianLabel) }
            )
        }
    }

    Text("فونت برنامه (۶ فونت آماده + دلخواه):", style = MaterialTheme.typography.labelLarge, color = palette.accentColor)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        AppFontChoice.entries.forEach { font ->
            FilterChip(
                selected = prefs.fontChoice == font,
                onClick = { scope.launch { repo.setFontChoice(font) } },
                label = { Text(font.persianLabel) }
            )
        }
    }

    OutlinedButton(
        onClick = onImportCustomFontClick,
        modifier = Modifier.fillMaxWidth(),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.contentColor)
    ) {
        Icon(Icons.Rounded.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text("وارد کردن فونت دلخواه (.ttf / .otf) از گوشی")
    }

    Column {
        Text(
            text = "اندازه متن برنامه: ${LocalizationHelper.formatNumber((prefs.fontScale * 100).roundToInt(), usePersian)}٪",
            style = MaterialTheme.typography.labelLarge,
            color = palette.accentColor
        )
        Slider(
            value = prefs.fontScale,
            onValueChange = { scope.launch { repo.setFontScale(it) } },
            valueRange = 0.85f..1.25f,
            steps = 7
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SoundAndMusicAccordionContent(
    prefs: FullUserPreferences,
    repo: SettingsRepository,
    palette: CardPaletteVisual
) {
    val scope = rememberCoroutineScope()
    val usePersian = prefs.usePersianDigits

    SettingsSwitchRow("افکت‌های صوتی (SFX)", "صدای کلیک، تکمیل هدف و دریافت سکه", prefs.soundEnabled) {
        scope.launch { repo.setSoundEnabled(it) }
    }
    SettingsSwitchRow("موسیقی تمرکز در پس‌زمینه", "پخش نوای ملایم حین مدیریت اهداف", prefs.musicEnabled) {
        scope.launch { repo.setMusicEnabled(it) }
    }
    SettingsSwitchRow("لرزش لمسی (Haptics)", "بازخورد فیزیکی هنگام فشردن کادرهای سه‌بعدی", prefs.hapticsEnabled) {
        scope.launch { repo.setHapticsEnabled(it) }
    }

    // Quick Mute / Unmute + always-accessible 0-100% sliders with live drag preview
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        OutlinedButton(
            onClick = {
                scope.launch {
                    repo.setSfxVolume(0f)
                    repo.setMusicVolume(0f)
                }
            },
            modifier = Modifier.weight(1f),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.contentColor)
        ) {
            Icon(Icons.Rounded.VolumeOff, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("بی‌صدا سریع")
        }
        OutlinedButton(
            onClick = {
                scope.launch {
                    repo.setSfxVolume(0.85f)
                    repo.setMusicVolume(0.55f)
                    SoundEffectsEngine.previewVolumeChange(0.85f, prefs.sfxPack)
                }
            },
            modifier = Modifier.weight(1f),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.contentColor)
        ) {
            Icon(Icons.Rounded.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("وصل صدا")
        }
    }

    Column {
        Text("ولوم افکت صوتی (۰ تا ۱۰۰٪): ${LocalizationHelper.formatNumber((prefs.sfxVolume * 100).roundToInt(), usePersian)}٪", style = MaterialTheme.typography.labelLarge, color = palette.accentColor)
        Slider(
            value = prefs.sfxVolume,
            onValueChange = { vol ->
                SoundEffectsEngine.previewVolumeChange(vol, prefs.sfxPack)
                scope.launch { repo.setSfxVolume(vol) }
            },
            valueRange = 0f..1f
        )
    }

    Column {
        Text("ولوم موسیقی (۰ تا ۱۰۰٪): ${LocalizationHelper.formatNumber((prefs.musicVolume * 100).roundToInt(), usePersian)}٪", style = MaterialTheme.typography.labelLarge, color = palette.accentColor)
        Slider(
            value = prefs.musicVolume,
            onValueChange = { vol -> scope.launch { repo.setMusicVolume(vol) } },
            valueRange = 0f..1f
        )
    }

    Text("ژانر و ۲۰ قطعه موسیقی (۵ ژانر × ۴ قطعه):", style = MaterialTheme.typography.labelLarge, color = palette.accentColor)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        MusicGenre.entries.forEach { genre ->
            FilterChip(
                selected = prefs.musicGenre == genre,
                onClick = { scope.launch { repo.setMusicGenre(genre) } },
                label = { Text(genre.persianLabel) }
            )
        }
    }
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        prefs.musicGenre.tracks.forEachIndexed { idx, trackName ->
            FilterChip(
                selected = prefs.musicTrackIndex == idx,
                onClick = { scope.launch { repo.setMusicTrackIndex(idx) } },
                leadingIcon = { Icon(Icons.Rounded.MusicNote, contentDescription = null, modifier = Modifier.size(14.dp)) },
                label = { Text(trackName) }
            )
        }
    }

    Text("۸ بسته افکت صوتی + تست تک‌تک افکت‌ها:", style = MaterialTheme.typography.labelLarge, color = palette.accentColor)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        SfxPack.entries.forEach { pack ->
            FilterChip(
                selected = prefs.sfxPack == pack,
                onClick = {
                    scope.launch { repo.setSfxPack(pack) }
                    SoundEffectsEngine.playEvent(SoundEvent.COIN, enabled = true, volume = prefs.sfxVolume.coerceAtLeast(0.5f), pack = pack)
                },
                label = { Text(pack.persianLabel) }
            )
        }
    }
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        SoundEvent.entries.forEach { ev ->
            OutlinedButton(
                onClick = { SoundEffectsEngine.playEvent(ev, enabled = true, volume = prefs.sfxVolume.coerceAtLeast(0.5f), pack = prefs.sfxPack) },
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.contentColor)
            ) {
                Text("تست ${ev.persianLabel}", style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SpeedBatteryAccordionContent(
    prefs: FullUserPreferences,
    repo: SettingsRepository,
    palette: CardPaletteVisual
) {
    val scope = rememberCoroutineScope()

    SettingsSwitchRow("کاشی‌ها و کادرهای سه‌بعدی", "لبه‌های برجسته، سایه پایینی و افکت فشرده‌شدن", prefs.enable3DCards) {
        scope.launch { repo.setEnable3DCards(it) }
    }
    SettingsSwitchRow("ذخیره هوشمند باتری", "کاهش خودکار ذرات آب‌وهوا و افکت‌های سنگین", prefs.batterySaver) {
        scope.launch { repo.setBatterySaver(it) }
    }

    Text("سرعت انیمیشن‌های برنامه:", style = MaterialTheme.typography.labelLarge, color = palette.accentColor)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        SpeedPreset.entries.forEach { preset ->
            FilterChip(
                selected = prefs.speedPreset == preset,
                onClick = { scope.launch { repo.setSpeedPreset(preset) } },
                leadingIcon = { Icon(Icons.Rounded.Speed, contentDescription = null, modifier = Modifier.size(14.dp)) },
                label = { Text(preset.persianLabel) }
            )
        }
    }

    Text("سطح انیمیشن‌ها (تب‌ها، پرتو پیروزی و شیمر):", style = MaterialTheme.typography.labelLarge, color = palette.accentColor)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        AnimationLevel.entries.forEach { lvl ->
            FilterChip(
                selected = prefs.animationLevel == lvl,
                onClick = { scope.launch { repo.setAnimationLevel(lvl) } },
                label = { Text(lvl.persianLabel) }
            )
        }
    }

    Text("کیفیت گرافیک پس‌زمینه:", style = MaterialTheme.typography.labelLarge, color = palette.accentColor)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        GraphicsQuality.entries.forEach { q ->
            FilterChip(
                selected = prefs.graphicsQuality == q,
                onClick = { scope.launch { repo.setGraphicsQuality(q) } },
                label = { Text(q.persianLabel) }
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiStudioAndTtsAccordionContent(
    prefs: FullUserPreferences,
    repo: SettingsRepository,
    palette: CardPaletteVisual,
    onTestVoiceClick: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val usePersian = prefs.usePersianDigits
    var openAiKeyInput by remember(prefs.openAiApiKey) { mutableStateOf(prefs.openAiApiKey) }

    Surface(
        color = Color(0x33F59E0B),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, Color(0x88FCD34D)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = if (prefs.aiProvider == AiProvider.GEMINI) {
                "وضعیت اتصال: Gemini AI Logic + App Check فعال است (در ایران برای ارتباط پایدار فیلترشکن روشن باشد)."
            } else {
                "وضعیت اتصال: حالت OpenAI ChatGPT انتخاب شده است؛ کلید API شخصی و تحریم‌شکن نیاز است."
            },
            style = MaterialTheme.typography.bodySmall,
            color = palette.contentColor,
            modifier = Modifier.padding(10.dp)
        )
    }

    Text("موتور هوش مصنوعی دوگانه:", style = MaterialTheme.typography.labelLarge, color = palette.accentColor)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        AiProvider.entries.forEach { provider ->
            FilterChip(
                selected = prefs.aiProvider == provider,
                onClick = { scope.launch { repo.setAiProvider(provider) } },
                label = { Text(provider.persianLabel) }
            )
        }
    }

    if (prefs.aiProvider == AiProvider.CHATGPT) {
        OutlinedTextField(
            value = openAiKeyInput,
            onValueChange = {
                openAiKeyInput = it
                scope.launch { repo.setOpenAiApiKey(it) }
            },
            label = { Text("کلید OpenAI API (اختیاری کاربر)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
    }

    Text("لحن ۷گانه گفتگو با مربی AI:", style = MaterialTheme.typography.labelLarge, color = palette.accentColor)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        AiTone.entries.forEach { tone ->
            FilterChip(
                selected = prefs.aiTone == tone,
                onClick = { scope.launch { repo.setAiTone(tone) } },
                label = { Text(tone.persianLabel) }
            )
        }
    }

    Text("عمق تفکر مدل:", style = MaterialTheme.typography.labelLarge, color = palette.accentColor)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        AiThinkingDepth.entries.forEach { depth ->
            FilterChip(
                selected = prefs.aiThinkingDepth == depth,
                onClick = { scope.launch { repo.setAiThinkingDepth(depth) } },
                label = { Text(depth.persianLabel) }
            )
        }
    }

    Column {
        Text("درجه خلاقیت (Temperature): ${LocalizationHelper.formatNumber((prefs.aiCreativity * 100).roundToInt(), usePersian)}٪", style = MaterialTheme.typography.labelLarge, color = palette.accentColor)
        Slider(
            value = prefs.aiCreativity,
            onValueChange = { scope.launch { repo.setAiCreativity(it) } },
            valueRange = 0.1f..1.0f
        )
    }

    HorizontalDivider(color = Color.White.copy(alpha = 0.2f))
    Text("گوینده صوتی داخلی (Cloud / Multi-Line TTS):", style = MaterialTheme.typography.labelLarge, color = palette.accentColor)

    SettingsSwitchRow("فعال‌سازی گوینده صوتی", "خواندن خلاصه اهداف و خوش‌آمدگویی صوتی هوشمند", prefs.ttsEnabled) {
        scope.launch { repo.setTtsEnabled(it) }
    }
    SettingsSwitchRow("مکث کوتاه بین خط‌ها", "در غیر این صورت خواندن پیوسته انجام می‌شود", prefs.ttsPauseBetweenLines) {
        scope.launch { repo.setTtsPauseBetweenLines(it) }
    }

    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        TtsAccent.entries.forEach { acc ->
            FilterChip(
                selected = prefs.ttsAccent == acc,
                onClick = { scope.launch { repo.setTtsAccent(acc) } },
                label = { Text(acc.persianLabel) }
            )
        }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        TtsVoiceGender.entries.forEach { gender ->
            FilterChip(
                selected = prefs.ttsGender == gender,
                onClick = { scope.launch { repo.setTtsGender(gender) } },
                label = { Text(gender.persianLabel) }
            )
        }
    }

    Column {
        Text("سرعت خواندن صدا: ${String.format(java.util.Locale.US, "%.2fx", prefs.ttsSpeed)}", style = MaterialTheme.typography.labelLarge, color = palette.accentColor)
        Slider(
            value = prefs.ttsSpeed,
            onValueChange = { scope.launch { repo.setTtsSpeed(it) } },
            valueRange = 0.6f..1.75f
        )
    }

    Button(
        onClick = onTestVoiceClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("test_tts_voice_button"),
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7))
    ) {
        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text("تست زنده صدای گوینده و خوش‌آمدگویی")
    }
}

@Composable
fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = Color.White)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Color(0xFFCBD5E1))
        }
        Spacer(modifier = Modifier.width(10.dp))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
