package com.dinhlam.sharebox.components

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.dinhlam.sharebox.R

/** Compose equivalents of the styles in res/values/text_styles.xml. */
object TextStyles {
    private val Roboto = FontFamily(
        Font(R.font.roboto, FontWeight.Normal),
        Font(R.font.roboto_medium, FontWeight.Medium),
    )

    // Body2's inherited size and letter spacing from Material Components.
    val TextBody = TextStyle(
        fontFamily = Roboto,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        letterSpacing = 0.0178571429.em,
    )

    val TextBodyMedium = TextBody.copy(fontWeight = FontWeight.Medium)
    val TextTitle = TextBody.copy(fontSize = 16.sp)
    val TextTitleMedium = TextBodyMedium.copy(fontSize = 16.sp)

    val TextCaption = TextStyle(
        fontFamily = Roboto,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        letterSpacing = 0.0333333333.em,
    )

    val TextCaptionMedium = TextCaption.copy(fontWeight = FontWeight.Medium)

    val TextFontAwesomeRegular = TextBody.copy(
        fontFamily = FontFamily(Font(R.font.font_awesome_6_regular)),
    )
    val TextFontAwesomeBrandsRegular = TextBody.copy(
        fontFamily = FontFamily(Font(R.font.font_awesome_6_brands_regular)),
    )
    val TextFontAwesomeSolid = TextBody.copy(
        fontFamily = FontFamily(Font(R.font.font_awesome_6_solid)),
    )

    /** Maps app text styles onto Material 3 roles; icon styles are used directly. */
    val typography = Typography(
        bodyLarge = TextTitle,
        bodyMedium = TextBody,
        bodySmall = TextCaption,
        titleMedium = TextTitleMedium,
        titleSmall = TextBodyMedium,
        labelMedium = TextCaptionMedium,
        labelSmall = TextCaption,
    )
}
