package com.alrashidi.salatak.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.alrashidi.salatak.model.*
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.salatakStore by preferencesDataStore(name = "salatak_biwaqtiha_prefs")

class SalatakRepository(private val context: Context) {

    private val gson = Gson()

    companion object {
        private val KEY_SETTINGS = stringPreferencesKey("settings_json")
        private val KEY_TASKS = stringPreferencesKey("tasks_json")
        private val KEY_LOGS = stringPreferencesKey("logs_json")
        private val KEY_FOCUS_RULES = stringPreferencesKey("focus_rules_json")
        private val KEY_COMPLETED_TODAY = stringSetPreferencesKey("completed_today_set")
        private val KEY_COMPLETED_DATE = stringPreferencesKey("completed_date_key")
        private val KEY_TASBIH_TOTAL = longPreferencesKey("tasbih_total")
        private val KEY_TASBIH_SESSION = intPreferencesKey("tasbih_session")
        private val KEY_TASBIH_TARGET = intPreferencesKey("tasbih_target")
        private val KEY_KHATMA_PAGE = intPreferencesKey("khatma_current_page")
        private val KEY_KHATMA_TARGET = intPreferencesKey("khatma_daily_target")
        private val KEY_SALAWAT_TOTAL = longPreferencesKey("salawat_total_count")
        private val KEY_AZKAR_PROGRESS = stringPreferencesKey("azkar_progress_json")
        private val KEY_AZKAR_DATE = stringPreferencesKey("azkar_date_key")
    }

    val settingsFlow: Flow<AppSettings> = context.salatakStore.data.map { prefs ->
        val raw = prefs[KEY_SETTINGS]
        if (raw.isNullOrBlank()) AppSettings()
        else runCatching { gson.fromJson(raw, AppSettings::class.java) }.getOrDefault(AppSettings())
    }

    val tasksFlow: Flow<List<DailyTask>> = context.salatakStore.data.map { prefs ->
        val raw = prefs[KEY_TASKS]
        if (raw.isNullOrBlank()) defaultSampleTasks()
        else {
            val type = object : TypeToken<List<DailyTask>>() {}.type
            runCatching { gson.fromJson<List<DailyTask>>(raw, type) }.getOrDefault(emptyList())
        }
    }

    val logsFlow: Flow<List<DayCommitmentLog>> = context.salatakStore.data.map { prefs ->
        val raw = prefs[KEY_LOGS]
        if (raw.isNullOrBlank()) emptyList()
        else {
            val type = object : TypeToken<List<DayCommitmentLog>>() {}.type
            runCatching { gson.fromJson<List<DayCommitmentLog>>(raw, type) }.getOrDefault(emptyList())
        }
    }

    val focusRulesFlow: Flow<List<FocusAppRule>> = context.salatakStore.data.map { prefs ->
        val raw = prefs[KEY_FOCUS_RULES]
        if (raw.isNullOrBlank()) defaultFocusApps()
        else {
            val type = object : TypeToken<List<FocusAppRule>>() {}.type
            runCatching { gson.fromJson<List<FocusAppRule>>(raw, type) }.getOrDefault(defaultFocusApps())
        }
    }

    val completedPrayersTodayFlow: Flow<Set<PrayerType>> = context.salatakStore.data.map { prefs ->
        val today = PrayerTimeCalculator.todayKey()
        if (prefs[KEY_COMPLETED_DATE] != today) emptySet()
        else prefs[KEY_COMPLETED_TODAY]
            ?.mapNotNull { name -> runCatching { PrayerType.valueOf(name) }.getOrNull() }
            ?.toSet() ?: emptySet()
    }

    val tasbihTotalFlow: Flow<Long> = context.salatakStore.data.map { it[KEY_TASBIH_TOTAL] ?: 0L }
    val tasbihSessionFlow: Flow<Int> = context.salatakStore.data.map { it[KEY_TASBIH_SESSION] ?: 0 }
    val tasbihTargetFlow: Flow<Int> = context.salatakStore.data.map { it[KEY_TASBIH_TARGET] ?: 33 }
    val khatmaPageFlow: Flow<Int> = context.salatakStore.data.map { it[KEY_KHATMA_PAGE] ?: 1 }
    val khatmaTargetFlow: Flow<Int> = context.salatakStore.data.map { it[KEY_KHATMA_TARGET] ?: 20 }
    val salawatTotalFlow: Flow<Long> = context.salatakStore.data.map { it[KEY_SALAWAT_TOTAL] ?: 0L }

    val azkarProgressFlow: Flow<Map<String, Int>> = context.salatakStore.data.map { prefs ->
        val today = PrayerTimeCalculator.todayKey()
        if (prefs[KEY_AZKAR_DATE] != today) emptyMap()
        else {
            val raw = prefs[KEY_AZKAR_PROGRESS]
            if (raw.isNullOrBlank()) emptyMap()
            else {
                val type = object : TypeToken<Map<String, Int>>() {}.type
                runCatching { gson.fromJson<Map<String, Int>>(raw, type) }.getOrDefault(emptyMap())
            }
        }
    }

