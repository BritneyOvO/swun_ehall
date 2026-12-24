package cn.edu.swun.swun_ehall.data.http

/** Symmetric text cipher used when persisting sensitive local session state. */
interface TextCipher {
    fun protect(plain: String): String
    fun unprotect(stored: String): String

    companion object {
        const val PREFIX = "enc:v1:"

        val Plain: TextCipher = object : TextCipher {
            override fun protect(plain: String): String = plain
            override fun unprotect(stored: String): String = stored
        }
    }
}
