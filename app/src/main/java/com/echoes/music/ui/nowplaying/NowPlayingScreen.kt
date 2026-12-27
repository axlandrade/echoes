package com.echoes.music.ui.nowplaying

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.echoes.music.R
import com.echoes.music.domain.model.NowPlayingStyle
import com.echoes.music.domain.model.Track
import com.echoes.music.player.PlaybackUiState
import com.echoes.music.player.RepeatOption
import com.echoes.music.player.TimeFormatter
import com.echoes.music.ui.components.AlbumArtwork

@Composable
fun NowPlayingScreen(
    playbackState: PlaybackUiState,
    track: Track,
    layoutStyle: NowPlayingStyle,
    onCollapse: () -> Unit,
    onOpenQueue: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSkipPrevious: () -> Unit,
    onSkipNext: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onCollapse)

    var isDraggingSlider by remember(track.id) { mutableStateOf(false) }
    var dragFraction by remember(track.id) { mutableFloatStateOf(0f) }

    val activeFraction = if (isDraggingSlider) {
        dragFraction
    } else {
        playbackState.progressFraction
    }
    val displayedPositionMs = if (isDraggingSlider && playbackState.durationMs > 0L) {
        (dragFraction * playbackState.durationMs).toLong()
    } else {
        playbackState.positionMs
    }

    Surface(
        color = MaterialTheme.colorScheme.background,
        modifier = modifier.fillMaxSize()
    ) {
        AnimatedContent(
            targetState = layoutStyle,
            transitionSpec = {
                fadeIn(tween(260)) togetherWith fadeOut(tween(200))
            },
            label = "nowPlayingLayoutStyle"
        ) { targetStyle ->
            when (targetStyle) {
                NowPlayingStyle.ATMOSPHERIC_CLASSIC -> AtmosphericClassicNowPlaying(
                    playbackState = playbackState,
                    track = track,
                    activeFraction = activeFraction,
                    displayedPositionMs = displayedPositionMs,
                    onSliderChange = { fraction ->
                        isDraggingSlider = true
                        dragFraction = fraction.coerceIn(0f, 1f)
                    },
                    onSliderFinished = {
                        if (playbackState.durationMs > 0L) {
                            onSeekTo((dragFraction * playbackState.durationMs).toLong())
                        }
                        isDraggingSlider = false
                    },
                    onCollapse = onCollapse,
                    onOpenQueue = onOpenQueue,
                    onTogglePlayPause = onTogglePlayPause,
                    onSkipPrevious = onSkipPrevious,
                    onSkipNext = onSkipNext,
                    onToggleShuffle = onToggleShuffle,
                    onCycleRepeat = onCycleRepeat
                )

                NowPlayingStyle.MINIMAL_EDGE -> MinimalEditorialNowPlaying(
                    playbackState = playbackState,
                    track = track,
                    activeFraction = activeFraction,
                    displayedPositionMs = displayedPositionMs,
                    onSliderChange = { fraction ->
                        isDraggingSlider = true
                        dragFraction = fraction.coerceIn(0f, 1f)
                    },
                    onSliderFinished = {
                        if (playbackState.durationMs > 0L) {
                            onSeekTo((dragFraction * playbackState.durationMs).toLong())
                        }
                        isDraggingSlider = false
                    },
                    onCollapse = onCollapse,
                    onOpenQueue = onOpenQueue,
                    onTogglePlayPause = onTogglePlayPause,
                    onSkipPrevious = onSkipPrevious,
                    onSkipNext = onSkipNext,
                    onToggleShuffle = onToggleShuffle,
                    onCycleRepeat = onCycleRepeat
                )
            }
        }
    }
}

