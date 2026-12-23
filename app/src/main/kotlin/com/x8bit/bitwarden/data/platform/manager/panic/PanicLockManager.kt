package com.x8bit.bitwarden.data.platform.manager.panic

import android.content.ClipboardManager
import android.content.Context
import androidx.core.content.getSystemService
import com.bitwarden.annotation.OmitFromCoverage
import com.x8bit.bitwarden.data.vault.manager.VaultLockManager
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

/**
 * Hides everything at once: locks the vaults of all accounts and clears the clipboard.
 */
@OmitFromCoverage
class PanicLockManager @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val vaultLockManager: VaultLockManager,
) {
    /**
     * Locks all vaults and clears the clipboard.
     */
    fun lockEverything() {
        vaultLockManager
            .vaultUnlockDataStateFlow
            .value
            .map { it.userId }
            .distinct()
            .forEach { vaultLockManager.lockVault(userId = it, isUserInitiated = true) }
        context.getSystemService<ClipboardManager>()?.clearPrimaryClip()
    }
}
