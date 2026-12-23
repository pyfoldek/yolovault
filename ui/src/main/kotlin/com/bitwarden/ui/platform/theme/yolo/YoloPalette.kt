@file:Suppress("MagicNumber")

package com.bitwarden.ui.platform.theme.yolo

import androidx.annotation.ColorInt
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cbrt
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Builds a Material 3 [ColorScheme] from one [seed] color, in the same way Yologram does: every
 * role is a tone of the seed hue in the OKLCH color space.
 */
@Suppress("LongMethod")
fun yoloColorScheme(
    @ColorInt seed: Int,
    isDark: Boolean,
    isAmoled: Boolean,
): ColorScheme {
    val (seedChroma, hue) = seed.toChromaAndHue()
    val primary = Tones(chroma = seedChroma.coerceIn(0.12, 0.20), hue = hue)
    val secondary = Tones(chroma = 0.05, hue = hue)
    val tertiary = Tones(chroma = 0.09, hue = hue + 60.0)
    val neutral = Tones(chroma = 0.022, hue = hue)
    val variant = Tones(chroma = 0.035, hue = hue)
    val error = Tones(chroma = 0.17, hue = 29.0)
    if (!isDark) {
        return lightColorScheme(
            primary = primary[40],
            onPrimary = primary[100],
            primaryContainer = primary[90],
            onPrimaryContainer = primary[10],
            inversePrimary = primary[80],
            secondary = secondary[40],
            onSecondary = secondary[100],
            secondaryContainer = secondary[90],
            onSecondaryContainer = secondary[10],
            tertiary = tertiary[40],
            onTertiary = tertiary[100],
            tertiaryContainer = tertiary[90],
            onTertiaryContainer = tertiary[10],
            background = neutral[94],
            onBackground = neutral[10],
            surface = neutral[94],
            onSurface = neutral[10],
            surfaceVariant = variant[90],
            onSurfaceVariant = variant[30],
            inverseSurface = neutral[20],
            inverseOnSurface = neutral[95],
            outline = variant[50],
            outlineVariant = variant[80],
            error = error[40],
            onError = error[100],
            errorContainer = error[90],
            onErrorContainer = error[10],
            surfaceContainerLowest = neutral[100],
            surfaceContainerLow = neutral[98],
            surfaceContainer = neutral[99],
            surfaceContainerHigh = neutral[92],
            surfaceContainerHighest = neutral[89],
        )
    }
    val background = if (isAmoled) Color.Black else neutral[6]
    return darkColorScheme(
        primary = primary[80],
        onPrimary = primary[20],
        primaryContainer = primary[30],
        onPrimaryContainer = primary[90],
        inversePrimary = primary[40],
        secondary = secondary[80],
        onSecondary = secondary[20],
        secondaryContainer = secondary[30],
        onSecondaryContainer = secondary[90],
        tertiary = tertiary[80],
        onTertiary = tertiary[20],
        tertiaryContainer = tertiary[30],
        onTertiaryContainer = tertiary[90],
        background = background,
        onBackground = neutral[90],
        surface = background,
        onSurface = neutral[90],
        surfaceVariant = variant[30],
        onSurfaceVariant = variant[80],
        inverseSurface = neutral[90],
        inverseOnSurface = neutral[20],
        outline = variant[60],
        outlineVariant = variant[30],
        error = error[80],
        onError = error[20],
        errorContainer = error[30],
        onErrorContainer = error[90],
        surfaceContainerLowest = background,
        surfaceContainerLow = neutral[if (isAmoled) 4 else 10],
        surfaceContainer = neutral[if (isAmoled) 8 else 12],
        surfaceContainerHigh = neutral[if (isAmoled) 12 else 17],
        surfaceContainerHighest = neutral[if (isAmoled) 17 else 22],
    )
}

/**
 * A stable background and letter color for the avatar of an item called [name].
 */
