package com.example.model

import androidx.annotation.Keep
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Work
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class Goal(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val description: String = "",
    val category: String = GoalCategory.PERSONAL.name,
    val priority: String = GoalPriority.MEDIUM.name,
    val completed: Boolean = false,
    val progress: Long = 0L,
    val targetDateLabel: String = "",
    val milestones: List<String> = emptyList(),
    val completedMilestones: List<String> = emptyList(),
    val customTags: List<String> = emptyList(),
    val colorHex: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun categoryEnum(): GoalCategory = GoalCategory.safeFromName(category)
    fun priorityEnum(): GoalPriority = GoalPriority.safeFromName(priority)

    fun resolvedAccentColor(): Color {
        val hex = colorHex.trim()
        if (hex.isNotEmpty()) {
            val parsed = runCatching { Color(android.graphics.Color.parseColor(hex)) }.getOrNull()
            if (parsed != null) return parsed
        }
        return categoryEnum().accentColor
    }
}

data class GoalColorSwatch(
    val hex: String,
    val persianLabel: String,
    val englishLabel: String,
    val color: Color
)

object GoalColorPresets {
    val swatches: List<GoalColorSwatch> = listOf(
        GoalColorSwatch("", "پیش‌فرض دسته", "Category Default", Color(0xFF64748B)),
        GoalColorSwatch("#2563EB", "آبی رویال", "Royal Blue", Color(0xFF2563EB)),
        GoalColorSwatch("#7C3AED", "بنفش حرفه‌ای", "Violet", Color(0xFF7C3AED)),
        GoalColorSwatch("#059669", "سبز زمردی", "Emerald", Color(0xFF059669)),
        GoalColorSwatch("#0D9488", "فیروزه‌ای مالی", "Teal", Color(0xFF0D9488)),
        GoalColorSwatch("#D97706", "طلایی کهربایی", "Amber", Color(0xFFD97706)),
        GoalColorSwatch("#DC2626", "قرمز انرژی", "Crimson", Color(0xFFDC2626)),
        GoalColorSwatch("#DB2777", "سرخابی خلاق", "Pink", Color(0xFFDB2777)),
        GoalColorSwatch("#0284C7", "آبی آسمانی", "Sky", Color(0xFF0284C7))
    )

    val suggestedTags: List<String> = listOf(
        "روزانه", "هفتگی", "پروژه", "عادت", "فوری", "تناسب‌اندام", "سرمایه‌گذاری", "مهارت"
    )
}

enum class GoalCategory(
    val persianLabel: String,
    val englishLabel: String,
    val icon: ImageVector,
    val accentColor: Color
) {
    PERSONAL("شخصی", "Personal", Icons.Rounded.Person, Color(0xFF2563EB)),
    CAREER("حرفه‌ای و شغلی", "Professional", Icons.Rounded.Work, Color(0xFF7C3AED)),
    HEALTH("سلامتی و ورزش", "Health", Icons.Rounded.Favorite, Color(0xFF059669)),
    FINANCE("مالی و پس‌انداز", "Financial", Icons.Rounded.Savings, Color(0xFF0D9488)),
    LEARNING("یادگیری و مهارت", "Learning", Icons.Rounded.MenuBook, Color(0xFFD97706)),
    CREATIVE("خلاقیت و هنر", "Creative", Icons.Rounded.AutoAwesome, Color(0xFFDB2777));

    companion object {
        fun safeFromName(raw: String?): GoalCategory =
            entries.firstOrNull { it.name == raw } ?: PERSONAL
    }
}

enum class GoalPriority(
    val persianLabel: String,
    val sortWeight: Int
) {
    HIGH("فوری", 0),
    MEDIUM("متوسط", 1),
    LOW("عادی", 2);

    companion object {
        fun safeFromName(raw: String?): GoalPriority =
            entries.firstOrNull { it.name == raw } ?: MEDIUM
    }
}

enum class ThemeMode(val persianLabel: String) {
    SYSTEM("پیش‌فرض سیستم"),
    LIGHT("روشن"),
    DARK("تاریک");

    companion object {
        fun safeFromName(raw: String?): ThemeMode =
            entries.firstOrNull { it.name == raw } ?: SYSTEM
    }
}

enum class GoalSortOrder(val persianLabel: String) {
    PRIORITY("اولویت (بالا به پایین)"),
    NEWEST("جدیدترین اهداف"),
    PROGRESS("بیشترین پیشرفت");

    companion object {
        fun safeFromName(raw: String?): GoalSortOrder =
            entries.firstOrNull { it.name == raw } ?: PRIORITY
    }
}

data class UserPreferences(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val showCompletedGoals: Boolean = true,
    val showMotivationalBanner: Boolean = true,
    val sortOrder: GoalSortOrder = GoalSortOrder.PRIORITY
)
