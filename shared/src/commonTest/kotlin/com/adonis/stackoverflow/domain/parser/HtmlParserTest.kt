package com.adonis.stackoverflow.domain.parser

import com.adonis.stackoverflow.domain.model.ContentBlock
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class HtmlParserTest {

    @Test
    fun `parse returns empty list for null input`() {
        val result = HtmlParser.parse(null)
        assertTrue(result.isEmpty())
    }

    @Test
    fun `parse returns empty list for blank input`() {
        val result = HtmlParser.parse("   ")
        assertTrue(result.isEmpty())
    }

    @Test
    fun `parse extracts code block from pre tag`() {
        val html = "<pre><code>val x = 1</code></pre>"
        val result = HtmlParser.parse(html)

        assertEquals(1, result.size)
        assertTrue(result[0] is ContentBlock.Code)
        assertEquals("val x = 1", (result[0] as ContentBlock.Code).code)
    }

    @Test
    fun `parse image wrapped in a link produces an image and no empty paragraph`() {
        val html = """<a href="https://stackoverflow.com"><img src="https://i.stack.imgur.com/a.png" alt="diagram"></a>"""
        val result = HtmlParser.parse(html)

        assertEquals(1, result.size)
        val image = result[0] as ContentBlock.Image
        assertEquals("https://i.stack.imgur.com/a.png", image.src)
        assertEquals("diagram", image.alt)
    }

    @Test
    fun `parse extracts paragraph from p tag`() {
        val html = "<p>Hello world</p>"
        val result = HtmlParser.parse(html)

        assertEquals(1, result.size)
        assertTrue(result[0] is ContentBlock.Paragraph)
        assertEquals("Hello world", (result[0] as ContentBlock.Paragraph).text)
    }

    @Test
    fun `parse handles mixed content with code and paragraphs`() {
        val html = """
            <p>Here is some text</p>
            <pre><code>fun main() {
    println("Hello")
}</code></pre>
            <p>More text after code</p>
        """.trimIndent()

        val result = HtmlParser.parse(html)

        assertEquals(3, result.size)
        assertTrue(result[0] is ContentBlock.Paragraph)
        assertTrue(result[1] is ContentBlock.Code)
        assertTrue(result[2] is ContentBlock.Paragraph)
    }

    @Test
    fun `parse strips script tags completely`() {
        val html = "<p>Safe content</p><script>alert('xss')</script><p>More safe content</p>"
        val result = HtmlParser.parse(html)

        val allText = result.filterIsInstance<ContentBlock.Paragraph>()
            .joinToString(" ") { it.text }

        assertTrue(allText.contains("Safe content"))
        assertTrue(!allText.contains("alert"))
        assertTrue(!allText.contains("script"))
    }

    @Test
    fun `parse decodes HTML entities correctly`() {
        val html = "<p>It&#39;s a test with &quot;quotes&quot; &amp; ampersand</p>"
        val result = HtmlParser.parse(html)

        assertEquals(1, result.size)
        assertTrue(result[0] is ContentBlock.Paragraph)
        assertEquals("It's a test with \"quotes\" & ampersand", (result[0] as ContentBlock.Paragraph).text)
    }

    @Test
    fun `parse handles malformed HTML gracefully`() {
        val html = "<p>Unclosed paragraph<div>Nested content</p></div>"
        val result = HtmlParser.parse(html)

        assertTrue(result.isNotEmpty())
        assertTrue(result.all { it is ContentBlock.Paragraph || it is ContentBlock.Code })
    }

    @Test
    fun `parse preserves code block content literally`() {
        val html = "<pre><code>&lt;html&gt;\n  &lt;body&gt;test&lt;/body&gt;\n&lt;/html&gt;</code></pre>"
        val result = HtmlParser.parse(html)

        assertEquals(1, result.size)
        assertTrue(result[0] is ContentBlock.Code)
        val code = (result[0] as ContentBlock.Code).code
        assertTrue(code.contains("<html>"))
        assertTrue(code.contains("<body>"))
    }

    @Test
    fun `decodeEntities handles common Stack Overflow entities`() {
        val input = "What&#39;s the difference between &quot;let&quot; and &quot;const&quot;?"
        val result = HtmlParser.decodeEntities(input)

        assertEquals("What's the difference between \"let\" and \"const\"?", result)
    }

    @Test
    fun `toPlainText converts blocks to readable text`() {
        val blocks = listOf(
            ContentBlock.Paragraph("First paragraph"),
            ContentBlock.Code("val x = 1"),
            ContentBlock.Paragraph("Second paragraph")
        )

        val result = HtmlParser.toPlainText(blocks)

        assertTrue(result.contains("First paragraph"))
        assertTrue(result.contains("val x = 1"))
        assertTrue(result.contains("Second paragraph"))
    }

    @Test
    fun `parse handles empty body gracefully`() {
        val result = HtmlParser.parse("")
        assertTrue(result.isEmpty())
    }

    @Test
    fun `parse strips iframe tags`() {
        val html = "<p>Content</p><iframe src='malicious.com'></iframe><p>More content</p>"
        val result = HtmlParser.parse(html)

        val allText = result.filterIsInstance<ContentBlock.Paragraph>()
            .joinToString(" ") { it.text }

        assertTrue(!allText.contains("iframe"))
        assertTrue(!allText.contains("malicious"))
    }

    @Test
    fun `decodeEntities handles numeric entities outside ASCII range`() {
        val result = HtmlParser.decodeEntities("caf&#233;")
        assertEquals("café", result)
        
        val result2 = HtmlParser.decodeEntities("&#215;")
        assertEquals("×", result2)
        
        val result3 = HtmlParser.decodeEntities("&#8212;")
        assertEquals("—", result3)
    }
}
