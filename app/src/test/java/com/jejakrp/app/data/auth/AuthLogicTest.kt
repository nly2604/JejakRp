package com.jejakrp.app.data.auth

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthLogicTest {

    @Test
    fun authenticate_failsWhenNoAccountsRegistered() {
        val result = AuthLogic.authenticate(
            existingAccounts = emptyList(),
            username = "budi123",
            password = "password123"
        )
        assertTrue(result is AuthResult.Error)
    }

    @Test
    fun registerAndLogin_succeedsWithMatchingCredentials() {
        val (regResult, accounts) = AuthLogic.registerAccount(
            existingAccounts = emptyList(),
            username = "Budi_Santoso",
            password = "password123",
            confirmPassword = "password123"
        )
        assertTrue(regResult is AuthResult.Success)
        val session = (regResult as AuthResult.Success).session
        assertEquals("Budi_Santoso", session.name)
        assertEquals("Budi_Santoso", session.username)

        val loginResult = AuthLogic.authenticate(
            existingAccounts = accounts,
            username = "budi_santoso",
            password = "password123"
        )
        assertTrue(loginResult is AuthResult.Success)
        assertEquals("Budi_Santoso", (loginResult as AuthResult.Success).session.name)
    }

    @Test
    fun register_rejectsShortOrDuplicateUsernameAndMismatchedPassword() {
        val shortResult = AuthLogic.registerAccount(
            existingAccounts = emptyList(),
            username = "ab",
            password = "secret123",
            confirmPassword = "secret123"
        ).first
        assertTrue(shortResult is AuthResult.Error)

        val (_, accounts) = AuthLogic.registerAccount(
            existingAccounts = emptyList(),
            username = "siti99",
            password = "secret123",
            confirmPassword = "secret123"
        )

        val duplicateResult = AuthLogic.registerAccount(
            existingAccounts = accounts,
            username = "SITI99",
            password = "secret123",
            confirmPassword = "secret123"
        ).first
        assertTrue(duplicateResult is AuthResult.Error)

        val mismatchResult = AuthLogic.registerAccount(
            existingAccounts = accounts,
            username = "andi01",
            password = "secret123",
            confirmPassword = "different"
        ).first
        assertTrue(mismatchResult is AuthResult.Error)
    }

    @Test
    fun authenticate_rejectsWrongPassword() {
        val (_, accounts) = AuthLogic.registerAccount(
            existingAccounts = emptyList(),
            username = "rina_ok",
            password = "password123",
            confirmPassword = "password123"
        )

        val result = AuthLogic.authenticate(
            existingAccounts = accounts,
            username = "rina_ok",
            password = "wrongpassword"
        )
        assertTrue(result is AuthResult.Error)
    }

    @Test
    fun validatePinSetup_acceptsSixDigitsAndRejectsMismatchOrShort() {
        assertEquals(null, AuthLogic.validatePinSetup("482913", "482913"))
        assertTrue(AuthLogic.validatePinSetup("1234", "1234") != null)
        assertTrue(AuthLogic.validatePinSetup("482913", "319284") != null)
        assertTrue(AuthLogic.validatePinSetup("12ab56", "12ab56") != null)
    }

    @Test
    fun isWeakPin_rejectsIdenticalOrSequentialDigits() {
        assertTrue(AuthLogic.isWeakPin("000000"))
        assertTrue(AuthLogic.isWeakPin("111111"))
        assertTrue(AuthLogic.isWeakPin("123456"))
        assertTrue(AuthLogic.isWeakPin("654321"))
        assertTrue(AuthLogic.isWeakPin("012345"))
        assertTrue(AuthLogic.validatePinSetup("123456", "123456") != null)
        assertTrue(AuthLogic.validatePinSetup("000000", "000000") != null)
        assertTrue(!AuthLogic.isWeakPin("482913"))
    }

    @Test
    fun onPinFailure_locksFor60SecondsAfterThreeWrongAttempts() {
        val t0 = 1_000_000L
        val first = AuthLogic.onPinFailure(0, 0L, t0)
        assertTrue(!first.isLockedNow)
        assertEquals(1, first.failedAttempts)
        assertEquals(2, first.remainingAttempts)

        val second = AuthLogic.onPinFailure(first.failedAttempts, first.lockoutUntilMillis, t0 + 1_000L)
        assertTrue(!second.isLockedNow)
        assertEquals(2, second.failedAttempts)
        assertEquals(1, second.remainingAttempts)

        val third = AuthLogic.onPinFailure(second.failedAttempts, second.lockoutUntilMillis, t0 + 2_000L)
        assertTrue(third.isLockedNow)
        assertEquals(60L, third.lockoutSeconds)
        assertEquals(t0 + 62_000L, third.lockoutUntilMillis)

        // During cooldown, remaining seconds decrements accurately and after expiry resets to 3 attempts
        assertEquals(30L, AuthLogic.remainingLockoutSeconds(third.lockoutUntilMillis, t0 + 32_000L))
        assertEquals(0L, AuthLogic.remainingLockoutSeconds(third.lockoutUntilMillis, t0 + 62_000L))
        val afterExpiry = AuthLogic.onPinFailure(third.failedAttempts, third.lockoutUntilMillis, t0 + 62_000L)
        assertTrue(!afterExpiry.isLockedNow)
        assertEquals(2, afterExpiry.remainingAttempts)
    }

    @Test
    fun changeAccountPassword_verifiesOldPasswordAndUpdates() {
        val (_, accounts) = AuthLogic.registerAccount(
            existingAccounts = emptyList(),
            username = "budi",
            password = "oldpass123",
            confirmPassword = "oldpass123"
        )

        val wrongOld = AuthLogic.changeAccountPassword(
            existingAccounts = accounts,
            username = "budi",
            oldPassword = "wrong",
            newPassword = "newpass123",
            confirmPassword = "newpass123"
        ).first
        assertTrue(wrongOld is AuthResult.Error)

        val (okResult, updated) = AuthLogic.changeAccountPassword(
            existingAccounts = accounts,
            username = "budi",
            oldPassword = "oldpass123",
            newPassword = "newpass123",
            confirmPassword = "newpass123"
        )
        assertTrue(okResult is AuthResult.Success)
        assertTrue(AuthLogic.authenticate(updated, "budi", "oldpass123") is AuthResult.Error)
        assertTrue(AuthLogic.authenticate(updated, "budi", "newpass123") is AuthResult.Success)
    }

    @Test
    fun deleteAccount_verifiesPasswordAndRemovesAccount() {
        val (_, accounts) = AuthLogic.registerAccount(
            existingAccounts = emptyList(),
            username = "sari",
            password = "secret123",
            confirmPassword = "secret123"
        )

        val wrongPass = AuthLogic.deleteAccount(accounts, "sari", "wrong").first
        assertTrue(wrongPass is AuthResult.Error)

        val (okDelete, remaining) = AuthLogic.deleteAccount(accounts, "sari", "secret123")
        assertTrue(okDelete is AuthResult.Success)
        assertEquals(0, remaining.size)
    }

    @Test
    fun resetAccountPassword_updatesPasswordAndRejectsOldOne() {
        val (_, accounts) = AuthLogic.registerAccount(
            existingAccounts = emptyList(),
            username = "dina",
            password = "oldpassword",
            confirmPassword = "oldpassword"
        )

        val unknownResult = AuthLogic.resetAccountPassword(
            existingAccounts = accounts,
            username = "unknown_user",
            newPassword = "newpassword",
            confirmPassword = "newpassword"
        ).first
        assertTrue(unknownResult is AuthResult.Error)

        val (resetResult, updatedAccounts) = AuthLogic.resetAccountPassword(
            existingAccounts = accounts,
            username = "dina",
            newPassword = "newpassword",
            confirmPassword = "newpassword"
        )
        assertTrue(resetResult is AuthResult.Success)
        assertTrue(AuthLogic.authenticate(updatedAccounts, "dina", "oldpassword") is AuthResult.Error)
        assertTrue(AuthLogic.authenticate(updatedAccounts, "dina", "newpassword") is AuthResult.Success)
    }

    @Test
    fun hashPassword_usesUniqueSaltAndVerifiesLegacyUnsaltedHash() {
        val hashA = AuthLogic.hashPassword("secret123")
        val hashB = AuthLogic.hashPassword("secret123")
        assertTrue(hashA.contains("$"))
        assertTrue(hashA != hashB)
        assertTrue(AuthLogic.verifySecret("secret123", hashA))
        assertTrue(AuthLogic.verifySecret("secret123", hashB))

        // Legacy unsalted SHA-256 of "secret123"
        val legacyUnsaltedHash = "fcf730b6d95236ecd3c9fc2d92d7b6b2bb061514961aec041d6c7a7192f592e4"
        assertTrue(AuthLogic.verifySecret("secret123", legacyUnsaltedHash))
        assertTrue(!AuthLogic.verifySecret("wrong", legacyUnsaltedHash))
    }
}
