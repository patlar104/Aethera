package com.novamind.assistant.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.novamind.assistant.data.local.dao.ConversationDao
import com.novamind.assistant.data.model.Conversation
import com.novamind.assistant.domain.repository.ChatRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val repository: ChatRepository,
    private val conversationDao: ConversationDao // Using DAO directly for simple list for now, or repository.
) : ViewModel() {

    val conversations: StateFlow<List<Conversation>> = repository.getConversations()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun deleteConversation(conversation: Conversation) {
        viewModelScope.launch {
            repository.deleteConversation(conversation.id)
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            // This would need a specific method in repository to clear all.
            // For now, delete individually if needed or implement in repository.
            conversations.value.forEach { 
                repository.deleteConversation(it.id)
            }
        }
    }
}
