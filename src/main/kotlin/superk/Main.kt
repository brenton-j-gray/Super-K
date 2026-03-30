package superk

import java.io.File

fun main(args: Array<String>) {
    when {
        args.isEmpty() -> printUsage()
        args[0] == "--help" || args[0] == "-h" -> printUsage()
        else -> convertFile(args[0], args.getOrNull(1))
    }
}

fun convertFile(inputPath: String, outputPath: String?) {
    val input = File(inputPath)
    if (!input.exists()) {
        System.err.println("Error: file not found: $inputPath")
        return
    }

    val markdown = input.readText()
    val html = MarkdownParser.parse(markdown)
    val title = markdown.lines().firstOrNull { it.startsWith("# ") }?.removePrefix("# ")?.trim()
        ?: input.nameWithoutExtension
    val wrapped = HtmlRenderer.wrap(html, title)

    val out = outputPath?.let { File(it) } ?: File(input.parent, "${input.nameWithoutExtension}.html")
    out.writeText(wrapped)
    println("Converted: ${input.name} -> ${out.name}")
}

fun printUsage() {
    println("""
        Super K — Markdown to HTML Converter

        Usage:
          ./gradlew run --args="<input.md> [output.html]"

        Examples:
          ./gradlew run --args="README.md"
          ./gradlew run --args="docs/notes.md docs/notes.html"

        Supported Markdown:
          # Headings (h1–h6)
          **bold**, *italic*, ***bold italic***
          `inline code`, code blocks (```)
          - Unordered lists, 1. Ordered lists
          > Blockquotes
          [links](url), ![images](url)
          --- Horizontal rules
    """.trimIndent())
}
