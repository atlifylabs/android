package com.atlify.heim

internal data class HomePeer(val name: String, val base: String, val id: String) {
    companion object {
        fun of(self: String): HomePeer? {
            val suffix = listOf(".heimqa", ".debug").firstOrNull { self.endsWith(it) }.orEmpty()
            val other = when (self.removeSuffix(suffix)) {
                "com.atlify.lytt" -> "Skriv"
                "com.atlify.skriv" -> "Lytt"
                else -> return null
            }
            val base = "com.atlify." + other.lowercase()
            return HomePeer(other, base, base + suffix)
        }
    }
}

// Check the framework caller, never an origin supplied by an Intent extra.
internal fun allowed(self: String, caller: String?, sameSigner: Boolean, mode: String?): Boolean =
    when (mode) {
        "locate", "review" -> caller != null && caller == HomePeer.of(self)?.id && sameSigner
        "link", "backup", "recover", "devices" -> caller == self
        else -> false
    }

internal fun codeDigits(input: String): String =
    input.lowercase().filter { it in "0123456789abcdef" }

internal fun groupCode(input: String) = input.chunked(8).joinToString(" ")
