package ir.chai.focus.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.chai.focus.PermState
import ir.chai.focus.Prefs
import ir.chai.focus.R

/** حالت تم: روشن، تیره یا هم‌راه سیستم */
enum class ThemeMode { LIGHT, DARK, SYSTEM }

/**
 * تب تنظیمات — یک صفحهٔ کامل و اسکرول‌شو (بدون دکمهٔ بازگشت).
 * همه‌چیز محلی است: تم، مدت، صدا/لرزش/یادآور، سرویس قفل، داده‌ها.
 */
@Composable
fun SettingsScreen(
    themeMode: ThemeMode,
    onThemeChange: (ThemeMode) -> Unit,
    defaultMinutes: Int,
    onDefaultMinutes: (Int) -> Unit,
    perms: PermState,
    onOpenAccessibility: () -> Unit,
    onOpenAppDetails: () -> Unit,
    onOpenBlockedApps: () -> Unit,
    blockedSummary: String,
    soundOn: Boolean,
    onSoundChange: (Boolean) -> Unit,
    vibrateOn: Boolean,
    onVibrateChange: (Boolean) -> Unit,
    reminderOn: Boolean,
    onReminderChange: (Boolean) -> Unit,
    reminderHour: Int,
    reminderMinute: Int,
    onReminderTimeChange: (Int, Int) -> Unit,
    versionName: String,
    onExport: () -> Unit,
    onOpenLegal: (LegalKind) -> Unit,
    onDeleteAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showTimePicker by remember { mutableStateOf(false) }
    var askDelete by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp)
    ) {
        Spacer(Modifier.height(12.dp))
        PageHead(
            overline = "چای",
            title = "تنظیمات",
            subtitle = "همه‌چیز روی همین گوشی می‌ماند؛ نه حسابی، نه اینترنتی."
        )

        // ── نگاه و حس ──
        GroupTitle("نگاه و حس")
        SettingsSheet {
            SettingsRow(
                icon = R.drawable.ic_ln_theme,
                tone = TileTone.neutral,
                title = "تم"
            ) {
                ChaiSegment(
                    options = listOf(
                        ThemeMode.LIGHT to "روشن",
                        ThemeMode.DARK to "تیره",
                        ThemeMode.SYSTEM to "سیستم"
                    ),
                    selected = themeMode,
                    onSelect = onThemeChange,
                    modifier = Modifier.width(122.dp),
                    fontSize = 9.5.sp,
                    verticalPadding = 6.dp
                )
            }
        }
        Spacer(Modifier.height(12.dp))

        // ── تمرکز ──
        GroupTitle("تمرکز")
        SettingsSheet {
            SettingsRow(
                icon = R.drawable.ic_ln_timer,
                tone = TileTone.amber,
                title = "مدت فنجان",
                subtitle = "پیش‌فرضِ شروع"
            ) {
                ChaiSegment(
                    options = Prefs.DURATIONS.map { it to faNum(it) },
                    selected = defaultMinutes,
                    onSelect = onDefaultMinutes,
                    modifier = Modifier.width(148.dp),
                    fontSize = 9.5.sp,
                    verticalPadding = 6.dp
                )
            }
            RowDivider()
            SettingsRow(
                icon = R.drawable.ic_ln_sound,
                tone = TileTone.neutral,
                title = "صدای پایان جلسه",
                subtitle = "وقتی فنجان تمام شد خبر می‌دهد"
            ) {
                ChaiSwitch(checked = soundOn, onChange = onSoundChange)
            }
            RowDivider()
            SettingsRow(
                icon = R.drawable.ic_ln_vibrate,
                tone = TileTone.neutral,
                title = "لرزش پایان جلسه"
            ) {
                ChaiSwitch(checked = vibrateOn, onChange = onVibrateChange)
            }
            RowDivider()
            SettingsRow(
                icon = R.drawable.ic_ln_bell,
                tone = TileTone.amber,
                title = "یادآور روزانه",
                subtitle = "هر روز سرِ وقت یادت می‌اندازد"
            ) {
                ChaiSwitch(checked = reminderOn, onChange = onReminderChange)
            }
            RowDivider()
            SettingsRow(
                icon = R.drawable.ic_ln_timer,
                tone = TileTone.neutral,
                title = "ساعت یادآوری",
                onClick = { showTimePicker = true }
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(9.dp))
                        .background(Chai.AmberSoft)
                        .padding(horizontal = 9.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = faTime(reminderHour, reminderMinute),
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp, lineHeight = 16.sp),
                        fontWeight = FontWeight.Bold,
                        color = Chai.AmberStrong
                    )
                }
                Spacer(Modifier.width(4.dp))
                LineIcon(R.drawable.ic_ln_chev, Chai.Ink2, size = 16.dp)
            }
        }
        Spacer(Modifier.height(12.dp))

        // ── قفل حواس‌پرتها ──
        GroupTitle("قفل حواس‌پرتها")
        SettingsSheet {
            SettingsRow(
                icon = R.drawable.ic_ln_shield,
                tone = if (perms.accessibility) TileTone.ok else TileTone.neutral,
                title = "سرویس قفل",
                subtitle = "در جلسه، اپ‌های حواس‌پرست را می‌بندد",
                onClick = onOpenAccessibility
            ) {
                if (perms.accessibility) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(Chai.OkBg)
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LineIcon(R.drawable.ic_ln_check, Chai.OkFg, size = 12.dp)
                        Spacer(Modifier.width(3.dp))
                        Text(
                            text = "فعال",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, lineHeight = 13.sp),
                            fontWeight = FontWeight.Bold,
                            color = Chai.OkFg
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(Chai.AmberSoft)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "غیرفعال",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, lineHeight = 13.sp),
                            fontWeight = FontWeight.Bold,
                            color = Chai.AmberStrong
                        )
                    }
                }
                Spacer(Modifier.width(4.dp))
                LineIcon(R.drawable.ic_ln_chev, Chai.Ink2, size = 16.dp)
            }
            if (!perms.accessibility) {
                // راهنمای واقعی «برنامهٔ محافظت‌شده» — بدون ترساندن
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Chai.Surface2)
                        .padding(horizontal = 10.dp, vertical = 9.dp)
                ) {
                    Text(
                        text = "اگر گوشی اجازهٔ روشن‌کردن نداد، در صفحهٔ «برنامه» کلید «اجازهٔ تنظیمات محدود» را روشن کن.",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, lineHeight = 16.sp),
                        color = Chai.Ink2
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "باز کردن صفحهٔ برنامه",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, lineHeight = 15.sp),
                        fontWeight = FontWeight.Bold,
                        color = Chai.AmberStrong,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onOpenAppDetails() }
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    )
                }
            }
            RowDivider()
            SettingsRow(
                icon = R.drawable.ic_ln_apps,
                tone = TileTone.neutral,
                title = "اپ‌های قفل‌شونده",
                subtitle = blockedSummary,
                onClick = onOpenBlockedApps
            ) {
                LineIcon(R.drawable.ic_ln_chev, Chai.Ink2, size = 16.dp)
            }
        }
        Spacer(Modifier.height(12.dp))

        // ── داده‌ها و دربارهٔ چای ──
        GroupTitle("داده‌ها و دربارهٔ چای")
        SettingsSheet {
            SettingsRow(
                icon = R.drawable.ic_ln_share,
                tone = TileTone.neutral,
                title = "گزارش تمرکز",
                subtitle = "خروجی متنی از همهٔ جلسه‌ها",
                onClick = onExport
            ) {
                LineIcon(R.drawable.ic_ln_chev, Chai.Ink2, size = 16.dp)
            }
            RowDivider()
            SettingsRow(
                icon = R.drawable.ic_ln_doc,
                tone = TileTone.neutral,
                title = "قوانین و مقررات",
                onClick = { onOpenLegal(LegalKind.TERMS) }
            ) {
                LineIcon(R.drawable.ic_ln_chev, Chai.Ink2, size = 16.dp)
            }
            RowDivider()
            SettingsRow(
                icon = R.drawable.ic_ln_shield,
                tone = TileTone.neutral,
                title = "سیاست حریم خصوصی",
                subtitle = "هیچ داده‌ای از گوشی بیرون نمی‌رود",
                onClick = { onOpenLegal(LegalKind.PRIVACY) }
            ) {
                LineIcon(R.drawable.ic_ln_chev, Chai.Ink2, size = 16.dp)
            }
            RowDivider()
            SettingsRow(
                icon = R.drawable.ic_ln_trash,
                tone = TileTone.danger,
                title = "پاک کردن همهٔ داده‌ها",
                subtitle = "جلسه‌ها و تنظیمات همین گوشی",
                danger = true,
                onClick = { askDelete = true }
            ) {
                LineIcon(R.drawable.ic_ln_chev, Chai.Ink2, size = 16.dp)
            }
        }

        Spacer(Modifier.height(14.dp))
        FinePrint("چای ۲.۱.۰ · بدون حساب کاربری، بدون اینترنت", color = Chai.Ink2)
        Spacer(Modifier.height(18.dp))
    }

    if (showTimePicker) {
        TimePickerDialog(
            hour = reminderHour,
            minute = reminderMinute,
            onDismiss = { showTimePicker = false },
            onPick = { h, m ->
                showTimePicker = false
                onReminderTimeChange(h, m)
            }
        )
    }

    if (askDelete) {
        AlertDialog(
            onDismissRequest = { askDelete = false },
            title = { Text("پاک کردن همهٔ داده‌ها؟", color = Chai.Ink) },
            text = {
                Text(
                    "همهٔ جلسه‌ها، استراک و تنظیمات این گوشی پاک می‌شود. این کار برگشت‌پذیر نیست.",
                    color = Chai.Ink2,
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                TextButton(onClick = { askDelete = false; onDeleteAll() }) {
                    Text("بله، پاک کن", color = Chai.Danger, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { askDelete = false }) {
                    Text("بی‌خیال", color = Chai.Ink2)
                }
            },
            containerColor = Chai.Surface
        )
    }
}

@Composable
private fun GroupTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, lineHeight = 15.sp),
        fontWeight = FontWeight.Bold,
        color = Chai.Ink2,
        modifier = Modifier.padding(start = 4.dp, bottom = 6.dp, top = 2.dp)
    )
}

