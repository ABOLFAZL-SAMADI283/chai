package ir.chai.focus

import android.content.Context
import android.os.SystemClock
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import ir.chai.focus.ui.Chai
import ir.chai.focus.ui.GlassCup
import ir.chai.focus.ui.LineIcon
import ir.chai.focus.ui.chaiPress
import ir.chai.focus.ui.faNum
import ir.chai.focus.ui.goalIconRes
import kotlinx.coroutines.delay

/** جلسهٔ فعال */
data class ActiveSession(
    val goal: Goal,
    val totalSec: Int,
    val startedAtWall: Long = System.currentTimeMillis(),
    val deadlineElapsed: Long = SystemClock.elapsedRealtime() + totalSec * 1000L,
    val pausedRemainingSec: Int = -1,
    val streakBefore: Int = 0,
    /** جلسه‌ای که پیش از باز شدن دوبارهٔ اپ تمام شده؛ آلارمش را گیرندهٔ پس‌زمینه زده است */
    val expiredBeforeOpen: Boolean = false
)

/** ساخت جلسهٔ فعال از نسخهٔ ذخیره‌شده در Prefs (بازیابی بعد از بستن اپ) */
fun SavedSession.toActiveSession(nowWall: Long = System.currentTimeMillis(), nowElapsed: Long = SystemClock.elapsedRealtime()): ActiveSession {
    val g = Goal.byId(goalId)
    return if (pausedRemainingSec >= 0) {
        ActiveSession(
            goal = g,
            totalSec = totalSec,
            startedAtWall = startedAt,
            deadlineElapsed = 0L,
            pausedRemainingSec = pausedRemainingSec.coerceIn(0, totalSec),
            streakBefore = streakBefore
        )
    } else {
        val elapsed = ((nowWall - startedAt) / 1000L).coerceAtLeast(0L)
        val rem = (totalSec - elapsed).coerceIn(0L, totalSec.toLong()).toInt()
        ActiveSession(
            goal = g,
            totalSec = totalSec,
            startedAtWall = startedAt,
            deadlineElapsed = nowElapsed + rem * 1000L,
            pausedRemainingSec = -1,
            streakBefore = streakBefore,
            expiredBeforeOpen = rem <= 0
        )
    }
}

/** نام نمایشی اپ‌هایی که در این جلسه قفل می‌شوند (پیش‌فرض + انتخابیِ کاربر) */
fun blockedAppLabels(ctx: Context, packages: Collection<String>): List<String> {
    val pm = ctx.packageManager
    return packages.mapNotNull { pkg ->
        runCatching {
            pm.getApplicationLabel(pm.getApplicationInfo(pkg, 0)).toString().trim()
        }.getOrNull()
    }.filter { it.isNotBlank() }.distinct()
}

/**
 * صفحهٔ جلسهٔ فعال — تایمر دقیق بر پایهٔ ساعت یکنواخت سیستم (نه delay تکی)،
 * آلارم واقعی پایان جلسه (AlarmManager + AlarmPlayer)، بازیابی بعد از بستن اپ،
 * قفل اپ‌های حواس‌پرزنت و کارت پایان با آمار واقعی.
 */
