package com.lumio.browser.ui.screens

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lumio.browser.ui.components.VortexButton
import com.lumio.browser.ui.components.VortexLogoMark
import com.lumio.browser.ui.components.vortexPanel
import com.lumio.browser.ui.i18n.LocalVortexStrings
import com.lumio.browser.ui.theme.LocalVortexEffects
import com.lumio.browser.ui.theme.LocalVortexPalette

@Composable
fun VortexErrorScreen(
    isOffline: Boolean,
    detail: String,
    onRetry: () -> Unit,
    onGoHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalVortexPalette.current
    val strings = LocalVortexStrings.current
    val effects = LocalVortexEffects.current

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 440.dp)
                .fillMaxWidth()
                .vortexPanel(
                    fillColor = palette.surface,
                    borderColor = palette.accent,
                    glowColor = palette.accentGlow,
                    cutSize = 16.dp,
                    borderWidth = 1.6.dp,
                    glowEnabled = effects.effectsEnabled
                )
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            VortexLogoMark(modifier = Modifier.size(84.dp), spinning = false)
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = if (isOffline) strings.offlineTitle else strings.pageErrorTitle,
                style = MaterialTheme.typography.headlineSmall,
                color = palette.accent,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = if (isOffline) strings.offlineBody else strings.pageErrorBody,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textMuted,
                textAlign = TextAlign.Center
            )
            if (detail.isNotBlank()) {
                Spacer(modifier = Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .vortexPanel(
                            fillColor = palette.surfaceElevated,
                            borderColor = palette.surfaceStroke,
                            cutSize = 8.dp,
                            borderWidth = 1.dp,
                            glowEnabled = false
                        )
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = detail,
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textMuted,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                VortexButton(
                    text = strings.home,
                    onClick = onGoHome,
                    accent = false,
                    icon = Icons.Rounded.Home
                )
                VortexButton(
                    text = strings.retry,
                    onClick = onRetry,
                    accent = true,
                    pulse = true,
                    icon = Icons.Rounded.Refresh
                )
            }
        }
    }
}
