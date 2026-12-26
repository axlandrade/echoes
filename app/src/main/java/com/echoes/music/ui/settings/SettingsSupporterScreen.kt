package com.echoes.music.ui.settings

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.echoes.music.BuildConfig
import com.echoes.music.R
import com.echoes.music.billing.SupporterBillingConfig
import com.echoes.music.domain.model.AccentPalette
import com.echoes.music.domain.model.AppIconVariant
import com.echoes.music.domain.model.NowPlayingStyle
import com.echoes.music.ui.theme.AmberGlow
import com.echoes.music.ui.theme.AuroraTeal
import com.echoes.music.ui.theme.EchoViolet
import com.echoes.music.ui.theme.GraphiteBackground
import com.echoes.music.ui.theme.GraphiteSurface
import com.echoes.music.ui.theme.PureAmoledBlack
import com.echoes.music.ui.theme.RoseNebula

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsSupporterScreen(
    uiState: SettingsUiState,
    dynamicAlbumAccent: Color?,
    onBack: () -> Unit,
    onSupportClick: () -> Unit,
    onRestorePurchases: () -> Unit,
    onDismissMessage: () -> Unit,
    onSelectAmoled: (Boolean) -> Unit,
    onSelectPalette: (AccentPalette) -> Unit,
    onSelectNowPlayingStyle: (NowPlayingStyle) -> Unit,
    onSelectAppIcon: (AppIconVariant) -> Unit,
    onResetLockedPreview: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val supporter = uiState.supporterState
    val isSupporter = supporter.isSupporter

    BackHandler(onBack = onBack)

    Surface(
        color = MaterialTheme.colorScheme.background,
        modifier = modifier.fillMaxSize()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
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
                // 1. Support Echoes Card
                item(key = "supporter_card") {
                    SupporterHeroCard(
                        isSupporter = isSupporter,
                        formattedPrice = supporter.formattedPrice,
                        isProcessing = supporter.isProcessing,
                        distributionChannel = supporter.distributionChannel,
                        statusMessage = supporter.statusMessage,
                        onSupportClick = onSupportClick,
                        onRestorePurchases = onRestorePurchases,
                        onDismissMessage = onDismissMessage
                    )
                }

                // 2. Live Interactive Visual Preview Card
                item(key = "live_preview_card") {
                    CosmeticLivePreviewCard(
                        pureBlackAmoled = uiState.previewPureBlackAmoled,
                        accentPalette = uiState.previewAccentPalette,
                        nowPlayingStyle = uiState.previewNowPlayingStyle,
                        dynamicAlbumAccent = dynamicAlbumAccent,
                        isShowingLockedPreview = uiState.isShowingLockedPreview,
                        onResetPreview = onResetLockedPreview
                    )
                }

                // 3. Appearance & Cosmetics Controls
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

                            // Pure Black AMOLED Toggle
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable {
                                        onSelectAmoled(!uiState.previewPureBlackAmoled)
                                    }
                                    .padding(vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = "Preto Puro (AMOLED)",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        SupporterTag(locked = !isSupporter)
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "Fundo #000000 absoluto para telas OLED. Toque para testar na prévia.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Switch(
                                    checked = uiState.previewPureBlackAmoled,
                                    onCheckedChange = onSelectAmoled,
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                                        checkedTrackColor = MaterialTheme.colorScheme.primary
                                    )
                                )
                            }

                            Spacer(modifier = Modifier.height(18.dp))

                            // Accent Palettes
                            Text(
                                text = "Paleta de Cores",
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
                                    label = "Capa Dinâmica",
                                    swatchColor = dynamicAlbumAccent ?: EchoViolet,
                                    selected = uiState.previewAccentPalette == AccentPalette.DYNAMIC_ALBUM,
                                    locked = false,
                                    onClick = { onSelectPalette(AccentPalette.DYNAMIC_ALBUM) }
                                )
                                PaletteSwatchChip(
                                    label = "Violeta Echo",
                                    swatchColor = EchoViolet,
                                    selected = uiState.previewAccentPalette == AccentPalette.ECHO_VIOLET,
                                    locked = false,
                                    onClick = { onSelectPalette(AccentPalette.ECHO_VIOLET) }
                                )
                                PaletteSwatchChip(
                                    label = "Aurora Teal",
                                    swatchColor = AuroraTeal,
                                    selected = uiState.previewAccentPalette == AccentPalette.AURORA_TEAL,
                                    locked = !isSupporter,
                                    onClick = { onSelectPalette(AccentPalette.AURORA_TEAL) }
                                )
                                PaletteSwatchChip(
                                    label = "Âmbar Noturno",
                                    swatchColor = AmberGlow,
                                    selected = uiState.previewAccentPalette == AccentPalette.AMBER_GLOW,
                                    locked = !isSupporter,
                                    onClick = { onSelectPalette(AccentPalette.AMBER_GLOW) }
                                )
                                PaletteSwatchChip(
                                    label = "Nebulosa Rosa",
                                    swatchColor = RoseNebula,
                                    selected = uiState.previewAccentPalette == AccentPalette.ROSE_NEBULA,
                                    locked = !isSupporter,
                                    onClick = { onSelectPalette(AccentPalette.ROSE_NEBULA) }
                                )
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            // Now Playing Layout Style
                            Text(
                                text = "Estilo da Tela \"Tocando Agora\"",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                StyleOptionChip(
                                    label = "Clássico Atmosférico",
                                    selected = uiState.previewNowPlayingStyle == NowPlayingStyle.ATMOSPHERIC_CLASSIC,
                                    locked = false,
                                    onClick = { onSelectNowPlayingStyle(NowPlayingStyle.ATMOSPHERIC_CLASSIC) }
                                )
                                StyleOptionChip(
                                    label = "Editorial Minimalista",
                                    selected = uiState.previewNowPlayingStyle == NowPlayingStyle.MINIMAL_EDGE,
                                    locked = !isSupporter,
                                    onClick = { onSelectNowPlayingStyle(NowPlayingStyle.MINIMAL_EDGE) }
                                )
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            // Alternative App Launcher Icons
                            Text(
                                text = "Ícone do Aplicativo",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val currentIcon = if (isSupporter) {
                                    uiState.savedPreferences.appIconVariant
                                } else {
                                    AppIconVariant.DEFAULT_GRAPHITE
                                }
                                StyleOptionChip(
                                    label = "Echoes Grafite",
                                    selected = currentIcon == AppIconVariant.DEFAULT_GRAPHITE,
                                    locked = false,
                                    onClick = { onSelectAppIcon(AppIconVariant.DEFAULT_GRAPHITE) }
                                )
                                StyleOptionChip(
                                    label = "AMOLED Âmbar",
                                    selected = currentIcon == AppIconVariant.AMOLED_AMBER,
                                    locked = !isSupporter,
                                    onClick = { onSelectAppIcon(AppIconVariant.AMOLED_AMBER) }
                                )
                                StyleOptionChip(
                                    label = "Aurora Noturna",
                                    selected = currentIcon == AppIconVariant.AURORA_TEAL,
                                    locked = !isSupporter,
                                    onClick = { onSelectAppIcon(AppIconVariant.AURORA_TEAL) }
                                )
                            }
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
                                text = "Echoes v${BuildConfig.VERSION_NAME} • Canal ${supporter.distributionChannel.uppercase()} • GNU GPLv3",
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
private fun SupporterHeroCard(
    isSupporter: Boolean,
    formattedPrice: String?,
    isProcessing: Boolean,
    distributionChannel: String,
    statusMessage: String?,
    onSupportClick: () -> Unit,
    onRestorePurchases: () -> Unit,
    onDismissMessage: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                            Color.Transparent
                        )
                    )
                )
                .padding(18.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Favorite,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = stringResource(R.string.supporter_card_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = stringResource(R.string.supporter_card_body),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (!statusMessage.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onDismissMessage)
                ) {
                    Text(
                        text = statusMessage,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (distributionChannel == "foss") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Build Open Source (FOSS)",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = if (isSupporter) {
                                "Cosméticos ativos — desative para testar a prévia bloqueada."
                            } else {
                                "Modo padrão ativo — ative para liberar todos os cosméticos."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Switch(
                        checked = isSupporter,
                        onCheckedChange = { onSupportClick() }
                    )
                }
            } else if (isSupporter) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = stringResource(R.string.supporter_unlocked_badge),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            } else {
                Button(
                    onClick = onSupportClick,
                    enabled = !isProcessing,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    if (isProcessing) {
                        CircularProgressIndicator(
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    } else {
                        val ctaLabel = if (formattedPrice != null) {
                            "Apoiar o Echoes • $formattedPrice"
                        } else {
                            "Apoiar o Echoes (Compra única)"
                        }
                        Text(
                            text = ctaLabel,
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                TextButton(
                    onClick = onRestorePurchases,
                    enabled = !isProcessing,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text(
                        text = stringResource(R.string.supporter_restore_cta),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun CosmeticLivePreviewCard(
    pureBlackAmoled: Boolean,
    accentPalette: AccentPalette,
    nowPlayingStyle: NowPlayingStyle,
    dynamicAlbumAccent: Color?,
    isShowingLockedPreview: Boolean,
    onResetPreview: () -> Unit
) {
    val previewAccentTarget = when (accentPalette) {
        AccentPalette.DYNAMIC_ALBUM -> dynamicAlbumAccent ?: EchoViolet
        AccentPalette.ECHO_VIOLET -> EchoViolet
        AccentPalette.AURORA_TEAL -> AuroraTeal
        AccentPalette.AMBER_GLOW -> AmberGlow
        AccentPalette.ROSE_NEBULA -> RoseNebula
    }
    val previewAccent by animateColorAsState(
        targetValue = previewAccentTarget,
        animationSpec = tween(350),
        label = "previewAccent"
    )
    val previewBg by animateColorAsState(
        targetValue = if (pureBlackAmoled) PureAmoledBlack else GraphiteBackground,
        animationSpec = tween(350),
        label = "previewBg"
    )

    val isMinimalEdge = nowPlayingStyle == NowPlayingStyle.MINIMAL_EDGE

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.preview_section_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (isShowingLockedPreview) {
                    Text(
                        text = "Restaurar padrão",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.clickable(onClick = onResetPreview)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Simulated Miniature Now Playing Screen
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = previewBg,
                border = BorderStroke(1.dp, previewAccent.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    previewAccent.copy(alpha = 0.20f),
                                    previewBg
                                )
                            )
                        )
                        .padding(16.dp),
                    horizontalAlignment = if (isMinimalEdge) {
                        Alignment.Start
                    } else {
                        Alignment.CenterHorizontally
                    }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(if (isMinimalEdge) 10.dp else 16.dp),
                            color = GraphiteSurface,
                            border = BorderStroke(0.5.dp, previewAccent.copy(alpha = 0.4f)),
                            modifier = Modifier.size(54.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.MusicNote,
                                    contentDescription = null,
                                    tint = previewAccent,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Midnight Resonance",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color(0xFFF3F4F6)
                            )
                            Text(
                                text = if (pureBlackAmoled) {
                                    "Echoes • AMOLED #000000"
                                } else {
                                    "Echoes • Grafite Atmosférico"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = previewAccent
                            )
                        }

                        Surface(
                            shape = CircleShape,
                            color = previewAccent,
                            modifier = Modifier.size(38.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    tint = Color(0xFF0F1014),
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Simulated Seekbar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Color.White.copy(alpha = 0.14f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.62f)
                                .height(4.dp)
                                .clip(RoundedCornerShape(50))
                                .background(previewAccent)
                        )
                    }

                    if (isShowingLockedPreview) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Prévia cosmética — apoie o Echoes acima para aplicar em todo o app.",
                            style = MaterialTheme.typography.labelMedium,
                            color = previewAccent.copy(alpha = 0.9f)
                        )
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
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (selected) {
            swatchColor.copy(alpha = 0.18f)
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
        },
        border = BorderStroke(
            width = if (selected) 1.5.dp else 0.5.dp,
            color = if (selected) swatchColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
        ),
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(20.dp)
                    .background(swatchColor, CircleShape)
            ) {
                if (selected) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = Color(0xFF0F1014),
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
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
private fun SupporterTag(locked: Boolean) {
    Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
        ) {
            if (locked) {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .padding(end = 4.dp)
                        .size(11.dp)
                )
            }
            Text(
                text = "Apoiador",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
