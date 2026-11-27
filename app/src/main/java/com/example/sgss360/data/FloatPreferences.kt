package com.example.sgss360.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "sgss360_prefs")

class FloatPreferences(private val context: Context) {
    private object Keys {
        val FILE_NAME = stringPreferencesKey("file_name")
        val UPDATED_DATE = stringPreferencesKey("updated_date")
        val IS_DARK_THEME = booleanPreferencesKey("is_dark_theme")
        val IS_INITIALIZED = booleanPreferencesKey("is_initialized")
    }

    val isDarkTheme: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.IS_DARK_THEME] ?: true
    }

    val appMeta: Flow<AppMeta> = context.dataStore.data.map { prefs ->
        AppMeta(
            fileName = prefs[Keys.FILE_NAME] ?: "Master List SGSS 360",
            updatedDate = prefs[Keys.UPDATED_DATE] ?: currentDateString()
        )
    }

    suspend fun isInitialized(): Boolean {
        return context.dataStore.data.first()[Keys.IS_INITIALIZED] ?: false
    }

    suspend fun markInitialized() {
        context.dataStore.edit { prefs ->
            prefs[Keys.IS_INITIALIZED] = true
            if (prefs[Keys.FILE_NAME] == null) {
                prefs[Keys.FILE_NAME] = "Master List SGSS 360"
            }
            if (prefs[Keys.UPDATED_DATE] == null) {
                prefs[Keys.UPDATED_DATE] = currentDateString()
            }
        }
    }

    suspend fun setDarkTheme(isDark: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.IS_DARK_THEME] = isDark
        }
    }

    suspend fun updateFileMeta(fileName: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.FILE_NAME] = fileName
            prefs[Keys.UPDATED_DATE] = currentDateString()
        }
    }

    private fun currentDateString(): String {
        return SimpleDateFormat("dd/MM/yyyy", Locale("ms", "MY")).format(Date())
    }
}
