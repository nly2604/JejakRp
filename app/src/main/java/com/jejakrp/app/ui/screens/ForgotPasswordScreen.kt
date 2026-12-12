package com.jejakrp.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jejakrp.app.data.auth.AuthLogic
import com.jejakrp.app.data.auth.PinCheckResult
import com.jejakrp.app.data.auth.rememberFingerprintUnlockLauncher
import kotlinx.coroutines.delay
import com.jejakrp.app.ui.components.JejakRpButton
import com.jejakrp.app.ui.components.JejakRpCard
import com.jejakrp.app.ui.components.JejakRpOutlinedButton
import com.jejakrp.app.ui.components.JejakRpTextField
import com.jejakrp.app.ui.components.JejakRpTopBar
import com.jejakrp.app.ui.theme.ErrorCoral
import com.jejakrp.app.ui.theme.ErrorRed
import com.jejakrp.app.ui.theme.InkBlack
import com.jejakrp.app.ui.theme.InkVariant
import com.jejakrp.app.ui.theme.OnSecondarySkyDark
import com.jejakrp.app.ui.theme.PrimaryPinkLight
import com.jejakrp.app.ui.theme.PrimaryPlum
import com.jejakrp.app.ui.theme.SecondarySkyLight
import com.jejakrp.app.ui.theme.SurfaceCream
import com.jejakrp.app.ui.theme.SurfaceWhite

