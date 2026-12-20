package ir.chai.focus

import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import java.util.Calendar

/** آیا برنامه همین الان روی صفحه است؟ (برای اینکه آلارم دو بار پخش نشود) */
object AppVisibility {
    @Volatile
    var foreground: Boolean = false
}

/**
 * پخش آلارم پایان جلسه — با صدای آلارم گوشی (کانال آلارم) و لرزش.
 * تا وقتی کاربر دکمه‌ای نزند یا زمانش برسد پخش می‌شود.
 */
object AlarmPlayer {

    @Volatile
    var ringing: Boolean = false
        private set

    private var player: MediaPlayer? = null
    private var vibrator: Vibrator? = null
    private val handler = Handler(Looper.getMainLooper())
    private var stopTask: Runnable? = null

    /** شروع آلارم؛ durationSec حداکثر مدت پخش (ثانیه) */
    fun start(ctx: Context, durationSec: Int, withVibration: Boolean) {
        val app = ctx.applicationContext
        stop()
        ringing = true

        // ۱) صدا: اول آلارم، بعد زنگ، بعد اعلان
        val candidates = listOf(
            RingtoneManager.TYPE_ALARM,
            RingtoneManager.TYPE_RINGTONE,
            RingtoneManager.TYPE_NOTIFICATION
        ).mapNotNull { runCatching { RingtoneManager.getDefaultUri(it) }.getOrNull() }
            .distinct()

        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ALARM)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        for (uri: Uri in candidates) {
            val mp = MediaPlayer()
            val ok = runCatching {
                mp.setAudioAttributes(attrs)
                mp.setDataSource(app, uri)
                mp.isLooping = true
                mp.prepare()
                mp.start()
            }.isSuccess
            if (ok) {
                player = mp
                break
            } else {
                runCatching { mp.release() }
            }
        }

        // ۲) لرزش
        if (withVibration) {
            try {
                val v = getVibrator(app)
                if (v != null && v.hasVibrator()) {
                    val pattern = longArrayOf(0, 500, 250, 500, 700)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        v.vibrate(VibrationEffect.createWaveform(pattern, 0))
                    } else {
                        @Suppress("DEPRECATION")
                        v.vibrate(pattern, 0)
                    }
                    vibrator = v
                }
            } catch (e: Exception) {
                // بی‌خیال
            }
        }

        // ۳) توقف خودکار
        val task = Runnable { stop() }
        stopTask = task
        handler.postDelayed(task, durationSec.coerceAtLeast(3) * 1000L + 300L)
    }

    fun stop() {
        stopTask?.let { handler.removeCallbacks(it) }
        stopTask = null
        runCatching { player?.stop() }
        runCatching { player?.release() }
        player = null
        runCatching { vibrator?.cancel() }
        vibrator = null
        ringing = false
    }

    private fun getVibrator(ctx: Context): Vibrator? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (ctx.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            ctx.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
}

/**
 * بازخورد واقعی پایان جلسه: آلارم + لرزش + اعلان.
 * تنظیمات «صدای پایان جلسه» و «لرزش پایان جلسه» دقیقاً همین‌جا اجرا می‌شوند.
 * جلسه‌های ۳۰ دقیقه یا بیشتر آلارم طولانی‌تر (۴۵ ثانیه) می‌زنند.
 */
object Feedback {

    const val CHANNEL_FINISH = "chai_finish_v2"
    const val CHANNEL_REMINDER = "chai_reminder_v2"
    private const val OLD_CHANNEL_FINISH = "chai_finish"
    private const val OLD_CHANNEL_REMINDER = "chai_reminder"

    /** پایان جلسه — آلارم/لرزش/اعلان طبق تنظیمات */
    fun sessionFinished(ctx: Context, elapsedSec: Int, plannedSec: Int, goalLabel: String = "") {
        ensureChannels(ctx)
        val longSession = plannedSec >= 30 * 60
        val sound = Prefs.soundOn(ctx)
        val vib = Prefs.vibrateOn(ctx)
        if (sound) {
            AlarmPlayer.start(ctx, if (longSession) 45 else 15, vib)
        } else if (vib) {
            vibrate(ctx)
        }
        val body = if (goalLabel.isNotBlank()) {
            "${TimeFmt.humanHours(elapsedSec)} تمرکز روی $goalLabel — آفرین!"
        } else {
            "${TimeFmt.humanHours(elapsedSec)} تمرکز — آفرین!"
        }
        notify(ctx, CHANNEL_FINISH, 2001, "چای تمام شد", body, alarm = true)
    }

