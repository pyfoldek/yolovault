package com.x8bit.bitwarden.ui.platform.feature.settings.appearance

import com.bitwarden.ui.platform.theme.neo.Design
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.bitwarden.ui.platform.base.util.cardStyle
import com.bitwarden.ui.platform.base.util.standardHorizontalMargin
import com.bitwarden.ui.platform.components.icon.model.IconData
import com.bitwarden.ui.platform.components.model.CardStyle
import com.bitwarden.ui.platform.components.toggle.BitwardenSwitch
import com.bitwarden.ui.platform.components.util.rememberVectorPainter
import com.bitwarden.ui.platform.resource.BitwardenDrawable
import com.bitwarden.ui.platform.resource.BitwardenString
import com.bitwarden.ui.platform.theme.BitwardenTheme
import com.bitwarden.ui.platform.theme.yolo.LocalYoloStyle
import com.bitwarden.ui.platform.theme.yolo.YoloDensity
import com.bitwarden.ui.platform.theme.yolo.YoloStyle
import com.bitwarden.ui.platform.theme.yolo.YoloStyleStore
import com.bitwarden.ui.platform.theme.yolo.seedFromHue
import com.bitwarden.ui.platform.theme.yolo.seedHue
import com.x8bit.bitwarden.ui.platform.components.listitem.BitwardenListItem
import kotlinx.collections.immutable.persistentListOf
import kotlin.math.roundToInt

private const val PERCENT: Int = 100
private const val MAX_HUE: Float = 360f

/**
 * The look and behavior settings that are specific to YoloVault. Every change is visible at once.
 *
 * @param isSeedEnabled Whether the seed color is in use, the system colors replace it otherwise.
 */
@Composable
fun YoloStyleSection(
    isSeedEnabled: Boolean,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val style = LocalYoloStyle.current
    val update: ((YoloStyle) -> YoloStyle) -> Unit = {
        YoloStyleStore.update(context = context, block = it)
    }
    Column(modifier = modifier) {
        StylePreview()
        Spacer(modifier = Modifier.height(height = 5.dp))
        DesignCard()
        Spacer(modifier = Modifier.height(height = 8.dp))
        if (isSeedEnabled) {
            SeedCard(seed = style.seed, onSeedChange = { seed -> update { it.copy(seed = seed) } })
            Spacer(modifier = Modifier.height(height = 8.dp))
        }
        CornerCard(
            cornerScale = style.cornerScale,
            onCornerScaleChange = { scale -> update { it.copy(cornerScale = scale) } },
        )
        Spacer(modifier = Modifier.height(height = 8.dp))
        DensityCard(
            density = style.density,
            onDensityChange = { density -> update { it.copy(density = density) } },
        )
        Spacer(modifier = Modifier.height(height = 8.dp))
        StyleSwitch(
            label = stringResource(id = BitwardenString.yolo_amoled),
            supportingText = stringResource(id = BitwardenString.yolo_amoled_description),
            isChecked = style.isAmoled,
            onCheckedChange = { isOn -> update { it.copy(isAmoled = isOn) } },
            cardStyle = CardStyle.Top(),
            testTag = "YoloAmoledSwitch",
        )
        StyleSwitch(
            label = stringResource(id = BitwardenString.yolo_separate_cards),
            supportingText = stringResource(id = BitwardenString.yolo_separate_cards_description),
            isChecked = style.isSeparateCards,
            onCheckedChange = { isOn -> update { it.copy(isSeparateCards = isOn) } },
            cardStyle = CardStyle.Middle(),
            testTag = "YoloSeparateCardsSwitch",
        )
        StyleSwitch(
            label = stringResource(id = BitwardenString.yolo_letter_avatars),
            supportingText = stringResource(id = BitwardenString.yolo_letter_avatars_description),
            isChecked = style.isLetterAvatars,
            onCheckedChange = { isOn -> update { it.copy(isLetterAvatars = isOn) } },
            cardStyle = CardStyle.Middle(),
            testTag = "YoloLetterAvatarsSwitch",
        )
        StyleSwitch(
            label = stringResource(id = BitwardenString.yolo_quick_copy),
            supportingText = stringResource(id = BitwardenString.yolo_quick_copy_description),
            isChecked = style.isQuickCopy,
            onCheckedChange = { isOn -> update { it.copy(isQuickCopy = isOn) } },
            cardStyle = CardStyle.Middle(),
            testTag = "YoloQuickCopySwitch",
        )
        StyleSwitch(
            label = stringResource(id = BitwardenString.yolo_face_down_lock),
            supportingText = stringResource(id = BitwardenString.yolo_face_down_lock_description),
            isChecked = style.isFaceDownLock,
            onCheckedChange = { isOn -> update { it.copy(isFaceDownLock = isOn) } },
            cardStyle = CardStyle.Bottom,
            testTag = "YoloFaceDownLockSwitch",
        )
    }
}

@Composable
private fun StylePreview() {
    listOf("Yologram" to "pyfold", "Vaultwarden" to "admin").forEach { (name, username) ->
        BitwardenListItem(
            label = name,
            supportingLabel = username,
            startIcon = IconData.Local(iconRes = BitwardenDrawable.ic_globe),
            onClick = { },
            selectionDataList = persistentListOf(),
            cardStyle = CardStyle.Full,
            modifier = Modifier
                .fillMaxWidth()
                .standardHorizontalMargin(),
        )
    }
}

