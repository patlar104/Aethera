package com.novamind.assistant.ui.chat

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.novamind.assistant.data.model.Message
import com.novamind.assistant.data.model.MessageRole
import com.novamind.assistant.domain.repository.ChatRepository
import com.novamind.assistant.domain.usecase.GetHistoryUseCase
import com.novamind.assistant.domain.usecase.SendMessageUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class GroundingResult(
    val queries: List<String> = emptyList(),
    val chunks: List<String> = emptyList(),   // "title|||url" pairs
    val searchEntryPointHtml: String? = null
)

data class ChatUiState(
    val messages: List<Message> = emptyList(),
    val isTyping: Boolean = false,
    val error: String? = null,
    val lastCompletedAiMessageId: Long? = null,
    val groundingResult: GroundingResult = GroundingResult()
)

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val sendMessageUseCase: SendMessageUseCase,
    private val getHistoryUseCase: GetHistoryUseCase,
    private val repository: ChatRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val conversationId: Long = checkNotNull(savedStateHandle["conversationId"])

    private val _uiState = MutableStateFlow(ChatUiState())
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    init {
        loadMessages()
        observeGroundingSources()
        val initialPrompt: String? = savedStateHandle["prompt"]
        if (initialPrompt != null) {
            sendMessage(initialPrompt)
        }
    }

    private fun observeGroundingSources() {
        viewModelScope.launch {
            repository.getLastGroundingSources().collect { result ->
                _uiState.update { it.copy(groundingResult = result) }
            }
        }
    }

    private fun loadMessages() {
        viewModelScope.launch {
            getHistoryUseCase(conversationId).collect { messages ->
                _uiState.update { it.copy(messages = messages) }
            }
        }
    }

    fun sendMessage(text: String) {
        if (text.isBlank()) return

        viewModelScope.launch {
            _uiState.update { it.copy(isTyping = true, error = null) }
            try {
                sendMessageUseCase(conversationId, text).collect { response ->
                    // The streaming response is already being saved to the database in ChatRepositoryImpl
                    // which triggers the loadMessages() collector.
                    // We only update typing state here.
                    _uiState.update { it.copy(isTyping = true) }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message ?: "Unknown error") }
            } finally {
                val completedId = _uiState.value.messages
                    .lastOrNull { it.role == MessageRole.AI }?.id
                _uiState.update { it.copy(isTyping = false, lastCompletedAiMessageId = completedId) }
            }
        }
    }
}
