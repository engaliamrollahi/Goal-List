package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Coffee
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.StarRate
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.R
import com.example.ui.components.Beveled3DCard
import com.example.ui.components.Beveled3DPillButton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AboutScreen(
    onRedeemPromoCode: suspend (String) -> Pair<Boolean, String>,
    onSummarizeChangelogWithAi: suspend (String) -> String,
    onShareAppClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var showTerms by remember { mutableStateOf(false) }
    var showPromo by remember { mutableStateOf(false) }
    var showFaq by remember { mutableStateOf(false) }

    var expandPermissions by remember { mutableStateOf(false) }
    var expandFeatures by remember { mutableStateOf(false) }
    var expandChangelog by remember { mutableStateOf(true) }

    var githubReleaseStatus by remember { mutableStateOf("") }
    var checkingRelease by remember { mutableStateOf(false) }
    var aiChangelogSummary by remember { mutableStateOf("") }
    var summarizingAi by remember { mutableStateOf(false) }

    fun openExternalUrl(url: String) {
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (_: Exception) {
        }
    }

    val keyFeatures = remember {
        listOf(
            "۱. کادرهای سه‌بعدی با ۵ سبک",
            "۲. نوار ۴تایی سکه/قلب/قهوه/XP",
            "۳. ۶ محیط زنده و آب‌وهوای Canvas",
            "۴. ۱۱ پالت + رنگ دلخواه زنده",
            "۵. ۶ فونت فارسی/لاتین + فونت دلخواه",
            "۶. ۲۰ قطعه موسیقی + ۸ بسته SFX",
            "۷. استودیو AI دوگانه Gemini+ChatGPT",
            "۸. گوینده صوتی داخلی (TTS)",
            "۹. ۷ لحن گفتگو با مربی AI",
            "۱۰. ۳ حالت زبان (رسمی/خودمونی/EN)",
            "۱۱. حالت توربو ۶۰ ثانیه‌ای",
            "۱۲. چک‌باکس زیرمراحل و افزودن سریع درون کارت",
            "۱۳. داشبورد آمار، نمودار دایره‌ای و روند ۱۴ روزه",
            "۱۴. استریک روزانه + برچسب‌ها و کد رنگی اختصاصی",
            "۱۵. پروفایل + ۹۳ قهرمان + تقویم تولد شمسی",
            "۱۶. پایگاه‌داده آفلاین Room + همگام‌سازی ابری"
        )
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 780.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Hero Card
            item(key = "about_hero") {
                Beveled3DCard(enableShimmer = true) { palette ->
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_goals_foreground),
                            contentDescription = stringResource(R.string.cd_app_icon),
                            modifier = Modifier
                                .size(74.dp)
                                .clip(RoundedCornerShape(20.dp))
                        )
                        Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineMedium, color = palette.contentColor)
                        Text(stringResource(R.string.app_subtitle), style = MaterialTheme.typography.bodySmall, color = palette.secondaryContentColor)
                        Surface(color = Color.Black.copy(alpha = 0.25f), shape = RoundedCornerShape(50)) {
                            Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Verified, contentDescription = null, tint = palette.accentColor, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("نسخه ${BuildConfig.VERSION_NAME} (ساخت ${BuildConfig.VERSION_CODE}) • ${BuildConfig.APPLICATION_ID}", style = MaterialTheme.typography.labelMedium, color = palette.contentColor)
                            }
                        }
                    }
                }
            }

            // 2. 3D Quiz-Blue Action Buttons: Terms, Promo Code, FAQ
            item(key = "about_action_pills") {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Beveled3DPillButton(
                        onClick = { showTerms = true },
                        modifier = Modifier.weight(1f).testTag("about_terms_button")
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Rounded.Gavel, contentDescription = null, tint = Color(0xFFFCD34D), modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("قوانین", color = Color.White, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                    Beveled3DPillButton(
                        onClick = { showPromo = true },
                        modifier = Modifier.weight(1f).testTag("about_promo_button")
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Rounded.CardGiftcard, contentDescription = null, tint = Color(0xFF34D399), modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("کد جایزه", color = Color.White, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                    Beveled3DPillButton(
                        onClick = { showFaq = true },
                        modifier = Modifier.weight(1f).testTag("about_faq_button")
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Rounded.Quiz, contentDescription = null, tint = Color(0xFF7DD3FC), modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("سوالات FAQ", color = Color.White, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }

            // 3. Creator Card & Links + Live GitHub Release Check + Rate Button
            item(key = "creator_card") {
                Beveled3DCard { palette ->
                    Text("سازنده و پیوندهای رسمی", style = MaterialTheme.typography.titleMedium, color = palette.contentColor)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("طراحی و توسعه: مهندس علی امراللهی (EngAliAmrollahi) • معماری هماهنگ با اسم فامیل", style = MaterialTheme.typography.bodySmall, color = palette.secondaryContentColor)
                    Spacer(modifier = Modifier.height(10.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        LinkChip("گیت‌هاب", Icons.Rounded.Code) { openExternalUrl("https://github.com/engaliamrollahi") }
                        LinkChip("وب‌سایت", Icons.Rounded.Language) { openExternalUrl("https://github.com/engaliamrollahi/Esm-Famil") }
                        LinkChip("تلگرام", Icons.Rounded.Share) { openExternalUrl("https://t.me/engaliamrollahi") }
                        LinkChip("گوگل‌پلی", Icons.Rounded.SystemUpdate) { openExternalUrl("https://play.google.com/store/apps/details?id=${BuildConfig.APPLICATION_ID}") }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                if (!checkingRelease) {
                                    checkingRelease = true
                                    scope.launch {
                                        githubReleaseStatus = checkLatestGitHubRelease()
                                        checkingRelease = false
                                    }
                                }
                            },
                            modifier = Modifier.weight(1f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.contentColor)
                        ) {
                            if (checkingRelease) CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp, color = palette.accentColor)
                            else Icon(Icons.Rounded.SystemUpdate, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("بررسی انتشار گیت‌هاب", style = MaterialTheme.typography.labelSmall)
                        }
                        Button(
                            onClick = { openExternalUrl("https://play.google.com/store/apps/details?id=${BuildConfig.APPLICATION_ID}") },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD97706))
                        ) {
                            Icon(Icons.Rounded.StarRate, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("ثبت نظر و امتیاز", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    if (githubReleaseStatus.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(githubReleaseStatus, style = MaterialTheme.typography.labelMedium, color = palette.accentColor)
                    }
                }
            }

            // 4. Play Delta Update Status + Quick Share + Coffee Support
            item(key = "update_share_support") {
                Beveled3DCard { palette ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.SystemUpdate, contentDescription = null, tint = Color(0xFF34D399), modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("آماده آپدیت تفاضلی (Delta)", style = MaterialTheme.typography.titleSmall, color = palette.contentColor)
                            }
                            Text("پکیج AAB با Split بر اساس ABI و DPI بدون تفکیک زبان برای تغییر آنی.", style = MaterialTheme.typography.labelSmall, color = palette.secondaryContentColor)
                            OutlinedButton(
                                onClick = onShareAppClick,
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.contentColor)
                            ) {
                                Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("ارسال سریع برنامه", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Coffee, contentDescription = null, tint = Color(0xFFFBBF24), modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("حمایت کافه‌تی از سازنده", style = MaterialTheme.typography.titleSmall, color = palette.contentColor)
                            }
                            Text("اگر برنامه به شما انگیزه داد، با امتیاز مثبت یا هدیه قهوه حمایت کنید.", style = MaterialTheme.typography.labelSmall, color = palette.secondaryContentColor)
                            Button(
                                onClick = { openExternalUrl("https://coffeete.ir/engaliamrollahi") },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEA580C))
                            ) {
                                Icon(Icons.Rounded.Coffee, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("یک قهوه مهمان کن", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }

            // 5. Permissions Transparency Accordion
            item(key = "acc_permissions") {
                AccordionSettingsCard(
                    title = "شفافیت دسترسی‌ها و حریم خصوصی",
                    subtitle = "حداقل مجوز (فقط اینترنت؛ گالری و فونت بدون مجوز)",
                    icon = Icons.Rounded.Security,
                    expanded = expandPermissions,
                    onToggle = { expandPermissions = !expandPermissions },
                    testTag = "about_acc_permissions"
                ) { palette ->
                    Text(
                        text = "• اینترنت (INTERNET): برای همگام‌سازی اختیاری Cloud Firestore و هوش مصنوعی Gemini.\n" +
                            "• انتخاب عکس و فونت: از Android Photo Picker و SAF بدون نیاز به مجوز حافظه استفاده می‌شود.\n" +
                            "• فاقد تبلیغات یا دسترسی به پیامک، مخاطبین و موقعیت مکانی.",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.contentColor
                    )
                }
            }

            // 6. 16 Key Features Accordion
            item(key = "acc_features") {
                AccordionSettingsCard(
                    title = "فهرست ۱۶ قابلیت کلیدی برنامه",
                    subtitle = "استانداردهای کامل UI/UX، اقتصاد، AI و پروفایل",
                    icon = Icons.Rounded.Verified,
                    expanded = expandFeatures,
                    onToggle = { expandFeatures = !expandFeatures },
                    testTag = "about_acc_features"
                ) { palette ->
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        keyFeatures.forEach { feat ->
                            Surface(color = Color.Black.copy(alpha = 0.25f), shape = RoundedCornerShape(8.dp)) {
                                Text(feat, style = MaterialTheme.typography.labelSmall, color = palette.contentColor, modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp))
                            }
                        }
                    }
                }
            }

            // 7. Categorized Changelog + AI Summarizer & Next Version Predictor
            item(key = "acc_changelog") {
                AccordionSettingsCard(
                    title = "تاریخچه تغییرات و پیش‌بینی نسخه بعد (AI)",
                    subtitle = stringResource(R.string.about_changelog_title),
                    icon = Icons.Rounded.History,
                    expanded = expandChangelog,
                    onToggle = { expandChangelog = !expandChangelog },
                    testTag = "about_acc_changelog"
                ) { palette ->
                    val historyText = "نسخه ۳ (ساخت ۹): حذف نوار تب پایین و انتقال تمام بخش‌ها به منوی اصلی یکپارچه و مرتب در صفحه خانه (الهام‌گرفته از طراحی ساده و دسته‌بندی‌شده)، قرارگیری هر تنظیم داخل کارت آکاردئونی اختصاصی خودش، حذف تب‌های اضافه در راهنما و تنظیمات، به‌روزرسانی مستندات README با اسکرین‌شات بخش‌های اصلی و اصلاح کامل اهداف لمسی دسترسی‌پذیری.\n" +
                        "نسخه ۲ (ساخت ۸): شماره‌گذاری کامل نسخه‌ها با اعداد طبیعی، خرد کردن هر هدف به زیرمراحل با چک‌باکس واقعی و افزودن/حذف سریع درون کارت، داشبورد آمار و نمودارهای زنده (نمودار دایره‌ای نرخ تکمیل، نمودار روند ۷ و ۱۴ روزه، نقشه حرارتی استریک روزانه و نمودار رنگی دسته‌بندی‌ها)، کدگذاری رنگی دلخواه و برچسب‌های سفارشی (#روزانه، #پروژه و...) با فیلتر اختصاصی.\n" +
                        "نسخه ۱ (ساخت‌های ۱ تا ۷): طراحی کادرهای سه‌بعدی ۵گانه، نوار ۴تایی سکه/قلب/قهوه/XP، ۶ محیط آب‌وهوایی زنده Canvas، ۱۱ پالت رنگی + رنگ دلخواه، ۶+۱ فونت، استودیو صدا و موسیقی ۲۰ قطعه‌ای، استودیو هوش مصنوعی دوگانه Gemini و ChatGPT با ۷ لحن، گوینده صوتی داخلی TTS، بانک الگوها، تقویم تولد شمسی، ۹۳ قهرمان، حذف اجبار لاگین، پایگاه‌داده آفلاین Room و بخش پروفایل."

                    Text(historyText, style = MaterialTheme.typography.bodySmall, color = palette.contentColor)
                    Button(
                        onClick = {
                            if (!summarizingAi) {
                                summarizingAi = true
                                scope.launch {
                                    aiChangelogSummary = try {
                                        onSummarizeChangelogWithAi(
                                            "تاریخچه تغییرات اپلیکیشن «لیست اهداف» را در ۳ خط خلاصه کن و بر اساس آن ۲ ویژگی جذاب برای نسخه بعدی (۴) پیش‌بینی و پیشنهاد بده:\n$historyText"
                                        )
                                    } catch (e: Exception) {
                                        e.localizedMessage ?: "خطا در خلاصه‌سازی با هوش مصنوعی"
                                    } finally {
                                        summarizingAi = false
                                    }
                                }
                            }
                        },
                        enabled = !summarizingAi,
                        modifier = Modifier.fillMaxWidth().testTag("ai_changelog_summary_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981))
                    ) {
                        if (summarizingAi) CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Color.White)
                        else Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("خلاصه‌ساز AI و پیش‌بینی نسخه ۴")
                    }
                    if (aiChangelogSummary.isNotBlank()) {
                        Surface(color = Color.Black.copy(alpha = 0.25f), shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                            Text(aiChangelogSummary, style = MaterialTheme.typography.bodySmall, color = palette.accentColor, modifier = Modifier.padding(10.dp))
                        }
                    }
                }
            }
        }
    }

    if (showTerms) TermsPrivacyDialog(onDismiss = { showTerms = false })
    if (showPromo) PromoCodeDialog(onRedeemCode = onRedeemPromoCode, onDismiss = { showPromo = false })
    if (showFaq) FaqDialog(onDismiss = { showFaq = false })
}

@Composable
private fun LinkChip(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Surface(
        color = Color.Black.copy(alpha = 0.26f),
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = Color(0xFFFBBF24), modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(5.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White)
        }
    }
}

private suspend fun checkLatestGitHubRelease(): String = withContext(Dispatchers.IO) {
    try {
        val conn = (URL("https://api.github.com/repos/engaliamrollahi/Esm-Famil/releases/latest").openConnection() as HttpURLConnection).apply {
            connectTimeout = 8000
            readTimeout = 8000
            setRequestProperty("Accept", "application/vnd.github+json")
        }
        try {
            if (conn.responseCode in 200..299) {
                val json = JSONObject(conn.inputStream.bufferedReader().use { it.readText() })
                val tag = json.optString("tag_name", "جدیدترین نسخه")
                "آخرین انتشار مرجع در گیت‌هاب: $tag (نسخه فعلی لیست اهداف: ${BuildConfig.VERSION_NAME})"
            } else {
                "نسخه فعلی لیست اهداف: ${BuildConfig.VERSION_NAME} (کد ${BuildConfig.VERSION_CODE}) به‌روز است."
            }
        } finally {
            conn.disconnect()
        }
    } catch (_: Exception) {
        "بررسی آفلاین: نسخه ${BuildConfig.VERSION_NAME} (کد ${BuildConfig.VERSION_CODE}) آماده اجرا است."
    }
}
