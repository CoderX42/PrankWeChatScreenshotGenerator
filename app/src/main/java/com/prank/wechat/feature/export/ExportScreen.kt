package com.prank.wechat.feature.export

import android.graphics.Picture
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.drawscope.draw
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import com.prank.wechat.core.model.ChatSession
import com.prank.wechat.feature.chat.ChatScreen
import kotlinx.coroutines.launch

/**
 * 预览 + 导出屏：与编辑器共用同一套 ChatScreen Composable（WYSIWYG），
 * 顶部操作栏提供「分享截图」按钮。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExportScreen(
    session: ChatSession,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var exporting by remember { mutableStateOf(false) }

    // 用 Picture 捕获 ChatScreen 渲染结果
    val picture = remember { Picture() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("预览") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                },
                actions = {
                    if (exporting) {
                        CircularProgressIndicator(modifier = Modifier.size(ButtonDefaults.IconSize))
                    } else {
                        IconButton(onClick = {
                            exporting = true
                            scope.launch {
                                val bitmap = picture.toBitmap()
                                val intent = saveBitmapAndShare(context, bitmap)
                                context.startActivity(intent)
                                exporting = false
                            }
                        }) {
                            Icon(Icons.Default.Share, contentDescription = "分享截图")
                        }
                    }
                }
            )
        }
    ) { padding ->
        ChatScreen(
            session = session,
            onNavigateBack = onBack,
            onOpenSettings = {},
            modifier = Modifier
                .padding(padding)
                .drawWithCache {
                    val width = this.size.width.toInt()
                    val height = this.size.height.toInt()
                    onDrawWithContent {
                        val pictureCanvas = Canvas(
                            picture.beginRecording(width, height)
                        )
                        draw(this, this.layoutDirection, pictureCanvas, this.size) {
                            this@onDrawWithContent.drawContent()
                        }
                        picture.endRecording()
                        drawIntoCanvas { it.nativeCanvas.drawPicture(picture) }
                    }
                }
        )
    }
}
