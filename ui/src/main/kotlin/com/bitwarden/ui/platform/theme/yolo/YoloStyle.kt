package com.bitwarden.ui.platform.theme.yolo

import android.content.Context
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.compositionLocalOf
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * How tall list rows are.
 */
enum class YoloDensity(val extraHeightDp: Int) {
    COMPACT(extraHeightDp = 0),
    COMFORTABLE(extraHeightDp = 8),
    LARGE(extraHeightDp = 16),
}

/**
 * Everything the user can change about the look and behavior of the app.
 *
 * @property seed The color that the whole palette is derived from.
 * @property isAmoled Whether the dark theme uses a pure black background.
 * @property cornerScale Multiplier applied to every corner radius.
 * @property density How tall list rows are.
 * @property isSeparateCards Whether every vault item sits on its own card.
 * @property isLetterAvatars Whether logins without an icon get a colored letter.
 * @property isQuickCopy Whether a long press on a login copies its password.
 * @property isFaceDownLock Whether laying the phone on its screen locks the vault.
 */
@Immutable
data class YoloStyle(
    val seed: Int = DEFAULT_SEED,
    val isAmoled: Boolean = false,
    val cornerScale: Float = 1f,
    val density: YoloDensity = YoloDensity.COMFORTABLE,
    val isSeparateCards: Boolean = true,
    val isLetterAvatars: Boolean = true,
    val isQuickCopy: Boolean = true,
    val isFaceDownLock: Boolean = false,
) {
    @Suppress("UndocumentedPublicClass")
    companion object {
        /**
         * The default seed color.
         */
        const val DEFAULT_SEED: Int = 0xFF6750A4.toInt()

        /**
         * The smallest supported [cornerScale].
         */
        const val MIN_CORNER_SCALE: Float = 0.3f

        /**
         * The largest supported [cornerScale].
         */
        const val MAX_CORNER_SCALE: Float = 1.6f

        /**
         * Ready-made seed colors, the same set as in Yologram.
         */
        val PRESET_SEEDS: List<Int> = listOf(
            0xFF6750A4, 0xFF3B5BDB, 0xFF0B7285, 0xFF2B8A3E, 0xFF66A80F, 0xFFF08C00,
            0xFFE8590C, 0xFFD6336C, 0xFFC2255C, 0xFF9C36B5, 0xFF495057, 0xFF1C7ED6,
        ).map { it.toInt() }
    }
}

/**
 * Holds the current [YoloStyle]. It contains no private data, so plain preferences are enough.
 */
object YoloStyleStore {
    private const val PREFS_NAME = "yolo_style"
    private const val KEY_SEED = "seed"
    private const val KEY_AMOLED = "amoled"
    private const val KEY_CORNER = "corner"
    private const val KEY_DENSITY = "density"
    private const val KEY_SEPARATE_CARDS = "separateCards"
    private const val KEY_LETTER_AVATARS = "letterAvatars"
    private const val KEY_QUICK_COPY = "quickCopy"
    private const val KEY_FACE_DOWN_LOCK = "faceDownLock"

    @Volatile
    private var mutableStyleFlow: MutableStateFlow<YoloStyle>? = null

    /**
     * Emits the current style and every change to it.
     */
    fun styleFlow(context: Context): StateFlow<YoloStyle> = flow(context).asStateFlow()

    /**
     * Applies and saves a change.
     */
    @Synchronized
    fun update(context: Context, block: (YoloStyle) -> YoloStyle) {
        val flow = flow(context)
        val style = block(flow.value).sanitize()
        flow.value = style
        prefs(context).edit {
            putInt(KEY_SEED, style.seed)
            putBoolean(KEY_AMOLED, style.isAmoled)
            putFloat(KEY_CORNER, style.cornerScale)
            putInt(KEY_DENSITY, style.density.ordinal)
            putBoolean(KEY_SEPARATE_CARDS, style.isSeparateCards)
            putBoolean(KEY_LETTER_AVATARS, style.isLetterAvatars)
            putBoolean(KEY_QUICK_COPY, style.isQuickCopy)
            putBoolean(KEY_FACE_DOWN_LOCK, style.isFaceDownLock)
        }
    }

    private fun flow(context: Context): MutableStateFlow<YoloStyle> =
        mutableStyleFlow ?: synchronized(this) {
            mutableStyleFlow ?: MutableStateFlow(load(context)).also { mutableStyleFlow = it }
        }

    private fun load(context: Context): YoloStyle {
        val prefs = prefs(context)
        val default = YoloStyle()
        return YoloStyle(
            seed = prefs.getInt(KEY_SEED, default.seed),
            isAmoled = prefs.getBoolean(KEY_AMOLED, default.isAmoled),
            cornerScale = prefs.getFloat(KEY_CORNER, default.cornerScale),
            density = YoloDensity
                .entries
                .getOrElse(prefs.getInt(KEY_DENSITY, default.density.ordinal)) { default.density },
            isSeparateCards = prefs.getBoolean(KEY_SEPARATE_CARDS, default.isSeparateCards),
            isLetterAvatars = prefs.getBoolean(KEY_LETTER_AVATARS, default.isLetterAvatars),
            isQuickCopy = prefs.getBoolean(KEY_QUICK_COPY, default.isQuickCopy),
            isFaceDownLock = prefs.getBoolean(KEY_FACE_DOWN_LOCK, default.isFaceDownLock),
        ).sanitize()
    }

    private fun YoloStyle.sanitize(): YoloStyle = copy(
        cornerScale = cornerScale.coerceIn(
            minimumValue = YoloStyle.MIN_CORNER_SCALE,
            maximumValue = YoloStyle.MAX_CORNER_SCALE,
        ),
    )

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
}

/**
 * Provides access to the [YoloStyle] throughout the app.
 */
val LocalYoloStyle: ProvidableCompositionLocal<YoloStyle> = compositionLocalOf { YoloStyle() }
