package tmenier.fr.twofactor.actions

import fr.tmenier.databases.users.entities.UserEntity
import fr.tmenier.databases.users.repositories.UserRepository
import fr.tmenier.platform.crypto.BcryptService
import fr.tmenier.platform.crypto.EncryptionService
import fr.tmenier.platform.crypto.SecureRandomService
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import tmenier.fr.common.exceptions.common.InvalidCurrentPasswordException
import tmenier.fr.common.exceptions.twofactor.InvalidTwoFactorCodeException
import tmenier.fr.common.exceptions.twofactor.TwoFactorAlreadyEnabledException
import tmenier.fr.common.exceptions.twofactor.TwoFactorSetupRequiredException
import tmenier.fr.common.security.RecoveryCodeService
import tmenier.fr.common.totp.TotpService
import tmenier.fr.databases.repositories.RecoveryCodeRepository
import tmenier.fr.databases.repositories.RefreshTokenRepository
import tmenier.fr.twofactor.dtos.requests.EnableTwoFactorRequest
import tmenier.fr.twofactor.services.TwoFactorVerifier
import java.time.Instant
import java.util.UUID

class EnableTwoFactorActionTest {
    private val now = Instant.parse("2026-12-02T10:00:00Z")
    private val currentSession = UUID.fromString("44444444-4444-4444-4444-444444444444")

    @Test
    fun `the right password and code enable two-factor and keep only the current session`() {
        val user = pendingUser()
        val users = RecordingUserRepository(user)
        val sessions = RecordingRefreshTokenRepository()

        val response = action(users, sessions).execute(user.id, currentSession, EnableTwoFactorRequest(PASSWORD, VALID_CODE), now)

        assertEquals(RECOVERY_CODES, response.recoveryCodes)
        assertEquals(listOf(VALID_STEP), users.enabledSteps)
        assertEquals(listOf(user.id to currentSession), sessions.revocations)
    }

    @Test
    fun `a wrong password is refused before the code is even looked at`() {
        val user = pendingUser()
        val users = RecordingUserRepository(user)
        val sessions = RecordingRefreshTokenRepository()
        val verifier = FakeVerifier()

        val error =
            assertThrows<InvalidCurrentPasswordException> {
                action(users, sessions, verifier).execute(user.id, currentSession, EnableTwoFactorRequest("wrong password", VALID_CODE), now)
            }

        assertEquals(400, error.httpStatus.statusCode)
        assertEquals(0, verifier.codeChecks, "The TOTP code must not be checked when the password is wrong")
        assertNothingChanged(users, sessions, verifier)
    }

    @Test
    fun `a stolen session without the password cannot take over the account`() {
        val user = pendingUser()
        val users = RecordingUserRepository(user)
        val sessions = RecordingRefreshTokenRepository()
        val verifier = FakeVerifier()

        // The attacker holds a valid access token and scanned the QR code, but does not know the password.
        assertThrows<InvalidCurrentPasswordException> {
            action(users, sessions, verifier).execute(user.id, UUID.randomUUID(), EnableTwoFactorRequest("", VALID_CODE), now)
        }

        assertNothingChanged(users, sessions, verifier)
    }

    @Test
    fun `the right password with a wrong code enables nothing`() {
        val user = pendingUser()
        val users = RecordingUserRepository(user)
        val sessions = RecordingRefreshTokenRepository()
        val verifier = FakeVerifier()

        assertThrows<InvalidTwoFactorCodeException> {
            action(users, sessions, verifier).execute(user.id, currentSession, EnableTwoFactorRequest(PASSWORD, "000000"), now)
        }

        assertNothingChanged(users, sessions, verifier)
    }

    @Test
    fun `without a session id every session is revoked`() {
        val user = pendingUser()
        val sessions = RecordingRefreshTokenRepository()

        action(RecordingUserRepository(user), sessions).execute(user.id, null, EnableTwoFactorRequest(PASSWORD, VALID_CODE), now)

        assertEquals(listOf<Pair<UUID, UUID?>>(user.id to null), sessions.revocations)
    }

