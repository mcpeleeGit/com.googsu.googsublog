package com.googsu.googsublog.ui.detail

import org.jsoup.Jsoup
import org.jsoup.nodes.Element

sealed interface ArticleBlock {
    data class Heading(val text: String, val level: Int) : ArticleBlock
    data class Paragraph(val text: String) : ArticleBlock
    data class Image(val url: String) : ArticleBlock
    data class BulletList(val items: List<String>) : ArticleBlock
    data class CodeBlock(val text: String) : ArticleBlock
}

fun parseArticleContent(html: String): List<ArticleBlock> {
    val document = Jsoup.parseBodyFragment(html)
    val blocks = mutableListOf<ArticleBlock>()
    document.body().children().forEach { element ->
        appendArticleBlock(element, blocks)
    }
    return blocks.compact()
}

private fun appendArticleBlock(element: Element, blocks: MutableList<ArticleBlock>) {
    when (element.normalName()) {
        "h1", "h2", "h3", "h4", "h5", "h6" -> {
            element.cleanText().takeIf { it.isNotBlank() }?.let {
                blocks += ArticleBlock.Heading(
                    text = it,
                    level = element.normalName().removePrefix("h").toIntOrNull() ?: 2
                )
            }
        }
        "p" -> appendParagraph(element, blocks)
        "figure" -> appendImage(element, blocks)
        "ul", "ol" -> {
            val items = element.select("> li")
                .map { it.cleanText() }
                .filter { it.isNotBlank() }
            if (items.isNotEmpty()) blocks += ArticleBlock.BulletList(items)
        }
        "pre", "code" -> {
            element.cleanText().takeIf { it.isNotBlank() }?.let {
                blocks += ArticleBlock.CodeBlock(it)
            }
        }
        "div" -> {
            when {
                element.selectFirst("figure, img") != null -> {
                    element.select("figure").forEach { appendImage(it, blocks) }
                    if (element.select("figure").isEmpty()) appendImage(element, blocks)
                }
                element.isCodeContainer() -> {
                    element.cleanText().takeIf { it.isNotBlank() }?.let {
                        blocks += ArticleBlock.CodeBlock(it)
                    }
                }
                else -> element.children().forEach { appendArticleBlock(it, blocks) }
            }
        }
        else -> {
            if (element.children().isNotEmpty()) {
                element.children().forEach { appendArticleBlock(it, blocks) }
            } else {
                element.cleanText().takeIf { it.isNotBlank() }?.let {
                    blocks += ArticleBlock.Paragraph(it)
                }
            }
        }
    }
}

private fun appendParagraph(element: Element, blocks: MutableList<ArticleBlock>) {
    val figures = element.select("figure")
    if (figures.isNotEmpty()) {
        figures.forEach { appendImage(it, blocks) }
        return
    }

    element.cleanText().takeIf { it.isNotBlank() }?.let {
        blocks += ArticleBlock.Paragraph(it)
    }
}

private fun appendImage(element: Element, blocks: MutableList<ArticleBlock>) {
    val image = element.selectFirst("img") ?: return
    val url = listOf(
        image.attr("srcset").substringBefore(" ").trim(),
        image.attr("src").trim(),
        image.parent()?.attr("data-url").orEmpty().trim(),
        image.parent()?.attr("data-phocus").orEmpty().trim()
    )
        .asSequence()
        .map { it.removePrefix("http:").let { value -> if (value.startsWith("//")) "https:$value" else value } }
        .firstOrNull { it.startsWith("https://") && !it.contains("no-image") }

    if (url != null) blocks += ArticleBlock.Image(url)
}

private fun Element.isCodeContainer(): Boolean =
    hasAttr("data-mode-id") ||
        selectFirst("[data-mode-id]") != null ||
        className().contains("code", ignoreCase = true)

private fun Element.cleanText(): String =
    wholeText()
        .replace('\uFFFC', ' ')
        .replace('\u00A0', ' ')
        .replace(Regex("[ \\t\\x0B\\f\\r]+"), " ")
        .replace(Regex("\\n{3,}"), "\n\n")
        .trim()

private fun List<ArticleBlock>.compact(): List<ArticleBlock> =
    filterNot {
        when (it) {
            is ArticleBlock.CodeBlock -> it.text.length <= 1
            is ArticleBlock.Paragraph -> it.text.length <= 1
            is ArticleBlock.BulletList -> it.items.isEmpty()
            else -> false
        }
    }.fold(mutableListOf()) { acc, block ->
        if (acc.lastOrNull() != block) acc += block
        acc
    }
