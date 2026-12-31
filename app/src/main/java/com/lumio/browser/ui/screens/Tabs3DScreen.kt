package com.lumio.browser.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lumio.browser.data.BrowserTab
import com.lumio.browser.data.TabContentMode
import com.lumio.browser.search.UrlUtils
import com.lumio.browser.ui.components.VortexButton
import com.lumio.browser.ui.components.VortexIconButton
import com.lumio.browser.ui.components.vortexPanel
import com.lumio.browser.ui.i18n.LocalVortexStrings
import com.lumio.browser.ui.theme.LocalVortexEffects
import com.lumio.browser.ui.theme.LocalVortexPalette
import kotlinx.coroutines.launch
import kotlin.math.sin

@Composable
fun Tabs3DScreen(
    tabs: List<BrowserTab>,
    activeTabId: String,
    onSelectTab: (String) -> Unit,
    onCloseTab: (String) -> Unit,
    onAddTab: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalVortexPalette.current
    val strings = LocalVortexStrings.current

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
                VortexIconButton(
                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = strings.back,
                    onClick = onBack,
                    visualSize = 40.dp
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "${strings.tabs.uppercase()}  [${tabs.size}]",
                    style = MaterialTheme.typography.headlineSmall,
                    color = palette.textPrimary
                )
            }
            VortexButton(
                text = strings.newTab,
                onClick = onAddTab,
                icon = Icons.Rounded.Add,
                height = 46.dp,
                pulse = true,
                modifier = Modifier.testTag("tabs_new_button")
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        LazyColumn(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(top = 6.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            itemsIndexed(tabs, key = { _, tab -> tab.id }) { index, tab ->
                Vortex3DTabCard(
                    tab = tab,
                    index = index,
                    isActive = tab.id == activeTabId,
                    onSelect = { onSelectTab(tab.id) },
                    onClose = { onCloseTab(tab.id) }
                )
            }
        }
    }
}

@Composable
private fun Vortex3DTabCard(
    tab: BrowserTab,
    index: Int,
    isActive: Boolean,
    onSelect: () -> Unit,
    onClose: () -> Unit
) {
    val palette = LocalVortexPalette.current
    val strings = LocalVortexStrings.current
    val effects = LocalVortexEffects.current
    val scope = rememberCoroutineScope()
    val glitch = remember(tab.id) { Animatable(0f) }
    var closing by remember(tab.id) { mutableStateOf(false) }

    val isSearchTab = tab.contentMode == TabContentMode.WEB && tab.searchQuery.isNotBlank()
    val title = when {
        tab.contentMode == TabContentMode.HOME -> strings.newTabTitle
        isSearchTab -> tab.searchQuery
        else -> tab.title.ifBlank { UrlUtils.extractDisplayDomain(tab.url).ifBlank { strings.newTabTitle } }
    }
    val sub = when {
        tab.contentMode == TabContentMode.HOME -> strings.appName
        isSearchTab -> strings.searchResultsLabel
        else -> UrlUtils.extractDisplayDomain(tab.url)
    }

    val g = glitch.value
    val jitterX = if (g > 0f && effects.effectsEnabled) sin(g * 46.0).toFloat() * 24f * g else 0f
    val rotX = if (effects.effectsEnabled) (if (isActive) -4f else -10f) + g * 18f else 0f
    val rotY = if (effects.effectsEnabled) (if (index % 2 == 0) 4f else -4f) else 0f

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                cameraDistance = 14f * density
                rotationX = rotX
                rotationY = rotY
                translationX = jitterX
                scaleY = (1f - g * 0.92f).coerceAtLeast(0.04f)
                scaleX = (1f + g * 0.14f)
                alpha = (1f - g * 1.1f).coerceIn(0f, 1f)
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .vortexPanel(
                    fillColor = if (isActive) palette.surfaceElevated else palette.surface,
                    borderColor = if (isActive) palette.accent else palette.surfaceStroke,
                    glowColor = palette.accentGlow,
                    cutSize = 14.dp,
                    borderWidth = if (isActive) 1.8.dp else 1.2.dp,
                    glowEnabled = effects.effectsEnabled && (isActive || g > 0f)
                )
                .clip(CutCornerShape(topStart = 14.dp, bottomEnd = 14.dp))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    enabled = !closing,
                    role = Role.Button,
                    onClick = onSelect
                )
                .padding(14.dp)
                .testTag("tab_3d_card_$index")
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(if (isActive) palette.accentSoft else palette.background, CutCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = when {
                            tab.contentMode == TabContentMode.HOME -> Icons.Rounded.Home
                            isSearchTab -> Icons.Rounded.Search
                            else -> Icons.Rounded.Public
                        },
                        contentDescription = null,
                        tint = if (isActive) palette.accent else palette.textMuted,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (isActive) {
                            Box(
                                modifier = Modifier
                                    .background(palette.accent, CutCornerShape(4.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = strings.activeTag,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.onAccent,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = sub,
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.textMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (tab.blockedOnTab > 0) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Rounded.Shield,
                                    contentDescription = null,
                                    tint = palette.accent,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(2.dp))
                                Text(
                                    text = tab.blockedOnTab.toString(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.accent
                                )
                            }
                        }
                    }
                }

                VortexIconButton(
                    icon = Icons.Rounded.Close,
                    contentDescription = strings.closeTab,
                    onClick = {
                        if (!closing) {
                            closing = true
                            scope.launch {
                                if (effects.effectsEnabled) {
                                    glitch.animateTo(1f, tween(durationMillis = 320, easing = LinearEasing))
                                }
                                onClose()
                            }
                        }
                    },
                    highlighted = isActive,
                    visualSize = 36.dp,
                    modifier = Modifier.testTag("tab_3d_close_$index")
                )
            }
        }

        // Glitch horizontal scanline slice overlay during close
        if (g > 0.04f && effects.effectsEnabled) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val slices = 5
                val sliceH = size.height / slices
                for (i in 0 until slices) {
                    val shift = (if (i % 2 == 0) 1f else -1f) * g * 28.dp.toPx()
                    val color = if (i % 2 == 0) palette.accent else Color(0xFF00E5FF)
                    drawRect(
                        color = color.copy(alpha = 0.42f * g),
                        topLeft = Offset(shift, i * sliceH + 2f),
                        size = Size(size.width * 0.72f, (sliceH * 0.35f).coerceAtLeast(3f))
                    )
                }
            }
        }
    }
}
