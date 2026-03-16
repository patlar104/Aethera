package com.novamind.assistant.domain.repository

import com.novamind.assistant.data.model.Conversation
import com.novamind.assistant.data.model.Message
import com.novamind.assistant.ui.chat.GroundingResult
import kotlinx.coroutines.flow.Flow

interface ChatRepository {
    fun getConversations(): Flow<List<Conversation>>
    fun getMessages(conversationId: Long): Flow<List<Message>>
    suspend fun sendMessage(conversationId: Long, userMessage: String): Flow<String>
    suspend fun createConversation(title: String): Long
    suspend fun deleteConversation(conversationId: Long)
    fun getLastGroundingSources(): Flow<GroundingResult>
}
