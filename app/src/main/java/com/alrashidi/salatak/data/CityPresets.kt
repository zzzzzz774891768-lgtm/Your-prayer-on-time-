package com.alrashidi.salatak.data

import com.alrashidi.salatak.model.CityPreset

object CityPresets {
    val all: List<CityPreset> = listOf(
        // اليمن
        CityPreset("yemen_dahi", "الضحي - الحديدة", "اليمن", 15.2067, 43.0764, 3.0),
        CityPreset("yemen_hudaydah", "الحديدة", "اليمن", 14.7978, 42.9545, 3.0),
        CityPreset("yemen_sanaa", "صنعاء", "اليمن", 15.3694, 44.1910, 3.0),
        CityPreset("yemen_aden", "عدن", "اليمن", 12.7855, 45.0187, 3.0),
        CityPreset("yemen_taiz", "تعز", "اليمن", 13.5779, 44.0178, 3.0),
        CityPreset("yemen_ibb", "إب", "اليمن", 13.9667, 44.1833, 3.0),
        CityPreset("yemen_mukalla", "المكلا", "اليمن", 14.5425, 49.1242, 3.0),
        CityPreset("yemen_dhamar", "ذمار", "اليمن", 14.5427, 44.4051, 3.0),
        CityPreset("yemen_hajjah", "حجة", "اليمن", 15.6917, 43.6028, 3.0),
        CityPreset("yemen_sayun", "سيئون", "اليمن", 15.9442, 48.7883, 3.0),
        CityPreset("yemen_marib", "مأرب", "اليمن", 15.4622, 45.3256, 3.0),
        CityPreset("yemen_saada", "صعدة", "اليمن", 16.9402, 43.7639, 3.0),

        // السعودية والخليج
        CityPreset("ksa_makkah", "مكة المكرمة", "السعودية", 21.4225, 39.8262, 3.0),
        CityPreset("ksa_madinah", "المدينة المنورة", "السعودية", 24.4672, 39.6112, 3.0),
        CityPreset("ksa_riyadh", "الرياض", "السعودية", 24.7136, 46.6753, 3.0),
        CityPreset("ksa_jeddah", "جدة", "السعودية", 21.5433, 39.1728, 3.0),
        CityPreset("uae_dubai", "دبي", "الإمارات", 25.2048, 55.2708, 4.0),
        CityPreset("kuwait_city", "الكويت", "الكويت", 29.3759, 47.9774, 3.0),
        CityPreset("qatar_doha", "الدوحة", "قطر", 25.2854, 51.5310, 3.0),
        CityPreset("oman_muscat", "مسقط", "عُمان", 23.5880, 58.3829, 4.0),

        // دول عربية أخرى
        CityPreset("egypt_cairo", "القاهرة", "مصر", 30.0444, 31.2357, 2.0),
        CityPreset("jordan_amman", "عمّان", "الأردن", 31.9454, 35.9284, 3.0),
        CityPreset("palestine_jerusalem", "القدس", "فلسطين", 31.7683, 35.2137, 2.0),
        CityPreset("morocco_rabat", "الرباط", "المغرب", 34.0209, -6.8416, 1.0),
        CityPreset("sudan_khartoum", "الخرطوم", "السودان", 15.5007, 32.5599, 2.0)
    )
}
