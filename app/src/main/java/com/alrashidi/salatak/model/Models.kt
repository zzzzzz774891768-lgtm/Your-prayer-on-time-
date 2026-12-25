package com.alrashidi.salatak.model

import java.util.UUID

enum class PrayerType(
    val arabicName: String,
    val indexOrder: Int,
    val isObligatory: Boolean = true
) {
    FAJR("الفجر", 0, true),
    SUNRISE("الشروق", 1, false),
    DHUHR("الظهر", 2, true),
    ASR("العصر", 3, true),
    MAGHRIB("المغرب", 4, true),
    ISHA("العشاء", 5, true);

    companion object {
        val obligatoryList = listOf(FAJR, DHUHR, ASR, MAGHRIB, ISHA)
    }
}

enum class PrayerWindow(val arabicTitle: String, val subtitle: String) {
    AFTER_FAJR("بعد الفجر", "بركة البكور والبدء الهادئ"),
    AFTER_DHUHR("بعد الظهر", "ذروة العمل والإنجاز"),
    AFTER_ASR("بعد العصر", "الختام الهادئ والمراجعة"),
    AFTER_MAGHRIB("بعد المغرب", "الأهل والأذكار والراحة"),
    AFTER_ISHA("بعد العشاء", "التأمل والنوم المبكر")
}

enum class CalculationMethod(
    val arabicName: String,
    val fajrAngle: Double,
    val ishaAngle: Double,
    val ishaMinutesAfterMaghrib: Int? = null
) {
    UMM_AL_QURA("أم القرى (اليمن والسعودية)", 18.5, 0.0, 90),
    MWL("رابطة العالم الإسلامي", 18.0, 17.0, null),
    EGYPT("الهيئة المصرية العامة", 19.5, 17.5, null),
    KARACHI("جامعة كراتشي", 18.0, 18.0, null),
    ISNA("الجمعية الإسلامية بأمريكا الشمالية", 15.0, 15.0, null),
    GULF("منطقة الخليج", 19.5, 0.0, 90)
}

enum class AsrMadhhab(val arabicName: String, val shadowFactor: Int) {
    SHAFI("الشافعي والمالكي والحنبلي (الجمهور)", 1),
    HANAFI("الحنفي", 2)
}

enum class AppThemeMode(val arabicName: String, val description: String) {
    PARCHMENT("ورقي دافئ (شبه أصفر)", "مريح للعين مثل صفحات المصحف"),
    LIGHT("فاتح نقي", "أبيض هادئ مع لمسات زمردية"),
    DARK_WARM("ليل دافئ", "داكن مريح للقراءة ليلاً")
}

enum class FontScaleOption(val arabicName: String, val scale: Float) {
    SMALL("صغير", 0.90f),
    NORMAL("متوسط", 1.00f),
    LARGE("كبير", 1.15f),
    XLARGE("كبير جداً", 1.28f)
}

enum class AlertSoundMode(val arabicName: String) {
    SOUND("صوت وتنبيه",),
    VIBRATE("اهتزاز فقط"),
    SILENT("إشعار صامت")
}

data class CityPreset(
    val id: String,
    val nameAr: String,
    val countryAr: String,
    val latitude: Double,
    val longitude: Double,
    val timezoneHours: Double
)

data class PrayerTimeItem(
    val type: PrayerType,
    val hour: Int,
    val minute: Int,
    val isCompleted: Boolean = false
) {
    val totalMinutes: Int get() = hour * 60 + minute

    fun format12Hour(): String {
        val period = if (hour < 12) "ص" else "م"
        val h12 = when {
            hour == 0 -> 12
            hour > 12 -> hour - 12
            else -> hour
        }
        return "%d:%02d %s".format(h12, minute, period)
    }
}

data class DailyTask(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val note: String = "",
    val window: PrayerWindow = PrayerWindow.AFTER_FAJR,
    val durationMinutes: Int = 30,
    val isDone: Boolean = false,
    val dateKey: String = ""
)

data class DhikrCategory(
    val id: String,
    val title: String,
    val subtitle: String,
    val items: List<DhikrItem>
)

data class DhikrItem(
    val id: String,
    val text: String,
    val virtue: String = "",
    val targetCount: Int = 1,
    val source: String = ""
)

