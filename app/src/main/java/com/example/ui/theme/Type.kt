package com.example.ui.theme

import android.graphics.Typeface
import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AppFontChoice
import java.io.File

val VazirmatnFontFamily = FontFamily(
    Font(R.font.vazirmatn, FontWeight.Normal),
    Font(R.font.vazirmatn, FontWeight.Medium),
    Font(R.font.vazirmatn, FontWeight.SemiBold),
    Font(R.font.vazirmatn, FontWeight.Bold)
)

val LalezarFontFamily = FontFamily(
    Font(R.font.lalezar, FontWeight.Normal),
    Font(R.font.lalezar, FontWeight.Bold)
)

val CairoFontFamily = FontFamily(
    Font(R.font.cairo, FontWeight.Normal),
    Font(R.font.cairo, FontWeight.Bold)
)

val ReadexProFontFamily = FontFamily(
    Font(R.font.readex_pro, FontWeight.Normal),
    Font(R.font.readex_pro, FontWeight.Bold)
)

val RubikFontFamily = FontFamily(
    Font(R.font.rubik, FontWeight.Normal),
    Font(R.font.rubik, FontWeight.Bold)
)

val PlusJakartaFontFamily = FontFamily(
    Font(R.font.plus_jakarta_sans, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans, FontWeight.Bold)
)

fun resolveBodyFontFamily(choice: AppFontChoice, customFontPath: String): FontFamily {
    return when (choice) {
        AppFontChoice.VAZIRMATN -> VazirmatnFontFamily
        AppFontChoice.LALEZAR -> LalezarFontFamily
        AppFontChoice.CAIRO -> CairoFontFamily
        AppFontChoice.READEX_PRO -> ReadexProFontFamily
        AppFontChoice.RUBIK -> RubikFontFamily
        AppFontChoice.PLUS_JAKARTA_SANS -> PlusJakartaFontFamily
        AppFontChoice.CUSTOM -> {
            val file = customFontPath.takeIf { it.isNotBlank() }?.let(::File)
            if (file != null && file.exists() && file.canRead()) {
                try {
                    FontFamily(Typeface.createFromFile(file))
                } catch (_: Exception) {
                    VazirmatnFontFamily
                }
            } else {
                VazirmatnFontFamily
            }
        }
    }
}

fun buildAppTypography(
    fontChoice: AppFontChoice = AppFontChoice.VAZIRMATN,
    customFontPath: String = "",
    scale: Float = 1.0f
): Typography {
    val bodyFamily = resolveBodyFontFamily(fontChoice, customFontPath)
    val displayFamily = if (fontChoice == AppFontChoice.VAZIRMATN) LalezarFontFamily else bodyFamily
    val s = scale.coerceIn(0.85f, 1.25f)

    return Typography(
        displaySmall = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.Normal,
            fontSize = (32f * s).sp,
            lineHeight = (40f * s).sp
        ),
        headlineMedium = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.Normal,
            fontSize = (24f * s).sp,
            lineHeight = (32f * s).sp
        ),
        headlineSmall = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (21f * s).sp,
            lineHeight = (29f * s).sp
        ),
        titleLarge = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (19f * s).sp,
            lineHeight = (27f * s).sp
        ),
        titleMedium = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = (16f * s).sp,
            lineHeight = (24f * s).sp
        ),
        titleSmall = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = (14f * s).sp,
            lineHeight = (20f * s).sp
        ),
        bodyLarge = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Normal,
            fontSize = (15f * s).sp,
            lineHeight = (24f * s).sp
        ),
        bodyMedium = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Normal,
            fontSize = (14f * s).sp,
            lineHeight = (22f * s).sp
        ),
        bodySmall = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Normal,
            fontSize = (12f * s).sp,
            lineHeight = (18f * s).sp
        ),
        labelLarge = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = (14f * s).sp,
            lineHeight = (20f * s).sp
        ),
        labelMedium = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Medium,
            fontSize = (12f * s).sp,
            lineHeight = (16f * s).sp
        ),
        labelSmall = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Medium,
            fontSize = (11f * s).sp,
            lineHeight = (16f * s).sp
        )
    )
}

val AppTypography = buildAppTypography()
