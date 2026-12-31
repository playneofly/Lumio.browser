package com.lumio.browser.data

import java.util.UUID

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK
}

enum class AppLanguage {
    EN,
    FA
}

enum class ActiveScreen {
    BROWSER,
    TABS,
    BOOKMARKS,
    HISTORY,
    SETTINGS
}

enum class TabContentMode {
    HOME,
    WEB,
    ERROR
}

enum class MascotMood {
    HAPPY,
    CURIOUS,
    SAD,
    OFFLINE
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
    val errorInfo: PageErrorInfo? = null,
    val lastUpdated: Long = System.currentTimeMillis()
)

fun defaultShortcuts(): List<ShortcutItem> = listOf(
    ShortcutItem(id = "sc_wiki", title = "Wikipedia", url = "https://www.wikipedia.org", colorIndex = 1),
    ShortcutItem(id = "sc_github", title = "GitHub", url = "https://github.com", colorIndex = 4),
    ShortcutItem(id = "sc_wiktionary", title = "Dictionary", url = "https://www.wiktionary.org", colorIndex = 0),
    ShortcutItem(id = "sc_mdn", title = "MDN", url = "https://developer.mozilla.org", colorIndex = 2),
    ShortcutItem(id = "sc_archive", title = "Archive", url = "https://archive.org", colorIndex = 5),
    ShortcutItem(id = "sc_osm", title = "Maps", url = "https://www.openstreetmap.org", colorIndex = 3)
)
