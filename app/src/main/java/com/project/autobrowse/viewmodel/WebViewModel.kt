package com.project.autobrowse.viewmodel

import android.webkit.WebView
import androidx.compose.runtime.mutableStateMapOf
import androidx.lifecycle.ViewModel

class WebViewModel : ViewModel() {
    // Store WebViews for each tab to maintain state
    private val _webViews = mutableStateMapOf<Int, WebView>()
    val webViews: Map<Int, WebView> = _webViews

    fun setWebView(tabIndex: Int, webView: WebView) {
        _webViews[tabIndex] = webView
    }

    fun getWebView(tabIndex: Int): WebView? {
        return _webViews[tabIndex]
    }

    override fun onCleared() {
        super.onCleared()
        // Clean up WebViews to prevent memory leaks
        _webViews.values.forEach { webView ->
            webView.destroy()
        }
        _webViews.clear()
    }
}