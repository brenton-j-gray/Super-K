package superk

import kotlin.test.Test
import kotlin.test.assertContains

class MarkdownParserTest {

    @Test fun `heading h1`() {
        assertContains(MarkdownParser.parse("# Hello"), "<h1>Hello</h1>")
    }

    @Test fun `heading h3`() {
        assertContains(MarkdownParser.parse("### Sub"), "<h3>Sub</h3>")
    }

    @Test fun `bold with asterisks`() {
        assertContains(MarkdownParser.inlineFormat("**bold**"), "<strong>bold</strong>")
    }

    @Test fun `italic with asterisk`() {
        assertContains(MarkdownParser.inlineFormat("*italic*"), "<em>italic</em>")
    }

    @Test fun `bold italic`() {
        assertContains(MarkdownParser.inlineFormat("***both***"), "<strong><em>both</em></strong>")
    }

    @Test fun `inline code`() {
        assertContains(MarkdownParser.inlineFormat("`code`"), "<code>code</code>")
    }

    @Test fun `link`() {
        assertContains(MarkdownParser.inlineFormat("[text](https://example.com)"), "<a href=\"https://example.com\">text</a>")
    }

    @Test fun `image`() {
        assertContains(MarkdownParser.inlineFormat("![alt](img.png)"), "<img src=\"img.png\" alt=\"alt\">")
    }

    @Test fun `unordered list`() {
        val html = MarkdownParser.parse("- one\n- two")
        assertContains(html, "<ul>")
        assertContains(html, "<li>one</li>")
        assertContains(html, "<li>two</li>")
    }

    @Test fun `ordered list`() {
        val html = MarkdownParser.parse("1. first\n2. second")
        assertContains(html, "<ol>")
        assertContains(html, "<li>first</li>")
    }

    @Test fun `blockquote`() {
        assertContains(MarkdownParser.parse("> quote"), "<blockquote>")
    }

    @Test fun `code block`() {
        val html = MarkdownParser.parse("```kotlin\nval x = 1\n```")
        assertContains(html, "<pre><code class=\"language-kotlin\">")
    }

    @Test fun `horizontal rule`() {
        assertContains(MarkdownParser.parse("---"), "<hr>")
    }

    @Test fun `paragraph`() {
        assertContains(MarkdownParser.parse("Hello world"), "<p>Hello world</p>")
    }

    @Test fun `html escaping in code block`() {
        val html = MarkdownParser.parse("```\n<div>\n```")
        assertContains(html, "&lt;div&gt;")
    }
}
