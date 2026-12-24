package cn.edu.swun.swun_ehall.data.session

import java.io.ByteArrayInputStream
import java.io.File
import java.nio.file.Files
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SessionHelpersTest {
    @Test
    fun formatPublicErrorNormalizesNetworkAndHtmlErrors() {
        assertEquals("请求失败，请稍后重试", formatPublicError(Exception()))
        assertEquals("当前网络无法连接学校服务", formatPublicError(Exception("Unable to resolve host jwxt.swun.edu.cn")))
        assertEquals("请求超时，请稍后重试", formatPublicError(Exception("SocketTimeoutException: timed out")))
        assertEquals("学校服务暂时无法连接", formatPublicError(Exception("Connection refused")))
        assertEquals("学校服务返回异常，请稍后重试", formatPublicError(Exception("<!DOCTYPE html><html>502</html>")))
        assertEquals("密码错误", formatPublicError(Exception("Exception: 密码错误")))
    }

    @Test
    fun avatarStoreIsolatesAccountsAndMigratesLegacyFiles() {
        val dir = Files.createTempDirectory("avatar-store-test").toFile()
        try {
            val payload = ByteArray(64) { 1 }
            File(dir, "avatar.png").writeBytes(payload)

            val store = AvatarStore(dir)
            val migrated = store.bind("20240001")
            assertNotNull(migrated.localPath)
            assertFalse(File(dir, "avatar.png").exists())

            val other = store.bind("20240002")
            assertNull(other.localPath)

            val crop = store.beginCrop(ByteArrayInputStream(payload))
            assertNotNull(crop)
            store.finishCrop()
            assertFalse(File(crop!!).exists())

            val savedPath = store.saveLocal("20240002", payload)
            assertTrue(File(savedPath).exists())
            store.deleteAccount("20240002")
            assertFalse(File(savedPath).exists())
        } finally {
            dir.deleteRecursively()
        }
    }
}
