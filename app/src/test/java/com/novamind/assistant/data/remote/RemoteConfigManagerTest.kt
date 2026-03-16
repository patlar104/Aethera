package com.novamind.assistant.data.remote

import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.novamind.assistant.settings.SettingsManager
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.mockito.Mock
import org.mockito.Mockito.`when`
import org.mockito.MockitoAnnotations
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

class RemoteConfigManagerTest {

    private val remoteConfig: FirebaseRemoteConfig = mock()
    private val settingsManager: SettingsManager = mock()
    private lateinit var remoteConfigManager: RemoteConfigManager

    @Before
    fun setUp() {
        remoteConfigManager = RemoteConfigManager(remoteConfig, settingsManager)
    }

    @Test
    fun `modelName returns user preference when set`() = runTest {
        // Given
        whenever(settingsManager.modelName).thenReturn(flowOf("gemini-1.5-pro"))

        // When
        val result = remoteConfigManager.modelName()

        // Then
        assertEquals("gemini-1.5-pro", result)
    }

    @Test
    fun `modelName returns Remote Config value when user preference is default`() = runTest {
        // Given
        whenever(settingsManager.modelName).thenReturn(flowOf("gemini-2.0-flash"))
        whenever(remoteConfig.getString("ai_model_name")).thenReturn("gemini-2.5-flash-preview")

        // When
        val result = remoteConfigManager.modelName()

        // Then
        assertEquals("gemini-2.5-flash-preview", result)
    }

    @Test
    fun `availableModels parses comma-separated string`() {
        // Given
        whenever(remoteConfig.getString("ai_available_models")).thenReturn("model1, model2, model3")

        // When
        val result = remoteConfigManager.availableModels()

        // Then
        assertEquals(listOf("model1", "model2", "model3"), result)
    }
}
