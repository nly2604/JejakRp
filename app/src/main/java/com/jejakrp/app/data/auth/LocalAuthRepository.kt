package com.jejakrp.app.data.auth

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest

data class UserSession(
    val name: String,
    val email: String
)

data class StoredAccount(
    val name: String,
    val email: String,
    val passwordHash: String
)

sealed interface AuthResult {
    data class Success(val session: UserSession) : AuthResult
    data class Error(val message: String) : AuthResult
}

/**
 * Validasi dan logika autentikasi lokal murni agar mudah diuji di unit test.
 */
object AuthLogic {
    private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    fun normalizeEmail(email: String): String = email.trim().lowercase()

    fun isValidEmail(email: String): Boolean = EMAIL_REGEX.matches(email.trim())

    fun isValidPin(pin: String): Boolean = pin.length == 6 && pin.all { it.isDigit() }

    fun hashPassword(password: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val bytes = digest.digest(password.toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }

    fun validatePinSetup(pin: String, confirmPin: String): String? {
        if (!isValidPin(pin)) return "PIN harus terdiri dari 6 angka."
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

        if (account.passwordHash != hashPassword(password)) {
            return AuthResult.Error("Kata sandi salah. Silakan coba lagi.")
        }
        return AuthResult.Success(UserSession(name = account.name, email = account.email))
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
        return AuthResult.Success(UserSession(name = target.name, email = target.email)) to updatedList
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
        if (name.isEmpty() || email.isEmpty()) return null
        return UserSession(name = name, email = email)
    }

    fun hasRegisteredAccount(): Boolean = loadAccounts().isNotEmpty()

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
        return true
    }

    fun verifyAppPin(email: String, pin: String): Boolean {
        val clean = AuthLogic.normalizeEmail(email)
        val storedHash = prefs.getString(pinHashKey(clean), null) ?: return false
        return AuthLogic.isValidPin(pin) && storedHash == AuthLogic.hashPassword(pin)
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
            .apply()
    }

    private fun pinHashKey(normalizedEmail: String): String = "pin_hash_$normalizedEmail"

    private fun deviceLockKey(normalizedEmail: String): String = "device_lock_$normalizedEmail"

    private fun saveActiveSession(session: UserSession) {
        prefs.edit()
            .putBoolean(KEY_IS_LOGGED_IN, true)
            .putString(KEY_ACTIVE_NAME, session.name)
            .putString(KEY_ACTIVE_EMAIL, session.email)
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
                            passwordHash = obj.optString("passwordHash")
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
        const val KEY_ACCOUNTS_JSON = "registered_accounts_json"
    }
}
