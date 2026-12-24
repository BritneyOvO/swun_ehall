package cn.edu.swun.swun_ehall.data.session

import android.util.Log
import cn.edu.swun.swun_ehall.data.http.CampusHttp
import cn.edu.swun.swun_ehall.data.http.RequestCancellation
import java.io.File
import java.io.InputStream
import okhttp3.Request

internal data class AvatarPaths(
    val localPath: String?,
    val remotePath: String?,
)

/** Manages per-account custom/remote avatars and temporary crop inputs. */
internal class AvatarStore(filesDir: File) {
    private val avatarDir = File(filesDir, "avatars").apply { if (!exists()) mkdirs() }
    private val legacyCustomAvatar = File(filesDir, "avatar.png")
    private val legacyRemoteAvatar = File(filesDir, "remote_avatar")
    private val cropSrcFile = File(filesDir, "crop_src")

    fun accountKey(id: String): String {
        val raw = id.trim().ifBlank { "default" }
        return raw.replace(Regex("[^0-9A-Za-z._-]"), "_")
    }

    fun customFile(key: String) = File(avatarDir, "$key.png")

    fun remoteFile(key: String) = File(avatarDir, "$key.remote")

    fun bind(id: String): AvatarPaths {
        val key = accountKey(id)
        migrateLegacy(key)
        val custom = customFile(key)
        val remote = remoteFile(key)
        return AvatarPaths(
            localPath = custom.takeIf { it.exists() && it.length() > 32 }?.absolutePath,
            remotePath = remote.takeIf { it.exists() && it.length() > 32 }?.absolutePath,
        )
    }

    fun beginCrop(bytes: InputStream): String? {
        cropSrcFile.outputStream().use { bytes.copyTo(it) }
        if (!cropSrcFile.exists() || cropSrcFile.length() < 32) return null
        return cropSrcFile.absolutePath
    }

    fun finishCrop() {
        if (cropSrcFile.exists()) cropSrcFile.delete()
    }

    fun saveLocal(id: String, bytes: ByteArray): String {
        val file = customFile(accountKey(id))
        file.parentFile?.mkdirs()
        file.writeBytes(bytes)
        return file.absolutePath
    }

    fun clearLocal(id: String) {
        val file = customFile(accountKey(id))
        if (file.exists()) file.delete()
    }

    fun deleteAccount(id: String) {
        val key = accountKey(id)
        customFile(key).delete()
        remoteFile(key).delete()
    }

    fun fetchRemote(id: String, url: String, commit: (() -> Unit) -> Unit): Pair<String, String>? {
        val owner = accountKey(id)
        val file = remoteFile(owner)
        return try {
            val req = Request.Builder().url(url).header("Accept", "image/*").build()
            val ok = CampusHttp.imageClientFor(url).newCall(req).execute().use { r ->
                if (r.code !in 200..399) return@use false
                val bytes = r.body?.bytes() ?: return@use false
                if (bytes.size < 64) return@use false
                file.parentFile?.mkdirs()
                commit { file.writeBytes(bytes) }
                true
            }
            if (ok) owner to file.absolutePath else null
        } catch (e: Exception) {
            RequestCancellation.rethrowIfCancelled(e)
            Log.e("swun", "avatar", e)
            null
        }
    }

    private fun migrateLegacy(key: String) {
        val custom = customFile(key)
        if (!custom.exists() && legacyCustomAvatar.exists()) {
            custom.parentFile?.mkdirs()
            legacyCustomAvatar.copyTo(custom, overwrite = false)
            legacyCustomAvatar.delete()
        }
        val remote = remoteFile(key)
        if (!remote.exists() && legacyRemoteAvatar.exists()) {
            remote.parentFile?.mkdirs()
            legacyRemoteAvatar.copyTo(remote, overwrite = false)
            legacyRemoteAvatar.delete()
        }
    }
}