/**
 * Style 1 — Atmospheric Classic:
 * Centered spotlight album cover with soft shadow and breathing spring scale,
 * subtle radial/vertical glow derived from the cover art, and balanced symmetrical controls.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AtmosphericClassicNowPlaying(
    playbackState: PlaybackUiState,
    track: Track,
    activeFraction: Float,
    displayedPositionMs: Long,
    onSliderChange: (Float) -> Unit,
    onSliderFinished: () -> Unit,
    onCollapse: () -> Unit,
    onOpenQueue: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSkipPrevious: () -> Unit,
    onSkipNext: () -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit
) {
    val artworkScale by animateFloatAsState(
        targetValue = if (playbackState.isPlaying) 1f else 0.93f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "artworkBreathingScale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.25f),
                        MaterialTheme.colorScheme.background.copy(alpha = 0.95f),
                        MaterialTheme.colorScheme.background
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Centered Header Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onCollapse) {
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = stringResource(R.string.cd_collapse_player),
                        tint = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.size(30.dp)
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = stringResource(R.string.now_playing_header).uppercase(),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (playbackState.queue.isNotEmpty() && playbackState.currentQueueIndex >= 0) {
                        Text(
                            text = stringResource(
                                R.string.queue_position_of_total,
                                playbackState.currentQueueIndex + 1,
                                playbackState.queue.size
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.85f)
                        )
                    }
                }

                IconButton(onClick = onOpenQueue) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.QueueMusic,
                        contentDescription = stringResource(R.string.cd_open_queue),
                        tint = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.weight(0.6f))

            // Centered Spotlight Album Cover Art
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
            ) {
                AlbumArtwork(
                    albumArtUri = track.albumArtUri,
                    contentDescription = track.album,
                    shape = RoundedCornerShape(28.dp),
                    shadowElevation = 24.dp,
                    fallbackIconSize = 68.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .graphicsLayer {
                            scaleX = artworkScale
                            scaleY = artworkScale
                        }
                )
            }

            Spacer(modifier = Modifier.weight(0.7f))

            // Centered Metadata
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = track.title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .basicMarquee()
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = track.artist,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(3.dp))

                Text(
                    text = track.album,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            NowPlayingSeekBar(
                activeFraction = activeFraction,
                displayedPositionMs = displayedPositionMs,
                durationMs = playbackState.durationMs,
                onSliderChange = onSliderChange,
                onSliderFinished = onSliderFinished
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Balanced Circular Transport Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                ModeToggleIconButton(
                    isActive = playbackState.shuffleEnabled,
                    onClick = onToggleShuffle
                ) { tint ->
                    Icon(
                        imageVector = Icons.Rounded.Shuffle,
                        contentDescription = stringResource(R.string.cd_shuffle),
                        tint = tint,
                        modifier = Modifier.size(24.dp)
                    )
                }

                IconButton(
                    onClick = onSkipPrevious,
                    modifier = Modifier.size(52.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipPrevious,
                        contentDescription = stringResource(R.string.cd_previous),
                        tint = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.size(36.dp)
                    )
                }

                FilledIconButton(
                    onClick = onTogglePlayPause,
                    shape = CircleShape,
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier.size(72.dp)
                ) {
                    Icon(
                        imageVector = if (playbackState.isPlaying) {
                            Icons.Rounded.Pause
                        } else {
                            Icons.Rounded.PlayArrow
                        },
                        contentDescription = stringResource(R.string.cd_play_pause),
                        modifier = Modifier.size(38.dp)
                    )
                }

                IconButton(
                    onClick = onSkipNext,
                    modifier = Modifier.size(52.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipNext,
                        contentDescription = stringResource(R.string.cd_next),
                        tint = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.size(36.dp)
                    )
                }

                val repeatActive = playbackState.repeatOption != RepeatOption.OFF
                ModeToggleIconButton(
                    isActive = repeatActive,
                    onClick = onCycleRepeat
                ) { tint ->
                    Icon(
                        imageVector = if (playbackState.repeatOption == RepeatOption.ONE) {
                            Icons.Rounded.RepeatOne
                        } else {
                            Icons.Rounded.Repeat
                        },
                        contentDescription = stringResource(R.string.cd_repeat),
                        tint = tint,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.weight(0.5f))
        }
    }
}

/**
 * Style 2 — Minimal Editorial:
 * Sober, clean architectural dark canvas with zero gradient wash, sharp gallery-framed
 * left-aligned artwork, bold oversized editorial typography aligned to the left,
 * subtle divider rule, and a sleek geometric pill transport deck.
 */
