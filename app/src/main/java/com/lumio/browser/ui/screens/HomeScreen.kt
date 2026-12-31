package com.lumio.browser.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Search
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.lumio.browser.data.MascotMood
import com.lumio.browser.data.ShortcutItem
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
fun HomeScreen(
    shortcuts: List<ShortcutItem>,
    isLoading: Boolean,
    onSearchOrNavigate: (String) -> Unit,
    onShortcutClick: (ShortcutItem) -> Unit,
    onSaveShortcut: (id: String?, title: String, url: String) -> Unit,
    onDeleteShortcut: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPaperPalette.current
    val strings = LocalPaperStrings.current
    val focusManager = LocalFocusManager.current
    var query by remember { mutableStateOf("") }
    var editingShortcuts by remember { mutableStateOf(false) }
    var dialogShortcut by remember { mutableStateOf<ShortcutItem?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier.widthIn(max = 560.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            // Animated Mascot pinned inside a subtle floating space
            PaperMascot(
                modifier = Modifier
                    .size(138.dp)
                    .testTag("home_mascot"),
                mood = MascotMood.HAPPY,
                isFoldingPlane = isLoading
            )

            Spacer(modifier = Modifier.height(8.dp))

            // App name banner with washi tape accents
            Box(contentAlignment = Alignment.TopCenter) {
                Box(
                    modifier = Modifier
                        .padding(top = 10.dp)
                        .rotate(-1.2f)
                        .paperCardSurface(
                            fillColor = palette.yellow,
                            outlineColor = palette.ink,
                            shadowColor = palette.shadow,
                            cornerRadius = 16.dp,
                            borderWidth = 2.4.dp,
                            shadowOffsetX = 4.5.dp,
                            shadowOffsetY = 4.5.dp,
                            wobble = 1.4.dp,
                            seed = 31
                        )
                        .padding(horizontal = 22.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = strings.appName,
                        style = MaterialTheme.typography.displaySmall,
                        color = palette.onPastel,
                        textAlign = TextAlign.Center
                    )
                }
                WashiTape(
                    color = palette.coral,
                    width = 64.dp,
                    height = 17.dp,
                    rotation = 5f
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = strings.tagline,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.inkMuted,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Large cutout search / URL field
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .paperCardSurface(
                        fillColor = palette.surface,
                        outlineColor = palette.ink,
                        shadowColor = palette.shadow,
                        cornerRadius = 18.dp,
                        borderWidth = 2.4.dp,
                        shadowOffsetX = 4.5.dp,
                        shadowOffsetY = 4.5.dp,
                        wobble = 1.3.dp,
                        seed = 37
                    )
                    .padding(start = 16.dp, end = 8.dp, top = 6.dp, bottom = 6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = palette.inkMuted,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (query.isEmpty()) {
                            Text(
                                text = strings.searchPlaceholder,
                                style = MaterialTheme.typography.bodyLarge,
                                color = palette.inkMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        BasicTextField(
                            value = query,
                            onValueChange = { query = it },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(
                                color = palette.ink,
                                fontWeight = FontWeight.Medium
                            ),
                            cursorBrush = SolidColor(palette.ink),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(
                                onSearch = {
                                    if (query.isNotBlank()) {
                                        focusManager.clearFocus()
                                        onSearchOrNavigate(query)
                                    }
                                }
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp)
                                .testTag("home_search_input")
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    PaperButton(
                        text = strings.go,
                        onClick = {
                            if (query.isNotBlank()) {
                                focusManager.clearFocus()
                                onSearchOrNavigate(query)
                            }
                        },
                        containerColor = palette.coral,
                        contentColor = palette.onPastel,
                        height = 46.dp,
                        seed = 41,
                        modifier = Modifier.testTag("home_search_button")
                    )
                }
            }

            Spacer(modifier = Modifier.height(26.dp))

            // Shortcuts Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = strings.shortcutsTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.ink
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PaperIconButton(
                        icon = if (editingShortcuts) Icons.Rounded.Public else Icons.Rounded.Edit,
                        contentDescription = if (editingShortcuts) strings.done else strings.edit,
                        onClick = { editingShortcuts = !editingShortcuts },
                        containerColor = if (editingShortcuts) palette.mint else palette.surface,
                        visualSize = 36.dp,
                        seed = 45,
                        modifier = Modifier.testTag("home_edit_shortcuts_button")
                    )
                    PaperIconButton(
                        icon = Icons.Rounded.Add,
                        contentDescription = strings.addShortcut,
                        onClick = { showAddDialog = true },
                        containerColor = palette.pink,
                        contentColor = palette.onPastel,
                        visualSize = 36.dp,
                        seed = 47,
                        modifier = Modifier.testTag("home_add_shortcut_button")
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Editable Shortcut Cutout Grid (3 columns)
            val rows = shortcuts.chunked(3)
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                rows.forEachIndexed { rowIdx, rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowItems.forEachIndexed { colIdx, item ->
                            val idx = rowIdx * 3 + colIdx
                            ShortcutCutoutCard(
                                item = item,
                                index = idx,
                                editing = editingShortcuts,
                                onClick = {
                                    if (editingShortcuts) dialogShortcut = item else onShortcutClick(item)
                                },
                                onDelete = { onDeleteShortcut(item.id) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        repeat(3 - rowItems.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    if (showAddDialog || dialogShortcut != null) {
        ShortcutEditorDialog(
            existing = dialogShortcut,
            onDismiss = {
                showAddDialog = false
                dialogShortcut = null
            },
            onSave = { title, url ->
                onSaveShortcut(dialogShortcut?.id, title, url)
                showAddDialog = false
                dialogShortcut = null
            },
            onDelete = dialogShortcut?.let { existing ->
                {
                    onDeleteShortcut(existing.id)
                    dialogShortcut = null
                }
            }
        )
    }
}

@Composable
private fun ShortcutCutoutCard(
    item: ShortcutItem,
    index: Int,
    editing: Boolean,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPaperPalette.current
    val strings = LocalPaperStrings.current
    val cardColor = palette.pastelAt(item.colorIndex)
    val tapeColor = palette.pastelAt(item.colorIndex + 3)
    val tilt = when (index % 4) {
        0 -> -2.2f
        1 -> 1.8f
        2 -> -1.4f
        else -> 2.1f
    }

    Box(
        modifier = modifier.padding(top = 6.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .rotate(tilt)
                .squashClickable(onClick = onClick)
                .paperCardSurface(
                    fillColor = cardColor,
                    outlineColor = palette.ink,
                    shadowColor = palette.shadow,
                    cornerRadius = 15.dp,
                    borderWidth = 2.dp,
                    shadowOffsetX = 3.5.dp,
                    shadowOffsetY = 3.5.dp,
                    wobble = 1.0.dp,
                    seed = 100 + index * 7
                )
                .padding(horizontal = 8.dp, vertical = 14.dp)
                .testTag("shortcut_card_$index"),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .background(palette.surface.copy(alpha = 0.85f), RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = item.title.take(1).uppercase().ifEmpty { "•" },
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.ink
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.onPastel,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }
        }

        WashiTape(
            color = tapeColor,
            width = 38.dp,
            height = 12.dp,
            rotation = if (index % 2 == 0) -6f else 6f,
            modifier = Modifier.offset(y = (-5).dp)
        )

        if (editing) {
            PaperIconButton(
                icon = Icons.Rounded.Delete,
                contentDescription = strings.delete,
                onClick = onDelete,
                containerColor = palette.coral,
                contentColor = palette.onPastel,
                visualSize = 28.dp,
                seed = 150 + index,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 8.dp, y = (-12).dp)
            )
        }
    }
}

@Composable
private fun ShortcutEditorDialog(
    existing: ShortcutItem?,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit,
    onDelete: (() -> Unit)?
) {
    val palette = LocalPaperPalette.current
    val strings = LocalPaperStrings.current
    var title by remember { mutableStateOf(existing?.title ?: "") }
    var url by remember { mutableStateOf(existing?.url ?: "https://") }

    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .paperCardSurface(
                    fillColor = palette.surface,
                    outlineColor = palette.ink,
                    shadowColor = palette.shadow,
                    cornerRadius = 18.dp,
                    borderWidth = 2.4.dp,
                    shadowOffsetX = 5.dp,
                    shadowOffsetY = 5.dp,
                    wobble = 1.2.dp,
                    seed = 200
                )
                .padding(20.dp)
        ) {
            Column {
                Text(
                    text = if (existing == null) strings.addShortcut else strings.editShortcut,
                    style = MaterialTheme.typography.headlineSmall,
                    color = palette.ink
                )
                Spacer(modifier = Modifier.height(14.dp))
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(strings.shortcutTitleLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = url,
                    onValueChange = { url = it },
                    label = { Text(strings.shortcutUrlLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(18.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (onDelete != null) {
                        PaperIconButton(
                            icon = Icons.Rounded.Delete,
                            contentDescription = strings.delete,
                            onClick = onDelete,
                            containerColor = palette.coral,
                            contentColor = palette.onPastel,
                            visualSize = 42.dp
                        )
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    PaperButton(
                        text = strings.cancel,
                        onClick = onDismiss,
                        containerColor = palette.surfaceAlt,
                        contentColor = palette.ink,
                        height = 46.dp
                    )
                    PaperButton(
                        text = strings.save,
                        onClick = {
                            if (title.isNotBlank() && url.isNotBlank()) {
                                onSave(title.trim(), url.trim())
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