@Composable
fun SessionScreen(
    session: ActiveSession,
    sessions: List<FocusSession>,
    onRecord: (completed: Boolean, elapsedSec: Int, endedAt: Long) -> List<FocusSession>,
    onExit: () -> Unit,
    onAgain: (Goal, Int) -> Unit
) {
    val ctx = LocalContext.current
    val startedPaused = session.pausedRemainingSec >= 0
    var paused by remember { mutableStateOf(startedPaused) }
    var finished by remember { mutableStateOf(false) }
    var askCancel by remember { mutableStateOf(false) }
    var recorded by remember { mutableStateOf<List<FocusSession>?>(null) }
    var remaining by remember {
        mutableIntStateOf(
            if (startedPaused) session.pausedRemainingSec.coerceIn(0, session.totalSec)
            else (((session.deadlineElapsed - SystemClock.elapsedRealtime()) + 999L) / 1000L)
                .coerceIn(0L, session.totalSec.toLong()).toInt()
        )
    }
    var deadline by remember { mutableLongStateOf(session.deadlineElapsed) }
    var blockerLive by remember { mutableStateOf(FocusBlockerService.isConnected()) }
    // آخرین فهرست جلسه‌ها پیش از ثبت جلسهٔ جاری — برای متن صادقانهٔ «N بود، M شد»
    val latestSessions by rememberUpdatedState(sessions)
    var prevStreakAtFinish by remember { mutableIntStateOf(session.streakBefore) }

    val elapsed = (session.totalSec - remaining).coerceIn(0, session.totalSec)
    val progress = if (session.totalSec > 0) elapsed.toFloat() / session.totalSec else 0f

    val blockedPkgs = remember(session.goal.id) { session.goal.packages + Prefs.extraBlocked(ctx) }
    val blockedNames = remember(blockedPkgs) { blockedAppLabels(ctx, blockedPkgs) }
    val lockText = when {
        blockedNames.isEmpty() -> "اپ‌های حواس‌پرست قفل شدند"
        blockedNames.size <= 3 -> blockedNames.joinToString("، ") + " قفل شدند"
        else -> blockedNames.take(2).joinToString("، ") + " و ${faNum(blockedNames.size - 2)} اپ دیگر قفل شدند"
    }

    // نوار وضعیت روشن روی پس‌زمینهٔ تیرهٔ جلسه
    val view = LocalView.current
    SideEffect {
        val window = (view.context as? android.app.Activity)?.window ?: return@SideEffect
        window.statusBarColor = android.graphics.Color.parseColor("#0F2E28")
        window.navigationBarColor = android.graphics.Color.parseColor("#0A1E1B")
        WindowCompat.getInsetsController(window, view).apply {
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = false
        }
    }

    // قفل اپ‌ها + زمان‌بندی آلارم پایان
    LaunchedEffect(Unit) {
        FocusBlockerService.sessionActive = true
        FocusBlockerService.blockedPackages = blockedPkgs.toSet()
        FocusBlockerService.goalLabel = session.goal.label
        FocusBlockerService.totalSec = session.totalSec
        FocusBlockerService.remainingSec = remaining
        if (!paused && remaining > 0) {
            SessionAlarm.schedule(
                ctx,
                System.currentTimeMillis() + remaining * 1000L,
                session.goal.label,
                session.totalSec,
                elapsed
            )
        }
        blockerLive = FocusBlockerService.isConnected()
    }

    // آزادسازی هنگام خروج از صفحه (هر مسیری)
    DisposableEffect(Unit) {
        onDispose {
            FocusBlockerService.sessionActive = false
            Feedback.stopAlarm()
        }
    }

    fun clearBlockerAndAlarm() {
        FocusBlockerService.sessionActive = false
        FocusBlockerService.remainingSec = 0
        Prefs.setActiveSession(ctx, null)
        SessionAlarm.cancel(ctx)
    }

    fun complete() {
        if (finished) return
        val now = System.currentTimeMillis()
        prevStreakAtFinish = Stats.streakDays(latestSessions)
        remaining = 0
        finished = true
        clearBlockerAndAlarm()
        // اگر جلسه در پس‌زمینه تمام شده، گیرندهٔ آلارم پیش‌تر زنگ زده؛ دوباره پخش نمی‌کنیم
        if (!session.expiredBeforeOpen) {
            Feedback.sessionFinished(ctx, session.totalSec, session.totalSec, session.goal.label)
        }
        recorded = onRecord(true, session.totalSec, now)
    }

    fun cancelSession() {
        val now = System.currentTimeMillis()
        clearBlockerAndAlarm()
        Feedback.stopAlarm()
        onRecord(false, elapsed, now)
        onExit()
    }

    // تایمر دقیق: باقی‌مانده همیشه از فاصلهٔ ساعت یکنواخت تا مهلت حساب می‌شود
    LaunchedEffect(paused, finished) {
        if (paused || finished) return@LaunchedEffect
        while (!finished) {
            val now = SystemClock.elapsedRealtime()
            val rem = (((deadline - now) + 999L) / 1000L).coerceIn(0L, session.totalSec.toLong()).toInt()
            remaining = rem
            FocusBlockerService.remainingSec = rem
            blockerLive = FocusBlockerService.isConnected()
            if (rem <= 0) {
                complete()
                break
            }
            delay(250)
        }
    }

    fun togglePause() {
        if (finished) return
        if (!paused) {
            val now = SystemClock.elapsedRealtime()
            val rem = (((deadline - now) + 999L) / 1000L).coerceIn(0L, session.totalSec.toLong()).toInt()
            remaining = rem
            paused = true
            deadline = 0L
            Prefs.setActiveSession(ctx, SavedSession(session.goal.id, session.totalSec, session.startedAtWall, rem, session.streakBefore))
            SessionAlarm.cancel(ctx)
            FocusBlockerService.remainingSec = rem
        } else {
            val rem = remaining.coerceAtLeast(0)
            paused = false
            deadline = SystemClock.elapsedRealtime() + rem * 1000L
            // زمان شروعِ ذخیره‌شده را جوری جابه‌جا می‌کنیم که زمان مکث در محاسبهٔ بازیابی نیاید
            val virtualStart = System.currentTimeMillis() - (session.totalSec - rem) * 1000L
            Prefs.setActiveSession(ctx, SavedSession(session.goal.id, session.totalSec, virtualStart, -1, session.streakBefore))
            SessionAlarm.schedule(
                ctx,
                System.currentTimeMillis() + rem * 1000L,
                session.goal.label,
                session.totalSec,
                session.totalSec - rem
            )
        }
    }

    BackHandler(enabled = true) {
        if (finished) {
            Feedback.stopAlarm()
            onExit()
        } else {
            askCancel = true
        }
    }

    val livePulse = rememberInfiniteTransition(label = "liveDot")
    val dotAlpha by livePulse.animateFloat(
        initialValue = 1f,
        targetValue = 0.3f,
        animationSpec = infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "dotAlpha"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        // ── پس‌زمینهٔ کاجی با هالهٔ گرم بالا ──
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF1A463D), Color(0xFF102E29), Color(0xFF0A1E1B))
                    )
                )
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x3DE0A63C), Color.Transparent),
                        center = Offset(size.width * 0.5f, size.height * 0.06f),
                        radius = size.width * 0.95f
                    ),
                    radius = size.width * 0.95f,
                    center = Offset(size.width * 0.5f, size.height * 0.06f)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 22.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // ── ردیف بالا: هدف + وضعیت زنده ──
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color.White.copy(alpha = 0.075f))
                        .border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(999.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LineIcon(res = goalIconRes(session.goal), tint = Color(0xFFF0B25A), size = 16.dp)
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = session.goal.label,
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp, lineHeight = 16.sp),
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFFF3ECDD)
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(if (paused) Color(0xFFB4CCC4).copy(alpha = 0.7f) else Color(0xFFF0B25A).copy(alpha = dotAlpha))
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (paused) "مکث" else "در حال دم کشیدن",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, lineHeight = 15.sp),
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFFB4CCC4)
                    )
                }
            }

            Spacer(Modifier.weight(1f))

            // ── تایمر ──
            Text(
                text = TimeFmt.mmSs(remaining),
                style = MaterialTheme.typography.displaySmall.copy(
                    fontSize = 56.sp,
                    lineHeight = 66.sp,
                    letterSpacing = 1.sp
                ),
                fontWeight = FontWeight.Bold,
                color = Color(0xFFF7F0E0)
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "از ${faNum(session.totalSec / 60)} دقیقه · ${faNum((progress * 100).toInt().coerceIn(0, 100))}٪ گذشته",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp, lineHeight = 16.sp),
                color = Color(0xFFB4CCC4)
            )
            Spacer(Modifier.height(10.dp))

            // ── صحنهٔ استکان با بخار ──
            Box(
                modifier = Modifier.size(width = 150.dp, height = 186.dp),
                contentAlignment = Alignment.BottomCenter
            ) {
                SessionSteam(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .size(width = 108.dp, height = 84.dp)
                        .padding(top = 4.dp)
                )
                GlassCup(
                    fillPercent = (progress * 100f).coerceIn(0f, 100f),
                    modifier = Modifier
                        .size(width = 114.dp, height = 160.dp)
                )
            }

            Spacer(Modifier.height(14.dp))

            // ── چیپ قفل (یا هشدار واقعی) ──
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color(0x6B081613))
                    .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(999.dp))
                    .padding(horizontal = 13.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LineIcon(
                    res = R.drawable.ic_ln_lock,
                    tint = if (blockerLive) Color(0xFFF0B25A) else Color(0xFFF5A398),
                    size = 14.dp
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = if (blockerLive) lockText else "سرویس قفل فعال نیست — برای قفل اپ‌ها دسترسی را روشن کن",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, lineHeight = 15.sp, textAlign = TextAlign.Center),
                    fontWeight = FontWeight.Medium,
                    color = if (blockerLive) Color(0xFFBFD4CD) else Color(0xFFF5A398)
                )
            }

            Spacer(Modifier.weight(1f))

            // ── کنترل‌ها: مکث/ادامه + پایان ──
            Row(
                horizontalArrangement = Arrangement.spacedBy(34.dp),
                verticalAlignment = Alignment.Top
            ) {
                ControlButton(
                    icon = if (paused) R.drawable.ic_ln_play else R.drawable.ic_ln_pause,
                    label = if (paused) "ادامه" else "مکث",
                    primary = true,
                    onClick = { togglePause() }
                )
                ControlButton(
                    icon = R.drawable.ic_ln_stop,
                    label = "پایان",
                    primary = false,
                    onClick = { askCancel = true }
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = "گوشی را رها کن؛ چای خودش دم می‌کشد.",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, lineHeight = 15.sp, textAlign = TextAlign.Center),
                color = Color(0xFF8FAEA5)
            )
            Spacer(Modifier.height(4.dp))
        }

        // ── کارت پایان جلسه ──
        AnimatedVisibility(
            visible = finished,
            enter = fadeIn(tween(360)) + scaleIn(tween(460), initialScale = 0.9f),
            modifier = Modifier.fillMaxSize()
        ) {
            val done = recorded
            if (done != null) {
                SessionCompleteCard(
                    goal = session.goal,
                    elapsedSec = session.totalSec,
                    plannedSec = session.totalSec,
                    prevStreak = prevStreakAtFinish,
                    recorded = done,
                    onDone = {
                        Feedback.stopAlarm()
                        onExit()
                    },
                    onAgain = {
                        Feedback.stopAlarm()
                        onAgain(session.goal, (session.totalSec / 60).coerceAtLeast(1))
                    }
                )
            }
        }
    }

    if (askCancel) {
        AlertDialog(
            onDismissRequest = { askCancel = false },
            containerColor = Chai.Surface,
            title = {
                Text(
                    text = "جلسه را لغو کنی؟",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Chai.Ink
                )
            },
            text = {
                Text(
                    text = "جلسه نیمه‌کاره ثبت می‌شود و استراک امروز به‌عنوان روز کامل حساب نمی‌شود.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Chai.Ink2
                )
            },
            confirmButton = {
                TextButton(onClick = { askCancel = false; cancelSession() }) {
                    Text("بله، لغو کن", color = Chai.Danger, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { askCancel = false }) {
                    Text("ادامهٔ تمرکز", color = Chai.AmberStrong, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
private fun ControlButton(
    icon: Int,
    label: String,
    primary: Boolean,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .chaiPress(interaction)
                .size(58.dp)
                .clip(CircleShape)
                .background(if (primary) Color(0xFFF7F0E0) else Color(0x1AF08A7E))
                .then(
                    if (primary) Modifier
                    else Modifier.border(1.dp, Color(0x4DF08A7E), CircleShape)
                )
                .clickable(interactionSource = interaction, indication = null) { onClick() },
            contentAlignment = Alignment.Center
        ) {
            LineIcon(
                res = icon,
                tint = if (primary) Color(0xFF173F38) else Color(0xFFF5A398),
                size = 24.dp,
                description = label
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp, lineHeight = 15.sp),
            fontWeight = FontWeight.Medium,
            color = if (primary) Color(0xFFF3ECDD) else Color(0xFFF5A398)
        )
    }
}

/** سه رشته بخار آرام بالای استکان */
@Composable
private fun SessionSteam(modifier: Modifier = Modifier) {
    val tr = rememberInfiniteTransition(label = "sessionSteam")
    val phase by tr.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sessionSteamPhase"
    )
    Canvas(modifier = modifier) {
        val sx = size.width / 90f
        val sy = size.height / 70f
        withTransform({ scale(sx, sy, pivot = Offset.Zero) }) {
            for (i in 0..2) {
                val baseX = 30f + i * 17f
                val local = ((phase + i * 0.18f) % 1f)
                val rise = local * 7f
                val alpha = (0.22f + 0.7f * kotlin.math.sin(local * Math.PI).toFloat()).coerceIn(0f, 1f)
                val p = Path().apply {
                    moveTo(baseX, 66f)
                    cubicTo(baseX - 7f, 56f, baseX + 7f, 50f, baseX, 39f)
                    cubicTo(baseX - 7f, 28f, baseX + 7f, 22f, baseX, 12f)
                }
                withTransform({ translate(0f, -rise) }) {
                    drawPath(
                        path = p,
                        color = Color(0xFFF7F0E0).copy(alpha = alpha),
                        style = Stroke(width = 2.2f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                }
            }
        }
    }
}

/**
 * کارت پایان جلسه — «فنجان تمام شد» با استراکِ واقعی بعد از ثبت جلسه.
 */
@Composable
private fun SessionCompleteCard(
    goal: Goal,
    elapsedSec: Int,
    plannedSec: Int,
    prevStreak: Int,
    recorded: List<FocusSession>,
    onDone: () -> Unit,
    onAgain: () -> Unit
) {
    val newStreak = remember(recorded) { Stats.streakDays(recorded) }
    val todaySec = remember(recorded) { Stats.todaySeconds(recorded) }
    val todayCount = remember(recorded) { Stats.todayCompletedCount(recorded) }
    val minutes = elapsedSec / 60
    val todayFocus = if (todaySec >= 3600) TimeFmt.humanHours(todaySec) else "${faNum(todaySec / 60)} دقیقه"
    val tileBg = if (Chai.isDark) Chai.Surface2 else Color(0xFFF1E9DB)
    val shape = RoundedCornerShape(26.dp)
    // لمس‌ها روی پردهٔ پشت کارت بلعیده شوند تا دکمه‌های مکث/پایانِ زیر آن فعال نشوند
    val scrimInteraction = remember { MutableInteractionSource() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xE60A1E1B))
            .clickable(interactionSource = scrimInteraction, indication = null) {}
            .padding(horizontal = 20.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(Chai.Surface)
                .padding(start = 18.dp, end = 18.dp, top = 20.dp, bottom = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // مهر کاجی با فنجان زعفرانی
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(Chai.SelectBg),
                contentAlignment = Alignment.Center
            ) {
                LineIcon(res = R.drawable.ic_ln_cup, tint = Color(0xFFF0B25A), size = 26.dp)
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = "فنجان تمام شد",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, lineHeight = 15.sp),
                fontWeight = FontWeight.Medium,
                color = Chai.Ink2
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = "آفرین، دم کشید!",
                style = MaterialTheme.typography.headlineSmall.copy(fontSize = 22.sp, lineHeight = 32.sp),
                fontWeight = FontWeight.Bold,
                color = Chai.Ink
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = "${faNum(minutes)} دقیقه تمرکز روی ${goal.label}",
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp, lineHeight = 18.sp),
                color = Chai.Ink2,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(14.dp))

            // ── پنل افزایش استراک ──
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(19.dp))
                    .background(Chai.StreakBg)
                    .padding(horizontal = 14.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "استراکت",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, lineHeight = 13.sp),
                        color = Chai.StreakInk2
                    )
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = faNum(newStreak),
                            style = MaterialTheme.typography.headlineMedium.copy(fontSize = 28.sp, lineHeight = 34.sp),
                            fontWeight = FontWeight.Bold,
                            color = Chai.StreakInk
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "روز پیوسته",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, lineHeight = 18.sp),
                            fontWeight = FontWeight.Medium,
                            color = Chai.StreakAmber,
                            modifier = Modifier.padding(bottom = 3.dp)
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${faNum(prevStreak)} بود، ${faNum(newStreak)} شد.",
                        style = MaterialTheme.typography.titleSmall.copy(fontSize = 13.sp, lineHeight = 20.sp),
                        fontWeight = FontWeight.Bold,
                        color = Chai.StreakInk,
                        textAlign = TextAlign.End,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = "امروز هم زنجیره‌ات را نگه داشتی.",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, lineHeight = 15.sp),
                        color = Chai.StreakInk2,
                        textAlign = TextAlign.End,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            Spacer(Modifier.height(10.dp))

            // ── دو کاشی آمار امروز ──
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(tileBg)
                        .padding(vertical = 9.dp, horizontal = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = todayFocus,
                        style = MaterialTheme.typography.titleSmall.copy(fontSize = 14.sp, lineHeight = 21.sp),
                        fontWeight = FontWeight.Bold,
                        color = Chai.Ink,
                        maxLines = 1
                    )
                    Text(
                        text = "تمرکز امروز",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, lineHeight = 14.sp),
                        color = Chai.Ink2
                    )
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(tileBg)
                        .padding(vertical = 9.dp, horizontal = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = faNum(todayCount),
                        style = MaterialTheme.typography.titleSmall.copy(fontSize = 14.sp, lineHeight = 21.sp),
                        fontWeight = FontWeight.Bold,
                        color = Chai.Ink,
                        maxLines = 1
                    )
                    Text(
                        text = "جلسهٔ کامل امروز",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, lineHeight = 14.sp),
                        color = Chai.Ink2
                    )
                }
            }
            Spacer(Modifier.height(14.dp))

            // ── دکمهٔ اصلی ──
            val interaction = remember { MutableInteractionSource() }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(45.dp)
                    .chaiPress(interaction)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Chai.CtaBrush)
                    .clickable(interactionSource = interaction, indication = null) { onDone() },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "برو به خانه",
                    style = MaterialTheme.typography.titleSmall.copy(fontSize = 13.sp, lineHeight = 20.sp),
                    fontWeight = FontWeight.Bold,
                    color = Chai.CtaFg
                )
            }
            Spacer(Modifier.height(8.dp))

            // ── دکمهٔ دوم (کاغذی) ──
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(41.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .border(1.dp, Chai.Line, RoundedCornerShape(14.dp))
                    .clickable { onAgain() },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "یک فنجان دیگر",
                    style = MaterialTheme.typography.titleSmall.copy(fontSize = 12.5.sp, lineHeight = 19.sp),
                    fontWeight = FontWeight.Medium,
                    color = Chai.Ink
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = "فردا هم یک فنجان، همین‌جا منتظرت است.",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, lineHeight = 15.sp, textAlign = TextAlign.Center),
                color = Chai.Ink2,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
