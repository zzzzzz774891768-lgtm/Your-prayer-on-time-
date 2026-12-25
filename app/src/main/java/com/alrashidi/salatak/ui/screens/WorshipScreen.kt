package com.alrashidi.salatak.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alrashidi.salatak.SalatakUiState
import com.alrashidi.salatak.data.AzkarData
import com.alrashidi.salatak.ui.components.SectionHeader
import com.alrashidi.salatak.ui.components.WarmCard

@Composable
fun WorshipScreen(
    state: SalatakUiState,
    onUpdateAzkar: (String, Int) -> Unit,
    onIncrementTasbih: () -> Unit,
    onResetTasbih: () -> Unit,
    onSetTasbihTarget: (Int) -> Unit,
    onUpdateKhatma: (Int, Int) -> Unit,
    onShareKhatma: (String) -> Unit
) {
    var subTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("الأذكار", "السبحة", "الختمة")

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
            0 -> AzkarTab(state, onUpdateAzkar)
            1 -> TasbihTab(state, onIncrementTasbih, onResetTasbih, onSetTasbihTarget)
            2 -> KhatmaTab(state, onUpdateKhatma, onShareKhatma)
        }
    }
}

@Composable
private fun AzkarTab(
    state: SalatakUiState,
    onUpdateAzkar: (String, Int) -> Unit
) {
    var selectedCatId by remember { mutableStateOf(AzkarData.categories.first().id) }
    val category = AzkarData.categories.first { it.id == selectedCatId }
    val haptics = LocalHapticFeedback.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "الأذكار اليومية",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AzkarData.categories.take(2).forEach { cat ->
                        FilterChip(
                            selected = selectedCatId == cat.id,
                            onClick = { selectedCatId = cat.id },
                            label = { Text(cat.title) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AzkarData.categories.drop(2).forEach { cat ->
                        FilterChip(
                            selected = selectedCatId == cat.id,
                            onClick = { selectedCatId = cat.id },
                            label = { Text(cat.title) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        items(category.items) { item ->
            val current = state.azkarProgress[item.id] ?: 0
            val completed = current >= item.targetCount
            WarmCard(
                onClick = {
                    if (!completed) {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onUpdateAzkar(item.id, current + 1)
                    }
                }
            ) {
                Text(
                    text = item.text,
                    style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 28.sp),
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (item.virtue.isNotBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = item.virtue,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = item.source,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (current > 0) {
                            TextButton(onClick = { onUpdateAzkar(item.id, 0) }) {
                                Text("تصفير")
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (completed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Text(
                                text = if (completed) "تم ✓" else "$current / ${item.targetCount}",
                                color = if (completed) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSecondaryContainer,
                                style = MaterialTheme.typography.labelLarge,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun TasbihTab(
    state: SalatakUiState,
    onIncrement: () -> Unit,
    onReset: () -> Unit,
    onSetTarget: (Int) -> Unit
) {
    val haptics = LocalHapticFeedback.current
    var phraseIndex by remember { mutableIntStateOf(0) }
    val phrases = listOf(
        "سُبْحَانَ اللَّهِ",
        "الْحَمْدُ لِلَّهِ",
        "اللَّهُ أَكْبَرُ",
        "أَسْتَغْفِرُ اللَّهَ",
        "اللَّهُمَّ صَلِّ وَسَلِّمْ عَلَى نَبِيِّنَا مُحَمَّدٍ"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(33, 100, 1000, 0).forEach { target ->
                    FilterChip(
                        selected = state.tasbihTarget == target,
                        onClick = { onSetTarget(target) },
                        label = { Text(if (target == 0) "مفتوح" else "$target") }
                    )
                }
            }
            Text(
                text = phrases[phraseIndex],
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
                modifier = Modifier.clickable {
                    phraseIndex = (phraseIndex + 1) % phrases.size
                }
            )
            Text(
                text = "اضغط على الذكر لتبديله • الإجمالي الكلي: ${state.tasbihTotal}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Tactile Big Counter Circle
        Surface(
            modifier = Modifier
                .size(230.dp)
                .clip(CircleShape)
                .clickable {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onIncrement()
                },
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(6.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.75f)),
            shadowElevation = 4.dp
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "${state.tasbihSession}",
                    fontSize = 54.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                if (state.tasbihTarget > 0) {
                    Text(
                        text = "الهدف: ${state.tasbihTarget}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(
                onClick = onReset,
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("تصفير الجلسة")
            }
            Button(
                onClick = { phraseIndex = (phraseIndex + 1) % phrases.size },
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Rounded.SwapHoriz, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("تغيير الذكر")
            }
        }
    }
}

@Composable
private fun KhatmaTab(
    state: SalatakUiState,
    onUpdateKhatma: (Int, Int) -> Unit,
    onShareKhatma: (String) -> Unit
) {
    val page = state.khatmaPage
    val progress = (page / 604f).coerceIn(0f, 1f)
    val juz = (((page - 1) / 20) + 1).coerceIn(1, 30)
    val remainingPages = (604 - page).coerceAtLeast(0)
    val daysToFinish = if (state.khatmaDailyTarget > 0) {
        ((remainingPages + state.khatmaDailyTarget - 1) / state.khatmaDailyTarget)
    } else 0

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            WarmCard {
                SectionHeader(
                    title = "متابع الختمة اليومية",
                    subtitle = "الجزء $juz من 30 • صفحة $page من 604",
                    icon = Icons.Rounded.MenuBook
                )
                Spacer(Modifier.height(12.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(12.dp)
                        .clip(RoundedCornerShape(50))
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "أنجزت ${(progress * 100).toInt()}% • المتبقي $remainingPages صفحة (~$daysToFinish يوم حسب وردك)",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { onUpdateKhatma(page - 1, state.khatmaDailyTarget) },
                        modifier = Modifier.weight(1f)
                    ) { Text("-1 صفحة") }
                    Button(
                        onClick = { onUpdateKhatma(page + 1, state.khatmaDailyTarget) },
                        modifier = Modifier.weight(1f)
                    ) { Text("+1 صفحة") }
                    Button(
                        onClick = { onUpdateKhatma(page + 5, state.khatmaDailyTarget) },
                        modifier = Modifier.weight(1f)
                    ) { Text("+5 صفحات") }
                }
                Spacer(Modifier.height(12.dp))
                Text("الورد اليومي المستهدف: ${state.khatmaDailyTarget} صفحة", style = MaterialTheme.typography.labelLarge)
                Slider(
                    value = state.khatmaDailyTarget.toFloat(),
                    onValueChange = { onUpdateKhatma(page, it.toInt()) },
                    valueRange = 2f..60f,
                    steps = 28
                )
            }
        }

        item {
            WarmCard {
                SectionHeader(
                    title = "حلقة الختمة العائلية الهادئة",
                    subtitle = "شارك تقدمك مع أهلك أو أصدقائك دون ضوضاء",
                    icon = Icons.Rounded.Groups
                )
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = {
                        val msg = "تقدمي في الختمة عبر تطبيق صلاتك بوقتها:\n" +
                            "وصلت إلى الصفحة $page (الجزء $juz من 30) — نسبة الإنجاز ${(progress * 100).toInt()}%.\n" +
                            "اللهم تقبل منا ومنكم صالح الأعمال."
                        onShareKhatma(msg)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("مشاركة تقدم الختمة عبر واتساب")
                }
            }
        }
    }
}
