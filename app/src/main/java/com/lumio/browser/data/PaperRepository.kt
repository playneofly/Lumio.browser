package com.lumio.browser.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class PaperRepository(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadThemeMode(): ThemeMode {
        val raw = prefs.getString(KEY_THEME_MODE, ThemeMode.SYSTEM.name)
        return runCatching { ThemeMode.valueOf(raw ?: ThemeMode.SYSTEM.name) }.getOrDefault(ThemeMode.SYSTEM)
    }

    fun saveThemeMode(mode: ThemeMode) {
        prefs.edit().putString(KEY_THEME_MODE, mode.name).apply()
    }

    fun loadLanguage(): AppLanguage {
        val raw = prefs.getString(KEY_LANGUAGE, null)
        if (raw != null) {
            return runCatching { AppLanguage.valueOf(raw) }.getOrDefault(AppLanguage.EN)
        }
        val sysLang = java.util.Locale.getDefault().language
        return if (sysLang == "fa") AppLanguage.FA else AppLanguage.EN
    }

    fun saveLanguage(language: AppLanguage) {
        prefs.edit().putString(KEY_LANGUAGE, language.name).apply()
    }

    fun loadShortcuts(): List<ShortcutItem> {
        val raw = prefs.getString(KEY_SHORTCUTS, null) ?: return defaultShortcuts()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val title = obj.optString("title")
                    val url = obj.optString("url")
                    // Replace legacy Brave shortcut if it remained persisted from older version
                    if (title.equals("Brave", ignoreCase = true) && url.contains("brave.com", ignoreCase = true)) {
                        add(ShortcutItem(id = "sc_wiktionary", title = "Dictionary", url = "https://www.wiktionary.org", colorIndex = 0))
                    } else {
                        add(
                            ShortcutItem(
                                id = obj.optString("id"),
                                title = title,
                                url = url,
                                colorIndex = obj.optInt("colorIndex", i)
                            )
                        )
                    }
                }
            }.ifEmpty { defaultShortcuts() }
        }.getOrDefault(defaultShortcuts())
    }

    fun saveShortcuts(items: List<ShortcutItem>) {
        val arr = JSONArray()
        items.forEach { item ->
            arr.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("title", item.title)
                    put("url", item.url)
                    put("colorIndex", item.colorIndex)
                }
            )
        }
        prefs.edit().putString(KEY_SHORTCUTS, arr.toString()).apply()
    }

    fun loadTabs(): Pair<List<BrowserTab>, String?> {
        val raw = prefs.getString(KEY_TABS, null) ?: return emptyList<BrowserTab>() to null
        val activeId = prefs.getString(KEY_ACTIVE_TAB_ID, null)
        val list = runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val rawMode = obj.optString("contentMode", TabContentMode.HOME.name)
                    val mode = when (rawMode) {
                        TabContentMode.WEB.name -> TabContentMode.WEB
                        else -> TabContentMode.HOME
                    }
                    add(
                        BrowserTab(
                            id = obj.optString("id"),
                            title = obj.optString("title"),
                            url = obj.optString("url"),
                            searchQuery = obj.optString("searchQuery"),
                            contentMode = mode,
                            colorIndex = obj.optInt("colorIndex", i),
                            lastUpdated = obj.optLong("lastUpdated", System.currentTimeMillis())
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
        return list to activeId
    }

    fun saveTabs(tabs: List<BrowserTab>, activeTabId: String) {
        val arr = JSONArray()
        tabs.forEach { tab ->
            arr.put(
                JSONObject().apply {
                    put("id", tab.id)
                    put("title", tab.title)
                    put("url", tab.url)
                    put("searchQuery", tab.searchQuery)
                    put("contentMode", tab.contentMode.name)
                    put("colorIndex", tab.colorIndex)
                    put("lastUpdated", tab.lastUpdated)
                }
            )
        }
        prefs.edit()
            .putString(KEY_TABS, arr.toString())
            .putString(KEY_ACTIVE_TAB_ID, activeTabId)
            .apply()
    }

    fun loadBookmarks(): List<BookmarkItem> {
        val raw = prefs.getString(KEY_BOOKMARKS, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    add(
                        BookmarkItem(
                            id = obj.optString("id"),
                            title = obj.optString("title"),
                            url = obj.optString("url"),
                            colorIndex = obj.optInt("colorIndex", i),
                            createdAt = obj.optLong("createdAt", System.currentTimeMillis())
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun saveBookmarks(items: List<BookmarkItem>) {
        val arr = JSONArray()
        items.forEach { item ->
            arr.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("title", item.title)
                    put("url", item.url)
                    put("colorIndex", item.colorIndex)
                    put("createdAt", item.createdAt)
                }
            )
        }
        prefs.edit().putString(KEY_BOOKMARKS, arr.toString()).apply()
    }

    fun loadHistory(): List<HistoryItem> {
        val raw = prefs.getString(KEY_HISTORY, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    add(
                        HistoryItem(
                            id = obj.optString("id"),
                            title = obj.optString("title"),
                            url = obj.optString("url"),
                            visitedAt = obj.optLong("visitedAt", System.currentTimeMillis())
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun saveHistory(items: List<HistoryItem>) {
        val arr = JSONArray()
        items.take(300).forEach { item ->
            arr.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("title", item.title)
                    put("url", item.url)
                    put("visitedAt", item.visitedAt)
                }
            )
        }
        prefs.edit().putString(KEY_HISTORY, arr.toString()).apply()
    }

    fun clearHistory() {
        prefs.edit().remove(KEY_HISTORY).apply()
    }

    fun clearBookmarks() {
        prefs.edit().remove(KEY_BOOKMARKS).apply()
    }

    fun clearTabs() {
        prefs.edit().remove(KEY_TABS).remove(KEY_ACTIVE_TAB_ID).apply()
    }

    fun clearAll() {
        prefs.edit()
            .remove(KEY_HISTORY)
            .remove(KEY_BOOKMARKS)
            .remove(KEY_TABS)
            .remove(KEY_ACTIVE_TAB_ID)
            .remove(KEY_SHORTCUTS)
            .remove(LEGACY_API_KEY)
            .apply()
    }

    private companion object {
        const val PREFS_NAME = "paper_browser_prefs"
        const val LEGACY_API_KEY = "brave_api_key"
        const val KEY_THEME_MODE = "theme_mode"
        const val KEY_LANGUAGE = "language"
        const val KEY_SHORTCUTS = "shortcuts"
        const val KEY_TABS = "tabs"
        const val KEY_ACTIVE_TAB_ID = "active_tab_id"
        const val KEY_BOOKMARKS = "bookmarks"
        const val KEY_HISTORY = "history"
    }
}
