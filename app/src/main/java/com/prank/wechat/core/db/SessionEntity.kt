package com.prank.wechat.core.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sessions")
data class SessionEntity(
    @PrimaryKey val id: String,
    /** 整个 ChatSession 序列化为 JSON 字符串存储，简化 Schema 变更成本 */
    val json: String,
    val updatedAt: Long = System.currentTimeMillis()
)
