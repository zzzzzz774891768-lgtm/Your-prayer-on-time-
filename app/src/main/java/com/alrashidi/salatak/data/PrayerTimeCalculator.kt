package com.alrashidi.salatak.data

import com.alrashidi.salatak.model.AppSettings
import com.alrashidi.salatak.model.PrayerTimeItem
import com.alrashidi.salatak.model.PrayerType
import java.util.Calendar
import kotlin.math.*

/**
 * Pure Kotlin offline astronomical prayer time & Qibla & Hijri calculator.
 * Accurate across Yemen, Arab world, and globally without any server or internet.
 */
object PrayerTimeCalculator {

    private const val MAKKAH_LAT = 21.4225
    private const val MAKKAH_LNG = 39.8262

    fun calculateForDate(
        settings: AppSettings,
        year: Int,
        month1to12: Int,
        day: Int,
        completedTypes: Set<PrayerType> = emptySet()
    ): List<PrayerTimeItem> {
        val jd = julianDate(year, month1to12, day) - settings.longitude / (15.0 * 24.0)
        val method = settings.calculationMethod
        val tz = settings.timezoneHours
        val lat = settings.latitude
        val lng = settings.longitude

        val dhuhr = midDay(jd, 0.5) + tz - lng / 15.0
        val sunrise = sunAngleTime(jd, 0.25, 0.833, lat, -1) + tz - lng / 15.0
        val sunset = sunAngleTime(jd, 0.75, 0.833, lat, 1) + tz - lng / 15.0
        val fajr = sunAngleTime(jd, 0.20, method.fajrAngle, lat, -1) + tz - lng / 15.0
        val asr = asrTime(jd, 0.55, settings.asrMadhhab.shadowFactor.toDouble(), lat) + tz - lng / 15.0

        val isha = if (method.ishaMinutesAfterMaghrib != null) {
            sunset + method.ishaMinutesAfterMaghrib / 60.0
        } else {
            sunAngleTime(jd, 0.82, method.ishaAngle, lat, 1) + tz - lng / 15.0
        }

        val items = listOf(
            buildItem(PrayerType.FAJR, fajr, settings.fajrOffset, completedTypes),
            buildItem(PrayerType.SUNRISE, sunrise, settings.sunriseOffset, completedTypes),
            buildItem(PrayerType.DHUHR, dhuhr, settings.dhuhrOffset, completedTypes),
            buildItem(PrayerType.ASR, asr, settings.asrOffset, completedTypes),
            buildItem(PrayerType.MAGHRIB, sunset, settings.maghribOffset, completedTypes),
            buildItem(PrayerType.ISHA, isha, settings.ishaOffset, completedTypes)
        )
        return items
    }

