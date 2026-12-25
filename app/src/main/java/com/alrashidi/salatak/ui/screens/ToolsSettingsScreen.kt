package com.alrashidi.salatak.ui.screens

import android.content.Context
import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.alrashidi.salatak.SalatakUiState
import com.alrashidi.salatak.data.AzkarData
import com.alrashidi.salatak.data.ExtendedCities
import com.alrashidi.salatak.data.PrayerTimeCalculator
import com.alrashidi.salatak.model.*
import com.alrashidi.salatak.ui.components.SectionHeader
import com.alrashidi.salatak.ui.components.WarmCard

@Composable
fun ToolsSettingsScreen(
    state: SalatakUiState,
    onUpdateSettings: ((AppSettings) -> AppSettings) -> Unit,
    onSelectCity: (CityPreset) -> Unit,
    onTestPrayer: () -> Unit,
    onTestSalawat: () -> Unit,
    onExportBackup: (Context) -> Unit,
    onImportBackup: (String) -> Unit,
    onResetAllData: () -> Unit
) {
    var subTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("الإعدادات", "بوصلة القبلة")

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(
            selectedTabIndex = subTab,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            tabs.forEachIndexed { idx, label ->
                Tab(
                    selected = subTab == idx,
                    onClick = { subTab = idx },
                    text = { Text(label, fontWeight = if (subTab == idx) FontWeight.Bold else FontWeight.Normal) }
                )
            }
        }

        when (subTab) {
            0 -> SettingsTab(
                state = state,
                onUpdateSettings = onUpdateSettings,
                onSelectCity = onSelectCity,
                onTestPrayer = onTestPrayer,
                onTestSalawat = onTestSalawat,
                onExportBackup = onExportBackup,
                onImportBackup = onImportBackup,
                onResetAllData = onResetAllData
            )
            1 -> QiblaTab(state)
        }
    }
}

