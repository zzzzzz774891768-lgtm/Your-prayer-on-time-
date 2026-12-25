package com.alrashidi.salatak.data

import com.alrashidi.salatak.model.*

object SunanCatalog {

    val fridayChecklist: List<FridayChecklistItem> = listOf(
        FridayChecklistItem("fr_ghusl", "الاغتسال والتطهر", "من آداب يوم الجمعة المستحبة"),
        FridayChecklistItem("fr_perfume", "التطيب والسواك ولبس أحسن الثياب", "التهيؤ للصلاة بخشوع ووقار"),
        FridayChecklistItem("fr_kahf", "قراءة سورة الكهف", "نور ما بين الجمعتين"),
        FridayChecklistItem("fr_salawat", "الإكثار من الصلاة على النبي ﷺ", "طوال يوم الجمعة وليلتها"),
        FridayChecklistItem("fr_early", "التبكير إلى صلاة الجمعة", "المشي بسكينة وهدوء"),
        FridayChecklistItem("fr_dua", "تحري ساعة الإجابة", "آخر ساعة بعد العصر قبل الغروب")
    )

    val fastingOptions: List<FastingOption> = listOf(
        FastingOption("fs_mon", "صيام يوم الإثنين", "سنة أسبوعية مباركة"),
        FastingOption("fs_thu", "صيام يوم الخميس", "سنة أسبوعية مباركة"),
        FastingOption("fs_white", "الأيام البيض (13 و14 و15)", "من كل شهر هجري"),
        FastingOption("fs_shawwal", "ست أيام من شوال", "بعد عيد الفطر المبارك"),
        FastingOption("fs_arafah", "يوم عرفة (9 ذو الحجة)", "لغير الحاج"),
        FastingOption("fs_ashura", "يوم عاشوراء (مع يوم قبله)", "شهر محرم")
    )

    fun routineTemplates(todayKey: String): List<RoutineTemplate> = listOf(
        RoutineTemplate(
            id = "rt_work",
            title = "يوم عمل منظم",
            subtitle = "توازن بين الوظيفة والعبادة",
            tasks = listOf(
                DailyTask(title = "ورد الفجر والأذكار الصباحية", note = "بداية بركة اليوم", window = PrayerWindow.AFTER_FAJR, durationMinutes = 25, dateKey = todayKey),
                DailyTask(title = "أهم مهمة في العمل", note = "تركيز بدون إشعارات", window = PrayerWindow.AFTER_DHUHR, durationMinutes = 60, dateKey = todayKey),
                DailyTask(title = "إنهاء المراسلات والمراجعة", window = PrayerWindow.AFTER_ASR, durationMinutes = 35, dateKey = todayKey),
                DailyTask(title = "جلسة أهل وأذكار المساء", window = PrayerWindow.AFTER_MAGHRIB, durationMinutes = 30, dateKey = todayKey),
                DailyTask(title = "تحضير الغد والنوم المبكر", window = PrayerWindow.AFTER_ISHA, durationMinutes = 20, dateKey = todayKey)
            )
        ),
        RoutineTemplate(
            id = "rt_study",
            title = "يوم دراسة وحفظ",
            subtitle = "للطلاب ومراجعة القرآن",
            tasks = listOf(
                DailyTask(title = "حفظ ومراجعة في وقت البكور", note = "أصفى أوقات الذهن", window = PrayerWindow.AFTER_FAJR, durationMinutes = 40, dateKey = todayKey),
                DailyTask(title = "جلسة مذاكرة عميقة", note = "إغلاق المشتتات", window = PrayerWindow.AFTER_DHUHR, durationMinutes = 50, dateKey = todayKey),
                DailyTask(title = "حل تمارين ومراجعة سريعة", window = PrayerWindow.AFTER_ASR, durationMinutes = 40, dateKey = todayKey),
                DailyTask(title = "قراءة خفيفة وراحة", window = PrayerWindow.AFTER_MAGHRIB, durationMinutes = 25, dateKey = todayKey),
                DailyTask(title = "مراجعة سريعة قبل النوم", window = PrayerWindow.AFTER_ISHA, durationMinutes = 15, dateKey = todayKey)
            )
        ),
        RoutineTemplate(
            id = "rt_friday",
            title = "يوم جمعة مبارك",
            subtitle = "سكينة وكهف وصلاتك على النبي ﷺ",
            tasks = listOf(
                DailyTask(title = "أذكار الصباح والاستعداد المبكر", window = PrayerWindow.AFTER_FAJR, durationMinutes = 30, dateKey = todayKey),
                DailyTask(title = "الغسل والتبكير وسورة الكهف", window = PrayerWindow.AFTER_DHUHR, durationMinutes = 45, dateKey = todayKey),
                DailyTask(title = "ساعة الدعاء والإكثار من الصلاة على النبي ﷺ", window = PrayerWindow.AFTER_ASR, durationMinutes = 30, dateKey = todayKey),
                DailyTask(title = "صلة الرحم وجلسة العائلة", window = PrayerWindow.AFTER_MAGHRIB, durationMinutes = 45, dateKey = todayKey),
                DailyTask(title = "تخطيط الأسبوع الجديد", window = PrayerWindow.AFTER_ISHA, durationMinutes = 20, dateKey = todayKey)
            )
        ),
        RoutineTemplate(
            id = "rt_ramadan",
            title = "يوم عبادة وتزكية",
            subtitle = "مثالي لرمضان والإجازات",
            tasks = listOf(
                DailyTask(title = "الجلوس للذكر حتى الشروق", window = PrayerWindow.AFTER_FAJR, durationMinutes = 45, dateKey = todayKey),
                DailyTask(title = "ورد تلاوة وتدبّر", window = PrayerWindow.AFTER_DHUHR, durationMinutes = 40, dateKey = todayKey),
                DailyTask(title = "صدقة أو خدمة أهل ودعاء", window = PrayerWindow.AFTER_ASR, durationMinutes = 35, dateKey = todayKey),
                DailyTask(title = "أذكار المساء والسكينة", window = PrayerWindow.AFTER_MAGHRIB, durationMinutes = 30, dateKey = todayKey),
                DailyTask(title = "قيام الليل والوتر", window = PrayerWindow.AFTER_ISHA, durationMinutes = 30, dateKey = todayKey)
            )
        )
    )
}
