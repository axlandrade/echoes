package com.echoes.music.ui.theme

import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.echoes.music.domain.model.AccentPalette

@Composable
fun EchoesTheme(
    pureBlackAmoled: Boolean = false,
    accentPalette: AccentPalette = AccentPalette.DYNAMIC_ALBUM,
    dynamicAlbumAccent: Color? = null,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current

    val targetAccent = when (accentPalette) {
        AccentPalette.DYNAMIC_ALBUM -> {
            dynamicAlbumAccent ?: if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                dynamicDarkColorScheme(context).primary
            } else {
                EchoViolet
            }
        }
        AccentPalette.ECHO_VIOLET -> EchoViolet
        AccentPalette.AURORA_TEAL -> AuroraTeal
        AccentPalette.AMBER_GLOW -> AmberGlow
        AccentPalette.ROSE_NEBULA -> RoseNebula
    }

    val animatedPrimary by animateColorAsState(
        targetValue = targetAccent,
        animationSpec = tween(durationMillis = 500),
        label = "echoesAccentTransition"
    )

    val background = if (pureBlackAmoled) PureAmoledBlack else GraphiteBackground
    val surface = if (pureBlackAmoled) AmoledSurface else GraphiteSurface
    val surfaceVariant = if (pureBlackAmoled) AmoledSurfaceElevated else GraphiteSurfaceElevated

    val colorScheme = darkColorScheme(
        primary = animatedPrimary,
        onPrimary = Color(0xFF0F1014),
        primaryContainer = animatedPrimary.copy(alpha = 0.18f),
        onPrimaryContainer = TextPrimary,
        secondary = animatedPrimary.copy(alpha = 0.85f),
        background = background,
        onBackground = TextPrimary,
        surface = surface,
        onSurface = TextPrimary,
        surfaceVariant = surfaceVariant,
        onSurfaceVariant = TextSecondary,
        outline = OutlineSubtle
    )

    MaterialTheme(
        colorScheme = colorScheme,
        typography = EchoesTypography,
        content = content
    )
}
