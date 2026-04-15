package com.prank.wechat.core.model

import kotlinx.serialization.Serializable
import java.util.UUID

enum class ChatThemeMode { LIGHT, DARK }

@Serializable
data class ChatSession(
    val id: String = UUID.randomUUID().toString(),
    val title: String = "微信用户",
    val selfName: String = "我",
    /** 对方头像本地路径，null 则用默认占位 */
    val otherAvatarUri: String? = null,
    /** 己方头像本地路径，null 则用默认占位 */
    val selfAvatarUri: String? = null,
    val themeMode: ChatThemeMode = ChatThemeMode.LIGHT,
    /** 顶部状态栏伪造时间，如 "19:01" */
    val statusBarTime: String = "19:01",
    val showBottomBar: Boolean = true,
    val messages: List<ChatMessage> = emptyList()
)

/** 根据 [ChatThemeMode] 返回对应色板 token */
data class ChatColors(
    val chatBackground: Long,
    val topBarBackground: Long,
    val topBarContent: Long,
    val selfBubble: Long,
    val selfBubbleText: Long,
    val otherBubble: Long,
    val otherBubbleText: Long,
    val bottomBarBackground: Long,
    val bottomBarIcon: Long,
    val inputBackground: Long,
    val inputText: Long,
    val timestampText: Long,
    val timestampBackground: Long,
    val statusBarText: Long
)

val LightColors = ChatColors(
    chatBackground = 0xFFEDEDED,
    topBarBackground = 0xFFEBEBEB,
    topBarContent = 0xFF000000,
    selfBubble = 0xFF95EC69,
    selfBubbleText = 0xFF000000,
    otherBubble = 0xFFFFFFFF,
    otherBubbleText = 0xFF000000,
    bottomBarBackground = 0xFFF7F7F7,
    bottomBarIcon = 0xFF555555,
    inputBackground = 0xFFFFFFFF,
    inputText = 0xFF000000,
    timestampText = 0xFFB2B2B2,
    timestampBackground = 0x00000000,
    statusBarText = 0xFF000000
)

val DarkColors = ChatColors(
    chatBackground = 0xFF111111,
    topBarBackground = 0xFF1C1C1C,
    topBarContent = 0xFFFFFFFF,
    selfBubble = 0xFF3D8A3D,
    selfBubbleText = 0xFFFFFFFF,
    otherBubble = 0xFF2C2C2C,
    otherBubbleText = 0xFFFFFFFF,
    bottomBarBackground = 0xFF1C1C1C,
    bottomBarIcon = 0xFFCCCCCC,
    inputBackground = 0xFF2C2C2C,
    inputText = 0xFFFFFFFF,
    timestampText = 0xFF666666,
    timestampBackground = 0x00000000,
    statusBarText = 0xFFFFFFFF
)

fun ChatThemeMode.colors(): ChatColors = when (this) {
    ChatThemeMode.LIGHT -> LightColors
    ChatThemeMode.DARK -> DarkColors
}
