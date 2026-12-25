package com.alrashidi.salatak

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.alrashidi.salatak.data.ExtraDataStore
import com.alrashidi.salatak.model.CustomDhikr
import com.alrashidi.salatak.model.QadaTracker
import com.alrashidi.salatak.notifications.PrayerAlarmScheduler
import com.alrashidi.salatak.ui.screens.*
import com.alrashidi.salatak.ui.theme.ParchmentPatternBackground
import com.alrashidi.salatak.ui.theme.SalatakTheme
import com.alrashidi.salatak.widget.PrayerBarWidgetProvider
import com.alrashidi.salatak.widget.PrayerWidgetProvider
import kotlinx.coroutines.launch

private enum class SubScreen {
    NONE, MONTHLY_TIMETABLE, SUNAN_TOOLS, CUSTOM_AZKAR, WIDGET_PREVIEW, DEVELOPER_ABOUT
}

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    private val notifPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* Permissions handled gracefully */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        setContent {
            val state by viewModel.state.collectAsState()
            val context = LocalContext.current
            val scope = rememberCoroutineScope()
            val extraStore = remember { ExtraDataStore(context) }

            val onboarded by extraStore.onboardedFlow.collectAsState(initial = true)
            val customAzkar by extraStore.customAzkarFlow.collectAsState(initial = emptyList())
            val fridayChecked by extraStore.fridayCheckedFlow.collectAsState(initial = emptySet())
            val qada by extraStore.qadaFlow.collectAsState(initial = QadaTracker())

            var currentTab by remember { mutableIntStateOf(0) }
            var subScreen by remember { mutableStateOf(SubScreen.NONE) }
            val snackbarHostState = remember { SnackbarHostState() }

            LaunchedEffect(state.settings) {
                PrayerAlarmScheduler.scheduleAll(context, state.settings)
                PrayerWidgetProvider.updateAll(context)
                PrayerBarWidgetProvider.updateAll(context)
            }

            LaunchedEffect(state.statusMessage) {
                state.statusMessage?.let { msg ->
                    snackbarHostState.showSnackbar(msg)
                    viewModel.clearMessage()
                }
            }

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                SalatakTheme(
                    themeMode = state.settings.themeMode,
                    fontScale = state.settings.fontScale
                ) {
                    if (!onboarded) {
                        ParchmentPatternBackground(showPattern = state.settings.showGeometricPattern) {
                            OnboardingScreen(
                                settings = state.settings,
                                onUpdateSettings = viewModel::updateSettings,
                                onSelectCity = viewModel::selectCity,
                                onFinish = { scope.launch { extraStore.setOnboarded(true) } }
                            )
                        }
                    } else {
                        when (subScreen) {
                            SubScreen.MONTHLY_TIMETABLE -> ParchmentPatternBackground(state.settings.showGeometricPattern) {
                                MonthlyTimetableScreen(
                                    settings = state.settings,
                                    onBack = { subScreen = SubScreen.NONE },
                                    onShareCsv = { csv -> viewModel.shareText(context, csv, "تصدير إمساكية 30 يوماً") }
                                )
                            }
                            SubScreen.SUNAN_TOOLS -> ParchmentPatternBackground(state.settings.showGeometricPattern) {
                                SunanAndToolsScreen(
                                    state = state,
                                    fridayChecked = fridayChecked,
                                    qada = qada,
                                    onToggleFridayItem = { id -> scope.launch { extraStore.toggleFridayItem(id) } },
                                    onUpdateQada = { updated -> scope.launch { extraStore.saveQada(updated) } },
                                    onBack = { subScreen = SubScreen.NONE }
                                )
                            }
                            SubScreen.CUSTOM_AZKAR -> ParchmentPatternBackground(state.settings.showGeometricPattern) {
                                CustomAzkarManagerScreen(
                                    itemsList = customAzkar,
                                    onAdd = { title, note, target ->
                                        scope.launch {
                                            extraStore.saveCustomAzkar(customAzkar + CustomDhikr(title = title, note = note, targetCount = target))
                                        }
                                    },
                                    onDelete = { id ->
                                        scope.launch {
                                            extraStore.saveCustomAzkar(customAzkar.filterNot { it.id == id })
                                        }
                                    },
                                    onBack = { subScreen = SubScreen.NONE }
                                )
                            }
                            SubScreen.WIDGET_PREVIEW -> ParchmentPatternBackground(state.settings.showGeometricPattern) {
                                WidgetPreviewScreen(state = state, onBack = { subScreen = SubScreen.NONE })
                            }
                            SubScreen.DEVELOPER_ABOUT -> ParchmentPatternBackground(state.settings.showGeometricPattern) {
                                DeveloperAboutScreen(onBack = { subScreen = SubScreen.NONE })
                            }
                            SubScreen.NONE -> {
                                val navItems = listOf(
                                    NavItem("الرئيسية", Icons.Rounded.Mosque),
                                    NavItem("يومي", Icons.Rounded.CalendarMonth),
                                    NavItem("العبادة", Icons.Rounded.MenuBook),
                                    NavItem("التركيز", Icons.Rounded.SelfImprovement),
                                    NavItem("الأدوات", Icons.Rounded.Settings)
                                )

                                Scaffold(
                                    snackbarHost = { SnackbarHost(snackbarHostState) },
                                    bottomBar = {
                                        NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                                            navItems.forEachIndexed { idx, item ->
                                                NavigationBarItem(
                                                    selected = currentTab == idx,
                                                    onClick = { currentTab = idx },
                                                    icon = { Icon(item.icon, contentDescription = item.label) },
                                                    label = { Text(item.label, maxLines = 1) }
                                                )
                                            }
                                        }
                                    }
                                ) { innerPadding ->
                                    ParchmentPatternBackground(showPattern = state.settings.showGeometricPattern) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(innerPadding)
                                        ) {
                                            // Quick v2.0 Tool Chips Strip on Home Tab
                                            if (currentTab == 0) {
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(horizontal = 12.dp, vertical = 6.dp),
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    AssistChip(
                                                        onClick = { subScreen = SubScreen.MONTHLY_TIMETABLE },
                                                        label = { Text("جدول الشهر") },
                                                        leadingIcon = { Icon(Icons.Rounded.DateRange, null, Modifier.size(16.dp)) }
                                                    )
                                                    AssistChip(
                                                        onClick = { subScreen = SubScreen.SUNAN_TOOLS },
                                                        label = { Text("السنن والنوم") },
                                                        leadingIcon = { Icon(Icons.Rounded.NightsStay, null, Modifier.size(16.dp)) }
                                                    )
                                                    AssistChip(
                                                        onClick = { subScreen = SubScreen.CUSTOM_AZKAR },
                                                        label = { Text("أذكاري") },
                                                        leadingIcon = { Icon(Icons.Rounded.BookmarkAdd, null, Modifier.size(16.dp)) }
                                                    )
                                                }
                                            }

                                            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                                                when (currentTab) {
                                                    0 -> HomeScreen(
                                                        state = state,
                                                        onTogglePrayer = viewModel::togglePrayerCompleted,
                                                        onIncrementSalawat = { viewModel.incrementSalawat(1) },
                                                        onNavigateToTab = { currentTab = it }
                                                    )
                                                    1 -> ScheduleScreen(
                                                        state = state,
                                                        onAddTask = viewModel::addTask,
                                                        onToggleTask = viewModel::toggleTaskDone,
                                                        onDeleteTask = viewModel::deleteTask,
                                                        onFocusCompleted = viewModel::addFocusMinutes
                                                    )
                                                    2 -> WorshipScreen(
                                                        state = state,
                                                        onUpdateAzkar = viewModel::updateAzkarItem,
                                                        onIncrementTasbih = viewModel::incrementTasbih,
                                                        onResetTasbih = viewModel::resetTasbihSession,
                                                        onSetTasbihTarget = viewModel::setTasbihTarget,
                                                        onUpdateKhatma = viewModel::updateKhatma,
                                                        onShareKhatma = { txt -> viewModel.shareText(context, txt, "مشاركة الختمة") }
                                                    )
                                                    3 -> FocusScreen(
                                                        state = state,
                                                        onToggleAppRule = viewModel::toggleFocusApp,
                                                        onTogglePrayerLock = { enabled ->
                                                            viewModel.updateSettings { it.copy(enablePrayerTimeLock = enabled) }
                                                        },
                                                        onCompletePositiveBreak = { viewModel.incrementSalawat(state.settings.requiredDhikrToUnlock) }
                                                    )
                                                    4 -> Column(modifier = Modifier.fillMaxSize()) {
                                                        Row(
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .padding(horizontal = 12.dp, vertical = 6.dp),
                                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                        ) {
                                                            AssistChip(
                                                                onClick = { subScreen = SubScreen.WIDGET_PREVIEW },
                                                                label = { Text("الودجت") },
                                                                leadingIcon = { Icon(Icons.Rounded.Widgets, null, Modifier.size(16.dp)) }
                                                            )
                                                            AssistChip(
                                                                onClick = { subScreen = SubScreen.DEVELOPER_ABOUT },
                                                                label = { Text("عن المطور") },
                                                                leadingIcon = { Icon(Icons.Rounded.Person, null, Modifier.size(16.dp)) }
                                                            )
                                                            AssistChip(
                                                                onClick = { scope.launch { extraStore.setOnboarded(false) } },
                                                                label = { Text("المعالج") },
                                                                leadingIcon = { Icon(Icons.Rounded.Replay, null, Modifier.size(16.dp)) }
                                                            )
                                                        }
                                                        Box(modifier = Modifier.weight(1f)) {
                                                            ToolsSettingsScreen(
                                                                state = state,
                                                                onUpdateSettings = viewModel::updateSettings,
                                                                onSelectCity = viewModel::selectCity,
                                                                onTestPrayer = viewModel::sendTestPrayerNotification,
                                                                onTestSalawat = viewModel::sendTestSalawatNotification,
                                                                onExportBackup = viewModel::exportBackupAndShare,
                                                                onImportBackup = viewModel::importBackup,
                                                                onResetAllData = viewModel::resetAllData
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class NavItem(val label: String, val icon: ImageVector)
