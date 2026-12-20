package ir.chai.focus.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.chai.focus.Goal
import ir.chai.focus.R

/** عدد به فارسی */
fun faNum(n: Int): String {
    val digits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')
    return n.toString().map { if (it.isDigit()) digits[it - '0'] else it }.joinToString("")
}

/** ساعت «۰۸:۳۰» — همیشه دو رقمی */
fun faTime(h: Int, m: Int): String = faNum(h).padStart(2, '۰') + ":" + faNum(m).padStart(2, '۰')

/** آیکون خطی هر هدف */
fun goalIconRes(goal: Goal): Int = when (goal) {
    Goal.STUDY -> R.drawable.ic_ln_study
    Goal.BOOK -> R.drawable.ic_ln_book
    Goal.WORK -> R.drawable.ic_ln_work
    Goal.GYM -> R.drawable.ic_ln_gym
    Goal.SLEEP -> R.drawable.ic_ln_sleep
}

/** آیکون خطی با اندازه و رنگ دلخواه */
@Composable
fun LineIcon(
    res: Int,
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 20.dp,
    description: String? = null
) {
    Icon(
        painter = painterResource(res),
        contentDescription = description,
        tint = tint,
        modifier = modifier.size(size)
    )
}

/** فشردن نرم — دکمه‌ها و کاشی‌ها هنگام لمس کمی کوچک می‌شوند */
@Composable
fun Modifier.chaiPress(interaction: MutableInteractionSource, scaleDown: Float = 0.96f): Modifier {
    val pressed by interaction.collectIsPressedAsState()
    val s by animateFloatAsState(
        targetValue = if (pressed) scaleDown else 1f,
        animationSpec = spring(stiffness = 650f),
        label = "chaiPress"
    )
    return this.graphicsLayer {
        scaleX = s
        scaleY = s
    }
}

/** متن ریز بالای عنوان‌ها */
@Composable
fun Overline(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium.copy(fontSize = 10.5.sp, letterSpacing = 0.1.sp),
        color = Chai.Ink2,
        modifier = modifier
    )
}

/** سرصفحهٔ صفحه‌ها: بالانویس + عنوان + توضیح اختیاری */
@Composable
fun PageHead(overline: String, title: String, subtitle: String? = null, modifier: Modifier = Modifier) {
    androidx.compose.foundation.layout.Column(
        modifier = modifier.fillMaxWidth().padding(start = 2.dp, end = 2.dp, top = 2.dp, bottom = 12.dp)
    ) {
        Overline(overline)
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium.copy(fontSize = 25.sp, lineHeight = 35.sp),
            color = Chai.Ink,
            modifier = Modifier.padding(top = 2.dp)
        )
        if (subtitle != null) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp, lineHeight = 21.sp),
                color = Chai.Ink2,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

/** کنترل سگمنتی کاغذی (تم، مدت، …) */
@Composable
fun <T> ChaiSegment(
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 11.5.sp,
    verticalPadding: Dp = 6.dp
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Chai.Surface2)
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        options.forEach { (value, label) ->
            val on = value == selected
            val bg by animateColorAsState(
                targetValue = if (on) Chai.Surface else Color.Transparent,
                animationSpec = tween(160),
                label = "segBg"
            )
            val fg by animateColorAsState(
                targetValue = if (on) Chai.Ink else Chai.Ink2,
                animationSpec = tween(160),
                label = "segFg"
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(9.dp))
                    .background(bg)
                    .clickable { onSelect(value) }
                    .padding(vertical = verticalPadding, horizontal = 1.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium.copy(fontSize = fontSize, lineHeight = fontSize * 1.5f),
                    fontWeight = if (on) FontWeight.Bold else FontWeight.Medium,
                    color = fg,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}

/** کلید روشن/خاموش کاغذی — ۴۱×۲۴ با دایرهٔ ۱۸ */
@Composable
fun ChaiSwitch(checked: Boolean, onChange: (Boolean) -> Unit, modifier: Modifier = Modifier) {
    val dir = LocalLayoutDirection.current
    val travel = 17.dp
    val thumbOffset by animateDpAsState(
        targetValue = when {
            !checked -> 0.dp
            dir == LayoutDirection.Rtl -> -travel
            else -> travel
        },
        animationSpec = tween(180),
        label = "switchThumb"
    )
    val track by animateColorAsState(
        targetValue = if (checked) Chai.SelectBg else Chai.Line,
        animationSpec = tween(180),
        label = "switchTrack"
    )
    val thumb by animateColorAsState(
        targetValue = if (checked) Chai.SelectFg else Chai.Surface,
        animationSpec = tween(180),
        label = "switchThumbColor"
    )
    Box(
        modifier = modifier
            .width(41.dp)
            .height(24.dp)
            .clip(CircleShape)
            .background(track)
            .clickable { onChange(!checked) }
            .padding(3.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .padding(start = 0.dp)
                .graphicsLayer { translationX = thumbOffset.toPx() }
                .size(18.dp)
                .clip(CircleShape)
                .background(thumb)
        )
    }
}

/** ردیف ریز «برچسب · مقدار» برای پانویس‌ها */
@Composable
fun FootDot(active: Boolean = true) {
    Box(
        Modifier
            .size(3.dp)
            .clip(CircleShape)
            .background(if (active) Chai.Amber.copy(alpha = 0.8f) else Chai.Ink2)
    )
}

/** متن ریز وسط‌چین */
@Composable
fun FinePrint(text: String, modifier: Modifier = Modifier, color: Color = Chai.Ink2) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, lineHeight = 17.sp),
        color = color,
        textAlign = TextAlign.Center,
        modifier = modifier.fillMaxWidth()
    )
}

/** خط‌چین افقی (برای بلیت و نمودار) */
@Composable
fun DashedDivider(color: Color = Chai.Line, modifier: Modifier = Modifier) {
    androidx.compose.foundation.Canvas(modifier = modifier.fillMaxWidth().height(1.dp)) {
        drawLine(
            color = color,
            start = androidx.compose.ui.geometry.Offset(0f, size.height / 2f),
            end = androidx.compose.ui.geometry.Offset(size.width, size.height / 2f),
            strokeWidth = 1.5.dp.toPx(),
            pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(8f, 7f), 0f)
        )
    }
}

/** کاشی کوچک آیکون‌دار در ردیف‌های تنظیمات */
@Composable
fun IconTile(
    res: Int,
    tint: Color,
    bg: Color,
    modifier: Modifier = Modifier,
    size: Dp = 32.dp,
    iconSize: Dp = 18.dp
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(10.dp))
            .background(bg),
        contentAlignment = Alignment.Center
    ) {
        LineIcon(res, tint, size = iconSize)
    }
}

/** خالی نگه‌داشتن سطح برای هم‌ترازی */
@Composable
fun HorizontalRule(color: Color = Chai.Line, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth().height(1.dp).background(color))
}

/** رنگ‌های آیکون کاشی بر اساس نوع */
object TileTone {
    val neutral: Pair<Color, Color> @Composable get() = Chai.Surface2 to Chai.Ink2
    val amber: Pair<Color, Color> @Composable get() = Chai.AmberSoft to Chai.AmberStrong
    val ok: Pair<Color, Color> @Composable get() = Chai.OkBg to Chai.OkFg
    val danger: Pair<Color, Color> @Composable get() = Chai.DangerSoft to Chai.Danger
}
