package cn.edu.swun.swun_ehall.data.http

import java.util.concurrent.CancellationException
import okhttp3.Request
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CampusHttpSecurityTest {
    @Test
    fun applyDefaultHeadersPreservesCustomUserAgent() {
        val custom = Request.Builder()
            .url("https://app.swun.edu.cn/baseCampus/login/login.do")
            .header("User-Agent", "lantuMobilecampus")
            .header("Accept-Language", "en-US")
            .build()
        val processed = CampusHttp.applyDefaultHeaders(custom)
        assertEquals("lantuMobilecampus", processed.header("User-Agent"))
        assertEquals("en-US", processed.header("Accept-Language"))
    }

    @Test
    fun applyDefaultHeadersFillsMissingDefaults() {
        val plain = Request.Builder()
            .url("https://jwxt.swun.edu.cn/")
            .build()
        val processed = CampusHttp.applyDefaultHeaders(plain)
        assertEquals(K_UA, processed.header("User-Agent"))
        assertEquals("zh-CN,zh;q=0.9", processed.header("Accept-Language"))
    }

    @Test
    fun isCampusHostMatchesOnlySwunDomains() {
        assertTrue(CampusHttp.isCampusHost("swun.edu.cn"))
        assertTrue(CampusHttp.isCampusHost("jwxt.swun.edu.cn"))
        assertTrue(CampusHttp.isCampusHost("KTKQ.SWUN.EDU.CN"))
        assertFalse(CampusHttp.isCampusHost("evil-swun.edu.cn"))
        assertFalse(CampusHttp.isCampusHost("swun.edu.cn.evil.com"))
        assertFalse(CampusHttp.isCampusHost("api.github.com"))
        assertFalse(CampusHttp.isCampusHost(""))
    }

    @Test
    fun rethrowIfCancelledRethrowsCancellationException() {
        val failure = runCatching {
            RequestCancellation.rethrowIfCancelled(CancellationException("cancelled"))
        }.exceptionOrNull()
        assertTrue(failure is CancellationException)
    }

    @Test
    fun rethrowIfCancelledIgnoresNormalExceptionWhenActive() {
        RequestCancellation.rethrowIfCancelled(IllegalStateException("network error"))
    }
}
