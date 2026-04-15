package com.prank.wechat.feature.editor

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.prank.wechat.core.data.SessionRepository
import com.prank.wechat.core.db.AppDatabase
import com.prank.wechat.core.model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

class EditorViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = SessionRepository(AppDatabase.getInstance(application))

    private val _session = MutableStateFlow(defaultSession())
    val session: StateFlow<ChatSession> = _session.asStateFlow()

    val allSessions = repo.allSessions

    // ────────────── 加载/新建 ──────────────

    fun loadSession(id: String) = viewModelScope.launch {
        repo.get(id)?.let { _session.value = it }
    }

    fun newSession() {
        _session.value = defaultSession()
    }

    // ────────────── 会话级字段 ──────────────

    fun setTitle(v: String) = update { copy(title = v) }
    fun setStatusBarTime(v: String) = update { copy(statusBarTime = v) }
    fun setTheme(mode: ChatThemeMode) = update { copy(themeMode = mode) }
    fun setShowBottomBar(v: Boolean) = update { copy(showBottomBar = v) }
    fun setSelfName(v: String) = update { copy(selfName = v) }
    fun setOtherAvatarUri(v: String?) = update { copy(otherAvatarUri = v?.ifBlank { null }) }
    fun setSelfAvatarUri(v: String?) = update { copy(selfAvatarUri = v?.ifBlank { null }) }

    // ────────────── 消息 CRUD ──────────────

    fun addText(content: String, side: MessageSide) = addMessage(
        ChatMessage.Text(content = content, side = side)
    )

    fun addTimestamp(label: String) = addMessage(
        ChatMessage.Timestamp(label = label)
    )

    fun addSystemNotice(text: String) = addMessage(
        ChatMessage.SystemNotice(text = text)
    )

    fun addVoice(seconds: Int, side: MessageSide) = addMessage(
        ChatMessage.Voice(durationSeconds = seconds, side = side)
    )

    fun addImage(uri: String, side: MessageSide) = addMessage(
        ChatMessage.Image(uri = uri, side = side)
    )

    fun addRedPacket(
        blessing: String,
        coverTitle: String,
        status: RedPacketStatus,
        displayAmount: String?,
        side: MessageSide
    ) = addMessage(
        ChatMessage.RedPacket(
            blessing = blessing,
            coverTitle = coverTitle,
            status = status,
            displayAmount = displayAmount?.ifBlank { null },
            side = side
        )
    )

    fun deleteMessage(id: String) = update {
        copy(messages = messages.filterNot { it.id == id })
    }

    fun moveMessageUp(id: String) = update {
        val idx = messages.indexOfFirst { it.id == id }
        if (idx <= 0) return@update this
        val list = messages.toMutableList()
        val tmp = list[idx - 1]; list[idx - 1] = list[idx]; list[idx] = tmp
        copy(messages = list)
    }

    fun moveMessageDown(id: String) = update {
        val idx = messages.indexOfFirst { it.id == id }
        if (idx < 0 || idx >= messages.lastIndex) return@update this
        val list = messages.toMutableList()
        val tmp = list[idx + 1]; list[idx + 1] = list[idx]; list[idx] = tmp
        copy(messages = list)
    }

    fun updateTextContent(id: String, newContent: String) = update {
        copy(messages = messages.map { m ->
            if (m.id == id && m is ChatMessage.Text) m.copy(content = newContent) else m
        })
    }

    // ────────────── 持久化 ──────────────

    fun saveSession() = viewModelScope.launch { repo.save(_session.value) }

    fun deleteSession(id: String) = viewModelScope.launch { repo.delete(id) }

    // ────────────── 内部工具 ──────────────

    private fun addMessage(msg: ChatMessage) = update {
        copy(messages = messages + msg)
    }

    private inline fun update(transform: ChatSession.() -> ChatSession) {
        _session.value = _session.value.transform()
    }

    private fun defaultSession() = ChatSession(
        id = UUID.randomUUID().toString(),
        messages = listOf(
            ChatMessage.Timestamp(label = "18:29"),
            ChatMessage.Text(content = "你好，这里是模拟聊天。", side = MessageSide.OTHER),
            ChatMessage.Text(content = "好的，我知道了！", side = MessageSide.SELF),
            ChatMessage.RedPacket(
                blessing = "恭喜发财，大吉大利",
                coverTitle = "微信红包",
                status = RedPacketStatus.UNOPENED,
                displayAmount = "8.88 元",
                side = MessageSide.SELF
            )
        )
    )
}
