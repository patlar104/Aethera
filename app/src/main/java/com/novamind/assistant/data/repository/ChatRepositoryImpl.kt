package com.novamind.assistant.data.repository

import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.Tool
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.novamind.assistant.data.analytics.AnalyticsHelper
import com.novamind.assistant.data.local.dao.ConversationDao
import com.novamind.assistant.data.local.dao.MessageDao
import com.novamind.assistant.data.model.Conversation
import com.novamind.assistant.data.model.Message
import com.novamind.assistant.data.model.MessageRole
import com.novamind.assistant.data.remote.RemoteConfigManager
import com.novamind.assistant.domain.repository.ChatRepository
import com.novamind.assistant.settings.SettingsManager
import com.novamind.assistant.ui.chat.GroundingResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ChatRepositoryImpl @Inject constructor(
    private val conversationDao: ConversationDao,
    private val messageDao: MessageDao,
    private val settingsManager: SettingsManager,
    private val remoteConfigManager: RemoteConfigManager,
    private val analyticsHelper: AnalyticsHelper
) : ChatRepository {

    private val _groundingResult = MutableStateFlow(GroundingResult())
    override fun getLastGroundingSources(): Flow<GroundingResult> = _groundingResult.asStateFlow()

    override fun getConversations(): Flow<List<Conversation>> = conversationDao.getAllConversations()

    override fun getMessages(conversationId: Long): Flow<List<Message>> =
        messageDao.getMessagesForConversation(conversationId)

    override suspend fun createConversation(title: String): Long {
        return conversationDao.insertConversation(Conversation(title = title))
    }

    override suspend fun deleteConversation(conversationId: Long) {
        val conversation = conversationDao.getConversationById(conversationId)
        if (conversation != null) {
            conversationDao.deleteConversation(conversation)
        }
    }

    override suspend fun sendMessage(conversationId: Long, userMessage: String): Flow<String> = flow {
        // 1. Fetch latest Remote Config values (no-op if cache is fresh)
        remoteConfigManager.fetchAndActivate()

        // 2. Load AI configuration from Remote Config (falls back to SettingsManager / defaults)
        val modelName = remoteConfigManager.modelName()
        val maxTokens = remoteConfigManager.maxTokens()
        val systemPrompt = remoteConfigManager.systemPrompt()
        val temperature = remoteConfigManager.temperature()

        // 3. Save user message to database
        messageDao.insertMessage(
            Message(
                conversationId = conversationId,
                role = MessageRole.USER,
                content = userMessage
            )
        )

        // 4. Log that the user sent a message
        analyticsHelper.logMessageSent(conversationId, modelName)

        // 5. Reset grounding result for this new request
        _groundingResult.value = GroundingResult()

        // 6. Build the AI model with Google Search grounding
        // Temperature 1.0 is required by Firebase docs for optimal grounding quality.
        // Remote Config allows changing this server-side without a new release.
        val generativeModel = Firebase.ai(backend = GenerativeBackend.googleAI())
            .generativeModel(
                modelName = modelName,
                generationConfig = generationConfig {
                    this.temperature = temperature
                    maxOutputTokens = maxTokens
                },
                systemInstruction = content {
                    text(systemPrompt)
                },
                tools = listOf(Tool.googleSearch())
            )

        // 7. Load conversation history from database to maintain context
        val history = messageDao.getMessagesForConversation(conversationId).first().map { msg ->
            content(role = if (msg.role == MessageRole.USER) "user" else "model") {
                text(msg.content)
            }
        }

        // 8. Stream response — groundingMetadata only appears in the FINAL chunk
        val fullResponse = StringBuilder()
        var aiMessageId: Long? = null
        var lastGroundingQueries: List<String> = emptyList()
        var lastGroundingChunks: List<String> = emptyList()
        var lastSearchEntryPointHtml: String? = null
        var promptTokens = 0
        var candidatesTokens = 0

        try {
            generativeModel.generateContentStream(history).collect { chunk ->
                val chunkText = chunk.text ?: ""
                fullResponse.append(chunkText)
                emit(fullResponse.toString())

                // Capture grounding metadata — only non-null in the final chunk
                chunk.candidates.firstOrNull()?.let { cand ->
                    cand.groundingMetadata?.let { meta ->
                        meta.webSearchQueries?.let { lastGroundingQueries = it }
                        meta.groundingChunks
                            ?.mapNotNull { gc ->
                                val title = gc.web?.title ?: return@mapNotNull null
                                val uri = gc.web?.uri ?: return@mapNotNull null
                                "$title|||$uri"
                            }
                            ?.let { lastGroundingChunks = it }
                        meta.searchEntryPoint?.renderedContent?.let {
                            lastSearchEntryPointHtml = it
                        }
                    }
                }

                // Incrementally save/update AI message in DB
                // Only write to DB for significant chunks to reduce I/O
                if (aiMessageId == null || fullResponse.length % 10 == 0 || chunkText.contains("\n")) {
                    if (aiMessageId == null) {
                        aiMessageId = messageDao.insertMessage(
                            Message(
                                conversationId = conversationId,
                                role = MessageRole.AI,
                                content = fullResponse.toString()
                            )
                        )
                    } else {
                        messageDao.updateMessageContent(aiMessageId!!, fullResponse.toString())
                    }
                }

                // Capture token counts if present in usage metadata
                chunk.usageMetadata?.let { usage ->
                    promptTokens = usage.promptTokenCount ?: 0
                    candidatesTokens = usage.candidatesTokenCount ?: 0
                }
            }

            // Final update to DB to ensure last chunk is saved
            aiMessageId?.let { id: Long ->
                messageDao.updateMessageContent(id, fullResponse.toString())
            }

            // 9. Publish grounding result after streaming completes
            _groundingResult.value = GroundingResult(
                queries = lastGroundingQueries,
                chunks = lastGroundingChunks,
                searchEntryPointHtml = lastSearchEntryPointHtml
            )

            // 10. Log successful response with model and token details
            analyticsHelper.logResponseReceived(
                conversationId = conversationId,
                modelName = modelName,
                charCount = fullResponse.length,
                groundingUsed = lastGroundingChunks.isNotEmpty(),
                promptTokens = promptTokens,
                candidatesTokens = candidatesTokens
            )
        } catch (e: Exception) {
            // Log the error before re-throwing so ChatViewModel can display the snackbar
            analyticsHelper.logError(conversationId, e.message ?: "Unknown error")
            throw e
        }
    }
}
