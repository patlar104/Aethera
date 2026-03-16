package com.novamind.assistant.domain.usecase

import com.novamind.assistant.domain.repository.ChatRepository
import javax.inject.Inject

class DeleteSessionUseCase @Inject constructor(
    private val repository: ChatRepository
) {
    suspend operator fun invoke(conversationId: Long) {
        repository.deleteConversation(conversationId)
    }
}
