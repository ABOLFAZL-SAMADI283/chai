package ir.chai.focus.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.chai.focus.R

/** سه تب اصلی برنامه — بدون لیگ، بدون پروفایل شبکه‌ای */
enum class ChaiTab(val label: String, val icon: Int) {
    CHAI("چای", R.drawable.ic_ln_cup),
    STREAK("استراک", R.drawable.ic_ln_streak),
    SETTINGS("تنظیمات", R.drawable.ic_ln_settings)
}

/**
 * نوار پایین صاف و کاغذی — ۶۰dp، خط بالایی ۱dp،
 * و یک خط کوتاه زعفرانی (۲۰×۲٫۵dp) در بالای تب فعال. بدون کپسول شناور.
 */
@Composable
fun ChaiBottomBar(
    current: ChaiTab,
    onSelect: (ChaiTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Chai.Bg)
            .navigationBarsPadding()
    ) {
        HorizontalRule(color = Chai.Line)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ChaiTab.entries.forEach { tab ->
                val selected = tab == current
                val tint by animateColorAsState(
                    targetValue = if (selected) Chai.AmberStrong else Chai.Ink2,
                    animationSpec = tween(180),
                    label = "tabTint"
                )
                val interaction = remember { MutableInteractionSource() }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .height(60.dp)
                        .clickable(
                            interactionSource = interaction,
                            indication = null
                        ) { onSelect(tab) }
                        .testTag("tab_${tab.name}"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Top
                ) {
                    // نشانگر کوتاه بالای تب فعال
                    Box(
                        modifier = Modifier
                            .width(20.dp)
                            .height(2.5.dp)
                            .clip(RoundedCornerShape(99.dp))
                            .background(if (selected) Chai.Amber else androidx.compose.ui.graphics.Color.Transparent)
                    )
                    Spacer(Modifier.weight(1f))
                    LineIcon(
                        res = tab.icon,
                        tint = tint,
                        size = 22.dp
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, lineHeight = 13.sp),
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = tint
                    )
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}
