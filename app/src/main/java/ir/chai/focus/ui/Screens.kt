package ir.chai.focus.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.chai.focus.FocusSession
import ir.chai.focus.Goal
import ir.chai.focus.PermState
import ir.chai.focus.Prefs
import ir.chai.focus.R
import ir.chai.focus.Stats
import ir.chai.focus.TimeFmt
import java.util.Calendar

/* ───────────────────────── صفحهٔ خانه (تب چای) ───────────────────────── */

@Composable
fun HomeScreen(
    sessions: List<FocusSession>,
    defaultMinutes: Int = 30,
    perms: PermState = PermState(),
    onOpenAccessibility: () -> Unit = {},
    onStart: (Goal, Int) -> Unit
) {
    var goal by rememberSaveable { mutableStateOf(Goal.STUDY) }
    var minutes by rememberSaveable { mutableIntStateOf(defaultMinutes) }

    // اگر مدت پیش‌فرض در تنظیمات عوض شد، همین‌جا هم هم‌راه می‌شود
    androidx.compose.runtime.LaunchedEffect(defaultMinutes) { minutes = defaultMinutes }

    val streak = Stats.streakDays(sessions)
    val best = Stats.bestStreak(sessions)
    val todayDone = Stats.todayDone(sessions)
    val todaySec = Stats.todaySeconds(sessions)
    val last7 = Stats.last7(sessions)
    val weekSec = last7.sumOf { it.sec }
    val maxPast = last7.dropLast(1).maxOfOrNull { it.sec }?.coerceAtLeast(1) ?: 1

    val pastFills = last7.dropLast(1).map { d ->
        if (d.sec <= 0) 0f else (18f + 82f * d.sec / maxPast).coerceIn(18f, 100f)
    }
    val pastLabels = last7.dropLast(1).map { TimeFmt.weekdayLetter(it.dayStart) }
    val todayFill = if (todaySec <= 0) 0f else (18f + 82f * todaySec / maxPast).coerceIn(18f, 100f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp)
    ) {
        Spacer(Modifier.height(10.dp))

        // ── هدر: برند + تاریخ ──
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ChaiLogoMark(size = 36.dp)
                Spacer(Modifier.width(9.dp))
                Column {
                    Text(
                        text = "چای",
                        style = MaterialTheme.typography.titleLarge.copy(fontSize = 21.sp, lineHeight = 27.sp),
                        fontWeight = FontWeight.Bold,
                        color = Chai.Ink
                    )
                    Text(
                        text = "تمرکز، بی‌هیاهو",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, lineHeight = 13.sp),
                        color = Chai.Ink2
                    )
                }
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .border(1.dp, Chai.Line, RoundedCornerShape(999.dp))
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Text(
                    text = TimeFmt.todayLabel(),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, lineHeight = 14.sp),
                    fontWeight = FontWeight.Medium,
                    color = Chai.Ink2
                )
            }
        }

        Spacer(Modifier.height(14.dp))
        Text(
            text = "بنشین، چای‌ات را دم کن.",
            style = MaterialTheme.typography.headlineMedium.copy(fontSize = 25.sp, lineHeight = 36.sp),
            fontWeight = FontWeight.Bold,
            color = Chai.Ink,
            modifier = Modifier.padding(start = 2.dp)
        )
        Spacer(Modifier.height(12.dp))

        // ── پنل زنجیرهٔ تمرکز ──
        val streakShape = RoundedCornerShape(23.dp)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(12.dp, streakShape, ambientColor = Chai.StreakBg.copy(alpha = 0.35f), spotColor = Chai.StreakBg.copy(alpha = 0.35f))
                .clip(streakShape)
                .background(Chai.StreakBg)
                .padding(start = 15.dp, end = 15.dp, top = 14.dp, bottom = 9.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "زنجیرهٔ تمرکز",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, lineHeight = 15.sp),
                    fontWeight = FontWeight.Medium,
                    color = Chai.StreakInk2
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(Chai.StreakAmber.copy(alpha = 0.11f))
                        .padding(horizontal = 9.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "بهترین: ${faNum(best)} روز",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, lineHeight = 14.sp),
                        fontWeight = FontWeight.Bold,
                        color = Chai.StreakAmber
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = faNum(streak),
                    style = MaterialTheme.typography.displaySmall.copy(fontSize = 56.sp, lineHeight = 66.sp),
                    fontWeight = FontWeight.Bold,
                    color = Chai.StreakInk
                )
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = "روز پیوسته",
                        style = MaterialTheme.typography.titleSmall.copy(fontSize = 14.sp, lineHeight = 21.sp),
                        fontWeight = FontWeight.Bold,
                        color = Chai.StreakInk
                    )
                    Text(
                        text = when {
                            todayDone && streak <= 1 -> "امروز هم دم کردی؛\nاولین فنجان زنجیره‌ات ثبت شد."
                            todayDone -> "امروز هم دم کردی؛\nزنجیره‌ات محکم سر جایش است."
                            streak == 0 -> "امروز هنوز دم نکرده‌ای؛\nاولین فنجان منتظرت است."
                            else -> "امروز هنوز دم نکرده‌ای؛\nیک فنجان تا ${faNum(streak + 1)} شدن."
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, lineHeight = 17.sp),
                        color = Chai.StreakInk2
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            StreakTray(
                pastFills = pastFills,
                pastLabels = pastLabels,
                todayFill = todayFill
            )
        }

        Spacer(Modifier.height(14.dp))

        // ── بلیت «فنجان امروز» ──
        val ticketShape = RoundedCornerShape(22.dp)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(10.dp, ticketShape, ambientColor = Chai.Ink.copy(alpha = 0.07f), spotColor = Chai.Ink.copy(alpha = 0.05f))
                .clip(ticketShape)
                .background(Chai.Surface)
                .border(1.dp, Chai.Line, ticketShape)
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 15.dp, vertical = 14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "فنجان امروز",
                        style = MaterialTheme.typography.titleSmall.copy(fontSize = 14.5.sp, lineHeight = 22.sp),
                        fontWeight = FontWeight.Bold,
                        color = Chai.Ink
                    )
                    Text(
                        text = "هدف و مدت",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, lineHeight = 14.sp),
                        color = Chai.Ink2
                    )
                }
                Spacer(Modifier.height(10.dp))

                // کاشی‌های هدف
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Goal.entries.forEach { g ->
                        HomeGoalTile(
                            goal = g,
                            selected = g == goal,
                            onClick = { goal = g },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))

                // مدت
                ChaiSegment(
                    options = Prefs.DURATIONS.map { it to faNum(it) },
                    selected = minutes,
                    onSelect = { minutes = it },
                    modifier = Modifier.fillMaxWidth(),
                    fontSize = 12.sp,
                    verticalPadding = 7.dp
                )

                Spacer(Modifier.height(12.dp))

                // خط پرفراژ با دو بریدگی کناری
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    DashedDivider(color = Chai.Line, modifier = Modifier.padding(horizontal = 2.dp))
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(Chai.Bg)
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(Chai.Bg)
                    )
                }

                // ردیف سفارش: هدف + نقطه‌چین + مدت
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = goal.label,
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp, lineHeight = 18.sp),
                        fontWeight = FontWeight.Bold,
                        color = Chai.Ink
                    )
                    Canvas(
                        modifier = Modifier
                            .weight(1f)
                            .height(14.dp)
                            .padding(horizontal = 8.dp)
                    ) {
                        drawLine(
                            color = Chai.Line,
                            start = androidx.compose.ui.geometry.Offset(0f, size.height / 2f),
                            end = androidx.compose.ui.geometry.Offset(size.width, size.height / 2f),
                            strokeWidth = 1.6.dp.toPx(),
                            cap = StrokeCap.Round,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(0.5f, 6.5f), 0f)
                        )
                    }
                    Text(
                        text = "${faNum(minutes)} دقیقه",
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp, lineHeight = 18.sp),
                        fontWeight = FontWeight.Bold,
                        color = Chai.AmberStrong
                    )
                }

                Spacer(Modifier.height(12.dp))

                // CTA
                val interaction = remember { MutableInteractionSource() }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .chaiPress(interaction)
                        .clip(RoundedCornerShape(15.dp))
                        .background(Chai.CtaBrush)
                        .clickable(interactionSource = interaction, indication = null) { onStart(goal, minutes) },
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LineIcon(res = R.drawable.ic_ln_cup, tint = Chai.CtaFg, size = 19.dp)
                    Spacer(Modifier.width(7.dp))
                    Text(
                        text = "شروع تمرکز",
                        style = MaterialTheme.typography.titleSmall.copy(fontSize = 13.5.sp, lineHeight = 20.sp),
                        fontWeight = FontWeight.Bold,
                        color = Chai.CtaFg
                    )
                }
                Spacer(Modifier.height(9.dp))
                FinePrint(
                    text = "گوشی را کنار بگذار؛ چای خودش دم می‌کشد.",
                    color = Chai.Ink2
                )
            }
        }

        // ── بنر دسترسی‌ها (اگر سرویس قفل فعال نیست) ──
        PermissionBanner(
            perms = perms,
            onOpenAccessibility = onOpenAccessibility,
            modifier = Modifier.padding(top = 12.dp)
        )

        Spacer(Modifier.height(14.dp))
        // ── پاورقی امروز / ۷ روز اخیر ──
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            FootText("امروز", "${TimeFmt.humanHours(todaySec)}")
            Spacer(Modifier.width(9.dp))
            FootDot(active = todaySec > 0)
            Spacer(Modifier.width(9.dp))
            FootText("۷ روز اخیر", TimeFmt.humanHours(weekSec))
        }
    }
}

