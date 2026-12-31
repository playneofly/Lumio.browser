package com.lumio.browser.ui.screens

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.lumio.browser.data.AccentPreset
import com.lumio.browser.data.AppLanguage
import com.lumio.browser.ui.components.VortexButton
import com.lumio.browser.ui.components.VortexIconButton
import com.lumio.browser.ui.components.VortexLogoMark
import com.lumio.browser.ui.components.vortexPanel
import com.lumio.browser.ui.i18n.LocalVortexStrings
import com.lumio.browser.ui.theme.LocalVortexEffects
import com.lumio.browser.ui.theme.LocalVortexPalette

@Composable
fun SettingsScreen(
    accentPreset: AccentPreset,
    effectsEnabled: Boolean,
    hapticsEnabled: Boolean,
    soundsEnabled: Boolean,
    adBlockEnabled: Boolean,
    totalBlocked: Int,
    language: AppLanguage,
    onAccentChange: (AccentPreset) -> Unit,
    onEffectsChange: (Boolean) -> Unit,
    onHapticsChange: (Boolean) -> Unit,
    onSoundsChange: (Boolean) -> Unit,
    onAdBlockChange: (Boolean) -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onClearHistory: () -> Unit,
    onClearBookmarks: () -> Unit,
    onClearDownloads: () -> Unit,
    onClearTabs: () -> Unit,
    onClearCacheCookies: () -> Unit,
    onClearAll: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalVortexPalette.current
    val strings = LocalVortexStrings.current
    val effects = LocalVortexEffects.current
    var showClearDialog by remember { mutableStateOf(false) }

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
            verticalAlignment = Alignment.CenterVertically
        ) {
            VortexIconButton(
                icon = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = strings.back,
                onClick = onBack,
                visualSize = 40.dp
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = strings.settings.uppercase(),
                style = MaterialTheme.typography.headlineSmall,
                color = palette.textPrimary
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Neon Accent Color Picker
            SettingsCard {
                SectionHeader(Icons.Rounded.Palette, strings.accentColorTitle)
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val items = listOf(
                        AccentPreset.CRIMSON to strings.accentCrimson,
                        AccentPreset.PURPLE to strings.accentPurple,
                        AccentPreset.CYAN to strings.accentCyan,
                        AccentPreset.GREEN to strings.accentGreen
                    )
                    items.forEach { (preset, label) ->
                        val color = Color(preset.hex)
                        val selected = preset == accentPreset
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .vortexPanel(
                                    fillColor = if (selected) color.copy(alpha = 0.22f) else palette.surfaceElevated,
                                    borderColor = if (selected) color else palette.surfaceStroke,
                                    glowColor = color.copy(alpha = 0.45f),
                                    cutSize = 8.dp,
                                    borderWidth = if (selected) 1.6.dp else 1.dp,
                                    glowEnabled = selected && effects.effectsEnabled
                                )
                                .clip(CutCornerShape(topStart = 8.dp, bottomEnd = 8.dp))
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    role = Role.RadioButton,
                                    onClick = { onAccentChange(preset) }
                                )
                                .padding(vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .vortexPanel(
                                        fillColor = color,
                                        borderColor = color,
                                        cutSize = 4.dp,
                                        borderWidth = 1.dp,
                                        glowEnabled = false
                                    )
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) color else palette.textMuted
                            )
                        }
                    }
                }
            }

            // Visual Effects, Haptics & Sounds
            SettingsCard {
                SectionHeader(Icons.Rounded.AutoAwesome, strings.effectsTitle)
                Spacer(modifier = Modifier.height(6.dp))
                ToggleRow(
                    label = if (effectsEnabled) strings.effectsOn else strings.effectsOff,
                    checked = effectsEnabled,
                    onCheckedChange = onEffectsChange
                )
                ToggleRow(
                    label = strings.hapticsLabel,
                    checked = hapticsEnabled,
                    onCheckedChange = onHapticsChange
                )
                ToggleRow(
                    label = strings.soundsLabel,
                    checked = soundsEnabled,
                    onCheckedChange = onSoundsChange
                )
            }

            // Ad & Tracker Shield
            SettingsCard {
                SectionHeader(Icons.Rounded.Shield, strings.shieldTitle)
                Spacer(modifier = Modifier.height(6.dp))
                ToggleRow(
                    label = "${if (adBlockEnabled) strings.shieldOn else strings.shieldOff} · ${strings.blockedTotal}: $totalBlocked",
                    checked = adBlockEnabled,
                    onCheckedChange = onAdBlockChange
                )
            }

            // Language (EN / FA RTL)
            SettingsCard {
                SectionHeader(Icons.Rounded.Language, strings.languageTitle)
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    VortexButton(
                        text = strings.languageEnglish,
                        onClick = { onLanguageChange(AppLanguage.EN) },
                        accent = language == AppLanguage.EN,
                        height = 46.dp,
                        modifier = Modifier.weight(1f)
                    )
                    VortexButton(
                        text = strings.languagePersian,
                        onClick = { onLanguageChange(AppLanguage.FA) },
                        accent = language == AppLanguage.FA,
                        height = 46.dp,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Local Privacy & Clear Data
            SettingsCard {
                Text(
                    text = strings.privacyTitle,
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.textPrimary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = strings.privacyNote,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textMuted
                )
                Spacer(modifier = Modifier.height(12.dp))
                VortexButton(
                    text = strings.clearData,
                    onClick = { showClearDialog = true },
                    accent = false,
                    containerColor = palette.danger.copy(alpha = 0.22f),
                    contentColor = palette.danger,
                    icon = Icons.Rounded.DeleteSweep,
                    height = 48.dp,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // About Vortex Browser
            SettingsCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    VortexLogoMark(modifier = Modifier.size(52.dp), spinning = false)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${strings.aboutTitle} · ${strings.versionLabel}",
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.textPrimary
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = strings.aboutBody,
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textMuted
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }

    if (showClearDialog) {
        Dialog(onDismissRequest = { showClearDialog = false }) {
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
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = strings.clearDataTitle,
                    style = MaterialTheme.typography.headlineSmall,
                    color = palette.textPrimary
                )
                Text(
                    text = strings.clearDataConfirm,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textMuted
                )
                VortexButton(strings.clearHistoryOnly, { onClearHistory(); showClearDialog = false }, accent = false, modifier = Modifier.fillMaxWidth())
                VortexButton(strings.clearBookmarksOnly, { onClearBookmarks(); showClearDialog = false }, accent = false, modifier = Modifier.fillMaxWidth())
                VortexButton(strings.clearDownloadsOnly, { onClearDownloads(); showClearDialog = false }, accent = false, modifier = Modifier.fillMaxWidth())
                VortexButton(strings.clearTabsOnly, { onClearTabs(); showClearDialog = false }, accent = false, modifier = Modifier.fillMaxWidth())
                VortexButton(strings.clearCacheCookies, { onClearCacheCookies(); showClearDialog = false }, accent = false, modifier = Modifier.fillMaxWidth())
                VortexButton(strings.clearAll, { onClearAll(); showClearDialog = false }, accent = true, modifier = Modifier.fillMaxWidth())
                VortexButton(strings.cancel, { showClearDialog = false }, accent = false, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun SettingsCard(content: @Composable () -> Unit) {
    val palette = LocalVortexPalette.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .vortexPanel(
                fillColor = palette.surface,
                borderColor = palette.surfaceStroke,
                cutSize = 12.dp,
                borderWidth = 1.2.dp,
                glowEnabled = false
            )
            .padding(16.dp)
    ) {
        content()
    }
}

@Composable
private fun SectionHeader(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String
) {
    val palette = LocalVortexPalette.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = palette.accent, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = title, style = MaterialTheme.typography.labelLarge, color = palette.textPrimary)
    }
}

@Composable
private fun ToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val palette = LocalVortexPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = palette.textPrimary,
            modifier = Modifier.weight(1f)
        )
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
