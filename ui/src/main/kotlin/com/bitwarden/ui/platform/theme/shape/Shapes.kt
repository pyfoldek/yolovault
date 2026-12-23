package com.bitwarden.ui.platform.theme.shape

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.dp

/**
 * The default [BitwardenShapes] for the app.
 */
val bitwardenShapes: BitwardenShapes = bitwardenShapes(cornerScale = 1f)

/**
 * Creates the [BitwardenShapes] with every corner multiplied by [cornerScale].
 */
fun bitwardenShapes(cornerScale: Float): BitwardenShapes {
    val small = 14.dp * cornerScale
    val medium = 20.dp * cornerScale
    val large = 26.dp * cornerScale
    val extraLarge = 32.dp * cornerScale
    return BitwardenShapes(
        actionCard = RoundedCornerShape(size = large),
        badge = RoundedCornerShape(size = small),
        bottomSheet = RoundedCornerShape(topStart = extraLarge, topEnd = extraLarge),
        button = CircleShape,
        coachmark = RoundedCornerShape(size = medium),
        content = RoundedCornerShape(size = large),
        contentBottom = RoundedCornerShape(bottomStart = large, bottomEnd = large),
        contentMiddle = RectangleShape,
        contentTop = RoundedCornerShape(topStart = large, topEnd = large),
        dialog = RoundedCornerShape(size = extraLarge),
        fab = RoundedCornerShape(size = medium),
        fabItem = RoundedCornerShape(size = medium),
        infoCallout = RoundedCornerShape(size = medium),
        menu = RoundedCornerShape(size = medium),
        progressIndicator = CircleShape,
        row = RectangleShape,
        segmentedControl = CircleShape,
        snackbar = RoundedCornerShape(size = medium),
        favicon = RoundedCornerShape(size = small),
    )
}
