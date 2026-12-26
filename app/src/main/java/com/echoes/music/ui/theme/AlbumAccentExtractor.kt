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

/**
 * Extracts a readable, atmospheric accent color from the current album cover art
 * using Coil and AndroidX Palette, normalizing lightness for high contrast on dark surfaces.
 */
object AlbumAccentExtractor {

    suspend fun extractAccentColor(
        context: Context,
        albumArtUri: String?,
        imageLoader: ImageLoader = ImageLoader(context)
    ): Color? {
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

                    val rawRgb = palette.lightVibrantSwatch?.rgb
                        ?: palette.vibrantSwatch?.rgb
                        ?: palette.lightMutedSwatch?.rgb
                        ?: palette.dominantSwatch?.rgb
                        ?: return@withContext null

                    normalizeForDarkTheme(rawRgb)
                }
            }.getOrNull()
        }
    }

    internal fun normalizeForDarkTheme(rgb: Int): Color {
        val hsl = FloatArray(3)
        ColorUtils.colorToHSL(rgb, hsl)
        // Ensure subtle vibrancy without neon harshness, and high legibility on deep graphite
        hsl[1] = hsl[1].coerceIn(0.35f, 0.85f)
        hsl[2] = hsl[2].coerceIn(0.64f, 0.80f)
        return Color(ColorUtils.HSLToColor(hsl))
    }
}

@Composable
fun rememberDynamicAlbumAccent(albumArtUri: String?): Color? {
    val context = LocalContext.current
    val imageLoader = remember(context) { ImageLoader(context) }
    var accentColor by remember { mutableStateOf<Color?>(null) }

    LaunchedEffect(albumArtUri) {
        accentColor = if (albumArtUri.isNullOrBlank()) {
            null
        } else {
            AlbumAccentExtractor.extractAccentColor(
                context = context,
                albumArtUri = albumArtUri,
                imageLoader = imageLoader
            )
        }
    }

    return accentColor
}
