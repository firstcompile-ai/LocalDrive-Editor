package com.flexiblesoftware.wscode.domain

import com.flexiblesoftware.wscode.domain.model.FindMatch
import com.flexiblesoftware.wscode.domain.model.ReplaceResult

object FindReplaceEngine {

    fun findAll(
        text: String,
        query: String,
        matchCase: Boolean = false,
        useRegex: Boolean = false
    ): List<FindMatch> {
        if (query.isEmpty()) return emptyList()
        val regex = buildRegex(query, matchCase, useRegex) ?: return emptyList()
        return regex.findAll(text)
            .filter { it.range.first <= it.range.last }
            .map { FindMatch(it.range.first, it.range.last + 1) }
            .toList()
    }

    fun replaceAll(
        text: String,
        query: String,
        replacement: String,
        matchCase: Boolean = false,
        useRegex: Boolean = false
    ): ReplaceResult {
        if (query.isEmpty()) return ReplaceResult(text, 0)
        val regex = buildRegex(query, matchCase, useRegex) ?: return ReplaceResult(text, 0)
        var count = 0
        val replaced = regex.replace(text) {
            count++
            if (useRegex) replacement else Regex.escapeReplacement(replacement)
        }
        return ReplaceResult(replaced, count)
    }

    fun replaceOne(
        text: String,
        match: FindMatch,
        replacement: String
    ): String {
        if (match.start < 0 || match.end > text.length || match.start > match.end) return text
        return text.substring(0, match.start) + replacement + text.substring(match.end)
    }

    private fun buildRegex(query: String, matchCase: Boolean, useRegex: Boolean): Regex? {
        val opts = if (matchCase) emptySet() else setOf(RegexOption.IGNORE_CASE)
        val pattern = if (useRegex) query else Regex.escape(query)
        return runCatching { Regex(pattern, opts) }.getOrNull()
    }
}
