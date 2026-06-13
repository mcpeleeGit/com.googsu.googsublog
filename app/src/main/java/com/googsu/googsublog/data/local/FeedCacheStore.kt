package com.googsu.googsublog.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.googsu.googsublog.data.model.BlogPost
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.feedCacheDataStore by preferencesDataStore(name = "feed_cache")

data class CachedFeed(
    val posts: List<BlogPost>,
    val updatedAtMillis: Long
)

class FeedCacheStore(context: Context) {
    private val dataStore = context.applicationContext.feedCacheDataStore

    val cachedFeed: Flow<CachedFeed> = dataStore.data
        .catch { exception ->
            if (exception is IOException) emit(emptyPreferences()) else throw exception
        }
        .map { preferences ->
            CachedFeed(
                posts = BlogPostJson.decode(preferences[POSTS_KEY].orEmpty()),
                updatedAtMillis = preferences[UPDATED_AT_KEY] ?: 0L
            )
        }

    suspend fun read(): CachedFeed = cachedFeed.first()

    suspend fun save(posts: List<BlogPost>) {
        dataStore.edit { preferences ->
            preferences[POSTS_KEY] = BlogPostJson.encode(posts)
            preferences[UPDATED_AT_KEY] = System.currentTimeMillis()
        }
    }

    private companion object {
        val POSTS_KEY = stringPreferencesKey("posts")
        val UPDATED_AT_KEY = longPreferencesKey("updated_at")
    }
}
