package com.lumio.browser.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.BookmarkRemove
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.lumio.browser.data.AppLanguage
import com.lumio.browser.ui.i18n.LocalPaperStrings
import com.lumio.browser.ui.theme.LocalPaperPalette

@Composable
fun PaperMenuDialog(
    canBookmarkCurrent: Boolean,
    isBookmarked: Boolean,
    canShare: Boolean,
    isDark: Boolean,
    language: AppLanguage,
    onDismiss: () -> Unit,
    onNewTab: () -> Unit,
    onToggleBookmark: () -> Unit,
    onOpenBookmarks: () -> Unit,
    onOpenHistory: () -> Unit,
    onShare: () -> Unit,
    onToggleDarkPaper: () -> Unit,
    onToggleLanguage: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val palette = LocalPaperPalette.current
    val strings = LocalPaperStrings.current

    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .paperCardSurface(
                        fillColor = palette.surface,
                        outlineColor = palette.ink,
                        shadowColor = palette.shadow,
                        cornerRadius = 20.dp,
                        borderWidth = 2.4.dp,
                        shadowOffsetX = 5.dp,
                        shadowOffsetY = 5.dp,
                        wobble = 1.2.dp,
                        seed = 1100
                    )
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = strings.appName,
                    style = MaterialTheme.typography.headlineSmall,
                    color = palette.ink
                )

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    PaperButton(
                        text = strings.newTab,
                        onClick = onNewTab,
                        containerColor = palette.mint,
                        icon = Icons.Rounded.Add,
                        seed = 1101,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("menu_new_tab")
                    )
                    if (canBookmarkCurrent) {
                        PaperButton(
                            text = if (isBookmarked) strings.removeBookmark else strings.addBookmark,
                            onClick = onToggleBookmark,
                            containerColor = palette.yellow,
                            icon = if (isBookmarked) Icons.Rounded.BookmarkRemove else Icons.Rounded.BookmarkAdd,
                            seed = 1102,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("menu_toggle_bookmark")
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    PaperButton(
                        text = strings.bookmarks,
                        onClick = onOpenBookmarks,
                        containerColor = palette.pink,
                        icon = Icons.Rounded.Bookmark,
                        seed = 1103,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("menu_bookmarks")
                    )
                    PaperButton(
                        text = strings.history,
                        onClick = onOpenHistory,
                        containerColor = palette.sky,
                        icon = Icons.Rounded.History,
                        seed = 1104,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("menu_history")
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    PaperButton(
                        text = if (isDark) strings.themeLight else strings.darkPaperToggle,
                        onClick = onToggleDarkPaper,
                        containerColor = palette.lavender,
                        icon = if (isDark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                        seed = 1105,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("menu_toggle_theme")
                    )
                    PaperButton(
                        text = if (language == AppLanguage.EN) strings.languagePersian else strings.languageEnglish,
                        onClick = onToggleLanguage,
                        containerColor = palette.yellow,
                        icon = Icons.Rounded.Language,
                        seed = 1106,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("menu_toggle_language")
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (canShare) {
                        PaperButton(
                            text = strings.share,
                            onClick = onShare,
                            containerColor = palette.surfaceAlt,
                            contentColor = palette.ink,
                            icon = Icons.Rounded.Share,
                            seed = 1107,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("menu_share")
                        )
                    }
                    PaperButton(
                        text = strings.settings,
                        onClick = onOpenSettings,
                        containerColor = palette.coral,
                        icon = Icons.Rounded.Settings,
                        seed = 1108,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("menu_settings")
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))
                PaperButton(
                    text = strings.close,
                    onClick = onDismiss,
                    containerColor = palette.surfaceAlt,
                    contentColor = palette.ink,
                    height = 46.dp,
                    seed = 1109,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            WashiTape(
                color = palette.sky,
                width = 68.dp,
                height = 17.dp,
                rotation = -4f,
                modifier = Modifier.offset(y = (-8).dp)
            )
        }
    }
}
