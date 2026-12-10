package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.rounded.AddTask
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.GoalCategory
import com.example.model.GoalPriority
import com.example.ui.components.Beveled3DCard
import com.example.ui.theme.LocalAppPreferences
import com.example.util.LocalizationHelper

data class GoalTemplateItem(
    val id: String,
    val titleFa: String,
    val titleEn: String,
    val finglishHint: String,
    val description: String,
    val category: GoalCategory,
    val priority: GoalPriority,
    val targetDateLabel: String,
    val milestones: List<String>
)

private val builtInGoalTemplates = listOf(
    GoalTemplateItem(
        id = "tpl_reading",
        titleFa = "مطالعه ۱۲ کتاب کاربردی در سال",
        titleEn = "Read 12 Practical Books This Year",
        finglishHint = "motale 12 ketab karbordi",
        description = "روزی ۲۰ دقیقه مطالعه مستمر قبل از خواب برای رشد فردی و تمرکز.",
        category = GoalCategory.LEARNING,
        priority = GoalPriority.MEDIUM,
        targetDateLabel = "پایان سال",
        milestones = listOf("انتخاب ۶ کتاب اول سال", "مطالعه روزی ۲۰ صفحه", "خلاصه‌نویسی نکات هر کتاب", "پایان کتاب دوازدهم")
    ),
    GoalTemplateItem(
        id = "tpl_fitness",
        titleFa = "ورزش منظم ۳ جلسه در هفته",
        titleEn = "Workout 3 Times Every Week",
        finglishHint = "varzesh monazam haftegi",
        description = "افزایش انرژی روزانه، سلامت قلب و بهبود کیفیت خواب.",
        category = GoalCategory.HEALTH,
        priority = GoalPriority.HIGH,
        targetDateLabel = "تا ۹۰ روز آینده",
        milestones = listOf("تعیین روزهای تمرین (شنبه، دوشنبه، چهارشنبه)", "آماده‌سازی لباس و برنامه گرم‌کردن", "تکمیل ۴ هفته بدون وقفه", "ثبت رکورد استقامت جدید")
    ),
    GoalTemplateItem(
        id = "tpl_kotlin",
        titleFa = "ساخت و انتشار اپلیکیشن اندروید با Kotlin",
        titleEn = "Build & Publish an Android App with Kotlin",
        finglishHint = "sakht app android ba kotlin",
        description = "تسلط بر Jetpack Compose، معماری MVVM و انتشار در گوگل‌پلی.",
        category = GoalCategory.CAREER,
        priority = GoalPriority.HIGH,
        targetDateLabel = "پایان این فصل",
        milestones = listOf("طراحی UI/UX اولیه", "پیاده‌سازی DataStore و دیتابیس", "اضافه کردن هوش مصنوعی و تست واحد", "تولید فایل AAB و انتشار")
    ),
    GoalTemplateItem(
        id = "tpl_english",
        titleFa = "رسیدن به مکالمه روان انگلیسی",
        titleEn = "Reach Fluent Daily English Speaking",
        finglishHint = "mokaleme ravan englisi",
        description = "تمرین روزانه لغات، گوش‌دادن به پادکست و مکالمه ۱۵ دقیقه‌ای.",
        category = GoalCategory.LEARNING,
        priority = GoalPriority.HIGH,
        targetDateLabel = "۶ ماه آینده",
        milestones = listOf("یادگیری ۵۰۰ عبارت پرکاربرد", "گوش دادن روزانه ۲۰ دقیقه پادکست", "نوشتن خلاصه روز به انگلیسی", "انجام ۱۰ مکالمه کامل")
    ),
    GoalTemplateItem(
        id = "tpl_savings",
        titleFa = "ساخت صندوق اضطراری ۶ ماهه",
        titleEn = "Build a 6-Month Emergency Fund",
        finglishHint = "sandogh ezterari va pasandaz",
        description = "مدیریت هوشمند هزینه‌ها و کنار گذاشتن ۲۰٪ درآمد هر ماه.",
        category = GoalCategory.FINANCE,
        priority = GoalPriority.HIGH,
        targetDateLabel = "تا پایان پاییز",
        milestones = listOf("محاسبه هزینه ضروری ماهانه", "افتتاح حساب پس‌انداز مجزا", "انتقال خودکار ماه اول تا سوم", "تکمیل سقف صندوق اضطراری")
    ),
    GoalTemplateItem(
        id = "tpl_mindfulness",
        titleFa = "سم‌زدایی دیجیتال و مدیتیشن صبحگاهی",
        titleEn = "Digital Detox & Morning Mindfulness",
        finglishHint = "meditation va aramesh",
        description = "دوری از گوشی در ساعت اول صبح و ۱۰ دقیقه تنفس آگاهانه.",
        category = GoalCategory.PERSONAL,
        priority = GoalPriority.MEDIUM,
        targetDateLabel = "چالش ۳۰ روزه",
        milestones = listOf("خاموش کردن اعلان‌های غیرضروری", "نور صبح و ۱۰ دقیقه مدیتیشن", "نوشتن ۳ مورد شکرگزاری روزانه", "تکمیل ۳۰ روز پیوسته")
    ),
    GoalTemplateItem(
        id = "tpl_creative",
        titleFa = "تولید ۳۰ محتوای خلاقانه یا طراحی",
        titleEn = "Create 30 Original Designs or Stories",
        finglishHint = "tolid mohtava khalaghane",
        description = "پرورش خلاقیت و ساخت نمونه‌کار حرفه‌ای در شبکه‌های تخصصی.",
        category = GoalCategory.CREATIVE,
        priority = GoalPriority.LOW,
        targetDateLabel = "یک ماهه",
        milestones = listOf("تهیه لیست ۳۰ ایده اولیه", "تخصیص ۴۵ دقیقه زمان خلاقیت روزانه", "انتشار ۱۰ اثر اول و دریافت بازخورد", "ساخت گالری نهایی آثار")
    )
)

