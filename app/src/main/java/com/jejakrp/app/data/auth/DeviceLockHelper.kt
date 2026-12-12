package com.jejakrp.app.data.auth

import android.content.Context
import android.content.pm.PackageManager
import android.hardware.biometrics.BiometricManager
import android.hardware.biometrics.BiometricPrompt
import android.os.Build
import android.os.CancellationSignal
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

object DeviceLockHelper {
    @Suppress("DEPRECATION")
    fun isFingerprintAvailable(context: Context): Boolean {
        return when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.R -> {
                val bm = context.getSystemService(BiometricManager::class.java)
                bm?.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG) ==
                    BiometricManager.BIOMETRIC_SUCCESS
            }
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q -> {
                val bm = context.getSystemService(BiometricManager::class.java)
                bm?.canAuthenticate() == BiometricManager.BIOMETRIC_SUCCESS
            }
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.P -> {
                context.packageManager.hasSystemFeature(PackageManager.FEATURE_FINGERPRINT)
            }
            else -> false
        }
    }
}

@Composable
fun rememberFingerprintUnlockLauncher(
    onSuccess: () -> Unit,
    onError: (String) -> Unit
): () -> Unit {
    val context = LocalContext.current

    return remember(context, onSuccess, onError) {
        {
            if (!DeviceLockHelper.isFingerprintAvailable(context)) {
                onError("Sidik jari belum tersedia atau belum didaftarkan. Gunakan PIN aplikasi.")
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                try {
                    val builder = BiometricPrompt.Builder(context)
                        .setTitle("Buka Kunci JejakRp")
                        .setSubtitle("Tempelkan sidik jari untuk membuka aplikasi")
                        .setNegativeButton("Pakai PIN", context.mainExecutor) { _, _ ->
                            // Pengguna memilih memasukkan 6 digit PIN aplikasi
                        }

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                        builder.setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_STRONG)
                    }

                    val prompt = builder.build()
                    val signal = CancellationSignal()
                    prompt.authenticate(
                        signal,
                        context.mainExecutor,
                        object : BiometricPrompt.AuthenticationCallback() {
                            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult?) {
                                onSuccess()
                            }

                            override fun onAuthenticationError(errorCode: Int, errString: CharSequence?) {
                                if (errorCode != BiometricPrompt.BIOMETRIC_ERROR_USER_CANCELED &&
                                    errorCode != BiometricPrompt.BIOMETRIC_ERROR_CANCELED
                                ) {
                                    onError(errString?.toString().orEmpty().ifBlank {
                                        "Verifikasi sidik jari gagal. Gunakan PIN aplikasi."
                                    })
                                }
                            }
                        }
                    )
                } catch (_: Exception) {
                    onError("Sidik jari tidak dapat dibuka. Gunakan PIN aplikasi.")
                }
            } else {
                onError("Sidik jari memerlukan Android 9 ke atas. Gunakan PIN aplikasi.")
            }
        }
    }
}
