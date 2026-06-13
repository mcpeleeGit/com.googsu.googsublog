package com.googsu.googsublog.data.model

data class BlogPost(
    val title: String,
    val link: String,
    val description: String,
    val pubDate: String,
    val thumbnailUrl: String? = null,
    val guid: String? = null
) {
    val id: String
        get() = guid?.takeIf { it.isNotBlank() } ?: link
}
