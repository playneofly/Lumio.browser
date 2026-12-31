package com.lumio.browser.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class VortexRepository(context: Context) {
    // Reuse existing preferences store so user bookmarks, history, tabs, and language are preserved.
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadAccentPreset(): AccentPreset {
        val raw = prefs.getString(KEY_ACCENT, AccentPreset.CRIMSON.name)
        return runCatching { AccentPreset.valueOf(raw ?: AccentPreset.CRIMSON.name) }
            .getOrDefault(AccentPreset.CRIMSON)
    }

    fun saveAccentPreset(preset: AccentPreset) {
        prefs.edit().putString(KEY_ACCENT, preset.name).apply()
    }

    fun loadEffectsEnabled(): Boolean = prefs.getBoolean(KEY_EFFECTS_ENABLED, true)

    fun saveEffectsEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_EFFECTS_ENABLED, enabled).apply()
    }

    fun loadSoundsEnabled(): Boolean = prefs.getBoolean(KEY_SOUNDS_ENABLED, false)

    fun saveSoundsEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_SOUNDS_ENABLED, enabled).apply()
    }

    fun loadHapticsEnabled(): Boolean = prefs.getBoolean(KEY_HAPTICS_ENABLED, true)

    fun saveHapticsEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_HAPTICS_ENABLED, enabled).apply()
    }

    fun loadAdBlockEnabled(): Boolean = prefs.getBoolean(KEY_AD_BLOCK_ENABLED, true)

    fun saveAdBlockEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_AD_BLOCK_ENABLED, enabled).apply()
    }

    fun loadTotalBlockedCount(): Int = prefs.getInt(KEY_BLOCKED_COUNT, 0)

    fun saveTotalBlockedCount(count: Int) {
        prefs.edit().putInt(KEY_BLOCKED_COUNT, count.coerceAtLeast(0)).apply()
    }

    fun loadLanguage(): AppLanguage {
        val raw = prefs.getString(KEY_LANGUAGE, null)
        if (raw != null) {
            return runCatching { AppLanguage.valueOf(raw) }.getOrDefault(AppLanguage.EN)
        }
        return if (java.util.Locale.getDefault().language == "fa") AppLanguage.FA else AppLanguage.EN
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
                    add(
                        ShortcutItem(
                            id = obj.optString("id"),
                            title = obj.optString("title"),
                            url = obj.optString("url"),
                            colorIndex = obj.optInt("colorIndex", i)
                        )
                    )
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
                    val mode = if (obj.optString("contentMode") == TabContentMode.WEB.name) {
                        TabContentMode.WEB
                    } else {
                        TabContentMode.HOME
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

    fun loadDownloads(): List<DownloadItem> {
        val raw = prefs.getString(KEY_DOWNLOADS, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    add(
                        DownloadItem(
                            id = obj.optString("id"),
                            fileName = obj.optString("fileName"),
                            url = obj.optString("url"),
                            mimeType = obj.optString("mimeType"),
                            timestamp = obj.optLong("timestamp", System.currentTimeMillis())
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun saveDownloads(items: List<DownloadItem>) {
        val arr = JSONArray()
        items.take(150).forEach { item ->
            arr.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("fileName", item.fileName)
                    put("url", item.url)
                    put("mimeType", item.mimeType)
                    put("timestamp", item.timestamp)
                }
            )
        }
        prefs.edit().putString(KEY_DOWNLOADS, arr.toString()).apply()
    }

    fun clearHistory() = prefs.edit().remove(KEY_HISTORY).apply()
    fun clearBookmarks() = prefs.edit().remove(KEY_BOOKMARKS).apply()
    fun clearDownloads() = prefs.edit().remove(KEY_DOWNLOADS).apply()
    fun clearTabs() = prefs.edit().remove(KEY_TABS).remove(KEY_ACTIVE_TAB_ID).apply()

    fun clearAll() {
        prefs.edit()
            .remove(KEY_HISTORY)
            .remove(KEY_BOOKMARKS)
            .remove(KEY_DOWNLOADS)
            .remove(KEY_TABS)
            .remove(KEY_ACTIVE_TAB_ID)
            .remove(KEY_SHORTCUTS)
            .remove(KEY_BLOCKED_COUNT)
            .apply()
    }

    private companion object {
        const val PREFS_NAME = "paper_browser_prefs"
        const val KEY_ACCENT = "vortex_accent"
        const val KEY_EFFECTS_ENABLED = "vortex_effects_enabled"
        const val KEY_SOUNDS_ENABLED = "vortex_sounds_enabled"
        const val KEY_HAPTICS_ENABLED = "vortex_haptics_enabled"
        const val KEY_AD_BLOCK_ENABLED = "vortex_adblock_enabled"
        const val KEY_BLOCKED_COUNT = "vortex_blocked_count"
        const val KEY_LANGUAGE = "language"
        const val KEY_SHORTCUTS = "shortcuts"
        const val KEY_TABS = "tabs"
        const val KEY_ACTIVE_TAB_ID = "active_tab_id"
        const val KEY_BOOKMARKS = "bookmarks"
        const val KEY_HISTORY = "history"
        const val KEY_DOWNLOADS = "downloads"
    }
}
