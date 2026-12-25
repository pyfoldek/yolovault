package com.bitwarden.ui.platform.components.toggle.color

import com.bitwarden.ui.platform.theme.neo.LocalLine
import androidx.compose.material3.SwitchColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.bitwarden.ui.platform.theme.BitwardenTheme

/**
 * Provides a default set of Bitwarden-styled colors for switches.
 */
@Composable
fun bitwardenSwitchColors(): SwitchColors = SwitchColors(
    checkedThumbColor = BitwardenTheme.colorScheme.toggleButton.switch,
    checkedTrackColor = BitwardenTheme.colorScheme.toggleButton.backgroundOn,
    checkedBorderColor = LocalLine.current,
    checkedIconColor = BitwardenTheme.colorScheme.toggleButton.backgroundOn,
    uncheckedThumbColor = BitwardenTheme.colorScheme.icon.primary,
    uncheckedTrackColor = BitwardenTheme.colorScheme.toggleButton.backgroundOff,
    uncheckedBorderColor = LocalLine.current,
    uncheckedIconColor = BitwardenTheme.colorScheme.toggleButton.backgroundOn,
    disabledCheckedThumbColor = BitwardenTheme.colorScheme.filledButton.foregroundDisabled,
    disabledCheckedTrackColor = BitwardenTheme.colorScheme.filledButton.backgroundDisabled,
    disabledCheckedBorderColor = Color.Transparent,
    disabledCheckedIconColor = BitwardenTheme.colorScheme.filledButton.backgroundDisabled,
    disabledUncheckedThumbColor = BitwardenTheme.colorScheme.filledButton.foregroundDisabled,
    disabledUncheckedTrackColor = BitwardenTheme.colorScheme.filledButton.backgroundDisabled,
    disabledUncheckedBorderColor = Color.Transparent,
    disabledUncheckedIconColor = BitwardenTheme.colorScheme.filledButton.backgroundDisabled,
)
