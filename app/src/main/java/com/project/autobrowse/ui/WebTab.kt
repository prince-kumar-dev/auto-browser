package com.project.autobrowse.ui

import android.graphics.Bitmap
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.project.autobrowse.viewmodel.WebViewModel

@Composable
fun WebTab(
    url: String,
    jsAction: String,
    tabIndex: Int,
    viewModel: WebViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var progress by remember { mutableStateOf(0) }
    var isLoading by remember { mutableStateOf(true) }
    var webView by remember { mutableStateOf<WebView?>(null) }
    var hasExecutedScript by remember { mutableStateOf(false) }
    var currentUrl by remember { mutableStateOf("") }

    Column(modifier = modifier.fillMaxSize()) {
        // Progress bar while loading
        if (isLoading) {
            LinearProgressIndicator(
                progress = { progress / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp),
                color = MaterialTheme.colorScheme.primary
            )
        }

        AndroidView(
            factory = { ctx ->
                // Check if we already have a WebView for this tab
                val existingWebView = viewModel.getWebView(tabIndex)
                if (existingWebView != null) {
                    existingWebView
                } else {
                    // Create new WebView
                    WebView(ctx).apply {
                        settings.apply {
                            javaScriptEnabled = true
                            domStorageEnabled = true
                            loadsImagesAutomatically = true
                            allowContentAccess = true
                            allowFileAccess = true
                            databaseEnabled = true
                            setSupportZoom(true)
                            builtInZoomControls = true
                            displayZoomControls = false
                        }

                        val cookieManager = CookieManager.getInstance()
                        cookieManager.setAcceptCookie(true)
                        cookieManager.setAcceptThirdPartyCookies(this, true)

                        // Track page load state
                        webChromeClient = object : WebChromeClient() {
                            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                progress = newProgress
                                Log.d("WebTab", "Progress: $newProgress")
                            }
                        }

                        webViewClient = object : WebViewClient() {
                            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                                super.onPageStarted(view, url, favicon)
                                isLoading = true
                                // Reset script execution flag when starting a new page
                                if (currentUrl != url) {
                                    hasExecutedScript = false
                                    currentUrl = url ?: ""
                                }
                                Log.d("WebTab", "Page started: $url")
                            }

                            override fun onPageFinished(view: WebView?, url: String?) {
                                super.onPageFinished(view, url)
                                isLoading = false
                                Log.d("WebTab", "Page finished: $url")

                                // Only execute JavaScript once per unique URL and if it hasn't been executed yet
                                if (!hasExecutedScript && url == currentUrl && jsAction.isNotBlank()) {
                                    // Additional check: only run script on the initial target URL, not on search results
                                    val shouldExecuteScript = when {
                                        url?.contains("google.com") == true && !url.contains("search?") -> true
                                        url?.contains("geeksforgeeks.org") == true && url.contains("auth") -> true
                                        url?.contains("w3schools.com") == true && url.contains("html_forms") -> true
                                        else -> false
                                    }

                                    if (shouldExecuteScript) {
                                        hasExecutedScript = true
                                        Handler(Looper.getMainLooper()).postDelayed({
                                            try {
                                                evaluateJavascript(jsAction) { result ->
                                                    Log.d("WebTab", "JS executed: $result")
                                                }
                                            } catch (e: Exception) {
                                                Log.e("WebTab", "Error executing JavaScript", e)
                                            }
                                        }, 2000)
                                    }
                                }
                            }

                            override fun shouldOverrideUrlLoading(
                                view: WebView?,
                                request: WebResourceRequest?
                            ): Boolean {
                                return false // Allow navigation inside WebView
                            }

                            override fun onReceivedError(
                                view: WebView?,
                                errorCode: Int,
                                description: String?,
                                failingUrl: String?
                            ) {
                                super.onReceivedError(view, errorCode, description, failingUrl)
                                Log.e("WebTab", "WebView error: $description for URL: $failingUrl")
                            }
                        }

                        // Store this WebView in the ViewModel
                        viewModel.setWebView(tabIndex, this)
                        webView = this

                        // Load the URL
                        loadUrl(url)
                    }
                }
            },
            update = { view ->
                // Update existing WebView if needed
                webView = view
            },
            modifier = Modifier.fillMaxSize()
        )
    }

    // Handle back press inside WebView
    BackHandler {
        webView?.let { wv ->
            if (wv.canGoBack()) {
                wv.goBack()
            }
        }
    }

    // Clean up when this composable is removed
    DisposableEffect(tabIndex) {
        onDispose {
            // Don't destroy WebView here as we want to keep it alive for tab switching
            // It will be cleaned up in ViewModel.onCleared()
        }
    }
}