@Composable
private fun MinimalEditorialNowPlaying(
    playbackState: PlaybackUiState,
    track: Track,
    activeFraction: Float,
    displayedPositionMs: Long,
    onSliderChange: (Float) -> Unit,
    onSliderFinished: () -> Unit,
    onCollapse: () -> Unit,
    onOpenQueue: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSkipPrevious: () -> Unit,
    onSkipNext: () -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 26.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.Start
    ) {
        // Minimal Editorial Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = onCollapse,
                modifier = Modifier.size(38.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = stringResource(R.string.cd_collapse_player),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(28.dp)
                )
            }

            val queueBadge = if (playbackState.queue.isNotEmpty() && playbackState.currentQueueIndex >= 0) {
                stringResource(
                    R.string.queue_position_of_total,
                    playbackState.currentQueueIndex + 1,
                    playbackState.queue.size
                )
            } else {
                stringResource(R.string.now_playing_header)
            }
            Text(
                text = queueBadge.uppercase(),
                style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.4.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            IconButton(
                onClick = onOpenQueue,
                modifier = Modifier.size(38.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.QueueMusic,
                    contentDescription = stringResource(R.string.cd_open_queue),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        Spacer(modifier = Modifier.weight(0.45f))

        // Compact Architectural Left-Aligned Cover Frame (sharp 8dp corners, no shadow glow)
        AlbumArtwork(
            albumArtUri = track.albumArtUri,
            contentDescription = track.album,
            shape = RoundedCornerShape(8.dp),
            shadowElevation = 0.dp,
            fallbackIconSize = 54.dp,
            modifier = Modifier
                .fillMaxWidth(0.68f)
                .aspectRatio(1f)
        )

        Spacer(modifier = Modifier.weight(0.55f))

        // Editorial Accent Bar
        Box(
            modifier = Modifier
                .width(34.dp)
                .height(3.dp)
                .clip(RoundedCornerShape(50))
                .background(MaterialTheme.colorScheme.primary)
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Oversized Editorial Left-Aligned Typography
        Text(
            text = track.album.uppercase(),
            style = MaterialTheme.typography.labelMedium.copy(
                letterSpacing = 1.2.sp,
                fontWeight = FontWeight.SemiBold
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = track.title,
            style = MaterialTheme.typography.headlineMedium.copy(
                fontSize = 31.sp,
                lineHeight = 37.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.8).sp
            ),
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Start,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = track.artist,
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Medium
            ),
            color = MaterialTheme.colorScheme.primary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(22.dp))

        HorizontalDivider(
            thickness = 0.5.dp,
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
        )

        Spacer(modifier = Modifier.height(14.dp))

        NowPlayingSeekBar(
            activeFraction = activeFraction,
            displayedPositionMs = displayedPositionMs,
            durationMs = playbackState.durationMs,
            onSliderChange = onSliderChange,
            onSliderFinished = onSliderFinished
        )

        Spacer(modifier = Modifier.height(18.dp))

        // Architectural Geometric Transport Row (Left-Anchored Pill Play Button + Secondary Actions)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Left group: Pill Play/Pause + Prev/Next
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilledIconButton(
                    onClick = onTogglePlayPause,
                    shape = RoundedCornerShape(16.dp),
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier
                        .width(84.dp)
                        .height(54.dp)
                ) {
                    Icon(
                        imageVector = if (playbackState.isPlaying) {
                            Icons.Rounded.Pause
                        } else {
                            Icons.Rounded.PlayArrow
                        },
                        contentDescription = stringResource(R.string.cd_play_pause),
                        modifier = Modifier.size(30.dp)
                    )
                }

                IconButton(
                    onClick = onSkipPrevious,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipPrevious,
                        contentDescription = stringResource(R.string.cd_previous),
                        tint = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.size(30.dp)
                    )
                }

                IconButton(
                    onClick = onSkipNext,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipNext,
                        contentDescription = stringResource(R.string.cd_next),
                        tint = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.size(30.dp)
                    )
                }
            }

            // Right group: Shuffle & Repeat
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                ModeToggleIconButton(
                    isActive = playbackState.shuffleEnabled,
                    onClick = onToggleShuffle
                ) { tint ->
                    Icon(
                        imageVector = Icons.Rounded.Shuffle,
                        contentDescription = stringResource(R.string.cd_shuffle),
                        tint = tint,
                        modifier = Modifier.size(22.dp)
                    )
                }

                val repeatActive = playbackState.repeatOption != RepeatOption.OFF
                ModeToggleIconButton(
                    isActive = repeatActive,
                    onClick = onCycleRepeat
                ) { tint ->
                    Icon(
                        imageVector = if (playbackState.repeatOption == RepeatOption.ONE) {
                            Icons.Rounded.RepeatOne
                        } else {
                            Icons.Rounded.Repeat
                        },
                        contentDescription = stringResource(R.string.cd_repeat),
                        tint = tint,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.weight(0.35f))
    }
}

@Composable
private fun NowPlayingSeekBar(
    activeFraction: Float,
    displayedPositionMs: Long,
    durationMs: Long,
    onSliderChange: (Float) -> Unit,
    onSliderFinished: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Slider(
            value = activeFraction,
            onValueChange = onSliderChange,
            onValueChangeFinished = onSliderFinished,
            colors = SliderDefaults.colors(
                thumbColor = MaterialTheme.colorScheme.primary,
                activeTrackColor = MaterialTheme.colorScheme.primary,
                inactiveTrackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = TimeFormatter.formatDurationMs(displayedPositionMs),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = TimeFormatter.formatDurationMs(durationMs),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ModeToggleIconButton(
    isActive: Boolean,
    onClick: () -> Unit,
    icon: @Composable (tint: Color) -> Unit
) {
    val tint = if (isActive) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        IconButton(onClick = onClick) {
            icon(tint)
        }
        Box(
            modifier = Modifier
                .size(4.dp)
                .background(
                    color = if (isActive) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        Color.Transparent
                    },
                    shape = CircleShape
                )
        )
    }
}
