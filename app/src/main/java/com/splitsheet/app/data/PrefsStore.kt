package com.splitsheet.app.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.splitsheet.app.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "splitsheet_prefs")

class PrefsStore(private val context: Context) {
    private val keyTheme = stringPreferencesKey("theme_mode")
    private val keyLedgerId = stringPreferencesKey("active_ledger_id")
    private val keyHiddenCols = stringSetPreferencesKey("hidden_columns")
    private val keySeeded = booleanPreferencesKey("has_seeded")

    val themeMode: Flow<ThemeMode> = context.dataStore.data.map { prefs ->
        runCatching { ThemeMode.valueOf(prefs[keyTheme] ?: ThemeMode.SYSTEM.name) }
            .getOrDefault(ThemeMode.SYSTEM)
    }

    val activeLedgerId: Flow<String?> = context.dataStore.data.map { it[keyLedgerId] }
    val hiddenColumns: Flow<Set<String>> = context.dataStore.data.map {
        it[keyHiddenCols] ?: setOf("notes", "paymentMethod", "netImpact")
    }
    val hasSeeded: Flow<Boolean> = context.dataStore.data.map { it[keySeeded] ?: false }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[keyTheme] = mode.name }
    }

    suspend fun setActiveLedgerId(id: String) {
        context.dataStore.edit { it[keyLedgerId] = id }
    }

    suspend fun toggleColumn(columnKey: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[keyHiddenCols] ?: setOf("notes", "paymentMethod", "netImpact")
            prefs[keyHiddenCols] = if (columnKey in current) current - columnKey else current + columnKey
        }
    }

    suspend fun markSeeded() {
        context.dataStore.edit { it[keySeeded] = true }
    }
}
