package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

val SpaceGroteskFamily = FontFamily(
    Font(R.font.space_grotesk, FontWeight.Normal)
)

val PlusJakartaSansFamily = FontFamily(
    Font(R.font.plus_jakarta_sans, FontWeight.Normal)
)

val VazirmatnFamily = FontFamily(
    Font(R.font.vazirmatn_regular, FontWeight.Normal),
    Font(R.font.vazirmatn_medium, FontWeight.Medium),
    Font(R.font.vazirmatn_semibold, FontWeight.SemiBold),
    Font(R.font.vazirmatn_bold, FontWeight.Bold),
    Font(R.font.vazirmatn_extrabold, FontWeight.ExtraBold)
)

fun buildOpenGymTypography(isRtlScript: Boolean): Typography {
    if (isRtlScript) {
        // Modern Persian / Arabic typography using authentic multi-weight Vazirmatn:
        // - ExtraBold / Bold for clean geometric headlines & primary CTAs
        // - SemiBold / Medium for cards, tabs & chips
        // - Regular for crisp, readable body copy with 0.sp letterSpacing
        return Typography(
            displayLarge = TextStyle(
                fontFamily = VazirmatnFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 44.sp,
                lineHeight = 60.sp,
                letterSpacing = 0.sp
            ),
            displayMedium = TextStyle(
                fontFamily = VazirmatnFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 36.sp,
                lineHeight = 50.sp,
                letterSpacing = 0.sp
            ),
            displaySmall = TextStyle(
                fontFamily = VazirmatnFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 30.sp,
                lineHeight = 44.sp,
                letterSpacing = 0.sp
            ),
            headlineLarge = TextStyle(
                fontFamily = VazirmatnFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 26.sp,
                lineHeight = 38.sp,
                letterSpacing = 0.sp
            ),
            headlineMedium = TextStyle(
                fontFamily = VazirmatnFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                lineHeight = 34.sp,
                letterSpacing = 0.sp
            ),
            headlineSmall = TextStyle(
                fontFamily = VazirmatnFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 19.sp,
                lineHeight = 29.sp,
                letterSpacing = 0.sp
            ),
            titleLarge = TextStyle(
                fontFamily = VazirmatnFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                lineHeight = 28.sp,
                letterSpacing = 0.sp
            ),
            titleMedium = TextStyle(
                fontFamily = VazirmatnFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                lineHeight = 25.sp,
                letterSpacing = 0.sp
            ),
            titleSmall = TextStyle(
                fontFamily = VazirmatnFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                lineHeight = 22.sp,
                letterSpacing = 0.sp
            ),
            bodyLarge = TextStyle(
                fontFamily = VazirmatnFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 15.sp,
                lineHeight = 25.sp,
                letterSpacing = 0.sp
            ),
            bodyMedium = TextStyle(
                fontFamily = VazirmatnFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 13.5.sp,
                lineHeight = 22.sp,
                letterSpacing = 0.sp
            ),
            bodySmall = TextStyle(
                fontFamily = VazirmatnFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 12.sp,
                lineHeight = 19.sp,
                letterSpacing = 0.sp
            ),
            labelLarge = TextStyle(
                fontFamily = VazirmatnFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.5.sp,
                lineHeight = 20.sp,
                letterSpacing = 0.sp
            ),
            labelMedium = TextStyle(
                fontFamily = VazirmatnFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 11.5.sp,
                lineHeight = 17.sp,
                letterSpacing = 0.sp
            ),
            labelSmall = TextStyle(
                fontFamily = VazirmatnFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 10.5.sp,
                lineHeight = 15.sp,
                letterSpacing = 0.sp
            )
        )
    }

    return Typography(
        displayLarge = TextStyle(
            fontFamily = SpaceGroteskFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 48.sp,
            lineHeight = 56.sp,
            letterSpacing = (-0.5).sp
        ),
        displayMedium = TextStyle(
            fontFamily = SpaceGroteskFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 40.sp,
            lineHeight = 48.sp,
            letterSpacing = (-0.5).sp
        ),
        displaySmall = TextStyle(
            fontFamily = SpaceGroteskFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 32.sp,
            lineHeight = 38.sp,
            letterSpacing = (-0.5).sp
        ),
        headlineLarge = TextStyle(
            fontFamily = SpaceGroteskFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 28.sp,
            lineHeight = 36.sp
        ),
        headlineMedium = TextStyle(
            fontFamily = SpaceGroteskFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 24.sp,
            lineHeight = 32.sp
        ),
        headlineSmall = TextStyle(
            fontFamily = SpaceGroteskFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 20.sp,
            lineHeight = 28.sp
        ),
        titleLarge = TextStyle(
            fontFamily = SpaceGroteskFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            lineHeight = 24.sp
        ),
        titleMedium = TextStyle(
            fontFamily = PlusJakartaSansFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp,
            lineHeight = 22.sp
        ),
        titleSmall = TextStyle(
            fontFamily = PlusJakartaSansFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            lineHeight = 20.sp
        ),
        bodyLarge = TextStyle(
            fontFamily = PlusJakartaSansFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 15.sp,
            lineHeight = 22.sp
        ),
        bodyMedium = TextStyle(
            fontFamily = PlusJakartaSansFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 13.sp,
            lineHeight = 19.sp
        ),
        bodySmall = TextStyle(
            fontFamily = PlusJakartaSansFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 12.sp,
            lineHeight = 17.sp
        ),
        labelLarge = TextStyle(
            fontFamily = PlusJakartaSansFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
            lineHeight = 18.sp
        ),
        labelMedium = TextStyle(
            fontFamily = PlusJakartaSansFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            lineHeight = 15.sp
        ),
        labelSmall = TextStyle(
            fontFamily = PlusJakartaSansFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 10.sp,
            lineHeight = 14.sp
        )
    )
}