@Composable
private fun FootText(label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = label + " ",
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, lineHeight = 15.sp),
            color = Chai.Ink2
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, lineHeight = 15.sp),
            fontWeight = FontWeight.Bold,
            color = Chai.Ink
        )
    }
}

@Composable
private fun HomeGoalTile(
    goal: Goal,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(13.dp)
    val bg by animateColorAsState(
        targetValue = if (selected) Chai.SelectBg else Color.Transparent,
        animationSpec = tween(180),
        label = "goalBg"
    )
    val fg by animateColorAsState(
        targetValue = if (selected) Chai.SelectFg else Chai.Ink2,
        animationSpec = tween(180),
        label = "goalFg"
    )
    val interaction = remember { MutableInteractionSource() }
    Column(
        modifier = modifier
            .chaiPress(interaction)
            .clip(shape)
            .background(bg)
            .border(1.dp, if (selected) Color.Transparent else Chai.Line, shape)
            .clickable(interactionSource = interaction, indication = null) { onClick() }
            .padding(vertical = 9.dp, horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        LineIcon(res = goalIconRes(goal), tint = fg, size = 20.dp)
        Spacer(Modifier.height(4.dp))
        Text(
            text = goal.short,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, lineHeight = 14.sp),
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = fg,
            maxLines = 1
        )
    }
}

