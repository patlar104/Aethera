package com.novamind.assistant.data.remote

import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.novamind.assistant.settings.SettingsManager
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Wraps Firebase Remote Config and exposes AI-related configuration values.
 *
 * Priority: Remote Config server value → SettingsManager (user pref) → hard-coded fallback.
 * This means you can push a new default model or system prompt from the Firebase Console
 * without shipping a new release, while still respecting user overrides saved in DataStore.
 */
@Singleton
class RemoteConfigManager @Inject constructor(
    private val remoteConfig: FirebaseRemoteConfig,
    private val settingsManager: SettingsManager
) {
    /**
     * Fetches and activates the latest Remote Config values.
     * Safe to call on every message send — it's a no-op if the cache is still fresh.
     */
    suspend fun fetchAndActivate() {
        try {
            remoteConfig.fetchAndActivate().await()
        } catch (_: Exception) {
            // Network unavailable or fetch throttled — in-app defaults remain active
        }
    }

    /** Returns the AI model name from Remote Config, falling back to the user's DataStore setting. */
    suspend fun modelName(): String {
        val rcValue = remoteConfig.getString("ai_model_name")
        return rcValue.ifBlank { settingsManager.modelName.first() }
    }

    /** Returns max output tokens from Remote Config, falling back to the user's DataStore setting. */
    suspend fun maxTokens(): Int {
        val rcValue = remoteConfig.getLong("ai_max_tokens").toInt()
        return if (rcValue > 0) rcValue else settingsManager.maxTokens.first()
    }

    /** Returns the system prompt from Remote Config, with a hard-coded fallback. */
    fun systemPrompt(): String =
        remoteConfig.getString("ai_system_prompt")
            .ifBlank { "You are Aethera, a helpful, concise, and friendly AI assistant." }

    /** Returns the temperature from Remote Config (1.0 recommended for grounding). */
    fun temperature(): Float {
        val rc = remoteConfig.getDouble("ai_temperature").toFloat()
        return if (rc > 0f) rc else 1.0f
    }
}
