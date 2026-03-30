package superk

object MarkdownParser {

    fun parse(markdown: String): String {
        val lines = markdown.lines()
        val sb = StringBuilder()
        var i = 0

        while (i < lines.size) {
            val line = lines[i]

            when {
                // Fenced code block
                line.trimStart().startsWith("```") -> {
                    val lang = line.trimStart().removePrefix("```").trim()
                    val langAttr = if (lang.isNotEmpty()) " class=\"language-$lang\"" else ""
                    i++
                    val codeLines = mutableListOf<String>()
                    while (i < lines.size && !lines[i].trimStart().startsWith("```")) {
                        codeLines.add(escapeHtml(lines[i]))
                        i++
                    }
                    sb.appendLine("<pre><code$langAttr>${codeLines.joinToString("\n")}</code></pre>")
                    i++ // skip closing ```
                }

                // Horizontal rule
                line.matches(Regex("^(---|___|\\.\\.\\.)(\\s*)$")) || line.matches(Regex("^\\*{3,}\\s*$")) -> {
                    sb.appendLine("<hr>")
                    i++
                }

                // Heading
                line.startsWith("#") -> {
                    val level = line.takeWhile { it == '#' }.length.coerceAtMost(6)
                    val text = line.drop(level).trim()
                    sb.appendLine("<h$level>${inlineFormat(text)}</h$level>")
                    i++
                }

                // Blockquote
                line.startsWith(">") -> {
                    val quoteLines = mutableListOf<String>()
                    while (i < lines.size && lines[i].startsWith(">")) {
                        quoteLines.add(lines[i].removePrefix(">").trim())
                        i++
                    }
                    val content = quoteLines.joinToString("<br>")
                    sb.appendLine("<blockquote><p>${inlineFormat(content)}</p></blockquote>")
                }

                // Unordered list
                line.matches(Regex("^[\\-*+] .+")) -> {
                    sb.appendLine("<ul>")
                    while (i < lines.size && lines[i].matches(Regex("^[\\-*+] .+"))) {
                        val text = lines[i].substring(2)
                        sb.appendLine("  <li>${inlineFormat(text)}</li>")
                        i++
                    }
                    sb.appendLine("</ul>")
                }

                // Ordered list
                line.matches(Regex("^\\d+\\. .+")) -> {
                    sb.appendLine("<ol>")
                    while (i < lines.size && lines[i].matches(Regex("^\\d+\\. .+"))) {
                        val text = lines[i].substringAfter(". ")
                        sb.appendLine("  <li>${inlineFormat(text)}</li>")
                        i++
                    }
                    sb.appendLine("</ol>")
                }

                // Blank line — paragraph break
                line.isBlank() -> i++

                // Paragraph
                else -> {
                    val paragraphLines = mutableListOf<String>()
                    while (i < lines.size && lines[i].isNotBlank()
                        && !lines[i].startsWith("#")
                        && !lines[i].startsWith(">")
                        && !lines[i].matches(Regex("^[\\-*+] .+"))
                        && !lines[i].matches(Regex("^\\d+\\. .+"))
                        && !lines[i].trimStart().startsWith("```")
                    ) {
                        paragraphLines.add(lines[i])
                        i++
                    }
                    sb.appendLine("<p>${inlineFormat(paragraphLines.joinToString(" "))}</p>")
                }
            }
        }

        return sb.toString()
    }

    fun inlineFormat(text: String): String {
        var result = text

        // Images before links (same syntax prefix)
        result = result.replace(Regex("!\\[([^]]*)]\\(([^)]+)\\)")) {
            val alt = it.groupValues[1]
            val src = it.groupValues[2]
            "<img src=\"$src\" alt=\"$alt\">"
        }

        // Links
        result = result.replace(Regex("\\[([^]]+)]\\(([^)]+)\\)")) {
            val label = it.groupValues[1]
            val href = it.groupValues[2]
            "<a href=\"$href\">$label</a>"
        }

        // Bold italic
        result = result.replace(Regex("\\*{3}(.+?)\\*{3}")) { "<strong><em>${it.groupValues[1]}</em></strong>" }

        // Bold
        result = result.replace(Regex("\\*{2}(.+?)\\*{2}")) { "<strong>${it.groupValues[1]}</strong>" }
        result = result.replace(Regex("__(.+?)__")) { "<strong>${it.groupValues[1]}</strong>" }

        // Italic
        result = result.replace(Regex("\\*(.+?)\\*")) { "<em>${it.groupValues[1]}</em>" }
        result = result.replace(Regex("_(.+?)_")) { "<em>${it.groupValues[1]}</em>" }

        // Inline code
        result = result.replace(Regex("`(.+?)`")) { "<code>${escapeHtml(it.groupValues[1])}</code>" }

        return result
    }

    fun escapeHtml(text: String): String =
        text.replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
}
