package ir.chai.focus.ui

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import ir.chai.focus.R

/* ─────────────────────── «فنجان و دفتر» — کاغذ، جوهر، چای ───────────────────────
 *
 * پالت از موکاپ تأییدشدهٔ ۲.۱ گرفته شده است:
 * کاغذ گرم، جوهر کاجی، چایِ دم‌کشیده و یک زعفرانِ آرام.
 * هر رنگ از پالت تم فعال خوانده می‌شود، پس هیچ صفحه‌ای رنگ ثابتِ ناخوانا ندارد.
 */

private data class Palette(
    val bg: Color,
    val surface: Color,
    val surface2: Color,
    val ink: Color,
    val ink2: Color,
    val line: Color,
    val selectBg: Color,
    val selectFg: Color,
    val sage: Color,
    val okBg: Color,
    val okFg: Color,
    val amber: Color,
    val amberStrong: Color,
    val amberSoft: Color,
    val tea: Color,
    val teaDeep: Color,
    val ctaFrom: Color,
    val ctaTo: Color,
    val ctaFg: Color,
    val danger: Color,
    val dangerSoft: Color,
    val streakBg: Color,
    val streakBorder: Color,
    val streakInk: Color,
    val streakInk2: Color,
    val streakAmber: Color,
    val logoTile: Color,
    val logoCup: Color,
    val logoRim: Color,
    val steam: Color,
    val blockBg: Color
)

private val LightPalette = Palette(
    bg = Color(0xFFF4ECDD),
    surface = Color(0xFFFBF7EF),
    surface2 = Color(0xFFECE3D2),
    ink = Color(0xFF16322C),
    ink2 = Color(0xFF68766F),
    line = Color(0xFFDDD0BA),
    selectBg = Color(0xFF173F38),
    selectFg = Color(0xFFF7F0E0),
    sage = Color(0xFFDFE8DC),
    okBg = Color(0xFFDFE8DC),
    okFg = Color(0xFF173F38),
    amber = Color(0xFFC07428),
    amberStrong = Color(0xFFA1551B),
    amberSoft = Color(0xFFF3E3CB),
    tea = Color(0xFFC4752A),
    teaDeep = Color(0xFF96491A),
    ctaFrom = Color(0xFFBC6A2A),
    ctaTo = Color(0xFF9A4D1B),
    ctaFg = Color(0xFFFFF8EC),
    danger = Color(0xFFB8453C),
    dangerSoft = Color(0x1AB8453C),
    streakBg = Color(0xFF173F38),
    streakBorder = Color(0xFF173F38),
    streakInk = Color(0xFFF7F0E0),
    streakInk2 = Color(0xFFB4CCC4),
    streakAmber = Color(0xFFF0B25A),
    logoTile = Color(0xFFE8DECB),
    logoCup = Color(0xFFFBF5E8),
    logoRim = Color(0xFF8B5E3C),
    steam = Color(0x948B5E3C),
    blockBg = Color(0xFF0A1E1B)
)

private val DarkPalette = Palette(
    bg = Color(0xFF0C1513),
    surface = Color(0xFF13221E),
    surface2 = Color(0xFF1B2E28),
    ink = Color(0xFFF2EBDC),
    ink2 = Color(0xFF9AACA2),
    line = Color(0xFF263B34),
    selectBg = Color(0xFF2C6C5E),
    selectFg = Color(0xFFF6F1E3),
    sage = Color(0xFF1F3A33),
    okBg = Color(0xFF1F3A33),
    okFg = Color(0xFF93D6C2),
    amber = Color(0xFFE8A24C),
    amberStrong = Color(0xFFF0B25A),
    amberSoft = Color(0xFF2A2418),
    tea = Color(0xFFE3A04A),
    teaDeep = Color(0xFFC0712A),
    ctaFrom = Color(0xFFF0B55E),
    ctaTo = Color(0xFFD68E37),
    ctaFg = Color(0xFF1F1407),
    danger = Color(0xFFF08A7E),
    dangerSoft = Color(0x1FF08A7E),
    streakBg = Color(0xFF183830),
    streakBorder = Color(0xFF2A5046),
    streakInk = Color(0xFFF7F0E0),
    streakInk2 = Color(0xFFAAC6BD),
    streakAmber = Color(0xFFF0B25A),
    logoTile = Color(0xFF172621),
    logoCup = Color(0xFF1C2D27),
    logoRim = Color(0xFFCFA075),
    steam = Color(0x85F0B25A),
    blockBg = Color(0xFF08110F)
)

/**
 * رنگ‌های برند چای. هر رنگ از پالت تم فعال خوانده می‌شود.
 * نام‌های قدیمی (Teal/Soft/Milk/...) هم برای سازگاری باقی مانده‌اند.
 */
object Chai {
    private val darkState = mutableStateOf(false)

    fun setDark(value: Boolean) {
        if (darkState.value != value) darkState.value = value
    }

    val isDark: Boolean get() = darkState.value

    private val p: Palette get() = if (darkState.value) DarkPalette else LightPalette

    /* کاغذ و جوهر */
    val Bg get() = p.bg
    val Surface get() = p.surface
    val Surface2 get() = p.surface2
    val Ink get() = p.ink
    val Ink2 get() = p.ink2
    val Text get() = p.ink
    val Text2 get() = p.ink2
    val Line get() = p.line

    /* انتخاب و سبز کاجی */
    val SelectBg get() = p.selectBg
    val SelectFg get() = p.selectFg
    val Primary get() = p.selectBg
    val Teal get() = p.selectBg
    val Primary2 get() = p.amber
    val Soft get() = p.sage
    val Sage get() = p.sage
    val OkBg get() = p.okBg
    val OkFg get() = p.okFg

