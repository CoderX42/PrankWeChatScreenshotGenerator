package com.prank.wechat.feature.export

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Picture
import android.net.Uri
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * 将 [bitmap] 保存到应用缓存目录，并返回可用于分享的 content:// URI。
 */
suspend fun saveBitmapAndShare(context: Context, bitmap: Bitmap): Intent =
    withContext(Dispatchers.IO) {
        val dir = File(context.cacheDir, "images").also { it.mkdirs() }
        val file = File(dir, "chat_${System.currentTimeMillis()}.png")
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }

        val uri: Uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )

        Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

/**
 * 将 Android [Picture] 转为 Bitmap（用于 Compose Canvas 路径）。
 */
fun Picture.toBitmap(): Bitmap {
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = android.graphics.Canvas(bitmap)
    draw(canvas)
    return bitmap
}
