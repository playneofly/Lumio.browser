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
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lumio.browser.data.ActiveScreen
import com.lumio.browser.data.AppLanguage
import com.lumio.browser.data.SidePanelTab
import com.lumio.browser.data.TabContentMode
import com.lumio.browser.search.UrlUtils
import com.lumio.browser.ui.VortexViewModel
import com.lumio.browser.ui.components.AddBookmarkDialog
import com.lumio.browser.ui.components.ControlPanelOverlay
import com.lumio.browser.ui.components.SidePanelOverlay
import com.lumio.browser.ui.components.VortexBottomBar
import com.lumio.browser.ui.components.VortexGridBackground
import com.lumio.browser.ui.components.VortexTopBar
import com.lumio.browser.ui.i18n.LocalVortexStrings
import com.lumio.browser.ui.i18n.vortexStringsFor
import com.lumio.browser.ui.screens.BrowserWebView
import com.lumio.browser.ui.screens.HomeScreen
import com.lumio.browser.ui.screens.SettingsScreen
import com.lumio.browser.ui.screens.SplashScreen
import com.lumio.browser.ui.screens.Tabs3DScreen
import com.lumio.browser.ui.screens.VortexErrorScreen
import com.lumio.browser.ui.screens.WebViewHolder
import com.lumio.browser.ui.theme.VortexBrowserTheme
import com.lumio.browser.ui.theme.VortexEffectsConfig

