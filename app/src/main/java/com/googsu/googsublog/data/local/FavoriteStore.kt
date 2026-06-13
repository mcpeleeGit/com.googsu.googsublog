package com.googsu.googsublog.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.googsu.googsublog.data.model.BlogPost
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.favoriteDataStore by preferencesDataStore(name = "favorite_posts")

class FavoriteStore(context: Context) {
    private val dataStore = context.applicationContext.favoriteDataStore

    val favorites: Flow<List<BlogPost>> = dataStore.data
        .catch { exception ->
            if (exception is IOException) emit(androidx.datastore.preferences.core.emptyPreferences()) else throw exception
        }
        .map { preferences ->
            BlogPostJson.decode(preferences[FAVORITES_KEY].orEmpty())
        }

    suspend fun save(post: BlogPost) {
        dataStore.edit { preferences ->
            val current = BlogPostJson.decode(preferences[FAVORITES_KEY].orEmpty())
            val updated = (listOf(post) + current.filterNot { it.link == post.link }).distinctBy { it.link }
            preferences[FAVORITES_KEY] = BlogPostJson.encode(updated)
        }
    }

    suspend fun remove(link: String) {
        dataStore.edit { preferences ->
            val updated = BlogPostJson.decode(preferences[FAVORITES_KEY].orEmpty()).filterNot { it.link == link }
            preferences[FAVORITES_KEY] = BlogPostJson.encode(updated)
        }
    }

    private companion object {
        val FAVORITES_KEY = stringPreferencesKey("favorites")
    }
}
