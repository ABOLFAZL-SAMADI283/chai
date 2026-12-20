package ir.chai.focus

import android.Manifest
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import ir.chai.focus.ui.BlockedAppsScreen
import ir.chai.focus.ui.Chai
import ir.chai.focus.ui.ChaiBottomBar
import ir.chai.focus.ui.ChaiSplashScreen
import ir.chai.focus.ui.ChaiTab
import ir.chai.focus.ui.ChaiTheme
import ir.chai.focus.ui.HomeScreen
import ir.chai.focus.ui.LegalKind
import ir.chai.focus.ui.LegalScreen
import ir.chai.focus.ui.PermState
import ir.chai.focus.ui.SettingsScreen
import ir.chai.focus.ui.StatsScreen
import ir.chai.focus.ui.ThemeMode
import ir.chai.focus.ui.blockedSummaryText
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {

    /** اجازهٔ اعلان (برای یادآور روزانه و اعلان پایان جلسه) */
    private val notificationPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) {
                Feedback.ensureChannels(this)
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Feedback.ensureChannels(this)
        if (Prefs.reminderOn(this)) {
            ReminderScheduler.schedule(this, Prefs.reminderHour(this), Prefs.reminderMinute(this))
        }
        setContent {
            var themeMode by remember { mutableStateOf(ThemePrefs.load(this@MainActivity)) }
            var splashDone by remember { mutableStateOf(false) }
            ChaiTheme(darkTheme = themeMode.resolve()) {
                if (!splashDone) {
                    ChaiSplashScreen(onFinished = { splashDone = true })
                } else {
                    ChaiApp(
                        themeMode = themeMode,
                        onThemeChange = {
                            themeMode = it
                            ThemePrefs.save(this@MainActivity, it)
                        },
                        onRequestNotifications = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                Feedback.ensureChannels(this@MainActivity)
                            }
                        }
                    )
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        AppVisibility.foreground = true
        // اگر آلارم در پس‌زمینه زنگ زده بود، با برگشت کاربر قطع شود (کارت پایان باز است یا جلسه‌ای نیست)
        val saved = Prefs.activeSession(this)
        val expired = saved != null && saved.pausedRemainingSec < 0 &&
            System.currentTimeMillis() - saved.startedAt >= saved.totalSec * 1000L
        if (saved == null || expired) Feedback.stopAlarm()
    }

    override fun onStop() {
        super.onStop()
        AppVisibility.foreground = false
    }
}

/** ذخیرهٔ حالت روشن/تیره/سیستم */
object ThemePrefs {
    private const val FILE = "chai_prefs"
    private const val KEY = "theme_mode"

    fun load(ctx: Context): ThemeMode {
        val v = ctx.getSharedPreferences(FILE, Context.MODE_PRIVATE).getString(KEY, "SYSTEM") ?: "SYSTEM"
        return runCatching { ThemeMode.valueOf(v) }.getOrDefault(ThemeMode.SYSTEM)
    }

    fun save(ctx: Context, mode: ThemeMode) {
        ctx.getSharedPreferences(FILE, Context.MODE_PRIVATE).edit().putString(KEY, mode.name).apply()
    }
}

@Composable
fun ThemeMode.resolve(): Boolean = when (this) {
    ThemeMode.LIGHT -> false
    ThemeMode.DARK -> true
    ThemeMode.SYSTEM -> isSystemInDarkTheme()
}

