package com.jejakrp.app.data.auth

import android.app.Activity
import android.app.KeyguardManager
import android.content.Context
import android.content.Intent
import android.hardware.biometrics.BiometricManager
import android.hardware.biometrics.BiometricPrompt
import android.os.Build
import android.os.CancellationSignal
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

object DeviceLockHelper {
    fun isDeviceLockAvailable(context: Context): Boolean {
        val keyguardManager = context.getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
        return keyguardManager?.isDeviceSecure == true
    }
}

@Composable
fun rememberDeviceUnlockLauncher(
    onSuccess: () -> Unit,
    onError: (String) -> Unit
): () -> Unit {
    val context = LocalContext.current

    val confirmCredentialLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            onSuccess()
        }
    }

    return remember(context, onSuccess, onError) {
        {
            if (!DeviceLockHelper.isDeviceLockAvailable(context)) {
                onError("Kunci layar HP belum diaktifkan di pengaturan perangkat.")
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                try {
                    val builder = BiometricPrompt.Builder(context)
                        .setTitle("Buka Kunci JejakRp")
                        .setSubtitle("Gunakan sidik jari, wajah, atau PIN/pola HP")

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                        builder.setAllowedAuthenticators(
                            BiometricManager.Authenticators.BIOMETRIC_STRONG or
                                BiometricManager.Authenticators.BIOMETRIC_WEAK or
                                BiometricManager.Authenticators.DEVICE_CREDENTIAL
                        )
                    } else {
                        @Suppress("DEPRECATION")
                        builder.setDeviceCredentialAllowed(true)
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
                                        "Verifikasi kunci HP gagal. Gunakan PIN aplikasi."
                                    })
                                }
                            }
                        }
                    )
                } catch (_: Exception) {
                    launchKeyguardFallback(context, confirmCredentialLauncher::launch, onError)
                }
            } else {
                launchKeyguardFallback(context, confirmCredentialLauncher::launch, onError)
            }
        }
    }
}

@Suppress("DEPRECATION")
private fun launchKeyguardFallback(
    context: Context,
    launchIntent: (Intent) -> Unit,
    onError: (String) -> Unit
) {
    val keyguardManager = context.getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
    val intent = keyguardManager?.createConfirmDeviceCredentialIntent(
        "Buka Kunci JejakRp",
        "Masukkan PIN, pola, atau sandi HP kamu"
    )
    if (intent != null) {
        launchIntent(intent)
    } else {
        onError("Kunci perangkat tidak tersedia. Gunakan PIN aplikasi.")
    }
}
