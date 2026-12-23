package com.x8bit.bitwarden.data.vault.manager.health

import com.bitwarden.core.data.manager.dispatcher.DispatcherManager
import com.bitwarden.vault.CipherListViewType
import com.x8bit.bitwarden.data.auth.datasource.sdk.model.PasswordStrength
import com.x8bit.bitwarden.data.auth.repository.AuthRepository
import com.x8bit.bitwarden.data.auth.repository.model.BreachCountResult
import com.x8bit.bitwarden.data.auth.repository.model.PasswordStrengthResult
import com.x8bit.bitwarden.data.platform.manager.policy.PasswordPolicyManager
import com.x8bit.bitwarden.data.vault.manager.model.GetCipherResult
import com.x8bit.bitwarden.data.vault.repository.VaultRepository
import java.time.Clock
import javax.inject.Inject
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.withContext

/**
 * The outcome of looking passwords up in known leaks.
 *
 * @property leakedIds The IDs of the logins whose password was found.
 * @property isComplete Whether every password could be looked up.
 */
data class LeakCheckResult(
    val leakedIds: Set<String>,
    val isComplete: Boolean,
)

/**
 * Checks the logins of the current user. [check] works entirely on the device, only
 * [findLeakedIds] uses the network and it must be started by the user.
 */
class VaultHealthManager @Inject constructor(
    private val vaultRepository: VaultRepository,
    private val authRepository: AuthRepository,
    private val passwordPolicyManager: PasswordPolicyManager,
    private val clock: Clock,
    private val dispatcherManager: DispatcherManager,
) {
    /**
     * Checks all logins on the device.
     */
    suspend fun check(leakedIds: Set<String>): VaultHealthReport =
        withContext(dispatcherManager.default) {
            analyzeVaultHealth(
                inputs = loadInputs(),
                leakedIds = leakedIds,
                now = clock.instant(),
                isWeak = ::isWeak,
            )
        }

    /**
     * Looks the passwords up in the Have I Been Pwned database. Only the first five characters of
     * a password's SHA-1 hash are sent.
     */
    suspend fun findLeakedIds(): LeakCheckResult = withContext(dispatcherManager.default) {
        val leakedIds = mutableSetOf<String>()
        var isComplete = true
        loadInputs()
            .filter { it.password.isNotEmpty() }
            .groupBy { it.password }
            .forEach { (password, inputs) ->
                currentCoroutineContext().ensureActive()
                when (val result = authRepository.getPasswordBreachCount(password = password)) {
                    is BreachCountResult.Success -> {
                        if (result.breachCount > 0) leakedIds += inputs.map { it.id }
                    }

                    is BreachCountResult.Error -> isComplete = false
                }
            }
        LeakCheckResult(leakedIds = leakedIds, isComplete = isComplete)
    }

    private suspend fun loadInputs(): List<VaultHealthInput> {
        val ciphers = vaultRepository
            .decryptCipherListResultStateFlow
            .mapNotNull { it.data }
            .first()
            .successes
        return ciphers
            .filter { it.type is CipherListViewType.Login }
            .filter { it.deletedDate == null && it.viewPassword }
            .mapNotNull { it.id }
            .mapNotNull { id ->
                currentCoroutineContext().ensureActive()
                val cipher = (vaultRepository.getCipher(cipherId = id) as? GetCipherResult.Success)
                    ?.cipherView
                    ?: return@mapNotNull null
                val login = cipher.login ?: return@mapNotNull null
                VaultHealthInput(
                    id = id,
                    name = cipher.name,
                    username = login.username,
                    password = login.password.orEmpty(),
                    uris = login.uris.orEmpty().mapNotNull { it.uri },
                    passwordChangedAt = login.passwordRevisionDate ?: cipher.creationDate,
                )
            }
    }

    private fun isWeak(input: VaultHealthInput): Boolean {
        val result = passwordPolicyManager.getPasswordStrength(
            email = input.username,
            password = input.password,
        )
        return result is PasswordStrengthResult.Success &&
            result.passwordStrength < PasswordStrength.LEVEL_3
    }
}
