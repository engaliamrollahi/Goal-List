package com.example

import com.example.model.AppLanguageTone
import com.example.model.EconomyState
import com.example.util.LocalizationHelper
import org.junit.Assert.*
import org.junit.Test

/**
 * Local JVM unit tests for core v1.5 logic.
 */
class ExampleUnitTest {
    @Test
    fun addition_isCorrect() {
        assertEquals(4, 2 + 2)
    }

    @Test
    fun localizationHelper_formatsDigitsShamsiDatesAndConverters() {
        assertEquals("۱۲۳", LocalizationHelper.formatNumber(123, true))
        assertEquals("123", LocalizationHelper.formatNumber(123, false))

        val jalali = LocalizationHelper.gregorianToJalali(2025, 3, 21)
        assertEquals(1404, jalali[0])
        assertEquals(1, jalali[1])
        assertEquals(1, jalali[2])

        assertEquals("سلم", LocalizationHelper.convertFinglishToPersian("slm"))
        assertEquals("سلام", LocalizationHelper.fixEnglishKeyboardToPersian("sghl"))
        assertEquals("فده", LocalizationHelper.reverseText("هدف"))
        assertEquals(
            "Your Success Path",
            LocalizationHelper.heroTitleByTone(AppLanguageTone.ENGLISH, "")
        )
    }

    @Test
    fun economyState_calculatesLevelXpAndIncrementalCoffeeRecovery() {
        val state = EconomyState(coins = 120, hearts = 5, coffee = 9, xp = 550)
        assertEquals(3, state.level)
        assertEquals(150, state.currentLevelXp)
        assertEquals(200, state.nextLevelXpTarget)
        assertEquals(19, state.coffeeRecoveryMinutesForNextUnit)

        val fullCoffee = EconomyState(coffee = 10)
        assertEquals(0, fullCoffee.coffeeRecoveryMinutesForNextUnit)
    }
}
