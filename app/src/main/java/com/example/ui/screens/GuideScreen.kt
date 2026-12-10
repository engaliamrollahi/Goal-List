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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.Beveled3DCard
import kotlinx.coroutines.launch

private enum class GuideTab(val label: String) {
    METHOD("روش کار و SMART"),
    ECONOMY("سکه، قهوه و سطح"),
    MODES("توربو و ۷ سبک"),
    TOOLS("مبدل‌ها و هوش مصنوعی")
}

private data class GuideItem(
    val title: String,
    val body: String
)

@Composable
fun GuideScreen(
    onSpeakText: (String) -> Unit,
    onAskGuideAi: suspend (String) -> String,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    var activeTab by remember { mutableStateOf(GuideTab.METHOD) }
    var question by remember { mutableStateOf("") }
    var aiAnswer by remember { mutableStateOf("") }
    var askingAi by remember { mutableStateOf(false) }

    val items = remember(activeTab) {
        when (activeTab) {
            GuideTab.METHOD -> listOf(
                GuideItem("۱. شروع سریع بدون نیاز به ورود", "به محض باز شدن برنامه می‌توانید اهداف خود را روی حافظه دستگاه (Room) ثبت کنید و در صورت تمایل بعداً از تب پروفایل به گوگل وصل شوید."),
                GuideItem("۲. روش هدف‌گذاری SMART", "هدف را دقیق بنویسید (مثلاً روزی ۲۰ صفحه کتاب)، زیرمراحل را اضافه کنید و بازه زمانی واقعی تعیین نمایید."),
                GuideItem("۳. شکستن به زیرمراحل", "با تیک زدن هر زیرمرحله روی کارت هدف، درصد پیشرفت خودکار محاسبه شده و امتیاز XP دریافت می‌کنید.")
            )
            GuideTab.ECONOMY -> listOf(
                GuideItem("۱. نوار ۴تایی بالای صفحه (HUD)", "سکه طلا، قلب انگیزه، انرژی قهوه ۱۰ واحدی و نوار پیشرفت سطح همیشه بالای صفحه قابل لمس هستند."),
                GuideItem("۲. بسته‌های روزانه و فروشگاه قلب/قهوه", "با لمس + کنار سکه، ۳ بسته روزانه (برنز +۱۵، نقره +۵۰، طلا +۱۰۰) تا نیمه‌شب قابل دریافت هستند. با سکه می‌توانید قلب یا نوشابه انرژی‌زا (+۱۵ با نوار نارنجی) بخرید."),
                GuideItem("۳. بازیابی قهوه و لول‌آپ", "انرژی قهوه به صورت افزایشی (۱ تا ۱۹ دقیقه) شارژ می‌شود و هنگام ارتقای سطح (هر ۲۰۰ XP) به طور خودکار به ۱۰ پر می‌شود.")
            )
            GuideTab.MODES -> listOf(
                GuideItem("۱. حالت تمرکز توربو ۶۰ ثانیه‌ای", "دکمه «توربو ۶۰ث» در صفحه اصلی یک تایمر یک‌دقیقه‌ای بدون حواس‌پرتی اجرا می‌کند و پس از پایان، +۲۰ سکه و +۴۰ XP هدیه می‌دهد."),
                GuideItem("۲. دکمه قرعه هوشمند", "اگر نمی‌دانید از کدام هدف شروع کنید، دکمه «قرعه» به صورت تصادفی یک هدف ناتمام را انتخاب و به شما یادآوری می‌کند."),
                GuideItem("۳. پشتیبانی ۳ زبانه و لحن", "در تنظیمات می‌توانید رابط برنامه را بین فارسی رسمی، فارسی خودمونی (صمیمی و طنز) و انگلیسی تغییر دهید.")
            )
            GuideTab.TOOLS -> listOf(
                GuideItem("۱. بانک الگوها و مبدل‌های هوشمند", "در تب «الگوها» ده‌ها الگوی هدف آماده به فارسی، انگلیسی و فینگلیش به همراه مبدل فینگلیش، اصلاح کیبورد و متن وارانه قرار دارد."),
                GuideItem("۲. استودیو هوش مصنوعی دوگانه (Gemini + ChatGPT)", "پیشنهاد خودکار زیرمراحل، تحلیل کارنامه، مربی گفتگو و خلاصه‌ساز تغییرات نسخه با ۷ لحن گفتگو در تنظیمات قابل شخصی‌سازی هستند."),
                GuideItem("۳. گوینده صوتی داخلی (TTS)", "می‌توانید خلاصه اهداف و راهنما را با صدای خانم یا آقا، سرعت قابل تنظیم و لهجه دلخواه به صورت صوتی بشنوید.")
            )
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
                                Text(stringResource(R.string.guide_subtitle), style = MaterialTheme.typography.bodySmall, color = palette.secondaryContentColor)
                            }
                        }
                        IconButton(onClick = { onSpeakText(items.joinToString("\n") { "${it.title}: ${it.body}" }) }) {
                            Icon(Icons.Rounded.VolumeUp, contentDescription = "خواندن صوتی راهنما", tint = palette.accentColor)
                        }
                    }
                }
            }

            item(key = "guide_tabs") {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(GuideTab.entries, key = { it.name }) { tab ->
                        FilterChip(
                            selected = activeTab == tab,
                            onClick = { activeTab = tab },
                            label = { Text(tab.label) },
                            modifier = Modifier.testTag("guide_tab_${tab.name.lowercase()}")
                        )
                    }
                }
            }

            items(items, key = { it.title }) { item ->
                Beveled3DCard(contentPadding = PaddingValues(15.dp)) { palette ->
                    Text(item.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = palette.accentColor)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(item.body, style = MaterialTheme.typography.bodyMedium, color = palette.contentColor)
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
