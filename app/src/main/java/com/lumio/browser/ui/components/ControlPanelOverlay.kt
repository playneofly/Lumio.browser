package com.lumio.browser.ui.components

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Debug
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.BookmarkRemove
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.lumio.browser.data.AccentPreset
import com.lumio.browser.ui.i18n.LocalVortexStrings
import com.lumio.browser.ui.theme.LocalVortexEffects
import com.lumio.browser.ui.theme.LocalVortexPalette
import kotlinx.coroutines.delay

@Composable
fun ControlPanelOverlay(
    visible: Boolean,
    accentPreset: AccentPreset,
    effectsEnabled: Boolean,
    adBlockEnabled: Boolean,
    totalBlocked: Int,
    tabBlocked: Int,
    canBookmarkCurrent: Boolean,
    isBookmarked: Boolean,
    canShare: Boolean,
    onDismiss: () -> Unit,
    onAccentChange: (AccentPreset) -> Unit,
    onEffectsChange: (Boolean) -> Unit,
    onAdBlockChange: (Boolean) -> Unit,
    onNewTab: () -> Unit,
    onToggleBookmark: () -> Unit,
    onShare: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val palette = LocalVortexPalette.current
    val strings = LocalVortexStrings.current
    val effects = LocalVortexEffects.current
    val context = LocalContext.current

    var batteryPct by remember { mutableIntStateOf(readBatteryPercent(context)) }
    var isCharging by remember { mutableStateOf(readIsCharging(context)) }
    var appRamMb by remember { mutableIntStateOf(readAppMemoryMb()) }

    LaunchedEffect(visible) {
        while (visible) {
            batteryPct = readBatteryPercent(context)
            isCharging = readIsCharging(context)
            appRamMb = readAppMemoryMb()
            delay(2500)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedVisibility(visible = visible, enter = fadeIn(), exit = fadeOut()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.62f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismiss
                    )
            )
        }

        AnimatedVisibility(
            visible = visible,
            enter = slideInVertically { it },
            exit = slideOutVertically { it },
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
                    .vortexPanel(
                        fillColor = palette.surface,
                        borderColor = palette.accent,
                        glowColor = palette.accentGlow,
                        cutSize = 16.dp,
                        borderWidth = 1.6.dp,
                        glowEnabled = effects.effectsEnabled
                    )
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.controlPanel.uppercase(),
                        style = MaterialTheme.typography.headlineSmall,
                        color = palette.textPrimary
                    )
                    VortexIconButton(
                        icon = Icons.Rounded.Close,
                        contentDescription = strings.close,
                        onClick = onDismiss,
                        visualSize = 36.dp
                    )
                }

                // Real Telemetry: Battery & App RAM
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TelemetryTile(
                        icon = if (isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                        label = if (isCharging) strings.chargingLabel else strings.batteryLabel,
                        value = if (batteryPct >= 0) "$batteryPct%" else "--",
                        modifier = Modifier.weight(1f)
                    )
                    TelemetryTile(
                        icon = Icons.Rounded.Memory,
                        label = strings.memoryLabel,
                        value = "$appRamMb MB",
                        modifier = Modifier.weight(1f)
                    )
                }

                // Ad & Tracker Shield + Real Counter
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .vortexPanel(
                            fillColor = palette.surfaceElevated,
                            borderColor = if (adBlockEnabled) palette.accent else palette.surfaceStroke,
                            cutSize = 10.dp,
                            borderWidth = 1.3.dp,
                            glowEnabled = false
                        )
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = null,
                            tint = if (adBlockEnabled) palette.accent else palette.textMuted,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = strings.shieldTitle,
                                style = MaterialTheme.typography.labelLarge,
                                color = palette.textPrimary
                            )
                            Text(
                                text = "${strings.blockedTotal}: $totalBlocked · ${strings.blockedThisTab}: $tabBlocked",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textMuted
                            )
                        }
                    }
                    Switch(checked = adBlockEnabled, onCheckedChange = onAdBlockChange)
                }

                // Quick Accent Color Picker
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = strings.accentColorTitle,
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.textMuted
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AccentPreset.entries.forEach { preset ->
                            val swatch = Color(preset.hex)
                            val selected = preset == accentPreset
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .vortexPanel(
                                        fillColor = swatch,
                                        borderColor = if (selected) palette.textPrimary else Color.Transparent,
                                        glowColor = swatch.copy(alpha = 0.7f),
                                        cutSize = 7.dp,
                                        borderWidth = if (selected) 2.dp else 0.dp,
                                        glowEnabled = selected && effects.effectsEnabled
                                    )
                                    .clip(CutCornerShape(topStart = 7.dp, bottomEnd = 7.dp))
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null,
                                        role = Role.RadioButton,
                                        onClick = { onAccentChange(preset) }
                                    )
                            )
                        }
                    }
                }

                // Quick Actions Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    VortexButton(
                        text = if (effectsEnabled) strings.effectsOn else strings.effectsOff,
                        onClick = { onEffectsChange(!effectsEnabled) },
                        accent = effectsEnabled,
                        height = 46.dp,
                        modifier = Modifier.weight(1f)
                    )
                    VortexButton(
                        text = strings.newTab,
                        onClick = onNewTab,
                        accent = false,
                        icon = Icons.Rounded.Add,
                        height = 46.dp,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (canBookmarkCurrent) {
                        VortexButton(
                            text = if (isBookmarked) strings.removeBookmark else strings.addBookmark,
                            onClick = onToggleBookmark,
                            accent = false,
                            icon = if (isBookmarked) Icons.Rounded.BookmarkRemove else Icons.Rounded.BookmarkAdd,
                            height = 46.dp,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (canShare) {
                        VortexButton(
                            text = strings.share,
                            onClick = onShare,
                            accent = false,
                            icon = Icons.Rounded.Share,
                            height = 46.dp,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    VortexButton(
                        text = strings.settings,
                        onClick = onOpenSettings,
                        accent = true,
                        icon = Icons.Rounded.Settings,
                        height = 46.dp,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun TelemetryTile(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    val palette = LocalVortexPalette.current
    Row(
        modifier = modifier
            .vortexPanel(
                fillColor = palette.surfaceElevated,
                borderColor = palette.surfaceStroke,
                cutSize = 10.dp,
                borderWidth = 1.1.dp,
                glowEnabled = false
            )
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = palette.accent,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = palette.textMuted
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = palette.textPrimary
            )
        }
    }
}

private fun readBatteryPercent(context: Context): Int {
    return runCatching {
        val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
        if (level >= 0 && scale > 0) (level * 100) / scale else -1
    }.getOrDefault(-1)
}

private fun readIsCharging(context: Context): Boolean {
    return runCatching {
        val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val status = intent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL
    }.getOrDefault(false)
}

private fun readAppMemoryMb(): Int {
    return runCatching {
        val javaUsed = Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory()
        val nativeUsed = Debug.getNativeHeapAllocatedSize()
        ((javaUsed + nativeUsed) / (1024L * 1024L)).toInt().coerceAtLeast(1)
    }.getOrDefault(0)
}
