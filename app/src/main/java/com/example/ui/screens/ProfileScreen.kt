package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.BuildConfig
import com.example.R
import com.example.model.EconomyState
import com.example.model.Goal
import com.example.model.GoalCategory
import com.example.ui.UiState
import com.example.ui.auth.GoogleSignInButton
import com.example.ui.components.Beveled3DCard
import com.example.ui.theme.LocalAppPreferences
import com.example.util.LocalizationHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    isSignedIn: Boolean,
    userDisplayName: String?,
    userEmail: String?,
    allGoalsState: UiState<List<Goal>>,
    economy: EconomyState,
    onAuthSuccess: () -> Unit,
    onSignOutClick: () -> Unit,
    onOpenGoalsClick: () -> Unit,
    onOpenSettingsClick: () -> Unit,
    onSelectHero: (String) -> Unit,
    onSaveCustomAvatarPath: (String) -> Unit,
    onSaveShamsiBirthday: (Int, Int, Int) -> Unit,
    onSaveLocalIdentity: (nickname: String, contact: String, verified: Boolean) -> Unit,
    onAnalyzeScorecardWithAi: suspend (String) -> String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefs = LocalAppPreferences.current
    val usePersian = prefs.usePersianDigits

    var signInError by remember { mutableStateOf<String?>(null) }
    var showHeroDialog by remember { mutableStateOf(false) }
    var showBirthdayDialog by remember { mutableStateOf(false) }
    var showLocalAuthDialog by remember { mutableStateOf(false) }
    var aiCoachNote by remember { mutableStateOf("") }
    var aiCoachBusy by remember { mutableStateOf(false) }

    val avatarBitmap: Bitmap? = remember(economy.customAvatarPath) {
        val f = economy.customAvatarPath.takeIf { it.isNotBlank() }?.let(::File)
        if (f != null && f.exists()) BitmapFactory.decodeFile(f.absolutePath) else null
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val savedPath = withContext(Dispatchers.IO) {
                    try {
                        val outFile = File(context.filesDir, "profile_avatar.jpg")
                        context.contentResolver.openInputStream(uri)?.use { input ->
                            FileOutputStream(outFile).use { output ->
                                input.copyTo(output)
                            }
                        }
                        outFile.absolutePath
                    } catch (_: Exception) {
                        ""
                    }
                }
                if (savedPath.isNotBlank()) {
                    onSaveCustomAvatarPath(savedPath)
                }
            }
        }
    }

    val goals = (allGoalsState as? UiState.Success)?.data.orEmpty()
    val totalCount = goals.size
    val completedCount = goals.count { it.completed }
    val activeCount = (totalCount - completedCount).coerceAtLeast(0)
    val averageProgress = if (goals.isEmpty()) 0 else (goals.sumOf { it.progress.toInt() } / goals.size).coerceIn(0, 100)
    val selectedHero = ProfileCatalog.findHero(economy.selectedHeroId)
    val badges = remember(goals, economy) { ProfileCatalog.computeBadges(goals, economy) }
    val topWords = remember(goals) {
        goals.flatMap { "${it.title} ${it.description}".split(Regex("\\s+")) }
            .map { it.trim().trim('،', '.', '!', '؟', ':', '"') }
            .filter { it.length >= 3 }
            .groupingBy { it }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .take(10)
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 780.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Compact Profile Hero + Avatar + Shamsi Age + Optional Google Sign-In
            item(key = "profile_hero") {
                Beveled3DCard(enableShimmer = true) { palette ->
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(82.dp)
                                .clip(CircleShape)
                                .clickable { showHeroDialog = true },
                            contentAlignment = Alignment.Center
                        ) {
                            if (avatarBitmap != null) {
                                Image(
                                    bitmap = avatarBitmap.asImageBitmap(),
                                    contentDescription = "تصویر پروفایل",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Surface(
                                    color = selectedHero.badgeColor,
                                    shape = CircleShape,
                                    border = BorderStroke(2.dp, Color(0xFFFCD34D)),
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = (economy.nickname.firstOrNull()
                                                ?: userDisplayName?.firstOrNull()
                                                ?: selectedHero.titleFa.firstOrNull()
                                                ?: 'ه').toString(),
                                            style = MaterialTheme.typography.headlineMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }

                        Text(
                            text = economy.nickname.ifBlank {
                                userDisplayName?.takeIf { it.isNotBlank() } ?: selectedHero.titleFa
                            },
                            style = MaterialTheme.typography.titleLarge,
                            color = palette.contentColor,
                            textAlign = TextAlign.Center
                        )

                        Text(
                            text = "قهرمان منتخب: ${selectedHero.titleFa} • سن شمسی: ${LocalizationHelper.formatNumber(LocalizationHelper.calculateShamsiAge(economy.shamsiBirthYear), usePersian)} سال (${LocalizationHelper.formatNumber(economy.shamsiBirthYear, usePersian)}/${LocalizationHelper.formatNumber(economy.shamsiBirthMonth, usePersian)}/${LocalizationHelper.formatNumber(economy.shamsiBirthDay, usePersian)})",
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.accentColor,
                            textAlign = TextAlign.Center
                        )

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedButton(
                                onClick = {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("pick_photo_button"),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.4f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.contentColor)
                            ) {
                                Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("گالری", maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = { showHeroDialog = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("choose_hero_button"),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.4f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.contentColor)
                            ) {
                                Icon(Icons.Rounded.Face, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("۹۳ قهرمان", maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = { showBirthdayDialog = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("shamsi_birthday_button"),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.4f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.contentColor)
                            ) {
                                Icon(Icons.Rounded.Cake, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("تولد شمسی", maxLines = 1)
                            }
                        }

                        // Cloud & Local OTP status
                        Surface(
                            color = if (isSignedIn) Color(0x3310B981) else Color.Black.copy(alpha = 0.25f),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = if (isSignedIn) Icons.Rounded.CloudDone else Icons.Rounded.CloudOff,
                                    contentDescription = null,
                                    tint = if (isSignedIn) Color(0xFF34D399) else palette.accentColor,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = if (isSignedIn) {
                                        "متصل به ابر (${userEmail.orEmpty()})"
                                    } else {
                                        stringResource(R.string.profile_guest_badge)
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = palette.contentColor
                                )
                            }
                        }

                        if (isSignedIn) {
                            OutlinedButton(
                                onClick = onSignOutClick,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .testTag("profile_sign_out_button"),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFFCA5A5)),
                                border = BorderStroke(1.dp, Color(0xFFFCA5A5))
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(stringResource(R.string.profile_sign_out))
                            }
                        } else {
                            GoogleSignInButton(
                                onAuthSuccess = {
                                    signInError = null
                                    onAuthSuccess()
                                },
                                onAuthError = { msg -> signInError = msg },
                                testTag = "profile_google_sign_in_button"
                            )
                            if (!signInError.isNullOrBlank()) {
                                Text(
                                    text = signInError.orEmpty(),
                                    color = Color(0xFFFCA5A5),
                                    style = MaterialTheme.typography.bodySmall,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        TextButton(
                            onClick = { showLocalAuthDialog = true },
                            modifier = Modifier.testTag("profile_otp_identity_button")
                        ) {
                            Icon(Icons.Rounded.Security, contentDescription = null, tint = palette.accentColor, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (economy.localAccountVerified) {
                                    "هویت تاییدشده (+98/ایمیل): ${economy.localPhoneOrEmail}"
                                } else {
                                    "تنظیم نام کاربری، موبایل +98 / ایمیل و کد تایید ۶ رقمی"
                                },
                                color = palette.accentColor,
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }
            }

            // 2. Analytics Scorecard + AI Coach Scorecard Review
            item(key = "analytics_scorecard") {
                Beveled3DCard { palette ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Timeline, contentDescription = null, tint = palette.accentColor)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "کارنامه تحلیلی حرفه‌ای",
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.contentColor
                            )
                        }
                        Text(
                            text = "سطح ${LocalizationHelper.formatNumber(economy.level, usePersian)}",
                            style = MaterialTheme.typography.labelLarge,
                            color = palette.accentColor
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatBox("کل اهداف", LocalizationHelper.formatNumber(totalCount, usePersian), Modifier.weight(1f))
                        StatBox("در حال انجام", LocalizationHelper.formatNumber(activeCount, usePersian), Modifier.weight(1f))
                        StatBox("تکمیل‌شده", LocalizationHelper.formatNumber(completedCount, usePersian), Modifier.weight(1f))
                        StatBox("توربو", LocalizationHelper.formatNumber(economy.totalFocusSessions, usePersian), Modifier.weight(1f))
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "تسلط بر دسته‌بندی‌های زندگی",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.secondaryContentColor
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    GoalCategory.entries.forEach { cat ->
                        val catGoals = goals.filter { it.categoryEnum() == cat }
                        val ratio = if (catGoals.isEmpty()) 0f else (catGoals.sumOf { it.progress.toInt() } / (catGoals.size * 100f)).coerceIn(0f, 1f)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = cat.persianLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.contentColor,
                                modifier = Modifier.width(96.dp)
                            )
                            LinearProgressIndicator(
                                progress = { ratio },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(7.dp)
                                    .clip(CircleShape),
                                color = palette.accentColor,
                                trackColor = Color.White.copy(alpha = 0.2f),
                                strokeCap = StrokeCap.Round
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "${LocalizationHelper.formatNumber((ratio * 100).toInt(), usePersian)}٪",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.accentColor
                            )
                        }
                    }

                    if (topWords.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "۱۰ واژه پرتکرار اهداف شما:",
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.secondaryContentColor
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            topWords.forEach { (word, count) ->
                                Surface(color = Color.White.copy(alpha = 0.14f), shape = RoundedCornerShape(50)) {
                                    Text(
                                        text = "$word (${LocalizationHelper.formatNumber(count, usePersian)})",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.contentColor,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = {
                            if (!aiCoachBusy) {
                                aiCoachBusy = true
                                scope.launch {
                                    aiCoachNote = try {
                                        onAnalyzeScorecardWithAi(
                                            "بر اساس کارنامه کاربر: کل اهداف=$totalCount، تکمیل‌شده=$completedCount، میانگین پیشرفت=$averageProgress٪، سطح=${economy.level}، جلسات توربو=${economy.totalFocusSessions}. یک تحلیل انگیزشی کوتاه ۳ خطی درباره نقاط قوت و یک پیشنهاد فوری بده."
                                        )
                                    } catch (e: Exception) {
                                        e.localizedMessage ?: "خطا در تحلیل کارنامه با هوش مصنوعی"
                                    } finally {
                                        aiCoachBusy = false
                                    }
                                }
                            }
                        },
                        enabled = !aiCoachBusy,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ai_scorecard_coach_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981))
                    ) {
                        if (aiCoachBusy) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("تحلیل هوشمند کارنامه با مربی AI")
                    }

                    if (aiCoachNote.isNotBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            color = Color.Black.copy(alpha = 0.25f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = aiCoachNote,
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.contentColor,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            }

            // 3. Honor Badges & Achievements Hall
            item(key = "honor_badges") {
                Beveled3DCard { palette ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = Color(0xFFFBBF24))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "نشان‌های افتخار و تالار دستاوردها (${LocalizationHelper.formatNumber(badges.count { it.unlocked }, usePersian)}/${LocalizationHelper.formatNumber(badges.size, usePersian)})",
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.contentColor
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        badges.forEach { badge ->
                            Surface(
                                color = if (badge.unlocked) Color(0x3310B981) else Color.Black.copy(alpha = 0.22f),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(
                                    1.dp,
                                    if (badge.unlocked) Color(0xFF34D399) else Color.White.copy(alpha = 0.16f)
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Verified,
                                        contentDescription = null,
                                        tint = if (badge.unlocked) Color(0xFF34D399) else Color(0xFF64748B),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Column {
                                        Text(
                                            text = badge.titleFa,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = palette.contentColor
                                        )
                                        Text(
                                            text = badge.descFa,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = palette.secondaryContentColor
                                        )
                                    }
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = onOpenGoalsClick,
                            modifier = Modifier.weight(1f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.contentColor)
                        ) {
                            Icon(Icons.Rounded.Flag, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(stringResource(R.string.profile_back_to_goals))
                        }
                        OutlinedButton(
                            onClick = onOpenSettingsClick,
                            modifier = Modifier.weight(1f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.contentColor)
                        ) {
                            Icon(Icons.Rounded.Settings, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(stringResource(R.string.profile_open_settings))
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${stringResource(R.string.app_name)} • ${BuildConfig.APPLICATION_ID} (آماده همگام‌سازی Play Games)",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.secondaryContentColor
                    )
                }
            }
        }
    }

    if (showHeroDialog) {
        HeroPickerDialog(
            selectedHeroId = economy.selectedHeroId,
            onSelect = { id ->
                onSaveCustomAvatarPath("")
                onSelectHero(id)
                showHeroDialog = false
            },
            onDismiss = { showHeroDialog = false }
        )
    }

    if (showBirthdayDialog) {
        ShamsiBirthdayDialog(
            initialYear = economy.shamsiBirthYear,
            initialMonth = economy.shamsiBirthMonth,
            initialDay = economy.shamsiBirthDay,
            onSave = { y, m, d ->
                onSaveShamsiBirthday(y, m, d)
                showBirthdayDialog = false
            },
            onDismiss = { showBirthdayDialog = false }
        )
    }

    if (showLocalAuthDialog) {
        LocalOtpIdentityDialog(
            initialNickname = economy.nickname,
            initialContact = economy.localPhoneOrEmail,
            onSaveVerified = { nick, contact ->
                onSaveLocalIdentity(nick, contact, true)
                showLocalAuthDialog = false
            },
            onDismiss = { showLocalAuthDialog = false }
        )
    }
}

@Composable
private fun StatBox(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = Color.Black.copy(alpha = 0.24f),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color(0xFFFBBF24))
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.85f), maxLines = 1)
        }
    }
}

@Composable
private fun HeroPickerDialog(
    selectedHeroId: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var activeGenre by remember { mutableStateOf(HeroGenre.ACTION) }
    val filtered = remember(activeGenre) { ProfileCatalog.allHeroes.filter { it.genre == activeGenre } }

    Dialog(onDismissRequest = onDismiss) {
        Beveled3DCard(modifier = Modifier.fillMaxWidth()) { palette ->
            Text("انتخاب قهرمان از کاتالوگ ۹۳تایی", style = MaterialTheme.typography.titleMedium, color = palette.contentColor)
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                HeroGenre.entries.forEach { genre ->
                    FilterChip(
                        selected = activeGenre == genre,
                        onClick = { activeGenre = genre },
                        label = { Text(genre.persianLabel, style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            LazyColumn(modifier = Modifier.heightIn(max = 320.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                items(filtered, key = { it.id }) { hero ->
                    val isSel = hero.id == selectedHeroId
                    Surface(
                        color = if (isSel) Color(0x4410B981) else Color.Black.copy(alpha = 0.22f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelect(hero.id) }
                    ) {
                        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Surface(color = hero.badgeColor, shape = CircleShape, modifier = Modifier.size(30.dp)) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(hero.titleFa.take(1), color = Color.White, fontWeight = FontWeight.Bold)
                                }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(hero.titleFa, color = palette.contentColor, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ShamsiBirthdayDialog(
    initialYear: Int,
    initialMonth: Int,
    initialDay: Int,
    onSave: (Int, Int, Int) -> Unit,
    onDismiss: () -> Unit
) {
    var year by remember { mutableIntStateOf(initialYear) }
    var month by remember { mutableIntStateOf(initialMonth) }
    var day by remember { mutableIntStateOf(initialDay) }
    val usePersian = LocalAppPreferences.current.usePersianDigits

    Dialog(onDismissRequest = onDismiss) {
        Beveled3DCard(modifier = Modifier.fillMaxWidth()) { palette ->
            Text("انتخاب تاریخ تولد شمسی", style = MaterialTheme.typography.titleMedium, color = palette.contentColor)
            Text(
                text = "سن محاسبه‌شده: ${LocalizationHelper.formatNumber(LocalizationHelper.calculateShamsiAge(year), usePersian)} سال",
                style = MaterialTheme.typography.labelLarge,
                color = palette.accentColor
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("سال: ${LocalizationHelper.formatNumber(year, usePersian)}", color = palette.contentColor)
                Row {
                    TextButton(onClick = { if (year > 1320) year-- }) { Text("-", color = palette.accentColor) }
                    TextButton(onClick = { if (year < 1402) year++ }) { Text("+", color = palette.accentColor) }
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("ماه: ${LocalizationHelper.shamsiMonths[(month - 1).coerceIn(0, 11)]}", color = palette.contentColor)
                Row {
                    TextButton(onClick = { if (month > 1) month-- }) { Text("-", color = palette.accentColor) }
                    TextButton(onClick = { if (month < 12) month++ }) { Text("+", color = palette.accentColor) }
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("روز: ${LocalizationHelper.formatNumber(day, usePersian)}", color = palette.contentColor)
                Row {
                    TextButton(onClick = { if (day > 1) day-- }) { Text("-", color = palette.accentColor) }
                    TextButton(onClick = { if (day < 31) day++ }) { Text("+", color = palette.accentColor) }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onDismiss) { Text("انصراف", color = palette.secondaryContentColor) }
                Button(onClick = { onSave(year, month, day) }) { Text("ذخیره") }
            }
        }
    }
}

@Composable
private fun LocalOtpIdentityDialog(
    initialNickname: String,
    initialContact: String,
    onSaveVerified: (String, String) -> Unit,
    onDismiss: () -> Unit
) {
    var nickname by remember { mutableStateOf(initialNickname) }
    var contact by remember { mutableStateOf(initialContact.ifBlank { "+98" }) }
    var generatedOtp by remember { mutableStateOf("") }
    var otpInput by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Beveled3DCard(modifier = Modifier.fillMaxWidth()) { palette ->
            Text("هویت کاربری و تایید دو مرحله‌ای", style = MaterialTheme.typography.titleMedium, color = palette.contentColor)
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = nickname,
                onValueChange = { nickname = it },
                label = { Text("نام یا لقب نمایشی") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = contact,
                onValueChange = { contact = it },
                label = { Text("شماره موبایل (+98) یا ایمیل") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            if (generatedOtp.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "کد تایید آزمایشی ارسال‌شده: $generatedOtp",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color(0xFF34D399)
                )
                OutlinedTextField(
                    value = otpInput,
                    onValueChange = { if (it.length <= 6) otpInput = it },
                    label = { Text("کد ۶ رقمی تایید") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (errorMsg.isNotBlank()) {
                Text(errorMsg, color = Color(0xFFFCA5A5), style = MaterialTheme.typography.bodySmall)
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onDismiss) { Text("انصراف", color = palette.secondaryContentColor) }
                if (generatedOtp.isBlank()) {
                    Button(onClick = {
                        val clean = contact.trim()
                        val validContact = clean.startsWith("+98") && clean.length >= 12 || "@" in clean
                        if (nickname.isBlank() || !validContact) {
                            errorMsg = "نام و شماره (+98...) یا ایمیل معتبر وارد کنید."
                        } else {
                            errorMsg = ""
                            generatedOtp = (100000..999999).random().toString()
                        }
                    }) { Text("ارسال کد ۶ رقمی") }
                } else {
                    Button(onClick = {
                        if (otpInput.trim() == generatedOtp) {
                            onSaveVerified(nickname, contact)
                        } else {
                            errorMsg = "کد ۶ رقمی نادرست است."
                        }
                    }) { Text("تایید و ثبت") }
                }
            }
        }
    }
}
