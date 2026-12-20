package ir.chai.focus

import android.accessibilityservice.AccessibilityServiceInfo
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.view.accessibility.AccessibilityManager

/**
 * وضعیت دسترسی لازم برای کارکرد «چای».
 *
 * تنها یک دسترسی ویژه لازم است:
 *  - Accessibility → برای قفل کردن اپ‌های حواس‌پرت‌کن در طول جلسهٔ تمرکز.
 *
 * نکتهٔ مهم (اندروید ۱۱ به بعد): اگر اپ از مرورگر نصب شده باشد، اندروید آن را
 * «Protected app» می‌داند و اجازهٔ فعال‌کردن Accessibility را نمی‌دهد. کاربر باید
 * از تنظیمات، کلید «اجازهٔ تنظیمات محدود» (Allow restricted settings) را روشن کند.
 */
object Permissions {

    /** آیا سرویس Accessibility خودمان فعال است؟ */
    fun accessibilityEnabled(ctx: Context): Boolean {
        val am = ctx.getSystemService(Context.ACCESSIBILITY_SERVICE) as? AccessibilityManager ?: return false
        return try {
            am.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK)
                .any { it.resolveInfo?.serviceInfo?.packageName == ctx.packageName }
        } catch (e: Exception) {
            false
        }
    }

    /* ─────────────── باز کردن صفحه‌های تنظیمات ─────────────── */

    fun openAccessibilitySettings(ctx: Context) {
        start(ctx, Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
    }

    /** صفحهٔ «دربارهٔ برنامه» — کلید «اجازهٔ تنظیمات محدود» اینجاست */
    fun openAppDetails(ctx: Context) {
        start(
            ctx,
            Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.fromParts("package", ctx.packageName, null)
            )
        )
    }

    private fun start(ctx: Context, intent: Intent): Boolean = try {
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        ctx.startActivity(intent)
        true
    } catch (e: Exception) {
        false
    }
}

/** وضعیت دسترسی‌ها در یک snapshot */
data class PermState(
    val accessibility: Boolean = false
) {
    val allGranted: Boolean get() = accessibility

    companion object {
        fun read(ctx: Context) = PermState(
            accessibility = Permissions.accessibilityEnabled(ctx)
        )
    }
}
