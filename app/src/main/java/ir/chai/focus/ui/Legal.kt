package ir.chai.focus.ui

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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.chai.focus.R

enum class LegalKind { TERMS, PRIVACY }

private data class LegalSection(val title: String, val body: String)

private val TERMS_SECTIONS = listOf(
    LegalSection(
        "۱. پذیرش شرایط",
        "با نصب و استفاده از اپ «چای» این شرایط را می‌پذیرید. اگر با هر بندی مخالف هستید، لطفاً اپ را نصب نکنید یا آن را حذف کنید."
    ),
    LegalSection(
        "۲. چای چه کاری می‌کند",
        "«چای» یک ابزار تمرکز است: هدف و مدت تمرکز را انتخاب می‌کنید، تایمر شروع می‌شود و در طول جلسه اپ‌های حواس‌پرستی که خودتان تعیین کرده‌اید قفل می‌شوند. با پایان کامل جلسه، یک «فنجان» در دفتر استراک شما ثبت می‌شود. اپ یک ابزار خودکار است و مسئولیت کیفیت یا بازدهی تمرکز شما با خودتان است."
    ),
    LegalSection(
        "۳. بدون حساب کاربری و بدون اینترنت",
        "برای استفاده از چای نه ثبت‌نام لازم است، نه حساب کاربری، نه ایمیل یا شماره تلفن. اپ اصلاً مجوز اینترنت ندارد و هیچ داده‌ای از گوشی شما بیرون نمی‌رود. همهٔ جلسه‌ها و تنظیمات فقط روی همین دستگاه ذخیره می‌شوند."
    ),
    LegalSection(
        "۴. استراک و شمارش صادقانه",
        "استراک یعنی روزی که دست‌کم یک جلسهٔ کامل (حداقل یک دقیقه تمرکز کامل‌شده) داشته باشد. جلسه‌ای که نیمه‌کاره لغو شود ثبت می‌شود اما روز کامل حساب نمی‌شود. هیچ عدد، کاربر یا آمار ساختگی در اپ نمایش داده نمی‌شود."
    ),
    LegalSection(
        "۵. دسترسی‌های ویژه",
        "اپ برای قفل کردن اپ‌های انتخاب‌شده از سرویس Accessibility استفاده می‌کند؛ آن هم فقط وقتی یک جلسهٔ تمرکز فعال باشد. اپ محتوای صفحهٔ شما را نمی‌خواند، ذخیره نمی‌کند یا نمی‌فرستد. همچنین برای یادآور روزانه و آلارم پایان جلسه از اعلان‌ها و زمان‌بندی آلارم اندروید استفاده می‌شود. همهٔ این دسترسی‌ها با انتخاب خودتان روشن می‌شوند و هر زمان می‌توانید آن‌ها را خاموش کنید."
    ),
    LegalSection(
        "۶. تبلیغات و محتوای شخص ثالث",
        "هیچ تبلیغی در اپ نمایش داده نمی‌شود و اپ هیچ ابزار ردیابی، تحلیل رفتار یا کیت تبلیغاتی ندارد. اپ محتوای تولیدی کاربران (پست، چت، نظر، پیام) ندارد."
    ),
    LegalSection(
        "۷. داده‌ها و پاک کردن آن‌ها",
        "جلسه‌ها در یک فایل محلی روی گوشی نگه داشته می‌شوند. می‌توانید هر زمان از تنظیمات، همهٔ داده‌ها را پاک کنید یا از گزارش تمرکز خروجی متنی بگیرید. با حذف اپ، همهٔ داده‌های محلی هم پاک می‌شوند."
    ),
    LegalSection(
        "۸. تغییرات شرایط",
        "ممکن است این شرایط به‌روز شود. نسخهٔ معتبر همیشه در همین صفحه در دسترس است. ادامهٔ استفاده از اپ به‌معنای پذیرش نسخهٔ جدید است."
    ),
    LegalSection(
        "۹. محدودیت مسئولیت",
        "اپ «چای» به‌صورت «همان‌طور که هست» ارائه می‌شود. سازنده هیچ تضمینی برای بی‌وقفه بودن اپ، دقت مطلق شمارش زمان یا نتیجهٔ تمرکز شما ندارد. مسئولیت هرگونه خسارت ناشی از استفاده از اپ بر عهدهٔ خود کاربر است."
    ),
    LegalSection(
        "۱۰. قانون حاکم و تماس",
        "این شرایط تابع قوانین جمهوری اسلامی ایران است. سازنده: ابوالفضل صمدی — تهران. برای هر پرسش دربارهٔ این شرایط از راه صفحهٔ برنامه در فروشگاه با سازنده در تماس باشید."
    )
)

