package com.example.aichat.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class SettingsRepository(private val context: Context) {

    companion object {
        val SELECTED_MODEL = stringPreferencesKey("selected_model")
        val SELECTED_PERSONALITY = stringPreferencesKey("selected_personality")
        val APP_THEME = stringPreferencesKey("app_theme")
        val CODE_THEME = stringPreferencesKey("code_theme")
        val IS_LOGGED_IN = androidx.datastore.preferences.core.booleanPreferencesKey("is_logged_in")
        val USER_NAME = stringPreferencesKey("user_name")
        val USER_EMAIL = stringPreferencesKey("user_email")
    }

    val selectedModel: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[SELECTED_MODEL] ?: "llama-3.3-70b-versatile"
    }

    val selectedPersonality: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[SELECTED_PERSONALITY] ?: "Professional Assistant"
    }

    val selectedCodeTheme: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[CODE_THEME] ?: "Cyberpunk"
    }

    val isLoggedIn: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[IS_LOGGED_IN] ?: false
    }

    val userName: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[USER_NAME] ?: ""
    }

    val userEmail: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[USER_EMAIL] ?: ""
    }

    suspend fun saveModel(model: String) {
        context.dataStore.edit { preferences ->
            preferences[SELECTED_MODEL] = model
        }
    }

    suspend fun savePersonality(personality: String) {
        context.dataStore.edit { preferences ->
            preferences[SELECTED_PERSONALITY] = personality
        }
    }

    suspend fun saveCodeTheme(theme: String) {
        context.dataStore.edit { preferences ->
            preferences[CODE_THEME] = theme
        }
    }

    suspend fun saveLoginState(isLoggedIn: Boolean, name: String, email: String) {
        context.dataStore.edit { preferences ->
            preferences[IS_LOGGED_IN] = isLoggedIn
            preferences[USER_NAME] = name
            preferences[USER_EMAIL] = email
        }
    }

    suspend fun logout() {
        context.dataStore.edit { preferences ->
            preferences[IS_LOGGED_IN] = false
            preferences[USER_NAME] = ""
            preferences[USER_EMAIL] = ""
        }
    }
}
