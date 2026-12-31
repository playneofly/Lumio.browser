package com.lumio.browser.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Bookmarks
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lumio.browser.ui.i18n.LocalVortexStrings
import com.lumio.browser.ui.theme.LocalVortexEffects
import com.lumio.browser.ui.theme.LocalVortexPalette

@Composable
fun VortexTopBar(
    addressText: String,
    isHttps: Boolean,
    isLoading: Boolean,
    progress: Int,
    shieldActive: Boolean,
    blockedCount: Int,
    onAddressSubmit: (String) -> Unit,
    onReloadOrStop: () -> Unit,
    onOpenControlPanel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalVortexPalette.current
    val strings = LocalVortexStrings.current
    val effects = LocalVortexEffects.current
    val focusManager = LocalFocusManager.current
    var draft by remember(addressText) { mutableStateOf(addressText) }
    var focused by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // Address bar with angled cut corners
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .vortexPanel(
                        fillColor = palette.surface,
                        borderColor = if (focused) palette.accent else palette.surfaceStroke,
                        glowColor = palette.accentGlow,
                        cutSize = 9.dp,
                        borderWidth = if (focused) 1.6.dp else 1.2.dp,
                        glowEnabled = effects.effectsEnabled && focused
                    )
                    .clip(CutCornerShape(topStart = 9.dp, bottomEnd = 9.dp))
                    .padding(horizontal = 10.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = if (isHttps && !focused) Icons.Rounded.Lock else Icons.Rounded.Search,
                        contentDescription = null,
                        tint = if (isHttps && !focused) palette.success else palette.accent,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (draft.isEmpty()) {
                            Text(
                                text = strings.addressPlaceholder,
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.textMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        BasicTextField(
                            value = draft,
                            onValueChange = { draft = it },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                color = palette.textPrimary,
                                fontWeight = FontWeight.Medium
                            ),
                            cursorBrush = SolidColor(palette.accent),
                            keyboardOptions = KeyboardOptions(
                                imeAction = ImeAction.Go,
                                keyboardType = KeyboardType.Uri
                            ),
                            keyboardActions = KeyboardActions(
                                onGo = {
                                    focusManager.clearFocus()
                                    onAddressSubmit(draft)
                                }
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("address_input")
                                .onFocusChanged { focused = it.isFocused }
                        )
                    }

                    if (draft.isNotEmpty() && focused) {
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    role = Role.Button,
                                    onClick = { draft = "" }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = strings.close,
                                tint = palette.textMuted,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    } else if (shieldActive) {
                        // Compact shield counter badge
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    role = Role.Button,
                                    onClick = onOpenControlPanel
                                )
                                .padding(horizontal = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Shield,
                                contentDescription = strings.shieldTitle,
                                tint = palette.accent,
                                modifier = Modifier.size(15.dp)
                            )
                            if (blockedCount > 0) {
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = if (blockedCount > 99) "99+" else blockedCount.toString(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.accent,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            VortexIconButton(
                icon = if (isLoading) Icons.Rounded.Close else Icons.Rounded.Refresh,
                contentDescription = if (isLoading) strings.stop else strings.reload,
                onClick = onReloadOrStop,
                highlighted = isLoading,
                visualSize = 40.dp,
                modifier = Modifier.testTag("reload_button")
            )
        }

        if (isLoading) {
            VortexLoadBar(progress = progress)
        }
    }
}

@Composable
fun VortexBottomBar(
    canGoBack: Boolean,
    canGoForward: Boolean,
    tabCount: Int,
    onBack: () -> Unit,
    onForward: () -> Unit,
    onHome: () -> Unit,
    onTabs: () -> Unit,
    onSidePanel: () -> Unit,
    onControlPanel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalVortexPalette.current
    val strings = LocalVortexStrings.current
    val effects = LocalVortexEffects.current

    Row(
        modifier = modifier
            .fillMaxWidth()
            .vortexPanel(
                fillColor = palette.surface.copy(alpha = 0.96f),
                borderColor = palette.surfaceStroke,
                glowColor = palette.accent.copy(alpha = 0.22f),
                cutSize = 0.dp,
                borderWidth = 1.dp,
                glowEnabled = false
            )
            .padding(horizontal = 4.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        VortexIconButton(
            icon = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = strings.back,
            onClick = onBack,
            enabled = canGoBack,
            visualSize = 38.dp,
            modifier = Modifier.testTag("nav_back")
        )
        VortexIconButton(
            icon = Icons.AutoMirrored.Rounded.ArrowForward,
            contentDescription = strings.forward,
            onClick = onForward,
            enabled = canGoForward,
            visualSize = 38.dp,
            modifier = Modifier.testTag("nav_forward")
        )
        VortexIconButton(
            icon = Icons.Rounded.Home,
            contentDescription = strings.home,
            onClick = onHome,
            highlighted = true,
            visualSize = 40.dp,
            modifier = Modifier.testTag("nav_home")
        )
        // Angled tab counter
        Box(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    role = Role.Button,
                    onClick = onTabs
                )
                .testTag("nav_tabs"),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .vortexPanel(
                        fillColor = palette.surfaceElevated,
                        borderColor = palette.accent,
                        glowColor = palette.accentGlow,
                        cutSize = 8.dp,
                        borderWidth = 1.5.dp,
                        glowEnabled = effects.effectsEnabled
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (tabCount > 99) "99+" else tabCount.toString(),
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                    color = palette.accent
                )
            }
        }
        VortexIconButton(
            icon = Icons.Rounded.Bookmarks,
            contentDescription = strings.sidePanel,
            onClick = onSidePanel,
            visualSize = 38.dp,
            modifier = Modifier.testTag("nav_library")
        )
        VortexIconButton(
            icon = Icons.Rounded.Tune,
            contentDescription = strings.controlPanel,
            onClick = onControlPanel,
            visualSize = 38.dp,
            modifier = Modifier.testTag("nav_control")
        )
    }
}
