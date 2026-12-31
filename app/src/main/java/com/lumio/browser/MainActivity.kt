package com.lumio.browser

import android.app.Activity
import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.webkit.CookieManager
import android.webkit.URLUtil
import android.webkit.ValueCallback
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lumio.browser.data.ActiveScreen
import com.lumio.browser.data.AppLanguage
import com.lumio.browser.data.MascotMood
import com.lumio.browser.data.TabContentMode
import com.lumio.browser.data.ThemeMode
import com.lumio.browser.search.UrlUtils
import com.lumio.browser.ui.PaperBrowserViewModel
import com.lumio.browser.ui.components.BrowserBottomBar
import com.lumio.browser.ui.components.BrowserTopBar
import com.lumio.browser.ui.components.PaperGrainBackground
import com.lumio.browser.ui.components.PaperMascot
import com.lumio.browser.ui.components.PaperMenuDialog
import com.lumio.browser.ui.components.paperCardSurface
import com.lumio.browser.ui.i18n.LocalPaperStrings
import com.lumio.browser.ui.i18n.stringsFor
import com.lumio.browser.ui.screens.AddBookmarkDialog
import com.lumio.browser.ui.screens.BookmarksScreen
import com.lumio.browser.ui.screens.BrowserWebView
import com.lumio.browser.ui.screens.ErrorPageScreen
import com.lumio.browser.ui.screens.HistoryScreen
import com.lumio.browser.ui.screens.HomeScreen
import com.lumio.browser.ui.screens.SettingsScreen
import com.lumio.browser.ui.screens.TabsScreen
import com.lumio.browser.ui.screens.WebViewHolder
import com.lumio.browser.ui.theme.LocalPaperPalette
import com.lumio.browser.ui.theme.PaperBrowserTheme

