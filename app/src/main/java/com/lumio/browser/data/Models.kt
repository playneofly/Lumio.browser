package com.lumio.browser.data

import java.util.UUID

enum class AccentPreset(val hex: Long) {
    CRIMSON(0xFFFF2A54),
    PURPLE(0xFFA855F7),
    CYAN(0xFF00E5FF),
    GREEN(0xFF00E676)
}

enum class AppLanguage {
    EN,
    FA
}

enum class ActiveScreen {
    BROWSER,
    TABS,
    SETTINGS
}

enum class SidePanelTab {
    BOOKMARKS,
    HISTORY,
    DOWNLOADS
}

enum class TabContentMode {
    HOME,
    WEB,
    ERROR
}

data class ShortcutItem(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val url: String,
    val colorIndex: Int = 0
)

data class BookmarkItem(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val url: String,
    val colorIndex: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

data class HistoryItem(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val url: String,
    val visitedAt: Long = System.currentTimeMillis()
)

data class DownloadItem(
    val id: String = UUID.randomUUID().toString(),
    val fileName: String,
    val url: String,
    val mimeType: String,
    val timestamp: Long = System.currentTimeMillis()
)

data class PageErrorInfo(
    val url: String,
    val description: String,
    val isOffline: Boolean
)

data class BrowserTab(
    val id: String = UUID.randomUUID().toString(),
    val title: String = "",
    val url: String = "",
    val searchQuery: String = "",
    val contentMode: TabContentMode = TabContentMode.HOME,
    val colorIndex: Int = 0,
    val canGoBack: Boolean = false,
    val canGoForward: Boolean = false,
    val isLoading: Boolean = false,
    val progress: Int = 0,
    val blockedOnTab: Int = 0,
    val errorInfo: PageErrorInfo? = null,
    val lastUpdated: Long = System.currentTimeMillis()
)

fun defaultShortcuts(): List<ShortcutItem> = listOf(
    ShortcutItem(id = "sc_wiki", title = "Wikipedia", url = "https://www.wikipedia.org", colorIndex = 0),
    ShortcutItem(id = "sc_github", title = "GitHub", url = "https://github.com", colorIndex = 1),
    ShortcutItem(id = "sc_twitch", title = "Twitch", url = "https://www.twitch.tv", colorIndex = 2),
    ShortcutItem(id = "sc_mdn", title = "MDN", url = "https://developer.mozilla.org", colorIndex = 3),
    ShortcutItem(id = "sc_archive", title = "Archive", url = "https://archive.org", colorIndex = 0),
    ShortcutItem(id = "sc_osm", title = "Maps", url = "https://www.openstreetmap.org", colorIndex = 1)
)
