package com.prank.wechat.ui.theme

import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import com.prank.wechat.core.model.ChatColors
import com.prank.wechat.core.model.ChatThemeMode
import com.prank.wechat.core.model.DarkColors
import com.prank.wechat.core.model.LightColors
import com.prank.wechat.core.model.colors

/** 在 CompositionLocal 中携带当前会话的色板 */
val LocalChatColors = compositionLocalOf<ChatColors> { LightColors }

fun Long.toComposeColor() = Color(this)

val ChatColors.chatBg get() = chatBackground.toComposeColor()
val ChatColors.topBarBg get() = topBarBackground.toComposeColor()
val ChatColors.topBarFg get() = topBarContent.toComposeColor()
val ChatColors.selfBubbleBg get() = selfBubble.toComposeColor()
val ChatColors.selfBubbleFg get() = selfBubbleText.toComposeColor()
val ChatColors.otherBubbleBg get() = otherBubble.toComposeColor()
val ChatColors.otherBubbleFg get() = otherBubbleText.toComposeColor()
val ChatColors.bottomBarBg get() = bottomBarBackground.toComposeColor()
val ChatColors.bottomIconFg get() = bottomBarIcon.toComposeColor()
val ChatColors.inputBg get() = inputBackground.toComposeColor()
val ChatColors.inputFg get() = inputText.toComposeColor()
val ChatColors.timestampFg get() = timestampText.toComposeColor()
val ChatColors.statusBarFg get() = statusBarText.toComposeColor()

fun ChatThemeMode.toColors(): ChatColors = this.colors()
