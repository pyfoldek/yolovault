package com.x8bit.bitwarden.ui.platform.feature.settings.health

import app.cash.turbine.test
import com.bitwarden.ui.platform.base.BaseViewModelTest
import com.x8bit.bitwarden.data.vault.manager.health.LeakCheckResult
import com.x8bit.bitwarden.data.vault.manager.health.VaultHealthManager
import com.x8bit.bitwarden.data.vault.manager.health.VaultHealthReport
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class VaultHealthViewModelTest : BaseViewModelTest() {
    private val report = VaultHealthReport(checkedCount = 3, items = emptyList())
    private val vaultHealthManager: VaultHealthManager = mockk {
        coEvery { check(leakedIds = any()) } returns report
    }

    @Test
    fun `opening the screen checks passwords without looking for leaks`() {
        val viewModel = VaultHealthViewModel(vaultHealthManager = vaultHealthManager)
        viewModel.trySendAction(VaultHealthAction.Resume)
        assertEquals(VaultHealthState(report = report), viewModel.stateFlow.value)
        coVerify(exactly = 0) { vaultHealthManager.findLeakedIds() }
    }

    @Test
    fun `leaks found on request are passed to the next check`() {
        coEvery { vaultHealthManager.findLeakedIds() } returns LeakCheckResult(
            leakedIds = setOf("1"),
            isComplete = true,
        )
        val viewModel = VaultHealthViewModel(vaultHealthManager = vaultHealthManager)
        viewModel.trySendAction(VaultHealthAction.LeakCheckClick)
        assertEquals(LeakCheckState.DONE, viewModel.stateFlow.value.leakCheck)
        coVerify(exactly = 1) { vaultHealthManager.check(leakedIds = setOf("1")) }
    }

    @Test
    fun `an unfinished leak lookup is reported as such`() {
        coEvery { vaultHealthManager.findLeakedIds() } returns LeakCheckResult(
            leakedIds = emptySet(),
            isComplete = false,
        )
        val viewModel = VaultHealthViewModel(vaultHealthManager = vaultHealthManager)
        viewModel.trySendAction(VaultHealthAction.LeakCheckClick)
        assertEquals(LeakCheckState.INCOMPLETE, viewModel.stateFlow.value.leakCheck)
    }

    @Test
    fun `clicks are turned into navigation events`() = runTest {
        val viewModel = VaultHealthViewModel(vaultHealthManager = vaultHealthManager)
        viewModel.eventFlow.test {
            viewModel.trySendAction(VaultHealthAction.ItemClick(id = "1"))
            assertEquals(VaultHealthEvent.NavigateToItem(id = "1"), awaitItem())
            viewModel.trySendAction(VaultHealthAction.BackClick)
            assertEquals(VaultHealthEvent.NavigateBack, awaitItem())
        }
    }
}
