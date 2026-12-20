package ir.chai.focus.ui

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.chai.focus.Prefs
import ir.chai.focus.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** یک اپ نصب‌شده روی دستگاه */
data class InstalledApp(val pkg: String, val label: String)

/** خواندن فهرست اپ‌های قابل اجرا */
suspend fun loadInstalledApps(ctx: Context): List<InstalledApp> = withContext(Dispatchers.IO) {
    val pm = ctx.packageManager
    val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
    try {
        pm.queryIntentActivities(intent, 0)
            .map { InstalledApp(it.activityInfo.packageName, it.loadLabel(pm).toString().trim()) }
            .distinctBy { it.pkg }
            .sortedBy { it.label.lowercase() }
    } catch (e: Exception) {
        emptyList()
    }
}

/**
 * انتخاب اپ‌هایی که در زمان تمرکز قفل شوند.
 * اپ‌های پیش‌فرض هر هدف همیشه بر اساس هدف قفل می‌شوند؛ اینجا می‌توانی اپ‌های بیشتری اضافه کنی.
 */
@Composable
fun BlockedAppsScreen(
    selected: Set<String>,
    onToggle: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ctx = LocalContext.current
    var apps by remember { mutableStateOf<List<InstalledApp>?>(null) }
    var query by remember { mutableStateOf("") }

    LaunchedEffect(Unit) { apps = loadInstalledApps(ctx) }

    val filtered = remember(apps, query) {
        val list = apps.orEmpty()
        if (query.isBlank()) list
        else list.filter {
            it.label.contains(query.trim(), ignoreCase = true) ||
                it.pkg.contains(query.trim(), ignoreCase = true)
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Chai.Bg)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onBack() }
                        .padding(6.dp)
                ) {
                    LineIcon(R.drawable.ic_ln_chev, Chai.Ink, size = 22.dp, description = "بازگشت")
                }
                Spacer(Modifier.width(4.dp))
                Column(Modifier.weight(1f)) {
                    Overline("قفل حواس‌پرتها")
                    Text(
                        text = "اپ‌های قفل‌شونده",
                        style = MaterialTheme.typography.headlineSmall.copy(fontSize = 21.sp, lineHeight = 30.sp),
                        fontWeight = FontWeight.Bold,
                        color = Chai.Ink
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(Chai.AmberSoft)
                        .padding(horizontal = 9.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "${faNum(selected.size)} اپ انتخابی",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, lineHeight = 14.sp),
                        fontWeight = FontWeight.Bold,
                        color = Chai.AmberStrong
                    )
                }
            }
        }

        item {
            Text(
                text = "تلگرام، اینستاگرام، یوتیوب و… بر اساس هدفِ جلسه همیشه قفل می‌شوند. " +
                    "هر اپ دیگری که اینجا انتخاب کنی، در همهٔ جلسه‌ها هم قفل خواهد شد.",
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp, lineHeight = 20.sp),
                color = Chai.Ink2
            )
        }

        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("جست‌وجوی اپ…", style = MaterialTheme.typography.bodySmall, color = Chai.Ink2) },
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = Chai.Ink),
                colors = chaiFieldColors(),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (apps == null) {
            item {
                Box(
                    Modifier.fillMaxWidth().padding(30.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Chai.Amber, strokeWidth = 2.5.dp)
                }
            }
        } else if (filtered.isEmpty()) {
            item {
                Text(
                    text = "اپی پیدا نشد.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Chai.Ink2,
                    modifier = Modifier.padding(vertical = 12.dp)
                )
            }
        } else {
            items(filtered, key = { it.pkg }) { app ->
                val isOn = app.pkg in selected
                val shape = RoundedCornerShape(14.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(shape)
                        .background(Chai.Surface)
                        .border(1.dp, if (isOn) Chai.Amber.copy(alpha = 0.55f) else Chai.Line, shape)
                        .clickable { onToggle(app.pkg) }
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = app.label,
                            style = MaterialTheme.typography.titleSmall.copy(fontSize = 12.5.sp, lineHeight = 19.sp),
                            color = Chai.Ink,
                            fontWeight = if (isOn) FontWeight.Bold else FontWeight.Medium
                        )
                        Text(
                            text = app.pkg,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp, lineHeight = 13.sp),
                            color = Chai.Ink2
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(if (isOn) Chai.SelectBg else Color.Transparent)
                            .then(
                                if (isOn) Modifier
                                else Modifier.border(1.2.dp, Chai.Line, RoundedCornerShape(9.dp))
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isOn) {
                            LineIcon(
                                res = R.drawable.ic_ln_check,
                                tint = Chai.SelectFg,
                                size = 15.dp,
                                description = "قفل می‌شود"
                            )
                        }
                    }
                }
            }
        }
    }
}
