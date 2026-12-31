package com.lumio.browser.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Search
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lumio.browser.data.BrowserTab
import com.lumio.browser.data.TabContentMode
import com.lumio.browser.search.UrlUtils
import com.lumio.browser.ui.components.PaperButton
import com.lumio.browser.ui.components.PaperIconButton
import com.lumio.browser.ui.components.WashiTape
import com.lumio.browser.ui.components.paperCardSurface
import com.lumio.browser.ui.components.squashClickable
import com.lumio.browser.ui.i18n.LocalPaperStrings
import com.lumio.browser.ui.theme.LocalPaperPalette
import com.lumio.browser.ui.theme.pastelAt
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun TabsScreen(
    tabs: List<BrowserTab>,
    activeTabId: String,
    onSelectTab: (String) -> Unit,
    onCloseTab: (String) -> Unit,
    onAddTab: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPaperPalette.current
    val strings = LocalPaperStrings.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header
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
                    seed = 601,
                    modifier = Modifier.testTag("tabs_back_button")
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "${strings.tabs} (${tabs.size})",
                    style = MaterialTheme.typography.headlineSmall,
                    color = palette.ink
                )
            }
            PaperButton(
                text = strings.newTab,
                onClick = onAddTab,
                containerColor = palette.mint,
                contentColor = palette.onPastel,
                icon = Icons.Rounded.Add,
                height = 46.dp,
                seed = 602,
                modifier = Modifier.testTag("tabs_new_button")
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxWidth()
                .weight(1f)
                .testTag("tabs_stack_list"),
            contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            itemsIndexed(tabs, key = { _, tab -> tab.id }) { index, tab ->
                StackedPaperTabSheet(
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
private fun StackedPaperTabSheet(
    tab: BrowserTab,
    index: Int,
    isActive: Boolean,
    onSelect: () -> Unit,
    onClose: () -> Unit
) {
    val palette = LocalPaperPalette.current
    val strings = LocalPaperStrings.current
    val scope = rememberCoroutineScope()
    val crumpleProgress = remember(tab.id) { Animatable(0f) }
    var isCrumpling by remember(tab.id) { mutableStateOf(false) }

    val sheetAccent = palette.pastelAt(tab.colorIndex)
    val tapeColor = palette.pastelAt(tab.colorIndex + 2)
    val baseTilt = when (index % 3) {
        0 -> -1.4f
        1 -> 1.2f
        else -> -0.6f
    }

    val isSearchTab = tab.contentMode == TabContentMode.WEB && tab.searchQuery.isNotBlank()
    val displayTitle = when {
        tab.contentMode == TabContentMode.HOME -> strings.newTabTitle
        isSearchTab -> tab.searchQuery
        else -> tab.title.ifBlank {
            UrlUtils.extractDisplayDomain(tab.url).ifBlank { strings.newTabTitle }
        }
    }
    val displaySub = when {
        tab.contentMode == TabContentMode.HOME -> strings.appName
        isSearchTab -> strings.searchResultsLabel
        else -> UrlUtils.extractDisplayDomain(tab.url)
    }

    val p = crumpleProgress.value
    val scale = if (p < 0.65f) {
        1f - p * 0.55f
    } else {
        (0.6425f - (p - 0.65f) * 1.45f).coerceAtLeast(0.05f)
    }
    val twist = baseTilt + p * (if (index % 2 == 0) -38f else 38f)
    val sheetAlpha = (1f - (p - 0.45f) * 1.9f).coerceIn(0f, 1f)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                rotationZ = twist
                alpha = sheetAlpha
            },
        contentAlignment = Alignment.Center
    ) {
        // Sheet card itself (fades into crumpled paper ball during close animation)
        if (p < 0.72f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer { alpha = (1f - p * 1.45f).coerceIn(0f, 1f) }
            ) {
                // Stacked sheet peeking behind active or multi-sheets
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .offset(x = 5.dp, y = 5.dp)
                        .rotate(1.6f)
                        .paperCardSurface(
                            fillColor = if (isActive) sheetAccent.copy(alpha = 0.85f) else palette.surfaceAlt,
                            outlineColor = palette.ink,
                            shadowColor = palette.shadow,
                            cornerRadius = 18.dp,
                            borderWidth = 1.8.dp,
                            shadowOffsetX = 2.dp,
                            shadowOffsetY = 2.dp,
                            wobble = 1.0.dp,
                            seed = 700 + index * 5
                        )
                )

                // Front sheet
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .squashClickable(enabled = !isCrumpling, onClick = onSelect)
                        .paperCardSurface(
                            fillColor = palette.surface,
                            outlineColor = palette.ink,
                            shadowColor = palette.shadow,
                            cornerRadius = 18.dp,
                            borderWidth = if (isActive) 2.6.dp else 2.dp,
                            shadowOffsetX = 3.5.dp,
                            shadowOffsetY = 3.5.dp,
                            wobble = 1.1.dp,
                            seed = 720 + index * 7
                        )
                        .padding(14.dp)
                        .testTag("tab_sheet_$index")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .background(sheetAccent, RoundedCornerShape(11.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = when {
                                    tab.contentMode == TabContentMode.HOME -> Icons.Rounded.Home
                                    isSearchTab -> Icons.Rounded.Search
                                    else -> Icons.Rounded.Public
                                },
                                contentDescription = null,
                                tint = palette.onPastel,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = displayTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = palette.ink,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                if (isActive) {
                                    Box(
                                        modifier = Modifier
                                            .background(palette.yellow, RoundedCornerShape(6.dp))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "●",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = palette.onPastel,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = displaySub,
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.inkMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        PaperIconButton(
                            icon = Icons.Rounded.Close,
                            contentDescription = strings.closeTab,
                            onClick = {
                                if (!isCrumpling) {
                                    isCrumpling = true
                                    scope.launch {
                                        crumpleProgress.animateTo(
                                            targetValue = 1f,
                                            animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing)
                                        )
                                        onClose()
                                    }
                                }
                            },
                            containerColor = palette.coral,
                            contentColor = palette.onPastel,
                            visualSize = 34.dp,
                            seed = 750 + index,
                            modifier = Modifier.testTag("tab_close_$index")
                        )
                    }
                }

                // Washi tape pinned at top-left
                WashiTape(
                    color = tapeColor,
                    width = 50.dp,
                    height = 14.dp,
                    rotation = if (index % 2 == 0) -7f else 6f,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .offset(x = 22.dp, y = (-7).dp)
                )
            }
        }

        // Crumpled paper ball overlay drawn during tab-close animation
        if (p > 0.12f) {
            CrumpledPaperBall(
                progress = ((p - 0.12f) / 0.88f).coerceIn(0f, 1f),
                fillColor = sheetAccent,
                paperColor = palette.surface,
                inkColor = palette.ink,
                modifier = Modifier.size(92.dp)
            )
        }
    }
}

