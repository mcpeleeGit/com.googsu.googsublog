package com.googsu.googsublog.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.googsu.googsublog.BlogUiState
import com.googsu.googsublog.data.model.BlogPost
import com.googsu.googsublog.ui.components.EmptyView
import com.googsu.googsublog.ui.components.ErrorView
import com.googsu.googsublog.ui.components.LoadingView
import com.googsu.googsublog.ui.components.PostCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    uiState: BlogUiState,
    onRefresh: () -> Unit,
    onRetry: () -> Unit,
    onPostClick: (BlogPost) -> Unit,
    onFavoriteClick: (BlogPost) -> Unit
) {
    PullToRefreshBox(
        isRefreshing = uiState.isRefreshing,
        onRefresh = onRefresh,
        modifier = Modifier.fillMaxSize()
    ) {
        when {
            uiState.isLoading -> LoadingView()
            uiState.errorMessage != null && uiState.posts.isEmpty() -> ErrorView(uiState.errorMessage, onRetry)
            uiState.posts.isEmpty() -> EmptyView("아직 표시할 글이 없습니다.")
            else -> Column(modifier = Modifier.fillMaxSize()) {
                uiState.cacheMessage?.let { message ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = MaterialTheme.shapes.small
                    ) {
                        Text(
                            text = message,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(uiState.posts, key = { it.id }) { post ->
                        PostCard(
                            post = post,
                            isFavorite = uiState.favoriteLinks.contains(post.link),
                            onClick = { onPostClick(post) },
                            onFavoriteClick = { onFavoriteClick(post) }
                        )
                    }
                }
            }
        }
    }
}
