package ir.chai.focus

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.Calendar

/**
 * همهٔ داده‌ها در **یک فایل محلی** ذخیره می‌شود (بدون حساب کاربری، بدون سرور).
 * مسیر: filesDir/sessions.json  → در بکاپ اندروید هم دیده می‌شود.
 */
class SessionStore(context: Context) {

    private val file = File(context.filesDir, "sessions.json")

    fun load(): List<FocusSession> {
        if (!file.exists()) return emptyList()
        return try {
            val arr = JSONArray(file.readText())
            (0 until arr.length()).mapNotNull { i ->
                val o = arr.optJSONObject(i) ?: return@mapNotNull null
                FocusSession(
                    id = o.optString("id"),
                    goal = o.optString("goal"),
                    plannedSec = o.optInt("plannedSec"),
                    actualSec = o.optInt("actualSec"),
                    startedAt = o.optLong("startedAt"),
                    completed = o.optBoolean("completed"),
                    endedAt = o.optLong("endedAt", 0L)
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun save(sessions: List<FocusSession>) {
        val arr = JSONArray()
        sessions.forEach { s ->
            arr.put(
                JSONObject().apply {
                    put("id", s.id)
                    put("goal", s.goal)
                    put("plannedSec", s.plannedSec)
                    put("actualSec", s.actualSec)
                    put("startedAt", s.startedAt)
                    put("completed", s.completed)
                    put("endedAt", s.endedAt)
                }
            )
        }
        try {
            // نوشتن اتمیک: اول فایل موقت، بعد جایگزینی
            val tmp = File(file.parentFile, "sessions.json.tmp")
            tmp.writeText(arr.toString())
            if (!tmp.renameTo(file)) {
                file.writeText(arr.toString())
                tmp.delete()
            }
        } catch (e: Exception) {
            // اگر نوشتن ممکن نبود، برنامه از کار نیفتد
        }
    }

    fun add(session: FocusSession): List<FocusSession> {
        val all = load() + session
        save(all)
        return all
    }

    /** خروجی متنی برای اشتراک‌گذاری یا پشتیبان‌گیری دستی */
    fun exportText(sessions: List<FocusSession> = load()): String {
        val sb = StringBuilder()
        sb.append("گزارش تمرکز — چای\n")
        sb.append("───────────────\n")
        sessions.sortedByDescending { it.startedAt }.forEach { s ->
            val g = Goal.byId(s.goal).label
            val status = if (s.completed) "کامل" else "نیمه‌کاره"
            sb.append("${s.dateKey}  $g  ${TimeFmt.humanHours(s.actualSec)}  $status\n")
        }
        sb.append("───────────────\n")
        sb.append("مجموع: ${TimeFmt.humanHours(sessions.sumOf { it.actualSec })}\n")
        sb.append("جلسه‌های کامل: ${faDigits(sessions.count { it.completed }.toString())}\n")
        return sb.toString()
    }
}

/** یک روز در نمودار ۷ روزه */
data class DayStat(val dayStart: Long, val sec: Int, val isToday: Boolean)

/** نقشهٔ حرارتی ۵ هفته (۳۵ خانه، شنبه تا جمعه؛ امروز با todayIndex مشخص است) */
data class HeatData(val levels: List<Int>, val todayIndex: Int)

/** محاسبات آماری روی همان لیست محلی */
object Stats {

    /** روزهایی که حداقل یک جلسهٔ کامل (≥۱ دقیقه) داشته‌اند */
    private fun doneDays(sessions: List<FocusSession>): Set<String> =
        sessions.filter { it.completed && it.actualSec >= 60 }
            .map { it.dateKey }
            .toSet()

    private fun startOfDay(millis: Long): Calendar = Calendar.getInstance().apply {
        timeInMillis = millis
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }

    fun todaySeconds(sessions: List<FocusSession>): Int {
        val today = TimeFmt.dayKey(System.currentTimeMillis())
        return sessions.filter { it.dateKey == today }.sumOf { it.actualSec }
    }

    fun todayCompletedCount(sessions: List<FocusSession>): Int {
        val today = TimeFmt.dayKey(System.currentTimeMillis())
        return sessions.count { it.dateKey == today && it.completed }
    }

    fun todayDone(sessions: List<FocusSession>): Boolean {
        val today = TimeFmt.dayKey(System.currentTimeMillis())
        return sessions.any { it.dateKey == today && it.completed && it.actualSec >= 60 }
    }

    /** ۷ روز اخیر از قدیمی‌ترین تا امروز */
    fun last7(sessions: List<FocusSession>): List<DayStat> {
        val byDay = sessions.groupBy { it.dateKey }
        val out = ArrayList<DayStat>(7)
        val todayKey = TimeFmt.dayKey(System.currentTimeMillis())
        for (i in 6 downTo 0) {
            val c = startOfDay(System.currentTimeMillis())
            c.add(Calendar.DAY_OF_YEAR, -i)
            val key = TimeFmt.dayKey(c.timeInMillis)
            val sec = byDay[key]?.sumOf { it.actualSec } ?: 0
            out.add(DayStat(c.timeInMillis, sec, key == todayKey))
        }
        return out
    }

    /** طولانی‌ترین زنجیرهٔ روزهای کامل تا امروز */
    fun bestStreak(sessions: List<FocusSession>): Int {
        val done = doneDays(sessions)
        if (done.isEmpty()) return 0
        val earliest = sessions.minOf { if (it.endedAt > 0) it.endedAt else it.startedAt }
        val c = startOfDay(earliest)
        val end = startOfDay(System.currentTimeMillis())
        var best = 0
        var cur = 0
        var guard = 0
        while (!c.after(end) && guard < 20000) {
            if (done.contains(TimeFmt.dayKey(c.timeInMillis))) {
                cur++
                if (cur > best) best = cur
            } else {
                cur = 0
            }
            c.add(Calendar.DAY_OF_YEAR, 1)
            guard++
        }
        return best
    }

    /** روزهای پیوستهٔ فعلی */
    fun streakDays(sessions: List<FocusSession>): Int {
        val doneDays = doneDays(sessions)
        if (doneDays.isEmpty()) return 0

        var streak = 0
        val c = startOfDay(System.currentTimeMillis())
        // اگر امروز هنوز جلسه‌ای کامل نشده، از دیروز شروع می‌کنیم
        if (!doneDays.contains(TimeFmt.dayKey(c.timeInMillis))) {
            c.add(Calendar.DAY_OF_YEAR, -1)
        }
        var guard = 0
        while (guard < 20000) {
            val key = TimeFmt.dayKey(c.timeInMillis)
            if (!doneDays.contains(key)) break
            streak++
            c.add(Calendar.DAY_OF_YEAR, -1)
            guard++
        }
        return streak
    }

    /** نقشهٔ حرارتی ۵ هفته: ۵ ردیف × ۷ ستون از شنبه تا جمعه، هفتهٔ جاری ردیف آخر */
    fun heat35(sessions: List<FocusSession>): HeatData {
        val secByDay = sessions.groupBy { it.dateKey }
            .mapValues { (_, v) -> v.sumOf { it.actualSec } }
        val today = startOfDay(System.currentTimeMillis())
        // شنبه = ۰ … جمعه = ۶
        val daysSinceSaturday = today.get(Calendar.DAY_OF_WEEK) % 7
        val start = startOfDay(today.timeInMillis)
        start.add(Calendar.DAY_OF_YEAR, -(daysSinceSaturday + 28))
        val levels = ArrayList<Int>(35)
        val todayIdx = 28 + daysSinceSaturday
        for (i in 0 until 35) {
            val c = startOfDay(start.timeInMillis)
            c.add(Calendar.DAY_OF_YEAR, i)
            val sec = secByDay[TimeFmt.dayKey(c.timeInMillis)] ?: 0
            val level = when {
                sec <= 0 -> 0
                sec < 15 * 60 -> 1
                sec < 30 * 60 -> 2
                sec < 60 * 60 -> 3
                else -> 4
            }
            levels.add(level)
        }
        return HeatData(levels, todayIdx)
    }

    /** روزهای کاملِ هفتهٔ جاری (شنبه تا امروز) */
    fun daysThisWeekDone(sessions: List<FocusSession>): Int {
        val done = doneDays(sessions)
        val today = startOfDay(System.currentTimeMillis())
        val daysSinceSaturday = today.get(Calendar.DAY_OF_WEEK) % 7
        var count = 0
        for (i in 0..daysSinceSaturday) {
            val c = startOfDay(today.timeInMillis)
            c.add(Calendar.DAY_OF_YEAR, -i)
            if (done.contains(TimeFmt.dayKey(c.timeInMillis))) count++
        }
        return count
    }

    fun totalSeconds(sessions: List<FocusSession>): Int = sessions.sumOf { it.actualSec }

    fun completedCount(sessions: List<FocusSession>): Int = sessions.count { it.completed }
}
