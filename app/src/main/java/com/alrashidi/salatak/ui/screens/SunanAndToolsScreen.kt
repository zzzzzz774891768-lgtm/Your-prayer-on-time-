package com.alrashidi.salatak.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.alrashidi.salatak.SalatakUiState
import com.alrashidi.salatak.data.SunanCatalog
import com.alrashidi.salatak.data.WorshipCalculators
import com.alrashidi.salatak.model.PrayerType
import com.alrashidi.salatak.model.QadaTracker
import com.alrashidi.salatak.ui.components.SectionHeader
import com.alrashidi.salatak.ui.components.WarmCard

@Composable
fun SunanAndToolsScreen(
    state: SalatakUiState,
    fridayChecked: Set<String>,
    qada: QadaTracker,
    onToggleFridayItem: (String) -> Unit,
    onUpdateQada: (QadaTracker) -> Unit,
    onBack: () -> Unit
) {
    val blessed = remember(state.prayerTimes) { WorshipCalculators.calculateBlessedTimes(state.prayerTimes) }
    val fajrMin = state.prayerTimes.firstOrNull { it.type == PrayerType.FAJR }?.totalMinutes ?: 300
    var bufferMin by remember { mutableIntStateOf(20) }
    val sleepOptions = remember(fajrMin, bufferMin) {
        WorshipCalculators.calculateSleepSuggestionsForFajr(fajrMin, bufferMin)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) { Icon(Icons.Rounded.ArrowForward, contentDescription = "رجوع") }
            Text("السنن وحاسبات البركة", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Blessed Times
            item {
                WarmCard {
                    SectionHeader("أوقات البركة اليوم", "الضحى ومنتصف الليل والثلث الأخير", Icons.Rounded.NightsStay)
                    Spacer(Modifier.height(8.dp))
                    InfoRow("وقت صلاة الضحى", "${blessed.duhaStart} — ${blessed.duhaEnd}")
                    InfoRow("منتصف الليل الشرعي", blessed.islamicMidnight)
                    InfoRow("بداية الثلث الأخير من الليل", blessed.lastThirdStart)
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    Text("أوقات النهي عن النافلة المطلقة:", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
                    InfoRow("بعد الشروق", blessed.prohibitedAfterSunrise)
                    InfoRow("قبل الظهر (الزوال)", blessed.prohibitedBeforeDhuhr)
                    InfoRow("قبل المغرب", blessed.prohibitedBeforeMaghrib)
                }
            }

            // 2. Sleep-to-Fajr Calculator
            item {
                WarmCard {
                    SectionHeader("حاسبة النوم حول الفجر", "توزيع دورات النوم (90 دقيقة) للاستيقاظ بنشاط", Icons.Rounded.Bedtime)
                    Spacer(Modifier.height(6.dp))
                    Text("الاستيقاظ قبل أذان الفجر بـ $bufferMin دقيقة:", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(10, 20, 30, 45).forEach { b ->
                            FilterChip(selected = bufferMin == b, onClick = { bufferMin = b }, label = { Text("$b د") })
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    sleepOptions.forEach { opt ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("نم الساعة: ${opt.bedTime}", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                                    Text("${opt.cycles} دورات (${opt.totalHoursLabel}) • ${opt.note}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }

            // 3. Friday Sunan Checklist
            item {
                WarmCard {
                    SectionHeader("قائمة سنن يوم الجمعة", "تم إنجاز ${fridayChecked.size} من ${SunanCatalog.fridayChecklist.size}", Icons.Rounded.Star)
                    Spacer(Modifier.height(6.dp))
                    SunanCatalog.fridayChecklist.forEach { item ->
                        val checked = fridayChecked.contains(item.id)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onToggleFridayItem(item.id) }
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(checked = checked, onCheckedChange = { onToggleFridayItem(item.id) })
                            Column {
                                Text(item.title, style = MaterialTheme.typography.titleMedium)
                                Text(item.note, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }

            // 4. Voluntary Fasting Guide
            item {
                WarmCard {
                    SectionHeader("أيام صيام التطوع", "للتذكير والتخطيط الشهري", Icons.Rounded.CalendarToday)
                    Spacer(Modifier.height(6.dp))
                    SunanCatalog.fastingOptions.forEach { opt ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(opt.title, style = MaterialTheme.typography.titleMedium)
                            Text(opt.scheduleHint, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
                        }
                    }
                }
            }

            // 5. Gentle Qada Tracker
            item {
                WarmCard {
                    SectionHeader(
                        "خطة القضاء اللطيفة",
                        "إجمالي الصلوات الفائتة: ${qada.totalMissedPrayers} • أيام الصيام: ${qada.missedFastingDays}",
                        Icons.Rounded.History
                    )
                    Spacer(Modifier.height(8.dp))
                    QadaCounterRow("الفجر", qada.missedFajr) { onUpdateQada(qada.copy(missedFajr = it)) }
                    QadaCounterRow("الظهر", qada.missedDhuhr) { onUpdateQada(qada.copy(missedDhuhr = it)) }
                    QadaCounterRow("العصر", qada.missedAsr) { onUpdateQada(qada.copy(missedAsr = it)) }
                    QadaCounterRow("المغرب", qada.missedMaghrib) { onUpdateQada(qada.copy(missedMaghrib = it)) }
                    QadaCounterRow("العشاء", qada.missedIsha) { onUpdateQada(qada.copy(missedIsha = it)) }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
                    QadaCounterRow("أيام الصيام", qada.missedFastingDays) { onUpdateQada(qada.copy(missedFastingDays = it)) }
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge)
        Text(value, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
    }
}

@Composable
private fun QadaCounterRow(label: String, count: Int, onChange: (Int) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
        OutlinedIconButton(onClick = { onChange((count - 1).coerceAtLeast(0)) }) {
            Icon(Icons.Rounded.Remove, contentDescription = "إنقاص")
        }
        Text("$count", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(horizontal = 12.dp))
        FilledIconButton(onClick = { onChange(count + 1) }) {
            Icon(Icons.Rounded.Add, contentDescription = "زيادة")
        }
    }
}
