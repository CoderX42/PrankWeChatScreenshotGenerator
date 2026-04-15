package com.prank.wechat.core.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.util.UUID

/** 消息方向：己方（右侧绿泡）或对方（左侧白/灰泡）*/
enum class MessageSide { SELF, OTHER }

/** 红包领取状态（仅外观，无真实支付逻辑）*/
enum class RedPacketStatus {
    UNOPENED,   // 未领取
    OPENED,     // 已领取
    EXPIRED     // 已过期
}

/** 全部消息类型的密封层级 */
@Serializable
sealed class ChatMessage {
    abstract val id: String
    abstract val side: MessageSide

    @Serializable
    @SerialName("text")
    data class Text(
        override val id: String = UUID.randomUUID().toString(),
        override val side: MessageSide = MessageSide.SELF,
        val content: String = ""
    ) : ChatMessage()

    @Serializable
    @SerialName("image")
    data class Image(
        override val id: String = UUID.randomUUID().toString(),
        override val side: MessageSide = MessageSide.SELF,
        /** 本地文件路径或空（展示占位图）*/
        val uri: String = ""
    ) : ChatMessage()

    @Serializable
    @SerialName("voice")
    data class Voice(
        override val id: String = UUID.randomUUID().toString(),
        override val side: MessageSide = MessageSide.SELF,
        val durationSeconds: Int = 3,
        val isPlayed: Boolean = false
    ) : ChatMessage()

    @Serializable
    @SerialName("timestamp")
    data class Timestamp(
        override val id: String = UUID.randomUUID().toString(),
        override val side: MessageSide = MessageSide.SELF,
        val label: String = "12:00"
    ) : ChatMessage()

    @Serializable
    @SerialName("system")
    data class SystemNotice(
        override val id: String = UUID.randomUUID().toString(),
        override val side: MessageSide = MessageSide.SELF,
        val text: String = ""
    ) : ChatMessage()

    @Serializable
    @SerialName("red_packet")
    data class RedPacket(
        override val id: String = UUID.randomUUID().toString(),
        override val side: MessageSide = MessageSide.SELF,
        val blessing: String = "恭喜发财，大吉大利",
        val coverTitle: String = "微信红包",
        val status: RedPacketStatus = RedPacketStatus.UNOPENED,
        /** null 表示不展示具体金额 */
        val displayAmount: String? = null
    ) : ChatMessage()
}