@Composable
fun ForgotPasswordScreen(
    deviceLockSupported: Boolean,
    isEmailRegistered: (String) -> Boolean,
    hasAppPinForEmail: (String) -> Boolean,
    getPinLockoutRemainingSeconds: (String) -> Long,
    onVerifyAppPinForEmail: (email: String, pin: String) -> PinCheckResult,
    onBackClick: () -> Unit,
    onResetPasswordSubmit: (email: String, newPassword: String, confirmPassword: String) -> String?
) {
    var email by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var newPassVisible by remember { mutableStateOf(false) }
    var confirmPassVisible by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var resetSuccess by remember { mutableStateOf(false) }
    var showPinVerifyDialog by remember { mutableStateOf(false) }
    var pinInput by remember { mutableStateOf("") }
    var pinDialogError by remember { mutableStateOf<String?>(null) }
    var pinLockoutSeconds by remember { mutableLongStateOf(0L) }

    LaunchedEffect(pinLockoutSeconds) {
        if (pinLockoutSeconds > 0L) {
            delay(1_000L)
            pinLockoutSeconds = (pinLockoutSeconds - 1L).coerceAtLeast(0L)
        }
    }

    val launchFingerprintUnlock = rememberFingerprintUnlockLauncher(
        onSuccess = {
            val err = onResetPasswordSubmit(email, newPassword, confirmPassword)
            if (err == null) {
                resetSuccess = true
            } else {
                errorMessage = err
            }
        },
        onError = { msg -> errorMessage = msg }
    )

    Scaffold(
        containerColor = SurfaceCream,
        topBar = {
            Box(modifier = Modifier.statusBarsPadding()) {
                JejakRpTopBar(
                    title = "Reset Kata Sandi",
                    showBackButton = true,
                    onBackClick = onBackClick
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(SurfaceCream)
                .padding(innerPadding)
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            JejakRpCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = PrimaryPinkLight,
                shadowOffset = 4.dp,
                contentPadding = PaddingValues(18.dp)
            ) {
                Text(
                    text = "Atur Ulang Kata Sandi 🔐",
                    style = MaterialTheme.typography.headlineSmall,
                    color = InkBlack
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Masukkan email akunmu yang sudah terdaftar beserta kata sandi baru.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkVariant
                )
            }

            if (resetSuccess) {
                JejakRpCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = SecondarySkyLight,
                    shadowOffset = 4.dp,
                    contentPadding = PaddingValues(18.dp)
                ) {
                    Text(
                        text = "✅ Kata Sandi Diperbarui!",
                        style = MaterialTheme.typography.titleMedium,
                        color = OnSecondarySkyDark
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Kata sandi untuk $email berhasil diubah. Silakan masuk kembali menggunakan kata sandi baru.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = OnSecondarySkyDark
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    JejakRpOutlinedButton(
                        text = "Kembali ke Halaman Masuk",
                        onClick = onBackClick,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            } else {
                JejakRpCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = SurfaceWhite,
                    shadowOffset = 4.dp,
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Text(
                        text = "Email Terdaftar",
                        style = MaterialTheme.typography.labelMedium,
                        color = InkBlack
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    JejakRpTextField(
                        value = email,
                        onValueChange = {
                            email = it
                            errorMessage = null
                        },
                        placeholder = "nama@email.com",
                        leadingIcon = { Text(text = "✉️", fontSize = 15.sp) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Kata Sandi Baru",
                        style = MaterialTheme.typography.labelMedium,
                        color = InkBlack
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    JejakRpTextField(
                        value = newPassword,
                        onValueChange = {
                            newPassword = it
                            errorMessage = null
                        },
                        placeholder = "Minimal 6 karakter",
                        leadingIcon = { Text(text = "🔒", fontSize = 15.sp) },
                        trailingIcon = {
                            IconButton(
                                onClick = { newPassVisible = !newPassVisible },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = if (newPassVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                    contentDescription = if (newPassVisible) "Sembunyikan kata sandi" else "Tampilkan kata sandi",
                                    tint = InkVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        },
                        visualTransformation = if (newPassVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Ulangi Kata Sandi Baru",
                        style = MaterialTheme.typography.labelMedium,
                        color = InkBlack
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    JejakRpTextField(
                        value = confirmPassword,
                        onValueChange = {
                            confirmPassword = it
                            errorMessage = null
                        },
                        placeholder = "Ketik ulang kata sandi baru",
                        leadingIcon = { Text(text = "🔑", fontSize = 15.sp) },
                        trailingIcon = {
                            IconButton(
                                onClick = { confirmPassVisible = !confirmPassVisible },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = if (confirmPassVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                    contentDescription = if (confirmPassVisible) "Sembunyikan kata sandi" else "Tampilkan kata sandi",
                                    tint = InkVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        },
                        visualTransformation = if (confirmPassVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                    )

                    if (errorMessage != null) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = ErrorCoral,
                            border = BorderStroke(1.5.dp, InkBlack)
                        ) {
                            Text(
                                text = errorMessage.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = ErrorRed,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    JejakRpButton(
                        text = "Simpan Kata Sandi Baru",
                        onClick = {
                            val cleanEmail = AuthLogic.normalizeEmail(email)
                            when {
                                !AuthLogic.isValidEmail(cleanEmail) -> {
                                    errorMessage = "Masukkan alamat email yang valid."
                                }
                                !isEmailRegistered(cleanEmail) -> {
                                    errorMessage = "Email belum terdaftar di perangkat ini."
                                }
                                newPassword.length < 6 -> {
                                    errorMessage = "Kata sandi baru minimal 6 karakter."
                                }
                                newPassword != confirmPassword -> {
                                    errorMessage = "Konfirmasi kata sandi tidak cocok."
                                }
                                hasAppPinForEmail(cleanEmail) -> {
                                    pinInput = ""
                                    pinDialogError = null
                                    pinLockoutSeconds = getPinLockoutRemainingSeconds(cleanEmail)
                                    showPinVerifyDialog = true
                                }
                                deviceLockSupported -> {
                                    launchFingerprintUnlock()
                                }
                                else -> {
                                    val err = onResetPasswordSubmit(email, newPassword, confirmPassword)
                                    if (err == null) {
                                        resetSuccess = true
                                    } else {
                                        errorMessage = err
                                    }
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = PrimaryPlum,
                        contentColor = SurfaceWhite,
                        shadowOffset = 3.dp
                    )
                }
            }
        }
    }

    if (showPinVerifyDialog) {
        val activeDialogError = if (pinLockoutSeconds > 0L) {
            "Terlalu banyak percobaan PIN salah. Tunggu $pinLockoutSeconds detik."
        } else {
            pinDialogError
        }
        AlertDialog(
            onDismissRequest = { showPinVerifyDialog = false },
            containerColor = SurfaceWhite,
            title = {
                Text("Verifikasi Pemilik Akun 🔐", style = MaterialTheme.typography.titleMedium, color = InkBlack)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (deviceLockSupported) {
                            "Masukkan 6 digit PIN aplikasi atau gunakan sidik jari perangkat agar tidak terkendala meski lupa PIN."
                        } else {
                            "Masukkan 6 digit PIN aplikasi untuk mengonfirmasi reset kata sandi:"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = InkVariant
                    )
                    JejakRpTextField(
                        value = pinInput,
                        onValueChange = { txt ->
                            if (pinLockoutSeconds <= 0L) {
                                pinInput = txt.filter { it.isDigit() }.take(6)
                                pinDialogError = null
                            }
                        },
                        placeholder = "6 digit PIN",
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword)
                    )
                    if (activeDialogError != null) {
                        Text(
                            text = activeDialogError,
                            style = MaterialTheme.typography.bodySmall,
                            color = ErrorRed
                        )
                    }
                    if (deviceLockSupported) {
                        JejakRpOutlinedButton(
                            text = "👆 Verifikasi Pakai Sidik Jari",
                            onClick = {
                                showPinVerifyDialog = false
                                launchFingerprintUnlock()
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = pinLockoutSeconds <= 0L,
                    onClick = {
                        if (!AuthLogic.isValidPin(pinInput)) {
                            pinDialogError = "PIN harus 6 angka."
                        } else {
                            when (val result = onVerifyAppPinForEmail(email, pinInput)) {
                                PinCheckResult.Success -> {
                                    showPinVerifyDialog = false
                                    val err = onResetPasswordSubmit(email, newPassword, confirmPassword)
                                    if (err == null) {
                                        resetSuccess = true
                                    } else {
                                        errorMessage = err
                                    }
                                }
                                is PinCheckResult.Wrong -> {
                                    pinInput = ""
                                    pinDialogError = "PIN salah. Sisa ${result.remainingAttempts} percobaan sebelum jeda 1 menit."
                                }
                                is PinCheckResult.Locked -> {
                                    pinInput = ""
                                    pinLockoutSeconds = result.remainingSeconds.coerceAtLeast(1L)
                                    pinDialogError = null
                                }
                            }
                        }
                    }
                ) {
                    Text("Verifikasi", color = if (pinLockoutSeconds <= 0L) PrimaryPlum else InkVariant)
                }
            },
            dismissButton = {
                TextButton(onClick = { showPinVerifyDialog = false }) {
                    Text("Batal", color = InkVariant)
                }
            }
        )
    }
}
