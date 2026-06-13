package com.googsu.googsublog

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.googsu.googsublog.ui.GoogsuBlogApp
import com.googsu.googsublog.ui.theme.GoogsuBlogTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GoogsuBlogTheme {
                val blogViewModel: BlogViewModel = viewModel(
                    factory = BlogViewModel.Factory(application)
                )
                GoogsuBlogApp(viewModel = blogViewModel)
            }
        }
    }
}
