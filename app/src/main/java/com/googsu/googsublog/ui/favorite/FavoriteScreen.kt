package com.googsu.googsublog.ui.favorite

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.googsu.googsublog.data.model.BlogPost
import com.googsu.googsublog.ui.components.EmptyView
import com.googsu.googsublog.ui.components.PostCard

@Composable
fun FavoriteScreen(
    favorites: List<BlogPost>,
    favoriteLinks: Set<String>,
    onPostClick: (BlogPost) -> Unit,
    onFavoriteClick: (BlogPost) -> Unit
) {
    if (favorites.isEmpty()) {
        EmptyView("즐겨찾기한 글이 없습니다.")
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(favorites, key = { it.id }) { post ->
            PostCard(
                post = post,
                isFavorite = favoriteLinks.contains(post.link),
                onClick = { onPostClick(post) },
                onFavoriteClick = { onFavoriteClick(post) }
            )
        }
    }
}
