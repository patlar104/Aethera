package com.novamind.assistant.domain.usecase

import com.novamind.assistant.domain.repository.ChatRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class SendMessageUseCase @Inject constructor(
    private val repository: ChatRepository
) {
    suspend operator fun invoke(conversationId: Long, userMessage: String): Flow<String> {
        return repository.sendMessage(conversationId, userMessage)
    }
}
