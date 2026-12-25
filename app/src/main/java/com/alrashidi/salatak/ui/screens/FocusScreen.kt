package com.alrashidi.salatak.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.alrashidi.salatak.SalatakUiState
import com.alrashidi.salatak.data.AzkarData
import com.alrashidi.salatak.ui.components.SectionHeader
import com.alrashidi.salatak.ui.components.WarmCard

@Composable
fun FocusScreen(
    state: SalatakUiState,
    onToggleAppRule: (String) -> Unit,
    onTogglePrayerLock: (Boolean) -> Unit,
    onCompletePositiveBreak: () -> Unit
) {
    var showPositiveOverlayDemo by remember { mutableStateOf(false) }

    val last30 = state.logs.takeLast(30)
    val totalPrayers = last30.sumOf { it.prayersCompleted }
    val totalFocus = last30.sumOf { it.focusMinutes }
    val totalPages = last30.sumOf { it.quranPages }
    val totalSalawat = state.salawatTotal

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text(
                    "التركيز والبديل الإيجابي",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    "استبدل دقائق التشتّت بذكر أو آية بهدوء دون عقاب أو قسوة",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Monthly calm commitment summary
        item {
            WarmCard {
                SectionHeader(
                    title = "ملخص التزامك الهادئ (آخر 30 يوماً)",
                    icon = Icons.Rounded.Insights
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatTile("صلوات مسجلة", "$totalPrayers", Modifier.weight(1f))
                    StatTile("دقائق تركيز", "$totalFocus", Modifier.weight(1f))
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatTile("صفحات قرآن", "$totalPages", Modifier.weight(1f))
                    StatTile("صلاة على النبي ﷺ", "$totalSalawat", Modifier.weight(1f))
                }
            }
        }

        // Prayer-time lock switch + Positive Replacement Preview
        item {
            WarmCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("تفعيل القفل وقت الصلاة", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "لمدة ${state.settings.prayerLockDurationMinutes} دقيقة عند دخول وقت كل صلاة",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = state.settings.enablePrayerTimeLock,
                        onCheckedChange = onTogglePrayerLock
                    )
                }
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = { showPositiveOverlayDemo = true },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.Spa, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("معاينة شاشة «البديل الإيجابي»")
                }
            }
        }

        item {
            SectionHeader(
                title = "قائمة التطبيقات المشتّتة",
                subtitle = "اختر التطبيقات التي تود تهدئة استخدامها وقت الصلاة",
                icon = Icons.Rounded.AppBlocking
            )
        }

        items(state.focusRules) { rule ->
            WarmCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.secondaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.Apps,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(rule.appName, style = MaterialTheme.typography.titleMedium)
                        Text(
                            "الحد اليومي المقترح: ${rule.dailyLimitMinutes} دقيقة",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = rule.isBlocked,
                        onCheckedChange = { onToggleAppRule(rule.packageName) }
                    )
                }
            }
        }
        item { Spacer(Modifier.height(12.dp)) }
    }

    if (showPositiveOverlayDemo) {
        PositiveReplacementDialog(
            requiredCount = state.settings.requiredDhikrToUnlock,
            onDismiss = { showPositiveOverlayDemo = false },
            onUnlocked = {
                onCompletePositiveBreak()
                showPositiveOverlayDemo = false
            }
        )
    }
}

@Composable
private fun StatTile(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun PositiveReplacementDialog(
    requiredCount: Int,
    onDismiss: () -> Unit,
    onUnlocked: () -> Unit
) {
    var count by remember { mutableIntStateOf(0) }
    val verse = remember { AzkarData.quickPositiveVerses.random() }
    val done = count >= requiredCount

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Rounded.SelfImprovement, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
        title = { Text("وقفة سكينة قبل الفتح", textAlign = TextAlign.Center) },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = verse,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "سبّح الله أو صلِّ على النبي ﷺ $requiredCount مرات قبل العودة للتطبيق",
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center
                )
                Button(
                    onClick = { if (!done) count++ },
                    shape = RoundedCornerShape(50)
                ) {
                    Text(if (done) "بارك الله فيك ✓" else "سبحان الله ($count / $requiredCount)")
                }
            }
        },
        confirmButton = {
            Button(onClick = onUnlocked, enabled = done) {
                Text("فتح مؤقت")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إغلاق والعودة للصلاة") }
        }
    )
}
