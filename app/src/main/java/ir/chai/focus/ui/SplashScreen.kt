package ir.chai.focus.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

/**
 * اسپلش «چای» در زبان «فنجان و دفتر»:
 * هالهٔ گرم، ماگ قدیمی با چای ۷۴٪، سه رشته بخار، نام برند و شعار،
 * نوار پیشرفت و نسخه. در پایان با محو شدن به برنامه می‌رسد.
 */
@Composable
fun ChaiSplashScreen(onFinished: () -> Unit) {
    val fade = remember { Animatable(1f) }
    val progress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        // نوار پیشرفت در مدت کوتاه پر می‌شود، بعد کل صفحه محو می‌شود
        progress.animateTo(1f, tween(1500, easing = FastOutSlowInEasing))
        delay(180)
        fade.animateTo(0f, tween(380, easing = FastOutSlowInEasing))
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Chai.Bg),
        contentAlignment = Alignment.Center
    ) {
        // هالهٔ گرم پشت محتوا
        Canvas(modifier = Modifier.fillMaxSize()) {
            val radius = 300.dp.toPx() * 0.5f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x21E0A63C), Color.Transparent),
                    center = Offset(size.width * 0.5f, size.height * 0.40f),
                    radius = radius * 2f
                ),
                radius = radius * 2f,
                center = Offset(size.width * 0.5f, size.height * 0.40f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.weight(1f))

            // ── صحنهٔ اصلی: ماگ + بخار ──
            Box(
                modifier = Modifier
                    .size(212.dp)
                    .graphicsAlpha(fade.value),
                contentAlignment = Alignment.Center
            ) {
                // هالهٔ دایره‌ای ۲۰۸dp
                Box(
                    modifier = Modifier
                        .size(208.dp)
                        .clip(CircleShape)
                        .background(Chai.AmberSoft.copy(alpha = if (Chai.isDark) 0.75f else 1f))
                )
                // بخار بالای ماگ
                SplashSteam(
                    modifier = Modifier
                        .size(width = 120.dp, height = 96.dp)
                        .align(Alignment.TopCenter)
                        .padding(top = 0.dp)
                )
                // ماگ قدیمی با چای
                ChaiLogo(
                    size = 176.dp,
                    fill = 0.74f,
                    showWord = false,
                    modifier = Modifier.align(Alignment.Center).padding(top = 16.dp)
                )
            }

            Spacer(Modifier.height(18.dp))
            Text(
                text = "چای",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontSize = 40.sp,
                    lineHeight = 56.sp
                ),
                fontWeight = FontWeight.Bold,
                color = Chai.Ink
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "تمرکز، بی‌هیاهو",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontSize = 12.sp,
                    lineHeight = 20.sp
                ),
                fontWeight = FontWeight.Medium,
                color = Chai.Ink2
            )

            Spacer(Modifier.weight(1f))

            // ── پایین: وضعیت، نوار پیشرفت و نسخه ──
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(5.dp)
                        .clip(CircleShape)
                        .background(Chai.Amber)
                )
                Spacer(Modifier.width(7.dp))
                Text(
                    text = "در حال دم کشیدن…",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, lineHeight = 16.sp),
                    color = Chai.Ink2
                )
            }
            Spacer(Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .width(118.dp)
                    .height(3.dp)
                    .clip(RoundedCornerShape(99.dp))
                    .background(Chai.Surface2)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress.value.coerceIn(0f, 1f))
                        .height(3.dp)
                        .clip(RoundedCornerShape(99.dp))
                        .background(Chai.CtaBrush)
                )
            }
            Spacer(Modifier.height(14.dp))
            Text(
                text = "چای ۲.۱.۰",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp, lineHeight = 12.sp),
                color = Chai.Ink2.copy(alpha = 0.7f)
            )
            Spacer(Modifier.height(18.dp))
        }
    }
}

/** محو کردن نرم کل صحنه با استفاده از آلفا */
private fun Modifier.graphicsAlpha(alpha: Float): Modifier = this.alpha(alpha)

/**
 * سه رشته بخار متحرک روی ماگ — مسیرها از موکاپ:
 * M30 66c-6-8 6-14 0-24s6-15 0-24 (و ۴۵ و ۶۰)
 */
@Composable
private fun SplashSteam(modifier: Modifier = Modifier) {
    val tr = rememberInfiniteTransition(label = "splashSteam")
    val phase by tr.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "splashSteamPhase"
    )
    Canvas(modifier = modifier) {
        val sx = size.width / 90f
        val sy = size.height / 70f
        withTransform({ scale(sx, sy, pivot = Offset.Zero) }) {
            for (i in 0..2) {
                val baseX = 30f + i * 15f
                val local = ((phase + i * 0.22f) % 1f)
                val rise = local * 8f
                val alpha = (0.25f + 0.75f * kotlin.math.sin(local * Math.PI).toFloat()).coerceIn(0f, 1f)
                val p = Path().apply {
                    moveTo(baseX, 66f)
                    cubicTo(baseX - 6f, 58f, baseX + 6f, 52f, baseX, 42f)
                    cubicTo(baseX - 6f, 32f, baseX + 6f, 27f, baseX, 18f)
                }
                withTransform({ translate(0f, -rise) }) {
                    drawPath(
                        path = p,
                        color = Chai.SteamColor.copy(alpha = Chai.SteamColor.alpha * alpha),
                        style = Stroke(
                            width = 2.6f,
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )
                }
            }
        }
    }
}

/** نسخهٔ نمایشی برنامه (برای پاورقی تنظیمات) */
object AppVersion {
    const val NAME = "۲.۱.۰"
}
