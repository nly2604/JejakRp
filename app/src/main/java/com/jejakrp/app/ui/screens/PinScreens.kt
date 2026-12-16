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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Backspace
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jejakrp.app.data.auth.AuthLogic
import com.jejakrp.app.data.auth.PinCheckResult
import com.jejakrp.app.data.auth.rememberFingerprintUnlockLauncher
import kotlinx.coroutines.delay
import com.jejakrp.app.ui.components.JejakRpCard
import com.jejakrp.app.ui.components.JejakRpOutlinedButton
import com.jejakrp.app.ui.components.JejakRpTopBar
import com.jejakrp.app.ui.theme.InkBlack
import com.jejakrp.app.ui.theme.InkVariant
import com.jejakrp.app.ui.theme.OutlineVariant
import com.jejakrp.app.ui.theme.PastelButter
import com.jejakrp.app.ui.theme.PastelLavender
import com.jejakrp.app.ui.theme.PastelMint
import com.jejakrp.app.ui.theme.PastelPeach
import com.jejakrp.app.ui.theme.PrimaryPink
import com.jejakrp.app.ui.theme.PrimaryPinkLight
import com.jejakrp.app.ui.theme.PrimaryPlum
import com.jejakrp.app.ui.theme.SecondarySky
import com.jejakrp.app.ui.theme.SurfaceCream
import com.jejakrp.app.ui.theme.SurfaceWhite
import com.jejakrp.app.ui.theme.isBoldUiStyle
import com.jejakrp.app.ui.theme.neoBrutalShadow

