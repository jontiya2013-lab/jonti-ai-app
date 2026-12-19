package com.example.data.local

import kotlinx.coroutines.flow.Flow

class ChatHistoryRepository(
    private val chatDao: ChatDao
) {
    val sessions: Flow<List<ChatSessionEntity>> = chatDao.observeSessions()

    fun observeMessages(sessionId: Long): Flow<List<ChatMessageEntity>> =
        chatDao.observeMessages(sessionId)

    suspend fun getMostRecentSession(): ChatSessionEntity? =
        chatDao.getMostRecentSession()

    suspend fun createSession(title: String = "New Edit Chat"): Long {
        val entity = ChatSessionEntity(
            title = title,
            previewText = "Ready for your next photo edit",
            updatedAt = System.currentTimeMillis()
        )
        return chatDao.insertSession(entity)
    }

    suspend fun addMessage(
        sessionId: Long,
        isUser: Boolean,
        text: String,
        imagePath: String? = null,
        toolId: String? = null,
        isPlaceholderResponse: Boolean = false,
        planSummary: String? = null,
        sessionTitleOverride: String? = null
    ): Long {
        val now = System.currentTimeMillis()
        val id = chatDao.insertMessage(
            ChatMessageEntity(
                sessionId = sessionId,
                isUser = isUser,
                text = text,
                imagePath = imagePath,
                toolId = toolId,
                isPlaceholderResponse = isPlaceholderResponse,
                planSummary = planSummary,
                timestamp = now
            )
        )
        val preview = when {
            text.isNotBlank() -> text.take(80)
            imagePath != null -> "Uploaded a photo"
            else -> "Edit update"
        }
        val title = sessionTitleOverride ?: if (isUser && text.isNotBlank()) {
            text.trim().take(28)
        } else {
            "Photo Edit Chat"
        }
        chatDao.updateSessionSummary(
            sessionId = sessionId,
            title = title,
            previewText = preview,
            thumbnailPath = imagePath,
            updatedAt = now
        )
        return id
    }

    suspend fun deleteSession(sessionId: Long) {
        chatDao.deleteSessionById(sessionId)
    }
}