private val PRIVACY_SECTIONS = listOf(
    LegalSection(
        "۱. خلاصهٔ ساده",
        "چای هیچ اطلاعاتی از شما جمع‌آوری، ذخیره یا ارسال نمی‌کند. اپ مجوز اینترنت (INTERNET) ندارد؛ پس حتی اگر بخواهد هم نمی‌تواند چیزی به بیرون بفرستد."
    ),
    LegalSection(
        "۲. چه چیزهایی روی گوشی ذخیره می‌شود",
        "جلسه‌های تمرکز (هدف، مدت، زمان شروع و پایان، کامل یا نیمه‌کاره) در فایل sessions.json و تنظیمات (تم، مدت پیش‌فرض، صدا، لرزش، یادآور، اپ‌های انتخاب‌شده) در حافظهٔ محلی اپ ذخیره می‌شوند. این داده‌ها فقط روی همان گوشی می‌مانند و در اختیار سازنده یا شخص سوم قرار نمی‌گیرند."
    ),
    LegalSection(
        "۳. چه چیزی جمع‌آوری نمی‌شود",
        "نه نام، نه ایمیل یا شماره تلفن، نه موقعیت مکانی، نه شناسه دستگاه یا تبلیغاتی، نه مخاطبین، نه فایل‌ها، نه محتوای صفحه‌ها و نه آمار استفاده. هیچ ابزار تحلیل رفتار یا گزارش خطا (Crashlytics و مانند آن) در اپ نیست."
    ),
    LegalSection(
        "۴. دسترسی‌ها و دلیل آن‌ها",
        "• سرویس Accessibility: فقط برای قفل کردن اپ‌های انتخاب‌شده در طول جلسهٔ فعال. اپ فقط نام بستهٔ اپ بازشده را بررسی می‌کند و هیچ محتوایی نمی‌خواند.\n" +
            "• اعلان‌ها: برای یادآور روزانه و اعلان پایان جلسه.\n" +
            "• لرزش: برای لرزش پایان جلسه (اگر در تنظیمات روشن باشد).\n" +
            "• آلارم و راه‌اندازی مجدد: برای به صدا درآمدن آلارم پایان جلسه سرِ وقت و تنظیم دوبارهٔ یادآور بعد از ریستارت گوشی."
    ),
    LegalSection(
        "۵. اشتراک‌گذاری گزارش",
        "اگر دکمهٔ «گزارش تمرکز» را بزنید، متن گزارش به‌صورت محلی ساخته می‌شود و فقط اگر خودتان انتخاب کنید، از طریق منوی اشتراک‌گذاری اندروید به اپ دیگری فرستاده می‌شود. چای در این کار هیچ سروری دخیل نیست."
    ),
    LegalSection(
        "۶. حذف داده‌ها",
        "از تنظیمات ← «پاک کردن همهٔ داده‌ها» می‌توانید همهٔ جلسه‌ها و تنظیمات را پاک کنید. حذف اپ از گوشی هم همهٔ داده‌های محلی را پاک می‌کند. نسخهٔ پشتیبان ابری یا سروری وجود ندارد."
    ),
    LegalSection(
        "۷. کودکان و محتوای نامناسب",
        "اپ محتوای نامناسب، تبلیغات یا شبکهٔ اجتماعی ندارد و برای همهٔ سنین بی‌خطر است."
    ),
    LegalSection(
        "۸. تغییرات و تماس",
        "اگر این سیاست تغییر کند، نسخهٔ جدید در همین صفحه و در صفحهٔ فروشگاه به‌روز می‌شود. برای پرسش‌ها از راه صفحهٔ برنامه در فروشگاه با سازنده (ابوالفضل صمدی) در تماس باشید."
    )
)

@Composable
fun LegalScreen(kind: LegalKind, onBack: () -> Unit) {
    val title = if (kind == LegalKind.PRIVACY) "سیاست حریم خصوصی" else "قوانین و مقررات"
    val overline = if (kind == LegalKind.PRIVACY) "حریم خصوصی" else "قوانین"
    val sections = if (kind == LegalKind.PRIVACY) PRIVACY_SECTIONS else TERMS_SECTIONS

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Chai.Bg)
            .statusBarsPadding()
            .padding(horizontal = 18.dp)
    ) {
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onBack() }
                    .padding(6.dp)
            ) {
                LineIcon(R.drawable.ic_ln_chev, Chai.Ink, size = 22.dp, description = "بازگشت")
            }
            Spacer(Modifier.width(4.dp))
            Column {
                Overline(overline)
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall.copy(fontSize = 21.sp, lineHeight = 30.sp),
                    fontWeight = FontWeight.Bold,
                    color = Chai.Ink
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = "آخرین به‌روزرسانی: نسخهٔ ۲.۱.۰ — آذر ۱۴۰۵",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, lineHeight = 15.sp),
                color = Chai.Ink2,
                modifier = Modifier.padding(bottom = 10.dp, start = 2.dp)
            )
            sections.forEach { s ->
                val shape = RoundedCornerShape(18.dp)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                        .clip(shape)
                        .background(Chai.Surface)
                        .border(1.dp, Chai.Line, shape)
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = s.title,
                        style = MaterialTheme.typography.titleSmall.copy(fontSize = 12.5.sp, lineHeight = 20.sp),
                        fontWeight = FontWeight.Bold,
                        color = Chai.Ink
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = s.body,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp, lineHeight = 21.sp),
                        color = Chai.Ink2
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
        }
    }
}