@Composable
fun PinLockScreen(
    userName: String,
    fingerprintAvailable: Boolean,
    initialLockoutSeconds: Long = 0L,
    onVerifyPin: (String) -> PinCheckResult,
    onUnlockSuccess: () -> Unit,
    onForgotPinLogout: () -> Unit
) {
    var pin by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var lockoutSeconds by remember { mutableLongStateOf(initialLockoutSeconds.coerceAtLeast(0L)) }
    val latestUnlockSuccess by rememberUpdatedState(onUnlockSuccess)

    val launchFingerprintUnlock = rememberFingerprintUnlockLauncher(
        onSuccess = { latestUnlockSuccess() },
        onError = { msg -> errorMessage = msg }
    )

    LaunchedEffect(fingerprintAvailable) {
        if (fingerprintAvailable) {
            launchFingerprintUnlock()
        }
    }

    LaunchedEffect(lockoutSeconds) {
        if (lockoutSeconds > 0L) {
            delay(1_000L)
            lockoutSeconds = (lockoutSeconds - 1L).coerceAtLeast(0L)
        }
    }

    val displayError = if (lockoutSeconds > 0L) {
        "Terlalu banyak percobaan PIN salah. Tunggu $lockoutSeconds detik."
    } else {
        errorMessage
    }

    val cleanName = userName.trim().ifBlank { "Kamu" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceCream)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 28.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "JejakRp.",
                style = MaterialTheme.typography.displaySmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-0.5).sp
                ),
                color = PrimaryPlum,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = if (fingerprintAvailable) {
                    "Halo, $cleanName! Masukkan PIN atau sidik jari :)"
                } else {
                    "Halo, $cleanName! Masukkan PIN untuk buka :)"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = InkVariant,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(10.dp))

            AuthCoinHero(
                coverEyes = pin.isNotEmpty(),
                showBubble = pin.isEmpty(),
                bubbleText = "Hai!"
            )

            Spacer(modifier = Modifier.height(10.dp))

            PinDotsRow(filledCount = pin.length)

            if (displayError != null) {
                Spacer(modifier = Modifier.height(12.dp))
                AuthErrorBanner(message = displayError)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        PinNumericKeypad(
            showFingerprintButton = fingerprintAvailable,
            digitsEnabled = lockoutSeconds <= 0L,
            onDigitClick = { digit ->
                if (lockoutSeconds <= 0L && pin.length < 6) {
                    errorMessage = null
                    val nextPin = pin + digit
                    if (nextPin.length == 6) {
                        when (val result = onVerifyPin(nextPin)) {
                            PinCheckResult.Success -> {
                                pin = nextPin
                                onUnlockSuccess()
                            }
                            is PinCheckResult.Wrong -> {
                                pin = ""
                                errorMessage = "PIN salah. Sisa ${result.remainingAttempts} percobaan sebelum jeda 1 menit."
                            }
                            is PinCheckResult.Locked -> {
                                pin = ""
                                lockoutSeconds = result.remainingSeconds.coerceAtLeast(1L)
                                errorMessage = null
                            }
                        }
                    } else {
                        pin = nextPin
                    }
                }
            },
            onBackspaceClick = {
                if (lockoutSeconds <= 0L && pin.isNotEmpty()) {
                    pin = pin.dropLast(1)
                    errorMessage = null
                }
            },
            onFingerprintClick = {
                errorMessage = null
                launchFingerprintUnlock()
            }
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(vertical = 4.dp)
        ) {
            Text(
                text = "Lupa PIN? ",
                style = MaterialTheme.typography.bodySmall,
                color = InkVariant
            )
            Text(
                text = "Keluar & masuk pakai Nama Pengguna",
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                color = PrimaryPlum,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onForgotPinLogout() }
                    .padding(horizontal = 4.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
fun PinSetupScreen(
    isUpdateMode: Boolean,
    allowSkip: Boolean,
    initialLockoutSeconds: Long = 0L,
    onVerifyOldPin: (String) -> PinCheckResult = { PinCheckResult.Success },
    onBackClick: () -> Unit,
    onSkipClick: () -> Unit,
    onSavePin: (pin: String) -> Unit
) {
    val isBold = isBoldUiStyle()
    var oldPinVerified by remember(isUpdateMode) { mutableStateOf(!isUpdateMode) }
    var firstPin by remember { mutableStateOf<String?>(null) }
    var currentInput by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var lockoutSeconds by remember(isUpdateMode) { mutableLongStateOf(initialLockoutSeconds.coerceAtLeast(0L)) }

    LaunchedEffect(lockoutSeconds) {
        if (lockoutSeconds > 0L) {
            delay(1_000L)
            lockoutSeconds = (lockoutSeconds - 1L).coerceAtLeast(0L)
        }
    }

    val isConfirmStep = oldPinVerified && firstPin != null
    val displayError = if (!oldPinVerified && lockoutSeconds > 0L) {
        "Terlalu banyak percobaan PIN salah. Tunggu $lockoutSeconds detik."
    } else {
        errorMessage
    }

    Scaffold(
        containerColor = SurfaceCream,
        topBar = {
            Box(modifier = Modifier.statusBarsPadding()) {
                JejakRpTopBar(
                    title = if (isUpdateMode) "Ubah PIN Aplikasi" else "Pasang Kunci PIN",
                    showBackButton = !allowSkip,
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
                .padding(horizontal = 24.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                JejakRpCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = when {
                        isBold -> SurfaceWhite
                        !oldPinVerified -> PrimaryPinkLight
                        isConfirmStep -> PastelButter
                        else -> SecondarySky.copy(alpha = 0.45f)
                    },
                    borderColor = OutlineVariant,
                    cornerRadius = 20.dp,
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Text(
                        text = when {
                            !oldPinVerified -> "Verifikasi PIN Lama 🔐"
                            isConfirmStep -> if (isUpdateMode) "2. Ulangi 6 Digit PIN Baru ✨" else "2. Ulangi 6 Digit PIN ✨"
                            else -> if (isUpdateMode) "1. Buat 6 Digit PIN Baru 🔐" else "1. Buat 6 Digit PIN Aplikasi 🔐"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = if (isBold) InkBlack else PrimaryPlum
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = when {
                            !oldPinVerified -> "Masukkan 6 digit PIN aplikasi saat ini terlebih dahulu untuk memastikan Anda pemilik akun."
                            isConfirmStep -> "Ketik ulang PIN yang barusan kamu buat untuk memastikan cocok."
                            else -> "PIN ini khusus mengunci JejakRp agar catatan keuanganmu tetap privat."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isBold) InkBlack.copy(alpha = 0.78f) else InkVariant
                    )
                }

                PinDotsRow(filledCount = currentInput.length)

                if (displayError != null) {
                    AuthErrorBanner(message = displayError)
                }
            }

            PinNumericKeypad(
                showFingerprintButton = false,
                digitsEnabled = oldPinVerified || lockoutSeconds <= 0L,
                onDigitClick = { digit ->
                    if ((oldPinVerified || lockoutSeconds <= 0L) && currentInput.length < 6) {
                        errorMessage = null
                        val next = currentInput + digit
                        if (next.length == 6) {
                            if (!oldPinVerified) {
                                when (val result = onVerifyOldPin(next)) {
                                    PinCheckResult.Success -> {
                                        oldPinVerified = true
                                        currentInput = ""
                                        errorMessage = null
                                    }
                                    is PinCheckResult.Wrong -> {
                                        currentInput = ""
                                        errorMessage = "PIN lama salah. Sisa ${result.remainingAttempts} percobaan sebelum jeda 1 menit."
                                    }
                                    is PinCheckResult.Locked -> {
                                        currentInput = ""
                                        lockoutSeconds = result.remainingSeconds.coerceAtLeast(1L)
                                        errorMessage = null
                                    }
                                }
                            } else {
                                val savedFirst = firstPin
                                if (savedFirst == null) {
                                    if (AuthLogic.isWeakPin(next)) {
                                        currentInput = ""
                                        errorMessage = "PIN terlalu lemah. Hindari angka sama semua atau berurutan (mis. 123456)."
                                    } else {
                                        firstPin = next
                                        currentInput = ""
                                    }
                                } else {
                                    val err = AuthLogic.validatePinSetup(savedFirst, next)
                                    if (err == null) {
                                        onSavePin(next)
                                    } else {
                                        firstPin = null
                                        currentInput = ""
                                        errorMessage = err
                                    }
                                }
                            }
                        } else {
                            currentInput = next
                        }
                    }
                },
                onBackspaceClick = {
                    if ((oldPinVerified || lockoutSeconds <= 0L) && currentInput.isNotEmpty()) {
                        currentInput = currentInput.dropLast(1)
                        errorMessage = null
                    }
                },
                onFingerprintClick = {}
            )

            if (allowSkip) {
                JejakRpOutlinedButton(
                    text = "Lewati Dulu",
                    onClick = onSkipClick,
                    modifier = Modifier.fillMaxWidth(),
                    shadowOffset = 3.dp
                )
            } else {
                Spacer(modifier = Modifier.height(6.dp))
            }
        }
    }
}

@Composable
private fun PinDotsRow(filledCount: Int) {
    val isBold = isBoldUiStyle()
    val dotColors = remember {
        listOf(
            PrimaryPink,
            PastelButter,
            PastelMint,
            SecondarySky,
            PastelLavender,
            PastelPeach
        )
    }
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (i in 0 until 6) {
            val filled = i < filledCount
            Surface(
                modifier = Modifier.size(34.dp),
                shape = CircleShape,
                color = if (filled) dotColors[i % dotColors.size] else SurfaceWhite,
                border = BorderStroke(
                    width = if (isBold) 2.dp else 1.5.dp,
                    color = when {
                        isBold -> InkBlack
                        filled -> PrimaryPlum
                        else -> PrimaryPlum.copy(alpha = 0.28f)
                    }
                )
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (filled) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .background(if (isBold) InkBlack else PrimaryPlum, CircleShape)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PinNumericKeypad(
    showFingerprintButton: Boolean,
    digitsEnabled: Boolean = true,
    onDigitClick: (String) -> Unit,
    onBackspaceClick: () -> Unit,
    onFingerprintClick: () -> Unit
) {
    val isBold = isBoldUiStyle()
    val rows = remember {
        listOf(
            listOf("1", "2", "3"),
            listOf("4", "5", "6"),
            listOf("7", "8", "9")
        )
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        rows.forEach { rowDigits ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                rowDigits.forEach { digit ->
                    PinKeyButton(
                        label = digit,
                        containerColor = SurfaceWhite,
                        enabled = digitsEnabled,
                        modifier = Modifier.weight(1f),
                        onClick = { onDigitClick(digit) }
                    )
                }
            }
        }

        // Baris terakhir: Sidik Jari (opsional), 0, Hapus
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (showFingerprintButton) {
                PinIconKeyButton(
                    containerColor = PastelMint,
                    modifier = Modifier.weight(1f),
                    onClick = onFingerprintClick
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Fingerprint,
                        contentDescription = "Buka Pakai Sidik Jari",
                        tint = if (isBold) InkBlack else PrimaryPlum,
                        modifier = Modifier.size(26.dp)
                    )
                }
            } else {
                Spacer(modifier = Modifier.weight(1f))
            }

            PinKeyButton(
                label = "0",
                containerColor = SurfaceWhite,
                enabled = digitsEnabled,
                modifier = Modifier.weight(1f),
                onClick = { onDigitClick("0") }
            )

            PinIconKeyButton(
                containerColor = PastelButter,
                enabled = digitsEnabled,
                modifier = Modifier.weight(1f),
                onClick = onBackspaceClick
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.Backspace,
                    contentDescription = "Hapus",
                    tint = when {
                        isBold && digitsEnabled -> InkBlack
                        isBold -> InkBlack.copy(alpha = 0.4f)
                        digitsEnabled -> PrimaryPlum
                        else -> PrimaryPlum.copy(alpha = 0.4f)
                    },
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
private fun PinKeyButton(
    label: String,
    containerColor: Color,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val isBold = isBoldUiStyle()
    val shape = RoundedCornerShape(20.dp)
    Box(
        modifier = modifier.then(
            if (isBold) Modifier.neoBrutalShadow(2.5.dp, cornerRadius = 20.dp) else Modifier
        ),
        propagateMinConstraints = true
    ) {
        Surface(
            modifier = Modifier
                .height(54.dp)
                .clip(shape)
                .clickable(enabled = enabled, onClick = onClick),
            shape = shape,
            color = if (enabled) containerColor else containerColor.copy(alpha = 0.6f),
            border = BorderStroke(
                width = if (isBold) 1.8.dp else 1.2.dp,
                color = when {
                    isBold && enabled -> InkBlack
                    isBold -> InkBlack.copy(alpha = 0.35f)
                    enabled -> PrimaryPlum.copy(alpha = 0.22f)
                    else -> PrimaryPlum.copy(alpha = 0.1f)
                }
            )
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = label,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = when {
                        isBold && enabled -> InkBlack
                        isBold -> InkBlack.copy(alpha = 0.4f)
                        enabled -> PrimaryPlum
                        else -> PrimaryPlum.copy(alpha = 0.4f)
                    }
                )
            }
        }
    }
}

@Composable
private fun PinIconKeyButton(
    containerColor: Color,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    val isBold = isBoldUiStyle()
    val shape = RoundedCornerShape(20.dp)
    Box(
        modifier = modifier.then(
            if (isBold) Modifier.neoBrutalShadow(2.5.dp, cornerRadius = 20.dp) else Modifier
        ),
        propagateMinConstraints = true
    ) {
        Surface(
            modifier = Modifier
                .height(54.dp)
                .clip(shape)
                .clickable(enabled = enabled, onClick = onClick),
            shape = shape,
            color = when {
                isBold && enabled -> containerColor
                isBold -> containerColor.copy(alpha = 0.55f)
                enabled -> containerColor.copy(alpha = 0.78f)
                else -> containerColor.copy(alpha = 0.4f)
            },
            border = BorderStroke(
                width = if (isBold) 1.8.dp else 1.2.dp,
                color = when {
                    isBold && enabled -> InkBlack
                    isBold -> InkBlack.copy(alpha = 0.35f)
                    enabled -> PrimaryPlum.copy(alpha = 0.22f)
                    else -> PrimaryPlum.copy(alpha = 0.1f)
                }
            )
        ) {
            Box(contentAlignment = Alignment.Center) {
                content()
            }
        }
    }
}