    fun calculateToday(
        settings: AppSettings,
        completedTypes: Set<PrayerType> = emptySet()
    ): List<PrayerTimeItem> {
        val cal = Calendar.getInstance()
        return calculateForDate(
            settings,
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH),
            completedTypes
        )
    }

    fun findNextPrayer(items: List<PrayerTimeItem>, now: Calendar = Calendar.getInstance()): Pair<PrayerTimeItem, Long> {
        val obligatory = items.filter { it.type.isObligatory }
        val currentSeconds = now.get(Calendar.HOUR_OF_DAY) * 3600L +
            now.get(Calendar.MINUTE) * 60L +
            now.get(Calendar.SECOND)

        for (item in obligatory) {
            val itemSeconds = item.totalMinutes * 60L
            if (itemSeconds > currentSeconds) {
                return item to (itemSeconds - currentSeconds)
            }
        }
        // Tomorrow's Fajr
        val fajr = obligatory.first()
        val remaining = (24 * 3600L - currentSeconds) + (fajr.totalMinutes * 60L)
        return fajr to remaining
    }

    fun qiblaBearingDegrees(lat: Double, lng: Double): Double {
        val phi1 = Math.toRadians(lat)
        val phi2 = Math.toRadians(MAKKAH_LAT)
        val dLambda = Math.toRadians(MAKKAH_LNG - lng)
        val y = sin(dLambda)
        val x = cos(phi1) * tan(phi2) - sin(phi1) * cos(dLambda)
        val deg = Math.toDegrees(atan2(y, x))
        return (deg + 360.0) % 360.0
    }

    fun distanceToMakkahKm(lat: Double, lng: Double): Int {
        val r = 6371.0
        val dLat = Math.toRadians(MAKKAH_LAT - lat)
        val dLon = Math.toRadians(MAKKAH_LNG - lng)
        val a = sin(dLat / 2).pow(2) +
            cos(Math.toRadians(lat)) * cos(Math.toRadians(MAKKAH_LAT)) * sin(dLon / 2).pow(2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return (r * c).roundToInt()
    }

    fun hijriDateString(offsetDays: Int = 0, cal: Calendar = Calendar.getInstance()): String {
        val adjusted = cal.clone() as Calendar
        adjusted.add(Calendar.DAY_OF_MONTH, offsetDays)
        val y = adjusted.get(Calendar.YEAR)
        val m = adjusted.get(Calendar.MONTH) + 1
        val d = adjusted.get(Calendar.DAY_OF_MONTH)

        // Tabular Islamic calendar conversion from Gregorian via Julian Day
        var jd = if ((y > 1582) || (y == 1582 && m > 10) || (y == 1582 && m == 10 && d > 14)) {
            ((1461 * (y + 4800 + (m - 14) / 12)) / 4 +
                (367 * (m - 2 - 12 * ((m - 14) / 12))) / 12 -
                (3 * ((y + 4900 + (m - 14) / 12) / 100)) / 4 + d - 32075)
        } else {
            367 * y - (7 * (y + 5001 + (m - 9) / 7)) / 4 + (275 * m) / 9 + d + 1729777
        }

        var l = jd - 1948440 + 10632
        val n = (l - 1) / 10631
        l = l - 10631 * n + 354
        val j = ((10985 - l) / 5316) * ((50 * l) / 17719) + (l / 5670) * ((43 * l) / 15238)
        l = l - ((30 - j) / 15) * ((17719 * j) / 50) - (j / 16) * ((15238 * j) / 43) + 29
        val hMonth = (24 * l) / 709
        val hDay = l - (709 * hMonth) / 24
        val hYear = 30 * n + j - 30

        val months = listOf(
            "", "محرم", "صفر", "ربيع الأول", "ربيع الآخر", "جمادى الأولى", "جمادى الآخرة",
            "رجب", "شعبان", "رمضان", "شوال", "ذو القعدة", "ذو الحجة"
        )
        val monthName = months.getOrElse(hMonth) { "—" }
        return "$hDay $monthName $hYear هـ"
    }

    fun gregorianDateArabic(cal: Calendar = Calendar.getInstance()): String {
        val days = arrayOf("", "الأحد", "الإثنين", "الثلاثاء", "الأربعاء", "الخميس", "الجمعة", "السبت")
        val months = arrayOf(
            "يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو",
            "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"
        )
        val dayName = days[cal.get(Calendar.DAY_OF_WEEK)]
        val dayNum = cal.get(Calendar.DAY_OF_MONTH)
        val monthName = months[cal.get(Calendar.MONTH)]
        val year = cal.get(Calendar.YEAR)
        return "$dayName، $dayNum $monthName $year"
    }

    fun todayKey(cal: Calendar = Calendar.getInstance()): String {
        return "%04d-%02d-%02d".format(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    private fun buildItem(
        type: PrayerType,
        rawHours: Double,
        offsetMinutes: Int,
        completedTypes: Set<PrayerType>
    ): PrayerTimeItem {
        val fixed = fixHour(rawHours)
        var totalMin = (fixed * 60.0).roundToInt() + offsetMinutes
        while (totalMin < 0) totalMin += 1440
        totalMin %= 1440
        return PrayerTimeItem(
            type = type,
            hour = totalMin / 60,
            minute = totalMin % 60,
            isCompleted = completedTypes.contains(type)
        )
    }

    private fun julianDate(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun sunPosition(jd: Double): Pair<Double, Double> {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sinDeg(g) + 0.020 * sinDeg(2 * g))
        val e = 23.439 - 0.00000036 * d
        val ra = atan2Deg(cosDeg(e) * sinDeg(l), cosDeg(l)) / 15.0
        val decl = asinDeg(sinDeg(e) * sinDeg(l))
        val eqT = q / 15.0 - fixHour(ra)
        return decl to eqT
    }

    private fun midDay(jd: Double, t: Double): Double {
        val (_, eqT) = sunPosition(jd + t)
        return fixHour(12.0 - eqT)
    }

    private fun sunAngleTime(jd: Double, t: Double, angle: Double, lat: Double, direction: Int): Double {
        val (decl, _) = sunPosition(jd + t)
        val noon = midDay(jd, t)
        val numerator = -sinDeg(angle) - sinDeg(decl) * sinDeg(lat)
        val denominator = cosDeg(decl) * cosDeg(lat)
        val ratio = (numerator / denominator).coerceIn(-1.0, 1.0)
        val term = acosDeg(ratio) / 15.0
        return noon + direction * term
    }

    private fun asrTime(jd: Double, t: Double, shadowFactor: Double, lat: Double): Double {
        val (decl, _) = sunPosition(jd + t)
        val angle = -acotDeg(shadowFactor + tanDeg(abs(lat - decl)))
        return sunAngleTime(jd, t, angle, lat, 1)
    }

    private fun sinDeg(d: Double) = sin(Math.toRadians(d))
    private fun cosDeg(d: Double) = cos(Math.toRadians(d))
    private fun tanDeg(d: Double) = tan(Math.toRadians(d))
    private fun asinDeg(x: Double) = Math.toDegrees(asin(x.coerceIn(-1.0, 1.0)))
    private fun acosDeg(x: Double) = Math.toDegrees(acos(x.coerceIn(-1.0, 1.0)))
    private fun atan2Deg(y: Double, x: Double) = Math.toDegrees(atan2(y, x))
    private fun acotDeg(x: Double) = Math.toDegrees(atan(1.0 / x))

    private fun fixAngle(a: Double): Double {
        var x = a % 360.0
        if (x < 0) x += 360.0
        return x
    }

    private fun fixHour(h: Double): Double {
        var x = h % 24.0
        if (x < 0) x += 24.0
        return x
    }
}