@Composable
private fun CrumpledPaperBall(
    progress: Float,
    fillColor: Color,
    paperColor: Color,
    inkColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val cx = size.width * 0.5f
        val cy = size.height * 0.5f
        val baseR = minOf(size.width, size.height) * 0.42f * (0.45f + 0.55f * (1f - progress * 0.45f))
        val points = 12
        val path = Path()
        for (i in 0 until points) {
            val angle = (i.toDouble() / points) * 2.0 * PI + progress * 2.5
            val jagged = 0.72f + 0.28f * sin(i * 3.1 + progress * 4.0).toFloat()
            val px = cx + cos(angle).toFloat() * baseR * jagged
            val py = cy + sin(angle).toFloat() * baseR * jagged
            if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
        }
        path.close()
        val alpha = (1f - progress * 0.7f).coerceIn(0f, 1f)
        drawPath(path = path, color = paperColor.copy(alpha = alpha))
        drawPath(
            path = path,
            color = inkColor.copy(alpha = alpha),
            style = Stroke(width = 4f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        // Wrinkle crease lines inside the crumpled ball
        drawLine(
            color = inkColor.copy(alpha = alpha * 0.8f),
            start = Offset(cx - baseR * 0.5f, cy - baseR * 0.25f),
            end = Offset(cx + baseR * 0.3f, cy + baseR * 0.35f),
            strokeWidth = 3f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = fillColor.copy(alpha = alpha),
            start = Offset(cx + baseR * 0.4f, cy - baseR * 0.4f),
            end = Offset(cx - baseR * 0.2f, cy + baseR * 0.45f),
            strokeWidth = 3f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = inkColor.copy(alpha = alpha * 0.75f),
            start = Offset(cx - baseR * 0.35f, cy + baseR * 0.1f),
            end = Offset(cx + baseR * 0.5f, cy - baseR * 0.08f),
            strokeWidth = 2.6f,
            cap = StrokeCap.Round
        )
    }
}
