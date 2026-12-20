package ir.chai.focus

import java.util.concurrent.TimeUnit

/** یک جلسهٔ تمرکز ثبت‌شده. همه‌چیز محلی ذخیره می‌شود؛ بدون حساب کاربری. */
data class FocusSession(
    val id: String,
    val goal: String,          // کلید هدف (Goal.id)
    val plannedSec: Int,       // مدت برنامه‌ریزی‌شده
    val actualSec: Int,        // مدت واقعی تمرکز
    val startedAt: Long,       // زمان شروع (epoch millis)
    val completed: Boolean,    // آیا کامل شد (وگرنه جلسه نیمه‌کاره ماند)
    val endedAt: Long = 0L     // زمان پایان (۰ برای داده‌های قدیمی)
) {
    /** روزی که تمرکز در آن به پایان رسیده؛ برای جلسه‌های قدیمی همان روز شروع */
    val dateKey: String get() = TimeFmt.dayKey(if (endedAt > 0L) endedAt else startedAt)
}

/** هدف‌های تمرکز — هر هدف لیست پیشنهادی اپ‌های حواس‌پرت‌کن خودش را دارد. */
enum class Goal(
    val id: String,
    val label: String,
    val short: String,
    val packages: List<String>
) {
    STUDY(
        "study", "درس خواندن", "درس",
        listOf(
            "org.telegram.messenger", "org.telegram.messenger.web",
            "com.instagram.android", "com.google.android.youtube",
            "com.google.android.apps.youtube", "com.zhiliaoapp.musically",
            "com.twitter.android", "com.reddit.frontpage",
            "com.snapchat.android", "com.facebook.katana",
            "com.aparat", "com.google.android.chrome",
            "org.mozilla.firefox", "com.microsoft.emmx"
        )
    ),
    BOOK(
        "book", "کتاب خواندن", "کتاب",
        listOf(
            "org.telegram.messenger", "org.telegram.messenger.web",
            "com.instagram.android", "com.google.android.youtube",
            "com.google.android.apps.youtube", "com.zhiliaoapp.musically",
            "com.twitter.android", "com.reddit.frontpage",
            "com.google.android.chrome", "org.mozilla.firefox",
            "com.microsoft.emmx", "com.aparat"
        )
    ),
    WORK(
        "work", "کار و پروژه", "کار",
        listOf(
            "org.telegram.messenger", "org.telegram.messenger.web",
            "com.instagram.android", "com.google.android.youtube",
            "com.zhiliaoapp.musically", "com.reddit.frontpage",
            "com.snapchat.android", "com.aparat",
            "com.google.android.chrome", "org.mozilla.firefox"
        )
    ),
    GYM(
        "gym", "ورزش", "ورزش",
        listOf(
            "com.google.android.youtube", "com.google.android.apps.youtube",
            "com.instagram.android", "com.zhiliaoapp.musically",
            "com.aparat", "com.google.android.chrome"
        )
    ),
    SLEEP(
        "sleep", "خواب و استراحت", "خواب",
        listOf(
            "org.telegram.messenger", "org.telegram.messenger.web",
            "com.instagram.android", "com.google.android.youtube",
            "com.google.android.apps.youtube", "com.zhiliaoapp.musically",
            "com.twitter.android", "com.reddit.frontpage",
            "com.snapchat.android", "com.aparat",
            "com.google.android.chrome", "org.mozilla.firefox",
            "com.microsoft.emmx", "com.digikala"
        )
    );

    companion object {
        fun byId(id: String): Goal = entries.firstOrNull { it.id == id } ?: STUDY
    }
}

/** رقم‌های لاتین را فارسی می‌کند — برای نمایش همهٔ اعداد در متن */
fun faDigits(s: String): String {
    val digits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')
    return s.map { if (it in '0'..'9') digits[it - '0'] else it }.joinToString("")
}

object TimeFmt {
    /** قالب mm:ss — نام تابع نباید دونقطه داشته باشد */
    fun mmSs(totalSec: Int): String {
        val m = totalSec / 60
        val s = totalSec % 60
        return faDigits("%02d:%02d".format(m, s))
    }

