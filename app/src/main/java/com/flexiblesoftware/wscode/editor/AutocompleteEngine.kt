package com.flexiblesoftware.wscode.editor

import com.flexiblesoftware.wscode.domain.LanguageRegistry

object AutocompleteEngine {
    private val wordRegex = Regex("[A-Za-z_][A-Za-z0-9_]{1,}")

    fun extractPrefix(text: String, cursorIndex: Int): String {
        val safeCursor = cursorIndex.coerceIn(0, text.length)
        var start = safeCursor
        while (start > 0) {
            val c = text[start - 1]
            if (c.isLetterOrDigit() || c == '_') start-- else break
        }
        return text.substring(start, safeCursor)
    }

    fun suggest(
        text: String,
        prefix: String,
        languageId: String,
        limit: Int = 8
    ): List<String> {
        if (prefix.length < 2) return emptyList()
        val lang = LanguageRegistry.findById(languageId)
        val bufferTokens = wordRegex.findAll(text)
            .map { it.value }
            .filter { it.length >= prefix.length && !it.equals(prefix, ignoreCase = false) }
            .toSet()

        val candidates = (lang.keywords + bufferTokens)
            .filter { it.startsWith(prefix, ignoreCase = true) && it != prefix }
            .distinct()
            .sortedWith(compareBy({ !it.startsWith(prefix) }, { it.length }, { it.lowercase() }))

        return candidates.take(limit)
    }
}
