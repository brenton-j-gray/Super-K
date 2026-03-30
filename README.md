# Super K

A Markdown to HTML converter written in Kotlin.

## Features

- Headings (h1–h6)
- **Bold**, *italic*, and ***bold italic***
- `Inline code` and fenced code blocks with language annotations
- Unordered and ordered lists
- Blockquotes
- Links and images
- Horizontal rules
- Clean, self-contained HTML output with embedded CSS

## Requirements

- JDK 22
- Gradle (wrapper included)

## Usage

```bash
./gradlew run --args="<input.md> [output.html]"
```

If no output path is given, the HTML file is written next to the input file with the same name.

**Examples:**

```bash
./gradlew run --args="README.md"
./gradlew run --args="docs/notes.md docs/notes.html"
```

## Build

```bash
./gradlew build
```

The runnable JAR is output to `build/libs/`.

## Project Structure

```
src/
  main/kotlin/superk/
    Main.kt            # Entry point and file I/O
    MarkdownParser.kt  # Markdown -> HTML body
    HtmlRenderer.kt    # Wraps body in full HTML page with CSS
  test/kotlin/superk/
    MarkdownParserTest.kt
```
