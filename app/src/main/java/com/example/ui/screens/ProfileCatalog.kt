package com.example.ui.screens

import androidx.compose.ui.graphics.Color
import com.example.model.EconomyState
import com.example.model.Goal

enum class HeroGenre(val persianLabel: String) {
    ACTION("اکشن و چالش"),
    STRATEGY("استراتژیک و تفکر"),
    ADVENTURE("ماجراجویی و کشف")
}

data class HeroAvatarItem(
    val id: String,
    val titleFa: String,
    val genre: HeroGenre,
    val badgeColor: Color
)

data class HonorBadge(
    val id: String,
    val titleFa: String,
    val descFa: String,
    val unlocked: Boolean
)

object ProfileCatalog {
    private val actionNames = listOf(
        "کاپیتان هدف", "شوالیه اراده", "کماندار تمرکز", "تک‌تیرانداز زمان", "نگهبان قله",
        "جنگجوی سحر", "آتش‌نشان اهمال", "قهرمان ۶۰ ثانیه", "دونده ماراتن", "مبارز خستگی‌ناپذیر",
        "شاهین تیزبین", "ببر اراده", "یوزپلنگ سرعت", "صخره‌نورد", "فتح‌کننده مدار",
        "فرمانده توربو", "شمشیرزن انضباط", "پرنده رها", "طوفان‌سوار", "ستون پولادین",
        "برق طلایی", "تندرو", "سپهدار نظم", "پهلوان استمرار", "دلیر مسیر",
        "پیشتاز فردا", "نگهدار پیمان", "موج‌شکن", "صاعقه مثبت", "نشان طلایی",
        "آرتور هدفمند"
    )

    private val strategyNames = listOf(
        "معمار سرنوشت", "استاد هوشمند", "شطرنج‌باز زندگی", "طراح نقشه راه", "حکیم گام‌ها",
        "مهندس آینده", "کاوشگر داده", "ناظم کل", "فیلسوف عمل", "مشاور برتر",
        "فرزانه سحر", "دانشمند عادت", "استراتژیست آرام", "رهبر پروژه", "متفکر خلاق",
        "تنظیم‌گر زمان", "مدیریت‌گر قله", "راهنمای مسیر", "تحلیلگر دقیق", "منجم اهداف",
        "مبتکر ساختار", "سردار برنامه‌ریزی", "پژوهشگر رشد", "مرشد نظم", "استاد توازن",
        "ساعت‌ساز دقیق", "معمار آرامش", "پادشاه چک‌لیست", "حسابگر هوشمند", "افلاطون مدرن",
        "آتنا برنامه‌ریز"
    )

    private val adventureNames = listOf(
        "مارکوپولو", "کاشف افق", "سفرنامه نویس", "دریانورد امید", "کوهنورد اورست",
        "ستاره‌شناس", "راهنمای کاروان", "مسافر ستاره‌ها", "شکارچی رویا", "بادبان‌کش",
        "قطب‌نمای زنده", "جستجوگر گنج", "پروازگر", "همسفر مهتاب", "کاشف جنگل",
        "قاصدک پاییز", "مسافر ابرها", "نگارگر مسیر", "دیده بان دریا", "آفریننده تغییر",
        "چشمه‌جو", "آفتاب‌گردان", "ساحل‌نورد", "مسافر زمان", "قله‌پیما",
        "شهاب نور", "سفیر امید", "کاشف فردا", "بومی طبیعت", "پوینده راه",
        "سندباد هدف"
    )

    val allHeroes: List<HeroAvatarItem> = buildList {
        actionNames.forEachIndexed { idx, name ->
            add(HeroAvatarItem("act_$idx", name, HeroGenre.ACTION, Color(0xFFDC2626)))
        }
        strategyNames.forEachIndexed { idx, name ->
            add(HeroAvatarItem("str_$idx", name, HeroGenre.STRATEGY, Color(0xFF2563EB)))
        }
        adventureNames.forEachIndexed { idx, name ->
            add(HeroAvatarItem("adv_$idx", name, HeroGenre.ADVENTURE, Color(0xFF059669)))
        }
    }

    fun findHero(heroId: String): HeroAvatarItem =
        allHeroes.firstOrNull { it.id == heroId } ?: allHeroes.first()

    fun computeBadges(goals: List<Goal>, econ: EconomyState): List<HonorBadge> {
        val completed = goals.count { it.completed }
        val totalMilestones = goals.sumOf { it.completedMilestones.size }
        return listOf(
            HonorBadge("b_start", "آغازگر مسیر", "ثبت اولین هدف شخصی", goals.isNotEmpty()),
            HonorBadge("b_finisher", "فاتح نخست", "تکمیل حداقل یک هدف کامل", completed >= 1),
            HonorBadge("b_five", "استاد دستاورد", "تکمیل ۵ هدف یا بیشتر", completed >= 5),
            HonorBadge("b_steps", "گام‌به‌گام", "تکمیل ۱۰ زیرمرحله اجرایی", totalMilestones >= 10),
            HonorBadge("b_turbo", "قهرمان ۶۰ ثانیه", "تکمیل یک جلسه تمرکز توربو", econ.totalFocusSessions >= 1),
            HonorBadge("b_rich", "گنج‌دار سکه", "جمع‌آوری ۲۰۰ سکه طلا", econ.coins >= 200),
            HonorBadge("b_level", "ستاره سطح ۳", "رسیدن به سطح ۳ یا بالاتر", econ.level >= 3),
            HonorBadge("b_ai", "همیار هوش مصنوعی", "استفاده از مربی یا طراح Gemini", "ach_ai_planner" in econ.unlockedAchievements || "ach_coach_chat" in econ.unlockedAchievements)
        )
    }
}
