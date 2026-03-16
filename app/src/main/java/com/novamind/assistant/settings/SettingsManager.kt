package com.novamind.assistant.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

@Singleton
class SettingsManager @Inject constructor(@ApplicationContext private val context: Context) {

    private val apiKeyKey = stringPreferencesKey("api_key")
    private val modelNameKey = stringPreferencesKey("model_name")
    private val maxTokensKey = intPreferencesKey("max_tokens")
    private val userNameKey = stringPreferencesKey("user_name")

    val apiKey: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[apiKeyKey]
    }

    val modelName: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[modelNameKey] ?: "gemini-2.0-flash"
    }

    val maxTokens: Flow<Int> = context.dataStore.data.map { preferences ->
        preferences[maxTokensKey] ?: 2048
    }

    val userName: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[userNameKey] ?: ""
    }

    suspend fun saveApiKey(apiKey: String) {
        context.dataStore.edit { preferences ->
            preferences[apiKeyKey] = apiKey
        }
    }

    suspend fun saveModelName(modelName: String) {
        context.dataStore.edit { preferences ->
            preferences[modelNameKey] = modelName
        }
    }

    suspend fun saveMaxTokens(maxTokens: Int) {
        context.dataStore.edit { preferences ->
            preferences[maxTokensKey] = maxTokens
        }
    }

    suspend fun saveUserName(userName: String) {
        context.dataStore.edit { preferences ->
            preferences[userNameKey] = userName
        }
    }
}
