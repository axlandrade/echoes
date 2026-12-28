package com.echoes.music.ui.theme

import android.content.Context
import android.graphics.drawable.BitmapDrawable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.core.graphics.ColorUtils
import androidx.palette.graphics.Palette
import coil.ImageLoader
import coil.request.ImageRequest
import coil.request.SuccessResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class DynamicAlbumAccents(
    val dark: Color,
    val light: Color
) {
    fun forTheme(isDarkTheme: Boolean): Color = if (isDarkTheme) dark else light
}

/**
 * Extracts readable, atmospheric accent colors from the current album cover art
 * using Coil and AndroidX Palette, normalizing lightness separately for Dark and Light modes.
 */
object AlbumAccentExtractor {

    suspend fun extractAccentColors(
        context: Context,
        albumArtUri: String?,
        imageLoader: ImageLoader = ImageLoader(context)
    ): DynamicAlbumAccents? {
        if (albumArtUri.isNullOrBlank()) return null

        return withContext(Dispatchers.IO) {
            runCatching {
                val request = ImageRequest.Builder(context)
                    .data(albumArtUri)
                    .size(128)
                    .allowHardware(false)
                    .build()

                val result = imageLoader.execute(request)
                val bitmap = ((result as? SuccessResult)?.drawable as? BitmapDrawable)?.bitmap
                    ?: return@runCatching null

                withContext(Dispatchers.Default) {
                    val palette = Palette.from(bitmap)
                        .maximumColorCount(16)
                        .generate()

                    val darkSourceRgb = palette.lightVibrantSwatch?.rgb
                        ?: palette.vibrantSwatch?.rgb
                        ?: palette.lightMutedSwatch?.rgb
                        ?: palette.dominantSwatch?.rgb
                        ?: return@withContext null

                    val lightSourceRgb = palette.darkVibrantSwatch?.rgb
                        ?: palette.vibrantSwatch?.rgb
                        ?: palette.darkMutedSwatch?.rgb
                        ?: darkSourceRgb

                    DynamicAlbumAccents(
                        dark = normalizeForDarkTheme(darkSourceRgb),
                        light = normalizeForLightTheme(lightSourceRgb)
                    )
                }
            }.getOrNull()
        }
    }

    internal fun normalizeForDarkTheme(rgb: Int): Color {
        val hsl = FloatArray(3)
        ColorUtils.colorToHSL(rgb, hsl)
        // Subtle vibrancy without neon harshness, and high legibility on deep graphite
        hsl[1] = hsl[1].coerceIn(0.35f, 0.85f)
        hsl[2] = hsl[2].coerceIn(0.64f, 0.80f)
        return Color(ColorUtils.HSLToColor(hsl))
    }

    internal fun normalizeForLightTheme(rgb: Int): Color {
        val hsl = FloatArray(3)
        ColorUtils.colorToHSL(rgb, hsl)
        // Deep, saturated ink accent for high contrast (>= 4.5:1) against soft alabaster surfaces
        hsl[1] = hsl[1].coerceIn(0.45f, 0.85f)
        hsl[2] = hsl[2].coerceIn(0.32f, 0.43f)
        return Color(ColorUtils.HSLToColor(hsl))
    }
}

@Composable
fun rememberDynamicAlbumAccent(
    albumArtUri: String?,
    isDarkTheme: Boolean = true
): Color? {
    val context = LocalContext.current
    val imageLoader = remember(context) { ImageLoader(context) }
    var accents by remember { mutableStateOf<DynamicAlbumAccents?>(null) }

    LaunchedEffect(albumArtUri) {
        accents = if (albumArtUri.isNullOrBlank()) {
            null
        } else {
            AlbumAccentExtractor.extractAccentColors(
                context = context,
                albumArtUri = albumArtUri,
                imageLoader = imageLoader
            )
        }
    }

    return accents?.forTheme(isDarkTheme)
}
