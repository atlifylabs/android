package com.atlify.heim

/** Every build family has its own explicit allowlist. A debug peer cannot join a release app. */
internal data class HomePeer(val name: String, val base: String, val id: String) {
    companion object {
        fun identify(id: String?): HomePeer? {
            if (id == null) return null
            val suffix = listOf(".heimqa", ".debug").firstOrNull { id.endsWith(it) }.orEmpty()
            val base = id.removeSuffix(suffix)
            val name = when (base) {
                "com.atlify.heim" -> "Heim"
                "com.atlify.lytt" -> "Lytt"
                "com.atlify.skriv" -> "Skriv"
                else -> return null
            }
            return HomePeer(name, base, id)
        }

        fun manager(self: String): HomePeer? {
            val app = identify(self) ?: return null
            return identify("com.atlify.heim" + app.id.removePrefix(app.base))
        }
    }
}

internal fun allowed(self: String, caller: String?, sameSigner: Boolean, mode: String?): Boolean {
    val host = HomePeer.identify(self) ?: return false
    val source = HomePeer.identify(caller) ?: return false
    return when (mode) {
        "locate", "review" -> host.name == "Heim" && source.name != "Heim" && sameSigner &&
            HomePeer.manager(source.id) == host
        "link" -> host.name != "Heim" && self == caller
        "backup", "recover" -> host.name == "Heim" && self == caller
        else -> false
    }
}

internal fun codeDigits(input: String): String =
    input.lowercase().filter { it in "0123456789abcdef" }

internal fun groupCode(input: String) = input.chunked(8).joinToString(" ")
