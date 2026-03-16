package com.novamind.assistant.ui.navigation

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Chat : Screen("chat/{conversationId}?prompt={prompt}") {
        fun createRoute(conversationId: Long, prompt: String? = null) = 
            "chat/$conversationId" + (if (prompt != null) "?prompt=$prompt" else "")
    }
    object History : Screen("history")
    object Settings : Screen("settings")
}
