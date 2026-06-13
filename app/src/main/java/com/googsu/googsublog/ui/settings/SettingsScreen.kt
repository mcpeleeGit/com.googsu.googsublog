package com.googsu.googsublog.ui.settings

import android.content.Context
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.googsu.googsublog.data.repository.BlogRepository
import com.googsu.googsublog.ui.openUrl

@Composable
fun SettingsScreen(onRefresh: () -> Unit) {
    val context = LocalContext.current
    val versionName = remember { context.versionName() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(vertical = 8.dp)
    ) {
        SettingsRow(
            icon = Icons.Filled.Verified,
            title = "앱 버전",
            subtitle = versionName,
            onClick = null
        )
        HorizontalDivider()
        SettingsRow(
            icon = Icons.Filled.Language,
            title = "블로그 원문 열기",
            subtitle = BlogRepository.BLOG_URL,
            onClick = { context.openUrl(BlogRepository.BLOG_URL) }
        )
        SettingsRow(
            icon = Icons.Filled.Code,
            title = "GitHub 열기",
            subtitle = BlogRepository.GITHUB_URL,
            onClick = { context.openUrl(BlogRepository.GITHUB_URL) }
        )
        SettingsRow(
            icon = Icons.Filled.Description,
            title = "개인정보처리방침",
            subtitle = BlogRepository.PRIVACY_URL,
            onClick = { context.openUrl(BlogRepository.PRIVACY_URL) }
        )
        HorizontalDivider()
        SettingsRow(
            icon = Icons.Filled.Refresh,
            title = "피드 새로고침",
            subtitle = BlogRepository.FEED_URL,
            onClick = onRefresh
        )
        Spacer(modifier = Modifier.weight(1f))
        Text(
            text = "RSS Feed 기반 네이티브 Compose 앱",
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SettingsRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: (() -> Unit)?
) {
    ListItem(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        leadingContent = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null)
            }
        },
        headlineContent = { Text(title) },
        supportingContent = { Text(subtitle) }
    )
}

private fun Context.versionName(): String = runCatching {
    packageManager.getPackageInfo(packageName, 0).versionName ?: "1.0"
}.getOrDefault("1.0")
