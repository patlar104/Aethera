package com.novamind.assistant.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.novamind.assistant.domain.repository.ChatRepository
import com.novamind.assistant.settings.SettingsManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: ChatRepository,
    private val settingsManager: SettingsManager
) : ViewModel() {

    private val _navigateToChat = MutableSharedFlow<Pair<Long, String?>>()
    val navigateToChat = _navigateToChat.asSharedFlow()

    val userName: StateFlow<String> = settingsManager.userName
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

    fun onQuickActionClick(action: String) {
        startNewConversation(action, action)
    }

    fun onSendClick(message: String) {
        if (message.isNotBlank()) {
            startNewConversation(message, message)
        }
    }

    private fun startNewConversation(title: String, prompt: String?) {
        viewModelScope.launch {
            val conversationId = repository.createConversation(title)
            _navigateToChat.emit(conversationId to prompt)
        }
    }
}
