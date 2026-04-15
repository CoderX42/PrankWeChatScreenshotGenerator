package com.prank.wechat.feature.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prank.wechat.core.model.RedPacketStatus

private val RedGradient = Brush.verticalGradient(
    colors = listOf(Color(0xFFCC3333), Color(0xFFAA1111))
)
private val GoldColor = Color(0xFFFFD060)
private val GoldDivider = Color(0xFFE8A820)

@Composable
fun RedPacketBubble(
    blessing: String,
    coverTitle: String,
    status: RedPacketStatus,
    displayAmount: String?,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(8.dp)

    Column(
        modifier = modifier
            .width(200.dp)
            .clip(shape)
            .border(width = 1.dp, color = Color(0xFF991111), shape = shape)
    ) {
        // 红包主体（橙红渐变区域）
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(brush = RedGradient)
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // 金色图标
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(50))
                        .background(GoldColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CardGiftcard,
                        contentDescription = null,
                        tint = Color(0xFFCC3333),
                        modifier = Modifier.size(24.dp)
                    )
                }
                Column {
                    if (displayAmount != null) {
                        Text(
                            text = displayAmount,
                            color = GoldColor,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            lineHeight = 18.sp
                        )
                    }
                    Text(
                        text = blessing,
                        color = Color.White,
                        fontSize = 13.sp,
                        lineHeight = 16.sp,
                        maxLines = 2
                    )
                }
            }
        }

        // 底部状态栏（深红底）
        HorizontalDivider(color = GoldDivider, thickness = 0.5.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF8B1010))
                .padding(horizontal = 14.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = coverTitle,
                color = Color(0xFFFFCCCC),
                fontSize = 11.sp
            )
            Text(
                text = when (status) {
                    RedPacketStatus.UNOPENED -> "点击领取"
                    RedPacketStatus.OPENED -> "已领取"
                    RedPacketStatus.EXPIRED -> "已过期"
                },
                color = GoldColor,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
