package ir.chai.focus.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.chai.focus.PermState
import ir.chai.focus.R

/**
 * بنر هشدار روی صفحهٔ خانه وقتی سرویس قفل (Accessibility) فعال نیست.
 * کاربر را مستقیم به صفحهٔ تنظیمات دسترسی می‌برد.
 */
@Composable
fun PermissionBanner(
    perms: PermState,
    onOpenAccessibility: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = !perms.allGranted,
        enter = fadeIn(tween(220)) + expandVertically(tween(260)),
        exit = fadeOut(tween(180)) + shrinkVertically(tween(220)),
        modifier = modifier
    ) {
        val shape = RoundedCornerShape(18.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(Chai.AmberSoft)
                .border(1.dp, Chai.Amber.copy(alpha = 0.35f), shape)
                .clickable { onOpenAccessibility() }
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconTile(
                res = R.drawable.ic_ln_lock,
                tint = Chai.AmberStrong,
                bg = Chai.Amber.copy(alpha = 0.16f),
                size = 32.dp,
                iconSize = 17.dp
            )
            Spacer(Modifier.width(9.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = "قفل اپ‌ها هنوز فعال نیست",
                    style = MaterialTheme.typography.titleSmall.copy(fontSize = 12.sp, lineHeight = 18.sp),
                    fontWeight = FontWeight.Bold,
                    color = Chai.Ink
                )
                Text(
                    text = "برای بسته‌شدن اپ‌های حواس‌پرست در جلسه، سرویس قفل را روشن کن.",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, lineHeight = 15.sp),
                    color = Chai.Ink2
                )
            }
            Spacer(Modifier.width(6.dp))
            LineIcon(R.drawable.ic_ln_chev, Chai.AmberStrong, size = 17.dp)
        }
    }
}
