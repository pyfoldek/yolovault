package com.bitwarden.ui.platform.components.navigation.color

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBarItemColors
import androidx.compose.runtime.Composable
import com.bitwarden.ui.platform.theme.BitwardenTheme

/**
 * Provides a default set of Bitwarden-styled colors for navigation bar items.
 */
@Composable
fun bitwardenNavigationBarItemColors(): NavigationBarItemColors = NavigationBarItemColors(
    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
    unselectedIconColor = BitwardenTheme.colorScheme.icon.primary,
    disabledIconColor = BitwardenTheme.colorScheme.outlineButton.foregroundDisabled,
    selectedTextColor = BitwardenTheme.colorScheme.text.primary,
    unselectedTextColor = BitwardenTheme.colorScheme.icon.primary,
    disabledTextColor = BitwardenTheme.colorScheme.outlineButton.foregroundDisabled,
    selectedIndicatorColor = MaterialTheme.colorScheme.primaryContainer,
)