@Composable
fun TemplatesScreen(
    onAddTemplateToGoals: (GoalTemplateItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val prefs = LocalAppPreferences.current
    var search by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<GoalCategory?>(null) }
    var showConverters by remember { mutableStateOf(false) }
    var converterInput by remember { mutableStateOf("") }

    val filtered = remember(search, selectedCategory) {
        builtInGoalTemplates.filter { item ->
            val catOk = selectedCategory == null || item.category == selectedCategory
            val q = search.trim()
            val qOk = q.isEmpty() ||
                item.titleFa.contains(q, ignoreCase = true) ||
                item.titleEn.contains(q, ignoreCase = true) ||
                item.finglishHint.contains(q, ignoreCase = true) ||
                item.description.contains(q, ignoreCase = true)
            catOk && qOk
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 780.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "templates_header") {
                Beveled3DCard(enableShimmer = true) { palette ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.AutoFixHigh,
                            contentDescription = null,
                            tint = palette.accentColor
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "بانک الگوها، ایده‌ها و مبدل هوشمند",
                            style = MaterialTheme.typography.titleLarge,
                            color = palette.contentColor
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "الگوهای آماده هدف به فارسی، انگلیسی و فینگلیش — با یک لمس به لیست اهداف شما اضافه می‌شوند.",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.secondaryContentColor
                    )
                }
            }

            // Expandable Smart Converters (Finglish / Keyboard / Reverse)
            item(key = "smart_converters") {
                Beveled3DCard(
                    onClick = { showConverters = !showConverters },
                    contentPadding = PaddingValues(14.dp)
                ) { palette ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Translate,
                                contentDescription = null,
                                tint = palette.accentColor
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "مبدل‌های هوشمند (فینگلیش، کیبورد و وارانه)",
                                style = MaterialTheme.typography.titleSmall,
                                color = palette.contentColor
                            )
                        }
                        Icon(
                            imageVector = if (showConverters) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = null,
                            tint = palette.contentColor
                        )
                    }

                    AnimatedVisibility(visible = showConverters) {
                        Column(
                            modifier = Modifier.padding(top = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = converterInput,
                                onValueChange = { converterInput = it },
                                placeholder = { Text("متن نمونه به فینگلیش یا کیبورد انگلیسی بنویسید…") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            if (converterInput.isNotBlank()) {
                                Surface(
                                    color = Color.Black.copy(alpha = 0.25f),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(
                                            text = "فینگلیش ← فارسی: ${LocalizationHelper.convertFinglishToPersian(converterInput)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = palette.contentColor
                                        )
                                        Text(
                                            text = "اصلاح کیبورد: ${LocalizationHelper.fixEnglishKeyboardToPersian(converterInput)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = palette.accentColor
                                        )
                                        Text(
                                            text = "حالت وارانه: ${LocalizationHelper.reverseText(converterInput)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = palette.secondaryContentColor
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item(key = "templates_search_filter") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = search,
                        onValueChange = { search = it },
                        placeholder = { Text("جستجو در الگوها (فارسی، English یا Finglish)…") },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("templates_search_input"),
                        shape = MaterialTheme.shapes.medium
                    )

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item(key = "tpl_all") {
                            FilterChip(
                                selected = selectedCategory == null,
                                onClick = { selectedCategory = null },
                                label = { Text("همه") }
                            )
                        }
                        items(GoalCategory.entries, key = { it.name }) { cat ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                                label = { Text(cat.persianLabel) }
                            )
                        }
                    }
                }
            }

            items(filtered, key = { it.id }) { tpl ->
                Beveled3DCard(
                    modifier = Modifier.testTag("template_card_${tpl.id}"),
                    contentPadding = PaddingValues(16.dp)
                ) { palette ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = Color.White.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = tpl.category.persianLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.accentColor,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                        Text(
                            text = "${LocalizationHelper.formatNumber(tpl.milestones.size, prefs.usePersianDigits)} گام اجرایی",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.secondaryContentColor
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = tpl.titleFa,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = palette.contentColor
                    )
                    Text(
                        text = "${tpl.titleEn} • ${tpl.finglishHint}",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.accentColor
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = tpl.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.secondaryContentColor
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    tpl.milestones.forEachIndexed { idx, step ->
                        Text(
                            text = "${LocalizationHelper.formatNumber(idx + 1, prefs.usePersianDigits)}. $step",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.contentColor.copy(alpha = 0.92f)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { onAddTemplateToGoals(tpl) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("use_template_${tpl.id}"),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981))
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AddTask,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("افزودن به اهداف من (+۱۰ XP)")
                    }
                }
            }
        }
    }
}