@Composable
fun ChaiApp(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    onThemeChange: (ThemeMode) -> Unit = {},
    onRequestNotifications: () -> Unit = {}
) {
    val ctx = LocalContext.current
    val store = remember { SessionStore(ctx) }
    val rootView = LocalView.current

    // نوارهای سیستم هم‌رنگ کاغذ — صفحهٔ جلسه خودش رنگ تیره را جدا اعمال می‌کند
    SideEffect {
        val window = (rootView.context as? ComponentActivity)?.window ?: return@SideEffect
        val dark = Chai.isDark
        window.statusBarColor = Chai.Bg.toArgb()
        window.navigationBarColor = Chai.Bg.toArgb()
        WindowCompat.getInsetsController(window, rootView).apply {
            isAppearanceLightStatusBars = !dark
            isAppearanceLightNavigationBars = !dark
        }
    }

    var tab by rememberSaveable { mutableStateOf(ChaiTab.CHAI) }
    var sessions by remember { mutableStateOf(store.load()) }
    // بازیابی جلسهٔ فعال بعد از بستن اپ (اگر ذخیره شده باشد)
    var active by remember {
        mutableStateOf(Prefs.activeSession(ctx)?.toActiveSession())
    }
    var perms by remember { mutableStateOf(PermState.read(ctx)) }
    var defaultMinutes by remember { mutableIntStateOf(Prefs.defaultMinutes(ctx)) }
    var soundOn by remember { mutableStateOf(Prefs.soundOn(ctx)) }
    var vibrateOn by remember { mutableStateOf(Prefs.vibrateOn(ctx)) }
    var reminderOn by remember { mutableStateOf(Prefs.reminderOn(ctx)) }
    var reminderHourS by remember { mutableIntStateOf(Prefs.reminderHour(ctx)) }
    var reminderMinuteS by remember { mutableIntStateOf(Prefs.reminderMinute(ctx)) }
    var toast by remember { mutableStateOf<String?>(null) }
    var legalKind by remember { mutableStateOf<LegalKind?>(null) }
    var blockedAppsOpen by remember { mutableStateOf(false) }
    var blockedTick by remember { mutableIntStateOf(0) }

    // وضعیت دسترسی‌ها: هر بار که کاربر از تنظیمات برمی‌گردد دوباره بررسی می‌شود
    val activity = ctx as? ComponentActivity
    DisposableEffect(activity) {
        val obs = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) perms = PermState.read(ctx)
        }
        activity?.lifecycle?.addObserver(obs)
        onDispose { activity?.lifecycle?.removeObserver(obs) }
    }

    // پیام کوتاه
    LaunchedEffect(toast) {
        if (toast != null) {
            delay(2600)
            toast = null
        }
    }

    // ── صفحهٔ قوانین ──
    val legal = legalKind
    if (legal != null) {
        LegalScreen(kind = legal, onBack = { legalKind = null })
        return
    }

    // ── انتخاب اپ‌های قفل‌شونده ──
    if (blockedAppsOpen) {
        var selected by remember { mutableStateOf(Prefs.extraBlocked(ctx)) }
        BlockedAppsScreen(
            selected = selected,
            onToggle = { pkg ->
                selected = if (pkg in selected) selected - pkg else selected + pkg
                Prefs.setExtraBlocked(ctx, selected)
            },
            onBack = {
                blockedAppsOpen = false
                blockedTick++
            }
        )
        return
    }

    // ── جلسهٔ تمرکز ──
    val session = active
    if (session != null) {
        key(session.startedAtWall, session.goal.id, session.totalSec, session.pausedRemainingSec >= 0) {
            SessionScreen(
                session = session,
                sessions = sessions,
                onRecord = { completed, elapsedSec, endedAt ->
                    val list = store.add(
                        FocusSession(
                            id = "s_${endedAt}_${(0..999).random()}",
                            goal = session.goal.id,
                            plannedSec = session.totalSec,
                            actualSec = elapsedSec,
                            startedAt = session.startedAtWall,
                            completed = completed,
                            endedAt = endedAt
                        )
                    )
                    sessions = list
                    list
                },
                onExit = {
                    Prefs.setActiveSession(ctx, null)
                    SessionAlarm.cancel(ctx)
                    Feedback.stopAlarm()
                    FocusBlockerService.sessionActive = false
                    FocusBlockerService.remainingSec = 0
                    active = null
                },
                onAgain = { goal, minutes ->
                    val total = minutes * 60
                    val now = System.currentTimeMillis()
                    val s = ActiveSession(
                        goal = goal,
                        totalSec = total,
                        startedAtWall = now,
                        deadlineElapsed = SystemClock.elapsedRealtime() + total * 1000L,
                        pausedRemainingSec = -1,
                        streakBefore = Stats.streakDays(sessions)
                    )
                    Prefs.setActiveSession(ctx, SavedSession(goal.id, total, now, -1, s.streakBefore))
                    Feedback.stopAlarm()
                    SessionAlarm.cancel(ctx)
                    active = s
                }
            )
        }
        return
    }

    Box(modifier = Modifier.fillMaxSize()) {
    Scaffold(
        containerColor = Chai.Bg,
        bottomBar = {
            ChaiBottomBar(current = tab, onSelect = { tab = it })
        }
    ) { padding ->
        AnimatedContent(
            targetState = tab,
            transitionSpec = {
                (fadeIn(tween(180)) + slideInHorizontally { it / 24 }) togetherWith
                    (fadeOut(tween(140)) + slideOutHorizontally { -it / 24 })
            },
            label = "tabContent",
            modifier = Modifier.padding(padding).fillMaxSize()
        ) { t ->
            when (t) {
                ChaiTab.CHAI -> HomeScreen(
                    sessions = sessions,
                    defaultMinutes = defaultMinutes,
                    perms = perms,
                    onOpenAccessibility = { Permissions.openAccessibilitySettings(ctx) },
                    onStart = { goal, minutes ->
                        val total = minutes * 60
                        val now = System.currentTimeMillis()
                        val s = ActiveSession(
                            goal = goal,
                            totalSec = total,
                            startedAtWall = now,
                            deadlineElapsed = SystemClock.elapsedRealtime() + total * 1000L,
                            pausedRemainingSec = -1,
                            streakBefore = Stats.streakDays(sessions)
                        )
                        Prefs.setActiveSession(ctx, SavedSession(goal.id, total, now, -1, s.streakBefore))
                        active = s
                    }
                )

                ChaiTab.STREAK -> StatsScreen(sessions = sessions)

                ChaiTab.SETTINGS -> SettingsScreen(
                    themeMode = themeMode,
                    onThemeChange = onThemeChange,
                    defaultMinutes = defaultMinutes,
                    onDefaultMinutes = {
                        defaultMinutes = it
                        Prefs.setDefaultMinutes(ctx, it)
                    },
                    perms = perms,
                    onOpenAccessibility = { Permissions.openAccessibilitySettings(ctx) },
                    onOpenAppDetails = { Permissions.openAppDetails(ctx) },
                    onOpenBlockedApps = { blockedAppsOpen = true },
                    blockedSummary = remember(blockedTick) { blockedSummaryText(ctx) },
                    soundOn = soundOn,
                    onSoundChange = { on ->
                        soundOn = on
                        Prefs.setSoundOn(ctx, on)
                        if (on) {
                            AlarmPlayer.start(ctx, 4, vibrateOn)
                        } else {
                            Feedback.stopAlarm()
                        }
                    },
                    vibrateOn = vibrateOn,
                    onVibrateChange = { on ->
                        vibrateOn = on
                        Prefs.setVibrateOn(ctx, on)
                        if (on) Feedback.vibrate(ctx)
                    },
                    reminderOn = reminderOn,
                    onReminderChange = { on ->
                        reminderOn = on
                        Prefs.setReminderOn(ctx, on)
                        if (on) {
                            ReminderScheduler.schedule(ctx, reminderHourS, reminderMinuteS)
                            onRequestNotifications()
                        } else {
                            ReminderScheduler.cancel(ctx)
                        }
                    },
                    reminderHour = reminderHourS,
                    reminderMinute = reminderMinuteS,
                    onReminderTimeChange = { h, m ->
                        reminderHourS = h
                        reminderMinuteS = m
                        Prefs.setReminderHour(ctx, h)
                        Prefs.setReminderMinute(ctx, m)
                        if (reminderOn) ReminderScheduler.schedule(ctx, h, m)
                    },
                    versionName = appVersion(ctx),
                    onExport = { exportReport(ctx, store) },
                    onOpenLegal = { legalKind = it },
                    onDeleteAll = {
                        store.save(emptyList())
                        sessions = emptyList()
                        ReminderScheduler.cancel(ctx)
                        SessionAlarm.cancel(ctx)
                        Prefs.wipeAll(ctx)
                        defaultMinutes = 30
                        soundOn = true
                        vibrateOn = true
                        reminderOn = false
                        reminderHourS = 8
                        reminderMinuteS = 0
                        blockedTick++
                        onThemeChange(ThemeMode.SYSTEM)
                        toast = "همهٔ داده‌ها پاک شد"
                    }
                )
            }
        }
    }

    // ── پیام کوتاه ──
    val msg = toast
    if (msg != null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(Chai.SelectBg)
                    .clickable { toast = null }
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = msg,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = Chai.SelectFg
                )
            }
        }
    }
    }
}

