package com.example.util

import com.example.model.AppLanguageTone
import java.util.Calendar
import java.util.Locale

object LocalizationHelper {

    private val persianDigits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')

    fun formatNumber(value: Number, usePersianDigits: Boolean): String =
        formatDigits(value.toString(), usePersianDigits)

    fun formatDigits(raw: String, usePersianDigits: Boolean): String {
        if (!usePersianDigits) return raw
        val sb = StringBuilder(raw.length)
        for (ch in raw) {
            if (ch in '0'..'9') {
                sb.append(persianDigits[ch - '0'])
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun heroTitleByTone(tone: AppLanguageTone, nickname: String?): String {
        val cleanName = nickname?.trim().orEmpty()
        return when (tone) {
            AppLanguageTone.PERSIAN_FORMAL -> if (cleanName.isNotEmpty()) "مسیر موفقیت $cleanName" else "مسیر موفقیت شما"
            AppLanguageTone.PERSIAN_FRIENDLY -> if (cleanName.isNotEmpty()) "بریم بترکونیم $cleanName!" else "بزن بریم دنبال هدف‌ها!"
            AppLanguageTone.ENGLISH -> if (cleanName.isNotEmpty()) "$cleanName's Goal Path" else "Your Success Path"
        }
    }

    fun pickLocalized(
        tone: AppLanguageTone,
        formal: String,
        friendly: String,
        english: String
    ): String = when (tone) {
        AppLanguageTone.PERSIAN_FORMAL -> formal
        AppLanguageTone.PERSIAN_FRIENDLY -> friendly
        AppLanguageTone.ENGLISH -> english
    }

    val shamsiMonths: List<String> = listOf(
        "فروردین", "اردیبهشت", "خرداد", "تیر", "مرداد", "شهریور",
        "مهر", "آبان", "آذر", "دی", "بهمن", "اسفند"
    )

    fun currentShamsiYear(): Int {
        val cal = Calendar.getInstance()
        val gy = cal.get(Calendar.YEAR)
        val gm = cal.get(Calendar.MONTH) + 1
        val gd = cal.get(Calendar.DAY_OF_MONTH)
        return gregorianToJalali(gy, gm, gd)[0]
    }

    fun calculateShamsiAge(birthYear: Int): Int {
        val currentYear = currentShamsiYear()
        return (currentYear - birthYear).coerceIn(5, 110)
    }

    fun gregorianToJalali(gy: Int, gm: Int, gd: Int): IntArray {
        val gdm = intArrayOf(0, 31, 59, 90, 120, 151, 181, 212, 243, 273, 304, 334)
        val gy2 = if (gm > 2) gy + 1 else gy
        var days = 355666 + (365 * gy) + ((gy2 + 3) / 4) - ((gy2 + 99) / 100) + ((gy2 + 399) / 400) + gd + gdm[gm - 1]
        var jy = -1595 + (33 * (days / 12053))
        days %= 12053
        jy += 4 * (days / 1461)
        days %= 1461
        if (days > 365) {
            jy += (days - 1) / 365
            days = (days - 1) % 365
        }
        val jm = if (days < 186) 1 + (days / 31) else 7 + ((days - 186) / 30)
        val jd = 1 + if (days < 186) (days % 31) else ((days - 186) % 30)
        return intArrayOf(jy, jm, jd)
    }

    fun todayKey(): String = dateKeyForOffset(0)

    fun yesterdayKey(): String = dateKeyForOffset(-1)

    fun dateKeyForOffset(dayOffset: Int): String {
        val cal = Calendar.getInstance(Locale.US).apply {
            add(Calendar.DAY_OF_YEAR, dayOffset)
        }
        return String.format(
            Locale.US,
            "%04d-%02d-%02d",
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun recentDateKeys(days: Int): List<Pair<String, String>> {
        return ((1 - days)..0).map { offset ->
            val cal = Calendar.getInstance(Locale.US).apply {
                add(Calendar.DAY_OF_YEAR, offset)
            }
            val key = String.format(
                Locale.US,
                "%04d-%02d-%02d",
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH) + 1,
                cal.get(Calendar.DAY_OF_MONTH)
            )
            val jalali = gregorianToJalali(
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH) + 1,
                cal.get(Calendar.DAY_OF_MONTH)
            )
            val shortLabel = "${jalali[1]}/${jalali[2]}"
            key to shortLabel
        }
    }

    fun secondsUntilMidnight(): Long {
        val now = Calendar.getInstance()
        val midnight = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return ((midnight.timeInMillis - now.timeInMillis) / 1000L).coerceAtLeast(0L)
    }

    fun formatCountdown(totalSeconds: Long, usePersianDigits: Boolean): String {
        val h = totalSeconds / 3600
        val m = (totalSeconds % 3600) / 60
        val s = totalSeconds % 60
        val raw = String.format(Locale.US, "%02d:%02d:%02d", h, m, s)
        return formatDigits(raw, usePersianDigits)
    }

    private val finglishToPersianMap = listOf(
        "kh" to "خ", "sh" to "ش", "ch" to "چ", "zh" to "ژ", "gh" to "غ",
        "oo" to "و", "ee" to "ی", "aa" to "آ",
        "a" to "ا", "b" to "ب", "p" to "پ", "t" to "ت", "s" to "س",
        "j" to "ج", "h" to "ه", "d" to "د", "r" to "ر", "z" to "ز",
        "f" to "ف", "q" to "ق", "k" to "ک", "g" to "گ", "l" to "ل",
        "m" to "م", "n" to "ن", "v" to "و", "w" to "و", "y" to "ی",
        "i" to "ی", "o" to "و", "u" to "و", "e" to "ه"
    )

    fun convertFinglishToPersian(input: String): String {
        var result = input.lowercase(Locale.US)
        for ((lat, fa) in finglishToPersianMap) {
            result = result.replace(lat, fa)
        }
        return result
    }

    private val enKeyboardToFa = mapOf(
        'q' to 'ض', 'w' to 'ص', 'e' to 'ث', 'r' to 'ق', 't' to 'ف', 'y' to 'غ', 'u' to 'ع', 'i' to 'ه', 'o' to 'خ', 'p' to 'ح',
        '[' to 'ج', ']' to 'چ', 'a' to 'ش', 's' to 'س', 'd' to 'ی', 'f' to 'ب', 'g' to 'ل', 'h' to 'ا', 'j' to 'ت', 'k' to 'ن',
        'l' to 'م', ';' to 'ک', '\'' to 'گ', 'z' to 'ظ', 'x' to 'ط', 'c' to 'ز', 'v' to 'ر', 'b' to 'ذ', 'n' to 'د', 'm' to 'پ',
        ',' to 'و', '.' to '.'
    )

    fun fixEnglishKeyboardToPersian(input: String): String =
        input.map { ch -> enKeyboardToFa[ch.lowercaseChar()] ?: ch }.joinToString("")

    fun reverseText(input: String): String = input.reversed()
}
