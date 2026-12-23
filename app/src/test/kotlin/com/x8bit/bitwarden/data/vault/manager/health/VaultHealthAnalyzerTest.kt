package com.x8bit.bitwarden.data.vault.manager.health

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Test
import java.time.Instant
import java.time.temporal.ChronoUnit

class VaultHealthAnalyzerTest {

    @Test
    fun `an empty vault has a full score`() {
        val report = analyze()
        assertEquals(VaultHealthReport(checkedCount = 0, items = emptyList()), report)
        assertEquals(100, report.score)
    }

    @Test
    fun `logins without a password are ignored, even when there are several`() {
        val report = analyze(input(id = "1", password = ""), input(id = "2", password = ""))
        assertEquals(0, report.checkedCount)
        assertEquals(emptyList<VaultHealthItem>(), report.items)
    }

    @Test
    fun `each problem is recognized`() {
        val report = analyze(
            input(id = "leaked", password = "a"),
            input(id = "reused1", password = "b"),
            input(id = "reused2", password = "b"),
            input(id = "weak", password = "weak"),
            input(id = "http", password = "c", uris = listOf("https://a.org", " HTTP://b.org")),
            input(id = "old", password = "d", ageDays = 365),
            input(id = "fine", password = "e", ageDays = 364, uris = listOf("https://a.org")),
            leakedIds = setOf("leaked"),
        )
        assertEquals(
            mapOf(
                "leaked" to setOf(VaultHealthIssue.LEAKED),
                "reused1" to setOf(VaultHealthIssue.REUSED),
                "reused2" to setOf(VaultHealthIssue.REUSED),
                "weak" to setOf(VaultHealthIssue.WEAK),
                "http" to setOf(VaultHealthIssue.INSECURE_URL),
                "old" to setOf(VaultHealthIssue.OLD),
            ),
            report.items.associate { it.id to it.issues },
        )
        // The most serious problems come first.
        assertEquals("leaked", report.items.first().id)
        assertEquals("old", report.items.last().id)
        assertEquals(2, report.count(issue = VaultHealthIssue.REUSED))
        // Five of the seven logins have a serious problem, the old password is only a hint.
        assertEquals(28, report.score)
    }

    @Test
    fun `the report never contains a password`() {
        val report = analyze(input(id = "1", password = "weak"))
        assertFalse(report.toString().contains("password=weak"))
        assertEquals(1, report.items.size)
    }

    private fun analyze(
        vararg inputs: VaultHealthInput,
        leakedIds: Set<String> = emptySet(),
    ): VaultHealthReport = analyzeVaultHealth(
        inputs = inputs.toList(),
        leakedIds = leakedIds,
        now = NOW,
        isWeak = { it.password == "weak" },
    )

    private fun input(
        id: String,
        password: String,
        ageDays: Long = 1,
        uris: List<String> = emptyList(),
    ): VaultHealthInput = VaultHealthInput(
        id = id,
        name = "name-$id",
        username = "user",
        password = password,
        uris = uris,
        passwordChangedAt = NOW.minus(ageDays, ChronoUnit.DAYS),
    )
}

private val NOW: Instant = Instant.parse("2026-12-23T00:00:00Z")
