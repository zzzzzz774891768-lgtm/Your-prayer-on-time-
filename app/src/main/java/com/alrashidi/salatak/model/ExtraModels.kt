package com.alrashidi.salatak.model

import java.util.UUID

data class CustomDhikr(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val note: String = "",
    val targetCount: Int = 33
)

data class RoutineTemplate(
    val id: String,
    val title: String,
    val subtitle: String,
    val tasks: List<DailyTask>
)

data class BlessedTimes(
    val duhaStart: String,
    val duhaEnd: String,
    val islamicMidnight: String,
    val lastThirdStart: String,
    val prohibitedAfterSunrise: String,
    val prohibitedBeforeDhuhr: String,
    val prohibitedBeforeMaghrib: String
)

data class SleepSuggestion(
    val bedTime: String,
    val wakeTime: String,
    val cycles: Int,
    val totalHoursLabel: String,
    val note: String
)

data class MonthlyDayRow(
    val dayOfMonth: Int,
    val gregorianLabel: String,
    val hijriLabel: String,
    val fajr: String,
    val sunrise: String,
    val dhuhr: String,
    val asr: String,
    val maghrib: String,
    val isha: String,
    val isToday: Boolean
)

data class QadaTracker(
    val missedFajr: Int = 0,
    val missedDhuhr: Int = 0,
    val missedAsr: Int = 0,
    val missedMaghrib: Int = 0,
    val missedIsha: Int = 0,
    val missedFastingDays: Int = 0
) {
    val totalMissedPrayers: Int
        get() = missedFajr + missedDhuhr + missedAsr + missedMaghrib + missedIsha
}

data class FridayChecklistItem(
    val id: String,
    val title: String,
    val note: String
)

data class FastingOption(
    val id: String,
    val title: String,
    val scheduleHint: String
)
