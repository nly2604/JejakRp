package com.jejakrp.app.data.auth

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
import java.security.SecureRandom

data class UserSession(
    val name: String,
    val email: String,
    val avatarEmoji: String = DEFAULT_AVATAR_EMOJI
) {
    companion object {
        const val DEFAULT_AVATAR_EMOJI = "👩🏽"
    }
}

data class StoredAccount(
    val name: String,
    val email: String,
    val passwordHash: String,
    val avatarEmoji: String = UserSession.DEFAULT_AVATAR_EMOJI
)

sealed interface AuthResult {
    data class Success(val session: UserSession) : AuthResult
    data class Error(val message: String) : AuthResult
}

sealed interface PinCheckResult {
    data object Success : PinCheckResult
    data class Wrong(val remainingAttempts: Int) : PinCheckResult
    data class Locked(val remainingSeconds: Long) : PinCheckResult
}

data class PinLockoutUpdate(
    val failedAttempts: Int,
    val lockoutUntilMillis: Long,
    val isLockedNow: Boolean,
    val remainingAttempts: Int,
    val lockoutSeconds: Long
)

/**
 * Validasi dan logika autentikasi lokal murni agar mudah diuji di unit test.
 */
object AuthLogic {
    private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    private val secureRandom = SecureRandom()

    fun normalizeEmail(email: String): String = email.trim().lowercase()

    fun isValidEmail(email: String): Boolean = EMAIL_REGEX.matches(email.trim())

    const val MAX_PIN_ATTEMPTS = 3
    const val PIN_LOCKOUT_DURATION_MS = 60_000L

    fun isValidPin(pin: String): Boolean = pin.length == 6 && pin.all { it.isDigit() }

    /**
     * PIN lemah mencakup semua digit kembar (mis. 000000) atau berurutan naik/turun 6 digit (mis. 123456).
     */
    fun isWeakPin(pin: String): Boolean {
        if (!isValidPin(pin)) return true
        if (pin.toSet().size == 1) return true
        return "0123456789".contains(pin) || "9876543210".contains(pin)
    }

    fun remainingLockoutSeconds(lockoutUntilMillis: Long, nowMillis: Long): Long {
        if (lockoutUntilMillis <= nowMillis) return 0L
        return ((lockoutUntilMillis - nowMillis) + 999L) / 1000L
    }

    fun onPinFailure(
        previousAttempts: Int,
        previousLockoutUntilMillis: Long,
        nowMillis: Long,
        maxAttempts: Int = MAX_PIN_ATTEMPTS,
        lockoutDurationMs: Long = PIN_LOCKOUT_DURATION_MS
    ): PinLockoutUpdate {
        val currentRemaining = remainingLockoutSeconds(previousLockoutUntilMillis, nowMillis)
        if (currentRemaining > 0L) {
            return PinLockoutUpdate(
                failedAttempts = previousAttempts,
                lockoutUntilMillis = previousLockoutUntilMillis,
                isLockedNow = true,
                remainingAttempts = 0,
                lockoutSeconds = currentRemaining
            )
        }
        val baseAttempts = if (previousLockoutUntilMillis > 0L && nowMillis >= previousLockoutUntilMillis) {
            0
        } else {
            previousAttempts.coerceAtLeast(0)
        }
        val nextAttempts = baseAttempts + 1
        return if (nextAttempts >= maxAttempts) {
            val lockUntil = nowMillis + lockoutDurationMs
            PinLockoutUpdate(
                failedAttempts = 0,
                lockoutUntilMillis = lockUntil,
                isLockedNow = true,
                remainingAttempts = 0,
                lockoutSeconds = remainingLockoutSeconds(lockUntil, nowMillis)
            )
        } else {
            PinLockoutUpdate(
                failedAttempts = nextAttempts,
                lockoutUntilMillis = 0L,
                isLockedNow = false,
                remainingAttempts = maxAttempts - nextAttempts,
                lockoutSeconds = 0L
            )
        }
    }

    /**
     * Menghasilkan hash SHA-256 dengan random salt 16-byte ("saltHex$hashHex").
     */
    fun hashPassword(password: String): String {
        val saltBytes = ByteArray(16)
        secureRandom.nextBytes(saltBytes)
        val saltHex = saltBytes.joinToString("") { "%02x".format(it) }
        return "$saltHex\$${sha256Hex("$saltHex:$password")}"
    }

