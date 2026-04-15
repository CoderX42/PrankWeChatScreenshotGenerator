package com.prank.wechat.core.data

import com.prank.wechat.core.db.AppDatabase
import com.prank.wechat.core.db.SessionEntity
import com.prank.wechat.core.model.ChatSession
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val json = Json {
    ignoreUnknownKeys = true
    encodeDefaults = true
}

class SessionRepository(db: AppDatabase) {
    private val dao = db.sessionDao()

    val allSessions: Flow<List<ChatSession>> = dao.observeAll().map { list ->
        list.mapNotNull { runCatching { json.decodeFromString<ChatSession>(it.json) }.getOrNull() }
    }

    suspend fun save(session: ChatSession) {
        dao.upsert(
            SessionEntity(
                id = session.id,
                json = json.encodeToString(session),
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun get(id: String): ChatSession? =
        dao.getById(id)?.let { runCatching { json.decodeFromString<ChatSession>(it.json) }.getOrNull() }

    suspend fun delete(id: String) = dao.deleteById(id)
}
