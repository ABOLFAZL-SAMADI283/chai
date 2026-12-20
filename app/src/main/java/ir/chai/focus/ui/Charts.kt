package ir.chai.focus.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.chai.focus.DayStat
import ir.chai.focus.TimeFmt

/* ───────────────────── استکان شیشه‌ای (viewBox ‎0 0 28 40‎) ───────────────────── */

private fun glassPath(): Path = Path().apply {
    moveTo(4.8f, 4.6f)
    cubicTo(5.4f, 8.2f, 9.4f, 11f, 10.2f, 17f)
    cubicTo(10.9f, 22.5f, 9.2f, 28.5f, 7.2f, 34.2f)
    quadraticTo(14f, 36.8f, 20.8f, 34.2f)
    cubicTo(18.8f, 28.5f, 17.1f, 22.5f, 17.8f, 17f)
    cubicTo(18.6f, 11f, 22.6f, 8.2f, 23.2f, 4.6f)
    close()
}

/**
 * استکان چای. [fillPercent] از ۰ تا ۱۰۰.
 * اگر [outline] داده شود (مثل امروز در سینی استراک) رنگ خط همان می‌شود.
 */
@Composable
fun GlassCup(
    fillPercent: Float,
    modifier: Modifier = Modifier,
    outline: Color? = null
) {
    val dark = Chai.isDark
    val teaTop = if (dark) Color(0xFFF2B55C) else Color(0xFFE9A44C)
    val teaBottom = if (dark) Color(0xFFC26F28) else Color(0xFFB05B20)
    val filled = fillPercent > 0.5f
    val line = outline ?: if (filled) Color(0xD1F7F0E0) else Color(0x57F7F0E0)

    Canvas(modifier = modifier) {
        val sx = size.width / 28f
        val sy = size.height / 40f
        withTransform({ scale(sx, sy, pivot = Offset.Zero) }) {
            val glass = glassPath()
            drawPath(glass, color = if (filled) Color(0x0DFFFFFF) else Color(0x06FFFFFF))
            if (filled) {
                val top = 36f - (fillPercent.coerceIn(0f, 100f) / 100f) * 30.5f
                clipPath(glass) {
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(teaTop, teaBottom),
                            startY = top,
                            endY = 37f
                        ),
                        topLeft = Offset(0f, top),
                        size = Size(28f, 40f - top)
                    )
                    val highlight = Path().apply {
                        moveTo(7.6f, 9.5f)
                        cubicTo(8.4f, 13f, 10.6f, 15.8f, 11.2f, 19f)
                    }
                    drawPath(
                        highlight,
                        color = Color(0x47FFFFFF),
                        style = Stroke(width = 1.1f, cap = StrokeCap.Round)
                    )
                }
            }
            val dash = if (filled) null else PathEffect.dashPathEffect(floatArrayOf(2.4f, 2.6f), 0f)
            drawPath(
                glass,
                color = line,
                style = Stroke(
                    width = 1.45f,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round,
                    pathEffect = dash
                )
            )
            drawOval(
                color = line,
                topLeft = Offset(14f - 9.1f, 4.7f - 1.5f),
                size = Size(18.2f, 3f),
                style = Stroke(width = 1.25f, pathEffect = dash)
            )
        }
    }
}

/* ───────────────────── سینی استراک (۶ روز + امروز) ───────────────────── */

@Composable
fun StreakTray(
    pastFills: List<Float>,
    pastLabels: List<String>,
    todayFill: Float,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        pastFills.forEachIndexed { i, f ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(horizontal = 2.dp)
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 0.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(start = 6.dp, end = 6.dp, top = 5.dp, bottom = 4.dp)
                    ) {
                        GlassCup(fillPercent = f, modifier = Modifier.size(23.dp, 34.dp))
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = pastLabels.getOrElse(i) { "" },
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp, lineHeight = 10.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center),
                            fontWeight = FontWeight.SemiBold,
                            color = Chai.StreakInk2
                        )
                    }
                }
            }
        }
        // امروز — کاشی شیشه‌ای روشن با خط زعفرانی
        val todayShape = RoundedCornerShape(12.dp)
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .clip(todayShape)
                .background(Color.White.copy(alpha = 0.065f))
                .border(1.dp, Color.White.copy(alpha = 0.09f), todayShape)
                .padding(start = 6.dp, end = 6.dp, top = 5.dp, bottom = 4.dp)
        ) {
            GlassCup(
                fillPercent = todayFill,
                modifier = Modifier.size(23.dp, 34.dp),
                outline = Chai.StreakAmber
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "امروز",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp, lineHeight = 10.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center),
                fontWeight = FontWeight.Bold,
                color = Chai.StreakAmber
            )
        }
    }
}

/* ───────────────────── نقشهٔ حرارتی ۵ هفته ───────────────────── */

fun heatColor(level: Int): Color = when (level) {
    0 -> Chai.Surface2
    1 -> lerp(Chai.Surface2, Chai.Amber, 0.22f)
    2 -> lerp(Chai.Surface2, Chai.Amber, 0.45f)
    3 -> lerp(Chai.Surface2, Chai.Amber, 0.72f)
    else -> Chai.Amber
}

@Composable
fun HeatmapGrid(
    levels: List<Int>,
    todayIndex: Int,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(5.dp)) {
        levels.chunked(7).forEachIndexed { row, week ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                week.forEachIndexed { col, level ->
                    val idx = row * 7 + col
                    val isToday = idx == todayIndex
                    val shape = RoundedCornerShape(6.dp)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(19.dp)
                            .clip(shape)
                            .background(if (isToday) Color.Transparent else heatColor(level))
                            .then(
                                if (isToday) Modifier.border(1.5.dp, Chai.Amber.copy(alpha = 0.85f), shape)
                                else Modifier
                            )
                    )
                }
            }
        }
    }
}

/* ───────────────────── نمودار ۷ روز اخیر ───────────────────── */

@Composable
fun WeekBarChart(
    days: List<DayStat>,
    modifier: Modifier = Modifier
) {
    val maxSec = (days.maxOfOrNull { it.sec } ?: 0).coerceAtLeast(1)
    Row(
        modifier = modifier.fillMaxWidth().height(94.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        days.forEach { d ->
            val isToday = d.isToday
            val barH = when {
                isToday -> 9.dp
                d.sec <= 0 -> 5.dp
                else -> (76f * d.sec / maxSec).coerceAtLeast(8f).dp
            }
            Column(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom
            ) {
                if (isToday) {
                    Box(
                        modifier = Modifier
                            .width(19.dp)
                            .height(9.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .border(1.5.dp, Chai.Amber.copy(alpha = 0.7f), RoundedCornerShape(5.dp))
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .width(19.dp)
                            .height(barH)
                            .clip(
                                RoundedCornerShape(
                                    topStart = 7.dp,
                                    topEnd = 7.dp,
                                    bottomStart = 4.dp,
                                    bottomEnd = 4.dp
                                )
                            )
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color(0xFFE5A24B), Color(0xFFC07428))
                                )
                            )
                    )
                }
                Spacer(Modifier.height(5.dp))
                Text(
                    text = if (isToday) "امروز" else TimeFmt.weekdayLetter(d.dayStart),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 9.sp,
                        lineHeight = 11.sp,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    ),
                    fontWeight = if (isToday) FontWeight.Bold else FontWeight.Medium,
                    color = if (isToday) Chai.AmberStrong else Chai.Ink2,
                    maxLines = 1
                )
            }
        }
    }
}
