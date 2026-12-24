package cn.edu.swun.swun_ehall.data.update

import java.io.File
import java.nio.file.Files
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UpdateSecurityTest {
    @Test
    fun trustedReleaseUrlOnlyAllowsHttpsGithubHosts() {
        assertTrue(UpdateClient.isTrustedReleaseUrl("https://github.com/BritneyOvO/swun_ehall/releases/download/v1.2.0/app.apk"))
        assertTrue(UpdateClient.isTrustedReleaseUrl("https://objects.githubusercontent.com/github-production-release-asset/123"))
        assertTrue(UpdateClient.isTrustedReleaseUrl("https://release-assets.githubusercontent.com/app.apk"))
        assertFalse(UpdateClient.isTrustedReleaseUrl("http://github.com/BritneyOvO/swun_ehall/releases/download/v1.2.0/app.apk"))
        assertFalse(UpdateClient.isTrustedReleaseUrl("https://github.com.evil.com/app.apk"))
        assertFalse(UpdateClient.isTrustedReleaseUrl("https://evil.example/app.apk"))
        assertFalse(UpdateClient.isTrustedReleaseUrl(""))
    }

    @Test
    fun resolveSafeApkAcceptsOnlyApksInsideUpdateDirectory() {
        val root = Files.createTempDirectory("swun-update-test").toFile()
        try {
            val updateDir = File(root, "update").apply { mkdirs() }
            val siblingDir = File(root, "update2").apply { mkdirs() }
            val validApk = File(updateDir, "swun_ehall-1.2.0.apk").apply { writeText("apk") }
            val nonApk = File(updateDir, "swun_ehall-1.2.0.txt").apply { writeText("txt") }
            val outsideApk = File(root, "evil.apk").apply { writeText("evil") }
            val siblingApk = File(siblingDir, "evil.apk").apply { writeText("evil") }

            assertEquals(validApk.canonicalFile, UpdateClient.resolveSafeApkInDir(updateDir, validApk.absolutePath))
            assertNull(UpdateClient.resolveSafeApkInDir(updateDir, nonApk.absolutePath))
            assertNull(UpdateClient.resolveSafeApkInDir(updateDir, outsideApk.absolutePath))
            assertNull(UpdateClient.resolveSafeApkInDir(updateDir, siblingApk.absolutePath))
            assertNull(UpdateClient.resolveSafeApkInDir(updateDir, File(updateDir, "../evil.apk").path))
            assertNull(UpdateClient.resolveSafeApkInDir(updateDir, updateDir.absolutePath))
            assertNull(UpdateClient.resolveSafeApkInDir(updateDir, ""))
        } finally {
            root.deleteRecursively()
        }
    }
}
