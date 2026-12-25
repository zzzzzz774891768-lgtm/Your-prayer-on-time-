package com.alrashidi.salatak

import android.app.Application
import android.content.Context
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.alrashidi.salatak.data.PrayerTimeCalculator
import com.alrashidi.salatak.data.SalatakRepository
import com.alrashidi.salatak.model.*
import com.alrashidi.salatak.notifications.NotificationChannels
import com.alrashidi.salatak.notifications.PrayerAlarmScheduler
import com.alrashidi.salatak.widget.PrayerWidgetProvider
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar

data class SalatakUiState(
    val settings: AppSettings = AppSettings(),
    val prayerTimes: List<PrayerTimeItem> = emptyList(),
    val nextPrayer: PrayerTimeItem? = null,
    val remainingSeconds: Long = 0L,
    val hijriDate: String = "",
    val gregorianDate: String = "",
    val tasks: List<DailyTask> = emptyList(),
    val logs: List<DayCommitmentLog> = emptyList(),
    val focusRules: List<FocusAppRule> = emptyList(),
    val tasbihTotal: Long = 0L,
    val tasbihSession: Int = 0,
    val tasbihTarget: Int = 33,
    val khatmaPage: Int = 1,
    val khatmaDailyTarget: Int = 20,
    val salawatTotal: Long = 0L,
    val azkarProgress: Map<String, Int> = emptyMap(),
    val statusMessage: String? = null
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = SalatakRepository(application)
    private val _state = MutableStateFlow(SalatakUiState())
    val state: StateFlow<SalatakUiState> = _state.asStateFlow()

    private var completedToday: Set<PrayerType> = emptySet()

    init {
        observeData()
        startCountdownTicker()
    }

    private fun observeData() {
        viewModelScope.launch {
            combine(
                repo.settingsFlow,
                repo.completedPrayersTodayFlow,
                repo.tasksFlow,
                repo.logsFlow,
                repo.focusRulesFlow
            ) { settings, completed, tasks, logs, rules ->
                completedToday = completed
                val times = PrayerTimeCalculator.calculateToday(settings, completed)
                val (next, rem) = PrayerTimeCalculator.findNextPrayer(times)
                _state.update {
                    it.copy(
                        settings = settings,
                        prayerTimes = times,
                        nextPrayer = next,
                        remainingSeconds = rem,
                        hijriDate = PrayerTimeCalculator.hijriDateString(settings.hijriOffsetDays),
                        gregorianDate = PrayerTimeCalculator.gregorianDateArabic(),
                        tasks = tasks,
                        logs = logs,
                        focusRules = rules
                    )
                }
            }.collect()
        }

        viewModelScope.launch {
            combine(
                repo.tasbihTotalFlow,
                repo.tasbihSessionFlow,
                repo.tasbihTargetFlow,
                repo.khatmaPageFlow,
                repo.khatmaTargetFlow
            ) { total, session, target, page, kTarget ->
                _state.update {
                    it.copy(
                        tasbihTotal = total,
                        tasbihSession = session,
                        tasbihTarget = target,
                        khatmaPage = page,
                        khatmaDailyTarget = kTarget
                    )
                }
            }.collect()
        }

        viewModelScope.launch {
            repo.salawatTotalFlow.collect { count ->
                _state.update { it.copy(salawatTotal = count) }
            }
        }

        viewModelScope.launch {
            repo.azkarProgressFlow.collect { progress ->
                _state.update { it.copy(azkarProgress = progress) }
            }
        }
    }

    private fun startCountdownTicker() {
        viewModelScope.launch {
            while (true) {
                delay(1000L)
                val cur = _state.value
                if (cur.prayerTimes.isNotEmpty()) {
                    val (next, rem) = PrayerTimeCalculator.findNextPrayer(cur.prayerTimes, Calendar.getInstance())
                    _state.update {
                        it.copy(
                            nextPrayer = next,
                            remainingSeconds = rem,
                            hijriDate = PrayerTimeCalculator.hijriDateString(cur.settings.hijriOffsetDays),
                            gregorianDate = PrayerTimeCalculator.gregorianDateArabic()
                        )
                    }
                }
            }
        }
    }

    fun updateSettings(transform: (AppSettings) -> AppSettings) {
        viewModelScope.launch {
            val updated = transform(_state.value.settings)
            repo.saveSettings(updated)
            PrayerAlarmScheduler.scheduleAll(getApplication(), updated)
            PrayerWidgetProvider.updateAll(getApplication())
        }
    }

    fun selectCity(city: CityPreset) {
        updateSettings {
            it.copy(
                cityId = city.id,
                cityName = city.nameAr,
                countryName = city.countryAr,
                latitude = city.latitude,
                longitude = city.longitude,
                timezoneHours = city.timezoneHours
            )
        }
        showToast("تم تحديث الموقع إلى ${city.nameAr}")
    }

    fun togglePrayerCompleted(type: PrayerType) {
        viewModelScope.launch {
            repo.togglePrayerCompleted(type)
        }
    }

    fun addTask(title: String, note: String, window: PrayerWindow, durationMinutes: Int) {
        if (title.isBlank()) return
        viewModelScope.launch {
            val newTask = DailyTask(
                title = title.trim(),
                note = note.trim(),
                window = window,
                durationMinutes = durationMinutes.coerceIn(5, 240),
                dateKey = PrayerTimeCalculator.todayKey()
            )
            repo.saveTasks(_state.value.tasks + newTask)
            showToast("تمت إضافة المهمة إلى ${window.arabicTitle}")
        }
    }

    fun toggleTaskDone(id: String) {
        viewModelScope.launch {
            val updated = _state.value.tasks.map {
                if (it.id == id) it.copy(isDone = !it.isDone) else it
            }
            repo.saveTasks(updated)
        }
    }

    fun deleteTask(id: String) {
        viewModelScope.launch {
            repo.saveTasks(_state.value.tasks.filterNot { it.id == id })
        }
    }

    fun incrementTasbih() {
        viewModelScope.launch { repo.incrementTasbih() }
    }

    fun resetTasbihSession() {
        viewModelScope.launch { repo.resetTasbihSession() }
    }

    fun setTasbihTarget(target: Int) {
        viewModelScope.launch { repo.setTasbihTarget(target) }
    }

    fun incrementSalawat(count: Int = 1) {
        viewModelScope.launch { repo.incrementSalawat(count) }
    }

    fun updateAzkarItem(id: String, count: Int) {
        viewModelScope.launch { repo.updateAzkarCount(id, count) }
    }

    fun updateKhatma(page: Int, dailyTarget: Int) {
        viewModelScope.launch { repo.updateKhatma(page, dailyTarget) }
    }

    fun addFocusMinutes(minutes: Int) {
        viewModelScope.launch {
            repo.addFocusMinutes(minutes)
            showToast("أحسنت! تم تسجيل $minutes دقيقة تركيز")
        }
    }

    fun toggleFocusApp(pkg: String) {
        viewModelScope.launch {
            val updated = _state.value.focusRules.map {
                if (it.packageName == pkg) it.copy(isBlocked = !it.isBlocked) else it
            }
            repo.saveFocusRules(updated)
        }
    }

    fun updateFocusLimit(pkg: String, minutes: Int) {
        viewModelScope.launch {
            val updated = _state.value.focusRules.map {
                if (it.packageName == pkg) it.copy(dailyLimitMinutes = minutes.coerceIn(5, 180)) else it
            }
            repo.saveFocusRules(updated)
        }
    }

    fun sendTestPrayerNotification() {
        val ctx = getApplication<Application>()
        PrayerAlarmScheduler.showSimpleNotification(
            ctx,
            9001,
            NotificationChannels.CHANNEL_PRAYER,
            "اختبار تنبيه الأذان — صلاتك بوقتها",
            "التنبيهات تعمل بنجاح ✓ (${_state.value.settings.cityName})",
            _state.value.settings.alertSoundMode.name
        )
        showToast("تم إرسال إشعار اختبار الأذان")
    }

    fun sendTestSalawatNotification() {
        val ctx = getApplication<Application>()
        PrayerAlarmScheduler.showSimpleNotification(
            ctx,
            9002,
            NotificationChannels.CHANNEL_SALAWAT,
            "صلِّ على النبي ﷺ",
            _state.value.settings.salawatPhrase,
            "VIBRATE"
        )
        showToast("تم إرسال تذكير تجريبي بالصلاة على النبي ﷺ")
    }

    fun shareText(context: Context, text: String, chooserTitle: String = "مشاركة") {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            putExtra(Intent.EXTRA_TEXT, text)
            type = "text/plain"
        }
        val chooser = Intent.createChooser(sendIntent, chooserTitle).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }

    fun exportBackupAndShare(context: Context) {
        viewModelScope.launch {
            val json = repo.exportBackupJson()
            shareText(context, json, "حفظ النسخة الاحتياطية (JSON)")
            showToast("تم تجهيز النسخة الاحتياطية للمشاركة")
        }
    }

    fun importBackup(json: String) {
        viewModelScope.launch {
            val ok = repo.importBackupJson(json)
            if (ok) {
                PrayerAlarmScheduler.scheduleAll(getApplication(), _state.value.settings)
                PrayerWidgetProvider.updateAll(getApplication())
                showToast("تمت استعادة النسخة الاحتياطية بنجاح ✓")
            } else {
                showToast("تعذّرت الاستعادة: تأكد من صحة نص النسخة الاحتياطية")
            }
        }
    }

    fun resetAllData() {
        viewModelScope.launch {
            repo.clearAllData()
            showToast("تمت إعادة ضبط بيانات التطبيق")
        }
    }

    fun showToast(msg: String) {
        _state.update { it.copy(statusMessage = msg) }
    }

    fun clearMessage() {
        _state.update { it.copy(statusMessage = null) }
    }
}
