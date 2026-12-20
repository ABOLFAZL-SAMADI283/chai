package ir.chai.focus

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.chai.focus.ui.Chai
import ir.chai.focus.ui.ChaiTheme
import ir.chai.focus.ui.LineIcon
import ir.chai.focus.ui.faNum
import kotlinx.coroutines.delay

/**
 * صفحهٔ بازدارنده: وقتی کاربر سراغ اپ قفل‌شده می‌رود.
 * تنها راه برگشت: دکمهٔ «برگشت به تمرکز».
 */
class BlockActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ChaiTheme(darkTheme = ThemePrefs.load(this).resolve()) {
                BlockScreen(
                    goalLabel = FocusBlockerService.goalLabel,
                    onBack = {
                        // برگشت واقعی به «چای» — نه به اپی که کاربر داشت باز می‌کرد
                        try {
                            startActivity(
                                Intent(this@BlockActivity, MainActivity::class.java).apply {
                                    addFlags(
                                        Intent.FLAG_ACTIVITY_NEW_TASK or
                                            Intent.FLAG_ACTIVITY_CLEAR_TOP or
                                            Intent.FLAG_ACTIVITY_SINGLE_TOP
                                    )
                                }
                            )
                        } catch (e: Exception) {
                            // بی‌خیال
                        }
                        finish()
                    }
                )
            }
        }
    }
}

@Composable
fun BlockScreen(goalLabel: String, onBack: () -> Unit) {
    var remaining by remember { mutableIntStateOf(FocusBlockerService.remainingSec) }
    var total by remember { mutableIntStateOf(FocusBlockerService.totalSec) }

    BackHandler { onBack() }

    LaunchedEffect(Unit) {
        while (true) {
            // اگر جلسه تمام یا لغو شده، صفحهٔ بازدارنده خودش کنار می‌رود
            if (!FocusBlockerService.sessionActive) {
                onBack()
                break
            }
            remaining = FocusBlockerService.remainingSec
            total = FocusBlockerService.totalSec
            delay(300)
        }
    }

    val progress = if (total > 0) (remaining.toFloat() / total).coerceIn(0f, 1f) else 0f

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF163F37), Color(0xFF102E29), Chai.BlockBg)
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 28.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center
        ) {
            // نشان قفل
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFF0B25A).copy(alpha = 0.14f))
                    .border(1.dp, Color(0xFFF0B25A).copy(alpha = 0.35f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                LineIcon(
                    res = R.drawable.ic_ln_lock,
                    tint = Color(0xFFF0B25A),
                    size = 28.dp,
                    description = "قفل"
                )
            }
            Spacer(Modifier.height(16.dp))
            Text(
                text = "حواس‌پرتی ممنوع!",
                style = MaterialTheme.typography.headlineSmall.copy(fontSize = 22.sp, lineHeight = 32.sp),
                fontWeight = FontWeight.Bold,
                color = Color(0xFFF7F0E0),
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "در زمان «${goalLabel.ifBlank { "تمرکز" }}» این اپ قفل است.",
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp, lineHeight = 21.sp),
                color = Color(0xFFB4CCC4),
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(24.dp))
            Box(
                modifier = Modifier.size(164.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val stroke = 6.dp.toPx()
                    val inset = stroke / 2f
                    val arcSize = androidx.compose.ui.geometry.Size(size.width - stroke, size.height - stroke)
                    drawArc(
                        color = Color(0xFFF7F0E0).copy(alpha = 0.14f),
                        startAngle = 0f, sweepAngle = 360f, useCenter = false,
                        topLeft = androidx.compose.ui.geometry.Offset(inset, inset),
                        size = arcSize,
                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )
                    if (progress > 0.001f) {
                        drawArc(
                            color = Color(0xFFF0B25A),
                            startAngle = -90f,
                            sweepAngle = 360f * progress,
                            useCenter = false,
                            topLeft = androidx.compose.ui.geometry.Offset(inset, inset),
                            size = arcSize,
                            style = Stroke(width = stroke, cap = StrokeCap.Round)
                        )
                    }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = TimeFmt.mmSs(remaining),
                        style = MaterialTheme.typography.headlineMedium.copy(fontSize = 30.sp, lineHeight = 40.sp),
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFF7F0E0)
                    )
                    Text(
                        text = if (total > 0) "از ${faNum(total / 60)} دقیقه" else "",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, lineHeight = 14.sp),
                        color = Color(0xFFB4CCC4)
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
            Text(
                text = "تا برگشت به تمرکز وقت داری",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp, lineHeight = 17.sp),
                color = Color(0xFFB4CCC4),
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(26.dp))
            // دکمهٔ اصلی: برگشت به تمرکز
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.76f)
                    .height(50.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFFF0B55E), Color(0xFFD68E37))
                        )
                    )
                    .clickable { onBack() },
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    LineIcon(R.drawable.ic_ln_cup, Color(0xFF1F1407), size = 18.dp)
                    Spacer(Modifier.width(7.dp))
                    Text(
                        text = "برگشت به تمرکز",
                        style = MaterialTheme.typography.titleSmall.copy(fontSize = 13.5.sp, lineHeight = 20.sp),
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1F1407)
                    )
                }
            }
        }
    }
}
