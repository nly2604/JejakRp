package com.jejakrp.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jejakrp.app.data.auth.AuthLogic
import com.jejakrp.app.data.auth.PinCheckResult
import com.jejakrp.app.data.auth.rememberFingerprintUnlockLauncher
import com.jejakrp.app.ui.components.JejakRpCard
import com.jejakrp.app.ui.components.JejakRpOutlinedButton
import com.jejakrp.app.ui.components.JejakRpTextField
import com.jejakrp.app.ui.theme.ErrorRed
import com.jejakrp.app.ui.theme.InkBlack
import com.jejakrp.app.ui.theme.InkVariant
import com.jejakrp.app.ui.theme.OnSecondarySkyDark
import com.jejakrp.app.ui.theme.OutlineVariant
import com.jejakrp.app.ui.theme.PrimaryPlum
import com.jejakrp.app.ui.theme.SecondarySkyLight
import com.jejakrp.app.ui.theme.SurfaceCream
import com.jejakrp.app.ui.theme.SurfaceWhite
import com.jejakrp.app.ui.theme.isBoldUiStyle
import com.jejakrp.app.ui.theme.neoBrutalShadow
import kotlinx.coroutines.delay

@Composable
fun ForgotPasswordScreen(
    deviceLockSupported: Boolean,
    isUsernameRegistered: (String) -> Boolean,
    hasAppPinForUsername: (String) -> Boolean,
    getPinLockoutRemainingSeconds: (String) -> Long,
    onVerifyAppPinForUsername: (username: String, pin: String) -> PinCheckResult,
    onBackClick: () -> Unit,
    onResetPasswordSubmit: (username: String, newPassword: String, confirmPassword: String) -> String?
) {
    var username by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var newPassVisible by remember { mutableStateOf(false) }
    var confirmPassVisible by remember { mutableStateOf(false) }
    var newPasswordFocused by remember { mutableStateOf(false) }
    var confirmPasswordFocused by remember { mutableStateOf(false) }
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
            val err = onResetPasswordSubmit(username, newPassword, confirmPassword)
            if (err == null) {
                resetSuccess = true
            } else {
                errorMessage = err
            }
        },
        onError = { msg -> errorMessage = msg }
    )

    val isCoveringEyes = (newPasswordFocused && !newPassVisible) ||
        (confirmPasswordFocused && !confirmPassVisible)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceCream)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 28.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val isBold = isBoldUiStyle()
            Surface(
                modifier = Modifier
                    .size(38.dp)
                    .then(if (isBold) Modifier.neoBrutalShadow(2.dp, isPill = true) else Modifier)
                    .clip(CircleShape)
                    .clickable(onClick = onBackClick),
                shape = CircleShape,
                color = SurfaceWhite,
                border = BorderStroke(
                    width = if (isBold) 1.8.dp else 1.dp,
                    color = if (isBold) InkBlack else OutlineVariant
                )
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = "Kembali",
                        tint = if (isBold) InkBlack else PrimaryPlum,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "JejakRp.",
            style = MaterialTheme.typography.displaySmall.copy(
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-0.5).sp
            ),
            color = PrimaryPlum,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Atur ulang kata sandi :)",
            style = MaterialTheme.typography.bodyMedium,
            color = InkVariant,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(10.dp))

        AuthCoinHero(
            coverEyes = isCoveringEyes,
            showBubble = !isCoveringEyes,
            bubbleText = if (resetSuccess) "Sip!" else "Hai!"
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (resetSuccess) {
            JejakRpCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = SecondarySkyLight,
                borderColor = OutlineVariant,
                contentPadding = PaddingValues(18.dp)
            ) {
                Text(
                    text = "✅ Kata Sandi Diperbarui!",
                    style = MaterialTheme.typography.titleMedium,
                    color = OnSecondarySkyDark
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Kata sandi untuk ${username.trim()} berhasil diubah. Silakan masuk kembali menggunakan kata sandi baru.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = OnSecondarySkyDark
                )
                Spacer(modifier = Modifier.height(16.dp))
                AuthPrimaryPillButton(
                    text = "KEMBALI MASUK",
                    containerColor = PrimaryPlum,
                    contentColor = SurfaceWhite,
                    onClick = onBackClick
                )
            }
        } else {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AuthPillTextField(
                    value = username,
                    onValueChange = {
                        username = it
                        errorMessage = null
                    },
                    placeholder = "Nama pengguna terdaftar",
                    leadingEmoji = "👤",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text)
                )

                AuthPillTextField(
                    value = newPassword,
                    onValueChange = {
                        newPassword = it
                        errorMessage = null
                    },
                    placeholder = "Kata sandi baru (min. 6 karakter)",
                    leadingEmoji = "🔒",
                    onFocusChange = { newPasswordFocused = it },
                    visualTransformation = if (newPassVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    trailingIcon = {
                        IconButton(
                            onClick = { newPassVisible = !newPassVisible },
                            modifier = Modifier.size(30.dp)
                        ) {
                            Icon(
                                imageVector = if (newPassVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                contentDescription = if (newPassVisible) "Sembunyikan kata sandi" else "Tampilkan kata sandi",
                                tint = InkVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                )

                AuthPillTextField(
                    value = confirmPassword,
                    onValueChange = {
                        confirmPassword = it
                        errorMessage = null
                    },
                    placeholder = "Ulangi kata sandi baru",
                    leadingEmoji = "🔑",
                    onFocusChange = { confirmPasswordFocused = it },
                    visualTransformation = if (confirmPassVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    trailingIcon = {
                        IconButton(
                            onClick = { confirmPassVisible = !confirmPassVisible },
                            modifier = Modifier.size(30.dp)
                        ) {
                            Icon(
                                imageVector = if (confirmPassVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                contentDescription = if (confirmPassVisible) "Sembunyikan kata sandi" else "Tampilkan kata sandi",
                                tint = InkVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                )
            }

            if (errorMessage != null) {
                Spacer(modifier = Modifier.height(12.dp))
                AuthErrorBanner(message = errorMessage.orEmpty())
            }

            Spacer(modifier = Modifier.height(18.dp))

            AuthPrimaryPillButton(
                text = "SIMPAN KATA SANDI",
                containerColor = PrimaryPlum,
                contentColor = SurfaceWhite,
                onClick = {
                    val cleanUsername = AuthLogic.normalizeUsername(username)
                    when {
                        !AuthLogic.isValidUsername(username) -> {
                            errorMessage = "Nama pengguna minimal 3 karakter."
                        }
                        !isUsernameRegistered(cleanUsername) -> {
                            errorMessage = "Nama pengguna belum terdaftar di perangkat ini."
                        }
                        newPassword.length < 6 -> {
                            errorMessage = "Kata sandi baru minimal 6 karakter."
                        }
                        newPassword != confirmPassword -> {
                            errorMessage = "Konfirmasi kata sandi tidak cocok."
                        }
                        hasAppPinForUsername(cleanUsername) -> {
                            pinInput = ""
                            pinDialogError = null
                            pinLockoutSeconds = getPinLockoutRemainingSeconds(cleanUsername)
                            showPinVerifyDialog = true
                        }
                        deviceLockSupported -> {
                            launchFingerprintUnlock()
                        }
                        else -> {
                            val err = onResetPasswordSubmit(username, newPassword, confirmPassword)
                            if (err == null) {
                                resetSuccess = true
                            } else {
                                errorMessage = err
                            }
                        }
                    }
                }
            )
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
                            when (val result = onVerifyAppPinForUsername(username, pinInput)) {
                                PinCheckResult.Success -> {
                                    showPinVerifyDialog = false
                                    val err = onResetPasswordSubmit(username, newPassword, confirmPassword)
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