@Composable
private fun SeedCard(
    seed: Int,
    onSeedChange: (Int) -> Unit,
) {
    SettingCard(title = stringResource(id = BitwardenString.yolo_color)) {
        FlowRow(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalArrangement = Arrangement.spacedBy(space = 10.dp),
            maxItemsInEachRow = 6,
            modifier = Modifier.fillMaxWidth(),
        ) {
            YoloStyle.PRESET_SEEDS.forEachIndexed { index, preset ->
                SeedSwatch(
                    color = Color(color = preset),
                    description = stringResource(
                        id = BitwardenString.yolo_color_number,
                        index + 1,
                    ),
                    isSelected = preset == seed,
                    onClick = { onSeedChange(preset) },
                )
            }
        }
        Spacer(modifier = Modifier.height(height = 8.dp))
        var hue by remember(seed) { mutableFloatStateOf(value = seed.seedHue()) }
        val description = stringResource(id = BitwardenString.yolo_custom_color)
        Text(
            text = description,
            style = BitwardenTheme.typography.bodyMedium,
            color = BitwardenTheme.colorScheme.text.secondary,
        )
        Slider(
            value = hue,
            onValueChange = { hue = it },
            // The palette is rebuilt once, when the finger is lifted.
            onValueChangeFinished = { onSeedChange(seedFromHue(hue = hue)) },
            valueRange = 0f..MAX_HUE,
            modifier = Modifier
                .testTag(tag = "YoloHueSlider")
                .semantics { contentDescription = description },
        )
    }
}

@Composable
private fun SeedSwatch(
    color: Color,
    description: String,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val shape = BitwardenTheme.shapes.favicon
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(size = 48.dp)
            .clip(shape = shape)
            .background(color = color)
            .border(
                width = if (isSelected) 3.dp else 0.dp,
                color = if (isSelected) {
                    BitwardenTheme.colorScheme.text.primary
                } else {
                    Color.Transparent
                },
                shape = shape,
            )
            .clickable(onClick = onClick, role = Role.RadioButton)
            .semantics {
                contentDescription = description
                selected = isSelected
            },
    ) {
        if (isSelected) {
            Icon(
                painter = rememberVectorPainter(id = BitwardenDrawable.ic_plain_checkmark),
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(size = 20.dp),
            )
        }
    }
}

@Composable
private fun CornerCard(
    cornerScale: Float,
    onCornerScaleChange: (Float) -> Unit,
) {
    val title = stringResource(id = BitwardenString.yolo_roundness)
    SettingCard(title = "$title · ${(cornerScale * PERCENT).roundToInt()}%") {
        Slider(
            value = cornerScale,
            onValueChange = onCornerScaleChange,
            valueRange = YoloStyle.MIN_CORNER_SCALE..YoloStyle.MAX_CORNER_SCALE,
            modifier = Modifier
                .testTag(tag = "YoloCornerSlider")
                .semantics { contentDescription = title },
        )
    }
}

@Composable
private fun DensityCard(
    density: YoloDensity,
    onDensityChange: (YoloDensity) -> Unit,
) {
    SettingCard(title = stringResource(id = BitwardenString.yolo_density)) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(space = 8.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            YoloDensity.entries.forEach { option ->
                val isSelected = option == density
                StyleOption(
                    label = stringResource(
                        id = when (option) {
                            YoloDensity.COMPACT -> BitwardenString.yolo_density_compact
                            YoloDensity.COMFORTABLE -> BitwardenString.yolo_density_comfortable
                            YoloDensity.LARGE -> BitwardenString.yolo_density_large
                        },
                    ),
                    isSelected = isSelected,
                    onClick = { onDensityChange(option) },
                )
            }
        }
    }
}

@Composable
private fun DesignCard() {
    val context = LocalContext.current
    SettingCard(title = stringResource(id = BitwardenString.yolo_design)) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(space = 8.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            StyleOption(
                label = stringResource(id = BitwardenString.yolo_design_new),
                isSelected = !Design.material,
                onClick = { Design.choose(context = context, on = false) },
            )
            StyleOption(
                label = stringResource(id = BitwardenString.yolo_design_material),
                isSelected = Design.material,
                onClick = { Design.choose(context = context, on = true) },
            )
        }
    }
}

@Composable
private fun RowScope.StyleOption(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    Text(
        text = label,
        style = BitwardenTheme.typography.labelLarge,
        textAlign = TextAlign.Center,
        maxLines = 1,
        color = if (isSelected) {
            MaterialTheme.colorScheme.onPrimaryContainer
        } else {
            BitwardenTheme.colorScheme.text.secondary
        },
        modifier = Modifier
            .weight(weight = 1f)
            .clip(shape = BitwardenTheme.shapes.favicon)
            .background(
                color = if (isSelected) {
                    MaterialTheme.colorScheme.primaryContainer
                } else {
                    BitwardenTheme.colorScheme.background.tertiary
                },
            )
            .clickable(
                onClick = onClick,
                role = Role.RadioButton,
            )
            .semantics { selected = isSelected }
            .padding(horizontal = 6.dp, vertical = 14.dp),
    )
}

@Composable
private fun SettingCard(
    title: String,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = Modifier
            .standardHorizontalMargin()
            .fillMaxWidth()
            .cardStyle(
                cardStyle = CardStyle.Full,
                paddingHorizontal = 18.dp,
                paddingVertical = 16.dp,
            ),
    ) {
        Text(
            text = title,
            style = BitwardenTheme.typography.titleMedium,
            color = BitwardenTheme.colorScheme.text.primary,
        )
        Spacer(modifier = Modifier.height(height = 12.dp))
        content()
    }
}

@Composable
private fun StyleSwitch(
    label: String,
    supportingText: String,
    isChecked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    cardStyle: CardStyle,
    testTag: String,
) {
    BitwardenSwitch(
        label = label,
        subtext = supportingText,
        isChecked = isChecked,
        onCheckedChange = onCheckedChange,
        cardStyle = cardStyle,
        modifier = Modifier
            .testTag(tag = testTag)
            .fillMaxWidth()
            .standardHorizontalMargin(),
    )
}
