package com.googsu.googsublog.ui.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.googsu.googsublog.data.model.BlogPost
import com.googsu.googsublog.ui.components.EmptyView
import com.googsu.googsublog.ui.formatPubDate
import com.googsu.googsublog.ui.openUrl
import com.googsu.googsublog.ui.sharePost

@Composable
fun DetailScreen(
    post: BlogPost?,
    isFavorite: Boolean,
    onFavoriteClick: () -> Unit
) {
    if (post == null) {
        EmptyView("글 정보를 찾을 수 없습니다.")
        return
    }

    val context = LocalContext.current
    val articleBlocks = remember(post.description) { parseArticleContent(post.description) }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Text(
            text = post.title,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = formatPubDate(post.pubDate),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        if (articleBlocks.isEmpty()) {
            Text(
                text = "RSS 본문 요약이 비어 있습니다.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        } else {
            ArticleContent(blocks = articleBlocks)
        }

        Text(
            text = "RSS에 전체 본문이 포함되지 않은 경우 원문 보기로 이어서 읽을 수 있습니다.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                modifier = Modifier.weight(1f),
                onClick = { context.openUrl(post.link) }
            ) {
                Icon(Icons.Filled.OpenInBrowser, contentDescription = null)
                Spacer(modifier = Modifier.padding(4.dp))
                Text("원문 보기")
            }
            FilledTonalButton(
                modifier = Modifier.weight(1f),
                onClick = { context.sharePost(post.title, post.link) }
            ) {
                Icon(Icons.Filled.Share, contentDescription = null)
                Spacer(modifier = Modifier.padding(4.dp))
                Text("공유")
            }
        }

        FilledTonalButton(
            modifier = Modifier.fillMaxWidth(),
            onClick = onFavoriteClick
        ) {
            Icon(
                imageVector = if (isFavorite) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                contentDescription = null
            )
            Spacer(modifier = Modifier.padding(4.dp))
            Text(if (isFavorite) "즐겨찾기 해제" else "즐겨찾기 추가")
        }
    }
}
