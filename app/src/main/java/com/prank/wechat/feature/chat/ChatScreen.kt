package com.prank.wechat.feature.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prank.wechat.core.model.ChatSession
import com.prank.wechat.ui.theme.*

/**
 * 主聊天屏：顶栏 + 消息列表 + 底栏，全部颜色从 LocalChatColors 读取。
 * 可被导出函数直接包裹同一棵树以保证 WYSIWYG。
 */
@Composable
fun ChatScreen(
    session: ChatSession,
    onNavigateBack: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = session.themeMode.toColors()

    CompositionLocalProvider(LocalChatColors provides colors) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(colors.chatBg)
        ) {
            // 状态栏占位（伪造时间/信号）
            StatusBarMock(
                time = session.statusBarTime,
                textColor = colors.statusBarFg,
                bgColor = colors.topBarBg
            )

            // 顶导航栏
            TopBar(
                title = session.title,
                onBack = onNavigateBack,
                onSettings = onOpenSettings,
                bgColor = colors.topBarBg,
                contentColor = colors.topBarFg
            )

            // 消息列表
            val listState = rememberLazyListState()
            LaunchedEffect(session.messages.size) {
                if (session.messages.isNotEmpty()) {
                    listState.animateScrollToItem(session.messages.lastIndex)
                }
            }

            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                items(session.messages, key = { it.id }) { message ->
                    MessageRow(
                        message = message,
                        selfAvatarUri = session.selfAvatarUri,
                        otherAvatarUri = session.otherAvatarUri
                    )
                }
            }

            // 底栏
            if (session.showBottomBar) {
                BottomInputBar(colors = colors)
            }
        }
    }
}

@Composable
private fun StatusBarMock(time: String, textColor: Color, bgColor: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(bgColor)
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = time,
            color = textColor,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 信号/WiFi/电量图标用 Material Icons 近似
            Icon(Icons.Default.SignalCellularAlt, contentDescription = null, tint = textColor, modifier = Modifier.size(14.dp))
            Icon(Icons.Default.Wifi, contentDescription = null, tint = textColor, modifier = Modifier.size(14.dp))
            Icon(Icons.Default.BatteryFull, contentDescription = null, tint = textColor, modifier = Modifier.size(16.dp))
        }
    }
}

@Composable
private fun TopBar(
    title: String,
    onBack: () -> Unit,
    onSettings: () -> Unit,
    bgColor: Color,
    contentColor: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(bgColor)
            .padding(horizontal = 4.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "返回",
                tint = contentColor
            )
        }
        Text(
            text = title,
            color = contentColor,
            fontSize = 17.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f)
        )
        IconButton(onClick = onSettings) {
            Icon(Icons.Default.MoreVert, contentDescription = "设置", tint = contentColor)
        }
    }
}

@Composable
private fun BottomInputBar(colors: com.prank.wechat.core.model.ChatColors) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.bottomBarBg)
            .navigationBarsPadding()
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        IconButton(onClick = {}) {
            Icon(Icons.Default.Mic, contentDescription = "语音", tint = colors.bottomIconFg)
        }
        Box(
            modifier = Modifier
                .weight(1f)
                .height(36.dp)
                .background(colors.inputBg, RoundedCornerShape(4.dp)),
            contentAlignment = Alignment.CenterStart
        ) {
            // 装饰性输入框，实际输入在编辑器完成
            Text(
                text = "",
                color = colors.inputFg,
                modifier = Modifier.padding(horizontal = 10.dp)
            )
        }
        IconButton(onClick = {}) {
            Icon(Icons.Default.EmojiEmotions, contentDescription = "表情", tint = colors.bottomIconFg)
        }
        IconButton(onClick = {}) {
            Icon(Icons.Default.AddCircleOutline, contentDescription = "更多", tint = colors.bottomIconFg)
        }
    }
}
