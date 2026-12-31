package com.lumio.browser.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.lumio.browser.data.BookmarkItem
import com.lumio.browser.data.MascotMood
import com.lumio.browser.search.UrlUtils
import com.lumio.browser.ui.components.PaperButton
import com.lumio.browser.ui.components.PaperIconButton
import com.lumio.browser.ui.components.PaperMascot
import com.lumio.browser.ui.components.WashiTape
import com.lumio.browser.ui.components.paperCardSurface
import com.lumio.browser.ui.components.squashClickable
import com.lumio.browser.ui.i18n.LocalPaperStrings
import com.lumio.browser.ui.theme.LocalPaperPalette
import com.lumio.browser.ui.theme.pastelAt

@Composable
fun BookmarksScreen(
    bookmarks: List<BookmarkItem>,
    onOpenBookmark: (BookmarkItem) -> Unit,
    onAddBookmark: (title: String, url: String) -> Unit,
    onDeleteBookmark: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPaperPalette.current
    val strings = LocalPaperStrings.current
    var showAddDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                PaperIconButton(
                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = strings.back,
                    onClick = onBack,
                    containerColor = palette.surface,
                    visualSize = 40.dp,
                    seed = 801,
                    modifier = Modifier.testTag("bookmarks_back_button")
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = strings.bookmarks,
                    style = MaterialTheme.typography.headlineSmall,
                    color = palette.ink
                )
            }
            PaperButton(
                text = strings.addBookmark,
                onClick = { showAddDialog = true },
                containerColor = palette.yellow,
                contentColor = palette.onPastel,
                icon = Icons.Rounded.Add,
                height = 46.dp,
                seed = 802,
                modifier = Modifier.testTag("bookmarks_add_button")
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (bookmarks.isEmpty()) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                PaperMascot(modifier = Modifier.size(124.dp), mood = MascotMood.HAPPY)
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = strings.emptyBookmarksTitle,
                    style = MaterialTheme.typography.headlineSmall,
                    color = palette.ink,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = strings.emptyBookmarksBody,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.inkMuted,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            val rows = bookmarks.chunked(2)
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
                    .weight(1f)
                    .testTag("bookmarks_board"),
                contentPadding = PaddingValues(top = 10.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                itemsIndexed(rows) { rowIndex, pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        pair.forEachIndexed { colIndex, item ->
                            StickyNoteCard(
                                item = item,
                                index = rowIndex * 2 + colIndex,
                                onOpen = { onOpenBookmark(item) },
                                onDelete = { onDeleteBookmark(item.id) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (pair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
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
private fun StickyNoteCard(
    item: BookmarkItem,
    index: Int,
    onOpen: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPaperPalette.current
    val strings = LocalPaperStrings.current
    val noteColor = palette.pastelAt(item.colorIndex)
    val tapeColor = palette.pastelAt(item.colorIndex + 3)
    val tilt = when (index % 4) {
        0 -> -2.0f
        1 -> 1.8f
        2 -> 1.1f
        else -> -1.5f
    }

    Box(
        modifier = modifier.padding(top = 8.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .rotate(tilt)
                .squashClickable(onClick = onOpen)
                .paperCardSurface(
                    fillColor = noteColor,
                    outlineColor = palette.ink,
                    shadowColor = palette.shadow,
                    cornerRadius = 6.dp,
                    borderWidth = 2.dp,
                    shadowOffsetX = 4.dp,
                    shadowOffsetY = 4.dp,
                    wobble = 0.9.dp,
                    seed = 830 + index * 9
                )
                .testTag("bookmark_note_$index")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, end = 12.dp, top = 18.dp, bottom = 14.dp)
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.onPastel,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (UrlUtils.isSearchResultPage(item.url)) strings.searchResultsLabel else UrlUtils.extractDisplayDomain(item.url),
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.onPastel.copy(alpha = 0.72f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Start
                ) {
                    PaperIconButton(
                        icon = Icons.Rounded.Delete,
                        contentDescription = strings.delete,
                        onClick = onDelete,
                        containerColor = palette.surface.copy(alpha = 0.9f),
                        contentColor = palette.ink,
                        visualSize = 30.dp,
                        seed = 880 + index
                    )
                }
            }

            // Little dog-ear curled corner at bottom-end
            Canvas(
                modifier = Modifier
                    .size(22.dp)
                    .align(Alignment.BottomEnd)
            ) {
                val w = size.width
                val h = size.height
                val corner = Path().apply {
                    moveTo(w, 0f)
                    lineTo(0f, h)
                    lineTo(w, h)
                    close()
                }
                drawPath(corner, color = palette.background)
                val flap = Path().apply {
                    moveTo(w, 0f)
                    lineTo(0f, h)
                    lineTo(0f, 0f)
                    close()
                }
                drawPath(flap, color = noteColor.copy(alpha = 0.75f))
                drawPath(
                    flap,
                    color = palette.ink,
                    style = Stroke(width = 3.2f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }
        }

        WashiTape(
            color = tapeColor,
            width = 48.dp,
            height = 14.dp,
            rotation = if (index % 2 == 0) -5f else 5f,
            modifier = Modifier.offset(y = (-6).dp)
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
    val palette = LocalPaperPalette.current
    val strings = LocalPaperStrings.current
    var title by remember(initialTitle) { mutableStateOf(initialTitle) }
    var url by remember(initialUrl) { mutableStateOf(initialUrl) }

    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .paperCardSurface(
                    fillColor = palette.yellow,
                    outlineColor = palette.ink,
                    shadowColor = palette.shadow,
                    cornerRadius = 18.dp,
                    borderWidth = 2.4.dp,
                    shadowOffsetX = 5.dp,
                    shadowOffsetY = 5.dp,
                    wobble = 1.2.dp,
                    seed = 890
                )
                .padding(20.dp)
        ) {
            Column {
                Text(
                    text = strings.addBookmarkTitle,
                    style = MaterialTheme.typography.headlineSmall,
                    color = palette.onPastel
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(strings.titleLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = url,
                    onValueChange = { url = it },
                    label = { Text(strings.urlLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(18.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End)
                ) {
                    PaperButton(
                        text = strings.cancel,
                        onClick = onDismiss,
                        containerColor = palette.surface,
                        contentColor = palette.ink,
                        height = 46.dp
                    )
                    PaperButton(
                        text = strings.save,
                        onClick = {
                            if (url.isNotBlank()) {
                                onSave(title.trim().ifBlank { UrlUtils.extractDisplayDomain(url) }, url.trim())
                            }
                        },
                        containerColor = palette.mint,
                        contentColor = palette.onPastel,
                        height = 46.dp
                    )
                }
            }
        }
    }
}