    /**
     * Memverifikasi secret (password atau PIN) terhadap hash salted baru maupun hash SHA-256 legacy tanpa salt.
     */
    fun verifySecret(secret: String, storedHash: String): Boolean {
        if (storedHash.isBlank()) return false
        val parts = storedHash.split('$', limit = 2)
        return if (parts.size == 2 && parts[0].isNotEmpty() && parts[1].isNotEmpty()) {
            sha256Hex("${parts[0]}:$secret") == parts[1]
        } else {
            sha256Hex(secret) == storedHash
        }
    }

    private fun sha256Hex(raw: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val bytes = digest.digest(raw.toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }

    fun validatePinSetup(pin: String, confirmPin: String): String? {
        if (!isValidPin(pin)) return "PIN harus terdiri dari 6 angka."
        if (isWeakPin(pin)) return "PIN terlalu lemah. Hindari angka sama semua atau berurutan (mis. 123456)."
        if (pin != confirmPin) return "Konfirmasi PIN tidak cocok."
        return null
    }

    fun registerAccount(
        existingAccounts: List<StoredAccount>,
        name: String,
        email: String,
        password: String,
        confirmPassword: String
    ): Pair<AuthResult, List<StoredAccount>> {
        val cleanName = name.trim()
        val cleanEmail = normalizeEmail(email)

        if (cleanName.isEmpty()) {
            return AuthResult.Error("Nama lengkap wajib diisi.") to existingAccounts
        }
        if (!isValidEmail(cleanEmail)) {
            return AuthResult.Error("Masukkan alamat email yang valid.") to existingAccounts
        }
        if (password.length < 6) {
            return AuthResult.Error("Kata sandi minimal 6 karakter.") to existingAccounts
        }
        if (password != confirmPassword) {
            return AuthResult.Error("Konfirmasi kata sandi tidak cocok.") to existingAccounts
        }
        if (existingAccounts.any { normalizeEmail(it.email) == cleanEmail }) {
            return AuthResult.Error("Email sudah terdaftar. Silakan masuk.") to existingAccounts
        }

        val newAccount = StoredAccount(
            name = cleanName,
            email = cleanEmail,
            passwordHash = hashPassword(password)
        )
        val updated = existingAccounts + newAccount
        return AuthResult.Success(UserSession(name = cleanName, email = cleanEmail)) to updated
    }

    fun authenticate(
        existingAccounts: List<StoredAccount>,
        email: String,
        password: String
    ): AuthResult {
        val cleanEmail = normalizeEmail(email)
        if (cleanEmail.isEmpty() || password.isEmpty()) {
            return AuthResult.Error("Masukkan email dan kata sandi terlebih dahulu.")
        }
        if (!isValidEmail(cleanEmail)) {
            return AuthResult.Error("Format email tidak valid.")
        }
        val account = existingAccounts.find { normalizeEmail(it.email) == cleanEmail }
            ?: return AuthResult.Error("Akun belum terdaftar. Silakan buat akun terlebih dahulu.")

        if (!verifySecret(password, account.passwordHash)) {
            return AuthResult.Error("Kata sandi salah. Silakan coba lagi.")
        }
        return AuthResult.Success(
            UserSession(
                name = account.name,
                email = account.email,
                avatarEmoji = account.avatarEmoji
            )
        )
    }

    fun resetAccountPassword(
        existingAccounts: List<StoredAccount>,
        email: String,
        newPassword: String,
        confirmPassword: String
    ): Pair<AuthResult?, List<StoredAccount>> {
        val cleanEmail = normalizeEmail(email)
        if (!isValidEmail(cleanEmail)) {
            return AuthResult.Error("Masukkan alamat email yang valid.") to existingAccounts
        }
        val index = existingAccounts.indexOfFirst { normalizeEmail(it.email) == cleanEmail }
        if (index < 0) {
            return AuthResult.Error("Email belum terdaftar di perangkat ini.") to existingAccounts
        }
        if (newPassword.length < 6) {
            return AuthResult.Error("Kata sandi baru minimal 6 karakter.") to existingAccounts
        }
        if (newPassword != confirmPassword) {
            return AuthResult.Error("Konfirmasi kata sandi tidak cocok.") to existingAccounts
        }
        val target = existingAccounts[index]
        val updatedList = existingAccounts.toMutableList().apply {
            this[index] = target.copy(passwordHash = hashPassword(newPassword))
        }
        return AuthResult.Success(
            UserSession(
                name = target.name,
                email = target.email,
                avatarEmoji = target.avatarEmoji
            )
        ) to updatedList
    }

    fun changeAccountPassword(
        existingAccounts: List<StoredAccount>,
        email: String,
        oldPassword: String,
        newPassword: String,
        confirmPassword: String
    ): Pair<AuthResult, List<StoredAccount>> {
        val cleanEmail = normalizeEmail(email)
        val target = existingAccounts.firstOrNull { normalizeEmail(it.email) == cleanEmail }
            ?: return AuthResult.Error("Akun tidak ditemukan.") to existingAccounts

        if (oldPassword.isEmpty() || !verifySecret(oldPassword, target.passwordHash)) {
            return AuthResult.Error("Kata sandi saat ini salah.") to existingAccounts
        }
        if (newPassword.length < 6) {
            return AuthResult.Error("Kata sandi baru minimal 6 karakter.") to existingAccounts
        }
        if (newPassword != confirmPassword) {
            return AuthResult.Error("Konfirmasi kata sandi baru tidak cocok.") to existingAccounts
        }
        if (newPassword == oldPassword) {
            return AuthResult.Error("Kata sandi baru harus berbeda dari kata sandi saat ini.") to existingAccounts
        }

        val updated = existingAccounts.map { account ->
            if (normalizeEmail(account.email) == cleanEmail) {
                account.copy(passwordHash = hashPassword(newPassword))
            } else {
                account
            }
        }
        return AuthResult.Success(
            UserSession(
                name = target.name,
                email = target.email,
                avatarEmoji = target.avatarEmoji
            )
        ) to updated
    }

    fun deleteAccount(
        existingAccounts: List<StoredAccount>,
        email: String,
        password: String
    ): Pair<AuthResult, List<StoredAccount>> {
        val cleanEmail = normalizeEmail(email)
        val target = existingAccounts.firstOrNull { normalizeEmail(it.email) == cleanEmail }
            ?: return AuthResult.Error("Akun tidak ditemukan.") to existingAccounts

        if (password.isEmpty() || !verifySecret(password, target.passwordHash)) {
            return AuthResult.Error("Kata sandi yang Anda masukkan salah.") to existingAccounts
        }

        val remaining = existingAccounts.filterNot { normalizeEmail(it.email) == cleanEmail }
        return AuthResult.Success(
            UserSession(
                name = target.name,
                email = target.email,
                avatarEmoji = target.avatarEmoji
            )
        ) to remaining
    }
}

/**
 * Penyimpanan akun dan sesi login lokal menggunakan SharedPreferences.
 * Menjaga user tetap masuk selama belum menekan tombol "Keluar dari Akun".
 */
class LocalAuthRepository(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getActiveSession(): UserSession? {
        val isLoggedIn = prefs.getBoolean(KEY_IS_LOGGED_IN, false)
        if (!isLoggedIn) return null
        val name = prefs.getString(KEY_ACTIVE_NAME, "").orEmpty().trim()
        val email = prefs.getString(KEY_ACTIVE_EMAIL, "").orEmpty().trim()
        val avatar = prefs.getString(KEY_ACTIVE_AVATAR, UserSession.DEFAULT_AVATAR_EMOJI)
            .orEmpty()
            .ifBlank { UserSession.DEFAULT_AVATAR_EMOJI }
        if (name.isEmpty() || email.isEmpty()) return null
        return UserSession(name = name, email = email, avatarEmoji = avatar)
    }

    fun hasRegisteredAccount(): Boolean = loadAccounts().isNotEmpty()

    fun isEmailRegistered(email: String): Boolean {
        val clean = AuthLogic.normalizeEmail(email)
        if (clean.isEmpty()) return false
        return loadAccounts().any { AuthLogic.normalizeEmail(it.email) == clean }
    }

    fun updateProfile(email: String, newName: String, newAvatarEmoji: String): UserSession? {
        val cleanEmail = AuthLogic.normalizeEmail(email)
        val cleanName = newName.trim()
        val cleanAvatar = newAvatarEmoji.trim().ifBlank { UserSession.DEFAULT_AVATAR_EMOJI }
        if (cleanEmail.isEmpty() || cleanName.isEmpty()) return null

        val accounts = loadAccounts().toMutableList()
        val idx = accounts.indexOfFirst { AuthLogic.normalizeEmail(it.email) == cleanEmail }
        if (idx >= 0) {
            accounts[idx] = accounts[idx].copy(name = cleanName, avatarEmoji = cleanAvatar)
            saveAccounts(accounts)
        }
        val session = UserSession(name = cleanName, email = cleanEmail, avatarEmoji = cleanAvatar)
        saveActiveSession(session)
        return session
    }

    fun register(
        name: String,
        email: String,
        password: String,
        confirmPassword: String
    ): AuthResult {
        val currentAccounts = loadAccounts()
        val (result, updatedAccounts) = AuthLogic.registerAccount(
            existingAccounts = currentAccounts,
            name = name,
            email = email,
            password = password,
            confirmPassword = confirmPassword
        )
        if (result is AuthResult.Success) {
            saveAccounts(updatedAccounts)
            saveActiveSession(result.session)
        }
        return result
    }

    fun login(email: String, password: String): AuthResult {
        val result = AuthLogic.authenticate(
            existingAccounts = loadAccounts(),
            email = email,
            password = password
        )
        if (result is AuthResult.Success) {
            saveActiveSession(result.session)
        }
        return result
    }

    fun resetPassword(email: String, newPassword: String, confirmPassword: String): AuthResult {
        val currentAccounts = loadAccounts()
        val (result, updatedAccounts) = AuthLogic.resetAccountPassword(
            existingAccounts = currentAccounts,
            email = email,
            newPassword = newPassword,
            confirmPassword = confirmPassword
        )
        if (result is AuthResult.Success) {
            saveAccounts(updatedAccounts)
            return result
        }
        return result ?: AuthResult.Error("Gagal mengatur ulang kata sandi.")
    }

    fun logout() {
        prefs.edit()
            .putBoolean(KEY_IS_LOGGED_IN, false)
            .remove(KEY_ACTIVE_NAME)
            .remove(KEY_ACTIVE_EMAIL)
            .remove(KEY_ACTIVE_AVATAR)
            .apply()
    }

    fun hasAppPin(email: String): Boolean {
        val clean = AuthLogic.normalizeEmail(email)
        if (clean.isEmpty()) return false
        return !prefs.getString(pinHashKey(clean), null).isNullOrBlank()
    }

    fun saveAppPin(email: String, pin: String, enableDeviceLock: Boolean): Boolean {
        val clean = AuthLogic.normalizeEmail(email)
        if (clean.isEmpty() || !AuthLogic.isValidPin(pin)) return false
        prefs.edit()
            .putString(pinHashKey(clean), AuthLogic.hashPassword(pin))
            .putBoolean(deviceLockKey(clean), enableDeviceLock)
            .apply()
        resetPinFailures(clean)
        return true
    }

    fun verifyAppPin(email: String, pin: String): Boolean {
        val clean = AuthLogic.normalizeEmail(email)
        val storedHash = prefs.getString(pinHashKey(clean), null) ?: return false
        return AuthLogic.isValidPin(pin) && AuthLogic.verifySecret(pin, storedHash)
    }

    fun getPinLockoutRemainingSeconds(
        email: String,
        nowMillis: Long = System.currentTimeMillis()
    ): Long {
        val clean = AuthLogic.normalizeEmail(email)
        if (clean.isEmpty()) return 0L
        val lockoutUntil = prefs.getLong(pinLockoutUntilKey(clean), 0L)
        return AuthLogic.remainingLockoutSeconds(lockoutUntil, nowMillis)
    }

    fun recordPinVerificationAttempt(
        email: String,
        pin: String,
        nowMillis: Long = System.currentTimeMillis()
    ): PinCheckResult {
        val clean = AuthLogic.normalizeEmail(email)
        val remainingLockout = getPinLockoutRemainingSeconds(clean, nowMillis)
        if (remainingLockout > 0L) {
            return PinCheckResult.Locked(remainingLockout)
        }
        if (verifyAppPin(clean, pin)) {
            resetPinFailures(clean)
            return PinCheckResult.Success
        }
        val prevAttempts = prefs.getInt(pinFailedAttemptsKey(clean), 0)
        val prevLockUntil = prefs.getLong(pinLockoutUntilKey(clean), 0L)
        val update = AuthLogic.onPinFailure(prevAttempts, prevLockUntil, nowMillis)
        prefs.edit()
            .putInt(pinFailedAttemptsKey(clean), update.failedAttempts)
            .putLong(pinLockoutUntilKey(clean), update.lockoutUntilMillis)
            .apply()
        return if (update.isLockedNow) {
            PinCheckResult.Locked(update.lockoutSeconds)
        } else {
            PinCheckResult.Wrong(update.remainingAttempts)
        }
    }

    fun resetPinFailures(email: String) {
        val clean = AuthLogic.normalizeEmail(email)
        if (clean.isEmpty()) return
        prefs.edit()
            .remove(pinFailedAttemptsKey(clean))
            .remove(pinLockoutUntilKey(clean))
            .apply()
    }

    fun changePassword(
        email: String,
        oldPassword: String,
        newPassword: String,
        confirmPassword: String
    ): AuthResult {
        val accounts = loadAccounts()
        val (result, updatedAccounts) = AuthLogic.changeAccountPassword(
            existingAccounts = accounts,
            email = email,
            oldPassword = oldPassword,
            newPassword = newPassword,
            confirmPassword = confirmPassword
        )
        if (result is AuthResult.Success) {
            saveAccounts(updatedAccounts)
        }
        return result
    }

    fun deleteAccount(email: String, password: String): AuthResult {
        val clean = AuthLogic.normalizeEmail(email)
        val accounts = loadAccounts()
        val (result, remainingAccounts) = AuthLogic.deleteAccount(
            existingAccounts = accounts,
            email = clean,
            password = password
        )
        if (result is AuthResult.Success) {
            saveAccounts(remainingAccounts)
            clearAppPin(clean)
            if (AuthLogic.normalizeEmail(prefs.getString(KEY_ACTIVE_EMAIL, "").orEmpty()) == clean) {
                logout()
            }
        }
        return result
    }

    fun isDeviceLockEnabled(email: String): Boolean {
        val clean = AuthLogic.normalizeEmail(email)
        if (clean.isEmpty()) return false
        return prefs.getBoolean(deviceLockKey(clean), true)
    }

    fun setDeviceLockEnabled(email: String, enabled: Boolean) {
        val clean = AuthLogic.normalizeEmail(email)
        if (clean.isEmpty()) return
        prefs.edit().putBoolean(deviceLockKey(clean), enabled).apply()
    }

    fun clearAppPin(email: String) {
        val clean = AuthLogic.normalizeEmail(email)
        if (clean.isEmpty()) return
        prefs.edit()
            .remove(pinHashKey(clean))
            .remove(deviceLockKey(clean))
            .remove(pinFailedAttemptsKey(clean))
            .remove(pinLockoutUntilKey(clean))
            .apply()
    }

    private fun pinHashKey(normalizedEmail: String): String = "pin_hash_$normalizedEmail"

    private fun deviceLockKey(normalizedEmail: String): String = "device_lock_$normalizedEmail"

    private fun pinFailedAttemptsKey(normalizedEmail: String): String = "pin_failed_attempts_$normalizedEmail"

    private fun pinLockoutUntilKey(normalizedEmail: String): String = "pin_lockout_until_$normalizedEmail"

    private fun saveActiveSession(session: UserSession) {
        prefs.edit()
            .putBoolean(KEY_IS_LOGGED_IN, true)
            .putString(KEY_ACTIVE_NAME, session.name)
            .putString(KEY_ACTIVE_EMAIL, session.email)
            .putString(KEY_ACTIVE_AVATAR, session.avatarEmoji)
            .apply()
    }

    private fun loadAccounts(): List<StoredAccount> {
        val raw = prefs.getString(KEY_ACCOUNTS_JSON, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    add(
                        StoredAccount(
                            name = obj.optString("name"),
                            email = obj.optString("email"),
                            passwordHash = obj.optString("passwordHash"),
                            avatarEmoji = obj.optString("avatarEmoji", UserSession.DEFAULT_AVATAR_EMOJI)
                                .ifBlank { UserSession.DEFAULT_AVATAR_EMOJI }
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun saveAccounts(accounts: List<StoredAccount>) {
        val array = JSONArray()
        accounts.forEach { acc ->
            array.put(
                JSONObject().apply {
                    put("name", acc.name)
                    put("email", acc.email)
                    put("passwordHash", acc.passwordHash)
                    put("avatarEmoji", acc.avatarEmoji)
                }
            )
        }
        prefs.edit().putString(KEY_ACCOUNTS_JSON, array.toString()).apply()
    }

    private companion object {
        const val PREFS_NAME = "jejakrp_auth_prefs"
        const val KEY_IS_LOGGED_IN = "is_logged_in"
        const val KEY_ACTIVE_NAME = "active_user_name"
        const val KEY_ACTIVE_EMAIL = "active_user_email"
        const val KEY_ACTIVE_AVATAR = "active_user_avatar"
        const val KEY_ACCOUNTS_JSON = "registered_accounts_json"
    }
}
