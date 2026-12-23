package com.x8bit.bitwarden.ui.platform.feature.settings.health

import androidx.lifecycle.viewModelScope
import com.bitwarden.ui.platform.base.BaseViewModel
import com.x8bit.bitwarden.data.vault.manager.health.LeakCheckResult
import com.x8bit.bitwarden.data.vault.manager.health.VaultHealthManager
import com.x8bit.bitwarden.data.vault.manager.health.VaultHealthReport
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * View model for the password check screen.
 */
@HiltViewModel
class VaultHealthViewModel @Inject constructor(
    private val vaultHealthManager: VaultHealthManager,
) : BaseViewModel<VaultHealthState, VaultHealthEvent, VaultHealthAction>(
    initialState = VaultHealthState(),
) {
    private var checkJob: Job? = null
    private var leakedIds: Set<String> = emptySet()

    override fun handleAction(action: VaultHealthAction) {
        when (action) {
            VaultHealthAction.BackClick -> sendEvent(VaultHealthEvent.NavigateBack)
            VaultHealthAction.Resume -> runCheck()
            VaultHealthAction.LeakCheckClick -> handleLeakCheckClick()
            is VaultHealthAction.ItemClick -> {
                sendEvent(VaultHealthEvent.NavigateToItem(id = action.id))
            }

            is VaultHealthAction.Internal.ReportReceive -> {
                mutableStateFlow.update { it.copy(report = action.report) }
            }

            is VaultHealthAction.Internal.LeakCheckReceive -> handleLeakCheckReceive(action)
        }
    }

    private fun runCheck() {
        checkJob?.cancel()
        checkJob = viewModelScope.launch {
            sendAction(
                VaultHealthAction.Internal.ReportReceive(
                    report = vaultHealthManager.check(leakedIds = leakedIds),
                ),
            )
        }
    }

    private fun handleLeakCheckClick() {
        if (state.leakCheck == LeakCheckState.RUNNING) return
        mutableStateFlow.update { it.copy(leakCheck = LeakCheckState.RUNNING) }
        viewModelScope.launch {
            sendAction(
                VaultHealthAction.Internal.LeakCheckReceive(
                    result = vaultHealthManager.findLeakedIds(),
                ),
            )
        }
    }

    private fun handleLeakCheckReceive(action: VaultHealthAction.Internal.LeakCheckReceive) {
        leakedIds = action.result.leakedIds
        mutableStateFlow.update {
            it.copy(
                leakCheck = if (action.result.isComplete) {
                    LeakCheckState.DONE
                } else {
                    LeakCheckState.INCOMPLETE
                },
            )
        }
        runCheck()
    }
}

/**
 * The progress of the leak lookup.
 */
enum class LeakCheckState {
    NOT_STARTED,
    RUNNING,
    DONE,
    INCOMPLETE,
}

/**
 * Models the state of the password check screen. It is never written to disk.
 */
data class VaultHealthState(
    val report: VaultHealthReport? = null,
    val leakCheck: LeakCheckState = LeakCheckState.NOT_STARTED,
)

/**
 * Models events for the password check screen.
 */
sealed class VaultHealthEvent {
    /**
     * Navigate back.
     */
    data object NavigateBack : VaultHealthEvent()

    /**
     * Navigate to the login with the given [id].
     */
    data class NavigateToItem(val id: String) : VaultHealthEvent()
}

/**
 * Models actions for the password check screen.
 */
sealed class VaultHealthAction {
    /**
     * The back button was clicked.
     */
    data object BackClick : VaultHealthAction()

    /**
     * The screen came to the foreground, a password may have been changed since the last check.
     */
    data object Resume : VaultHealthAction()

    /**
     * The leak lookup was requested.
     */
    data object LeakCheckClick : VaultHealthAction()

    /**
     * A login was clicked.
     */
    data class ItemClick(val id: String) : VaultHealthAction()

    /**
     * Internal actions not sent through the UI.
     */
    sealed class Internal : VaultHealthAction() {
        /**
         * The check has finished.
         */
        data class ReportReceive(val report: VaultHealthReport) : Internal()

        /**
         * The leak lookup has finished.
         */
        data class LeakCheckReceive(val result: LeakCheckResult) : Internal()
    }
}
