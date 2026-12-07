package com.jejakrp.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jejakrp.app.R
import com.jejakrp.app.data.auth.AuthLogic
import com.jejakrp.app.data.auth.rememberDeviceUnlockLauncher
import com.jejakrp.app.ui.components.JejakRpCard
import com.jejakrp.app.ui.components.JejakRpOutlinedButton
import com.jejakrp.app.ui.components.JejakRpTopBar
import com.jejakrp.app.ui.theme.ErrorCoral
import com.jejakrp.app.ui.theme.ErrorRed
import com.jejakrp.app.ui.theme.InkBlack
import com.jejakrp.app.ui.theme.InkVariant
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

@Composable
fun PinLockScreen(
    userName: String,
    deviceUnlockAvailable: Boolean,
    onVerifyPin: (String) -> Boolean,
    onUnlockSuccess: () -> Unit,
    onForgotPinLogout: () -> Unit
) {
    var pin by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val latestUnlockSuccess by rememberUpdatedState(onUnlockSuccess)

    val launchDeviceUnlock = rememberDeviceUnlockLauncher(
        onSuccess = { latestUnlockSuccess() },
        onError = { msg -> errorMessage = msg }
    )

    LaunchedEffect(deviceUnlockAvailable) {
        if (deviceUnlockAvailable) {
            launchDeviceUnlock()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceCream)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            JejakRpCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = PrimaryPinkLight.copy(alpha = 0.85f),
                shadowOffset = 4.dp,
                cornerRadius = 20.dp,
                contentPadding = PaddingValues(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        modifier = Modifier.size(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(2.dp, InkBlack)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.logo_jejakrp),
                            contentDescription = "Logo JejakRp",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "JejakRp Terkunci 🔒",
                            style = MaterialTheme.typography.titleMedium,
                            color = InkBlack
                        )
                        Text(
                            text = "Halo, $userName! Masukkan 6 digit PIN aplikasi atau gunakan kunci HP.",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            PinDotsRow(filledCount = pin.length)

            if (errorMessage != null) {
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
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        }

        PinNumericKeypad(
            showDeviceUnlockButton = deviceUnlockAvailable,
            onDigitClick = { digit ->
                if (pin.length < 6) {
                    errorMessage = null
                    val nextPin = pin + digit
                    if (nextPin.length == 6) {
                        if (onVerifyPin(nextPin)) {
                            pin = nextPin
                            onUnlockSuccess()
                        } else {
                            pin = ""
                            errorMessage = "PIN salah. Silakan coba lagi."
                        }
                    } else {
                        pin = nextPin
                    }
                }
            },
            onBackspaceClick = {
                if (pin.isNotEmpty()) {
                    pin = pin.dropLast(1)
                    errorMessage = null
                }
            },
            onDeviceUnlockClick = {
                errorMessage = null
                launchDeviceUnlock()
            }
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (deviceUnlockAvailable) {
                JejakRpOutlinedButton(
                    text = "🔑 Buka Pakai Kunci HP / Sidik Jari",
                    onClick = {
                        errorMessage = null
                        launchDeviceUnlock()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shadowOffset = 3.dp
                )
            }
            Text(
                text = "Lupa PIN? Keluar & masuk ulang pakai Email",
                style = MaterialTheme.typography.labelMedium.copy(textDecoration = TextDecoration.Underline),
                color = PrimaryPlum,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onForgotPinLogout() }
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            )
        }
    }
}

@Composable
fun PinSetupScreen(
    isUpdateMode: Boolean,
    allowSkip: Boolean,
    deviceLockSupported: Boolean,
    initialDeviceUnlockEnabled: Boolean,
    onBackClick: () -> Unit,
    onSkipClick: () -> Unit,
    onSavePin: (pin: String, enableDeviceLock: Boolean) -> Unit
) {
    var firstPin by remember { mutableStateOf<String?>(null) }
    var currentInput by remember { mutableStateOf("") }
    var enableDeviceLock by remember { mutableStateOf(initialDeviceUnlockEnabled) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val isConfirmStep = firstPin != null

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
                .padding(horizontal = 20.dp, vertical = 10.dp),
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
                    containerColor = if (isConfirmStep) PastelButter else SecondarySky.copy(alpha = 0.55f),
                    shadowOffset = 4.dp,
                    cornerRadius = 18.dp,
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Text(
                        text = if (isConfirmStep) "2. Ulangi 6 Digit PIN ✨" else "1. Buat 6 Digit PIN Aplikasi 🔐",
                        style = MaterialTheme.typography.titleMedium,
                        color = InkBlack
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (isConfirmStep) {
                            "Ketik ulang PIN yang barusan kamu buat untuk memastikan cocok."
                        } else {
                            "PIN ini khusus mengunci JejakRp agar catatan keuanganmu tetap privat."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = InkVariant
                    )
                }

                PinDotsRow(filledCount = currentInput.length)

                if (errorMessage != null) {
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
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }

                if (deviceLockSupported) {
                    JejakRpCard(
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = PastelMint.copy(alpha = 0.78f),
                        shadowOffset = 3.dp,
                        cornerRadius = 14.dp,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "🔓 Izinkan Kunci HP / Sidik Jari",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = InkBlack
                                )
                                Text(
                                    text = "Buka cepat pakai sidik jari, wajah, atau PIN HP.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkVariant
                                )
                            }
                            Switch(
                                checked = enableDeviceLock,
                                onCheckedChange = { enableDeviceLock = it }
                            )
                        }
                    }
                }
            }

            PinNumericKeypad(
                showDeviceUnlockButton = false,
                onDigitClick = { digit ->
                    if (currentInput.length < 6) {
                        errorMessage = null
                        val next = currentInput + digit
                        if (next.length == 6) {
                            val savedFirst = firstPin
                            if (savedFirst == null) {
                                firstPin = next
                                currentInput = ""
                            } else {
                                val err = AuthLogic.validatePinSetup(savedFirst, next)
                                if (err == null) {
                                    onSavePin(next, enableDeviceLock && deviceLockSupported)
                                } else {
                                    firstPin = null
                                    currentInput = ""
                                    errorMessage = "PIN tidak cocok. Silakan buat ulang 6 digit PIN."
                                }
                            }
                        } else {
                            currentInput = next
                        }
                    }
                },
                onBackspaceClick = {
                    if (currentInput.isNotEmpty()) {
                        currentInput = currentInput.dropLast(1)
                        errorMessage = null
                    }
                },
                onDeviceUnlockClick = {}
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
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (i in 0 until 6) {
            val filled = i < filledCount
            Surface(
                modifier = Modifier.size(38.dp),
                shape = RoundedCornerShape(12.dp),
                color = if (filled) dotColors[i % dotColors.size] else SurfaceWhite,
                border = BorderStroke(2.dp, InkBlack)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (filled) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .background(InkBlack, CircleShape)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PinNumericKeypad(
    showDeviceUnlockButton: Boolean,
    onDigitClick: (String) -> Unit,
    onBackspaceClick: () -> Unit,
    onDeviceUnlockClick: () -> Unit
) {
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
                        modifier = Modifier.weight(1f),
                        onClick = { onDigitClick(digit) }
                    )
                }
            }
        }

        // Baris terakhir: Kunci HP (opsional), 0, Hapus
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (showDeviceUnlockButton) {
                PinIconKeyButton(
                    containerColor = PastelMint,
                    modifier = Modifier.weight(1f),
                    onClick = onDeviceUnlockClick
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Fingerprint,
                        contentDescription = "Buka Pakai Kunci HP",
                        tint = InkBlack,
                        modifier = Modifier.size(26.dp)
                    )
                }
            } else {
                Spacer(modifier = Modifier.weight(1f))
            }

            PinKeyButton(
                label = "0",
                containerColor = SurfaceWhite,
                modifier = Modifier.weight(1f),
                onClick = { onDigitClick("0") }
            )

            PinIconKeyButton(
                containerColor = PastelButter,
                modifier = Modifier.weight(1f),
                onClick = onBackspaceClick
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.Backspace,
                    contentDescription = "Hapus",
                    tint = InkBlack,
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
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(16.dp)
    Box(
        modifier = modifier
            .height(58.dp)
            .padding(end = 3.dp, bottom = 3.dp)
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = 3.dp, y = 3.dp)
                .background(InkBlack, shape)
        )
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .clip(shape)
                .clickable(onClick = onClick),
            shape = shape,
            color = containerColor,
            border = BorderStroke(2.dp, InkBlack)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = label,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = InkBlack
                )
            }
        }
    }
}

@Composable
private fun PinIconKeyButton(
    containerColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(16.dp)
    Box(
        modifier = modifier
            .height(58.dp)
            .padding(end = 3.dp, bottom = 3.dp)
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = 3.dp, y = 3.dp)
                .background(InkBlack, shape)
        )
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .clip(shape)
                .clickable(onClick = onClick),
            shape = shape,
            color = containerColor,
            border = BorderStroke(2.dp, InkBlack)
        ) {
            Box(contentAlignment = Alignment.Center) {
                content()
            }
        }
    }
}
