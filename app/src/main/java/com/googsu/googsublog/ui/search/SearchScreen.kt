package com.googsu.googsublog.ui.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.googsu.googsublog.data.model.BlogPost
import com.googsu.googsublog.ui.components.EmptyView
import com.googsu.googsublog.ui.components.PostCard
import com.googsu.googsublog.ui.htmlToPlainText

@Composable
fun SearchScreen(
    posts: List<BlogPost>,
    favoriteLinks: Set<String>,
    onPostClick: (BlogPost) -> Unit,
    onFavoriteClick: (BlogPost) -> Unit
) {
    var query by remember { mutableStateOf("") }
    val focusManager = LocalFocusManager.current
    val results = remember(query, posts) {
        val keyword = query.trim()
        if (keyword.isBlank()) emptyList() else {
            posts.filter {
                it.title.contains(keyword, ignoreCase = true) ||
                    htmlToPlainText(it.description).contains(keyword, ignoreCase = true)
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            label = { Text("제목 또는 요약 검색") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() })
        )

        when {
            query.isBlank() -> EmptyView("검색어를 입력해 주세요.", modifier = Modifier.weight(1f))
            results.isEmpty() -> EmptyView("검색 결과가 없습니다.", modifier = Modifier.weight(1f))
            else -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(results, key = { it.id }) { post ->
                    PostCard(
                        post = post,
                        isFavorite = favoriteLinks.contains(post.link),
                        onClick = { onPostClick(post) },
                        onFavoriteClick = { onFavoriteClick(post) }
                    )
                }
            }
        }
    }
}
