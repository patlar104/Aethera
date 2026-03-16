package com.novamind.assistant.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.novamind.assistant.data.local.dao.ConversationDao
import com.novamind.assistant.data.local.dao.MessageDao
import com.novamind.assistant.data.model.Conversation
import com.novamind.assistant.data.model.Message

@Database(entities = [Conversation::class, Message::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun conversationDao(): ConversationDao
    abstract fun messageDao(): MessageDao
}
