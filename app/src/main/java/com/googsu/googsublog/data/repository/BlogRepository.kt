package com.googsu.googsublog.data.repository

import com.googsu.googsublog.data.local.CachedFeed
import com.googsu.googsublog.data.local.FeedCacheStore
import com.googsu.googsublog.data.local.FavoriteStore
import com.googsu.googsublog.data.model.BlogPost
import com.googsu.googsublog.data.remote.FeedApi
import com.googsu.googsublog.data.remote.RssParser
import kotlinx.coroutines.flow.Flow

class BlogRepository(
    private val feedApi: FeedApi,
    private val rssParser: RssParser,
    private val feedCacheStore: FeedCacheStore,
    private val favoriteStore: FavoriteStore
) {
    val favorites: Flow<List<BlogPost>> = favoriteStore.favorites
    val cachedFeed: Flow<CachedFeed> = feedCacheStore.cachedFeed

    suspend fun readCachedFeed(): CachedFeed = feedCacheStore.read()

    suspend fun fetchLatestPosts(): List<BlogPost> {
        val posts = rssParser.parse(feedApi.fetchFeed(FEED_URL))
        if (posts.isNotEmpty()) {
            feedCacheStore.save(posts)
        }
        return posts
    }

    suspend fun addFavorite(post: BlogPost) = favoriteStore.save(post)

    suspend fun removeFavorite(link: String) = favoriteStore.remove(link)

    companion object {
        const val FEED_URL = "https://blog.googsu.com/feed"
        const val BLOG_URL = "https://blog.googsu.com"
        const val GITHUB_URL = "https://github.com/googsu"
        const val PRIVACY_URL = "https://blog.googsu.com/privacy"
    }
}
