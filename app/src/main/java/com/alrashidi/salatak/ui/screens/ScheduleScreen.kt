package com.alrashidi.salatak.ui.screens

import androidx.compose.foundation.clickable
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.alrashidi.salatak.SalatakUiState
import com.alrashidi.salatak.model.PrayerWindow
import com.alrashidi.salatak.ui.components.SectionHeader
import com.alrashidi.salatak.ui.components.WarmCard
import com.alrashidi.salatak.ui.components.formatCountdown
import kotlinx.coroutines.delay

@Composable
fun ScheduleScreen(
    state: SalatakUiState,
    onAddTask: (String, String, PrayerWindow, Int) -> Unit,
    onToggleTask: (String) -> Unit,
    onDeleteTask: (String) -> Unit,
    onFocusCompleted: (Int) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var focusRunning by remember { mutableStateOf(false) }
    var focusMinutesSelected by remember { mutableIntStateOf(25) }
    var focusSecondsLeft by remember { mutableLongStateOf(25 * 60L) }

    LaunchedEffect(focusRunning) {
        while (focusRunning && focusSecondsLeft > 0L) {
            delay(1000L)
            focusSecondsLeft -= 1L
        }
        if (focusRunning && focusSecondsLeft == 0L) {
            focusRunning = false
            onFocusCompleted(focusMinutesSelected)
            focusSecondsLeft = focusMinutesSelected * 60L
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "نظّم يومك حول الصلاة",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        "كل مهمة مرتبطة بوقت صلاة لتنجز بهدوء وبركة",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                FilledIconButton(
                    onClick = { showAddDialog = true },
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "إضافة مهمة")
                }
            }
        }

        // Built-in Focus Session Timer
        item {
            WarmCard {
                SectionHeader(
                    title = "جلسة تركيز قبل الصلاة القادمة",
                    subtitle = if (focusRunning) "ركّز الآن دون تشتيت" else "اختر مدة الجلسة وابدأ",
                    icon = Icons.Rounded.Timer
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = formatCountdown(focusSecondsLeft),
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(15, 25, 45).forEach { m ->
                            FilterChip(
                                selected = focusMinutesSelected == m,
                                onClick = {
                                    if (!focusRunning) {
                                        focusMinutesSelected = m
                                        focusSecondsLeft = m * 60L
                                    }
                                },
                                label = { Text("$m د") }
                            )
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { focusRunning = !focusRunning },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(if (focusRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(if (focusRunning) "إيقاف مؤقت" else "ابدأ الجلسة")
                    }
                    OutlinedButton(
                        onClick = {
                            focusRunning = false
                            focusSecondsLeft = focusMinutesSelected * 60L
                        },
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("إعادة")
                    }
                }
            }
        }

        // Vertical timeline grouped by the 5 prayer windows
        items(PrayerWindow.entries) { window ->
            val windowTasks = state.tasks.filter { it.window == window }
            WarmCard {
                SectionHeader(
                    title = window.arabicTitle,
                    subtitle = window.subtitle,
                    icon = Icons.Rounded.WbTwilight
                )
                Spacer(Modifier.height(6.dp))
                if (windowTasks.isEmpty()) {
                    Text(
                        text = "لا توجد مهام مضافة في هذه الفترة بعد.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    windowTasks.forEachIndexed { idx, task ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onToggleTask(task.id) }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (task.isDone) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                contentDescription = null,
                                tint = if (task.isDone) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = task.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    textDecoration = if (task.isDone) TextDecoration.LineThrough else TextDecoration.None
                                )
                                Text(
                                    text = "${task.durationMinutes} دقيقة" + if (task.note.isNotBlank()) " • ${task.note}" else "",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { onDeleteTask(task.id) }) {
                                Icon(
                                    Icons.Rounded.DeleteOutline,
                                    contentDescription = "حذف",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        if (idx < windowTasks.lastIndex) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }

    if (showAddDialog) {
        AddTaskDialog(
            onDismiss = { showAddDialog = false },
            onSave = { title, note, window, mins ->
                onAddTask(title, note, window, mins)
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun AddTaskDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, PrayerWindow, Int) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var selectedWindow by remember { mutableStateOf(PrayerWindow.AFTER_FAJR) }
    var duration by remember { mutableIntStateOf(30) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("إضافة مهمة لجدولك") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("اسم المهمة") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("ملاحظة (اختياري)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("الفترة المرتبطة بالصلاة:", style = MaterialTheme.typography.labelLarge)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    PrayerWindow.entries.chunked(3).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            row.forEach { w ->
                                FilterChip(
                                    selected = selectedWindow == w,
                                    onClick = { selectedWindow = w },
                                    label = { Text(w.arabicTitle) }
                                )
                            }
                        }
                    }
                }
                Text("المدة التقديرية: $duration دقيقة", style = MaterialTheme.typography.labelLarge)
                Slider(
                    value = duration.toFloat(),
                    onValueChange = { duration = it.toInt() },
                    valueRange = 10f..120f,
                    steps = 10
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(title, note, selectedWindow, duration) },
                enabled = title.isNotBlank()
            ) {
                Text("إضافة")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء") }
        }
    )
}
