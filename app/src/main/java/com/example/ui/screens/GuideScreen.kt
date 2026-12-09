package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LowPriority
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R

private data class GuideTopic(
    val title: String,
    val summary: String,
    val steps: List<String>,
    val icon: ImageVector
)

@Composable
fun GuideScreen(modifier: Modifier = Modifier) {
    val topics = remember {
        listOf(
            GuideTopic(
                title = "۱. نگارش هدف هوشمند (روش SMART)",
                summary = "هدف‌هایی که دقیق و قابل اندازه‌گیری باشند، شانس موفقیت بسیار بالاتری دارند.",
                steps = listOf(
                    "مشخص (Specific): به جای «ورزش کنم»، بنویسید «هفته‌ای ۳ جلسه دویدن ۳۰ دقیقه‌ای».",
                    "قابل اندازه‌گیری (Measurable): پیشرفت را با درصد یا تعداد زیرمراحل مشخص کنید.",
                    "زمان‌دار (Time-bound): در فیلد بازه زمانی، تاریخ مشخصی مانند «پایان پاییز» ثبت کنید."
                ),
                icon = Icons.Rounded.Flag
            ),
            GuideTopic(
                title = "۲. شکستن هدف به زیرمراحل (Milestones)",
                summary = "اهداف بزرگ وقتی به گام‌های کوچک تقسیم شوند، دیگر ترسناک نیستند.",
                steps = listOf(
                    "در فرم ساخت یا ویرایش هدف می‌توانید تا ۱۲ زیرمرحله کوتاه اضافه کنید.",
                    "با تیک زدن هر زیرمرحله روی کارت هدف، درصد پیشرفت به صورت خودکار محاسبه و به‌روز می‌شود.",
                    "وقتی همه زیرمراحل تکمیل شوند، وضعیت هدف به صورت خودکار «تکمیل‌شده» می‌شود."
                ),
                icon = Icons.Rounded.Layers
            ),
            GuideTopic(
                title = "۳. دسته‌بندی و اولویت‌بندی هوشمند",
                summary = "تمرکز روی ۲ یا ۳ هدف فوری، بهره‌وری شما را چند برابر می‌کند.",
                steps = listOf(
                    "از شش دسته شخصی، شغلی، سلامتی، یادگیری، مالی و خلاقیت برای تفکیک زندگی خود استفاده کنید.",
                    "اولویت «فوری» را برای اهداف حیاتی این هفته یا ماه نگه دارید.",
                    "با چیپ‌های بالای صفحه اهداف می‌توانید سریع بین دسته‌ها و وضعیت‌ها فیلتر کنید."
                ),
                icon = Icons.Rounded.LowPriority
            ),
            GuideTopic(
                title = "۴. استفاده بدون نیاز به ورود و همگام‌سازی در پروفایل",
                summary = "برنامه بلافاصله باز می‌شود؛ ورود به گوگل کاملاً اختیاری و در تب پروفایل است.",
                steps = listOf(
                    "در حالت مهمان تمام اهداف شما به صورت امن و آفلاین روی حافظه دستگاه (Room) ذخیره می‌شوند.",
                    "هر زمان بخواهید می‌توانید از تب «پروفایل» یا آیکون بالای صفحه وارد حساب گوگل شوید.",
                    "با ورود به حساب گوگل، تمام اهداف محلی به صورت خودکار به فضای ابری اختصاصی منتقل و همگام می‌شوند.",
                    "برنامه لیست اهداف کاملاً مستقل از اسم فامیل است و پروفایل هر برنامه جداگانه نگهداری می‌شود."
                ),
                icon = Icons.Rounded.CloudSync
            ),
            GuideTopic(
                title = "۵. نکات طلایی نسخه ۱.۴ برای استمرار",
                summary = "عادت‌های کوچک روزانه، موتور محرک دستیابی به اهداف بلندمدت هستند.",
                steps = listOf(
                    "هفته‌ای یک‌بار در تب «اهداف» مرور کنید و در تب «پروفایل» آمار کل پیشرفت خود را ببینید.",
                    "در تب «تنظیمات» می‌توانید حالت شب، ترتیب مرتب‌سازی و نمایش اهداف تکمیل‌شده را شخصی‌سازی کنید.",
                    "اگر هدفی سنگین شد، به جای حذف آن، زیرمراحل جدید و ساده‌تری برایش تعریف کنید."
                ),
                icon = Icons.Rounded.AutoAwesome
            ),
            GuideTopic(
                title = "۶. مربی هوشمند Gemini و طراحی خودکار گام‌ها",
                summary = "با کمک هوش مصنوعی، اهداف مبهم را در چند ثانیه به نقشه راه دقیق تبدیل کنید.",
                steps = listOf(
                    "در فرم ساخت یا ویرایش هدف، عنوان را بنویسید و دکمه «پیشنهاد گام‌ها با هوش مصنوعی» را بزنید تا زیرمراحل و زمان‌بندی پیشنهادی ساخته شود.",
                    "در بالای صفحه اهداف، دکمه «مربی هوشمند Gemini» را بزنید تا لیست اهداف شما تحلیل شود و اولویت‌های هفته را دریافت کنید.",
                    "می‌توانید به صورت زنده با مربی هوشمند گفتگو کنید و برای غلبه بر اهمال‌کاری یا برنامه‌ریزی روزانه راهنمایی بگیرید."
                ),
                icon = Icons.Rounded.AutoAwesome
            )
        )
    }

    var expandedIndex by remember { mutableIntStateOf(0) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "guide_header") {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.primary,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Lightbulb,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = stringResource(R.string.guide_title),
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = stringResource(R.string.guide_subtitle),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
            }

            itemsIndexed(topics, key = { index, _ -> index }) { index, topic ->
                val isExpanded = expandedIndex == index
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("guide_topic_card_$index"),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(
                        1.dp,
                        if (isExpanded) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                        else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { expandedIndex = if (isExpanded) -1 else index }
                            .minimumInteractiveComponentSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = topic.icon,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = topic.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = topic.summary,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(
                                imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }

                        AnimatedVisibility(visible = isExpanded) {
                            Column(
                                modifier = Modifier.padding(top = 6.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                topic.steps.forEach { step ->
                                    Surface(
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = "• $step",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.padding(12.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
