package com.novamind.assistant.domain.usecase

import com.novamind.assistant.data.model.Message
import com.novamind.assistant.domain.repository.ChatRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetHistoryUseCase @Inject constructor(
    private val repository: ChatRepository
) {
    operator fun invoke(conversationId: Long): Flow<List<Message>> {
        return repository.getMessages(conversationId)
    }
}