class MainActivity : ComponentActivity() {
    private val webViewHolder = WebViewHolder()
    private var incomingUrl: String? by mutableStateOf(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.Transparent.toArgb()),
            navigationBarStyle = SystemBarStyle.dark(Color.Transparent.toArgb())
        )
        incomingUrl = extractIntentUrl(intent)

        setContent {
            val viewModel: VortexViewModel = viewModel()
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            var showSplash by remember { mutableStateOf(true) }

            LaunchedEffect(incomingUrl) {
                val url = incomingUrl
                if (!url.isNullOrBlank()) {
                    viewModel.addTab(initialUrl = url)
                    showSplash = false
                    incomingUrl = null
                }
            }

            val strings = vortexStringsFor(state.language)
            val layoutDirection = if (state.language == AppLanguage.FA) LayoutDirection.Rtl else LayoutDirection.Ltr

            CompositionLocalProvider(
                LocalVortexStrings provides strings,
                LocalLayoutDirection provides layoutDirection
            ) {
                VortexBrowserTheme(
                    accentPreset = state.accentPreset,
                    language = state.language,
                    effectsConfig = VortexEffectsConfig(
                        effectsEnabled = state.effectsEnabled,
                        hapticsEnabled = state.hapticsEnabled,
                        soundsEnabled = state.soundsEnabled
                    )
                ) {
                    if (showSplash) {
                        SplashScreen(onFinished = { showSplash = false })
                    } else {
                        VortexBrowserRoot(
                            viewModel = viewModel,
                            webViewHolder = webViewHolder,
                            onExitApp = { finish() }
                        )
                    }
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
private fun VortexBrowserRoot(
    viewModel: VortexViewModel,
    webViewHolder: WebViewHolder,
    onExitApp: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val strings = LocalVortexStrings.current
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
                for (i in 0 until clip.itemCount) add(clip.getItemAt(i).uri)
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
        if (!handled) onExitApp()
    }

    VortexGridBackground {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .imePadding()
        ) {
            Crossfade(
                targetState = state.activeScreen,
                animationSpec = tween(durationMillis = if (state.effectsEnabled) 220 else 0),
                modifier = Modifier.fillMaxSize(),
                label = "vortexScreenCrossfade"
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
                            VortexTopBar(
                                addressText = addressText,
                                isHttps = isHttps,
                                isLoading = activeTab.isLoading,
                                progress = activeTab.progress,
                                shieldActive = state.adBlockEnabled,
                                blockedCount = if (activeTab.contentMode == TabContentMode.WEB) activeTab.blockedOnTab else state.totalBlockedCount,
                                onAddressSubmit = { raw ->
                                    val navUrl = viewModel.submitInput(raw, activeTab.id)
                                    if (navUrl != null) webViewHolder.get(activeTab.id)?.loadUrl(navUrl)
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
                                },
                                onOpenControlPanel = { viewModel.setControlPanelVisible(true) }
                            )

                            Box(modifier = Modifier.weight(1f)) {
                                when (activeTab.contentMode) {
                                    TabContentMode.HOME -> {
                                        HomeScreen(
                                            shortcuts = state.shortcuts,
                                            isLoading = activeTab.isLoading,
                                            onSearchOrNavigate = { raw ->
                                                val navUrl = viewModel.submitInput(raw, activeTab.id)
                                                if (navUrl != null) webViewHolder.get(activeTab.id)?.loadUrl(navUrl)
                                            },
                                            onShortcutClick = { sc ->
                                                viewModel.openUrl(sc.url, sc.title, activeTab.id)
                                                webViewHolder.get(activeTab.id)?.loadUrl(sc.url)
                                            },
                                            onSaveShortcut = { id, title, url -> viewModel.saveShortcut(id, title, url) },
                                            onDeleteShortcut = { id -> viewModel.deleteShortcut(id) }
                                        )
                                    }

                                    TabContentMode.WEB -> {
                                        BrowserWebView(
                                            tabId = activeTab.id,
                                            initialUrl = activeTab.url,
                                            holder = webViewHolder,
                                            adBlockEnabled = state.adBlockEnabled,
                                            onBlockedRequest = { tabId -> viewModel.recordBlockedRequest(tabId) },
                                            onPageStarted = { url -> viewModel.onWebPageStarted(activeTab.id, url) },
                                            onPageFinished = { url, title, canBack, canForward ->
                                                viewModel.onWebPageFinished(activeTab.id, url, title, canBack, canForward)
                                            },
                                            onProgressChanged = { progress -> viewModel.onWebProgressChanged(activeTab.id, progress) },
                                            onTitleReceived = { title -> viewModel.onWebTitleReceived(activeTab.id, title) },
                                            onPageError = { err -> viewModel.onWebError(activeTab.id, err) },
                                            onDownloadRequested = { url, userAgent, contentDisposition, mimeType ->
                                                startVortexDownload(
                                                    context = context,
                                                    url = url,
                                                    userAgent = userAgent,
                                                    contentDisposition = contentDisposition,
                                                    mimeType = mimeType,
                                                    startedMessage = strings.downloadStarted,
                                                    failedMessage = strings.downloadFailed,
                                                    onStarted = { fileName ->
                                                        viewModel.recordDownload(fileName, url, mimeType)
                                                    }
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
                                    }

                                    TabContentMode.ERROR -> {
                                        val err = activeTab.errorInfo
                                        VortexErrorScreen(
                                            isOffline = err?.isOffline == true,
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
                            VortexBottomBar(
                                canGoBack = activeTab.contentMode == TabContentMode.WEB || activeTab.contentMode == TabContentMode.ERROR,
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
                                onSidePanel = { viewModel.openSidePanel(SidePanelTab.BOOKMARKS) },
                                onControlPanel = { viewModel.setControlPanelVisible(true) }
                            )
                        }
                    }

                    ActiveScreen.TABS -> {
                        Tabs3DScreen(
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

                    ActiveScreen.SETTINGS -> {
                        SettingsScreen(
                            accentPreset = state.accentPreset,
                            effectsEnabled = state.effectsEnabled,
                            hapticsEnabled = state.hapticsEnabled,
                            soundsEnabled = state.soundsEnabled,
                            adBlockEnabled = state.adBlockEnabled,
                            totalBlocked = state.totalBlockedCount,
                            language = state.language,
                            onAccentChange = { viewModel.setAccentPreset(it) },
                            onEffectsChange = { viewModel.setEffectsEnabled(it) },
                            onHapticsChange = { viewModel.setHapticsEnabled(it) },
                            onSoundsChange = { viewModel.setSoundsEnabled(it) },
                            onAdBlockChange = { viewModel.setAdBlockEnabled(it) },
                            onLanguageChange = { viewModel.setLanguage(it) },
                            onClearHistory = {
                                viewModel.clearHistory()
                                Toast.makeText(context, strings.dataCleared, Toast.LENGTH_SHORT).show()
                            },
                            onClearBookmarks = {
                                viewModel.clearBookmarks()
                                Toast.makeText(context, strings.dataCleared, Toast.LENGTH_SHORT).show()
                            },
                            onClearDownloads = {
                                viewModel.clearDownloads()
                                Toast.makeText(context, strings.dataCleared, Toast.LENGTH_SHORT).show()
                            },
                            onClearTabs = {
                                webViewHolder.clearAll()
                                viewModel.clearTabs()
                                Toast.makeText(context, strings.dataCleared, Toast.LENGTH_SHORT).show()
                            },
                            onClearCacheCookies = {
                                viewModel.clearCacheCookies { webViewHolder.clearAll() }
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

            // Sliding Side Panel: Bookmarks, History, Downloads
            SidePanelOverlay(
                visible = state.showSidePanel,
                selectedTab = state.sidePanelTab,
                bookmarks = state.bookmarks,
                history = state.history,
                downloads = state.downloads,
                onSelectTab = { viewModel.setSidePanelTab(it) },
                onDismiss = { viewModel.closeSidePanel() },
                onOpenUrl = { url, title ->
                    viewModel.openUrl(url, title, activeTab.id)
                    webViewHolder.get(activeTab.id)?.loadUrl(url)
                },
                onAddBookmark = { title, url ->
                    viewModel.addOrUpdateBookmark(title, url)
                    Toast.makeText(context, strings.bookmarkSaved, Toast.LENGTH_SHORT).show()
                },
                onDeleteBookmark = { viewModel.removeBookmark(it) },
                onDeleteHistory = { viewModel.deleteHistoryItem(it) },
                onClearHistory = {
                    viewModel.clearHistory()
                    Toast.makeText(context, strings.dataCleared, Toast.LENGTH_SHORT).show()
                },
                onDeleteDownload = { viewModel.deleteDownload(it) },
                onClearDownloads = {
                    viewModel.clearDownloads()
                    Toast.makeText(context, strings.dataCleared, Toast.LENGTH_SHORT).show()
                }
            )

            // Sliding Gaming Control Panel: Real Battery, App RAM, Ad Shield, Quick Accent/FX
            val currentUrl = if (activeTab.contentMode == TabContentMode.WEB) activeTab.url else ""
            val isBookmarked = currentUrl.isNotBlank() && viewModel.isUrlBookmarked(currentUrl)
            ControlPanelOverlay(
                visible = state.showControlPanel,
                accentPreset = state.accentPreset,
                effectsEnabled = state.effectsEnabled,
                adBlockEnabled = state.adBlockEnabled,
                totalBlocked = state.totalBlockedCount,
                tabBlocked = activeTab.blockedOnTab,
                canBookmarkCurrent = currentUrl.isNotBlank(),
                isBookmarked = isBookmarked,
                canShare = currentUrl.isNotBlank(),
                onDismiss = { viewModel.setControlPanelVisible(false) },
                onAccentChange = { viewModel.setAccentPreset(it) },
                onEffectsChange = { viewModel.setEffectsEnabled(it) },
                onAdBlockChange = { viewModel.setAdBlockEnabled(it) },
                onNewTab = { viewModel.addTab() },
                onToggleBookmark = {
                    if (isBookmarked) {
                        viewModel.removeBookmarkByUrl(currentUrl)
                        Toast.makeText(context, strings.bookmarkRemoved, Toast.LENGTH_SHORT).show()
                    } else {
                        viewModel.addOrUpdateBookmark(activeTab.title, currentUrl)
                        Toast.makeText(context, strings.bookmarkSaved, Toast.LENGTH_SHORT).show()
                    }
                    viewModel.setControlPanelVisible(false)
                },
                onShare = {
                    viewModel.setControlPanelVisible(false)
                    if (currentUrl.isNotBlank()) {
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, activeTab.title)
                            putExtra(Intent.EXTRA_TEXT, currentUrl)
                        }
                        runCatching { context.startActivity(Intent.createChooser(shareIntent, strings.share)) }
                    } else {
                        Toast.makeText(context, strings.noUrlToShare, Toast.LENGTH_SHORT).show()
                    }
                },
                onOpenSettings = { viewModel.navigateToScreen(ActiveScreen.SETTINGS) }
            )
        }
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

private fun startVortexDownload(
    context: Context,
    url: String,
    userAgent: String,
    contentDisposition: String,
    mimeType: String,
    startedMessage: String,
    failedMessage: String,
    onStarted: (String) -> Unit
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
        onStarted(fileName)
        Toast.makeText(context, "$startedMessage: $fileName", Toast.LENGTH_SHORT).show()
    }.onFailure {
        Toast.makeText(context, failedMessage, Toast.LENGTH_SHORT).show()
    }
}