    fun humanHours(sec: Int): String {
        val h = TimeUnit.SECONDS.toHours(sec.toLong())
        val m = TimeUnit.SECONDS.toMinutes(sec.toLong()) % 60
        return when {
            h > 0 && m > 0 -> faDigits("$h") + " ساعت و " + faDigits("$m") + " دقیقه"
            h > 0 -> faDigits("$h") + " ساعت"
            else -> faDigits("$m") + " دقیقه"
        }
    }

    /** کلید تاریخ (YYYY-MM-DD) در تایم‌زون محلی */
    fun dayKey(millis: Long): String {
        val c = java.util.Calendar.getInstance()
        c.timeInMillis = millis
        return "%04d-%02d-%02d".format(
            c.get(java.util.Calendar.YEAR),
            c.get(java.util.Calendar.MONTH) + 1,
            c.get(java.util.Calendar.DAY_OF_MONTH)
        )
    }

    /** حرف روز هفته برای یک زمان — شنبه=ش … جمعه=ج */
    fun weekdayLetter(millis: Long): String {
        val c = java.util.Calendar.getInstance()
        c.timeInMillis = millis
        return when (c.get(java.util.Calendar.DAY_OF_WEEK)) {
            java.util.Calendar.SATURDAY -> "ش"
            java.util.Calendar.SUNDAY -> "ی"
            java.util.Calendar.MONDAY -> "د"
            java.util.Calendar.TUESDAY -> "س"
            java.util.Calendar.WEDNESDAY -> "چ"
            java.util.Calendar.THURSDAY -> "پ"
            else -> "ج"
        }
    }

    /** تاریخ کوتاه فارسی مثل «یکشنبه ۲۹ آذر» */
    fun todayLabel(millis: Long = System.currentTimeMillis()): String {
        val c = java.util.Calendar.getInstance()
        c.timeInMillis = millis
        val dow = when (c.get(java.util.Calendar.DAY_OF_WEEK)) {
            java.util.Calendar.SATURDAY -> "شنبه"
            java.util.Calendar.SUNDAY -> "یکشنبه"
            java.util.Calendar.MONDAY -> "دوشنبه"
            java.util.Calendar.TUESDAY -> "سه‌شنبه"
            java.util.Calendar.WEDNESDAY -> "چهارشنبه"
            java.util.Calendar.THURSDAY -> "پنجشنبه"
            else -> "جمعه"
        }
        // تبدیل میلادی به جلالی (الگوریتم استاندارد)
        val gy = c.get(java.util.Calendar.YEAR)
        val gm = c.get(java.util.Calendar.MONTH) + 1
        val gd = c.get(java.util.Calendar.DAY_OF_MONTH)
        val gdm = intArrayOf(0, 31, 59, 90, 120, 151, 181, 212, 243, 273, 304, 334)
        val gy2 = if (gm > 2) gy + 1 else gy
        var days = 355666L + 365L * gy + (gy2 + 3) / 4 - (gy2 + 99) / 100 + (gy2 + 399) / 400 +
            gd + gdm[gm - 1]
        var jy = -1595 + 33 * (days / 12053)
        days %= 12053
        jy += 4 * (days / 1461)
        days %= 1461
        if (days > 365) {
            jy += (days - 1) / 365
            days = (days - 1) % 365
        }
        val jm: Int
        val jd: Int
        if (days < 186) {
            jm = 1 + (days / 31).toInt()
            jd = 1 + (days % 31).toInt()
        } else {
            jm = 7 + ((days - 186) / 30).toInt()
            jd = 1 + ((days - 186) % 30).toInt()
        }
        val months = arrayOf("فروردین", "اردیبهشت", "خرداد", "تیر", "مرداد", "شهریور", "مهر", "آبان", "آذر", "دی", "بهمن", "اسفند")
        return "$dow ${faDigits("$jd")} ${months[(jm - 1).coerceIn(0, 11)]}"
    }
}
