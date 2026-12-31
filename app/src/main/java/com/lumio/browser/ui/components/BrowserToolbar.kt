package com.lumio.browser.ui.components

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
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
import com.lumio.browser.ui.i18n.LocalPaperStrings
import com.lumio.browser.ui.theme.LocalPaperPalette

@Composable
fun BrowserTopBar(
    addressText: String,
    isHttps: Boolean,
    isLoading: Boolean,
    progress: Int,
    onAddressSubmit: (String) -> Unit,
    onReloadOrStop: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPaperPalette.current
    val strings = LocalPaperStrings.current
    val focusManager = LocalFocusManager.current
    var draft by remember(addressText) { mutableStateOf(addressText) }
    var focused by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .paperCardSurface(
                        fillColor = palette.surface,
                        outlineColor = palette.ink,
                        shadowColor = palette.shadow,
                        cornerRadius = 15.dp,
                        borderWidth = 2.dp,
                        shadowOffsetX = 3.dp,
                        shadowOffsetY = 3.dp,
                        wobble = 0.9.dp,
                        seed = 11
                    )
                    .clip(RoundedCornerShape(15.dp))
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = if (isHttps && !focused) Icons.Rounded.Lock else Icons.Rounded.Search,
                        contentDescription = null,
                        tint = if (isHttps && !focused) palette.mint else palette.inkMuted,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (draft.isEmpty()) {
                            Text(
                                text = strings.addressPlaceholder,
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.inkMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        BasicTextField(
                            value = draft,
                            onValueChange = { draft = it },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                color = palette.ink,
                                fontWeight = FontWeight.Medium
                            ),
                            cursorBrush = SolidColor(palette.ink),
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
                                .testTag("toolbar_address_input")
                                .onFocusChanged { state ->
                                    focused = state.isFocused
                                }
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
                                tint = palette.inkMuted,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            PaperIconButton(
                icon = if (isLoading) Icons.Rounded.Close else Icons.Rounded.Refresh,
                contentDescription = if (isLoading) strings.stop else strings.reload,
                onClick = onReloadOrStop,
                containerColor = if (isLoading) palette.coral else palette.sky,
                contentColor = palette.onPastel,
                visualSize = 42.dp,
                seed = 13,
                modifier = Modifier.testTag("toolbar_reload_button")
            )
        }

        if (isLoading) {
            Spacer(modifier = Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .paperCardSurface(
                        fillColor = palette.surfaceAlt,
                        outlineColor = palette.ink,
                        shadowColor = palette.shadow,
                        cornerRadius = 4.dp,
                        borderWidth = 1.2.dp,
                        shadowOffsetX = 0.dp,
                        shadowOffsetY = 0.dp,
                        wobble = 0.4.dp,
                        seed = 17
                    )
                    .clip(RoundedCornerShape(4.dp))
            ) {
                val fraction = (progress / 100f).coerceIn(0.08f, 1f)
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction)
                        .height(6.dp)
                        .background(palette.coral)
                )
            }
        }
    }
}

@Composable
fun BrowserBottomBar(
    canGoBack: Boolean,
    canGoForward: Boolean,
    tabCount: Int,
    onBack: () -> Unit,
    onForward: () -> Unit,
    onHome: () -> Unit,
    onTabs: () -> Unit,
    onMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPaperPalette.current
    val strings = LocalPaperStrings.current

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        PaperIconButton(
            icon = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = strings.back,
            onClick = onBack,
            enabled = canGoBack,
            containerColor = palette.surface,
            visualSize = 40.dp,
            seed = 21,
            modifier = Modifier.testTag("toolbar_back_button")
        )

        PaperIconButton(
            icon = Icons.AutoMirrored.Rounded.ArrowForward,
            contentDescription = strings.forward,
            onClick = onForward,
            enabled = canGoForward,
            containerColor = palette.surface,
            visualSize = 40.dp,
            seed = 22,
            modifier = Modifier.testTag("toolbar_forward_button")
        )

        PaperIconButton(
            icon = Icons.Rounded.Home,
            contentDescription = strings.home,
            onClick = onHome,
            containerColor = palette.yellow,
            contentColor = palette.onPastel,
            visualSize = 42.dp,
            seed = 23,
            modifier = Modifier.testTag("toolbar_home_button")
        )

        // Stacked-paper tab counter button
        Box(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .squashClickable(onClick = onTabs)
                .testTag("toolbar_tabs_button"),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .paperCardSurface(
                        fillColor = palette.mint,
                        outlineColor = palette.ink,
                        shadowColor = palette.shadow,
                        cornerRadius = 11.dp,
                        borderWidth = 1.9.dp,
                        shadowOffsetX = 3.dp,
                        shadowOffsetY = 3.dp,
                        wobble = 0.8.dp,
                        seed = 24
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (tabCount > 99) "99+" else tabCount.toString(),
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 14.sp),
                    color = palette.onPastel
                )
            }
        }

        PaperIconButton(
            icon = Icons.Rounded.MoreVert,
            contentDescription = strings.menu,
            onClick = onMenu,
            containerColor = palette.lavender,
            contentColor = palette.onPastel,
            visualSize = 40.dp,
            seed = 25,
            modifier = Modifier.testTag("toolbar_menu_button")
        )
    }
}