/* ───────────────────────── کمکی‌ها ───────────────────────── */

/** خلاصهٔ اپ‌های قفل‌شونده برای ردیف تنظیمات — از اپ‌های واقعاً نصب‌شده روی گوشی */
fun blockedSummaryText(ctx: Context): String {
    val pkgs = Goal.STUDY.packages + Prefs.extraBlocked(ctx)
    val names = blockedAppLabels(ctx, pkgs)
    return when {
        names.isEmpty() -> "هیچ اپ قابل‌قفلی پیدا نشد"
        names.size <= 3 -> names.joinToString("، ")
        else -> names.take(3).joinToString("، ") + " + ${faNum(names.size - 3)}"
    }
}

/** نسخهٔ برنامه */
private fun appVersion(ctx: Context): String = try {
    val p = ctx.packageManager.getPackageInfo(ctx.packageName, 0)
    "نسخهٔ ${p.versionName}"
} catch (e: Exception) {
    "نسخهٔ ۲.۱.۰"
}

/** اشتراک‌گذاری گزارش تمرکز */
private fun exportReport(ctx: Context, store: SessionStore) {
    val text = store.exportText()
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    try {
        ctx.startActivity(Intent.createChooser(intent, "اشتراک‌گذاری گزارش تمرکز"))
    } catch (e: Exception) {
        // بی‌خیال
    }
}
