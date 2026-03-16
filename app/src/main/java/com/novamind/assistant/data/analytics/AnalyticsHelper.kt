package com.novamind.assistant.data.analytics

import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.analytics.logEvent
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Logs AI interaction events to Firebase Analytics.
 * All events appear in Firebase Console → Analytics → Events and in DebugView.
 *
 * To enable DebugView on a connected device:
 *   adb shell setprop debug.firebase.analytics.app com.novamind.assistant
 */
@Singleton
class AnalyticsHelper @Inject constructor(
    private val analytics: FirebaseAnalytics
) {
    /** Logged when the user sends a message to the AI. */
    fun logMessageSent(conversationId: Long, modelName: String) {
        analytics.logEvent("ai_message_sent") {
            param("conversation_id", conversationId)
            param("model_name", modelName)
        }
    }

    /**
     * Logged when the AI completes a streaming response.
     * @param charCount Total characters in the response.
     * @param groundingUsed Whether Google Search grounding sources were returned.
     */
    fun logResponseReceived(
        conversationId: Long,
        modelName: String,
        charCount: Int,
        groundingUsed: Boolean,
        promptTokens: Int = 0,
        candidatesTokens: Int = 0
    ) {
        analytics.logEvent("ai_response_received") {
            param("conversation_id", conversationId)
            param("model_name", modelName)
            param("char_count", charCount.toLong())
            param("grounding_used", if (groundingUsed) 1L else 0L)
            param("prompt_tokens", promptTokens.toLong())
            param("candidates_tokens", candidatesTokens.toLong())
            param("total_tokens", (promptTokens + candidatesTokens).toLong())
        }
    }

    /** Logged when the Firebase AI call throws an exception. */
    fun logError(conversationId: Long, errorMessage: String) {
        analytics.logEvent("ai_error") {
            param("conversation_id", conversationId)
            param("error_message", errorMessage.take(100))   // Analytics param limit is 100 chars
        }
    }
}
