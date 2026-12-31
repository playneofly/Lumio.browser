package com.lumio.browser.ui.screens

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.view.ViewGroup
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.lumio.browser.data.PageErrorInfo
import com.lumio.browser.search.AdTrackerBlocker
import com.lumio.browser.search.UrlUtils

class WebViewHolder {
    private val views = mutableMapOf<String, WebView>()

    fun get(tabId: String): WebView? = views[tabId]

    fun put(tabId: String, webView: WebView) {
        views[tabId] = webView
    }

    fun remove(tabId: String) {
        views.remove(tabId)?.let { wv ->
            wv.stopLoading()
            wv.destroy()
        }
    }

    fun clearAll() {
        views.values.forEach { wv ->
            wv.stopLoading()
            wv.destroy()
        }
        views.clear()
    }
}

private fun injectSearchHeaderCleanupIfNeeded(view: WebView?, url: String?) {
    if (view == null) return
    val targetUrl = url ?: view.url
    if (UrlUtils.isSearchResultPage(targetUrl)) {
        view.evaluateJavascript(UrlUtils.EARLY_HIDE_SEARCH_BRANDING_JS, null)
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun BrowserWebView(
    tabId: String,
    initialUrl: String,
    holder: WebViewHolder,
    adBlockEnabled: Boolean,
    onBlockedRequest: (tabId: String) -> Unit,
    onPageStarted: (url: String) -> Unit,
    onPageFinished: (url: String, title: String, canBack: Boolean, canForward: Boolean) -> Unit,
    onProgressChanged: (progress: Int) -> Unit,
    onTitleReceived: (title: String) -> Unit,
    onPageError: (PageErrorInfo) -> Unit,
    onDownloadRequested: (url: String, userAgent: String, contentDisposition: String, mimeType: String) -> Unit,
    onShowFileChooser: (ValueCallback<Array<Uri>>, Intent) -> Boolean,
    modifier: Modifier = Modifier
) {
    val currentAdBlock by rememberUpdatedState(adBlockEnabled)
    val currentOnBlocked by rememberUpdatedState(onBlockedRequest)

    key(tabId) {
        AndroidView(
            modifier = modifier.fillMaxSize(),
            factory = { context ->
                val existing = holder.get(tabId)
                val webView = existing ?: WebView(context).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )

                    // Keep Compose/parent containers from stealing vertical page gestures.
                    // WebView must own the drag gesture so long search pages can scroll normally.
                    isVerticalScrollBarEnabled = true
                    isHorizontalScrollBarEnabled = false
                    overScrollMode = android.view.View.OVER_SCROLL_IF_CONTENT_SCROLLS
                    isNestedScrollingEnabled = false
                    setOnTouchListener { view, event ->
                        when (event.actionMasked) {
                            android.view.MotionEvent.ACTION_DOWN,
                            android.view.MotionEvent.ACTION_MOVE,
                            android.view.MotionEvent.ACTION_POINTER_DOWN -> {
                                view.parent?.requestDisallowInterceptTouchEvent(true)
                            }
                            android.view.MotionEvent.ACTION_UP,
                            android.view.MotionEvent.ACTION_CANCEL -> {
                                view.parent?.requestDisallowInterceptTouchEvent(false)
                            }
                        }
                        false
                    }

                    settings.apply {
                        javaScriptEnabled = true
                        domStorageEnabled = true
                        loadsImagesAutomatically = true
                        useWideViewPort = true
                        loadWithOverviewMode = true
                        setSupportZoom(true)
                        builtInZoomControls = true
                        displayZoomControls = false
                        allowFileAccess = false
                        allowContentAccess = true
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                            mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                        }
                    }

                    var lastEarlyInjectUrl: String? = null
                    var lastEarlyInjectTime = 0L

                    webViewClient = object : WebViewClient() {
                        override fun shouldInterceptRequest(
                            view: WebView?,
                            request: WebResourceRequest?
                        ): WebResourceResponse? {
                            if (currentAdBlock && request != null && !request.isForMainFrame) {
                                if (AdTrackerBlocker.shouldBlock(request.url)) {
                                    post { currentOnBlocked(tabId) }
                                    return AdTrackerBlocker.emptyResponse()
                                }
                            }
                            return super.shouldInterceptRequest(view, request)
                        }

                        override fun shouldOverrideUrlLoading(
                            view: WebView?,
                            request: WebResourceRequest?
                        ): Boolean {
                            val uri = request?.url ?: return false
                            val scheme = uri.scheme?.lowercase().orEmpty()
                            if (scheme == "http" || scheme == "https") {
                                return false
                            }
                            return runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                                true
                            }.getOrDefault(true)
                        }

                        override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                            if (!url.isNullOrBlank()) {
                                lastEarlyInjectUrl = url
                                lastEarlyInjectTime = System.currentTimeMillis()
                                injectSearchHeaderCleanupIfNeeded(view, url)
                                onPageStarted(url)
                            }
                        }

                        override fun onPageCommitVisible(view: WebView?, url: String?) {
                            injectSearchHeaderCleanupIfNeeded(view, url)
                        }

                        override fun onLoadResource(view: WebView?, url: String?) {
                            val currentUrl = view?.url
                            if (UrlUtils.isSearchResultPage(currentUrl)) {
                                val now = System.currentTimeMillis()
                                if (currentUrl != lastEarlyInjectUrl || now - lastEarlyInjectTime > 120L) {
                                    lastEarlyInjectUrl = currentUrl
                                    lastEarlyInjectTime = now
                                    injectSearchHeaderCleanupIfNeeded(view, currentUrl)
                                }
                            }
                        }

                        override fun onPageFinished(view: WebView?, url: String?) {
                            injectSearchHeaderCleanupIfNeeded(view, url)
                            val currentUrl = url.orEmpty()
                            val currentTitle = view?.title.orEmpty()
                            onPageFinished(
                                currentUrl,
                                currentTitle,
                                view?.canGoBack() == true,
                                view?.canGoForward() == true
                            )
                        }

                        override fun onReceivedError(
                            view: WebView?,
                            request: WebResourceRequest?,
                            error: WebResourceError?
                        ) {
                            if (request?.isForMainFrame == true) {
                                val failingUrl = request.url?.toString().orEmpty()
                                val offline = !UrlUtils.isDeviceOnline(context) ||
                                    error?.errorCode == ERROR_HOST_LOOKUP ||
                                    error?.errorCode == ERROR_CONNECT ||
                                    error?.errorCode == ERROR_IO
                                onPageError(
                                    PageErrorInfo(
                                        url = failingUrl,
                                        description = error?.description?.toString().orEmpty(),
                                        isOffline = offline
                                    )
                                )
                            }
                        }

                        @Suppress("DEPRECATION")
                        override fun onReceivedError(
                            view: WebView?,
                            errorCode: Int,
                            description: String?,
                            failingUrl: String?
                        ) {
                            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) {
                                val offline = !UrlUtils.isDeviceOnline(context) ||
                                    errorCode == ERROR_HOST_LOOKUP ||
                                    errorCode == ERROR_CONNECT ||
                                    errorCode == ERROR_IO
                                onPageError(
                                    PageErrorInfo(
                                        url = failingUrl.orEmpty(),
                                        description = description.orEmpty(),
                                        isOffline = offline
                                    )
                                )
                            }
                        }
                    }

                    webChromeClient = object : WebChromeClient() {
                        override fun onProgressChanged(view: WebView?, newProgress: Int) {
                            if (newProgress in 10..95 && UrlUtils.isSearchResultPage(view?.url)) {
                                injectSearchHeaderCleanupIfNeeded(view, view?.url)
                            }
                            onProgressChanged(newProgress)
                        }

                        override fun onReceivedTitle(view: WebView?, title: String?) {
                            if (UrlUtils.isSearchResultPage(view?.url)) {
                                injectSearchHeaderCleanupIfNeeded(view, view?.url)
                            }
                            if (!title.isNullOrBlank()) {
                                onTitleReceived(title)
                            }
                        }

                        override fun onShowFileChooser(
                            webView: WebView?,
                            filePathCallback: ValueCallback<Array<Uri>>?,
                            fileChooserParams: FileChooserParams?
                        ): Boolean {
                            if (filePathCallback == null || fileChooserParams == null) return false
                            val intent = runCatching { fileChooserParams.createIntent() }
                                .getOrElse {
                                    Intent(Intent.ACTION_GET_CONTENT).apply {
                                        addCategory(Intent.CATEGORY_OPENABLE)
                                        type = "*/*"
                                    }
                                }
                            return onShowFileChooser(filePathCallback, intent)
                        }
                    }

                    setDownloadListener { url, userAgent, contentDisposition, mimeType, _ ->
                        onDownloadRequested(url, userAgent, contentDisposition, mimeType)
                    }

                    holder.put(tabId, this)
                    if (initialUrl.isNotBlank()) {
                        loadUrl(initialUrl)
                    }
                }
                (webView.parent as? ViewGroup)?.removeView(webView)
                webView
            },
            update = { webView ->
                if (initialUrl.isNotBlank() && webView.url.isNullOrBlank() && webView.originalUrl.isNullOrBlank()) {
                    webView.loadUrl(initialUrl)
                }
            }
        )
    }
}
