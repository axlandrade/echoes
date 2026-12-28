package com.echoes.music.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.echoes.music.domain.model.AccentPalette
import com.echoes.music.domain.model.ThemeMode

@Composable
fun resolveIsDarkTheme(themeMode: ThemeMode): Boolean = when (themeMode) {
    ThemeMode.DARK -> true
    ThemeMode.LIGHT -> false
    ThemeMode.SYSTEM -> isSystemInDarkTheme()
}

@Composable
fun EchoesTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    pureBlackAmoled: Boolean = false,
    accentPalette: AccentPalette = AccentPalette.DYNAMIC_ALBUM,
    dynamicAlbumAccent: Color? = null,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val view = LocalView.current
    val isDark = resolveIsDarkTheme(themeMode)

    val targetAccent = when (accentPalette) {
        AccentPalette.DYNAMIC_ALBUM -> {
            dynamicAlbumAccent ?: if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (isDark) {
                    dynamicDarkColorScheme(context).primary
                } else {
                    dynamicLightColorScheme(context).primary
                }
            } else {
                if (isDark) EchoViolet else EchoVioletLight
            }
        }
        AccentPalette.ECHO_VIOLET -> if (isDark) EchoViolet else EchoVioletLight
        AccentPalette.AURORA_TEAL -> if (isDark) AuroraTeal else AuroraTealLight
        AccentPalette.AMBER_GLOW -> if (isDark) AmberGlow else AmberGlowLight
        AccentPalette.ROSE_NEBULA -> if (isDark) RoseNebula else RoseNebulaLight
    }

    val animatedPrimary by animateColorAsState(
        targetValue = targetAccent,
        animationSpec = tween(durationMillis = 500),
        label = "echoesAccentTransition"
    )

    val colorScheme = if (isDark) {
        val useAmoled = pureBlackAmoled
        val background = if (useAmoled) PureAmoledBlack else GraphiteBackground
        val surface = if (useAmoled) AmoledSurface else GraphiteSurface
        val surfaceVariant = if (useAmoled) AmoledSurfaceElevated else GraphiteSurfaceElevated

        darkColorScheme(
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
    } else {
        lightColorScheme(
            primary = animatedPrimary,
            onPrimary = Color.White,
            primaryContainer = animatedPrimary.copy(alpha = 0.14f),
            onPrimaryContainer = LightTextPrimary,
            secondary = animatedPrimary.copy(alpha = 0.88f),
            onSecondary = Color.White,
            background = AlabasterBackground,
            onBackground = LightTextPrimary,
            surface = AlabasterSurface,
            onSurface = LightTextPrimary,
            surfaceVariant = AlabasterSurfaceElevated,
            onSurfaceVariant = LightTextSecondary,
            outline = LightOutlineSubtle
        )
    }

    if (!view.isInEditMode) {
        SideEffect {
            val window = (context as? Activity)?.window ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = !isDark
            insetsController.isAppearanceLightNavigationBars = !isDark
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = EchoesTypography,
        content = content
    )
}
