package com.lumio.browser.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lumio.browser.data.MascotMood
import com.lumio.browser.ui.components.PaperButton
import com.lumio.browser.ui.components.PaperMascot
import com.lumio.browser.ui.components.WashiTape
import com.lumio.browser.ui.components.paperCardSurface
import com.lumio.browser.ui.i18n.LocalPaperStrings
import com.lumio.browser.ui.theme.LocalPaperPalette

@Composable
fun ErrorPageScreen(
    isOffline: Boolean,
    title: String,
    body: String,
    detail: String,
    onRetry: () -> Unit,
    onGoHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPaperPalette.current
    val strings = LocalPaperStrings.current

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 440.dp)
                .fillMaxWidth()
                .padding(top = 12.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .rotate(if (isOffline) -0.8f else 0.8f)
                    .paperCardSurface(
                        fillColor = palette.surface,
                        outlineColor = palette.ink,
                        shadowColor = palette.shadow,
                        cornerRadius = 20.dp,
                        borderWidth = 2.4.dp,
                        shadowOffsetX = 5.dp,
                        shadowOffsetY = 5.dp,
                        wobble = 1.4.dp,
                        seed = if (isOffline) 501 else 502
                    )
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                PaperMascot(
                    modifier = Modifier.size(126.dp),
                    mood = if (isOffline) MascotMood.OFFLINE else MascotMood.SAD
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = palette.ink,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.inkMuted,
                    textAlign = TextAlign.Center
                )
                if (detail.isNotBlank()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Box(
                        modifier = Modifier
                            .paperCardSurface(
                                fillColor = palette.surfaceAlt,
                                outlineColor = palette.ink,
                                shadowColor = palette.shadow,
                                cornerRadius = 10.dp,
                                borderWidth = 1.4.dp,
                                shadowOffsetX = 2.dp,
                                shadowOffsetY = 2.dp,
                                wobble = 0.6.dp,
                                seed = 505
                            )
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = detail,
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.inkMuted,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PaperButton(
                        text = strings.home,
                        onClick = onGoHome,
                        containerColor = palette.sky,
                        contentColor = palette.onPastel,
                        icon = Icons.Rounded.Home,
                        seed = 507,
                        modifier = Modifier.testTag("error_home_button")
                    )
                    PaperButton(
                        text = strings.retry,
                        onClick = onRetry,
                        containerColor = palette.coral,
                        contentColor = palette.onPastel,
                        icon = Icons.Rounded.Refresh,
                        seed = 508,
                        modifier = Modifier.testTag("error_retry_button")
                    )
                }
            }
            WashiTape(
                color = if (isOffline) palette.coral else palette.yellow,
                width = 72.dp,
                height = 18.dp,
                rotation = if (isOffline) 6f else -5f,
                modifier = Modifier.offset(y = (-8).dp)
            )
        }
    }
}