class MainActivity : ComponentActivity() {
    private val webViewHolder = WebViewHolder()
    private var incomingUrl: String? by mutableStateOf(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        incomingUrl = extractIntentUrl(intent)

        setContent {
            val viewModel: PaperBrowserViewModel = viewModel()
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            val systemDark = isSystemInDarkTheme()
            val isDark = when (state.themeMode) {
                ThemeMode.SYSTEM -> systemDark
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            LaunchedEffect(isDark) {
                enableEdgeToEdge(
                    statusBarStyle = if (isDark) {
                        SystemBarStyle.dark(Color.Transparent.toArgb())
                    } else {
                        SystemBarStyle.light(Color.Transparent.toArgb(), Color.Transparent.toArgb())
                    },
                    navigationBarStyle = if (isDark) {
                        SystemBarStyle.dark(Color.Transparent.toArgb())
                    } else {
                        SystemBarStyle.light(Color.Transparent.toArgb(), Color.Transparent.toArgb())
                    }
                )
            }

            LaunchedEffect(incomingUrl) {
                val url = incomingUrl
                if (!url.isNullOrBlank()) {
                    viewModel.addTab(initialUrl = url)
                    incomingUrl = null
                }
            }

            val strings = stringsFor(state.language)
            val layoutDirection = if (state.language == AppLanguage.FA) LayoutDirection.Rtl else LayoutDirection.Ltr

            CompositionLocalProvider(
                LocalPaperStrings provides strings,
                LocalLayoutDirection provides layoutDirection
            ) {
                PaperBrowserTheme(themeMode = state.themeMode) {
                    PaperBrowserRoot(
                        viewModel = viewModel,
                        webViewHolder = webViewHolder,
                        isDark = isDark,
                        onExitApp = { finish() }
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        extractIntentUrl(intent)?.let { incomingUrl = it }
    }

    override fun onDestroy() {
        if (isFinishing) {
            webViewHolder.clearAll()
        }
        super.onDestroy()
    }

    private fun extractIntentUrl(intent: Intent?): String? {
        if (intent?.action != Intent.ACTION_VIEW) return null
        val data = intent.dataString ?: return null
        return if (data.startsWith("http://", true) || data.startsWith("https://", true)) data else null
    }
}

@Composable
private fun PaperBrowserRoot(
    viewModel: PaperBrowserViewModel,
    webViewHolder: WebViewHolder,
    isDark: Boolean,
    onExitApp: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val palette = LocalPaperPalette.current
    val strings = LocalPaperStrings.current
    val context = LocalContext.current
    val activeTab = state.activeTab

    var pendingFileCallback by remember { mutableStateOf<ValueCallback<Array<Uri>>?>(null) }
    val fileChooserLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val callback = pendingFileCallback
        pendingFileCallback = null
        if (callback == null) return@rememberLauncherForActivityResult
        if (result.resultCode != Activity.RESULT_OK || result.data == null) {
            callback.onReceiveValue(null)
            return@rememberLauncherForActivityResult
        }
        val data = result.data
        val uris = buildList {
            data?.clipData?.let { clip ->
                for (i in 0 until clip.itemCount) {
                    add(clip.getItemAt(i).uri)
                }
            } ?: data?.data?.let { add(it) }
        }
        callback.onReceiveValue(if (uris.isEmpty()) null else uris.toTypedArray())
    }

    BackHandler(enabled = true) {
        val activeWeb = webViewHolder.get(activeTab.id)
        val handled = viewModel.handleBackPressed(
            webCanGoBack = activeWeb?.canGoBack() == true,
            webGoBack = { activeWeb?.goBack() }
        )
        if (!handled) {
            onExitApp()
        }
    }

    PaperGrainBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .imePadding()
        ) {
            Crossfade(
                targetState = state.activeScreen,
                animationSpec = tween(durationMillis = 220),
                modifier = Modifier.weight(1f),
                label = "screenCrossfade"
            ) { screen ->
                when (screen) {
                    ActiveScreen.BROWSER -> {
                        val isSearchPage = activeTab.contentMode == TabContentMode.WEB &&
                            (activeTab.searchQuery.isNotBlank() || UrlUtils.isSearchResultPage(activeTab.url))
                        val addressText = when {
                            activeTab.contentMode == TabContentMode.HOME -> ""
                            isSearchPage -> activeTab.searchQuery.ifBlank { UrlUtils.extractSearchQuery(activeTab.url).orEmpty() }
                            else -> activeTab.url
                        }
                        val isHttps = activeTab.contentMode == TabContentMode.WEB &&
                            !isSearchPage &&
                            activeTab.url.startsWith("https://", ignoreCase = true)

                        Column(modifier = Modifier.fillMaxSize()) {
                            BrowserTopBar(
                                addressText = addressText,
                                isHttps = isHttps,
                                isLoading = activeTab.isLoading,
                                progress = activeTab.progress,
                                onAddressSubmit = { raw ->
                                    val navUrl = viewModel.submitInput(raw, activeTab.id)
                                    if (navUrl != null) {
                                        webViewHolder.get(activeTab.id)?.loadUrl(navUrl)
                                    }
                                },
                                onReloadOrStop = {
                                    when (activeTab.contentMode) {
                                        TabContentMode.WEB -> {
                                            val wv = webViewHolder.get(activeTab.id)
                                            if (activeTab.isLoading) wv?.stopLoading() else wv?.reload()
                                        }
                                        TabContentMode.ERROR -> {
                                            val url = activeTab.errorInfo?.url.orEmpty().ifBlank { activeTab.url }
                                            if (url.isNotBlank()) {
                                                viewModel.openUrl(url, activeTab.title, activeTab.id)
                                                webViewHolder.get(activeTab.id)?.loadUrl(url)
                                            }
                                        }
                                        TabContentMode.HOME -> Unit
                                    }
                                }
                            )

                            Box(modifier = Modifier.weight(1f)) {
                                when (activeTab.contentMode) {
                                    TabContentMode.HOME -> {
                                        HomeScreen(
                                            shortcuts = state.shortcuts,
                                            isLoading = activeTab.isLoading,
                                            onSearchOrNavigate = { raw ->
                                                val navUrl = viewModel.submitInput(raw, activeTab.id)
                                                if (navUrl != null) {
                                                    webViewHolder.get(activeTab.id)?.loadUrl(navUrl)
                                                }
                                            },
                                            onShortcutClick = { shortcut ->
                                                viewModel.openUrl(shortcut.url, shortcut.title, activeTab.id)
                                                webViewHolder.get(activeTab.id)?.loadUrl(shortcut.url)
                                            },
                                            onSaveShortcut = { id, title, url ->
                                                viewModel.saveShortcut(id, title, url)
                                            },
                                            onDeleteShortcut = { id ->
                                                viewModel.deleteShortcut(id)
                                            }
                                        )
                                    }

                                    TabContentMode.WEB -> {
                                        BrowserWebView(
                                            tabId = activeTab.id,
                                            initialUrl = activeTab.url,
                                            holder = webViewHolder,
                                            onPageStarted = { url ->
                                                viewModel.onWebPageStarted(activeTab.id, url)
                                            },
                                            onPageFinished = { url, title, canBack, canForward ->
                                                viewModel.onWebPageFinished(activeTab.id, url, title, canBack, canForward)
                                            },
                                            onProgressChanged = { progress ->
                                                viewModel.onWebProgressChanged(activeTab.id, progress)
                                            },
                                            onTitleReceived = { title ->
                                                viewModel.onWebTitleReceived(activeTab.id, title)
                                            },
                                            onPageError = { errorInfo ->
                                                viewModel.onWebError(activeTab.id, errorInfo)
                                            },
                                            onDownloadRequested = { url, userAgent, contentDisposition, mimeType ->
                                                startPaperDownload(
                                                    context = context,
                                                    url = url,
                                                    userAgent = userAgent,
                                                    contentDisposition = contentDisposition,
                                                    mimeType = mimeType,
                                                    startedMessage = strings.downloadStarted,
                                                    failedMessage = strings.downloadFailed
                                                )
                                            },
                                            onShowFileChooser = { callback, intent ->
                                                pendingFileCallback?.onReceiveValue(null)
                                                pendingFileCallback = callback
                                                val launched = runCatching {
                                                    fileChooserLauncher.launch(intent)
                                                    true
                                                }.getOrDefault(false)
                                                if (!launched) {
                                                    pendingFileCallback = null
                                                    callback.onReceiveValue(null)
                                                }
                                                launched
                                            }
                                        )

                                        // Floating paper-plane mascot badge while page loads
                                        this@Column.AnimatedVisibility(
                                            visible = activeTab.isLoading,
                                            enter = fadeIn() + slideInVertically { -it / 2 } + scaleIn(initialScale = 0.85f),
                                            exit = fadeOut() + slideOutVertically { -it / 2 } + scaleOut(targetScale = 0.85f),
                                            modifier = Modifier
                                                .align(Alignment.TopCenter)
                                                .padding(top = 12.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .paperCardSurface(
                                                        fillColor = palette.yellow,
                                                        outlineColor = palette.ink,
                                                        shadowColor = palette.shadow,
                                                        cornerRadius = 18.dp,
                                                        borderWidth = 2.dp,
                                                        shadowOffsetX = 3.dp,
                                                        shadowOffsetY = 3.dp,
                                                        wobble = 0.8.dp,
                                                        seed = 1201
                                                    )
                                                    .padding(horizontal = 14.dp, vertical = 6.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.Center
                                            ) {
                                                PaperMascot(
                                                    modifier = Modifier.size(32.dp),
                                                    mood = MascotMood.HAPPY,
                                                    isFoldingPlane = true
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = strings.loadingPaper,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = palette.onPastel
                                                )
                                            }
                                        }
                                    }

                                    TabContentMode.ERROR -> {
                                        val err = activeTab.errorInfo
                                        ErrorPageScreen(
                                            isOffline = err?.isOffline == true,
                                            title = if (err?.isOffline == true) strings.offlineTitle else strings.pageErrorTitle,
                                            body = if (err?.isOffline == true) strings.offlineBody else strings.pageErrorBody,
                                            detail = err?.url.orEmpty().ifBlank { err?.description.orEmpty() },
                                            onRetry = {
                                                val retryUrl = err?.url.orEmpty().ifBlank { activeTab.url }
                                                if (retryUrl.isNotBlank()) {
                                                    viewModel.openUrl(retryUrl, activeTab.title, activeTab.id)
                                                    webViewHolder.get(activeTab.id)?.loadUrl(retryUrl)
                                                }
                                            },
                                            onGoHome = { viewModel.goHome(activeTab.id) }
                                        )
                                    }
                                }
                            }

                            val activeWeb = webViewHolder.get(activeTab.id)
                            BrowserBottomBar(
                                canGoBack = (activeTab.contentMode == TabContentMode.WEB && (activeTab.canGoBack || activeWeb?.canGoBack() == true)) ||
                                    activeTab.contentMode == TabContentMode.WEB ||
                                    activeTab.contentMode == TabContentMode.ERROR,
                                canGoForward = activeTab.contentMode == TabContentMode.WEB &&
                                    (activeTab.canGoForward || activeWeb?.canGoForward() == true),
                                tabCount = state.tabs.size,
                                onBack = {
                                    if (activeTab.contentMode == TabContentMode.WEB && activeWeb?.canGoBack() == true) {
                                        activeWeb.goBack()
                                    } else {
                                        viewModel.goHome(activeTab.id)
                                    }
                                },
                                onForward = {
                                    if (activeTab.contentMode == TabContentMode.WEB && activeWeb?.canGoForward() == true) {
                                        activeWeb.goForward()
                                    }
                                },
                                onHome = { viewModel.goHome(activeTab.id) },
                                onTabs = { viewModel.navigateToScreen(ActiveScreen.TABS) },
                                onMenu = { viewModel.setMenuVisible(true) }
                            )
                        }
                    }

                    ActiveScreen.TABS -> {
                        TabsScreen(
                            tabs = state.tabs,
                            activeTabId = state.activeTabId,
                            onSelectTab = { id -> viewModel.selectTab(id) },
                            onCloseTab = { id ->
                                webViewHolder.remove(id)
                                viewModel.closeTab(id)
                            },
                            onAddTab = { viewModel.addTab() },
                            onBack = { viewModel.navigateToScreen(ActiveScreen.BROWSER) }
                        )
                    }

                    ActiveScreen.BOOKMARKS -> {
                        BookmarksScreen(
                            bookmarks = state.bookmarks,
                            onOpenBookmark = { bm ->
                                viewModel.openUrl(bm.url, bm.title, activeTab.id)
                                webViewHolder.get(activeTab.id)?.loadUrl(bm.url)
                            },
                            onAddBookmark = { title, url ->
                                viewModel.addOrUpdateBookmark(title, url)
                                Toast.makeText(context, strings.bookmarkSaved, Toast.LENGTH_SHORT).show()
                            },
                            onDeleteBookmark = { id ->
                                viewModel.removeBookmark(id)
                            },
                            onBack = { viewModel.navigateToScreen(ActiveScreen.BROWSER) }
                        )
                    }

                    ActiveScreen.HISTORY -> {
                        HistoryScreen(
                            history = state.history,
                            onOpenHistory = { item ->
                                viewModel.openUrl(item.url, item.title, activeTab.id)
                                webViewHolder.get(activeTab.id)?.loadUrl(item.url)
                            },
                            onDeleteItem = { id -> viewModel.deleteHistoryItem(id) },
                            onClearAll = {
                                viewModel.clearHistory()
                                Toast.makeText(context, strings.dataCleared, Toast.LENGTH_SHORT).show()
                            },
                            onBack = { viewModel.navigateToScreen(ActiveScreen.BROWSER) }
                        )
                    }

                    ActiveScreen.SETTINGS -> {
                        SettingsScreen(
                            themeMode = state.themeMode,
                            language = state.language,
                            onThemeModeChange = { mode -> viewModel.setThemeMode(mode) },
                            onLanguageChange = { lang -> viewModel.setLanguage(lang) },
                            onClearHistory = {
                                viewModel.clearHistory()
                                Toast.makeText(context, strings.dataCleared, Toast.LENGTH_SHORT).show()
                            },
                            onClearBookmarks = {
                                viewModel.clearBookmarks()
                                Toast.makeText(context, strings.dataCleared, Toast.LENGTH_SHORT).show()
                            },
                            onClearTabs = {
                                webViewHolder.clearAll()
                                viewModel.clearTabs()
                                Toast.makeText(context, strings.dataCleared, Toast.LENGTH_SHORT).show()
                            },
                            onClearCacheCookies = {
                                viewModel.clearCookiesAndCache { webViewHolder.clearAll() }
                                Toast.makeText(context, strings.dataCleared, Toast.LENGTH_SHORT).show()
                            },
                            onClearAll = {
                                viewModel.clearAllData { webViewHolder.clearAll() }
                                Toast.makeText(context, strings.dataCleared, Toast.LENGTH_SHORT).show()
                            },
                            onBack = { viewModel.navigateToScreen(ActiveScreen.BROWSER) }
                        )
                    }
                }
            }
        }
    }

    if (state.showMenu) {
        val currentUrl = if (activeTab.contentMode == TabContentMode.WEB) activeTab.url else ""
        val isBookmarked = currentUrl.isNotBlank() && viewModel.isUrlBookmarked(currentUrl)
        PaperMenuDialog(
            canBookmarkCurrent = currentUrl.isNotBlank(),
            isBookmarked = isBookmarked,
            canShare = currentUrl.isNotBlank(),
            isDark = isDark,
            language = state.language,
            onDismiss = { viewModel.setMenuVisible(false) },
            onNewTab = { viewModel.addTab() },
            onToggleBookmark = {
                if (isBookmarked) {
                    viewModel.removeBookmarkByUrl(currentUrl)
                    viewModel.setMenuVisible(false)
                    Toast.makeText(context, strings.bookmarkRemoved, Toast.LENGTH_SHORT).show()
                } else {
                    viewModel.addOrUpdateBookmark(activeTab.title, currentUrl)
                    viewModel.setMenuVisible(false)
                    Toast.makeText(context, strings.bookmarkSaved, Toast.LENGTH_SHORT).show()
                }
            },
            onOpenBookmarks = { viewModel.navigateToScreen(ActiveScreen.BOOKMARKS) },
            onOpenHistory = { viewModel.navigateToScreen(ActiveScreen.HISTORY) },
            onShare = {
                viewModel.setMenuVisible(false)
                if (currentUrl.isNotBlank()) {
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, activeTab.title)
                        putExtra(Intent.EXTRA_TEXT, currentUrl)
                    }
                    runCatching {
                        context.startActivity(Intent.createChooser(shareIntent, strings.share))
                    }
                } else {
                    Toast.makeText(context, strings.copiedOrEmpty, Toast.LENGTH_SHORT).show()
                }
            },
            onToggleDarkPaper = {
                viewModel.toggleDarkPaper()
                viewModel.setMenuVisible(false)
            },
            onToggleLanguage = {
                val next = if (state.language == AppLanguage.EN) AppLanguage.FA else AppLanguage.EN
                viewModel.setLanguage(next)
                viewModel.setMenuVisible(false)
            },
            onOpenSettings = { viewModel.navigateToScreen(ActiveScreen.SETTINGS) }
        )
    }

    if (state.showAddBookmarkDialog) {
        AddBookmarkDialog(
            initialTitle = activeTab.title,
            initialUrl = activeTab.url.ifBlank { "https://" },
            onDismiss = { viewModel.setAddBookmarkDialogVisible(false) },
            onSave = { title, url ->
                viewModel.addOrUpdateBookmark(title, url)
                Toast.makeText(context, strings.bookmarkSaved, Toast.LENGTH_SHORT).show()
            }
        )
    }
}

private fun startPaperDownload(
    context: Context,
    url: String,
    userAgent: String,
    contentDisposition: String,
    mimeType: String,
    startedMessage: String,
    failedMessage: String
) {
    runCatching {
        val fileName = URLUtil.guessFileName(url, contentDisposition, mimeType)
        val request = DownloadManager.Request(Uri.parse(url)).apply {
            setMimeType(mimeType)
            addRequestHeader("User-Agent", userAgent)
            CookieManager.getInstance().getCookie(url)?.let { cookie ->
                addRequestHeader("cookie", cookie)
            }
            setDescription(fileName)
            setTitle(fileName)
            setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName)
        }
        val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        dm.enqueue(request)
        Toast.makeText(context, "$startedMessage: $fileName", Toast.LENGTH_SHORT).show()
    }.onFailure {
        Toast.makeText(context, failedMessage, Toast.LENGTH_SHORT).show()
    }
}
