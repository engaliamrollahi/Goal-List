package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Help
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.R
import com.example.data.SettingsRepository
import com.example.model.AppLanguageTone
import com.example.model.FullUserPreferences
import com.example.model.GoalSortOrder
import com.example.ui.components.Beveled3DCard
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    preferences: FullUserPreferences,
    settingsRepository: SettingsRepository,
    isSignedIn: Boolean,
    userDisplayName: String?,
    onOpenProfileClick: () -> Unit,
    onOpenGuideClick: () -> Unit = {},
    onOpenAboutClick: () -> Unit = {},
    onTestTtsVoice: () -> Unit,
    onShareAppClick: () -> Unit,
    onNotify: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var expandedSection by remember { mutableStateOf("appearance") }

    val customFontLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val path = withContext(Dispatchers.IO) {
                    try {
                        val dest = File(context.filesDir, "user_custom_font.ttf")
                        context.contentResolver.openInputStream(uri)?.use { input ->
                            FileOutputStream(dest).use { out -> input.copyTo(out) }
                        }
                        dest.absolutePath
                    } catch (_: Exception) {
                        ""
                    }
                }
                if (path.isNotBlank()) {
                    settingsRepository.setCustomFontPath(path)
                    onNotify("فونت دلخواه با موفقیت نصب و فعال شد!")
                }
            }
        }
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 780.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Live Status Summary Strip
            item(key = "settings_summary_strip") {
                Beveled3DCard(enableShimmer = true, contentPadding = PaddingValues(14.dp)) { palette ->
                    Text("استودیو تنظیمات و شخصی‌سازی", style = MaterialTheme.typography.titleLarge, color = palette.contentColor)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "همه تنظیمات به صورت دسته‌بندی‌شده و بدون تب اضافه در بخش اختصاصی خودشان قرار دارند.",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.secondaryContentColor
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        StatusChipPill("نسخه: ${BuildConfig.VERSION_NAME} (ساخت ${BuildConfig.VERSION_CODE})")
                        StatusChipPill("پالت: ${preferences.colorPalette.persianLabel}")
                        StatusChipPill("کادر: ${preferences.cardStyle.persianLabel}")
                        StatusChipPill("محیط: ${preferences.weatherEnvironment.persianLabel}")
                        StatusChipPill("هوش مصنوعی: ${preferences.aiProvider.name}")
                        StatusChipPill("زبان: ${preferences.languageTone.label}")
                    }
                }
            }

            item(key = "acc_appearance") {
                AccordionSettingsCard(
                    title = "ظاهر، رنگ‌بندی و فونت",
                    subtitle = "۱۱ پالت رنگی، ۵ مدل کادر سه‌بعدی، ۶ آب‌وهوای زنده و ۶+۱ فونت",
                    icon = Icons.Rounded.Palette,
                    expanded = expandedSection == "appearance",
                    onToggle = { expandedSection = if (expandedSection == "appearance") "" else "appearance" },
                    testTag = "settings_acc_appearance"
                ) { palette ->
                    AppearanceAccordionContent(
                        prefs = preferences,
                        repo = settingsRepository,
                        palette = palette,
                        onImportCustomFontClick = {
                            customFontLauncher.launch(arrayOf("font/ttf", "font/otf", "application/octet-stream", "*/*"))
                        }
                    )
                }
            }

            item(key = "acc_sound") {
                AccordionSettingsCard(
                    title = "صدا، موسیقی و لرزش",
                    subtitle = "۲۰ قطعه موسیقی، ۸ بسته افکت صوتی و اسلایدرهای زنده ۰ تا ۱۰۰٪",
                    icon = Icons.Rounded.MusicNote,
                    expanded = expandedSection == "sound",
                    onToggle = { expandedSection = if (expandedSection == "sound") "" else "sound" },
                    testTag = "settings_acc_sound"
                ) { palette ->
                    SoundAndMusicAccordionContent(prefs = preferences, repo = settingsRepository, palette = palette)
                }
            }

            item(key = "acc_speed") {
                AccordionSettingsCard(
                    title = "سرعت، باتری و حرکت",
                    subtitle = "حالت سه‌بعدی، سرعت عادی/سریع/توربو، کیفیت گرافیک و ذخیره باتری",
                    icon = Icons.Rounded.Speed,
                    expanded = expandedSection == "speed",
                    onToggle = { expandedSection = if (expandedSection == "speed") "" else "speed" },
                    testTag = "settings_acc_speed"
                ) { palette ->
                    SpeedBatteryAccordionContent(prefs = preferences, repo = settingsRepository, palette = palette)
                }
            }

            item(key = "acc_ai") {
                AccordionSettingsCard(
                    title = "استودیو هوش مصنوعی دوگانه و گوینده صوتی",
                    subtitle = "Gemini + ChatGPT، ۷ لحن گفتگو، عمق تفکر و TTS داخلی",
                    icon = Icons.Rounded.AutoAwesome,
                    expanded = expandedSection == "ai",
                    onToggle = { expandedSection = if (expandedSection == "ai") "" else "ai" },
                    testTag = "settings_acc_ai"
                ) { palette ->
                    AiStudioAndTtsAccordionContent(
                        prefs = preferences,
                        repo = settingsRepository,
                        palette = palette,
                        onTestVoiceClick = onTestTtsVoice
                    )
                }
            }

            item(key = "acc_rules") {
                AccordionSettingsCard(
                    title = "زبان، لحن و قوانین نمایش لیست",
                    subtitle = "فارسی رسمی / خودمونی / English، اعداد محلی، کد رنگ و مرتب‌سازی",
                    icon = Icons.Rounded.Language,
                    expanded = expandedSection == "rules",
                    onToggle = { expandedSection = if (expandedSection == "rules") "" else "rules" },
                    testTag = "settings_acc_rules"
                ) { palette ->
                    Text("زبان و لحن رابط کاربری:", style = MaterialTheme.typography.labelLarge, color = palette.accentColor)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        AppLanguageTone.entries.forEach { tone ->
                            FilterChip(
                                selected = preferences.languageTone == tone,
                                onClick = { scope.launch { settingsRepository.setLanguageTone(tone) } },
                                label = { Text(tone.label) }
                            )
                        }
                    }

                    SettingsSwitchRow("نمایش اعداد فارسی", "در غیر این صورت اعداد انگلیسی نمایش داده می‌شوند", preferences.usePersianDigits) {
                        scope.launch { settingsRepository.setUsePersianDigits(it) }
                    }
                    SettingsSwitchRow(stringResource(R.string.settings_show_completed), stringResource(R.string.settings_show_completed_desc), preferences.showCompletedGoals) {
                        scope.launch { settingsRepository.setShowCompletedGoals(it) }
                    }
                    SettingsSwitchRow(stringResource(R.string.settings_show_banner), stringResource(R.string.settings_show_banner_desc), preferences.showMotivationalBanner) {
                        scope.launch { settingsRepository.setShowMotivationalBanner(it) }
                    }
                    SettingsSwitchRow("کدگذاری رنگی و نوار رنگ روی کارت‌ها", "نمایش نوار و برچسب رنگی هر دسته یا رنگ انتخابی روی کارت هدف", preferences.showCategoryColorCoding) {
                        scope.launch { settingsRepository.setShowCategoryColorCoding(it) }
                    }
                    SettingsSwitchRow("نمایش نشانگر استریک در صفحه اهداف", "نمایش روزهای متوالی فعالیت در بنر بالای صفحه اهداف", preferences.showStreakWidget) {
                        scope.launch { settingsRepository.setShowStreakWidget(it) }
                    }

                    Text(stringResource(R.string.settings_sort_label), style = MaterialTheme.typography.labelLarge, color = palette.accentColor)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        GoalSortOrder.entries.forEach { order ->
                            FilterChip(
                                selected = preferences.sortOrder == order,
                                onClick = { scope.launch { settingsRepository.setSortOrder(order) } },
                                label = { Text(order.persianLabel) }
                            )
                        }
                    }
                }
            }

            item(key = "acc_share") {
                AccordionSettingsCard(
                    title = "حساب پروفایل، اشتراک‌گذاری و بازنشانی",
                    subtitle = if (isSignedIn) "متصل با حساب ${userDisplayName.orEmpty()}" else "حالت مهمان آفلاین • ارسال سریع برنامه",
                    icon = Icons.Rounded.Person,
                    expanded = expandedSection == "share",
                    onToggle = { expandedSection = if (expandedSection == "share") "" else "share" },
                    testTag = "settings_acc_share"
                ) { palette ->
                    OutlinedButton(
                        onClick = onOpenProfileClick,
                        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.contentColor)
                    ) {
                        Icon(Icons.Rounded.Person, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.settings_manage_in_profile))
                    }

                    OutlinedButton(
                        onClick = onShareAppClick,
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("share_app_button"),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.contentColor)
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("اشتراک‌گذاری برنامه با دوستان (Quick Share)")
                    }

                    OutlinedButton(
                        onClick = {
                            scope.launch {
                                settingsRepository.resetDisplayAndAudioDefaults()
                                onNotify("تنظیمات ظاهر و صدا به پیش‌فرض بازگشت.")
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("reset_settings_button"),
                        border = BorderStroke(1.dp, Color(0xFFFCA5A5)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFFCA5A5))
                    ) {
                        Icon(Icons.Rounded.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("بازنشانی تنظیمات ظاهر و صدا به پیش‌فرض")
                    }
                }
            }

            item(key = "acc_info") {
                AccordionSettingsCard(
                    title = "راهنما، درباره برنامه و نسخه",
                    subtitle = "نسخه ${BuildConfig.VERSION_NAME} (ساخت ${BuildConfig.VERSION_CODE}) • دسترسی مستقیم به راهنما و معرفی",
                    icon = Icons.Rounded.Info,
                    expanded = expandedSection == "info",
                    onToggle = { expandedSection = if (expandedSection == "info") "" else "info" },
                    testTag = "settings_acc_info"
                ) { palette ->
                    OutlinedButton(
                        onClick = onOpenGuideClick,
                        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.contentColor)
                    ) {
                        Icon(Icons.Rounded.Help, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("باز کردن راهنمای جامع برنامه")
                    }

                    OutlinedButton(
                        onClick = onOpenAboutClick,
                        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.contentColor)
                    ) {
                        Icon(Icons.Rounded.Info, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("درباره لیست اهداف، کد جایزه و تاریخچه تغییرات")
                    }

                    Text(
                        text = "${stringResource(R.string.app_name)} • نسخه ${BuildConfig.VERSION_NAME} (کد ${BuildConfig.VERSION_CODE}) • ${BuildConfig.APPLICATION_ID}",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.secondaryContentColor
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusChipPill(text: String) {
    Surface(color = Color.Black.copy(alpha = 0.25f), shape = RoundedCornerShape(50)) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFFE0F2FE),
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
        )
    }
}
