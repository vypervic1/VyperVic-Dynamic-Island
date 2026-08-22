package com.example.util

import android.graphics.Bitmap
import androidx.compose.ui.graphics.Color
import androidx.palette.graphics.Palette
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap

/** Caching utility for palette extraction and memory-safe bitmap manipulations. */
object BitmapUtils {

    private val colorCache = ConcurrentHashMap<String, Color>()

    /** Extracts a dominant vibrant accent color from the bitmap on IO thread and caches it. */
    suspend fun extractAccentColor(trackId: String, bitmap: Bitmap?): Color {
        if (bitmap == null) return Color(0xFF00E5FF)
        colorCache[trackId]?.let { return it }

        return withContext(Dispatchers.IO) {
            try {
                val palette = Palette.from(bitmap).maximumColorCount(16).generate()
                val swatch = palette.dominantSwatch
                    ?: palette.vibrantSwatch
                    ?: palette.lightVibrantSwatch
                    ?: palette.mutedSwatch

                val resolvedColor = if (swatch != null) {
                    Color(swatch.rgb)
                } else {
                    Color(0xFF00E5FF)
                }
                colorCache[trackId] = resolvedColor
                resolvedColor
            } catch (_: Exception) {
                Color(0xFF00E5FF)
            }
        }
    }

    /** Clears the track color cache if needed. */
    fun clearCache() {
        colorCache.clear()
    }
}