    suspend fun saveSettings(settings: AppSettings) {
        context.salatakStore.edit { prefs ->
            prefs[KEY_SETTINGS] = gson.toJson(settings)
        }
    }

    suspend fun saveTasks(tasks: List<DailyTask>) {
        context.salatakStore.edit { prefs ->
            prefs[KEY_TASKS] = gson.toJson(tasks)
        }
    }

    suspend fun saveFocusRules(rules: List<FocusAppRule>) {
        context.salatakStore.edit { prefs ->
            prefs[KEY_FOCUS_RULES] = gson.toJson(rules)
        }
    }

    suspend fun togglePrayerCompleted(type: PrayerType) {
        val today = PrayerTimeCalculator.todayKey()
        context.salatakStore.edit { prefs ->
            val current = if (prefs[KEY_COMPLETED_DATE] == today) {
                prefs[KEY_COMPLETED_TODAY]?.toMutableSet() ?: mutableSetOf()
            } else {
                mutableSetOf()
            }
            if (current.contains(type.name)) current.remove(type.name) else current.add(type.name)
            prefs[KEY_COMPLETED_DATE] = today
            prefs[KEY_COMPLETED_TODAY] = current

            val logs = readLogsFromPrefs(prefs).toMutableList()
            val idx = logs.indexOfFirst { it.dateKey == today }
            val updatedCount = current.size
            if (idx >= 0) logs[idx] = logs[idx].copy(prayersCompleted = updatedCount)
            else logs.add(DayCommitmentLog(dateKey = today, prayersCompleted = updatedCount))
            prefs[KEY_LOGS] = gson.toJson(logs.takeLast(60))
        }
    }

    suspend fun incrementTasbih() {
        context.salatakStore.edit { prefs ->
            prefs[KEY_TASBIH_TOTAL] = (prefs[KEY_TASBIH_TOTAL] ?: 0L) + 1L
            prefs[KEY_TASBIH_SESSION] = (prefs[KEY_TASBIH_SESSION] ?: 0) + 1
        }
    }

    suspend fun resetTasbihSession() {
        context.salatakStore.edit { prefs ->
            prefs[KEY_TASBIH_SESSION] = 0
        }
    }

    suspend fun setTasbihTarget(target: Int) {
        context.salatakStore.edit { prefs ->
            prefs[KEY_TASBIH_TARGET] = target
        }
    }

    suspend fun incrementSalawat(count: Int = 1) {
        val today = PrayerTimeCalculator.todayKey()
        context.salatakStore.edit { prefs ->
            prefs[KEY_SALAWAT_TOTAL] = (prefs[KEY_SALAWAT_TOTAL] ?: 0L) + count
            val logs = readLogsFromPrefs(prefs).toMutableList()
            val idx = logs.indexOfFirst { it.dateKey == today }
            if (idx >= 0) logs[idx] = logs[idx].copy(salawatCount = logs[idx].salawatCount + count)
            else logs.add(DayCommitmentLog(dateKey = today, salawatCount = count))
            prefs[KEY_LOGS] = gson.toJson(logs.takeLast(60))
        }
    }

    suspend fun updateAzkarCount(id: String, newCount: Int) {
        val today = PrayerTimeCalculator.todayKey()
        context.salatakStore.edit { prefs ->
            val current = if (prefs[KEY_AZKAR_DATE] == today) {
                val raw = prefs[KEY_AZKAR_PROGRESS]
                if (raw.isNullOrBlank()) mutableMapOf()
                else {
                    val type = object : TypeToken<MutableMap<String, Int>>() {}.type
                    runCatching { gson.fromJson<MutableMap<String, Int>>(raw, type) }.getOrDefault(mutableMapOf())
                }
            } else {
                mutableMapOf()
            }
            current[id] = newCount
            prefs[KEY_AZKAR_DATE] = today
            prefs[KEY_AZKAR_PROGRESS] = gson.toJson(current)

            val logs = readLogsFromPrefs(prefs).toMutableList()
            val idx = logs.indexOfFirst { it.dateKey == today }
            val completedAzkar = current.values.count { it > 0 }
            if (idx >= 0) logs[idx] = logs[idx].copy(azkarCompleted = completedAzkar)
            else logs.add(DayCommitmentLog(dateKey = today, azkarCompleted = completedAzkar))
            prefs[KEY_LOGS] = gson.toJson(logs.takeLast(60))
        }
    }

    suspend fun updateKhatma(page: Int, dailyTarget: Int) {
        val clamped = page.coerceIn(1, 604)
        context.salatakStore.edit { prefs ->
            val prev = prefs[KEY_KHATMA_PAGE] ?: 1
            prefs[KEY_KHATMA_PAGE] = clamped
            prefs[KEY_KHATMA_TARGET] = dailyTarget.coerceIn(1, 100)
            if (clamped > prev) {
                val today = PrayerTimeCalculator.todayKey()
                val diff = clamped - prev
                val logs = readLogsFromPrefs(prefs).toMutableList()
                val idx = logs.indexOfFirst { it.dateKey == today }
                if (idx >= 0) logs[idx] = logs[idx].copy(quranPages = logs[idx].quranPages + diff)
                else logs.add(DayCommitmentLog(dateKey = today, quranPages = diff))
                prefs[KEY_LOGS] = gson.toJson(logs.takeLast(60))
            }
        }
    }

