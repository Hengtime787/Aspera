package com.aspera.space.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.aspera.space.R

    val FontNunitoSans = FontFamily(
        Font(R.font.nunito_sans_font, FontWeight.Normal)
    )

    val FontUbuntuSans = FontFamily(
        Font(R.font.ubuntu_sans_font, FontWeight.Normal),
                Font(R.font.ubuntu_sans_bold, FontWeight.Bold)
    )


// Set of Material typography styles to start with
val Typography = Typography(

    //general text, like in cards
    bodyLarge = TextStyle(
        fontFamily = FontNunitoSans,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp
    ),

    //elevated buttons and a few other elements
    // change back if readability is bad.
    labelLarge = TextStyle(
        fontFamily = FontUbuntuSans,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp
    )

)