package com.novamind.assistant.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.novamind.assistant.data.remote.RemoteConfigManager
import com.novamind.assistant.settings.SettingsManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsManager: SettingsManager,
    private val remoteConfigManager: RemoteConfigManager
) : ViewModel() {

    val apiKey: StateFlow<String?> = settingsManager.apiKey
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val modelName: StateFlow<String> = settingsManager.modelName
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "gemini-2.0-flash")

    val maxTokens: StateFlow<Int> = settingsManager.maxTokens
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 2048)

    val userName: StateFlow<String> = settingsManager.userName
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

    private val _availableModels = MutableStateFlow<List<String>>(emptyList())
    val availableModels: StateFlow<List<String>> = _availableModels.asStateFlow()

    init {
        _availableModels.value = remoteConfigManager.availableModels()
    }

    fun saveApiKey(key: String) {
        viewModelScope.launch {
            settingsManager.saveApiKey(key)
        }
    }

    fun saveModelName(name: String) {
        viewModelScope.launch {
            settingsManager.saveModelName(name)
        }
    }

    fun saveMaxTokens(tokens: Int) {
        viewModelScope.launch {
            settingsManager.saveMaxTokens(tokens)
        }
    }

    fun saveUserName(name: String) {
        viewModelScope.launch {
            settingsManager.saveUserName(name)
        }
    }
}
