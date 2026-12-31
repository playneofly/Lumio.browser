package com.lumio.browser.ui

import android.app.Application
import android.webkit.CookieManager
import androidx.lifecycle.AndroidViewModel
import com.lumio.browser.data.AccentPreset
import com.lumio.browser.data.ActiveScreen
import com.lumio.browser.data.AppLanguage
import com.lumio.browser.data.BookmarkItem
import com.lumio.browser.data.BrowserTab
import com.lumio.browser.data.DownloadItem
import com.lumio.browser.data.HistoryItem
import com.lumio.browser.data.PageErrorInfo
import com.lumio.browser.data.ShortcutItem
import com.lumio.browser.data.SidePanelTab
import com.lumio.browser.data.TabContentMode
import com.lumio.browser.data.VortexRepository
import com.lumio.browser.data.defaultShortcuts
import com.lumio.browser.search.UrlUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class VortexUiState(
    val tabs: List<BrowserTab> = listOf(BrowserTab(colorIndex = 0)),
    val activeTabId: String = "",
    val activeScreen: ActiveScreen = ActiveScreen.BROWSER,
    val shortcuts: List<ShortcutItem> = defaultShortcuts(),
    val bookmarks: List<BookmarkItem> = emptyList(),
    val history: List<HistoryItem> = emptyList(),
    val downloads: List<DownloadItem> = emptyList(),
    val accentPreset: AccentPreset = AccentPreset.CRIMSON,
    val effectsEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val soundsEnabled: Boolean = false,
    val adBlockEnabled: Boolean = true,
    val totalBlockedCount: Int = 0,
    val language: AppLanguage = AppLanguage.EN,
    val showSidePanel: Boolean = false,
    val sidePanelTab: SidePanelTab = SidePanelTab.BOOKMARKS,
    val showControlPanel: Boolean = false,
    val showAddBookmarkDialog: Boolean = false
) {
    val activeTab: BrowserTab
        get() = tabs.firstOrNull { it.id == activeTabId } ?: tabs.first()
}

class VortexViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = VortexRepository(application.applicationContext)

    private val _uiState = MutableStateFlow(loadInitialState())
    val uiState: StateFlow<VortexUiState> = _uiState.asStateFlow()

    private fun loadInitialState(): VortexUiState {
        val (loadedTabs, savedActiveId) = repository.loadTabs()
        val tabs = if (loadedTabs.isNotEmpty()) loadedTabs else listOf(BrowserTab(colorIndex = 0))
        val activeId = savedActiveId?.takeIf { id -> tabs.any { it.id == id } } ?: tabs.first().id
        return VortexUiState(
            tabs = tabs,
            activeTabId = activeId,
            shortcuts = repository.loadShortcuts(),
            bookmarks = repository.loadBookmarks(),
            history = repository.loadHistory(),
            downloads = repository.loadDownloads(),
            accentPreset = repository.loadAccentPreset(),
            effectsEnabled = repository.loadEffectsEnabled(),
            hapticsEnabled = repository.loadHapticsEnabled(),
            soundsEnabled = repository.loadSoundsEnabled(),
            adBlockEnabled = repository.loadAdBlockEnabled(),
            totalBlockedCount = repository.loadTotalBlockedCount(),
            language = repository.loadLanguage()
        )
    }

    private fun persistTabs() {
        val s = _uiState.value
        repository.saveTabs(s.tabs, s.activeTabId)
    }

    private fun updateTab(tabId: String, transform: (BrowserTab) -> BrowserTab) {
        _uiState.update { state ->
            state.copy(tabs = state.tabs.map { if (it.id == tabId) transform(it) else it })
        }
    }

    fun navigateToScreen(screen: ActiveScreen) {
        _uiState.update { it.copy(activeScreen = screen, showSidePanel = false, showControlPanel = false) }
    }

    fun openSidePanel(tab: SidePanelTab = _uiState.value.sidePanelTab) {
        _uiState.update { it.copy(showSidePanel = true, sidePanelTab = tab, showControlPanel = false) }
    }

    fun closeSidePanel() {
        _uiState.update { it.copy(showSidePanel = false) }
    }

    fun setSidePanelTab(tab: SidePanelTab) {
        _uiState.update { it.copy(sidePanelTab = tab) }
    }

    fun setControlPanelVisible(visible: Boolean) {
        _uiState.update { it.copy(showControlPanel = visible, showSidePanel = if (visible) false else it.showSidePanel) }
    }

    fun setAddBookmarkDialogVisible(visible: Boolean) {
        _uiState.update { it.copy(showAddBookmarkDialog = visible) }
    }

    fun addTab(initialUrl: String? = null) {
        val nextColor = _uiState.value.tabs.size
        val tab = if (!initialUrl.isNullOrBlank()) {
            val normalized = UrlUtils.normalizeUrl(initialUrl)
            val query = UrlUtils.extractSearchQuery(normalized).orEmpty()
            BrowserTab(
                url = normalized,
                searchQuery = query,
                title = query.ifBlank { UrlUtils.extractDisplayDomain(normalized) },
                contentMode = TabContentMode.WEB,
                colorIndex = nextColor,
                isLoading = true
            )
        } else {
            BrowserTab(colorIndex = nextColor, contentMode = TabContentMode.HOME)
        }
        _uiState.update {
            it.copy(
                tabs = it.tabs + tab,
                activeTabId = tab.id,
                activeScreen = ActiveScreen.BROWSER,
                showSidePanel = false,
                showControlPanel = false
            )
        }
        persistTabs()
    }

    fun selectTab(tabId: String) {
        _uiState.update {
            if (it.tabs.none { t -> t.id == tabId }) it
            else it.copy(activeTabId = tabId, activeScreen = ActiveScreen.BROWSER)
        }
        persistTabs()
    }

    fun closeTab(tabId: String) {
        _uiState.update { state ->
            val remaining = state.tabs.filterNot { it.id == tabId }
            if (remaining.isEmpty()) {
                val fresh = BrowserTab(colorIndex = 0)
                state.copy(tabs = listOf(fresh), activeTabId = fresh.id)
            } else {
                val nextActive = if (state.activeTabId == tabId) remaining.last().id else state.activeTabId
                state.copy(tabs = remaining, activeTabId = nextActive)
            }
        }
        persistTabs()
    }

    fun submitInput(rawInput: String, targetTabId: String = _uiState.value.activeTabId): String? {
        val trimmed = rawInput.trim()
        if (trimmed.isEmpty()) return null
        return if (UrlUtils.isLikelyUrl(trimmed)) {
            val url = UrlUtils.normalizeUrl(trimmed)
            openUrl(url, UrlUtils.extractDisplayDomain(url), targetTabId)
            url
        } else {
            val searchUrl = UrlUtils.buildSearchUrl(trimmed)
            openUrl(searchUrl, trimmed, targetTabId, searchQueryOverride = trimmed)
            searchUrl
        }
    }

    fun openUrl(
        url: String,
        title: String = "",
        targetTabId: String = _uiState.value.activeTabId,
        searchQueryOverride: String? = null
    ) {
        val normalized = UrlUtils.normalizeUrl(url)
        val extractedQuery = searchQueryOverride ?: UrlUtils.extractSearchQuery(normalized).orEmpty()
        val displayTitle = extractedQuery.ifBlank { title.ifBlank { UrlUtils.extractDisplayDomain(normalized) } }
        updateTab(targetTabId) {
            it.copy(
                url = normalized,
                searchQuery = extractedQuery,
                title = displayTitle,
                contentMode = TabContentMode.WEB,
                isLoading = true,
                progress = 10,
                blockedOnTab = 0,
                errorInfo = null,
                lastUpdated = System.currentTimeMillis()
            )
        }
        _uiState.update {
            it.copy(
                activeTabId = targetTabId,
                activeScreen = ActiveScreen.BROWSER,
                showSidePanel = false,
                showControlPanel = false
            )
        }
        persistTabs()
    }

    fun goHome(tabId: String = _uiState.value.activeTabId) {
        updateTab(tabId) {
            it.copy(
                title = "",
                url = "",
                searchQuery = "",
                contentMode = TabContentMode.HOME,
                isLoading = false,
                progress = 0,
                blockedOnTab = 0,
                errorInfo = null,
                canGoBack = false,
                canGoForward = false
            )
        }
        _uiState.update { it.copy(activeScreen = ActiveScreen.BROWSER, showSidePanel = false, showControlPanel = false) }
        persistTabs()
    }

    fun recordBlockedRequest(tabId: String) {
        _uiState.update { state ->
            val newTotal = state.totalBlockedCount + 1
            repository.saveTotalBlockedCount(newTotal)
            state.copy(
                totalBlockedCount = newTotal,
                tabs = state.tabs.map { if (it.id == tabId) it.copy(blockedOnTab = it.blockedOnTab + 1) else it }
            )
        }
    }

    fun onWebPageStarted(tabId: String, url: String) {
        val query = UrlUtils.extractSearchQuery(url).orEmpty()
        updateTab(tabId) {
            if (it.contentMode == TabContentMode.WEB || it.contentMode == TabContentMode.ERROR) {
                it.copy(
                    url = url,
                    searchQuery = query,
                    title = if (query.isNotBlank()) query else it.title,
                    contentMode = TabContentMode.WEB,
                    isLoading = true,
                    progress = 15,
                    errorInfo = null
                )
            } else it
        }
    }

    fun onWebPageFinished(tabId: String, url: String, title: String, canBack: Boolean, canForward: Boolean) {
        val query = UrlUtils.extractSearchQuery(url).orEmpty()
        var shouldRecord = false
        var recordTitle = title
        updateTab(tabId) { tab ->
            if (tab.contentMode == TabContentMode.WEB) {
                val safeTitle = if (query.isNotBlank()) query else title.ifBlank { tab.title.ifBlank { UrlUtils.extractDisplayDomain(url) } }
                recordTitle = safeTitle
                shouldRecord = url.startsWith("http://") || url.startsWith("https://")
                tab.copy(
                    url = url,
                    searchQuery = query,
                    title = safeTitle,
                    isLoading = false,
                    progress = 100,
                    canGoBack = canBack,
                    canGoForward = canForward,
                    lastUpdated = System.currentTimeMillis()
                )
            } else tab
        }
        if (shouldRecord) {
            addHistoryEntry(recordTitle, url)
        }
        persistTabs()
    }

    fun onWebProgressChanged(tabId: String, progress: Int) {
        updateTab(tabId) { tab ->
            if (tab.contentMode == TabContentMode.WEB) {
                tab.copy(progress = progress, isLoading = progress < 100)
            } else tab
        }
    }

    fun onWebTitleReceived(tabId: String, title: String) {
        updateTab(tabId) { tab ->
            if (tab.contentMode == TabContentMode.WEB && tab.searchQuery.isBlank() && title.isNotBlank()) {
                tab.copy(title = title)
            } else tab
        }
    }

    fun onWebError(tabId: String, error: PageErrorInfo) {
        updateTab(tabId) {
            it.copy(isLoading = false, progress = 0, contentMode = TabContentMode.ERROR, errorInfo = error)
        }
    }

    // Shortcuts
    fun saveShortcut(id: String?, title: String, url: String) {
        val normalized = UrlUtils.normalizeUrl(url)
        _uiState.update { state ->
            val updated = if (id != null) {
                state.shortcuts.map { if (it.id == id) it.copy(title = title, url = normalized) else it }
            } else {
                state.shortcuts + ShortcutItem(title = title, url = normalized, colorIndex = state.shortcuts.size)
            }
            repository.saveShortcuts(updated)
            state.copy(shortcuts = updated)
        }
    }

    fun deleteShortcut(id: String) {
        _uiState.update { state ->
            val updated = state.shortcuts.filterNot { it.id == id }
            repository.saveShortcuts(updated)
            state.copy(shortcuts = updated)
        }
    }

    // Bookmarks
    fun isUrlBookmarked(url: String): Boolean {
        if (url.isBlank()) return false
        return _uiState.value.bookmarks.any { it.url.equals(url, ignoreCase = true) }
    }

    fun addOrUpdateBookmark(title: String, url: String) {
        val normalized = UrlUtils.normalizeUrl(url)
        _uiState.update { state ->
            val idx = state.bookmarks.indexOfFirst { it.url.equals(normalized, ignoreCase = true) }
            val updated = if (idx >= 0) {
                state.bookmarks.mapIndexed { i, item ->
                    if (i == idx) item.copy(title = title.ifBlank { item.title }) else item
                }
            } else {
                listOf(BookmarkItem(title = title.ifBlank { UrlUtils.extractDisplayDomain(normalized) }, url = normalized)) + state.bookmarks
            }
            repository.saveBookmarks(updated)
            state.copy(bookmarks = updated, showAddBookmarkDialog = false)
        }
    }

    fun removeBookmark(id: String) {
        _uiState.update { state ->
            val updated = state.bookmarks.filterNot { it.id == id }
            repository.saveBookmarks(updated)
            state.copy(bookmarks = updated)
        }
    }

    fun removeBookmarkByUrl(url: String) {
        _uiState.update { state ->
            val updated = state.bookmarks.filterNot { it.url.equals(url, ignoreCase = true) }
            repository.saveBookmarks(updated)
            state.copy(bookmarks = updated)
        }
    }

    // History
    private fun addHistoryEntry(title: String, url: String) {
        _uiState.update { state ->
            val latest = state.history.firstOrNull()
            if (latest != null && latest.url == url && System.currentTimeMillis() - latest.visitedAt < 15_000) {
                return@update state
            }
            val updated = (listOf(HistoryItem(title = title, url = url)) + state.history).take(300)
            repository.saveHistory(updated)
            state.copy(history = updated)
        }
    }

    fun deleteHistoryItem(id: String) {
        _uiState.update { state ->
            val updated = state.history.filterNot { it.id == id }
            repository.saveHistory(updated)
            state.copy(history = updated)
        }
    }

    // Downloads
    fun recordDownload(fileName: String, url: String, mimeType: String) {
        _uiState.update { state ->
            val updated = (listOf(DownloadItem(fileName = fileName, url = url, mimeType = mimeType)) + state.downloads).take(150)
            repository.saveDownloads(updated)
            state.copy(downloads = updated)
        }
    }

    fun deleteDownload(id: String) {
        _uiState.update { state ->
            val updated = state.downloads.filterNot { it.id == id }
            repository.saveDownloads(updated)
            state.copy(downloads = updated)
        }
    }

    // Settings
    fun setAccentPreset(preset: AccentPreset) {
        repository.saveAccentPreset(preset)
        _uiState.update { it.copy(accentPreset = preset) }
    }

    fun setEffectsEnabled(enabled: Boolean) {
        repository.saveEffectsEnabled(enabled)
        _uiState.update { it.copy(effectsEnabled = enabled) }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        repository.saveHapticsEnabled(enabled)
        _uiState.update { it.copy(hapticsEnabled = enabled) }
    }

    fun setSoundsEnabled(enabled: Boolean) {
        repository.saveSoundsEnabled(enabled)
        _uiState.update { it.copy(soundsEnabled = enabled) }
    }

    fun setAdBlockEnabled(enabled: Boolean) {
        repository.saveAdBlockEnabled(enabled)
        _uiState.update { it.copy(adBlockEnabled = enabled) }
    }

    fun setLanguage(language: AppLanguage) {
        repository.saveLanguage(language)
        _uiState.update { it.copy(language = language) }
    }

    fun clearHistory() {
        repository.clearHistory()
        _uiState.update { it.copy(history = emptyList()) }
    }

    fun clearBookmarks() {
        repository.clearBookmarks()
        _uiState.update { it.copy(bookmarks = emptyList()) }
    }

    fun clearDownloads() {
        repository.clearDownloads()
        _uiState.update { it.copy(downloads = emptyList()) }
    }

    fun clearTabs() {
        repository.clearTabs()
        val fresh = BrowserTab(colorIndex = 0)
        _uiState.update { it.copy(tabs = listOf(fresh), activeTabId = fresh.id) }
        persistTabs()
    }

    fun clearCacheCookies(onClearWebViews: () -> Unit) {
        runCatching {
            CookieManager.getInstance().removeAllCookies(null)
            CookieManager.getInstance().flush()
        }
        onClearWebViews()
    }

    fun clearAllData(onClearWebViews: () -> Unit) {
        repository.clearAll()
        clearCacheCookies(onClearWebViews)
        val fresh = BrowserTab(colorIndex = 0)
        _uiState.update {
            it.copy(
                tabs = listOf(fresh),
                activeTabId = fresh.id,
                bookmarks = emptyList(),
                history = emptyList(),
                downloads = emptyList(),
                shortcuts = defaultShortcuts(),
                totalBlockedCount = 0
            )
        }
        persistTabs()
    }

    fun handleBackPressed(webCanGoBack: Boolean, webGoBack: () -> Unit): Boolean {
        val s = _uiState.value
        if (s.showAddBookmarkDialog) {
            setAddBookmarkDialogVisible(false)
            return true
        }
        if (s.showControlPanel) {
            setControlPanelVisible(false)
            return true
        }
        if (s.showSidePanel) {
            closeSidePanel()
            return true
        }
        if (s.activeScreen != ActiveScreen.BROWSER) {
            navigateToScreen(ActiveScreen.BROWSER)
            return true
        }
        val tab = s.activeTab
        if (tab.contentMode == TabContentMode.WEB && webCanGoBack) {
            webGoBack()
            return true
        }
        if (tab.contentMode == TabContentMode.WEB || tab.contentMode == TabContentMode.ERROR) {
            goHome(tab.id)
            return true
        }
        return false
    }
}
