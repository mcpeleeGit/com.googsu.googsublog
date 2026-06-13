package com.googsu.googsublog.data.remote

import androidx.core.text.HtmlCompat
import com.googsu.googsublog.data.model.BlogPost
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.StringReader

class RssParser {
    fun parse(xml: String): List<BlogPost> {
        val parser = XmlPullParserFactory.newInstance().newPullParser()
        parser.setInput(StringReader(xml))

        val posts = mutableListOf<BlogPost>()
        var eventType = parser.eventType
        var insideItem = false
        var title = ""
        var link = ""
        var description = ""
        var pubDate = ""
        var guid: String? = null

        while (eventType != XmlPullParser.END_DOCUMENT) {
            when (eventType) {
                XmlPullParser.START_TAG -> {
                    when (parser.name.lowercase()) {
                        "item" -> {
                            insideItem = true
                            title = ""
                            link = ""
                            description = ""
                            pubDate = ""
                            guid = null
                        }
                        "title" -> if (insideItem) title = parser.safeNextText()
                        "link" -> if (insideItem) link = parser.safeNextText()
                        "description" -> if (insideItem) description = parser.safeNextText()
                        "pubdate" -> if (insideItem) pubDate = parser.safeNextText()
                        "guid" -> if (insideItem) guid = parser.safeNextText()
                    }
                }
                XmlPullParser.END_TAG -> {
                    if (parser.name.equals("item", ignoreCase = true) && insideItem) {
                        if (title.isNotBlank() && link.isNotBlank()) {
                            posts += BlogPost(
                                title = decodeHtml(title),
                                link = decodeHtml(link).trim(),
                                description = description,
                                pubDate = decodeHtml(pubDate),
                                thumbnailUrl = extractThumbnailUrl(description),
                                guid = guid?.let(::decodeHtml)?.trim()
                            )
                        }
                        insideItem = false
                    }
                }
            }
            eventType = parser.next()
        }

        return posts
    }

    private fun XmlPullParser.safeNextText(): String = runCatching { nextText() }.getOrDefault("")

    private fun decodeHtml(value: String): String =
        HtmlCompat.fromHtml(value, HtmlCompat.FROM_HTML_MODE_LEGACY).toString().trim()

    private fun extractThumbnailUrl(html: String): String? {
        val firstImageTag = IMG_TAG_REGEX.find(html)?.value.orEmpty()
        val imageAttributes = IMG_ATTRIBUTE_REGEX.findAll(firstImageTag).associate {
            it.groupValues[1].lowercase() to it.groupValues[2]
        }

        val candidates = listOf(
            imageAttributes["srcset"],
            imageAttributes["src"],
            TISTORY_DATA_URL_REGEX.find(html)?.groupValues?.getOrNull(1),
            TISTORY_DATA_PHOCUS_REGEX.find(html)?.groupValues?.getOrNull(1)
        )

        return candidates
            .asSequence()
            .filterNotNull()
            .map { decodeHtml(it).substringBefore(" ").trim() }
            .map { url -> if (url.startsWith("//")) "https:$url" else url }
            .firstOrNull { it.startsWith("https://") }
    }

    private companion object {
        val IMG_TAG_REGEX = Regex(
            pattern = """<img\b[^>]*>""",
            options = setOf(RegexOption.IGNORE_CASE)
        )
        val IMG_ATTRIBUTE_REGEX = Regex(
            pattern = """(?:^|\s)(srcset|src)\s*=\s*["']([^"']+)["']""",
            options = setOf(RegexOption.IGNORE_CASE)
        )
        val TISTORY_DATA_URL_REGEX = Regex(
            pattern = """data-url\s*=\s*["']([^"']+)["']""",
            options = setOf(RegexOption.IGNORE_CASE)
        )
        val TISTORY_DATA_PHOCUS_REGEX = Regex(
            pattern = """data-phocus\s*=\s*["']([^"']+)["']""",
            options = setOf(RegexOption.IGNORE_CASE)
        )
    }
}
