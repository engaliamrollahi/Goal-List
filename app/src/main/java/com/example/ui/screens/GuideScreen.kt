package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.Beveled3DCard
import kotlinx.coroutines.launch

private data class GuideItem(
    val title: String,
    val body: String
)

private data class GuideSectionGroup(
    val key: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val items: List<GuideItem>
)

@Composable
fun GuideScreen(
    onSpeakText: (String) -> Unit,
    onAskGuideAi: suspend (String) -> String,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    var expandedKey by remember { mutableStateOf("method") }
    var question by remember { mutableStateOf("") }
    var aiAnswer by remember { mutableStateOf("") }
    var askingAi by remember { mutableStateOf(false) }

    val sections = remember {
        listOf(
            GuideSectionGroup(
                key = "method",
                title = "روش کار، دسته‌بندی و SMART",
                subtitle = "شروع آفلاین، ساختار منوی اصلی یکپارچه و چک‌لیست زیرمراحل",
                icon = Icons.Rounded.Flag,
                items = listOf(
                    GuideItem("۱. منوی اصلی یکپارچه بدون نوار تب پایین", "در نسخه ۳ تمام بخش‌ها (الگوها، آمار، پروفایل، راهنما، تنظیمات و درباره) مستقیماً در منوی اصلی صفحه خانه قرار دارند تا محیط برنامه خلوت و مرتب باشد."),
                    GuideItem("۲. شروع سریع بدون نیاز به ورود", "به محض باز شدن برنامه می‌توانید اهداف خود را روی حافظه دستگاه (Room) ثبت کنید و در صورت تمایل بعداً از بخش پروفایل به گوگل وصل شوید."),
                    GuideItem("۳. خرد کردن هدف به زیرمراحل و کدگذاری رنگی", "روی هر کارت هدف بزنید تا زیرمراحل باز شود؛ با چک‌باکس هر گام پیشرفت خودکار محاسبه می‌شود و با برچسب‌های سفارشی (#روزانه، #پروژه) و رنگ اختصاصی مرتب می‌ماند.")
                )
            ),
            GuideSectionGroup(
                key = "economy",
                title = "سکه، قهوه، استریک و سطح (XP)",
                subtitle = "داشبورد نمودارها، بسته‌های روزانه و انگیزش مداوم",
                icon = Icons.Rounded.Savings,
                items = listOf(
                    GuideItem("۱. داشبورد آمار، نمودارها و استریک", "از منوی اصلی یا آیکون نمودار بالای صفحه، دایره نرخ تکمیل، نمودار روند ۷ و ۱۴ روزه، نقشه حرارتی فعالیت و نمودار تفکیکی دسته‌ها را ببینید."),
                    GuideItem("۲. بسته‌های روزانه و فروشگاه قلب/قهوه", "با لمس + کنار سکه، ۳ بسته روزانه (برنز +۱۵، نقره +۵۰، طلا +۱۰۰) تا نیمه‌شب قابل دریافت هستند. با سکه می‌توانید قلب یا نوشابه انرژی‌زا (+۱۵ با نوار نارنجی) بخرید."),
                    GuideItem("۳. استریک روزانه و لول‌آپ", "تکمیل هر هدف یا زیرمرحله استریک روزانه شما را افزایش می‌دهد و با هر ۲۰۰ XP به سطح بالاتر می‌روید.")
                )
            ),
            GuideSectionGroup(
                key = "modes",
                title = "توربو ۶۰ ثانیه‌ای، فیلترها و زبان",
                subtitle = "تمرکز سریع، قرعه هوشمند و پشتیبانی ۳ زبانه",
                icon = Icons.Rounded.Bolt,
                items = listOf(
                    GuideItem("۱. حالت تمرکز توربو ۶۰ ثانیه‌ای", "دکمه «توربو» در صفحه اصلی یک تایمر یک‌دقیقه‌ای بدون حواس‌پرتی اجرا می‌کند و پس از پایان، +۲۰ سکه و +۴۰ XP هدیه می‌دهد."),
                    GuideItem("۲. فیلتر برچسب‌ها و دکمه قرعه هوشمند", "علاوه بر دسته‌بندی‌ها، از نوار برچسب‌ها برای فیلتر فوری استفاده کنید یا با دکمه «قرعه» یک هدف تصادفی برای شروع سریع انتخاب کنید."),
                    GuideItem("۳. پشتیبانی ۳ زبانه و لحن", "در بخش تنظیمات ← «زبان، لحن و قوانین نمایش لیست» می‌توانید رابط را بین فارسی رسمی، خودمونی و انگلیسی تغییر دهید.")
                )
            ),
            GuideSectionGroup(
                key = "tools",
                title = "الگوها، مبدل‌ها، هوش مصنوعی و TTS",
                subtitle = "ابزارهای آماده، Gemini + ChatGPT و گوینده صوتی داخلی",
                icon = Icons.Rounded.AutoFixHigh,
                items = listOf(
                    GuideItem("۱. بانک الگوها و مبدل‌های هوشمند", "از منوی اصلی وارد بخش «الگوها و مبدل‌ها» شوید تا ده‌ها الگوی هدف آماده و مبدل فینگلیش، اصلاح کیبورد و متن وارانه را یکجا داشته باشید."),
                    GuideItem("۲. استودیو هوش مصنوعی دوگانه (Gemini + ChatGPT)", "پیشنهاد خودکار زیرمراحل، تحلیل کارنامه، مربی گفتگو و خلاصه‌ساز تغییرات نسخه با ۷ لحن گفتگو در تنظیمات قابل شخصی‌سازی هستند."),
                    GuideItem("۳. گوینده صوتی داخلی (TTS)", "می‌توانید خلاصه اهداف و راهنما را با صدای خانم یا آقا، سرعت قابل تنظیم و لهجه دلخواه به صورت صوتی بشنوید.")
                )
            )
        )
    }

    val activeItems = sections.firstOrNull { it.key == expandedKey }?.items ?: sections.first().items

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 780.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "guide_header") {
                Beveled3DCard(enableShimmer = true) { palette ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Rounded.Lightbulb, contentDescription = null, tint = palette.accentColor)
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(stringResource(R.string.guide_title), style = MaterialTheme.typography.titleLarge, color = palette.contentColor)
                                Text("${stringResource(R.string.guide_subtitle)} • ${stringResource(R.string.version_label)}", style = MaterialTheme.typography.bodySmall, color = palette.secondaryContentColor)
                            }
                        }
                        IconButton(onClick = { onSpeakText(activeItems.joinToString("\n") { "${it.title}: ${it.body}" }) }) {
                            Icon(Icons.Rounded.VolumeUp, contentDescription = "خواندن صوتی راهنما", tint = palette.accentColor)
                        }
                    }
                }
            }

            sections.forEach { section ->
                item(key = "guide_section_${section.key}") {
                    AccordionSettingsCard(
                        title = section.title,
                        subtitle = section.subtitle,
                        icon = section.icon,
                        expanded = expandedKey == section.key,
                        onToggle = { expandedKey = if (expandedKey == section.key) "" else section.key },
                        testTag = "guide_section_${section.key}"
                    ) { palette ->
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            section.items.forEach { item ->
                                Surface(
                                    color = Color.Black.copy(alpha = 0.22f),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(11.dp)) {
                                        Text(item.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = palette.accentColor)
                                        Spacer(modifier = Modifier.height(3.dp))
                                        Text(item.body, style = MaterialTheme.typography.bodySmall, color = palette.contentColor)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item(key = "guide_ai_qa") {
                Beveled3DCard(contentPadding = PaddingValues(16.dp)) { palette ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = palette.accentColor)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("دستیار پرسش‌وپاسخ راهنما (AI)", style = MaterialTheme.typography.titleMedium, color = palette.contentColor)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = question,
                            onValueChange = { question = it },
                            placeholder = { Text("سؤال خود درباره نحوه کار با برنامه بپرسید…") },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("guide_ai_input")
                        )
                        FilledIconButton(
                            onClick = {
                                val clean = question.trim()
                                if (clean.isNotEmpty() && !askingAi) {
                                    askingAi = true
                                    scope.launch {
                                        aiAnswer = try {
                                            onAskGuideAi("کاربر در بخش راهنمای اپلیکیشن «لیست اهداف» این سؤال را پرسیده است؛ کوتاه و دقیق پاسخ بده: $clean")
                                        } catch (e: Exception) {
                                            e.localizedMessage ?: "خطا در دریافت پاسخ هوش مصنوعی"
                                        } finally {
                                            askingAi = false
                                        }
                                    }
                                }
                            },
                            enabled = question.isNotBlank() && !askingAi,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("guide_ai_send")
                        ) {
                            if (askingAi) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = Color.White)
                            } else {
                                Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "پرسیدن از هوش مصنوعی")
                            }
                        }
                    }
                    if (aiAnswer.isNotBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            color = Color.Black.copy(alpha = 0.25f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(aiAnswer, style = MaterialTheme.typography.bodySmall, color = palette.contentColor, modifier = Modifier.padding(12.dp))
                        }
                    }
                }
            }
        }
    }
}
