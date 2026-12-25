package com.alrashidi.salatak.data

import com.alrashidi.salatak.model.*
import java.util.Calendar

object WorshipCalculators {

    fun calculateBlessedTimes(items: List<PrayerTimeItem>): BlessedTimes {
        val fajr = items.firstOrNull { it.type == PrayerType.FAJR }?.totalMinutes ?: 300
        val sunrise = items.firstOrNull { it.type == PrayerType.SUNRISE }?.totalMinutes ?: 375
        val dhuhr = items.firstOrNull { it.type == PrayerType.DHUHR }?.totalMinutes ?: 720
        val maghrib = items.firstOrNull { it.type == PrayerType.MAGHRIB }?.totalMinutes ?: 1080

        val duhaStart = sunrise + 15
        val duhaEnd = dhuhr - 15
        val nightLength = ((fajr + 1440) - maghrib) % 1440
        val midnight = (maghrib + nightLength / 2) % 1440
        val lastThird = (maghrib + (nightLength * 2) / 3) % 1440

        return BlessedTimes(
            duhaStart = formatMinutes(duhaStart),
            duhaEnd = formatMinutes(duhaEnd),
            islamicMidnight = formatMinutes(midnight),
            lastThirdStart = formatMinutes(lastThird),
            prohibitedAfterSunrise = "${formatMinutes(sunrise)} - ${formatMinutes(duhaStart)}",
            prohibitedBeforeDhuhr = "${formatMinutes(dhuhr - 10)} - ${formatMinutes(dhuhr)}",
            prohibitedBeforeMaghrib = "${formatMinutes(maghrib - 15)} - ${formatMinutes(maghrib)}"
        )
    }

    fun calculateSleepSuggestionsForFajr(fajrMinutes: Int, bufferBeforeFajrMinutes: Int = 20): List<SleepSuggestion> {
        val wakeMin = (fajrMinutes - bufferBeforeFajrMinutes + 1440) % 1440
        val wakeStr = formatMinutes(wakeMin)
        return listOf(
            SleepSuggestion(
                bedTime = formatMinutes((wakeMin - 6 * 90 + 1440) % 1440),
                wakeTime = wakeStr,
                cycles = 6,
                totalHoursLabel = "9 ساعات",
                note = "راحة كاملة عميقة (ممتاز للإجازات)"
            ),
            SleepSuggestion(
                bedTime = formatMinutes((wakeMin - 5 * 90 + 1440) % 1440),
                wakeTime = wakeStr,
                cycles = 5,
                totalHoursLabel = "7.5 ساعات",
                note = "الخيار الذهبي المتوازن لأغلب الناس"
            ),
            SleepSuggestion(
                bedTime = formatMinutes((wakeMin - 4 * 90 + 1440) % 1440),
                wakeTime = wakeStr,
                cycles = 4,
                totalHoursLabel = "6 ساعات",
                note = "جيد لليالي العمل المكثف أو القيام"
            ),
            SleepSuggestion(
                bedTime = formatMinutes((wakeMin - 3 * 90 + 1440) % 1440),
                wakeTime = wakeStr,
                cycles = 3,
                totalHoursLabel = "4.5 ساعات",
                note = "للطوارئ فقط مع قيلولة قصيرة بعد الظهر"
            )
        )
    }

    fun generateMonthlyTimetable(settings: AppSettings, daysCount: Int = 30): List<MonthlyDayRow> {
        val today = Calendar.getInstance()
        val list = mutableListOf<MonthlyDayRow>()
        for (i in 0 until daysCount) {
            val cal = (today.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, i) }
            val y = cal.get(Calendar.YEAR)
            val m = cal.get(Calendar.MONTH) + 1
            val d = cal.get(Calendar.DAY_OF_MONTH)
            val items = PrayerTimeCalculator.calculateForDate(settings, y, m, d)
            val map = items.associateBy { it.type }
            list.add(
                MonthlyDayRow(
                    dayOfMonth = d,
                    gregorianLabel = "$d/$m",
                    hijriLabel = PrayerTimeCalculator.hijriDateString(settings.hijriOffsetDays, cal)
                        .substringBeforeLast(" "),
                    fajr = map[PrayerType.FAJR]?.format12Hour() ?: "-",
                    sunrise = map[PrayerType.SUNRISE]?.format12Hour() ?: "-",
                    dhuhr = map[PrayerType.DHUHR]?.format12Hour() ?: "-",
                    asr = map[PrayerType.ASR]?.format12Hour() ?: "-",
                    maghrib = map[PrayerType.MAGHRIB]?.format12Hour() ?: "-",
                    isha = map[PrayerType.ISHA]?.format12Hour() ?: "-",
                    isToday = i == 0
                )
            )
        }
        return list
    }

    fun exportTimetableCsv(settings: AppSettings, rows: List<MonthlyDayRow>): String {
        val sb = StringBuilder()
        sb.appendLine("التاريخ الميلادي,التاريخ الهجري,الفجر,الشروق,الظهر,العصر,المغرب,العشاء (${settings.cityName})")
        rows.forEach { r ->
            sb.appendLine("${r.gregorianLabel},${r.hijriLabel},${r.fajr},${r.sunrise},${r.dhuhr},${r.asr},${r.maghrib},${r.isha}")
        }
        return sb.toString()
    }

    fun formatMinutes(totalMinRaw: Int): String {
        var totalMin = totalMinRaw % 1440
        if (totalMin < 0) totalMin += 1440
        val h24 = totalMin / 60
        val min = totalMin % 60
        val period = if (h24 < 12) "ص" else "م"
        val h12 = when {
            h24 == 0 -> 12
            h24 > 12 -> h24 - 12
            else -> h24
        }
        return "%d:%02d %s".format(h12, min, period)
    }
}