/* ───────────────────────── صفحهٔ استراک (آمار) ───────────────────────── */

@Composable
fun StatsScreen(sessions: List<FocusSession>) {
    val streak = Stats.streakDays(sessions)
    val best = Stats.bestStreak(sessions)
    val todayDone = Stats.todayDone(sessions)
    val last7 = Stats.last7(sessions)
    val weekSec = last7.sumOf { it.sec }
    val heat = Stats.heat35(sessions)
    val totalSec = Stats.totalSeconds(sessions)
    val completed = Stats.completedCount(sessions)
    val weekDone = Stats.daysThisWeekDone(sessions)
    val totalH = totalSec / 3600
    val totalM = (totalSec % 3600) / 60
    val totalCompact = if (totalH > 0) "${faNum(totalH)} ساعت" else "${faNum(totalM)} دقیقه"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp)
    ) {
        Spacer(Modifier.height(12.dp))
        PageHead(
            overline = "دفتر تمرکز",
            title = "استراک تو"
        )

        // ── خلاصهٔ زنجیره ──
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 2.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = faNum(streak),
                style = MaterialTheme.typography.displaySmall.copy(fontSize = 64.sp, lineHeight = 74.sp),
                fontWeight = FontWeight.Bold,
                color = Chai.Ink
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = "روز پیوسته",
                    style = MaterialTheme.typography.titleSmall.copy(fontSize = 14.sp, lineHeight = 21.sp),
                    fontWeight = FontWeight.Bold,
                    color = Chai.Ink
                )
                Text(
                    text = when {
                        todayDone && streak <= 1 -> "امروز هم دم کردی؛ اولین فنجان زنجیره‌ات ثبت شد."
                        todayDone -> "امروز هم دم کردی؛ زنجیره‌ات محکم سر جایش است."
                        streak == 0 -> "امروز هنوز دم نکرده‌ای؛ اولین فنجان منتظرت است."
                        else -> "امروز هنوز دم نکرده‌ای؛ یک فنجان تا ${faNum(streak + 1)} شدن."
                    },
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.5.sp, lineHeight = 18.sp),
                    color = Chai.Ink2
                )
                Spacer(Modifier.height(5.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(Chai.AmberSoft)
                        .padding(horizontal = 9.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "بهترین: ${faNum(best)} روز",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, lineHeight = 14.sp),
                        fontWeight = FontWeight.Bold,
                        color = Chai.AmberStrong
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // ── بلوک ۵ هفتهٔ اخیر ──
        BlockCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "۵ هفتهٔ اخیر",
                    style = MaterialTheme.typography.titleSmall.copy(fontSize = 13.5.sp, lineHeight = 20.sp),
                    fontWeight = FontWeight.Bold,
                    color = Chai.Ink
                )
                Text(
                    text = "۳۵ روز",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, lineHeight = 14.sp),
                    color = Chai.Ink2
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                val days = listOf("د", "س", "چ", "پ", "ج", "ش", "ی")
                days.forEachIndexed { i, d ->
                    Text(
                        text = d,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.sp,
                            lineHeight = 12.sp,
                            textAlign = TextAlign.Center
                        ),
                        fontWeight = if (i == days.lastIndex) FontWeight.Bold else FontWeight.Medium,
                        color = if (i == days.lastIndex) Chai.AmberStrong else Chai.Ink2,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            HeatmapGrid(levels = heat.levels, todayIndex = heat.todayIndex)
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("کم", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = Chai.Ink2)
                Spacer(Modifier.width(6.dp))
                for (l in 0..4) {
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 2.dp)
                            .size(11.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(heatColor(l))
                    )
                }
                Spacer(Modifier.width(6.dp))
                Text("زیاد", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = Chai.Ink2)
            }
        }

        Spacer(Modifier.height(12.dp))

        // ── بلوک ۷ روز اخیر ──
        BlockCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "۷ روز اخیر",
                    style = MaterialTheme.typography.titleSmall.copy(fontSize = 13.5.sp, lineHeight = 20.sp),
                    fontWeight = FontWeight.Bold,
                    color = Chai.Ink
                )
                Text(
                    text = TimeFmt.humanHours(weekSec),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, lineHeight = 14.sp),
                    color = Chai.Ink2
                )
            }
            Spacer(Modifier.height(12.dp))
            WeekBarChart(days = last7)
        }

        Spacer(Modifier.height(14.dp))

        // ── ردیف جمع‌ها ──
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TotalCell(value = totalCompact, label = "مجموع تمرکز", modifier = Modifier.weight(1f))
            TotalDivider()
            TotalCell(value = faNum(completed), label = "جلسهٔ کامل", modifier = Modifier.weight(1f))
            TotalDivider()
            TotalCell(value = "${faNum(weekDone)} از ۷", label = "روزهای این هفته", modifier = Modifier.weight(1f))
        }

        Spacer(Modifier.height(16.dp))

        // ── پانویس صادقانه ──
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.Top
        ) {
            LineIcon(
                res = R.drawable.ic_ln_cup,
                tint = Chai.Ink2,
                size = 15.dp,
                modifier = Modifier.padding(top = 2.dp)
            )
            Spacer(Modifier.width(7.dp))
            Text(
                text = "استراک یعنی هر روز دست‌کم یک جلسهٔ کامل. یک روز، یک فنجان؛ اگر امروز را از دست بدهی، زنجیره از نو شروع می‌شود.",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, lineHeight = 17.sp),
                color = Chai.Ink2
            )
        }
        Spacer(Modifier.height(18.dp))
    }
}

@Composable
private fun BlockCard(content: @Composable ColumnScope.() -> Unit) {
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(6.dp, shape, ambientColor = Chai.Ink.copy(alpha = 0.05f), spotColor = Chai.Ink.copy(alpha = 0.04f))
            .clip(shape)
            .background(Chai.Surface)
            .border(1.dp, Chai.Line, shape)
            .padding(horizontal = 14.dp, vertical = 13.dp),
        content = content
    )
}

@Composable
private fun TotalCell(value: String, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(fontSize = 13.sp, lineHeight = 20.sp),
            fontWeight = FontWeight.Bold,
            color = Chai.Ink,
            maxLines = 1
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, lineHeight = 13.sp),
            color = Chai.Ink2,
            maxLines = 1
        )
    }
}

@Composable
private fun TotalDivider() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(34.dp)
            .background(Chai.Line)
    )
}