@Composable
private fun QiblaTab(state: SalatakUiState) {
    val context = LocalContext.current
    var azimuth by remember { mutableFloatStateOf(0f) }
    var sensorAvailable by remember { mutableStateOf(true) }

    val qiblaBearing = remember(state.settings.latitude, state.settings.longitude) {
        PrayerTimeCalculator.qiblaBearingDegrees(state.settings.latitude, state.settings.longitude)
    }
    val distanceKm = remember(state.settings.latitude, state.settings.longitude) {
        PrayerTimeCalculator.distanceToMakkahKm(state.settings.latitude, state.settings.longitude)
    }

    DisposableEffect(Unit) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val accel = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val magnet = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)
        if (accel == null || magnet == null) {
            sensorAvailable = false
            return@DisposableEffect onDispose {}
        }

        val gravity = FloatArray(3)
        val geomagnetic = FloatArray(3)
        val rMat = FloatArray(9)
        val iMat = FloatArray(9)
        val orient = FloatArray(3)

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                if (event.sensor.type == Sensor.TYPE_ACCELEROMETER) {
                    System.arraycopy(event.values, 0, gravity, 0, 3)
                } else if (event.sensor.type == Sensor.TYPE_MAGNETIC_FIELD) {
                    System.arraycopy(event.values, 0, geomagnetic, 0, 3)
                }
                if (SensorManager.getRotationMatrix(rMat, iMat, gravity, geomagnetic)) {
                    SensorManager.getOrientation(rMat, orient)
                    val deg = ((Math.toDegrees(orient[0].toDouble()) + 360.0) % 360.0).toFloat()
                    azimuth = deg
                }
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }

        sensorManager.registerListener(listener, accel, SensorManager.SENSOR_DELAY_UI)
        sensorManager.registerListener(listener, magnet, SensorManager.SENSOR_DELAY_UI)
        onDispose { sensorManager.unregisterListener(listener) }
    }

    val needleAngle = (qiblaBearing.toFloat() - azimuth + 360f) % 360f
    val primaryColor = MaterialTheme.colorScheme.primary
    val goldColor = MaterialTheme.colorScheme.secondary
    val outlineColor = MaterialTheme.colorScheme.outline

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            "اتجاه القبلة",
            style = MaterialTheme.typography.headlineMedium,
            color = primaryColor
        )
        Text(
            "المدينة: ${state.settings.cityName} • المسافة إلى مكة: $distanceKm كم",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        WarmCard {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(270.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(230.dp)) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val radius = size.minDimension / 2f - 8f
                    drawCircle(color = outlineColor, radius = radius, center = center, style = Stroke(width = 4f))
                    drawCircle(color = goldColor.copy(alpha = 0.25f), radius = radius - 18f, center = center, style = Stroke(width = 2f))

                    rotate(degrees = needleAngle, pivot = center) {
                        val arrow = Path().apply {
                            moveTo(center.x, center.y - radius + 16f)
                            lineTo(center.x - 20f, center.y + 18f)
                            lineTo(center.x, center.y)
                            lineTo(center.x + 20f, center.y + 18f)
                            close()
                        }
                        drawPath(arrow, color = primaryColor)
                        drawCircle(color = goldColor, radius = 10f, center = Offset(center.x, center.y - radius + 16f))
                    }
                    drawCircle(color = goldColor, radius = 9f, center = center)
                }
            }
            Text(
                text = "زاوية القبلة من الشمال: ${qiblaBearing.toInt()}°",
                style = MaterialTheme.typography.titleMedium,
                color = primaryColor,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            if (!sensorAvailable) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "تنبيه: حساس البوصلة غير متوفر في هذا الجهاز، يمكنك الاعتماد على زاوية القبلة (${qiblaBearing.toInt()}°).",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center
                )
            } else {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "لأعلى دقة: ضع الهاتف أفقياً وحرّكه على شكل رقم 8 للمعايرة.",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun SettingsTab(
    state: SalatakUiState,
    onUpdateSettings: ((AppSettings) -> AppSettings) -> Unit,
    onSelectCity: (CityPreset) -> Unit,
    onTestPrayer: () -> Unit,
    onTestSalawat: () -> Unit,
    onExportBackup: (Context) -> Unit,
    onImportBackup: (String) -> Unit,
    onResetAllData: () -> Unit
) {
    val context = LocalContext.current
    val s = state.settings
    var showCityPicker by remember { mutableStateOf(false) }
    var showImportDialog by remember { mutableStateOf(false) }
    var showResetDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                "الإعدادات الشاملة",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }

        // 1. المواقيت والموقع
        item {
            WarmCard {
                SectionHeader(title = "1. المواقيت والموقع", icon = Icons.Rounded.LocationOn)
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = { showCityPicker = true },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("المدينة الحالية: ${s.cityName} (${s.countryName}) — تغيير")
                }
                Spacer(Modifier.height(8.dp))
                Text("طريقة الحساب:", style = MaterialTheme.typography.labelLarge)
                CalculationMethod.entries.chunked(2).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        row.forEach { method ->
                            FilterChip(
                                selected = s.calculationMethod == method,
                                onClick = { onUpdateSettings { it.copy(calculationMethod = method) } },
                                label = { Text(method.arabicName, maxLines = 1) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text("مذهب العصر:", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AsrMadhhab.entries.forEach { m ->
                        FilterChip(
                            selected = s.asrMadhhab == m,
                            onClick = { onUpdateSettings { it.copy(asrMadhhab = m) } },
                            label = { Text(if (m == AsrMadhhab.SHAFI) "الشافعي (الجمهور)" else "الحنفي") }
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text("تعديل التاريخ الهجري: ${s.hijriOffsetDays} يوم", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    (-2..2).forEach { d ->
                        FilterChip(
                            selected = s.hijriOffsetDays == d,
                            onClick = { onUpdateSettings { it.copy(hijriOffsetDays = d) } },
                            label = { Text(if (d > 0) "+$d" else "$d") }
                        )
                    }
                }
            }
        }

        // 2. الأذان وتوقيت التنبيه
        item {
            WarmCard {
                SectionHeader(title = "2. الأذان وتوقيت التنبيه", icon = Icons.Rounded.NotificationsActive)
                Spacer(Modifier.height(6.dp))
                ToggleRow("تنبيه الفجر", s.enableFajrAlert) { v -> onUpdateSettings { it.copy(enableFajrAlert = v) } }
                ToggleRow("تنبيه الظهر", s.enableDhuhrAlert) { v -> onUpdateSettings { it.copy(enableDhuhrAlert = v) } }
                ToggleRow("تنبيه العصر", s.enableAsrAlert) { v -> onUpdateSettings { it.copy(enableAsrAlert = v) } }
                ToggleRow("تنبيه المغرب", s.enableMaghribAlert) { v -> onUpdateSettings { it.copy(enableMaghribAlert = v) } }
                ToggleRow("تنبيه العشاء", s.enableIshaAlert) { v -> onUpdateSettings { it.copy(enableIshaAlert = v) } }
                HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
                ToggleRow("تذكير قبل الأذان", s.enablePreAdhanAlert) { v -> onUpdateSettings { it.copy(enablePreAdhanAlert = v) } }
                if (s.enablePreAdhanAlert) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(5, 10, 15, 30).forEach { m ->
                            FilterChip(
                                selected = s.preAdhanMinutes == m,
                                onClick = { onUpdateSettings { it.copy(preAdhanMinutes = m) } },
                                label = { Text("$m د") }
                            )
                        }
                    }
                }
                ToggleRow("تذكير الإقامة بعد الأذان", s.enableIqamaAlert) { v -> onUpdateSettings { it.copy(enableIqamaAlert = v) } }
                ToggleRow("تنبيه أذكار الصباح", s.enableMorningAzkarAlert) { v -> onUpdateSettings { it.copy(enableMorningAzkarAlert = v) } }
                ToggleRow("تنبيه أذكار المساء", s.enableEveningAzkarAlert) { v -> onUpdateSettings { it.copy(enableEveningAzkarAlert = v) } }
                Spacer(Modifier.height(4.dp))
                Text("نوع التنبيه:", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AlertSoundMode.entries.forEach { mode ->
                        FilterChip(
                            selected = s.alertSoundMode == mode,
                            onClick = { onUpdateSettings { it.copy(alertSoundMode = mode) } },
                            label = { Text(mode.arabicName) }
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(onClick = onTestPrayer, modifier = Modifier.fillMaxWidth()) {
                    Text("إرسال إشعار اختبار للأذان")
                }
            }
        }

        // 3. تذكير بالصلاة على النبي ﷺ
        item {
            WarmCard {
                SectionHeader(
                    title = "3. تذكير بالصلاة على النبي ﷺ",
                    subtitle = "تذكير هادئ دوري يملأ يومك بركة",
                    icon = Icons.Rounded.Favorite
                )
                Spacer(Modifier.height(6.dp))
                ToggleRow("تفعيل التذكير الدوري", s.enableSalawatReminder) { v ->
                    onUpdateSettings { it.copy(enableSalawatReminder = v) }
                }
                if (s.enableSalawatReminder) {
                    Text("التكرار كل:", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(15, 30, 60, 120).forEach { m ->
                            FilterChip(
                                selected = s.salawatIntervalMinutes == m,
                                onClick = { onUpdateSettings { it.copy(salawatIntervalMinutes = m) } },
                                label = { Text(if (m < 60) "$m د" else "${m / 60} س") }
                            )
                        }
                    }
                    ToggleRow("تكثيف التذكير يوم الجمعة تلقائياً", s.salawatFridayBoost) { v ->
                        onUpdateSettings { it.copy(salawatFridayBoost = v) }
                    }
                    Text("صيغة التذكير:", style = MaterialTheme.typography.labelLarge)
                    AzkarData.salawatPhrases.forEach { phrase ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = s.salawatPhrase == phrase,
                                onClick = { onUpdateSettings { it.copy(salawatPhrase = phrase) } }
                            )
                            Text(phrase, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    Text(
                        "ساعات الهدوء الليلي: من ${s.salawatQuietStartHour}:00 إلى ${s.salawatQuietEndHour}:00 صباحاً",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = onTestSalawat, modifier = Modifier.fillMaxWidth()) {
                        Text("تجربة إشعار الصلاة على النبي ﷺ")
                    }
                }
            }
        }

        // 4. المظهر والخط
        item {
            WarmCard {
                SectionHeader(title = "4. المظهر والخط", icon = Icons.Rounded.Palette)
                Spacer(Modifier.height(6.dp))
                AppThemeMode.entries.forEach { mode ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = s.themeMode == mode,
                            onClick = { onUpdateSettings { it.copy(themeMode = mode) } }
                        )
                        Column {
                            Text(mode.arabicName, style = MaterialTheme.typography.titleMedium)
                            Text(mode.description, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text("حجم الخط:", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FontScaleOption.entries.forEach { opt ->
                        FilterChip(
                            selected = s.fontScale == opt,
                            onClick = { onUpdateSettings { it.copy(fontScale = opt) } },
                            label = { Text(opt.arabicName) }
                        )
                    }
                }
                ToggleRow("إظهار الزخرفة الهادئة في الخلفية", s.showGeometricPattern) { v ->
                    onUpdateSettings { it.copy(showGeometricPattern = v) }
                }
            }
        }

        // 5. الصلاحيات والعمل بالخلفية
        item {
            WarmCard {
                SectionHeader(title = "5. الصلاحيات ودقة التنبيهات", icon = Icons.Rounded.Security)
                Spacer(Modifier.height(6.dp))
                OutlinedButton(
                    onClick = {
                        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                            data = Uri.fromParts("package", context.packageName, null)
                        }
                        context.startActivity(intent)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("فتح إعدادات التطبيق والصلاحيات")
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    Spacer(Modifier.height(6.dp))
                    OutlinedButton(
                        onClick = {
                            runCatching {
                                context.startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM))
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("السماح بالتنبيهات الدقيقة (Exact Alarms)")
                    }
                }
            }
        }

        // 6. النسخ الاحتياطي والبيانات
        item {
            WarmCard {
                SectionHeader(title = "6. النسخ الاحتياطي والبيانات", icon = Icons.Rounded.Save)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = { onExportBackup(context) },
                        modifier = Modifier.weight(1f)
                    ) { Text("نسخ احتياطي") }
                    OutlinedButton(
                        onClick = { showImportDialog = true },
                        modifier = Modifier.weight(1f)
                    ) { Text("استعادة") }
                }
                Spacer(Modifier.height(8.dp))
                TextButton(
                    onClick = { showResetDialog = true },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("إعادة ضبط جميع البيانات")
                }
            }
        }

        // 7. قسم المطور (Developer Credit)
        item {
            WarmCard {
                SectionHeader(title = "7. المطور وحول التطبيق", icon = Icons.Rounded.Person)
                Spacer(Modifier.height(6.dp))
                Text(
                    "صلاتك بوقتها — نظّم يومك وحسّن حياتك",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    "الإصدار 1.0.0 • يعمل 100% أوفلاين بدون حسابات وبدون إعلانات",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            "تطوير عبدالرحمن الراشدي",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "للتواصل والدعم: 774891768",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = {
                        val url = "https://wa.me/967774891768"
                        runCatching {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.Chat, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("التواصل مع المطور عبر واتساب")
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }

    if (showCityPicker) {
        AlertDialog(
            onDismissRequest = { showCityPicker = false },
            title = { Text("اختر مدينتك") },
            text = {
                LazyColumn(modifier = Modifier.height(340.dp)) {
                    ExtendedCities.all.forEach { city ->
                        item {
                            TextButton(
                                onClick = {
                                    onSelectCity(city)
                                    showCityPicker = false
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    "${city.nameAr} — ${city.countryAr}",
                                    modifier = Modifier.fillMaxWidth(),
                                    textAlign = TextAlign.Start
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showCityPicker = false }) { Text("إغلاق") }
            }
        )
    }

    if (showImportDialog) {
        var jsonInput by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showImportDialog = false },
            title = { Text("استعادة نسخة احتياطية") },
            text = {
                OutlinedTextField(
                    value = jsonInput,
                    onValueChange = { jsonInput = it },
                    label = { Text("الصق نص النسخة الاحتياطية (JSON)") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onImportBackup(jsonInput)
                        showImportDialog = false
                    },
                    enabled = jsonInput.isNotBlank()
                ) { Text("استعادة") }
            },
            dismissButton = {
                TextButton(onClick = { showImportDialog = false }) { Text("إلغاء") }
            }
        )
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("تأكيد إعادة الضبط") },
            text = { Text("هل تريد مسح جميع المهام والسجلات والإعدادات والعودة للوضع الافتراضي؟") },
            confirmButton = {
                Button(
                    onClick = {
                        onResetAllData()
                        showResetDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text("نعم، امسح") }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) { Text("إلغاء") }
            }
        )
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