@Composable
private fun SettingsSheet(content: @Composable () -> Unit) {
    val shape = RoundedCornerShape(18.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Chai.Surface)
            .border(1.dp, Chai.Line, shape)
            .padding(horizontal = 13.dp)
    ) {
        content()
    }
}

@Composable
private fun RowDivider() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(Chai.Line.copy(alpha = 0.7f))
    )
}

@Composable
private fun SettingsRow(
    icon: Int,
    tone: Pair<Color, Color>,
    title: String,
    subtitle: String? = null,
    danger: Boolean = false,
    onClick: (() -> Unit)? = null,
    trailing: @Composable () -> Unit
) {
    val base = Modifier
        .fillMaxWidth()
        .defaultMinSize(minHeight = 48.dp)
    val clickable = if (onClick != null) base.clickable { onClick.invoke() } else base
    Row(
        modifier = clickable.padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconTile(res = icon, tint = tone.second, bg = tone.first, size = 32.dp, iconSize = 18.dp)
        Spacer(Modifier.width(9.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontSize = 12.5.sp, lineHeight = 19.sp),
                fontWeight = FontWeight.Medium,
                color = if (danger) Chai.Danger else Chai.Ink
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, lineHeight = 14.sp),
                    color = Chai.Ink2,
                    maxLines = 1
                )
            }
        }
        Spacer(Modifier.width(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            trailing()
        }
    }
}

