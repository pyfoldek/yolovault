package com.bitwarden.ui.platform.components.navigation.color

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRailItemColors
import androidx.compose.runtime.Composable
import com.bitwarden.ui.platform.theme.BitwardenTheme

/**
 * Provides a default set of Bitwarden-styled colors for navigation rail items.
 */
@Composable
fun bitwardenNavigationRailItemColors(): NavigationRailItemColors = NavigationRailItemColors(
    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
    unselectedIconColor = BitwardenTheme.colorScheme.icon.primary,
    disabledIconColor = BitwardenTheme.colorScheme.outlineButton.foregroundDisabled,
    selectedTextColor = BitwardenTheme.colorScheme.text.primary,
    unselectedTextColor = BitwardenTheme.colorScheme.icon.primary,
    disabledTextColor = BitwardenTheme.colorScheme.outlineButton.foregroundDisabled,
    selectedIndicatorColor = MaterialTheme.colorScheme.primaryContainer,
)
