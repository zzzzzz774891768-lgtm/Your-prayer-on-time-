package com.alrashidi.salatak.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.alrashidi.salatak.model.CustomDhikr
import com.alrashidi.salatak.model.QadaTracker
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.salatakExtraStore by preferencesDataStore(name = "salatak_extra_v2_prefs")

class ExtraDataStore(private val context: Context) {
    private val gson = Gson()

    companion object {
        private val KEY_ONBOARDED = booleanPreferencesKey("has_completed_onboarding")
        private val KEY_CUSTOM_AZKAR = stringPreferencesKey("custom_azkar_json")
        private val KEY_FRIDAY_SET = stringSetPreferencesKey("friday_checked_set")
        private val KEY_QADA = stringPreferencesKey("qada_tracker_json")
    }

    val onboardedFlow: Flow<Boolean> = context.salatakExtraStore.data.map { it[KEY_ONBOARDED] ?: false }

    val customAzkarFlow: Flow<List<CustomDhikr>> = context.salatakExtraStore.data.map { prefs ->
        val raw = prefs[KEY_CUSTOM_AZKAR]
        if (raw.isNullOrBlank()) emptyList()
        else {
            val type = object : TypeToken<List<CustomDhikr>>() {}.type
            runCatching { gson.fromJson<List<CustomDhikr>>(raw, type) }.getOrDefault(emptyList())
        }
    }

    val fridayCheckedFlow: Flow<Set<String>> = context.salatakExtraStore.data.map { it[KEY_FRIDAY_SET] ?: emptySet() }

    val qadaFlow: Flow<QadaTracker> = context.salatakExtraStore.data.map { prefs ->
        val raw = prefs[KEY_QADA]
        if (raw.isNullOrBlank()) QadaTracker()
        else runCatching { gson.fromJson(raw, QadaTracker::class.java) }.getOrDefault(QadaTracker())
    }

    suspend fun setOnboarded(done: Boolean) {
        context.salatakExtraStore.edit { it[KEY_ONBOARDED] = done }
    }

    suspend fun saveCustomAzkar(list: List<CustomDhikr>) {
        context.salatakExtraStore.edit { it[KEY_CUSTOM_AZKAR] = gson.toJson(list) }
    }

    suspend fun toggleFridayItem(id: String) {
        context.salatakExtraStore.edit { prefs ->
            val current = prefs[KEY_FRIDAY_SET]?.toMutableSet() ?: mutableSetOf()
            if (current.contains(id)) current.remove(id) else current.add(id)
            prefs[KEY_FRIDAY_SET] = current
        }
    }

    suspend fun saveQada(qada: QadaTracker) {
        context.salatakExtraStore.edit { it[KEY_QADA] = gson.toJson(qada) }
    }
}