/** انتخاب ساعت و دقیقه — ساده و فارسی */
@Composable
private fun TimePickerDialog(
    hour: Int,
    minute: Int,
    onDismiss: () -> Unit,
    onPick: (Int, Int) -> Unit
) {
    var h by remember { mutableIntStateOf(hour) }
    var m by remember { mutableIntStateOf(minute) }
    val minutes = remember { (0..55 step 5).toList() }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Chai.Surface,
        title = {
            Text(
                text = "ساعت یادآوری",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Chai.Ink
            )
        },
        text = {
            Column {
                Text(
                    text = "ساعت",
                    style = MaterialTheme.typography.labelSmall,
                    color = Chai.Ink2,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    items((0..23).toList()) { v ->
                        TimeChip(text = faNum(v).padStart(2, '۰'), selected = v == h) { h = v }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "دقیقه",
                    style = MaterialTheme.typography.labelSmall,
                    color = Chai.Ink2,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    items(minutes) { v ->
                        TimeChip(text = faNum(v).padStart(2, '۰'), selected = v == m) { m = v }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "یادآوری هر روز ساعت ${faTime(h, m)}",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = Chai.Ink2
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onPick(h, m) }) {
                Text("ثبت", color = Chai.AmberStrong, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("بی‌خیال", color = Chai.Ink2)
            }
        }
    )
}

@Composable
private fun TimeChip(text: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(width = 36.dp, height = 32.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) Chai.SelectBg else Chai.Surface2)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, lineHeight = 14.sp),
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) Chai.SelectFg else Chai.Ink2
        )
    }
}
