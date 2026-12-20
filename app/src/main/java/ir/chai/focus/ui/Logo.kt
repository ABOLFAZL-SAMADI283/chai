package ir.chai.focus.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.min

/**
 * لوگوی «چای» — همان ماگ کرم با خط چای که از اول بوده، فقط رنگ‌هایش از پالت
 * «فنجان و دفتر» می‌آید. مسیرها دقیقاً همان‌های موکاپ تأییدشده هستند:
 *   دسته:  M88.33 42.69 A14 14 0 0 1 88.33 69.31
 *   بدنه:  M20 24 L74 24 L67.52 88 Q47 93 26.48 88 Z
 */

private fun mugBody(): Path = Path().apply {
    moveTo(20f, 24f)
    lineTo(74f, 24f)
    lineTo(67.52f, 88f)
    quadraticTo(47f, 93f, 26.48f, 88f)
    close()
}

/** رسم ماگ در مختصات SVG (viewBox ‎4 2 98 100‎) — داخل یک ترنسفورم دلخواه */
fun DrawScope.drawChaiMug(
    cup: Color,
    rim: Color,
    strokeW: Float = 4.6f,
    handleStrokeW: Float = 4.6f,
    fill: Float = -1f,
    teaTop: Color = Color(0xFFE9A44C),
    teaBottom: Color = Color(0xFFB05B20),
    surfaceLine: Color = Color(0x80FFF8EC)
) {
    val body = mugBody()
    // دستهٔ ماگ — قوس ۱۴۴ درجه، مرکز (۸۴، ۵۶)
    drawArc(
        color = rim,
        startAngle = -72f,
        sweepAngle = 144f,
        useCenter = false,
        topLeft = Offset(70f, 42f),
        size = Size(28f, 28f),
        style = Stroke(width = handleStrokeW, cap = StrokeCap.Round)
    )
    drawPath(body, color = cup)
    if (fill > 0f) {
        val level = 24f + (88f - 24f) * (1f - fill.coerceIn(0f, 1f))
        clipPath(body) {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(teaTop, teaBottom),
                    startY = level,
                    endY = 93f
                ),
                topLeft = Offset(10f, level),
                size = Size(80f, 93f - level)
            )
            drawRect(
                color = surfaceLine,
                topLeft = Offset(10f, level),
                size = Size(80f, 1.6f)
            )
        }
    }
    drawPath(
        body,
        color = rim,
        style = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
}

/**
 * لوگوی بزرگ (اسپلش و دربارهٔ چای) — ماگ با چایِ داخلش.
 * @param fill درصد پرشدن ماگ از ۰ تا ۱ (پیش‌فرض ۰٫۷۴ مثل موکاپ اسپلش)
 */
@Composable
fun ChaiLogo(
    modifier: Modifier = Modifier,
    size: Dp = 176.dp,
    fill: Float = 0.74f,
    showWord: Boolean = true,
    wordColor: Color = Chai.Ink,
    cupColor: Color = Chai.LogoCup,
    rimColor: Color = Chai.LogoRim
) {
    val dark = Chai.isDark
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val s = min(this.size.width / 98f, this.size.height / 100f)
            withTransform({
                translate(-4f * s, -2f * s)
                scale(s, s, pivot = Offset.Zero)
            }) {
                drawChaiMug(
                    cup = cupColor,
                    rim = rimColor,
                    strokeW = 4.6f,
                    handleStrokeW = 4.6f,
                    fill = fill,
                    teaTop = if (dark) Color(0xFFF2B55C) else Color(0xFFE9A44C),
                    teaBottom = if (dark) Color(0xFFC26F28) else Color(0xFFB05B20),
                    surfaceLine = if (dark) Color(0x59FFF8EC) else Color(0x80FFF8EC)
                )
            }
        }
        if (showWord) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = "چای",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = wordColor
            )
        }
    }
}

/** نشان کوچک برند — کاشی ۳۶dp با ماگ قدیمی، دقیقاً مثل هدر موکاپ */
@Composable
fun ChaiLogoMark(modifier: Modifier = Modifier, size: Dp = 36.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        drawRoundRect(
            color = Chai.LogoTile,
            cornerRadius = CornerRadius(w * 11f / 36f, h * 11f / 36f)
        )
        val k = 0.372f * w / 36f
        withTransform({
            translate(-4.2f * k, -3.7f * k)
            scale(k, k, pivot = Offset.Zero)
        }) {
            drawChaiMug(
                cup = Chai.LogoCup,
                rim = Chai.LogoRim,
                strokeW = 5f,
                handleStrokeW = 5f,
                fill = -1f
            )
        }
    }
}