    suspend fun addFocusMinutes(minutes: Int) {
        val today = PrayerTimeCalculator.todayKey()
        context.salatakStore.edit { prefs ->
            val logs = readLogsFromPrefs(prefs).toMutableList()
            val idx = logs.indexOfFirst { it.dateKey == today }
            if (idx >= 0) logs[idx] = logs[idx].copy(focusMinutes = logs[idx].focusMinutes + minutes)
            else logs.add(DayCommitmentLog(dateKey = today, focusMinutes = minutes))
            prefs[KEY_LOGS] = gson.toJson(logs.takeLast(60))
        }
    }

    suspend fun exportBackupJson(): String {
        val prefs = context.salatakStore.data.first()
        val payload = BackupPayload(
            version = 1,
            settings = settingsFlow.first(),
            tasks = tasksFlow.first(),
            logs = readLogsFromPrefs(prefs),
            tasbihTotal = prefs[KEY_TASBIH_TOTAL] ?: 0L,
            tasbihSessionCount = prefs[KEY_TASBIH_SESSION] ?: 0,
            khatmaCurrentPage = prefs[KEY_KHATMA_PAGE] ?: 1,
            khatmaDailyTarget = prefs[KEY_KHATMA_TARGET] ?: 20,
            salawatTotalCount = prefs[KEY_SALAWAT_TOTAL] ?: 0L
        )
        return gson.toJson(payload)
    }

    suspend fun importBackupJson(json: String): Boolean {
        return runCatching {
            val payload = gson.fromJson(json, BackupPayload::class.java)
            context.salatakStore.edit { prefs ->
                prefs[KEY_SETTINGS] = gson.toJson(payload.settings)
                prefs[KEY_TASKS] = gson.toJson(payload.tasks)
                prefs[KEY_LOGS] = gson.toJson(payload.logs)
                prefs[KEY_TASBIH_TOTAL] = payload.tasbihTotal
                prefs[KEY_TASBIH_SESSION] = payload.tasbihSessionCount
                prefs[KEY_KHATMA_PAGE] = payload.khatmaCurrentPage.coerceIn(1, 604)
                prefs[KEY_KHATMA_TARGET] = payload.khatmaDailyTarget.coerceIn(1, 100)
                prefs[KEY_SALAWAT_TOTAL] = payload.salawatTotalCount
            }
            true
        }.getOrDefault(false)
    }

    suspend fun clearAllData() {
        context.salatakStore.edit { it.clear() }
    }

    private fun readLogsFromPrefs(prefs: androidx.datastore.preferences.core.Preferences): List<DayCommitmentLog> {
        val raw = prefs[KEY_LOGS] ?: return emptyList()
        val type = object : TypeToken<List<DayCommitmentLog>>() {}.type
        return runCatching { gson.fromJson<List<DayCommitmentLog>>(raw, type) }.getOrDefault(emptyList())
    }

    private fun defaultSampleTasks(): List<DailyTask> {
        val today = PrayerTimeCalculator.todayKey()
        return listOf(
            DailyTask(title = "قراءة الورد اليومي من المصحف", note = "صفحة أو صفحتان بخشوع", window = PrayerWindow.AFTER_FAJR, durationMinutes = 20, dateKey = today),
            DailyTask(title = "إنجاز المهمة الأهم في يومك", note = "عمل أو دراسة بدون مشتتات", window = PrayerWindow.AFTER_DHUHR, durationMinutes = 45, dateKey = today),
            DailyTask(title = "مراجعة هادئة أو مشي خفيف", note = "تنشيط الذهن والجسد", window = PrayerWindow.AFTER_ASR, durationMinutes = 30, dateKey = today),
            DailyTask(title = "أذكار المساء وجلسة عائلية", window = PrayerWindow.AFTER_MAGHRIB, durationMinutes = 20, dateKey = today),
            DailyTask(title = "تحضير مهام الغد والنوم المبكر", window = PrayerWindow.AFTER_ISHA, durationMinutes = 15, dateKey = today)
        )
    }

    private fun defaultFocusApps(): List<FocusAppRule> = listOf(
        FocusAppRule("com.zhiliaoapp.musically", "TikTok", true, 20),
        FocusAppRule("com.instagram.android", "Instagram", true, 25),
        FocusAppRule("com.facebook.katana", "Facebook", true, 30),
        FocusAppRule("com.google.android.youtube", "YouTube", true, 40),
        FocusAppRule("com.twitter.android", "X (Twitter)", false, 20),
        FocusAppRule("com.snapchat.android", "Snapchat", false, 15)
    )
}
