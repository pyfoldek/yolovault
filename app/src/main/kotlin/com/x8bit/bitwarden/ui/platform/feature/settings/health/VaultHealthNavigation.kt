package com.x8bit.bitwarden.ui.platform.feature.settings.health

import androidx.navigation3.runtime.EntryProviderScope
import com.bitwarden.ui.platform.navigation.NavigationController
import com.bitwarden.ui.platform.navigation.util.pushEntry
import com.x8bit.bitwarden.ui.platform.feature.settings.SettingsGraph

/**
 * Add the password check screen to the settings navigation entries.
 */
fun EntryProviderScope<SettingsGraph>.vaultHealthDestination(
    onNavigateBack: () -> Unit,
    onNavigateToLogin: (id: String) -> Unit,
) {
    pushEntry<SettingsGraph.VaultHealthRoute> {
        VaultHealthScreen(
            onNavigateBack = onNavigateBack,
            onNavigateToLogin = onNavigateToLogin,
        )
    }
}

/**
 * Navigate to the password check screen.
 */
fun NavigationController<SettingsGraph>.navigateToVaultHealth() {
    this.navigate(route = SettingsGraph.VaultHealthRoute)
}
