package com.adonis.stackoverflow.domain.parser

import com.adonis.stackoverflow.domain.model.ContentBlock

object HtmlParser {

    private val ALLOWED_BLOCK_TAGS = setOf("p", "div", "br", "pre", "code", "blockquote", "li")

    fun parse(html: String?): List<ContentBlock> {
        if (html.isNullOrBlank()) return emptyList()

        val blocks = mutableListOf<ContentBlock>()
        var remaining = html.trim()

        while (remaining.isNotBlank()) {
            val preStart = remaining.indexOf("<pre", ignoreCase = true)
            val codeStart = remaining.indexOf("<code", ignoreCase = true)

            val codeBlockStart = when {
                preStart >= 0 && (codeStart < 0 || preStart <= codeStart) -> preStart
                codeStart >= 0 && preStart < 0 -> codeStart
                codeStart >= 0 && !isInsidePre(remaining, codeStart) -> codeStart
                else -> -1
            }

            if (codeBlockStart > 0) {
                val beforeCode = remaining.substring(0, codeBlockStart)
                addParagraphIfNotEmpty(blocks, beforeCode)
            }

            if (codeBlockStart >= 0) {
                val isPre = remaining.substring(codeBlockStart).startsWith("<pre", ignoreCase = true)
                val tagName = if (isPre) "pre" else "code"
                val (content, rest) = extractTagContent(remaining.substring(codeBlockStart), tagName)

                val codeText = if (isPre) {
                    extractCodeFromPre(content)
                } else {
                    decodeEntities(stripTags(content))
                }

                if (codeText.isNotBlank()) {
                    blocks.add(ContentBlock.Code(codeText))
                }
                remaining = rest
            } else {
                addParagraphIfNotEmpty(blocks, remaining)
                break
            }
        }

        return blocks.filter { block ->
            when (block) {
                is ContentBlock.Paragraph -> block.text.isNotBlank()
                is ContentBlock.Code -> block.code.isNotBlank()
            }
        }
    }

    private fun isInsidePre(html: String, position: Int): Boolean {
        val beforePosition = html.substring(0, position)
        val preOpens = Regex("<pre", RegexOption.IGNORE_CASE).findAll(beforePosition).count()
        val preCloses = Regex("</pre>", RegexOption.IGNORE_CASE).findAll(beforePosition).count()
        return preOpens > preCloses
    }

    private fun addParagraphIfNotEmpty(blocks: MutableList<ContentBlock>, html: String) {
        val text = sanitizeToText(html)
        if (text.isNotBlank()) {
            blocks.add(ContentBlock.Paragraph(text))
        }
    }

    private fun sanitizeToText(html: String): String {
        var result = html
        result = result.replace(Regex("<script[^>]*>.*?</script>", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)), "")
        result = result.replace(Regex("<style[^>]*>.*?</style>", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)), "")
        result = result.replace(Regex("<iframe[^>]*>.*?</iframe>", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)), "")
        result = result.replace(Regex("<object[^>]*>.*?</object>", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)), "")
        result = result.replace(Regex("<embed[^>]*>", RegexOption.IGNORE_CASE), "")
        result = result.replace(Regex("</?(?:p|div|br|li|ul|ol|blockquote|h[1-6])[^>]*>", RegexOption.IGNORE_CASE), "\n")
        result = result.replace(Regex("<[^>]*>"), "")
        result = decodeEntities(result)
        result = result.replace(Regex("[ \\t]+"), " ")
        result = result.replace(Regex("\\n[ \\t]+"), "\n")
        result = result.replace(Regex("[ \\t]+\\n"), "\n")
        result = result.replace(Regex("\\n{3,}"), "\n\n")
        return result.trim()
    }

    private fun extractCodeFromPre(preContent: String): String {
        val codeMatch = Regex("<code[^>]*>(.*?)</code>", setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE))
            .find(preContent)
        val rawCode = codeMatch?.groupValues?.get(1) ?: preContent
        return decodeEntities(stripTags(rawCode)).trim()
    }

    private fun extractTagContent(html: String, tagName: String): Pair<String, String> {
        val openTagRegex = Regex("<$tagName(?:\\s[^>]*)?>", RegexOption.IGNORE_CASE)
        val openMatch = openTagRegex.find(html) ?: return "" to html

        val contentStart = openMatch.range.last + 1
        val closeTag = "</$tagName>"

        var depth = 1
        var pos = contentStart

        while (pos < html.length && depth > 0) {
            val nextOpen = html.indexOf("<$tagName", pos, ignoreCase = true)
            val nextClose = html.indexOf(closeTag, pos, ignoreCase = true)

            when {
                nextClose == -1 -> break
                nextOpen != -1 && nextOpen < nextClose -> {
                    depth++
                    pos = nextOpen + tagName.length + 1
                }
                else -> {
                    depth--
                    if (depth == 0) {
                        return html.substring(contentStart, nextClose) to html.substring(nextClose + closeTag.length)
                    }
                    pos = nextClose + closeTag.length
                }
            }
        }

        return html.substring(contentStart) to ""
    }

    private fun stripTags(html: String): String {
        return html.replace(Regex("<[^>]*>"), "")
    }

    fun toPlainText(blocks: List<ContentBlock>): String {
        return blocks.joinToString("\n\n") { block ->
            when (block) {
                is ContentBlock.Paragraph -> block.text
                is ContentBlock.Code -> block.code
            }
        }
    }

    fun decodeEntities(text: String): String {
        return text
            .replace("&amp;", "&")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .replace("&apos;", "'")
            .replace("&#x27;", "'")
            .replace("&#x2F;", "/")
            .replace("&nbsp;", " ")
            .replace("&#xA;", "\n")
            .replace("&#10;", "\n")
            .replace("&#13;", "")
            .replace(Regex("&#(\\d+);")) { match ->
                val code = match.groupValues[1].toIntOrNull()
                if (code != null && code in 32..126) code.toChar().toString() else ""
            }
            .replace(Regex("&#x([0-9A-Fa-f]+);", RegexOption.IGNORE_CASE)) { match ->
                val code = match.groupValues[1].toIntOrNull(16)
                if (code != null && code in 32..126) code.toChar().toString() else ""
            }
    }
}
