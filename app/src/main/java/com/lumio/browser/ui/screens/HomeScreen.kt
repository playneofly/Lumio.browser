package com.lumio.browser.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CutCornerShape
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.lumio.browser.data.ShortcutItem
import com.lumio.browser.ui.components.VortexButton
import com.lumio.browser.ui.components.VortexIconButton
import com.lumio.browser.ui.components.VortexLogoMark
import com.lumio.browser.ui.components.VortexParticleDrift
import com.lumio.browser.ui.components.vortexPanel
import com.lumio.browser.ui.i18n.LocalVortexStrings
import com.lumio.browser.ui.theme.LocalVortexEffects
import com.lumio.browser.ui.theme.LocalVortexPalette
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.ui.semantics.Role
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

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
    val palette = LocalVortexPalette.current
    val strings = LocalVortexStrings.current
    val effects = LocalVortexEffects.current
    val focusManager = LocalFocusManager.current

    var query by remember { mutableStateOf("") }
    var editing by remember { mutableStateOf(false) }
    var editingShortcut by remember { mutableStateOf<ShortcutItem?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }

    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(15_000)
            nowMs = System.currentTimeMillis()
        }
    }
    val timeText = remember(nowMs) { SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(nowMs)) }
    val dateText = remember(nowMs) { SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(Date(nowMs)).uppercase() }

    Box(modifier = modifier.fillMaxSize()) {
        VortexParticleDrift()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier.widthIn(max = 580.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(10.dp))

                // Live Digital Clock + Emblem Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = timeText,
                            style = MaterialTheme.typography.displayMedium,
                            color = palette.textPrimary
                        )
                        Text(
                            text = dateText,
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.accent
                        )
                    }
                    VortexLogoMark(
                        modifier = Modifier.size(66.dp),
                        spinning = isLoading
                    )
                }

                Spacer(modifier = Modifier.height(22.dp))

                // Title badge
                Text(
                    text = strings.appName.uppercase(),
                    style = MaterialTheme.typography.headlineSmall,
                    color = palette.textPrimary,
                    textAlign = TextAlign.Start,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Large angled cut-corner search field
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .vortexPanel(
                            fillColor = palette.surface,
                            borderColor = palette.accent,
                            glowColor = palette.accentGlow,
                            cutSize = 14.dp,
                            borderWidth = 1.6.dp,
                            glowEnabled = effects.effectsEnabled
                        )
                        .padding(start = 14.dp, end = 6.dp, top = 6.dp, bottom = 6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = palette.accent,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Box(modifier = Modifier.weight(1f)) {
                            if (query.isEmpty()) {
                                Text(
                                    text = strings.searchPlaceholder,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = palette.textMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            BasicTextField(
                                value = query,
                                onValueChange = { query = it },
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyLarge.copy(
                                    color = palette.textPrimary,
                                    fontWeight = FontWeight.Medium
                                ),
                                cursorBrush = SolidColor(palette.accent),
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
                        VortexButton(
                            text = strings.go,
                            onClick = {
                                if (query.isNotBlank()) {
                                    focusManager.clearFocus()
                                    onSearchOrNavigate(query)
                                }
                            },
                            accent = true,
                            pulse = true,
                            height = 46.dp,
                            modifier = Modifier.testTag("home_search_button")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(26.dp))

                // Speed Dial Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = strings.speedDialTitle,
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.textMuted
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        VortexIconButton(
                            icon = if (editing) Icons.Rounded.Public else Icons.Rounded.Edit,
                            contentDescription = if (editing) strings.done else strings.edit,
                            onClick = { editing = !editing },
                            highlighted = editing,
                            visualSize = 36.dp
                        )
                        VortexIconButton(
                            icon = Icons.Rounded.Add,
                            contentDescription = strings.addShortcut,
                            onClick = { showAddDialog = true },
                            highlighted = true,
                            visualSize = 36.dp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Speed Dial Grid (3 columns)
                val rows = shortcuts.chunked(3)
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    rows.forEachIndexed { rIdx, rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowItems.forEachIndexed { cIdx, item ->
                                val idx = rIdx * 3 + cIdx
                                SpeedDialTile(
                                    item = item,
                                    editing = editing,
                                    index = idx,
                                    onClick = {
                                        if (editing) editingShortcut = item else onShortcutClick(item)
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
    }

    if (showAddDialog || editingShortcut != null) {
        ShortcutDialog(
            existing = editingShortcut,
            onDismiss = {
                showAddDialog = false
                editingShortcut = null
            },
            onSave = { title, url ->
                onSaveShortcut(editingShortcut?.id, title, url)
                showAddDialog = false
                editingShortcut = null
            },
            onDelete = editingShortcut?.let { item ->
                {
                    onDeleteShortcut(item.id)
                    editingShortcut = null
                }
            }
        )
    }
}

@Composable
private fun SpeedDialTile(
    item: ShortcutItem,
    editing: Boolean,
    index: Int,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalVortexPalette.current
    val strings = LocalVortexStrings.current
    val effects = LocalVortexEffects.current

    Box(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .vortexPanel(
                    fillColor = palette.surfaceElevated,
                    borderColor = if (editing) palette.accent else palette.surfaceStroke,
                    glowColor = palette.accentGlow,
                    cutSize = 10.dp,
                    borderWidth = 1.2.dp,
                    glowEnabled = effects.effectsEnabled && editing
                )
                .clip(CutCornerShape(topStart = 10.dp, bottomEnd = 10.dp))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    role = Role.Button,
                    onClick = onClick
                )
                .padding(horizontal = 8.dp, vertical = 14.dp)
                .testTag("speed_dial_$index"),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(palette.accentSoft, CutCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = item.title.take(1).uppercase().ifEmpty { "V" },
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.accent
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = item.title,
                style = MaterialTheme.typography.labelMedium,
                color = palette.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }

        if (editing) {
            VortexIconButton(
                icon = Icons.Rounded.Delete,
                contentDescription = strings.delete,
                onClick = onDelete,
                highlighted = true,
                visualSize = 26.dp,
                modifier = Modifier.align(Alignment.TopEnd)
            )
        }
    }
}

@Composable
private fun ShortcutDialog(
    existing: ShortcutItem?,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit,
    onDelete: (() -> Unit)?
) {
    val palette = LocalVortexPalette.current
    val strings = LocalVortexStrings.current
    var title by remember { mutableStateOf(existing?.title ?: "") }
    var url by remember { mutableStateOf(existing?.url ?: "https://") }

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
                text = if (existing == null) strings.addShortcut else strings.editShortcut,
                style = MaterialTheme.typography.headlineSmall,
                color = palette.textPrimary
            )
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text(strings.shortcutTitleLabel) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = url,
                onValueChange = { url = it },
                label = { Text(strings.shortcutUrlLabel) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (onDelete != null) {
                    VortexIconButton(
                        icon = Icons.Rounded.Delete,
                        contentDescription = strings.delete,
                        onClick = onDelete,
                        highlighted = true,
                        visualSize = 40.dp
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                VortexButton(
                    text = strings.cancel,
                    onClick = onDismiss,
                    accent = false,
                    height = 46.dp
                )
                VortexButton(
                    text = strings.save,
                    onClick = {
                        if (title.isNotBlank() && url.isNotBlank()) {
                            onSave(title.trim(), url.trim())
                        }
                    },
                    accent = true,
                    height = 46.dp
                )
            }
        }
    }
}
