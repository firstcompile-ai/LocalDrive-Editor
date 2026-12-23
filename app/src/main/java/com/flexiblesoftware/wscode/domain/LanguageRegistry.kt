package com.flexiblesoftware.wscode.domain

import java.util.Locale

data class LanguageSpec(
    val id: String,
    val displayName: String,
    val extensions: Set<String>,
    val keywords: Set<String>,
    val lineComment: String?,
    val blockCommentStart: String?,
    val blockCommentEnd: String?
)

object LanguageRegistry {

    val PLAIN = LanguageSpec(
        id = "text",
        displayName = "Plain Text",
        extensions = setOf("txt", "log", "env", "ini", "cfg"),
        keywords = emptySet(),
        lineComment = null,
        blockCommentStart = null,
        blockCommentEnd = null
    )

    val LANGUAGES: List<LanguageSpec> = listOf(
        LanguageSpec(
            id = "python",
            displayName = "Python",
            extensions = setOf("py", "pyw"),
            keywords = setOf(
                "and", "as", "assert", "async", "await", "break", "class", "continue",
                "def", "del", "elif", "else", "except", "False", "finally", "for", "from",
                "global", "if", "import", "in", "is", "lambda", "None", "nonlocal", "not",
                "or", "pass", "raise", "return", "True", "try", "while", "with", "yield",
                "print", "len", "range", "str", "int", "float", "list", "dict", "set", "self"
            ),
            lineComment = "#",
            blockCommentStart = null,
            blockCommentEnd = null
        ),
        LanguageSpec(
            id = "java",
            displayName = "Java",
            extensions = setOf("java"),
            keywords = setOf(
                "abstract", "boolean", "break", "byte", "case", "catch", "char", "class",
                "const", "continue", "default", "do", "double", "else", "enum", "extends",
                "final", "finally", "float", "for", "if", "implements", "import", "instanceof",
                "int", "interface", "long", "new", "null", "package", "private", "protected",
                "public", "return", "short", "static", "super", "switch", "this", "throw",
                "throws", "try", "void", "while", "true", "false", "String", "System", "var"
            ),
            lineComment = "//",
            blockCommentStart = "/*",
            blockCommentEnd = "*/"
        ),
        LanguageSpec(
            id = "kotlin",
            displayName = "Kotlin",
            extensions = setOf("kt", "kts"),
            keywords = setOf(
                "abstract", "annotation", "as", "break", "by", "catch", "class", "companion",
                "const", "constructor", "continue", "data", "do", "else", "enum", "false",
                "finally", "for", "fun", "if", "import", "in", "init", "interface", "internal",
                "is", "lateinit", "null", "object", "open", "out", "override", "package",
                "private", "protected", "public", "return", "sealed", "super", "suspend",
                "this", "throw", "true", "try", "typealias", "val", "var", "when", "while"
            ),
            lineComment = "//",
            blockCommentStart = "/*",
            blockCommentEnd = "*/"
        ),
        LanguageSpec(
            id = "cpp",
            displayName = "C / C++",
            extensions = setOf("c", "h", "cpp", "hpp", "cc", "cxx"),
            keywords = setOf(
                "auto", "bool", "break", "case", "catch", "char", "class", "const", "continue",
                "default", "delete", "do", "double", "else", "enum", "extern", "false", "float",
                "for", "if", "include", "inline", "int", "long", "namespace", "new", "nullptr",
                "operator", "private", "protected", "public", "return", "short", "signed",
                "sizeof", "static", "struct", "switch", "template", "this", "throw", "true",
                "try", "typedef", "typename", "unsigned", "using", "virtual", "void", "while",
                "std", "cout", "cin", "string", "vector"
            ),
            lineComment = "//",
            blockCommentStart = "/*",
            blockCommentEnd = "*/"
        ),
        LanguageSpec(
            id = "javascript",
            displayName = "JavaScript / JSX",
            extensions = setOf("js", "jsx", "mjs", "cjs", "ts", "tsx"),
            keywords = setOf(
                "async", "await", "break", "case", "catch", "class", "const", "continue",
                "debugger", "default", "delete", "do", "else", "export", "extends", "false",
                "finally", "for", "from", "function", "if", "import", "in", "instanceof",
                "let", "new", "null", "of", "return", "static", "super", "switch", "this",
                "throw", "true", "try", "typeof", "undefined", "var", "void", "while", "yield",
                "console", "window", "document", "Promise", "interface", "type"
            ),
            lineComment = "//",
            blockCommentStart = "/*",
            blockCommentEnd = "*/"
        ),
        LanguageSpec(
            id = "html",
            displayName = "HTML",
            extensions = setOf("html", "htm", "xhtml"),
            keywords = setOf(
                "html", "head", "body", "title", "meta", "link", "script", "style", "div",
                "span", "header", "footer", "main", "nav", "section", "article", "h1", "h2",
                "h3", "p", "a", "img", "ul", "ol", "li", "button", "input", "form", "label",
                "table", "tr", "td", "th", "class", "id", "href", "src", "type", "value"
            ),
            lineComment = null,
            blockCommentStart = "<!--",
            blockCommentEnd = "-->"
        ),
        LanguageSpec(
            id = "css",
            displayName = "CSS",
            extensions = setOf("css", "scss", "less"),
            keywords = setOf(
                "color", "background", "background-color", "border", "margin", "padding",
                "display", "flex", "grid", "position", "width", "height", "font-size",
                "font-family", "font-weight", "text-align", "align-items", "justify-content",
                "gap", "radius", "border-radius", "overflow", "opacity", "transition", "media",
                "import", "var", "calc", "important", "none", "auto", "solid", "center"
            ),
            lineComment = null,
            blockCommentStart = "/*",
            blockCommentEnd = "*/"
        ),
        LanguageSpec(
            id = "json",
            displayName = "JSON",
            extensions = setOf("json"),
            keywords = setOf("true", "false", "null"),
            lineComment = null,
            blockCommentStart = null,
            blockCommentEnd = null
        ),
        LanguageSpec(
            id = "xml",
            displayName = "XML",
            extensions = setOf("xml", "svg", "gradle"),
            keywords = setOf("version", "encoding", "xmlns", "android", "true", "false"),
            lineComment = null,
            blockCommentStart = "<!--",
            blockCommentEnd = "-->"
        ),
        LanguageSpec(
            id = "markdown",
            displayName = "Markdown",
            extensions = setOf("md", "markdown"),
            keywords = emptySet(),
            lineComment = null,
            blockCommentStart = null,
            blockCommentEnd = null
        ),
        LanguageSpec(
            id = "sql",
            displayName = "SQL",
            extensions = setOf("sql"),
            keywords = setOf(
                "SELECT", "FROM", "WHERE", "INSERT", "INTO", "VALUES", "UPDATE", "SET",
                "DELETE", "CREATE", "TABLE", "DROP", "ALTER", "JOIN", "INNER", "LEFT",
                "RIGHT", "ON", "GROUP", "BY", "ORDER", "ASC", "DESC", "LIMIT", "AS",
                "AND", "OR", "NOT", "NULL", "PRIMARY", "KEY", "INTEGER", "TEXT", "REAL"
            ),
            lineComment = "--",
            blockCommentStart = "/*",
            blockCommentEnd = "*/"
        ),
        PLAIN
    )

    fun detectByFileName(fileName: String): LanguageSpec {
        val ext = fileName.substringAfterLast('.', "").lowercase(Locale.US)
        if (ext.isEmpty()) return PLAIN
        return LANGUAGES.firstOrNull { ext in it.extensions } ?: PLAIN
    }

    fun findById(id: String): LanguageSpec {
        return LANGUAGES.firstOrNull { it.id == id } ?: PLAIN
    }
}
