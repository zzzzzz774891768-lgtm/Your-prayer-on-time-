package com.alrashidi.salatak.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.alrashidi.salatak.data.ExtendedCities
import com.alrashidi.salatak.model.*
import com.alrashidi.salatak.ui.components.WarmCard

@Composable
fun OnboardingScreen(
    settings: AppSettings,
    onUpdateSettings: ((AppSettings) -> AppSettings) -> Unit,
    onSelectCity: (CityPreset) -> Unit,
    onFinish: () -> Unit
) {
    var step by remember { mutableIntStateOf(0) }
    val totalSteps = 4

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            LinearProgressIndicator(
                progress = { (step + 1).toFloat() / totalSteps.toFloat() },
                modifier = Modifier.fillMaxWidth().height(6.dp)
            )
            Text(
                text = "خطوة ${step + 1} من $totalSteps",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth().padding(vertical = 12.dp)) {
            when (step) {
                0 -> Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        Icons.Rounded.Mosque,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(72.dp)
                    )
                    Spacer(Modifier.height(16.dp))
                    Text(
                        "أهلاً بك في «صلاتك بوقتها»",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        "نظّم يومك، وحافظ على صلواتك، وأذكارك، وتذكيرك بالصلاة على النبي ﷺ بتصميم ورقي هادئ مريح للعين — يعمل 100% أوفلاين بدون حسابات أو إعلانات.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }

                1 -> LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    item {
                        Text(
                            "اختر مدينتك لمواقيت دقيقة",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    ExtendedCities.all.take(18).forEach { city ->
                        item {
                            WarmCard(onClick = { onSelectCity(city) }) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("${city.nameAr} — ${city.countryAr}", style = MaterialTheme.typography.titleMedium)
                                    if (settings.cityId == city.id) {
                                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    }
                                }
                            }
                        }
                    }
                }

                2 -> Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(
                        "اضبط توقيت التنبيه والصلاة على النبي ﷺ",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    WarmCard {
                        Text("التنبيه قبل الأذان: ${settings.preAdhanMinutes} دقائق", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(5, 10, 15, 30).forEach { m ->
                                FilterChip(
                                    selected = settings.preAdhanMinutes == m,
                                    onClick = { onUpdateSettings { it.copy(preAdhanMinutes = m, enablePreAdhanAlert = true) } },
                                    label = { Text("$m د") }
                                )
                            }
                        }
                    }
                    WarmCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("تذكير بالصلاة على النبي ﷺ", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                            Switch(
                                checked = settings.enableSalawatReminder,
                                onCheckedChange = { v -> onUpdateSettings { it.copy(enableSalawatReminder = v) } }
                            )
                        }
                        if (settings.enableSalawatReminder) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(30, 60, 120).forEach { m ->
                                    FilterChip(
                                        selected = settings.salawatIntervalMinutes == m,
                                        onClick = { onUpdateSettings { it.copy(salawatIntervalMinutes = m) } },
                                        label = { Text(if (m < 60) "$m د" else "${m / 60} س") }
                                    )
                                }
                            }
                        }
                    }
                }

                3 -> Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(
                        "اختر المظهر وحجم الخط المناسب",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    AppThemeMode.entries.forEach { mode ->
                        WarmCard(onClick = { onUpdateSettings { it.copy(themeMode = mode) } }) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(
                                    selected = settings.themeMode == mode,
                                    onClick = { onUpdateSettings { it.copy(themeMode = mode) } }
                                )
                                Column {
                                    Text(mode.arabicName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text(mode.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FontScaleOption.entries.forEach { opt ->
                            FilterChip(
                                selected = settings.fontScale == opt,
                                onClick = { onUpdateSettings { it.copy(fontScale = opt) } },
                                label = { Text(opt.arabicName) }
                            )
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (step > 0) {
                OutlinedButton(
                    onClick = { step -= 1 },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp)
                ) { Text("السابق") }
            }
            Button(
                onClick = { if (step < totalSteps - 1) step += 1 else onFinish() },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(if (step < totalSteps - 1) "التالي" else "ابدأ الاستخدام")
            }
        }
    }
}
