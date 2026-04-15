package com.prank.wechat.feature.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.prank.wechat.core.model.ChatMessage
import com.prank.wechat.core.model.MessageSide
import com.prank.wechat.ui.theme.*

private val SelfBubbleShape = RoundedCornerShape(
    topStart = 12.dp, topEnd = 4.dp, bottomStart = 12.dp, bottomEnd = 12.dp
)
private val OtherBubbleShape = RoundedCornerShape(
    topStart = 4.dp, topEnd = 12.dp, bottomStart = 12.dp, bottomEnd = 12.dp
)
private val AvatarShape = RoundedCornerShape(4.dp)

@Composable
fun MessageRow(
    message: ChatMessage,
    selfAvatarUri: String?,
    otherAvatarUri: String?
) {
    val colors = LocalChatColors.current

    when (message) {
        is ChatMessage.Timestamp -> TimestampRow(message.label, colors.timestampFg)
        is ChatMessage.SystemNotice -> SystemNoticeRow(message.text, colors.timestampFg)
        else -> BubbleRow(
            message = message,
            selfAvatarUri = selfAvatarUri,
            otherAvatarUri = otherAvatarUri
        )
    }
}

@Composable
private fun TimestampRow(label: String, textColor: Color) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = textColor,
            fontSize = 12.sp
        )
    }
}

@Composable
private fun SystemNoticeRow(text: String, textColor: Color) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = textColor,
            fontSize = 12.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 32.dp)
        )
    }
}

@Composable
private fun BubbleRow(
    message: ChatMessage,
    selfAvatarUri: String?,
    otherAvatarUri: String?
) {
    val colors = LocalChatColors.current
    val isSelf = message.side == MessageSide.SELF

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp),
        horizontalArrangement = if (isSelf) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Top
    ) {
        if (!isSelf) {
            AvatarImage(uri = otherAvatarUri, modifier = Modifier.padding(end = 8.dp))
        }

        Box(
            modifier = Modifier.widthIn(max = 260.dp)
        ) {
            when (message) {
                is ChatMessage.Text -> TextBubble(
                    content = message.content,
                    isSelf = isSelf,
                    bubbleBg = if (isSelf) colors.selfBubbleBg else colors.otherBubbleBg,
                    textColor = if (isSelf) colors.selfBubbleFg else colors.otherBubbleFg
                )
                is ChatMessage.Image -> ImageBubble(uri = message.uri, isSelf = isSelf)
                is ChatMessage.Voice -> VoiceBubble(
                    durationSeconds = message.durationSeconds,
                    isSelf = isSelf,
                    bubbleBg = if (isSelf) colors.selfBubbleBg else colors.otherBubbleBg,
                    textColor = if (isSelf) colors.selfBubbleFg else colors.otherBubbleFg
                )
                is ChatMessage.RedPacket -> RedPacketBubble(
                    blessing = message.blessing,
                    coverTitle = message.coverTitle,
                    status = message.status,
                    displayAmount = message.displayAmount
                )
                else -> Unit
            }
        }

        if (isSelf) {
            AvatarImage(uri = selfAvatarUri, modifier = Modifier.padding(start = 8.dp))
        }
    }
}

@Composable
private fun AvatarImage(uri: String?, modifier: Modifier = Modifier) {
    if (uri != null) {
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current).data(uri).crossfade(true).build(),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = modifier
                .size(40.dp)
                .clip(AvatarShape)
        )
    } else {
        Box(
            modifier = modifier
                .size(40.dp)
                .clip(AvatarShape)
                .background(Color(0xFFB2B2B2)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
private fun TextBubble(
    content: String,
    isSelf: Boolean,
    bubbleBg: Color,
    textColor: Color
) {
    Box(
        modifier = Modifier
            .clip(if (isSelf) SelfBubbleShape else OtherBubbleShape)
            .background(bubbleBg)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Text(
            text = content,
            color = textColor,
            fontSize = 16.sp,
            lineHeight = 22.sp
        )
    }
}

@Composable
private fun ImageBubble(uri: String, isSelf: Boolean) {
    val shape = if (isSelf) SelfBubbleShape else OtherBubbleShape
    if (uri.isBlank()) {
        Box(
            modifier = Modifier
                .size(160.dp, 120.dp)
                .clip(shape)
                .background(Color(0xFFCCCCCC)),
            contentAlignment = Alignment.Center
        ) {
            Text("[图片]", color = Color(0xFF888888))
        }
    } else {
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current).data(uri).crossfade(true).build(),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .widthIn(max = 200.dp)
                .heightIn(max = 200.dp)
                .clip(shape)
        )
    }
}

@Composable
private fun VoiceBubble(
    durationSeconds: Int,
    isSelf: Boolean,
    bubbleBg: Color,
    textColor: Color
) {
    Box(
        modifier = Modifier
            .clip(if (isSelf) SelfBubbleShape else OtherBubbleShape)
            .background(bubbleBg)
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (!isSelf) {
                Icon(Icons.Default.Mic, contentDescription = null, tint = textColor, modifier = Modifier.size(18.dp))
                Text("${durationSeconds}\"", color = textColor, fontSize = 15.sp)
            } else {
                Text("${durationSeconds}\"", color = textColor, fontSize = 15.sp)
                Icon(Icons.Default.Mic, contentDescription = null, tint = textColor, modifier = Modifier.size(18.dp))
            }
        }
    }
}
