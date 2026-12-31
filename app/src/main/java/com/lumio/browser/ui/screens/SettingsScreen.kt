package com.lumio.browser.ui.screens

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.lumio.browser.data.AppLanguage
import com.lumio.browser.data.MascotMood
import com.lumio.browser.data.ThemeMode
import com.lumio.browser.ui.components.PaperButton
import com.lumio.browser.ui.components.PaperIconButton
import com.lumio.browser.ui.components.PaperMascot
import com.lumio.browser.ui.components.paperCardSurface
import com.lumio.browser.ui.i18n.LocalPaperStrings
import com.lumio.browser.ui.theme.LocalPaperPalette

@Composable
fun SettingsScreen(
    themeMode: ThemeMode,
    language: AppLanguage,
    onThemeModeChange: (ThemeMode) -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onClearHistory: () -> Unit,
    onClearBookmarks: () -> Unit,
    onClearTabs: () -> Unit,
    onClearCacheCookies: () -> Unit,
    onClearAll: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPaperPalette.current
    val strings = LocalPaperStrings.current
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
            PaperIconButton(
                icon = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = strings.back,
                onClick = onBack,
                containerColor = palette.surface,
                visualSize = 40.dp,
                seed = 1001,
                modifier = Modifier.testTag("settings_back_button")
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = strings.settings,
                style = MaterialTheme.typography.headlineSmall,
                color = palette.ink
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Paper Style (Light / Dark / System)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .paperCardSurface(
                        fillColor = palette.surface,
                        outlineColor = palette.ink,
                        shadowColor = palette.shadow,
                        cornerRadius = 18.dp,
                        borderWidth = 2.2.dp,
                        shadowOffsetX = 4.dp,
                        shadowOffsetY = 4.dp,
                        wobble = 1.1.dp,
                        seed = 1020
                    )
                    .padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Palette, contentDescription = null, tint = palette.ink, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = strings.appearanceSectionTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.ink
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PaperButton(
                        text = strings.themeSystem,
                        onClick = { onThemeModeChange(ThemeMode.SYSTEM) },
                        containerColor = if (themeMode == ThemeMode.SYSTEM) palette.lavender else palette.surfaceAlt,
                        contentColor = if (themeMode == ThemeMode.SYSTEM) palette.onPastel else palette.ink,
                        height = 46.dp,
                        seed = 1021,
                        modifier = Modifier.weight(1f)
                    )
                    PaperButton(
                        text = strings.themeLight,
                        onClick = { onThemeModeChange(ThemeMode.LIGHT) },
                        containerColor = if (themeMode == ThemeMode.LIGHT) palette.yellow else palette.surfaceAlt,
                        contentColor = if (themeMode == ThemeMode.LIGHT) palette.onPastel else palette.ink,
                        height = 46.dp,
                        seed = 1022,
                        modifier = Modifier.weight(1f)
                    )
                    PaperButton(
                        text = strings.themeDark,
                        onClick = { onThemeModeChange(ThemeMode.DARK) },
                        containerColor = if (themeMode == ThemeMode.DARK) palette.sky else palette.surfaceAlt,
                        contentColor = if (themeMode == ThemeMode.DARK) palette.onPastel else palette.ink,
                        height = 46.dp,
                        seed = 1023,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // 2. Language (English / Persian RTL)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .paperCardSurface(
                        fillColor = palette.surface,
                        outlineColor = palette.ink,
                        shadowColor = palette.shadow,
                        cornerRadius = 18.dp,
                        borderWidth = 2.2.dp,
                        shadowOffsetX = 4.dp,
                        shadowOffsetY = 4.dp,
                        wobble = 1.1.dp,
                        seed = 1030
                    )
                    .padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Language, contentDescription = null, tint = palette.ink, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = strings.languageSectionTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.ink
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PaperButton(
                        text = strings.languageEnglish,
                        onClick = { onLanguageChange(AppLanguage.EN) },
                        containerColor = if (language == AppLanguage.EN) palette.pink else palette.surfaceAlt,
                        contentColor = if (language == AppLanguage.EN) palette.onPastel else palette.ink,
                        height = 46.dp,
                        seed = 1031,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("settings_lang_en")
                    )
                    PaperButton(
                        text = strings.languagePersian,
                        onClick = { onLanguageChange(AppLanguage.FA) },
                        containerColor = if (language == AppLanguage.FA) palette.pink else palette.surfaceAlt,
                        contentColor = if (language == AppLanguage.FA) palette.onPastel else palette.ink,
                        height = 46.dp,
                        seed = 1032,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("settings_lang_fa")
                    )
                }
            }

            // 3. Local Privacy & Clear Data
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .paperCardSurface(
                        fillColor = palette.surface,
                        outlineColor = palette.ink,
                        shadowColor = palette.shadow,
                        cornerRadius = 18.dp,
                        borderWidth = 2.2.dp,
                        shadowOffsetX = 4.dp,
                        shadowOffsetY = 4.dp,
                        wobble = 1.1.dp,
                        seed = 1040
                    )
                    .padding(16.dp)
            ) {
                Text(
                    text = strings.privacySectionTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.ink
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = strings.privacyNote,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.inkMuted
                )
                Spacer(modifier = Modifier.height(12.dp))
                PaperButton(
                    text = strings.clearData,
                    onClick = { showClearDialog = true },
                    containerColor = palette.coral,
                    contentColor = palette.onPastel,
                    icon = Icons.Rounded.DeleteSweep,
                    height = 48.dp,
                    seed = 1041,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_clear_data_button")
                )
            }

            // 4. About Paper Browser
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .paperCardSurface(
                        fillColor = palette.surfaceAlt,
                        outlineColor = palette.ink,
                        shadowColor = palette.shadow,
                        cornerRadius = 18.dp,
                        borderWidth = 2.dp,
                        shadowOffsetX = 3.5.dp,
                        shadowOffsetY = 3.5.dp,
                        wobble = 1.0.dp,
                        seed = 1050
                    )
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PaperMascot(modifier = Modifier.size(64.dp), mood = MascotMood.HAPPY)
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${strings.aboutTitle} · ${strings.versionLabel}",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.ink
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = strings.aboutBody,
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.inkMuted
                    )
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
                    .paperCardSurface(
                        fillColor = palette.surface,
                        outlineColor = palette.ink,
                        shadowColor = palette.shadow,
                        cornerRadius = 20.dp,
                        borderWidth = 2.4.dp,
                        shadowOffsetX = 5.dp,
                        shadowOffsetY = 5.dp,
                        wobble = 1.2.dp,
                        seed = 1060
                    )
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = strings.clearDataTitle,
                    style = MaterialTheme.typography.headlineSmall,
                    color = palette.ink
                )
                Text(
                    text = strings.clearDataConfirm,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.inkMuted
                )
                PaperButton(
                    text = strings.clearHistoryOnly,
                    onClick = { onClearHistory(); showClearDialog = false },
                    containerColor = palette.sky,
                    modifier = Modifier.fillMaxWidth()
                )
                PaperButton(
                    text = strings.clearBookmarksOnly,
                    onClick = { onClearBookmarks(); showClearDialog = false },
                    containerColor = palette.yellow,
                    modifier = Modifier.fillMaxWidth()
                )
                PaperButton(
                    text = strings.clearTabsOnly,
                    onClick = { onClearTabs(); showClearDialog = false },
                    containerColor = palette.mint,
                    modifier = Modifier.fillMaxWidth()
                )
                PaperButton(
                    text = strings.clearCacheCookies,
                    onClick = { onClearCacheCookies(); showClearDialog = false },
                    containerColor = palette.lavender,
                    modifier = Modifier.fillMaxWidth()
                )
                PaperButton(
                    text = strings.clearEverything,
                    onClick = { onClearAll(); showClearDialog = false },
                    containerColor = palette.coral,
                    modifier = Modifier.fillMaxWidth()
                )
                PaperButton(
                    text = strings.cancel,
                    onClick = { showClearDialog = false },
                    containerColor = palette.surfaceAlt,
                    contentColor = palette.ink,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