    /** پایان آلارم (وقتی کاربر کارت پایان را دید یا جلسه را بست) */
    fun stopAlarm() {
        AlarmPlayer.stop()
    }

    /** لرزش کوتاه و ملایم */
    fun vibrate(ctx: Context) {
        try {
            val vib = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = ctx.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                ctx.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            } ?: return
            if (!vib.hasVibrator()) return
            val pattern = longArrayOf(0, 220, 120, 220)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vib.vibrate(VibrationEffect.createWaveform(pattern, -1))
            } else {
                @Suppress("DEPRECATION")
                vib.vibrate(pattern, -1)
            }
        } catch (e: Exception) {
            // بی‌خیال
        }
    }

    /** کانال‌های اعلان (پایان جلسه و یادآور) */
    fun ensureChannels(ctx: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        try {
            val mgr = ctx.getSystemService(NotificationManager::class.java) ?: return
            val sound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)

            // کانال پایان جلسه بی‌صدا است؛ صدا و لرزش را خود AlarmPlayer پخش می‌کند
            val finish = NotificationChannel(
                CHANNEL_FINISH, "پایان جلسه", NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "اعلان وقتی فنجان تمام می‌شود"
                setSound(null, null)
                enableVibration(false)
            }
            val reminder = NotificationChannel(
                CHANNEL_REMINDER, "یادآور تمرکز", NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "یادآوری روزانهٔ شروع تمرکز"
                setSound(
                    sound,
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .setUsage(AudioAttributes.USAGE_NOTIFICATION_EVENT)
                        .build()
                )
            }
            mgr.createNotificationChannel(finish)
            mgr.createNotificationChannel(reminder)
            // کانال‌های نسخه‌های قبلی حذف می‌شوند تا تنظیمات قدیمی (صدای اعلان) باقی نماند
            runCatching { mgr.deleteNotificationChannel(OLD_CHANNEL_FINISH) }
            runCatching { mgr.deleteNotificationChannel(OLD_CHANNEL_REMINDER) }
        } catch (e: Exception) {
            // بی‌خیال
        }
    }

    /** ارسال اعلان */
    fun notify(ctx: Context, channel: String, id: Int, title: String, body: String, alarm: Boolean = false) {
        try {
            ensureChannels(ctx)
            val mgr = ctx.getSystemService(NotificationManager::class.java) ?: return
            val launch = ctx.packageManager.getLaunchIntentForPackage(ctx.packageName) ?: return
            val pi = PendingIntent.getActivity(
                ctx, id, launch,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                Notification.Builder(ctx, channel)
            } else {
                @Suppress("DEPRECATION")
                Notification.Builder(ctx)
            }
            val n = builder
                .setSmallIcon(R.drawable.ic_chai_cup)
                .setContentTitle(title)
                .setContentText(body)
                .setAutoCancel(true)
                .setContentIntent(pi)
                .apply {
                    if (alarm) {
                        setCategory(Notification.CATEGORY_ALARM)
                        setVisibility(Notification.VISIBILITY_PUBLIC)
                        @Suppress("DEPRECATION")
                        setSound(null)
                        @Suppress("DEPRECATION")
                        setVibrate(null)
                    }
                }
                .build()
            mgr.notify(id, n)
        } catch (e: Exception) {
            // بی‌خیال
        }
    }
}

/**
 * زمان‌بندی آلارم پایان جلسه با AlarmManager — حتی اگر صفحه خاموش یا برنامه در پس‌زمینه باشد،
 * سرِ وقت دقیق آلارم پخش می‌شود.
 */
object SessionAlarm {

    private const val REQUEST = 4301
    private const val ACTION = "ir.chai.focus.SESSION_END"
    private const val EXTRA_TOTAL = "total_sec"
    private const val EXTRA_GOAL = "goal_label"
    private const val EXTRA_ELAPSED = "elapsed_sec"

    fun schedule(ctx: Context, endAt: Long, goalLabel: String, plannedSec: Int, elapsedSec: Int) {
        try {
            val am = ctx.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
            val pi = pending(ctx, goalLabel, plannedSec, elapsedSec)
            val launch = ctx.packageManager.getLaunchIntentForPackage(ctx.packageName)
            val show = PendingIntent.getActivity(
                ctx, 0, launch,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            // setAlarmClock دقیق است و به مجوز اضافه‌ای نیاز ندارد
            am.setAlarmClock(AlarmManager.AlarmClockInfo(endAt, show), pi)
        } catch (e: Exception) {
            try {
                val am = ctx.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
                am?.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, endAt, pending(ctx, goalLabel, plannedSec, elapsedSec))
            } catch (e2: Exception) {
                // بی‌خیال — تایمر داخل برنامه همچنان کار می‌کند
            }
        }
    }