    /* چای و زعفران */
    val Amber get() = p.amber
    val AmberStrong get() = p.amberStrong
    val AmberSoft get() = p.amberSoft
    val Tea get() = p.tea
    val TeaDeep get() = p.teaDeep
    val Gold get() = p.amber
    val Gold2 get() = p.streakAmber
    val Milk get() = p.surface2

    /* CTA */
    val CtaFrom get() = p.ctaFrom
    val CtaTo get() = p.ctaTo
    val CtaFg get() = p.ctaFg
    val CtaBrush: Brush get() = Brush.linearGradient(listOf(p.ctaFrom, p.ctaTo))

    /* وضعیت‌ها */
    val Danger get() = p.danger
    val DangerSoft get() = p.dangerSoft
    val BlockBg get() = p.blockBg

    /* پنل استراک */
    val StreakBg get() = p.streakBg
    val StreakBorder get() = p.streakBorder
    val StreakInk get() = p.streakInk
    val StreakInk2 get() = p.streakInk2
    val StreakAmber get() = p.streakAmber

    /* لوگو */
    val LogoTile get() = p.logoTile
    val LogoCup get() = p.logoCup
    val LogoRim get() = p.logoRim
    val SteamColor get() = p.steam

    /* سازگاری با کدهای قبلی */
    val HeroTop get() = p.streakBg
    val HeroMid get() = p.selectBg
    val HeroBottom get() = p.teaDeep
    val OnHero get() = p.streakInk
    val heroBrush: Brush get() = Brush.verticalGradient(listOf(p.streakBg, p.selectBg, p.teaDeep))

    fun goldSoft(alpha: Float = 0.16f): Color = p.amber.copy(alpha = alpha)
    fun primarySoft(alpha: Float = 0.12f): Color = p.selectBg.copy(alpha = alpha)
}

/* ───────────────────────── فونت ───────────────────────── */
private val Vazir = FontFamily(
    Font(R.font.vazirmatn_regular, FontWeight.Normal),
    Font(R.font.vazirmatn_medium, FontWeight.Medium),
    Font(R.font.vazirmatn_bold, FontWeight.Bold)
)

val ChaiTypography = Typography(
    displaySmall = TextStyle(fontFamily = Vazir, fontWeight = FontWeight.Bold, fontSize = 34.sp, lineHeight = 46.sp),
    headlineLarge = TextStyle(fontFamily = Vazir, fontWeight = FontWeight.Bold, fontSize = 28.sp, lineHeight = 40.sp),
    headlineMedium = TextStyle(fontFamily = Vazir, fontWeight = FontWeight.Bold, fontSize = 25.sp, lineHeight = 37.sp),
    headlineSmall = TextStyle(fontFamily = Vazir, fontWeight = FontWeight.Bold, fontSize = 21.sp, lineHeight = 32.sp),
    titleLarge = TextStyle(fontFamily = Vazir, fontWeight = FontWeight.Bold, fontSize = 18.sp, lineHeight = 28.sp),
    titleMedium = TextStyle(fontFamily = Vazir, fontWeight = FontWeight.Medium, fontSize = 15.sp, lineHeight = 25.sp),
    titleSmall = TextStyle(fontFamily = Vazir, fontWeight = FontWeight.Medium, fontSize = 13.sp, lineHeight = 21.sp),
    bodyLarge = TextStyle(fontFamily = Vazir, fontSize = 14.5.sp, lineHeight = 25.sp),
    bodyMedium = TextStyle(fontFamily = Vazir, fontSize = 13.sp, lineHeight = 23.sp),
    bodySmall = TextStyle(fontFamily = Vazir, fontSize = 11.5.sp, lineHeight = 19.sp),
    labelLarge = TextStyle(fontFamily = Vazir, fontWeight = FontWeight.Medium, fontSize = 13.sp, lineHeight = 21.sp),
    labelMedium = TextStyle(fontFamily = Vazir, fontWeight = FontWeight.Medium, fontSize = 11.5.sp, lineHeight = 19.sp),
    labelSmall = TextStyle(fontFamily = Vazir, fontSize = 9.5.sp, lineHeight = 16.sp, textAlign = TextAlign.Center)
)

/* ───────────────────────── رنگ‌بندی متریال ───────────────────────── */
private val LightColors = lightColorScheme(
    primary = LightPalette.selectBg,
    onPrimary = LightPalette.selectFg,
    primaryContainer = LightPalette.sage,
    onPrimaryContainer = LightPalette.selectBg,
    secondary = LightPalette.amber,
    onSecondary = Color(0xFFFFF8EC),
    background = LightPalette.bg,
    onBackground = LightPalette.ink,
    surface = LightPalette.surface,
    onSurface = LightPalette.ink,
    surfaceVariant = LightPalette.surface2,
    onSurfaceVariant = LightPalette.ink2,
    outline = LightPalette.line,
    error = LightPalette.danger
)

private val DarkColors = darkColorScheme(
    primary = DarkPalette.selectBg,
    onPrimary = DarkPalette.selectFg,
    primaryContainer = DarkPalette.sage,
    onPrimaryContainer = DarkPalette.okFg,
    secondary = DarkPalette.amber,
    onSecondary = Color(0xFF1F1407),
    background = DarkPalette.bg,
    onBackground = DarkPalette.ink,
    surface = DarkPalette.surface,
    onSurface = DarkPalette.ink,
    surfaceVariant = DarkPalette.surface2,
    onSurfaceVariant = DarkPalette.ink2,
    outline = DarkPalette.line,
    error = DarkPalette.danger
)

@Composable
fun ChaiTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    Chai.setDark(darkTheme)

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            window.statusBarColor = Chai.Bg.toArgb()
            window.navigationBarColor = Chai.Bg.toArgb()
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !darkTheme
                isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = ChaiTypography,
        content = content
    )
}
