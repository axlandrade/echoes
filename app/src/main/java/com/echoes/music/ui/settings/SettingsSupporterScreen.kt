package com.echoes.music.ui.settings

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.echoes.music.BuildConfig
import com.echoes.music.R
import com.echoes.music.billing.SupporterBillingConfig
import com.echoes.music.domain.model.AccentPalette
import com.echoes.music.domain.model.AppIconVariant
import com.echoes.music.domain.model.AppLanguage
import com.echoes.music.domain.model.NowPlayingStyle
import com.echoes.music.domain.model.ThemeMode
import com.echoes.music.ui.i18n.AppLocaleManager
import com.echoes.music.ui.library.LibraryFilterSettingsContent
import com.echoes.music.ui.library.LibraryUiState
import com.echoes.music.ui.theme.AmberGlow
import com.echoes.music.ui.theme.AmberGlowLight
import com.echoes.music.ui.theme.AuroraTeal
import com.echoes.music.ui.theme.AuroraTealLight
import com.echoes.music.ui.theme.EchoViolet
import com.echoes.music.ui.theme.EchoVioletLight
import com.echoes.music.ui.theme.RoseNebula
import com.echoes.music.ui.theme.RoseNebulaLight
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsSupporterScreen(
    uiState: SettingsUiState,
    libraryUiState: LibraryUiState,
    isDarkTheme: Boolean,
    dynamicAlbumAccent: Color?,
    onBack: () -> Unit,
    onSupportClick: () -> Unit,
    onRestorePurchases: () -> Unit,
    onDismissMessage: () -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSelectThemeMode: (ThemeMode) -> Unit,
    onSelectAmoled: (Boolean) -> Unit,
    onSelectPalette: (AccentPalette) -> Unit,
    onSelectNowPlayingStyle: (NowPlayingStyle) -> Unit,
    onSelectAppIcon: (AppIconVariant) -> Unit,
    onToggleFolder: (folderPath: String, included: Boolean) -> Unit,
    onMinDurationFilterEnabledChange: (Boolean) -> Unit,
    onMinDurationSecondsChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isSupporter = uiState.isSupporter
    val prefs = uiState.savedPreferences
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    val effectiveAmoled = isSupporter && prefs.pureBlackAmoled
    val amoledApplicable = isSupporter && isDarkTheme
    val effectivePalette = if (isSupporter || !prefs.accentPalette.requiresSupporter) {
        prefs.accentPalette
    } else {
        AccentPalette.DYNAMIC_ALBUM
    }
    val effectiveStyle = if (isSupporter || !prefs.nowPlayingStyle.requiresSupporter) {
        prefs.nowPlayingStyle
    } else {
        NowPlayingStyle.ATMOSPHERIC_CLASSIC
    }
    val effectiveIcon = if (isSupporter || !prefs.appIconVariant.requiresSupporter) {
        prefs.appIconVariant
    } else {
        AppIconVariant.DEFAULT_GRAPHITE
    }

    val violetSwatch = if (isDarkTheme) EchoViolet else EchoVioletLight
    val auroraSwatch = if (isDarkTheme) AuroraTeal else AuroraTealLight
    val amberSwatch = if (isDarkTheme) AmberGlow else AmberGlowLight
    val roseSwatch = if (isDarkTheme) RoseNebula else RoseNebulaLight

    BackHandler(onBack = onBack)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = stringResource(R.string.settings_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 4.dp,
                    bottom = 36.dp
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 1. Flavor-specific "Support Echoes" section (src/play vs src/foss)
                item(key = "support_echoes_section") {
                    SupportEchoesSection(
                        supporterState = uiState.supporterState,
                        onSupportClick = onSupportClick,
                        onRestorePurchases = onRestorePurchases,
                        onShowFeedbackMessage = { message ->
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar(message)
                                onDismissMessage()
                            }
                        }
                    )
                }

                // 2. Appearance & Cosmetics Controls
                item(key = "cosmetics_controls") {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Text(
                                text = stringResource(R.string.cosmetics_section_title),
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            // App Language Selector (always free)
                            val activeLanguage = if (prefs.hasSelectedLanguage) {
                                prefs.appLanguage
                            } else {
                                AppLocaleManager.resolveCurrentLanguage()
                            }
                            Text(
                                text = stringResource(R.string.language_section_label),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                StyleOptionChip(
                                    label = stringResource(R.string.language_pt_br),
                                    selected = activeLanguage == AppLanguage.PORTUGUESE_BR,
                                    locked = false,
                                    onClick = { onSelectLanguage(AppLanguage.PORTUGUESE_BR) }
                                )
                                StyleOptionChip(
                                    label = stringResource(R.string.language_en),
                                    selected = activeLanguage == AppLanguage.ENGLISH,
                                    locked = false,
                                    onClick = { onSelectLanguage(AppLanguage.ENGLISH) }
                                )
                            }

                            Spacer(modifier = Modifier.height(18.dp))

                            // Theme Mode Selector (Dark / Light / Follow system — always free)
                            Text(
                                text = stringResource(R.string.theme_mode_label),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                StyleOptionChip(
                                    label = stringResource(R.string.theme_mode_dark),
                                    selected = prefs.themeMode == ThemeMode.DARK,
                                    locked = false,
                                    onClick = { onSelectThemeMode(ThemeMode.DARK) }
                                )
                                StyleOptionChip(
                                    label = stringResource(R.string.theme_mode_light),
                                    selected = prefs.themeMode == ThemeMode.LIGHT,
                                    locked = false,
                                    onClick = { onSelectThemeMode(ThemeMode.LIGHT) }
                                )
                                StyleOptionChip(
                                    label = stringResource(R.string.theme_mode_system),
                                    selected = prefs.themeMode == ThemeMode.SYSTEM,
                                    locked = false,
                                    onClick = { onSelectThemeMode(ThemeMode.SYSTEM) }
                                )
                            }

                            Spacer(modifier = Modifier.height(18.dp))

                            // Pure Black AMOLED Toggle (applies when Dark theme is active)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .alpha(if (isDarkTheme) 1f else 0.55f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable(enabled = amoledApplicable) {
                                        onSelectAmoled(!effectiveAmoled)
                                    }
                                    .padding(vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = stringResource(R.string.cosmetic_amoled_label),
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        if (!isSupporter) {
                                            Spacer(modifier = Modifier.width(8.dp))
                                            LockedSupporterBadge()
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = stringResource(R.string.cosmetic_amoled_dark_only_desc),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Switch(
                                    checked = effectiveAmoled && isDarkTheme,
                                    onCheckedChange = onSelectAmoled,
                                    enabled = amoledApplicable,
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                                        checkedTrackColor = MaterialTheme.colorScheme.primary
                                    )
                                )
                            }

                            Spacer(modifier = Modifier.height(18.dp))

                            // Accent Palettes
                            Text(
                                text = stringResource(R.string.cosmetic_palette_label),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                PaletteSwatchChip(
                                    label = stringResource(R.string.palette_dynamic),
                                    swatchColor = dynamicAlbumAccent ?: violetSwatch,
                                    selected = effectivePalette == AccentPalette.DYNAMIC_ALBUM,
                                    locked = false,
                                    onClick = { onSelectPalette(AccentPalette.DYNAMIC_ALBUM) }
                                )
                                PaletteSwatchChip(
                                    label = stringResource(R.string.palette_violet),
                                    swatchColor = violetSwatch,
                                    selected = effectivePalette == AccentPalette.ECHO_VIOLET,
                                    locked = false,
                                    onClick = { onSelectPalette(AccentPalette.ECHO_VIOLET) }
                                )
                                PaletteSwatchChip(
                                    label = stringResource(R.string.palette_aurora),
                                    swatchColor = auroraSwatch,
                                    selected = effectivePalette == AccentPalette.AURORA_TEAL,
                                    locked = !isSupporter,
                                    onClick = { onSelectPalette(AccentPalette.AURORA_TEAL) }
                                )
                                PaletteSwatchChip(
                                    label = stringResource(R.string.palette_amber),
                                    swatchColor = amberSwatch,
                                    selected = effectivePalette == AccentPalette.AMBER_GLOW,
                                    locked = !isSupporter,
                                    onClick = { onSelectPalette(AccentPalette.AMBER_GLOW) }
                                )
                                PaletteSwatchChip(
                                    label = stringResource(R.string.palette_rose),
                                    swatchColor = roseSwatch,
                                    selected = effectivePalette == AccentPalette.ROSE_NEBULA,
                                    locked = !isSupporter,
                                    onClick = { onSelectPalette(AccentPalette.ROSE_NEBULA) }
                                )
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            // Now Playing Layout Style
                            Text(
                                text = stringResource(R.string.cosmetic_now_playing_label),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                StyleOptionChip(
                                    label = stringResource(R.string.style_classic),
                                    selected = effectiveStyle == NowPlayingStyle.ATMOSPHERIC_CLASSIC,
                                    locked = false,
                                    onClick = { onSelectNowPlayingStyle(NowPlayingStyle.ATMOSPHERIC_CLASSIC) }
                                )
                                StyleOptionChip(
                                    label = stringResource(R.string.style_minimal),
                                    selected = effectiveStyle == NowPlayingStyle.MINIMAL_EDGE,
                                    locked = !isSupporter,
                                    onClick = { onSelectNowPlayingStyle(NowPlayingStyle.MINIMAL_EDGE) }
                                )
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            // Alternative App Launcher Icons
                            Text(
                                text = stringResource(R.string.cosmetic_icon_label),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                StyleOptionChip(
                                    label = stringResource(R.string.icon_default),
                                    selected = effectiveIcon == AppIconVariant.DEFAULT_GRAPHITE,
                                    locked = false,
                                    onClick = { onSelectAppIcon(AppIconVariant.DEFAULT_GRAPHITE) }
                                )
                                StyleOptionChip(
                                    label = stringResource(R.string.icon_amber),
                                    selected = effectiveIcon == AppIconVariant.AMOLED_AMBER,
                                    locked = !isSupporter,
                                    onClick = { onSelectAppIcon(AppIconVariant.AMOLED_AMBER) }
                                )
                                StyleOptionChip(
                                    label = stringResource(R.string.icon_aurora),
                                    selected = effectiveIcon == AppIconVariant.AURORA_TEAL,
                                    locked = !isSupporter,
                                    onClick = { onSelectAppIcon(AppIconVariant.AURORA_TEAL) }
                                )
                            }
                        }
                    }
                }

                // 3. Library Filters Section (Folders & Minimum Audio Duration)
                item(key = "library_filters_section") {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.LibraryMusic,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = stringResource(R.string.library_settings_section_title),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            LibraryFilterSettingsContent(
                                folders = libraryUiState.availableFolders,
                                excludedFolders = libraryUiState.excludedFolders,
                                minDurationFilterEnabled = libraryUiState.minDurationFilterEnabled,
                                minDurationSeconds = libraryUiState.minDurationSeconds,
                                isScanning = libraryUiState.isRefreshing,
                                onToggleFolder = onToggleFolder,
                                onMinDurationFilterEnabledChange = onMinDurationFilterEnabledChange,
                                onMinDurationSecondsChange = onMinDurationSecondsChange
                            )
                        }
                    }
                }

                // 4. Open Source, Privacy & GPLv3 Section
                item(key = "about_open_source") {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Code,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = stringResource(R.string.about_section_title),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = stringResource(R.string.about_open_source_body),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            OutlinedButton(
                                onClick = {
                                    runCatching {
                                        val intent = Intent(
                                            Intent.ACTION_VIEW,
                                            Uri.parse(SupporterBillingConfig.GITHUB_REPO_URL)
                                        )
                                        context.startActivity(intent)
                                    }
                                },
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(text = stringResource(R.string.about_github_cta))
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = "Echoes v${BuildConfig.VERSION_NAME} (${BuildConfig.DISTRIBUTION_CHANNEL.uppercase()}) • GNU GPLv3",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PaletteSwatchChip(
    label: String,
    swatchColor: Color,
    selected: Boolean,
    locked: Boolean,
    onClick: () -> Unit
) {
    val checkTint = if (swatchColor.luminance() > 0.5f) Color(0xFF0F1014) else Color.White

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (selected) {
            swatchColor.copy(alpha = 0.16f)
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
        },
        border = BorderStroke(
            width = if (selected) 1.5.dp else 0.5.dp,
            color = if (selected) swatchColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
        ),
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(enabled = !locked, onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(20.dp)
                    .background(
                        color = if (locked) swatchColor.copy(alpha = 0.45f) else swatchColor,
                        shape = CircleShape
                    )
            ) {
                if (selected) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = checkTint,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                color = if (locked) {
                    MaterialTheme.colorScheme.onSurfaceVariant
                } else {
                    MaterialTheme.colorScheme.onSurface
                }
            )
            if (locked) {
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(13.dp)
                )
            }
        }
    }
}

@Composable
private fun StyleOptionChip(
    label: String,
    selected: Boolean,
    locked: Boolean,
    onClick: () -> Unit
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        enabled = !locked,
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium
            )
        },
        trailingIcon = if (locked) {
            {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = null,
                    modifier = Modifier.size(13.dp)
                )
            }
        } else {
            null
        },
        shape = RoundedCornerShape(50),
        colors = FilterChipDefaults.filterChipColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
            labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
            selectedLabelColor = MaterialTheme.colorScheme.primary
        )
    )
}

@Composable
private fun LockedSupporterBadge() {
    Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Lock,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .padding(end = 4.dp)
                    .size(11.dp)
            )
            Text(
                text = stringResource(R.string.supporter_tag),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
