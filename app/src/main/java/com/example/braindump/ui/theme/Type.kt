package com.example.braindump.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import androidx.compose.ui.unit.sp
import com.example.braindump.R

private val provider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage   = "com.google.android.gms",
    certificates      = R.array.com_google_android_gms_fonts_certs
)

val DmSans = FontFamily(
    Font(GoogleFont("DM Sans"), provider, FontWeight.Normal),
    Font(GoogleFont("DM Sans"), provider, FontWeight.Medium),
    Font(GoogleFont("DM Sans"), provider, FontWeight.SemiBold),
)

// Usado por Theme.kt para montar a typography dinâmica
@Composable
fun getTypography(textPrimary: Color, textSecondary: Color): Typography {
    return Typography(
        bodyLarge = TextStyle(
            fontFamily    = DmSans,
            fontWeight    = FontWeight.Normal,
            fontSize      = 16.sp,
            lineHeight    = 24.sp,
            letterSpacing = 0.sp,
            color         = textPrimary
        ),
        bodyMedium = TextStyle(
            fontFamily    = DmSans,
            fontWeight    = FontWeight.Normal,
            fontSize      = 14.sp,
            lineHeight    = 20.sp,
            letterSpacing = 0.sp,
            color         = textPrimary
        ),
        bodySmall = TextStyle(
            fontFamily    = DmSans,
            fontWeight    = FontWeight.Normal,
            fontSize      = 12.sp,
            lineHeight    = 16.sp,
            letterSpacing = 0.sp,
            color         = textSecondary
        ),
        titleLarge = TextStyle(
            fontFamily    = DmSans,
            fontWeight    = FontWeight.SemiBold,
            fontSize      = 22.sp,
            lineHeight    = 28.sp,
            letterSpacing = (-0.5).sp,
            color         = textPrimary
        ),
        titleMedium = TextStyle(
            fontFamily    = DmSans,
            fontWeight    = FontWeight.Medium,
            fontSize      = 18.sp,
            lineHeight    = 24.sp,
            letterSpacing = (-0.3).sp,
            color         = textPrimary
        ),
        labelSmall = TextStyle(
            fontFamily    = DmSans,
            fontWeight    = FontWeight.Medium,
            fontSize      = 11.sp,
            lineHeight    = 16.sp,
            letterSpacing = 0.sp,
            color         = textSecondary
        )
    )
}
