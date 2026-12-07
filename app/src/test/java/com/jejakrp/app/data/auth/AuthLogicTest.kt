package com.jejakrp.app.data.auth

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthLogicTest {

    @Test
    fun authenticate_failsWhenNoAccountsRegistered() {
        val result = AuthLogic.authenticate(
            existingAccounts = emptyList(),
            email = "budi@example.com",
            password = "password123"
        )
        assertTrue(result is AuthResult.Error)
    }

    @Test
    fun registerAndLogin_succeedsWithMatchingCredentials() {
        val (regResult, accounts) = AuthLogic.registerAccount(
            existingAccounts = emptyList(),
            name = "Budi Santoso",
            email = "Budi@Example.com",
            password = "password123",
            confirmPassword = "password123"
        )
        assertTrue(regResult is AuthResult.Success)
        val session = (regResult as AuthResult.Success).session
        assertEquals("Budi Santoso", session.name)
        assertEquals("budi@example.com", session.email)

        val loginResult = AuthLogic.authenticate(
            existingAccounts = accounts,
            email = "budi@example.com",
            password = "password123"
        )
        assertTrue(loginResult is AuthResult.Success)
        assertEquals("Budi Santoso", (loginResult as AuthResult.Success).session.name)
    }

    @Test
    fun register_rejectsDuplicateEmailAndMismatchedPassword() {
        val (_, accounts) = AuthLogic.registerAccount(
            existingAccounts = emptyList(),
            name = "Siti",
            email = "siti@example.com",
            password = "secret123",
            confirmPassword = "secret123"
        )

        val duplicateResult = AuthLogic.registerAccount(
            existingAccounts = accounts,
            name = "Siti Dua",
            email = "SITI@example.com",
            password = "secret123",
            confirmPassword = "secret123"
        ).first
        assertTrue(duplicateResult is AuthResult.Error)

        val mismatchResult = AuthLogic.registerAccount(
            existingAccounts = accounts,
            name = "Andi",
            email = "andi@example.com",
            password = "secret123",
            confirmPassword = "different"
        ).first
        assertTrue(mismatchResult is AuthResult.Error)
    }

    @Test
    fun authenticate_rejectsWrongPassword() {
        val (_, accounts) = AuthLogic.registerAccount(
            existingAccounts = emptyList(),
            name = "Rina",
            email = "rina@example.com",
            password = "password123",
            confirmPassword = "password123"
        )

        val result = AuthLogic.authenticate(
            existingAccounts = accounts,
            email = "rina@example.com",
            password = "wrongpassword"
        )
        assertTrue(result is AuthResult.Error)
    }

    @Test
    fun validatePinSetup_acceptsSixDigitsAndRejectsMismatchOrShort() {
        assertEquals(null, AuthLogic.validatePinSetup("123456", "123456"))
        assertTrue(AuthLogic.validatePinSetup("1234", "1234") != null)
        assertTrue(AuthLogic.validatePinSetup("123456", "654321") != null)
        assertTrue(AuthLogic.validatePinSetup("12ab56", "12ab56") != null)
    }

    @Test
    fun resetAccountPassword_updatesPasswordAndRejectsOldOne() {
        val (_, accounts) = AuthLogic.registerAccount(
            existingAccounts = emptyList(),
            name = "Dina",
            email = "dina@example.com",
            password = "oldpassword",
            confirmPassword = "oldpassword"
        )

        val unknownResult = AuthLogic.resetAccountPassword(
            existingAccounts = accounts,
            email = "unknown@example.com",
            newPassword = "newpassword",
            confirmPassword = "newpassword"
        ).first
        assertTrue(unknownResult is AuthResult.Error)

        val (resetResult, updatedAccounts) = AuthLogic.resetAccountPassword(
            existingAccounts = accounts,
            email = "dina@example.com",
            newPassword = "newpassword",
            confirmPassword = "newpassword"
        )
        assertTrue(resetResult is AuthResult.Success)
        assertTrue(AuthLogic.authenticate(updatedAccounts, "dina@example.com", "oldpassword") is AuthResult.Error)
        assertTrue(AuthLogic.authenticate(updatedAccounts, "dina@example.com", "newpassword") is AuthResult.Success)
    }
}
