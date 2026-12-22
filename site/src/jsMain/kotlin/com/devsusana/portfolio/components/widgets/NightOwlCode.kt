package com.devsusana.portfolio.components.widgets

import androidx.compose.runtime.Composable
import com.devsusana.portfolio.styles.SitePalette
import org.jetbrains.compose.web.dom.Code
import org.jetbrains.compose.web.dom.Pre
import org.jetbrains.compose.web.dom.Span
import org.jetbrains.compose.web.dom.Text

private val NIGHT_OWL_KEYWORDS = setOf(
    "abstract", "actual", "and", "as", "async", "await", "break", "by", "catch", "class",
    "companion", "const", "constructor", "continue", "data", "def", "default", "do", "elif",
    "else", "enum", "except", "expect", "export", "extends", "finally", "for", "from", "fun",
    "if", "implements", "import", "in", "init", "inline", "interface", "internal", "is",
    "lambda", "lateinit", "let", "not", "object", "open", "operator", "or", "out", "override",
    "package", "pass", "private", "protected", "public", "raise", "reified", "return", "sealed",
    "suspend", "this", "throw", "try", "typealias", "val", "var", "vararg", "when", "while",
    "with", "yield", "SELECT", "FROM", "WHERE", "INSERT", "UPDATE", "DELETE", "CREATE", "TABLE"
)

private val NIGHT_OWL_CONSTANTS = setOf(
    "true", "false", "null", "True", "False", "None", "Unit", "Nothing"
)

private data class CodeToken(val text: String, val color: String, val italic: Boolean = false)

/**
 * Lightweight Night Owl syntax highlighter for Kotlin, Python, SQL, Bash, and config snippets.
 */
@Composable
fun NightOwlCode(
    code: String,
    fontSize: String = "0.85rem",
    lineHeight: String = "1.6",
    wrap: Boolean = false
) {
    val tokens = tokenizeNightOwl(code)

    Pre(attrs = {
        style {
            property("margin", "0")
            property("padding", "0")
            property("box-sizing", "border-box")
            property("width", "100%")
            property("font-family", SitePalette.FONT_MONO)
            property("font-size", fontSize)
            property("line-height", lineHeight)
            property("color", "#D6DEEB")
            if (wrap) {
                property("white-space", "pre-wrap")
                property("word-break", "break-word")
                property("overflow-wrap", "anywhere")
            }
        }
    }) {
        Code {
            tokens.forEach { token ->
                if (token.color == "#D6DEEB" && !token.italic) {
                    Text(token.text)
                } else {
                    Span(attrs = {
                        style {
                            property("color", token.color)
                            if (token.italic) {
                                property("font-style", "italic")
                            }
                        }
                    }) {
                        Text(token.text)
                    }
                }
            }
        }
    }
}

private fun tokenizeNightOwl(code: String): List<CodeToken> {
    val tokens = mutableListOf<CodeToken>()
    val n = code.length
    var i = 0

    while (i < n) {
        val c = code[i]

        // Line comments: // or #
        if ((c == '/' && i + 1 < n && code[i + 1] == '/') || c == '#') {
            val end = code.indexOf('\n', i).let { if (it == -1) n else it }
            tokens.add(CodeToken(code.substring(i, end), "#637777", italic = true))
            i = end
            continue
        }

        // Block comments: /* ... */
        if (c == '/' && i + 1 < n && code[i + 1] == '*') {
            val end = code.indexOf("*/", i + 2).let { if (it == -1) n else it + 2 }
            tokens.add(CodeToken(code.substring(i, end), "#637777", italic = true))
            i = end
            continue
        }

        // Strings: "..." or '...'
        if (c == '"' || c == '\'') {
            val quote = c
            var j = i + 1
            while (j < n) {
                if (code[j] == '\\' && j + 1 < n) {
                    j += 2
                } else if (code[j] == quote) {
                    j++
                    break
                } else if (code[j] == '\n') {
                    break
                } else {
                    j++
                }
            }
            tokens.add(CodeToken(code.substring(i, j), "#ECC48D"))
            i = j
            continue
        }

        // Annotations: @Identifier
        if (c == '@' && i + 1 < n && (code[i + 1].isLetter() || code[i + 1] == '_')) {
            var j = i + 1
            while (j < n && (code[j].isLetterOrDigit() || code[j] == '_')) j++
            tokens.add(CodeToken(code.substring(i, j), "#FFCB8B"))
            i = j
            continue
        }

        // Numbers
        if (c.isDigit()) {
            var j = i + 1
            while (j < n && (code[j].isDigit() || code[j] == '.' || code[j] == '_' || code[j] == 'L' || code[j] == 'f')) j++
            tokens.add(CodeToken(code.substring(i, j), "#F78C6C"))
            i = j
            continue
        }

        // Identifiers & Keywords
        if (c.isLetter() || c == '_') {
            var j = i + 1
            while (j < n && (code[j].isLetterOrDigit() || code[j] == '_')) j++
            val word = code.substring(i, j)
            val isCall = j < n && code[j] == '('

            val color = when {
                word in NIGHT_OWL_KEYWORDS -> "#C792EA"
                word in NIGHT_OWL_CONSTANTS -> "#FF5874"
                isCall && word[0].isLowerCase() -> "#82AAFF"
                word[0].isUpperCase() -> "#FFCB8B"
                else -> "#D6DEEB"
            }
            tokens.add(CodeToken(word, color))
            i = j
            continue
        }

        // Operators & Punctuation
        if (c in "={}()[],.:->+-*/<>!&|?") {
            var j = i + 1
            while (j < n && code[j] in "={}()[],.:->+-*/<>!&|?") j++
            tokens.add(CodeToken(code.substring(i, j), "#7FDBCA"))
            i = j
            continue
        }

        // Whitespace & other characters
        var j = i + 1
        while (j < n && code[j].isWhitespace()) j++
        tokens.add(CodeToken(code.substring(i, j), "#D6DEEB"))
        i = j
    }

    return tokens
}
