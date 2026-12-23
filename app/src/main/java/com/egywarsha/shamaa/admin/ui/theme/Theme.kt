package com.egywarsha.shamaa.admin.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.sp
import com.egywarsha.shamaa.admin.R

val Amiri = FontFamily(
    Font(R.font.amiri_regular, FontWeight.Normal),
    Font(R.font.amiri_bold, FontWeight.Bold),
)

val Tajawal = FontFamily(
    Font(R.font.tajawal_regular, FontWeight.Normal),
    Font(R.font.tajawal_medium, FontWeight.Medium),
    Font(R.font.tajawal_bold, FontWeight.Bold),
)

data class ShamaaColors(
    val night: Boolean,
    val base: Color,
    val card: Color,
    val raised: Color,
    val raised2: Color,
    val line: Color,
    val lineStrong: Color,
    val gold: Color,
    val goldHi: Color,
    val goldDeep: Color,
    val onGold: Color,
    val wash: Color,
    val text: Color,
    val text2: Color,
    val text3: Color,
    val danger: Color,
    val dangerWash: Color,
    val success: Color,
    val successWash: Color,
    val warn: Color,
    val warnWash: Color,
    val nav: Color,
)

val NightColors = ShamaaColors(
    night = true,
    base = Color(0xFF14100C),
    card = Color(0xFF1E1710),
    raised = Color(0xFF261D14),
    raised2 = Color(0xFF2E2418),
    line = Color(0x14F6E8D2),
    lineStrong = Color(0x29F6E8D2),
    gold = Color(0xFFD9A54E),
    goldHi = Color(0xFFF0C878),
    goldDeep = Color(0xFFB8842F),
    onGold = Color(0xFF17110A),
    wash = Color(0x1FD9A54E),
    text = Color(0xFFF7EFE2),
    text2 = Color(0xFFD6C7B2),
    text3 = Color(0xFFA4957F),
    danger = Color(0xFFE2743C),
    dangerWash = Color(0x24E2743C),
    success = Color(0xFF7FBF8B),
    successWash = Color(0x247FBF8B),
    warn = Color(0xFFE8B04B),
    warnWash = Color(0x24E8B04B),
    nav = Color(0xFF120E0A),
)

val DayColors = ShamaaColors(
    night = false,
    base = Color(0xFFFBF7F0),
    card = Color(0xFFFFFFFF),
    raised = Color(0xFFF5EDE1),
    raised2 = Color(0xFFEDE2D2),
    line = Color(0x1F6B4E28),
    lineStrong = Color(0x336B4E28),
    gold = Color(0xFF9A6C22),
    goldHi = Color(0xFF7E5718),
    goldDeep = Color(0xFF6B4A12),
    onGold = Color(0xFFFFFBF3),
    wash = Color(0x269A6C22),
    text = Color(0xFF1A1410),
    text2 = Color(0xFF5C4B36),
    text3 = Color(0xFF6E5B45),
    danger = Color(0xFFB24A1C),
    dangerWash = Color(0x1FB24A1C),
    success = Color(0xFF2F7D46),
    successWash = Color(0x1F2F7D46),
    warn = Color(0xFF8A6212),
    warnWash = Color(0x1F8A6212),
    nav = Color(0xFFF3EADB),
)

val LocalShamaaColors = staticCompositionLocalOf { NightColors }

private fun typography(c: ShamaaColors): Typography = Typography(
    displayLarge = TextStyle(fontFamily = Amiri, fontWeight = FontWeight.Bold, fontSize = 40.sp, lineHeight = 52.sp, color = c.text),
    displayMedium = TextStyle(fontFamily = Amiri, fontWeight = FontWeight.Bold, fontSize = 32.sp, lineHeight = 44.sp, color = c.text),
    headlineLarge = TextStyle(fontFamily = Amiri, fontWeight = FontWeight.Bold, fontSize = 28.sp, lineHeight = 38.sp, color = c.text),
    headlineMedium = TextStyle(fontFamily = Amiri, fontWeight = FontWeight.Bold, fontSize = 24.sp, lineHeight = 34.sp, color = c.text),
    headlineSmall = TextStyle(fontFamily = Amiri, fontWeight = FontWeight.Bold, fontSize = 20.sp, lineHeight = 30.sp, color = c.text),
    titleLarge = TextStyle(fontFamily = Tajawal, fontWeight = FontWeight.Bold, fontSize = 18.sp, lineHeight = 26.sp, color = c.text),
    titleMedium = TextStyle(fontFamily = Tajawal, fontWeight = FontWeight.Medium, fontSize = 16.sp, lineHeight = 24.sp, color = c.text),
    titleSmall = TextStyle(fontFamily = Tajawal, fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 20.sp, color = c.text2),
    bodyLarge = TextStyle(fontFamily = Tajawal, fontWeight = FontWeight.Normal, fontSize = 15.sp, lineHeight = 24.sp, color = c.text),
    bodyMedium = TextStyle(fontFamily = Tajawal, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 22.sp, color = c.text2),
    bodySmall = TextStyle(fontFamily = Tajawal, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 18.sp, color = c.text3),
    labelLarge = TextStyle(fontFamily = Tajawal, fontWeight = FontWeight.Bold, fontSize = 14.sp, lineHeight = 20.sp, color = c.text),
    labelMedium = TextStyle(fontFamily = Tajawal, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp, color = c.text2),
    labelSmall = TextStyle(fontFamily = Tajawal, fontWeight = FontWeight.Medium, fontSize = 11.sp, lineHeight = 14.sp, color = c.text3),
)

@Composable
fun ShamaaTheme(
    night: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val c = if (night) NightColors else DayColors
    val scheme = if (night) darkColorScheme(
        primary = c.gold,
        onPrimary = c.onGold,
        secondary = c.goldDeep,
        background = c.base,
        onBackground = c.text,
        surface = c.card,
        onSurface = c.text,
        surfaceVariant = c.raised,
        onSurfaceVariant = c.text2,
        outline = c.lineStrong,
        error = c.danger,
    ) else lightColorScheme(
        primary = c.gold,
        onPrimary = c.onGold,
        secondary = c.goldDeep,
        background = c.base,
        onBackground = c.text,
        surface = c.card,
        onSurface = c.text,
        surfaceVariant = c.raised,
        onSurfaceVariant = c.text2,
        outline = c.lineStrong,
        error = c.danger,
    )

    CompositionLocalProvider(
        LocalShamaaColors provides c,
        LocalLayoutDirection provides LayoutDirection.Rtl,
    ) {
        MaterialTheme(
            colorScheme = scheme,
            typography = typography(c),
            content = content,
        )
    }
}
