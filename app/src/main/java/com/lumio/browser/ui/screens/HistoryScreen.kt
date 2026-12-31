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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.lumio.browser.data.HistoryItem
import com.lumio.browser.data.MascotMood
import com.lumio.browser.search.UrlUtils
import com.lumio.browser.ui.components.PaperButton
import com.lumio.browser.ui.components.PaperIconButton
import com.lumio.browser.ui.components.PaperMascot
import com.lumio.browser.ui.components.paperCardSurface
import com.lumio.browser.ui.components.squashClickable
import com.lumio.browser.ui.i18n.LocalPaperStrings
import com.lumio.browser.ui.theme.LocalPaperPalette
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistoryScreen(
    history: List<HistoryItem>,
    onOpenHistory: (HistoryItem) -> Unit,
    onDeleteItem: (String) -> Unit,
    onClearAll: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPaperPalette.current
    val strings = LocalPaperStrings.current
    val layoutDirection = LocalLayoutDirection.current
    val timeFormat = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }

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
                    seed = 901,
                    modifier = Modifier.testTag("history_back_button")
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = strings.history,
                    style = MaterialTheme.typography.headlineSmall,
                    color = palette.ink
                )
            }
            if (history.isNotEmpty()) {
                PaperButton(
                    text = strings.clearHistory,
                    onClick = onClearAll,
                    containerColor = palette.coral,
                    contentColor = palette.onPastel,
                    icon = Icons.Rounded.DeleteSweep,
                    height = 46.dp,
                    seed = 902,
                    modifier = Modifier.testTag("history_clear_button")
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (history.isEmpty()) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                PaperMascot(modifier = Modifier.size(124.dp), mood = MascotMood.CURIOUS)
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = strings.emptyHistoryTitle,
                    style = MaterialTheme.typography.headlineSmall,
                    color = palette.ink,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = strings.emptyHistoryBody,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.inkMuted,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            // Spiral-bound ruled notebook container
            Box(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
                    .weight(1f)
                    .paperCardSurface(
                        fillColor = palette.surface,
                        outlineColor = palette.ink,
                        shadowColor = palette.shadow,
                        cornerRadius = 18.dp,
                        borderWidth = 2.4.dp,
                        shadowOffsetX = 4.5.dp,
                        shadowOffsetY = 4.5.dp,
                        wobble = 1.2.dp,
                        seed = 910
                    )
            ) {
                // Spiral margin rings + red vertical notebook margin line (RTL-aware)
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val isRtl = layoutDirection == LayoutDirection.Rtl
                    val marginX = if (isRtl) size.width - 36.dp.toPx() else 36.dp.toPx()
                    drawLine(
                        color = palette.notebookMargin,
                        start = Offset(marginX, 12.dp.toPx()),
                        end = Offset(marginX, size.height - 12.dp.toPx()),
                        strokeWidth = 2.2f
                    )
                    // Binding holes along edge
                    val holeX = if (isRtl) size.width - 17.dp.toPx() else 17.dp.toPx()
                    var hy = 28.dp.toPx()
                    while (hy < size.height - 20.dp.toPx()) {
                        drawCircle(
                            color = palette.background,
                            radius = 5.5.dp.toPx(),
                            center = Offset(holeX, hy)
                        )
                        drawCircle(
                            color = palette.ink,
                            radius = 5.5.dp.toPx(),
                            center = Offset(holeX, hy),
                            style = Stroke(width = 2.2f)
                        )
                        hy += 44.dp.toPx()
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 44.dp, end = 10.dp)
                        .testTag("history_notebook_list"),
                    contentPadding = PaddingValues(vertical = 10.dp)
                ) {
                    itemsIndexed(history, key = { _, item -> item.id }) { index, item ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .squashClickable { onOpenHistory(item) }
                                .testTag("history_entry_$index")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 10.dp, horizontal = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = palette.ink,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    val subLabel = if (UrlUtils.isSearchResultPage(item.url)) {
                                        strings.searchResultsLabel
                                    } else {
                                        UrlUtils.extractDisplayDomain(item.url)
                                    }
                                    Text(
                                        text = "$subLabel · ${timeFormat.format(Date(item.visitedAt))}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.inkMuted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                PaperIconButton(
                                    icon = Icons.Rounded.Close,
                                    contentDescription = strings.delete,
                                    onClick = { onDeleteItem(item.id) },
                                    containerColor = palette.surfaceAlt,
                                    contentColor = palette.ink,
                                    visualSize = 30.dp,
                                    seed = 940 + index
                                )
                            }
                            // Ruled notebook horizontal line
                            Canvas(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(2.dp)
                            ) {
                                drawLine(
                                    color = palette.notebookLine,
                                    start = Offset(0f, 1f),
                                    end = Offset(size.width, 1f),
                                    strokeWidth = 2f,
                                    cap = StrokeCap.Round
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
