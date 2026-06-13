package com.googsu.googsublog.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.text.HtmlCompat
import java.text.SimpleDateFormat
import java.util.Locale

fun htmlToPlainText(html: String): String =
    HtmlCompat.fromHtml(html, HtmlCompat.FROM_HTML_MODE_LEGACY)
        .toString()
        .replace(Regex("\n{3,}"), "\n\n")
        .trim()

fun formatPubDate(rawDate: String): String {
    if (rawDate.isBlank()) return ""
    val parser = SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss Z", Locale.ENGLISH)
    val formatter = SimpleDateFormat("yyyy.MM.dd HH:mm", Locale.KOREA)
    return runCatching { formatter.format(parser.parse(rawDate)!!) }.getOrDefault(rawDate)
}

fun Context.openUrl(url: String) {
    runCatching {
        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    }
}

fun Context.sharePost(title: String, link: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, title)
        putExtra(Intent.EXTRA_TEXT, "$title\n$link")
    }
    startActivity(Intent.createChooser(intent, "공유하기"))
}
