package cn.edu.swun.swun_ehall.data.session

import android.content.ContentResolver
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.ByteArrayOutputStream

internal data class PreparedLeaveUpload(
    val bytes: ByteArray,
    val mimeType: String,
    val fileName: String,
)

internal object LeaveImagePreparer {
    private const val MAX_ORIGINAL_BYTES = 10 * 1024 * 1024
    private const val TARGET_BYTES = 900 * 1024
    private const val MAX_SIDE_PX = 2160
    private val ALLOWED_MIMES = setOf("image/jpeg", "image/jpg", "image/png")

    fun prepare(resolver: ContentResolver, uri: Uri): PreparedLeaveUpload {
        val original = resolver.openInputStream(uri)?.use { it.readBytes() } ?: error("无法读取图片")
        if (original.size > MAX_ORIGINAL_BYTES) error("单张图片不能超过 10 MB")
        val declared = resolver.getType(uri).orEmpty().lowercase()
        if (declared.isNotEmpty() && declared !in ALLOWED_MIMES) {
            error("证明材料仅支持 JPG 或 PNG")
        }
        val baseName = uri.lastPathSegment?.substringAfterLast('/')?.takeLast(80)
            ?.replace(Regex("[^0-9A-Za-z._-]"), "_")
            ?.takeIf { it.isNotBlank() }
            ?: "leave_${System.currentTimeMillis()}.jpg"
        if (original.size <= TARGET_BYTES) {
            val mime = declared.ifBlank { "image/jpeg" }
            return PreparedLeaveUpload(original, mime, baseName)
        }
        val bitmap = BitmapFactory.decodeByteArray(original, 0, original.size) ?: error("图片解码失败")
        val maxSide = maxOf(bitmap.width, bitmap.height)
        val scaled = if (maxSide > MAX_SIDE_PX) {
            val ratio = MAX_SIDE_PX.toDouble() / maxSide
            Bitmap.createScaledBitmap(
                bitmap,
                (bitmap.width * ratio).toInt().coerceAtLeast(1),
                (bitmap.height * ratio).toInt().coerceAtLeast(1),
                true,
            )
        } else {
            bitmap
        }
        var result = ByteArray(0)
        try {
            for (quality in listOf(88, 80, 72, 64, 56, 48)) {
                val output = ByteArrayOutputStream()
                scaled.compress(Bitmap.CompressFormat.JPEG, quality, output)
                result = output.toByteArray()
                if (result.size <= TARGET_BYTES) break
            }
        } finally {
            if (scaled !== bitmap) scaled.recycle()
            bitmap.recycle()
        }
        if (result.isEmpty()) error("图片压缩失败")
        return PreparedLeaveUpload(result, "image/jpeg", baseName.substringBeforeLast('.', baseName) + ".jpg")
    }
}
