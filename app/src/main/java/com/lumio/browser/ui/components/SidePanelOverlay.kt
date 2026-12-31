package com.lumio.browser.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.lumio.browser.data.BookmarkItem
import com.lumio.browser.data.DownloadItem
import com.lumio.browser.data.HistoryItem
import com.lumio.browser.data.SidePanelTab
import com.lumio.browser.search.UrlUtils
import com.lumio.browser.ui.i18n.LocalVortexStrings
import com.lumio.browser.ui.theme.LocalVortexEffects
import com.lumio.browser.ui.theme.LocalVortexPalette
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SidePanelOverlay(
    visible: Boolean,
    selectedTab: SidePanelTab,
    bookmarks: List<BookmarkItem>,
    history: List<HistoryItem>,
    downloads: List<DownloadItem>,
    onSelectTab: (SidePanelTab) -> Unit,
    onDismiss: () -> Unit,
    onOpenUrl: (String, String) -> Unit,
    onAddBookmark: (String, String) -> Unit,
    onDeleteBookmark: (String) -> Unit,
    onDeleteHistory: (String) -> Unit,
    onClearHistory: () -> Unit,
    onDeleteDownload: (String) -> Unit,
    onClearDownloads: () -> Unit
) {
    val palette = LocalVortexPalette.current
    val strings = LocalVortexStrings.current
    val effects = LocalVortexEffects.current
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val timeFmt = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }
    var showAddDialog by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.62f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismiss
                    )
            )
        }

        AnimatedVisibility(
            visible = visible,
            enter = slideInHorizontally { full -> if (isRtl) full else -full },
            exit = slideOutHorizontally { full -> if (isRtl) full else -full },
            modifier = Modifier.align(Alignment.CenterStart)
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 340.dp)
                    .fillMaxWidth(0.86f)
                    .fillMaxHeight()
                    .vortexPanel(
                        fillColor = palette.surface,
                        borderColor = palette.accent,
                        glowColor = palette.accentGlow,
                        cutSize = 0.dp,
                        borderWidth = 1.4.dp,
                        glowEnabled = effects.effectsEnabled
                    )
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.sidePanel.uppercase(),
                        style = MaterialTheme.typography.headlineSmall,
                        color = palette.textPrimary
                    )
                    VortexIconButton(
                        icon = Icons.Rounded.Close,
                        contentDescription = strings.close,
                        onClick = onDismiss,
                        visualSize = 36.dp
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Panel Tabs
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SideTabPill(
                        label = strings.bookmarks,
                        icon = Icons.Rounded.Bookmark,
                        selected = selectedTab == SidePanelTab.BOOKMARKS,
                        onClick = { onSelectTab(SidePanelTab.BOOKMARKS) },
                        modifier = Modifier.weight(1f)
                    )
                    SideTabPill(
                        label = strings.history,
                        icon = Icons.Rounded.History,
                        selected = selectedTab == SidePanelTab.HISTORY,
                        onClick = { onSelectTab(SidePanelTab.HISTORY) },
                        modifier = Modifier.weight(1f)
                    )
                    SideTabPill(
                        label = strings.downloads,
                        icon = Icons.Rounded.Download,
                        selected = selectedTab == SidePanelTab.DOWNLOADS,
                        onClick = { onSelectTab(SidePanelTab.DOWNLOADS) },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                when (selectedTab) {
                    SidePanelTab.BOOKMARKS -> {
                        VortexButton(
                            text = strings.addBookmark,
                            onClick = { showAddDialog = true },
                            icon = Icons.Rounded.Add,
                            height = 46.dp,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        if (bookmarks.isEmpty()) {
                            EmptyPanelState(strings.emptyBookmarks)
                        } else {
                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                contentPadding = PaddingValues(bottom = 16.dp)
                            ) {
                                items(bookmarks, key = { it.id }) { bm ->
                                    val sub = if (UrlUtils.isSearchResultPage(bm.url)) {
                                        strings.searchResultsLabel
                                    } else {
                                        UrlUtils.extractDisplayDomain(bm.url)
                                    }
                                    SideItemRow(
                                        title = bm.title,
                                        subtitle = sub,
                                        onClick = { onOpenUrl(bm.url, bm.title) },
                                        onDelete = { onDeleteBookmark(bm.id) }
                                    )
                                }
                            }
                        }
                    }

                    SidePanelTab.HISTORY -> {
                        if (history.isNotEmpty()) {
                            VortexButton(
                                text = strings.clearHistory,
                                onClick = onClearHistory,
                                accent = false,
                                icon = Icons.Rounded.DeleteSweep,
                                height = 46.dp,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                        }
                        if (history.isEmpty()) {
                            EmptyPanelState(strings.emptyHistory)
                        } else {
                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                contentPadding = PaddingValues(bottom = 16.dp)
                            ) {
                                items(history, key = { it.id }) { item ->
                                    val sub = if (UrlUtils.isSearchResultPage(item.url)) {
                                        strings.searchResultsLabel
                                    } else {
                                        UrlUtils.extractDisplayDomain(item.url)
                                    }
                                    SideItemRow(
                                        title = item.title,
                                        subtitle = "$sub · ${timeFmt.format(Date(item.visitedAt))}",
                                        onClick = { onOpenUrl(item.url, item.title) },
                                        onDelete = { onDeleteHistory(item.id) }
                                    )
                                }
                            }
                        }
                    }

                    SidePanelTab.DOWNLOADS -> {
                        if (downloads.isNotEmpty()) {
                            VortexButton(
                                text = strings.clearDownloads,
                                onClick = onClearDownloads,
                                accent = false,
                                icon = Icons.Rounded.DeleteSweep,
                                height = 46.dp,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                        }
                        if (downloads.isEmpty()) {
                            EmptyPanelState(strings.emptyDownloads)
                        } else {
                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                contentPadding = PaddingValues(bottom = 16.dp)
                            ) {
                                items(downloads, key = { it.id }) { dl ->
                                    SideItemRow(
                                        title = dl.fileName,
                                        subtitle = "${UrlUtils.extractDisplayDomain(dl.url)} · ${timeFmt.format(Date(dl.timestamp))}",
                                        onClick = { onOpenUrl(dl.url, dl.fileName) },
                                        onDelete = { onDeleteDownload(dl.id) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddBookmarkDialog(
            initialTitle = "",
            initialUrl = "https://",
            onDismiss = { showAddDialog = false },
            onSave = { title, url ->
                onAddBookmark(title, url)
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun SideTabPill(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalVortexPalette.current
    Column(
        modifier = modifier
            .vortexPanel(
                fillColor = if (selected) palette.accentSoft else palette.surfaceElevated,
                borderColor = if (selected) palette.accent else palette.surfaceStroke,
                cutSize = 7.dp,
                borderWidth = 1.2.dp,
                glowEnabled = false
            )
            .clip(CutCornerShape(topStart = 7.dp, bottomEnd = 7.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Tab,
                onClick = onClick
            )
            .padding(vertical = 8.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (selected) palette.accent else palette.textMuted,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) palette.accent else palette.textMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SideItemRow(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val palette = LocalVortexPalette.current
    val strings = LocalVortexStrings.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .vortexPanel(
                fillColor = palette.surfaceElevated,
                borderColor = palette.surfaceStroke,
                cutSize = 8.dp,
                borderWidth = 1.dp,
                glowEnabled = false
            )
            .clip(CutCornerShape(topStart = 8.dp, bottomEnd = 8.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Button,
                onClick = onClick
            )
            .padding(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = palette.textMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        VortexIconButton(
            icon = Icons.Rounded.Delete,
            contentDescription = strings.delete,
            onClick = onDelete,
            visualSize = 32.dp
        )
    }
}

@Composable
private fun EmptyPanelState(text: String) {
    val palette = LocalVortexPalette.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 36.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = palette.textMuted
        )
    }
}

@Composable
fun AddBookmarkDialog(
    initialTitle: String,
    initialUrl: String,
    onDismiss: () -> Unit,
    onSave: (title: String, url: String) -> Unit
) {
    val palette = LocalVortexPalette.current
    val strings = LocalVortexStrings.current
    var title by remember(initialTitle) { mutableStateOf(initialTitle) }
    var url by remember(initialUrl) { mutableStateOf(initialUrl) }

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .vortexPanel(
                    fillColor = palette.surface,
                    borderColor = palette.accent,
                    glowColor = palette.accentGlow,
                    cutSize = 14.dp,
                    borderWidth = 1.6.dp
                )
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = strings.addBookmarkTitle,
                style = MaterialTheme.typography.headlineSmall,
                color = palette.textPrimary
            )
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text(strings.titleLabel) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = url,
                onValueChange = { url = it },
                label = { Text(strings.urlLabel) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
            ) {
                VortexButton(text = strings.cancel, onClick = onDismiss, accent = false, height = 46.dp)
                VortexButton(
                    text = strings.save,
                    onClick = {
                        if (url.isNotBlank()) {
                            onSave(title.trim().ifBlank { UrlUtils.extractDisplayDomain(url) }, url.trim())
                        }
                    },
                    accent = true,
                    height = 46.dp
                )
            }
        }
    }
}
