package com.bitwarden.ui.platform.theme.yolo

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import kotlin.math.abs

private const val MIN_TEXT_CONTRAST: Float = 4.5f

class YoloPaletteTest {

    @Test
    fun `text is readable for every preset and for any hue`() {
        val seeds = YoloStyle.PRESET_SEEDS + (0..350 step 10).map { seedFromHue(it.toFloat()) }
        seeds.forEach { seed ->
            listOf(false to false, true to false, true to true).forEach { (isDark, isAmoled) ->
                val scheme = yoloColorScheme(seed = seed, isDark = isDark, isAmoled = isAmoled)
                scheme.textPairs().forEach { (name, text, background) ->
                    val contrast = contrast(text, background)
                    assertTrue(contrast >= MIN_TEXT_CONTRAST) {
                        "$name: $contrast, seed ${seed.toUInt().toString(16)}, dark $isDark"
                    }
                }
            }
        }
    }

    @Test
    fun `avatar letters are readable`() {
        ('a'..'z').forEach { letter ->
            listOf(true, false).forEach { isDark ->
                val (container, content) = avatarColors(name = "$letter", isDark = isDark)
                assertTrue(contrast(content, container) >= MIN_TEXT_CONTRAST)
            }
        }
    }

    @Test
    fun `amoled background is pure black`() {
        val scheme = yoloColorScheme(YoloStyle.DEFAULT_SEED, isDark = true, isAmoled = true)
        assertEquals(Color.Black, scheme.background)
    }

    @Test
    fun `hue survives the round trip through a seed`() {
        (0..359 step 15).forEach { hue ->
            val difference = abs(seedFromHue(hue.toFloat()).seedHue() - hue)
            assertTrue(minOf(difference, 360 - difference) < 3f) { "hue $hue, off by $difference" }
        }
    }

    private fun ColorScheme.textPairs() = listOf(
        Triple("onPrimary", onPrimary, primary),
        Triple("onPrimaryContainer", onPrimaryContainer, primaryContainer),
        Triple("onSurface", onSurface, surfaceContainer),
        Triple("onSurfaceVariant", onSurfaceVariant, surfaceContainerHighest),
        Triple("onBackground", onBackground, background),
        Triple("primary on card", primary, surfaceContainer),
        Triple("onError", onError, error),
    )

    private fun contrast(first: Color, second: Color): Float {
        val a = first.luminance() + 0.05f
        val b = second.luminance() + 0.05f
        return maxOf(a, b) / minOf(a, b)
    }
}