    fun cancel(ctx: Context) {
        try {
            val am = ctx.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
            am.cancel(pending(ctx, "", 0, 0))
        } catch (e: Exception) {
            // بی‌خیال
        }
    }

    private fun pending(ctx: Context, goalLabel: String, plannedSec: Int, elapsedSec: Int): PendingIntent {
        val intent = Intent(ctx, SessionAlarmReceiver::class.java).apply {
            action = ACTION
            putExtra(EXTRA_TOTAL, plannedSec)
            putExtra(EXTRA_GOAL, goalLabel)
            putExtra(EXTRA_ELAPSED, elapsedSec)
        }
        return PendingIntent.getBroadcast(
            ctx, REQUEST, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun readTotal(intent: Intent): Int = intent.getIntExtra(EXTRA_TOTAL, 0)
    fun readGoal(intent: Intent): String = intent.getStringExtra(EXTRA_GOAL) ?: ""
    fun readElapsed(intent: Intent): Int = intent.getIntExtra(EXTRA_ELAPSED, 0)
}

/** گیرندهٔ آلارم پایان جلسه — وقتی برنامه روی صفحه نیست آلارم و اعلان پخش می‌کند */
class SessionAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        // اگر برنامه باز است، خود صفحهٔ جلسه پایان را مدیریت و آلارم را پخش می‌کند
        if (AppVisibility.foreground) return
        val planned = SessionAlarm.readTotal(intent)
        val elapsed = SessionAlarm.readElapsed(intent).let { if (it > 0) it else planned }
        val goal = SessionAlarm.readGoal(intent)
        try {
            Feedback.ensureChannels(context)
            val sound = Prefs.soundOn(context)
            val vib = Prefs.vibrateOn(context)
            if (sound) {
                AlarmPlayer.start(context.applicationContext, if (planned >= 30 * 60) 45 else 15, vib)
            } else if (vib) {
                Feedback.vibrate(context)
            }
            val body = "${TimeFmt.humanHours(elapsed)} تمرکز${if (goal.isNotBlank()) " روی $goal" else ""} — آفرین!"
            Feedback.notify(context, Feedback.CHANNEL_FINISH, 2001, "چای تمام شد", body, alarm = true)
        } catch (e: Exception) {
            // بی‌خیال
        }
    }
}

/**
 * یادآور روزانه — واقعی، با AlarmManager.
 * هر روز ساعت انتخابی یک اعلان می‌فرستد.
 */
object ReminderScheduler {

    private const val REQUEST = 4200

    fun schedule(ctx: Context, hour: Int, minute: Int) {
        try {
            val am = ctx.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
            val cal = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, minute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                if (timeInMillis <= System.currentTimeMillis()) add(Calendar.DAY_OF_YEAR, 1)
            }
            am.setInexactRepeating(
                AlarmManager.RTC_WAKEUP,
                cal.timeInMillis,
                AlarmManager.INTERVAL_DAY,
                pendingIntent(ctx)
            )
        } catch (e: Exception) {
            // بی‌خیال
        }
    }

    fun cancel(ctx: Context) {
        try {
            val am = ctx.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
            am.cancel(pendingIntent(ctx))
        } catch (e: Exception) {
            // بی‌خیال
        }
    }

    private fun pendingIntent(ctx: Context): PendingIntent {
        val intent = Intent(ctx, ReminderReceiver::class.java).apply {
            action = "ir.chai.focus.REMINDER"
        }
        return PendingIntent.getBroadcast(
            ctx, REQUEST, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}

/** گیرندهٔ یادآور — اعلان می‌فرستد و برای فردا دوباره تنظیم می‌شود */
class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        Feedback.ensureChannels(context)
        val minutes = Prefs.defaultMinutes(context)
        Feedback.notify(
            context, Feedback.CHANNEL_REMINDER, 3001,
            "وقتشه یک فنجان چای",
            "${faDigits(minutes.toString())} دقیقه تمرکز — اپ‌های حواس‌پرت‌کن قفل می‌شوند"
        )
        if (Prefs.reminderOn(context)) {
            ReminderScheduler.schedule(context, Prefs.reminderHour(context), Prefs.reminderMinute(context))
        }
    }
}

/** بعد از ریستارت گوشی، یادآور دوباره تنظیم می‌شود */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        if (Prefs.reminderOn(context)) {
            ReminderScheduler.schedule(context, Prefs.reminderHour(context), Prefs.reminderMinute(context))
        }
    }
}
