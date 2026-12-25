package com.bitwarden.ui.platform.components.navigation.color

import com.bitwarden.ui.platform.theme.neo.Design
import com.bitwarden.ui.platform.theme.neo.DockPaint
import androidx.compose.material3.NavigationBarItemColors
import androidx.compose.runtime.Composable
import com.bitwarden.ui.platform.theme.BitwardenTheme

/**
 * Provides a default set of Bitwarden-styled colors for navigation bar items.
 */
@Composable
fun bitwardenNavigationBarItemColors(): NavigationBarItemColors = NavigationBarItemColors(
    selectedIconColor = DockPaint.ink(on = true),
    unselectedIconColor = DockPaint.ink(on = false),
    disabledIconColor = BitwardenTheme.colorScheme.outlineButton.foregroundDisabled,
    selectedTextColor = Design.pick(DockPaint.ink(on = false)) { onSurface },
    unselectedTextColor = DockPaint.ink(on = false),
    disabledTextColor = BitwardenTheme.colorScheme.outlineButton.foregroundDisabled,
    selectedIndicatorColor = DockPaint.chosen,
)
