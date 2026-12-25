package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Help
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.model.AppLanguageTone
import com.example.ui.theme.LocalAppPreferences

private data class HomeMenuEntry(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val accentColor: Color,
    val badge: String? = null,
    val testTag: String,
    val onClick: () -> Unit
)

/**
 * Organized single-hub main menu displayed directly on the Home screen
 * (replacing the bottom NavigationBar / NavigationRail).
 * Each destination is neatly grouped inside its own category.
 */
@Composable
fun HomeMenuHub(
    isSignedIn: Boolean,
    goalCount: Int,
    onOpenTemplates: () -> Unit,
    onOpenStats: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenGuide: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAbout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val prefs = LocalAppPreferences.current
    val isEnglish = prefs.languageTone == AppLanguageTone.ENGLISH
    var expanded by rememberSaveable { mutableStateOf(true) }

    val planningItems = listOf(
        HomeMenuEntry(
            title = if (isEnglish) "Templates" else "الگوها و مبدل‌ها",
            subtitle = if (isEnglish) "Ready goals & converters" else "ایده‌های آماده + مبدل فینگلیش",
            icon = Icons.Rounded.AutoFixHigh,
            accentColor = Color(0xFF10B981),
            testTag = "menu_templates",
            onClick = onOpenTemplates
        ),
        HomeMenuEntry(
            title = if (isEnglish) "Analytics" else "آمار و نمودارها",
            subtitle = if (isEnglish) "Charts & daily streak" else "روند ۱۴ روزه و استریک",
            icon = Icons.Rounded.AutoGraph,
            accentColor = Color(0xFFF59E0B),
            badge = if (goalCount > 0) "$goalCount" else null,
            testTag = "menu_stats",
            onClick = onOpenStats
        )
    )

    val accountHelpItems = listOf(
        HomeMenuEntry(
            title = if (isEnglish) "Profile" else "پروفایل کاربری",
            subtitle = if (isSignedIn) {
                if (isEnglish) "Cloud sync active" else "همگام‌سازی ابری فعال"
            } else {
                if (isEnglish) "Offline • 93 heroes" else "آفلاین • ۹۳ قهرمان و تولد"
            },
            icon = Icons.Rounded.Person,
            accentColor = Color(0xFFFB7185),
            testTag = "menu_profile",
            onClick = onOpenProfile
        ),
        HomeMenuEntry(
            title = if (isEnglish) "Guide & Help" else "راهنما و آموزش",
            subtitle = if (isEnglish) "Tips, rules & AI Q&A" else "اصول، اقتصاد و پرسش AI",
            icon = Icons.Rounded.Help,
            accentColor = Color(0xFF38BDF8),
            testTag = "menu_guide",
            onClick = onOpenGuide
        )
    )

    val systemItems = listOf(
        HomeMenuEntry(
            title = if (isEnglish) "Settings" else "تنظیمات و ظاهر",
            subtitle = if (isEnglish) "Theme, sound, AI & list" else "پالت، صدا، AI و سرعت",
            icon = Icons.Rounded.Settings,
            accentColor = Color(0xFFA78BFA),
            badge = prefs.cardStyle.persianLabel.take(10),
            testTag = "menu_settings",
            onClick = onOpenSettings
        ),
        HomeMenuEntry(
            title = if (isEnglish) "About App" else "درباره برنامه",
            subtitle = if (isEnglish) "v${BuildConfig.VERSION_NAME} • Changelog & FAQ" else "نسخه ${BuildConfig.VERSION_NAME} • کد جایزه و FAQ",
            icon = Icons.Rounded.Info,
            accentColor = Color(0xFF60A5FA),
            badge = if (isEnglish) "v${BuildConfig.VERSION_NAME}" else "ن ${BuildConfig.VERSION_NAME}",
            testTag = "menu_about",
            onClick = onOpenAbout
        )
    )

    Beveled3DCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("home_menu_hub"),
        contentPadding = PaddingValues(14.dp)
    ) { palette ->
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("home_menu_toggle")
                    .padding(horizontal = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.GridView,
                        contentDescription = null,
                        tint = palette.accentColor,
                        modifier = Modifier.size(20.dp)
                    )
                    Column {
                        Text(
                            text = if (isEnglish) "Main Menu" else "منوی اصلی برنامه",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = palette.contentColor
                        )
                        Text(
                            text = if (isEnglish) "All sections organized in one place" else "همه بخش‌ها یکجا و داخل تنظیمات اختصاصی",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.secondaryContentColor
                        )
                    }
                }
                androidx.compose.material3.IconButton(
                    onClick = { expanded = !expanded },
                    modifier = Modifier.testTag("home_menu_expand_button")
                ) {
                    Icon(
                        imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = if (expanded) "جمع کردن منوی اصلی" else "باز کردن منوی اصلی",
                        tint = palette.accentColor
                    )
                }
            }

            AnimatedVisibility(visible = expanded) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    MenuGroupBlock(
                        groupTitle = if (isEnglish) "Planning & Tools" else "برنامه‌ریزی و ابزارها",
                        items = planningItems,
                        labelColor = palette.accentColor
                    )
                    MenuGroupBlock(
                        groupTitle = if (isEnglish) "Account & Guide" else "حساب کاربری و راهنما",
                        items = accountHelpItems,
                        labelColor = palette.accentColor
                    )
                    MenuGroupBlock(
                        groupTitle = if (isEnglish) "Settings & Info" else "تنظیمات و معرفی برنامه",
                        items = systemItems,
                        labelColor = palette.accentColor
                    )
                }
            }
        }
    }
}

@Composable
private fun MenuGroupBlock(
    groupTitle: String,
    items: List<HomeMenuEntry>,
    labelColor: Color
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = groupTitle,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = labelColor,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items.forEach { entry ->
                HomeMenuTile(
                    entry = entry,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun HomeMenuTile(
    entry: HomeMenuEntry,
    modifier: Modifier = Modifier
) {
    Beveled3DCard(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag(entry.testTag),
        onClick = entry.onClick,
        contentPadding = PaddingValues(horizontal = 11.dp, vertical = 12.dp)
    ) { palette ->
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = entry.accentColor.copy(alpha = 0.22f),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(
                        imageVector = entry.icon,
                        contentDescription = entry.title,
                        tint = entry.accentColor,
                        modifier = Modifier
                            .padding(6.dp)
                            .size(20.dp)
                    )
                }
                if (!entry.badge.isNullOrBlank()) {
                    Surface(
                        color = Color.Black.copy(alpha = 0.26f),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = entry.badge,
                            style = MaterialTheme.typography.labelSmall,
                            color = entry.accentColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(1.dp))
            Text(
                text = entry.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = palette.contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = entry.subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = palette.secondaryContentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