data class FocusAppRule(
    val packageName: String,
    val appName: String,
    val isBlocked: Boolean = true,
    val dailyLimitMinutes: Int = 30
)

data class DayCommitmentLog(
    val dateKey: String,
    val prayersCompleted: Int = 0,
    val azkarCompleted: Int = 0,
    val focusMinutes: Int = 0,
    val salawatCount: Int = 0,
    val quranPages: Int = 0
)

data class AppSettings(
    // Location & Calculation
    val cityId: String = "yemen_dahi",
    val cityName: String = "الضحي - الحديدة",
    val countryName: String = "اليمن",
    val latitude: Double = 15.2067,
    val longitude: Double = 43.0764,
    val timezoneHours: Double = 3.0,
    val calculationMethod: CalculationMethod = CalculationMethod.UMM_AL_QURA,
    val asrMadhhab: AsrMadhhab = AsrMadhhab.SHAFI,
    val hijriOffsetDays: Int = 0,

    // Manual minute offsets per prayer
    val fajrOffset: Int = 0,
    val sunriseOffset: Int = 0,
    val dhuhrOffset: Int = 0,
    val asrOffset: Int = 0,
    val maghribOffset: Int = 0,
    val ishaOffset: Int = 0,

    // Prayer Alerts & Timing
    val enableFajrAlert: Boolean = true,
    val enableDhuhrAlert: Boolean = true,
    val enableAsrAlert: Boolean = true,
    val enableMaghribAlert: Boolean = true,
    val enableIshaAlert: Boolean = true,
    val preAdhanMinutes: Int = 10,
    val enablePreAdhanAlert: Boolean = true,
    val enableIqamaAlert: Boolean = false,
    val iqamaDelayMinutes: Int = 15,
    val alertSoundMode: AlertSoundMode = AlertSoundMode.SOUND,
    val enableMorningAzkarAlert: Boolean = true,
    val enableEveningAzkarAlert: Boolean = true,

    // Salawat (الصلاة على النبي ﷺ) Reminder
    val enableSalawatReminder: Boolean = true,
    val salawatIntervalMinutes: Int = 60,
    val salawatQuietStartHour: Int = 23,
    val salawatQuietEndHour: Int = 6,
    val salawatFridayBoost: Boolean = true,
    val salawatPhrase: String = "اللَّهُمَّ صَلِّ وَسَلِّمْ عَلَى نَبِيِّنَا مُحَمَّدٍ",

    // Appearance & Typography
    val themeMode: AppThemeMode = AppThemeMode.PARCHMENT,
    val fontScale: FontScaleOption = FontScaleOption.NORMAL,
    val showGeometricPattern: Boolean = true,

    // Focus & Positive Replacement
    val enablePrayerTimeLock: Boolean = true,
    val prayerLockDurationMinutes: Int = 20,
    val requiredDhikrToUnlock: Int = 10,
    val tempUnlockMinutes: Int = 5
) {
    fun isPrayerEnabled(type: PrayerType): Boolean = when (type) {
        PrayerType.FAJR -> enableFajrAlert
        PrayerType.DHUHR -> enableDhuhrAlert
        PrayerType.ASR -> enableAsrAlert
        PrayerType.MAGHRIB -> enableMaghribAlert
        PrayerType.ISHA -> enableIshaAlert
        PrayerType.SUNRISE -> false
    }

    fun offsetFor(type: PrayerType): Int = when (type) {
        PrayerType.FAJR -> fajrOffset
        PrayerType.SUNRISE -> sunriseOffset
        PrayerType.DHUHR -> dhuhrOffset
        PrayerType.ASR -> asrOffset
        PrayerType.MAGHRIB -> maghribOffset
        PrayerType.ISHA -> ishaOffset
    }
}

data class BackupPayload(
    val version: Int = 1,
    val settings: AppSettings,
    val tasks: List<DailyTask>,
    val logs: List<DayCommitmentLog>,
    val tasbihTotal: Long,
    val tasbihSessionCount: Int,
    val khatmaCurrentPage: Int,
    val khatmaDailyTarget: Int,
    val salawatTotalCount: Long
)
