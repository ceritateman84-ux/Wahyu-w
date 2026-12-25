package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.legalPrefsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "legal_assistant_prefs"
)

data class UserPrefs(
    val darkMode: Boolean = false,
    val firmName: String = "Legal Assistant",
    val defaultPraktisi: String = "advokat"
)

class UserPreferencesRepository(private val context: Context) {
    private object Keys {
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val FIRM_NAME = stringPreferencesKey("firm_name")
        val DEFAULT_PRAKTISI = stringPreferencesKey("default_praktisi")
    }

    val userPrefsFlow: Flow<UserPrefs> = context.legalPrefsDataStore.data.map { prefs ->
        UserPrefs(
            darkMode = prefs[Keys.DARK_MODE] ?: false,
            firmName = prefs[Keys.FIRM_NAME]?.takeIf { it.isNotBlank() } ?: "Legal Assistant",
            defaultPraktisi = prefs[Keys.DEFAULT_PRAKTISI] ?: "advokat"
        )
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.legalPrefsDataStore.edit { it[Keys.DARK_MODE] = enabled }
    }

    suspend fun setFirmName(name: String) {
        val cleaned = name.trim().ifEmpty { "Legal Assistant" }
        context.legalPrefsDataStore.edit { it[Keys.FIRM_NAME] = cleaned }
    }

    suspend fun setDefaultPraktisi(id: String) {
        context.legalPrefsDataStore.edit { it[Keys.DEFAULT_PRAKTISI] = id }
    }
}
