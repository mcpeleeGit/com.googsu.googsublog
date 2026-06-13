package com.googsu.googsublog.data.local

import com.googsu.googsublog.data.model.BlogPost
import org.json.JSONArray
import org.json.JSONObject

object BlogPostJson {
    fun encode(posts: List<BlogPost>): String {
        val array = JSONArray()
        posts.forEach { post ->
            array.put(
                JSONObject()
                    .put("title", post.title)
                    .put("link", post.link)
                    .put("description", post.description)
                    .put("pubDate", post.pubDate)
                    .put("thumbnailUrl", post.thumbnailUrl)
                    .put("guid", post.guid)
            )
        }
        return array.toString()
    }

    fun decode(rawJson: String): List<BlogPost> = runCatching {
        val array = JSONArray(rawJson)
        buildList {
            for (index in 0 until array.length()) {
                val item = array.optJSONObject(index) ?: continue
                val title = item.optString("title")
                val link = item.optString("link")
                if (title.isBlank() || link.isBlank()) continue
                add(
                    BlogPost(
                        title = title,
                        link = link,
                        description = item.optString("description"),
                        pubDate = item.optString("pubDate"),
                        thumbnailUrl = item.optString("thumbnailUrl").takeIf { it.isNotBlank() && it != "null" },
                        guid = item.optString("guid").takeIf { it.isNotBlank() && it != "null" }
                    )
                )
            }
        }
    }.getOrDefault(emptyList())
}
