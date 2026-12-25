package com.alrashidi.salatak.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alrashidi.salatak.data.WorshipCalculators
import com.alrashidi.salatak.model.AppSettings

@Composable
fun MonthlyTimetableScreen(
    settings: AppSettings,
    onBack: () -> Unit,
    onShareCsv: (String) -> Unit
) {
    val rows = remember(settings) { WorshipCalculators.generateMonthlyTimetable(settings, 30) }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Rounded.ArrowForward, contentDescription = "رجوع")
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("إمساكية وجدول 30 يوماً", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                Text("${settings.cityName} • ${settings.calculationMethod.arabicName}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            IconButton(onClick = { onShareCsv(WorshipCalculators.exportTimetableCsv(settings, rows)) }) {
                Icon(Icons.Rounded.Share, contentDescription = "تصدير الجدول", tint = MaterialTheme.colorScheme.primary)
            }
        }

        // Table Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.primary)
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HeaderCell("اليوم", 1.1f)
            HeaderCell("الفجر", 1f)
            HeaderCell("الظهر", 1f)
            HeaderCell("العصر", 1f)
            HeaderCell("المغرب", 1f)
            HeaderCell("العشاء", 1f)
        }

        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(rows) { row ->
                val bg = if (row.isToday) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
                else Color.Transparent
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(bg)
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1.1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(row.gregorianLabel, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Text(row.hijriLabel, fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                    }
                    TimeCell(row.fajr, 1f)
                    TimeCell(row.dhuhr, 1f)
                    TimeCell(row.asr, 1f)
                    TimeCell(row.maghrib, 1f)
                    TimeCell(row.isha, 1f)
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
            }
            item {
                Spacer(Modifier.height(16.dp))
                Box(modifier = Modifier.padding(16.dp)) {
                    Button(
                        onClick = { onShareCsv(WorshipCalculators.exportTimetableCsv(settings, rows)) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("تصدير ومشاركة جدول الشهر (CSV)")
                    }
                }
            }
        }
    }
}

@Composable
private fun RowScope.HeaderCell(text: String, weight: Float) {
    Text(
        text = text,
        color = Color.White,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
        modifier = Modifier.weight(weight)
    )
}

@Composable
private fun RowScope.TimeCell(text: String, weight: Float) {
    Text(
        text = text.replace(" ص", "").replace(" م", ""),
        fontSize = 11.sp,
        textAlign = TextAlign.Center,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.weight(weight)
    )
}
