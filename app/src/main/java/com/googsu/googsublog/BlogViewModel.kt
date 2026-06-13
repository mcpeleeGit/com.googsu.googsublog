package com.googsu.googsublog

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.googsu.googsublog.data.local.FeedCacheStore
import com.googsu.googsublog.data.local.FavoriteStore
import com.googsu.googsublog.data.model.BlogPost
import com.googsu.googsublog.data.remote.FeedApi
import com.googsu.googsublog.data.remote.RssParser
import com.googsu.googsublog.data.repository.BlogRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class BlogUiState(
    val posts: List<BlogPost> = emptyList(),
    val favorites: List<BlogPost> = emptyList(),
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null,
    val cacheMessage: String? = null
) {
    val favoriteLinks: Set<String> = favorites.map { it.link }.toSet()
}

class BlogViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = BlogRepository(
        feedApi = FeedApi(),
        rssParser = RssParser(),
        feedCacheStore = FeedCacheStore(application),
        favoriteStore = FavoriteStore(application)
    )

    private val feedState = MutableStateFlow(BlogUiState())

    val uiState: StateFlow<BlogUiState> = combine(
        feedState,
        repository.favorites
    ) { feed, favorites ->
        feed.copy(favorites = favorites)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = BlogUiState()
    )

    init {
        observeCachedFeed()
        refresh()
    }

    private fun observeCachedFeed() {
        viewModelScope.launch {
            repository.cachedFeed.collect { cachedFeed ->
                if (cachedFeed.posts.isNotEmpty() && feedState.value.posts.isEmpty()) {
                    feedState.update {
                        it.copy(
                            posts = cachedFeed.posts,
                            isLoading = false,
                            cacheMessage = cachedFeed.updatedAtMillis.toCacheMessage()
                        )
                    }
                }
            }
        }
    }

    fun refresh() {
        viewModelScope.launch {
            val hasPosts = feedState.value.posts.isNotEmpty()
            feedState.update {
                it.copy(
                    isLoading = !hasPosts,
                    isRefreshing = hasPosts,
                    errorMessage = null,
                    cacheMessage = it.cacheMessage
                )
            }

            runCatching { repository.fetchLatestPosts() }
                .onSuccess { posts ->
                    feedState.update {
                        it.copy(
                            posts = posts,
                            isLoading = false,
                            isRefreshing = false,
                            errorMessage = null,
                            cacheMessage = null
                        )
                    }
                }
                .onFailure { throwable ->
                    val cachedFeed = repository.readCachedFeed()
                    val cachedPosts = cachedFeed.posts
                    feedState.update {
                        it.copy(
                            posts = cachedPosts.ifEmpty { it.posts },
                            isLoading = false,
                            isRefreshing = false,
                            errorMessage = if (cachedPosts.isEmpty() && it.posts.isEmpty()) {
                                throwable.message ?: "피드를 불러오지 못했습니다."
                            } else {
                                null
                            },
                            cacheMessage = if (cachedPosts.isNotEmpty() || it.posts.isNotEmpty()) {
                                cachedFeed.updatedAtMillis.toCacheMessage()
                            } else {
                                null
                            }
                        )
                    }
                }
        }
    }

    private fun Long.toCacheMessage(): String {
        if (this <= 0L) return "오프라인 저장본을 표시 중입니다."
        val formatted = SimpleDateFormat("yyyy.MM.dd HH:mm", Locale.KOREA).format(Date(this))
        return "오프라인 저장본을 표시 중입니다. 마지막 업데이트: $formatted"
    }

    fun toggleFavorite(post: BlogPost) {
        viewModelScope.launch {
            if (uiState.value.favoriteLinks.contains(post.link)) {
                repository.removeFavorite(post.link)
            } else {
                repository.addFavorite(post)
            }
        }
    }

    class Factory(private val application: Application) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(BlogViewModel::class.java)) {
                return BlogViewModel(application) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
