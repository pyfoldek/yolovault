package com.bitwarden.ui.platform.components.navigation

import com.bitwarden.ui.platform.theme.neo.DockPaint
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.BottomAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.bitwarden.ui.platform.components.navigation.model.NavigationItem
import com.bitwarden.ui.platform.theme.BitwardenTheme
import kotlinx.collections.immutable.ImmutableList

/**
 * A bottom app bar shaped as a floating rounded panel.
 */
@Composable
fun BitwardenBottomAppBar(
    navigationItems: ImmutableList<NavigationItem>,
    selectedItem: NavigationItem?,
    onClick: (NavigationItem) -> Unit,
    modifier: Modifier = Modifier,
    windowInsets: WindowInsets = BottomAppBarDefaults.windowInsets,
) {
    Box(
        modifier = modifier
            .background(color = BitwardenTheme.colorScheme.background.primary)
            .windowInsetsPadding(insets = windowInsets)
            .padding(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 8.dp),
    ) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape = BitwardenTheme.shapes.dialog)
                .background(color = DockPaint.back)
                .height(height = 76.dp)
                .padding(horizontal = 6.dp)
                .selectableGroup(),
        ) {
            navigationItems.forEach { navigationItem ->
                BitwardenNavigationBarItem(
                    labelRes = navigationItem.labelRes,
                    iconRes = navigationItem.iconRes,
                    notificationCount = navigationItem.notificationCount,
                    isSelected = selectedItem == navigationItem,
                    onClick = { onClick(navigationItem) },
                    modifier = Modifier.testTag(tag = navigationItem.testTag),
                )
            }
        }
    }
}