    @Test
    fun `setup must have been started and two-factor must not already be on`() {
        val notStarted = pendingUser().apply { totpSecret = null }
        val alreadyOn = pendingUser().apply { totpEnabledAt = now }

        assertThrows<TwoFactorSetupRequiredException> {
            action(RecordingUserRepository(notStarted)).execute(notStarted.id, currentSession, EnableTwoFactorRequest(PASSWORD, VALID_CODE), now)
        }
        assertThrows<TwoFactorAlreadyEnabledException> {
            action(RecordingUserRepository(alreadyOn)).execute(alreadyOn.id, currentSession, EnableTwoFactorRequest(PASSWORD, VALID_CODE), now)
        }
    }

    private fun assertNothingChanged(
        users: RecordingUserRepository,
        sessions: RecordingRefreshTokenRepository,
        verifier: FakeVerifier,
    ) {
        assertEquals(emptyList<Long>(), users.enabledSteps)
        assertEquals(0, verifier.recoveryCodeGenerations)
        assertEquals(emptyList<Pair<UUID, UUID?>>(), sessions.revocations)
        assertNull(users.user.totpEnabledAt)
    }

    private fun action(
        users: RecordingUserRepository,
        sessions: RecordingRefreshTokenRepository = RecordingRefreshTokenRepository(),
        verifier: FakeVerifier = FakeVerifier(),
    ) = EnableTwoFactorAction(users, sessions, FakeBcryptService(), verifier)

    private fun pendingUser() =
        UserEntity().apply {
            id = UUID.fromString("33333333-3333-3333-3333-333333333333")
            name = "Test user"
            email = "user@example.test"
            password = PASSWORD_HASH
            createdAt = Instant.parse("2026-01-01T00:00:00Z")
            totpSecret = "enc:pending-secret"
            totpEnabledAt = null
        }

    private companion object {
        const val PASSWORD = "correct horse battery staple"
        const val PASSWORD_HASH = "hash-of-the-correct-password"
        const val VALID_CODE = "123456"
        const val VALID_STEP = 42L
        val RECOVERY_CODES = listOf("aaaaa-bbbbb", "ccccc-ddddd")
    }

    /** Stands in for bcrypt so the tests stay fast; only the right password against the stored hash passes. */
    private class FakeBcryptService : BcryptService() {
        override fun verifyPassword(
            password: String,
            hash: String?,
        ): Boolean = password == PASSWORD && hash == PASSWORD_HASH
    }

    private class RecordingUserRepository(
        val user: UserEntity,
    ) : UserRepository() {
        val enabledSteps = mutableListOf<Long>()

        override fun findById(id: UUID): UserEntity = user.also { check(it.id == id) }

        override fun enableTwoFactor(
            userEntity: UserEntity,
            acceptedStep: Long,
            at: Instant,
        ) {
            enabledSteps += acceptedStep
            userEntity.totpEnabledAt = at
        }
    }

    private class RecordingRefreshTokenRepository : RefreshTokenRepository() {
        val revocations = mutableListOf<Pair<UUID, UUID?>>()

        override fun revokeAllForUserExcept(
            userId: UUID,
            keptSessionId: UUID?,
        ): Long {
            revocations += userId to keptSessionId
            return 1
        }
    }

    private class FakeVerifier :
        TwoFactorVerifier(
            EncryptionService("0123456789abcdef0123456789abcdef"),
            TotpService(SecureRandomService()),
            RecoveryCodeService(SecureRandomService()),
            UserRepository(),
            RecoveryCodeRepository(),
        ) {
        var codeChecks = 0
        var recoveryCodeGenerations = 0

        override fun matchingStep(
            user: UserEntity,
            code: String,
            now: Instant,
        ): Long? {
            codeChecks++
            return VALID_STEP.takeIf { code == VALID_CODE }
        }

        override fun regenerateRecoveryCodes(user: UserEntity): List<String> {
            recoveryCodeGenerations++
            return RECOVERY_CODES
        }
    }
}
