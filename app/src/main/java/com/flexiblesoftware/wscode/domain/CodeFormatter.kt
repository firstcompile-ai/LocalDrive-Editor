package com.flexiblesoftware.wscode.domain

object CodeFormatter {

    fun format(source: String, languageId: String, indentSpaces: Int = 2): String {
        val normalized = source.replace("\r\n", "\n").replace('\r', '\n')
        return when (languageId) {
            "json" -> formatJson(normalized, indentSpaces)
            "html", "xml" -> formatMarkup(normalized, indentSpaces)
            "css", "javascript", "java", "kotlin", "cpp" -> formatBraceLanguage(normalized, indentSpaces)
            "python" -> formatPython(normalized, indentSpaces)
            else -> normalized.lines().joinToString("\n") { it.trimEnd() }
        }
    }

    private fun formatJson(src: String, indentSpaces: Int): String {
        val unit = " ".repeat(indentSpaces)
        val out = StringBuilder(src.length + 32)
        var depth = 0
        var inString = false
        var escape = false
        var i = 0
        while (i < src.length) {
            val c = src[i]
            if (inString) {
                out.append(c)
                if (escape) {
                    escape = false
                } else if (c == '\\') {
                    escape = true
                } else if (c == '"') {
                    inString = false
                }
            } else {
                when (c) {
                    '"' -> {
                        inString = true
                        out.append(c)
                    }
                    '{', '[' -> {
                        out.append(c)
                        val nextNonWs = nextNonWhitespace(src, i + 1)
                        if (nextNonWs != '}' && nextNonWs != ']') {
                            depth++
                            out.append('\n').append(unit.repeat(depth))
                        }
                    }
                    '}', ']' -> {
                        if (out.isNotEmpty() && out.last() != '{' && out.last() != '[') {
                            depth = (depth - 1).coerceAtLeast(0)
                            val trimmedLen = trimTrailingSpaces(out)
                            out.setLength(trimmedLen)
                            if (out.isNotEmpty() && out.last() != '\n') out.append('\n')
                            out.append(unit.repeat(depth))
                        }
                        out.append(c)
                    }
                    ',' -> {
                        out.append(c).append('\n').append(unit.repeat(depth))
                    }
                    ':' -> {
                        out.append(": ")
                    }
                    ' ', '\t', '\n' -> Unit
                    else -> out.append(c)
                }
            }
            i++
        }
        return out.toString().trim()
    }

    private fun formatBraceLanguage(src: String, indentSpaces: Int): String {
        val unit = " ".repeat(indentSpaces)
        var depth = 0
        val out = mutableListOf<String>()
        for (rawLine in src.lines()) {
            val trimmed = rawLine.trim()
            if (trimmed.isEmpty()) {
                if (out.isNotEmpty() && out.last().isNotEmpty()) out.add("")
                continue
            }
            val startsWithClose = trimmed.startsWith("}") || trimmed.startsWith("]")
            if (startsWithClose && depth > 0) depth--
            out.add(unit.repeat(depth) + trimmed)
            val delta = countBraceDelta(trimmed)
            depth = (depth + delta + if (startsWithClose) 1 else 0).coerceAtLeast(0)
        }
        return out.joinToString("\n").trimEnd()
    }

    private fun formatMarkup(src: String, indentSpaces: Int): String {
        val unit = " ".repeat(indentSpaces)
        val tokens = Regex("(<[^>]+>|[^<]+)").findAll(src).map { it.value }.toList()
        val voidTags = setOf("meta", "link", "br", "hr", "img", "input", "area", "base", "col", "embed", "param", "source", "track", "wbr")
        var depth = 0
        val out = mutableListOf<String>()
        for (tok in tokens) {
            val t = tok.trim()
            if (t.isEmpty()) continue
            if (t.startsWith("</")) {
                depth = (depth - 1).coerceAtLeast(0)
                out.add(unit.repeat(depth) + t)
            } else if (t.startsWith("<!--") || t.startsWith("<!") || t.startsWith("<?")) {
                out.add(unit.repeat(depth) + t)
            } else if (t.startsWith("<")) {
                val tagName = t.removePrefix("<").takeWhile { it.isLetterOrDigit() }.lowercase()
                val selfClosing = t.endsWith("/>") || tagName in voidTags
                out.add(unit.repeat(depth) + t)
                if (!selfClosing) depth++
            } else {
                out.add(unit.repeat(depth) + t)
            }
        }
        return out.joinToString("\n").trimEnd()
    }

    private fun formatPython(src: String, indentSpaces: Int): String {
        val unit = " ".repeat(indentSpaces.coerceAtLeast(4))
        var depth = 0
        val out = mutableListOf<String>()
        val dedentKeywords = listOf("else:", "elif ", "except", "finally:")
        for (rawLine in src.lines()) {
            val trimmed = rawLine.trim()
            if (trimmed.isEmpty()) {
                if (out.isNotEmpty() && out.last().isNotEmpty()) out.add("")
                continue
            }
            if (dedentKeywords.any { trimmed.startsWith(it) } && depth > 0) {
                depth--
            }
            out.add(unit.repeat(depth) + trimmed)
            val codeOnly = trimmed.substringBefore('#').trimEnd()
            if (codeOnly.endsWith(":")) {
                depth++
            }
        }
        return out.joinToString("\n").trimEnd()
    }

    private fun countBraceDelta(line: String): Int {
        var delta = 0
        var inStr: Char? = null
        var escape = false
        for (c in line) {
            if (inStr != null) {
                if (escape) escape = false
                else if (c == '\\') escape = true
                else if (c == inStr) inStr = null
            } else {
                when (c) {
                    '"', '\'' -> inStr = c
                    '{', '[' -> delta++
                    '}', ']' -> delta--
                }
            }
        }
        return delta
    }

    private fun nextNonWhitespace(src: String, start: Int): Char? {
        for (i in start until src.length) {
            val c = src[i]
            if (!c.isWhitespace()) return c
        }
        return null
    }

    private fun trimTrailingSpaces(sb: StringBuilder): Int {
        var len = sb.length
        while (len > 0 && (sb[len - 1] == ' ' || sb[len - 1] == '\t')) len--
        return len
    }
}
