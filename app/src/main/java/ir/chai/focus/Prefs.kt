package ir.chai.focus

import android.content.Context
import android.content.SharedPreferences

/** یک جلسهٔ فعالِ ذخیره‌شده — برای برگشت بعد از بستن اپ یا چرخش صفحه */
data class SavedSession(
    val goalId: String,
    val totalSec: Int,
    val startedAt: Long,
    val pausedRemainingSec: Int,   // ‎-1 یعنی در حال اجرا؛ ≥۰ یعنی مکث با این ثانیه‌های باقی‌مانده
    val streakBefore: Int
)

/**
 * تنظیمات کاربر — همه‌چیز محلی و بدون حساب کاربری.
 * هر تنظیم واقعاً کار می‌کند (دکمه‌های تنظیمات به این‌ها وصل‌اند).
 */
object Prefs {

    private const val FILE = "chai_settings"
    private const val UNUSED = Int.MIN_VALUE

    /** مدت‌های مجاز فنجان (دقیقه) */
    val DURATIONS = listOf(15, 25, 30, 45, 60)

    private fun sp(ctx: Context): SharedPreferences =
        ctx.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    /* ───────── صدا و لرزش ───────── */

    /** صدای پایان جلسه */
    fun soundOn(ctx: Context): Boolean = sp(ctx).getBoolean("sound", true)
    fun setSoundOn(ctx: Context, v: Boolean) = sp(ctx).edit().putBoolean("sound", v).apply()

    /** لرزش پایان جلسه */
    fun vibrateOn(ctx: Context): Boolean = sp(ctx).getBoolean("vibrate", true)
    fun setVibrateOn(ctx: Context, v: Boolean) = sp(ctx).edit().putBoolean("vibrate", v).apply()

    /* ───────── یادآور روزانه ───────── */

    fun reminderOn(ctx: Context): Boolean = sp(ctx).getBoolean("reminder_on", false)
    fun setReminderOn(ctx: Context, v: Boolean) = sp(ctx).edit().putBoolean("reminder_on", v).apply()

    fun reminderHour(ctx: Context): Int = sp(ctx).getInt("reminder_h", 8)
    fun setReminderHour(ctx: Context, v: Int) = sp(ctx).edit().putInt("reminder_h", v).apply()

    fun reminderMinute(ctx: Context): Int = sp(ctx).getInt("reminder_m", 0)
    fun setReminderMinute(ctx: Context, v: Int) = sp(ctx).edit().putInt("reminder_m", v).apply()

    /* ───────── اپ‌های قفل‌شونده ───────── */

    /** بسته‌های اضافه‌ای که کاربر خودش انتخاب کرده */
    fun extraBlocked(ctx: Context): Set<String> =
        sp(ctx).getStringSet("blocked_extra", emptySet())?.toSet() ?: emptySet()

    fun setExtraBlocked(ctx: Context, set: Set<String>) =
        sp(ctx).edit().putStringSet("blocked_extra", set.toSet()).apply()

    /* ───────── تمرکز ───────── */

    /** مدت پیش‌فرض جلسه (دقیقه) — همیشه یکی از DURATIONS */
    fun defaultMinutes(ctx: Context): Int {
        val v = sp(ctx).getInt("default_minutes", 30)
        return if (v in DURATIONS) v else 30
    }
    fun setDefaultMinutes(ctx: Context, v: Int) {
        if (v in DURATIONS) sp(ctx).edit().putInt("default_minutes", v).apply()
    }

    /* ───────── جلسهٔ فعال (برای بازیابی بعد از بستن اپ) ───────── */

    fun activeSession(ctx: Context): SavedSession? {
        val s = sp(ctx)
        val goal = s.getString("active_goal", null) ?: return null
        val total = s.getInt("active_total", 0)
        val started = s.getLong("active_started", 0L)
        if (total <= 0 || started <= 0L) return null
        val paused = s.getInt("active_paused", -1)
        val before = s.getInt("active_streak_before", 0)
        return SavedSession(goal, total, started, paused, before)
    }

    fun setActiveSession(ctx: Context, session: SavedSession?) {
        val e = sp(ctx).edit()
        if (session == null) {
            e.remove("active_goal").remove("active_total").remove("active_started")
                .remove("active_paused").remove("active_streak_before")
        } else {
            e.putString("active_goal", session.goalId)
                .putInt("active_total", session.totalSec)
                .putLong("active_started", session.startedAt)
                .putInt("active_paused", session.pausedRemainingSec)
                .putInt("active_streak_before", session.streakBefore)
        }
        e.apply()
    }

    /* ───────── پاک‌سازی ───────── */

    /** پاک کردن همهٔ داده‌های محلی (جلسات، تنظیمات، حساب) — بدون پاک کردن فایل‌های سیستمی */
    fun wipeAll(ctx: Context) {
        sp(ctx).edit().clear().apply()
        ctx.getSharedPreferences("chai_prefs", Context.MODE_PRIVATE).edit().clear().apply()
        // فایل‌های نسخه‌های قدیمی (شمارندهٔ بازدید و…) هم پاک می‌شوند
        ctx.getSharedPreferences("chai_visits", Context.MODE_PRIVATE).edit().clear().apply()
    }
}
