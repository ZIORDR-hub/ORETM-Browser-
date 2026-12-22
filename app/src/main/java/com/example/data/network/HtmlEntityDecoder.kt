package com.example.data.network

/**
 * Reliable pure-Kotlin HTML entity decoder supporting named, decimal (&#39;),
 * and hexadecimal (&#x27;) entities, safe on both Android runtime and JVM unit tests.
 */
object HtmlEntityDecoder {
    private val numericHexRegex = Regex("&#[xX]([0-9a-fA-F]+);")
    private val numericDecRegex = Regex("&#([0-9]+);")

    private val namedEntities = mapOf(
        "&quot;" to "\"",
        "&apos;" to "'",
        "&lt;" to "<",
        "&gt;" to ">",
        "&nbsp;" to " ",
        "&laquo;" to "«",
        "&raquo;" to "»",
        "&mdash;" to "—",
        "&ndash;" to "–",
        "&hellip;" to "…",
        "&lsquo;" to "‘",
        "&rsquo;" to "’",
        "&ldquo;" to "“",
        "&rdquo;" to "”",
        "&copy;" to "©",
        "&reg;" to "®",
        "&trade;" to "™",
        "&middot;" to "·",
        "&bull;" to "•",
        "&euro;" to "€",
        "&pound;" to "£",
        "&yen;" to "¥",
        "&times;" to "×",
        "&divide;" to "÷"
    )

    fun decode(raw: String): String {
        if (raw.isEmpty() || !raw.contains('&')) return raw
        var text = raw
        // Perform two passes to resolve double-encoded entities like &amp;#x27; or &amp;quot;
        repeat(2) {
            val next = decodeOnce(text)
            if (next == text) return next
            text = next
        }
        return text
    }

    private fun decodeOnce(input: String): String {
        var text = input
        text = numericHexRegex.replace(text) { m ->
            val cp = m.groupValues[1].toIntOrNull(16)
            if (cp != null && cp in 1..0x10FFFF) String(Character.toChars(cp)) else m.value
        }
        text = numericDecRegex.replace(text) { m ->
            val cp = m.groupValues[1].toIntOrNull(10)
            if (cp != null && cp in 1..0x10FFFF) String(Character.toChars(cp)) else m.value
        }
        namedEntities.forEach { (entity, replacement) ->
            if (text.contains(entity, ignoreCase = true)) {
                text = text.replace(entity, replacement, ignoreCase = true)
            }
        }
        return text.replace("&amp;", "&", ignoreCase = true)
    }

    fun stripTagsAndDecode(raw: String): String = decode(raw.replace(Regex("<[^>]+>"), " "))
        .replace(Regex("\\s+"), " ")
        .trim()
}
