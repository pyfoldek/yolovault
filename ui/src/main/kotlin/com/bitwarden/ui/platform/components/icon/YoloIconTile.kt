package com.bitwarden.ui.platform.components.icon

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.bitwarden.ui.platform.base.util.nullableTestTag
import com.bitwarden.ui.platform.components.icon.model.IconData
import com.bitwarden.ui.platform.resource.BitwardenDrawable
import com.bitwarden.ui.platform.theme.BitwardenTheme
import com.bitwarden.ui.platform.theme.yolo.LocalYoloStyle
import com.bitwarden.ui.platform.theme.yolo.avatarColors

/**
 * An icon on a rounded, tinted tile.
 */
@Composable
fun YoloIconTile(
    iconData: IconData,
    modifier: Modifier = Modifier,
    size: Dp = 42.dp,
    iconSize: Dp = 22.dp,
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size = size)
            .clip(shape = BitwardenTheme.shapes.favicon)
            .background(color = containerColor),
    ) {
        BitwardenIcon(
            iconData = iconData,
            tint = contentColor,
            modifier = Modifier.size(size = iconSize),
        )
    }
}

/**
 * The avatar of a vault item. A login without a website icon gets a colored letter that is drawn
 * on the device, so that no server learns which websites are in the vault.
 */
@Composable
fun YoloItemAvatar(
    name: String,
    iconData: IconData,
    modifier: Modifier = Modifier,
    size: Dp = 46.dp,
) {
    val letter = remember(name) { name.trim().firstLetterOrNull() }
    val isPlainLogin = iconData is IconData.Local && iconData.iconRes == BitwardenDrawable.ic_globe
    if (isPlainLogin && letter != null && LocalYoloStyle.current.isLetterAvatars) {
        val isDark = BitwardenTheme.colorScheme.isDarkTheme
        val (containerColor, contentColor) = remember(name, isDark) {
            avatarColors(name = name, isDark = isDark)
        }
        val description = iconData.contentDescription?.invoke()
        Box(
            contentAlignment = Alignment.Center,
            modifier = modifier
                .size(size = size)
                .clip(shape = BitwardenTheme.shapes.favicon)
                .background(color = containerColor)
                .nullableTestTag(tag = iconData.testTag)
                // The name is read out right after the avatar, the letter alone would be noise.
                .clearAndSetSemantics { description?.let { contentDescription = it } },
        ) {
            Text(
                text = letter,
                style = BitwardenTheme.typography.titleLarge,
                color = contentColor,
            )
        }
        return
    }
    val isWebsiteIcon = iconData is IconData.Network
    YoloIconTile(
        iconData = iconData,
        size = size,
        iconSize = if (isWebsiteIcon) 28.dp else 24.dp,
        containerColor = if (isWebsiteIcon) {
            BitwardenTheme.colorScheme.background.tertiary
        } else {
            MaterialTheme.colorScheme.primaryContainer
        },
        modifier = modifier,
    )
}

/**
 * Takes the first letter or digit as a full code point, so that names in any script work.
 */
private fun String.firstLetterOrNull(): String? {
    var index = 0
    while (index < length) {
        val codePoint = codePointAt(index)
        if (Character.isLetterOrDigit(codePoint)) {
            return String(Character.toChars(codePoint)).uppercase()
        }
        index += Character.charCount(codePoint)
    }
    return null
}
