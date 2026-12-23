package com.x8bit.bitwarden.data.vault.manager.health

import java.time.Duration
import java.time.Instant

private const val OLD_PASSWORD_DAYS: Long = 365
private const val PERCENT: Int = 100

/**
 * A problem with a saved login.
 */
enum class VaultHealthIssue {
    LEAKED,
    REUSED,
    WEAK,
    INSECURE_URL,
    OLD,
}

/**
 * The decrypted data of one login. It only lives in memory while the check runs.
 */
class VaultHealthInput(
    val id: String,
    val name: String,
    val username: String?,
    val password: String,
    val uris: List<String>,
    val passwordChangedAt: Instant,
)

/**
 * A login with at least one problem. It never contains the password.
 */
data class VaultHealthItem(
    val id: String,
    val name: String,
    val username: String?,
    val issues: Set<VaultHealthIssue>,
)

/**
 * The result of a check.
 *
 * @property checkedCount How many logins with a password were checked.
 * @property items The logins with problems, the most serious ones first.
 */
data class VaultHealthReport(
    val checkedCount: Int,
    val items: List<VaultHealthItem>,
) {
    /**
     * The share of logins without serious problems, from 0 to 100. An old password alone is only a
     * hint and does not lower the score.
     */
    val score: Int
        get() {
            if (checkedCount == 0) return PERCENT
            val bad = items.count { item -> item.issues.any { it != VaultHealthIssue.OLD } }
            return (checkedCount - bad) * PERCENT / checkedCount
        }

    /**
     * How many logins have the given [issue].
     */
    fun count(issue: VaultHealthIssue): Int = items.count { issue in it.issues }
}

/**
 * Looks for weak, repeated and old passwords as well as for unencrypted websites.
 */
fun analyzeVaultHealth(
    inputs: List<VaultHealthInput>,
    leakedIds: Set<String>,
    now: Instant,
    isWeak: (VaultHealthInput) -> Boolean,
): VaultHealthReport {
    val withPassword = inputs.filter { it.password.isNotEmpty() }
    val reusedPasswords = withPassword
        .groupingBy { it.password }
        .eachCount()
        .filterValues { it > 1 }
        .keys
    val items = withPassword
        .map { input ->
            VaultHealthItem(
                id = input.id,
                name = input.name,
                username = input.username?.takeIf { it.isNotBlank() },
                issues = buildSet {
                    if (input.id in leakedIds) add(VaultHealthIssue.LEAKED)
                    if (input.password in reusedPasswords) add(VaultHealthIssue.REUSED)
                    if (isWeak(input)) add(VaultHealthIssue.WEAK)
                    if (input.uris.any { it.isUnencrypted() }) add(VaultHealthIssue.INSECURE_URL)
                    val age = Duration.between(input.passwordChangedAt, now)
                    if (age.toDays() >= OLD_PASSWORD_DAYS) add(VaultHealthIssue.OLD)
                },
            )
        }
        .filter { it.issues.isNotEmpty() }
        .sortedWith(
            compareBy<VaultHealthItem> { item -> item.issues.minOf { it.ordinal } }
                .thenByDescending { it.issues.size }
                .thenBy(String.CASE_INSENSITIVE_ORDER) { it.name },
        )
    return VaultHealthReport(checkedCount = withPassword.size, items = items)
}

private fun String.isUnencrypted(): Boolean =
    trim().startsWith(prefix = "http://", ignoreCase = true)
