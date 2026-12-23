package com.x8bit.bitwarden.data.tiles

import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import androidx.annotation.Keep
import com.bitwarden.annotation.OmitFromCoverage
import com.x8bit.bitwarden.data.platform.manager.panic.PanicLockManager
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * A quick settings tile that locks all vaults and clears the clipboard. It also works from the
 * lock screen, since it only ever hides data.
 */
@Keep
@OmitFromCoverage
@AndroidEntryPoint
class YoloLockTileService : TileService() {
    @Inject
    lateinit var panicLockManager: PanicLockManager

    override fun onStartListening() {
        super.onStartListening()
        qsTile?.apply {
            state = Tile.STATE_INACTIVE
            updateTile()
        }
    }

    override fun onClick() {
        super.onClick()
        panicLockManager.lockEverything()
    }
}