fun avatarColors(name: String, isDark: Boolean): Pair<Color, Color> {
    // Twelve evenly spaced hues keep neighbouring avatars easy to tell apart.
    val hue = Math.floorMod(name.trim().lowercase().hashCode(), 12) * 30.0
    val tones = Tones(chroma = 0.13, hue = hue)
    return if (isDark) tones[35] to tones[92] else tones[85] to tones[25]
}

/**
 * A fully saturated color with the given [hue] in degrees, to be used as a seed.
 */
@ColorInt
fun seedFromHue(hue: Float): Int = toArgb(tone = 45.0, chroma = 0.18, hue = hue.toDouble())

/**
 * The hue of this color in degrees.
 */
fun Int.seedHue(): Float = toChromaAndHue().second.toFloat()

private class Tones(private val chroma: Double, private val hue: Double) {
    operator fun get(tone: Int): Color = Color(toArgb(tone.toDouble(), chroma, hue))
}

private fun Int.toChromaAndHue(): Pair<Double, Double> {
    val r = ((this shr 16) and 0xFF).toLinear()
    val g = ((this shr 8) and 0xFF).toLinear()
    val b = (this and 0xFF).toLinear()
    val l = cbrt(0.4122214708 * r + 0.5363325363 * g + 0.0514459929 * b)
    val m = cbrt(0.2119034982 * r + 0.6806995451 * g + 0.1073969566 * b)
    val s = cbrt(0.0883024619 * r + 0.2817188376 * g + 0.6299787005 * b)
    val labA = 1.9779984951 * l - 2.4285922050 * m + 0.4505937099 * s
    val labB = 0.0259040371 * l + 0.7827717662 * m - 0.8086757660 * s
    val hue = (atan2(labB, labA) * 180.0 / PI + 360.0) % 360.0
    return hypot(labA, labB) to hue
}

private fun toArgb(tone: Double, chroma: Double, hue: Double): Int {
    val lightness = tone.toOklabLightness()
    val angle = hue * PI / 180.0
    var currentChroma = chroma
    var rgb = oklabToLinear(lightness, currentChroma * cos(angle), currentChroma * sin(angle))
    // Reduce the chroma until the color exists in sRGB, the hue and tone stay the same.
    repeat(32) {
        if (rgb.all { it in -0.0015..1.0015 }) return@repeat
        currentChroma *= 0.92
        rgb = oklabToLinear(lightness, currentChroma * cos(angle), currentChroma * sin(angle))
    }
    val (r, g, b) = rgb.map { it.toSrgb() }
    return (0xFF shl 24) or (r shl 16) or (g shl 8) or b
}

private fun Double.toOklabLightness(): Double = when {
    this <= 0.0 -> 0.0
    this >= 100.0 -> 1.0
    this > 8.0 -> cbrt(((this + 16.0) / 116.0).pow(3))
    else -> cbrt(this / 903.3)
}

private fun oklabToLinear(lightness: Double, a: Double, b: Double): List<Double> {
    val l = (lightness + 0.3963377774 * a + 0.2158037573 * b).pow(3)
    val m = (lightness - 0.1055613458 * a - 0.0638541728 * b).pow(3)
    val s = (lightness - 0.0894841775 * a - 1.2914855480 * b).pow(3)
    return listOf(
        4.0767416621 * l - 3.3077115913 * m + 0.2309699292 * s,
        -1.2684380046 * l + 2.6097574011 * m - 0.3413193965 * s,
        -0.0041960863 * l - 0.7034186147 * m + 1.7076147010 * s,
    )
}

private fun Int.toLinear(): Double {
    val value = this / 255.0
    return if (value <= 0.04045) value / 12.92 else ((value + 0.055) / 1.055).pow(2.4)
}

private fun Double.toSrgb(): Int {
    val value = this.coerceIn(0.0, 1.0)
    val encoded = if (value <= 0.0031308) value * 12.92 else 1.055 * value.pow(1.0 / 2.4) - 0.055
    return (encoded * 255.0).roundToInt()
}
