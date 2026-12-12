package com.jejakrp.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jejakrp.app.R
import com.jejakrp.app.ui.components.JejakRpButton
import com.jejakrp.app.ui.components.JejakRpCard
import com.jejakrp.app.ui.components.JejakRpChip
import com.jejakrp.app.ui.components.JejakRpGradientButton
import com.jejakrp.app.ui.components.JejakRpTextField
import com.jejakrp.app.ui.theme.ErrorCoral
import com.jejakrp.app.ui.theme.ErrorRed
import com.jejakrp.app.ui.theme.InkBlack
import com.jejakrp.app.ui.theme.InkVariant
import com.jejakrp.app.ui.theme.OnPrimaryPink
import com.jejakrp.app.ui.theme.OnSecondarySkyDark
import com.jejakrp.app.ui.theme.PastelButter
import com.jejakrp.app.ui.theme.PastelMint
import com.jejakrp.app.ui.theme.PrimaryPink
import com.jejakrp.app.ui.theme.PrimaryPinkDim
import com.jejakrp.app.ui.theme.PrimaryPinkLight
import com.jejakrp.app.ui.theme.PrimaryPlum
import com.jejakrp.app.ui.theme.SecondarySky
import com.jejakrp.app.ui.theme.SecondarySkyLight
import com.jejakrp.app.ui.theme.SurfaceCream
import com.jejakrp.app.ui.theme.SurfaceWhite

@Composable
fun LoginScreen(
    hasRegisteredAccount: Boolean,
    onLoginSubmit: (email: String, password: String) -> String?,
    onNavigateToRegister: () -> Unit,
    onForgotPasswordClick: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceCream)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Top Header Branding
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(modifier = Modifier.padding(end = 3.dp, bottom = 3.dp)) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .offset(x = 3.dp, y = 3.dp)
                            .background(InkBlack, RoundedCornerShape(12.dp))
                    )
                    Surface(
                        modifier = Modifier.size(46.dp),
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
                }
                Column {
                    Text(
                        text = "JejakRp",
                        style = MaterialTheme.typography.headlineMedium,
                        color = InkBlack
                    )
                    Text(
                        text = "CATAT KEUANGAN",
                        style = MaterialTheme.typography.labelSmall,
                        color = PrimaryPlum
                    )
                }
            }

            JejakRpChip(
                label = "✨ Masuk",
                selected = true,
                selectedColor = SecondarySkyLight,
                selectedTextColor = OnSecondarySkyDark,
                modifier = Modifier.rotate(-2f)
            )
        }

        // Mascot Hero Card
        JejakRpCard(
            modifier = Modifier.fillMaxWidth(),
            containerColor = PrimaryPinkLight.copy(alpha = 0.78f),
            shadowOffset = 4.dp,
            cornerRadius = 18.dp,
            contentPadding = PaddingValues(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier.size(90.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CoinMascotIllustration(modifier = Modifier.size(82.dp))
                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = 8.dp, y = (-4).dp),
                        shape = RoundedCornerShape(50),
                        color = PastelButter,
                        border = BorderStroke(1.5.dp, InkBlack)
                    ) {
                        Text(
                            text = "Hai! ✨",
                            style = MaterialTheme.typography.labelSmall,
                            color = InkBlack,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Masuk Akun 👋",
                        style = MaterialTheme.typography.headlineSmall,
                        color = InkBlack
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Masuk untuk mencatat pemasukan & pengeluaran harianmu.",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkVariant
                    )
                }
            }
        }

        if (!hasRegisteredAccount) {
            JejakRpCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = PastelButter,
                shadowOffset = 3.dp,
                cornerRadius = 14.dp,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                onClick = onNavigateToRegister
            ) {
                Text(
                    text = "Belum pernah buat akun di sini? Ketuk untuk daftar dulu ✨",
                    style = MaterialTheme.typography.labelMedium,
                    color = InkBlack
                )
            }
        }

        // Main Login Card dengan Sticker Badge miring
        Box(modifier = Modifier.fillMaxWidth()) {
            JejakRpCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp),
                containerColor = SurfaceWhite,
                shadowOffset = 4.dp,
                cornerRadius = 18.dp,
                contentPadding = PaddingValues(16.dp)
            ) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Email",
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

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Kata Sandi",
                        style = MaterialTheme.typography.labelMedium,
                        color = InkBlack
                    )
                    Text(
                        text = "Lupa?",
                        style = MaterialTheme.typography.labelSmall,
                        color = PrimaryPlum,
                        modifier = Modifier.clickable { onForgotPasswordClick() }
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                JejakRpTextField(
                    value = password,
                    onValueChange = {
                        password = it
                        errorMessage = null
                    },
                    placeholder = "Kata Sandi",
                    leadingIcon = { Text(text = "🔒", fontSize = 15.sp) },
                    trailingIcon = {
                        IconButton(
                            onClick = { passwordVisible = !passwordVisible },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = if (passwordVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                contentDescription = if (passwordVisible) "Sembunyikan kata sandi" else "Tampilkan kata sandi",
                                tint = InkVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    },
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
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

                JejakRpGradientButton(
                    text = "Masuk 🚀",
                    brush = Brush.horizontalGradient(listOf(PrimaryPink, SecondarySky)),
                    onClick = {
                        errorMessage = onLoginSubmit(email, password)
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Sticker badge miring di kanan atas form card
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(end = 16.dp)
                    .rotate(-3f)
            ) {
                JejakRpChip(
                    label = "🔐 LOGIN",
                    selected = true,
                    selectedColor = SecondarySky,
                    selectedTextColor = OnSecondarySkyDark,
                    shadowOffset = 2.dp
                )
            }
        }

        // Arahkan ke halaman registrasi terpisah
        JejakRpCard(
            modifier = Modifier.fillMaxWidth(),
            containerColor = PastelMint.copy(alpha = 0.7f),
            shadowOffset = 3.dp,
            cornerRadius = 16.dp,
            contentPadding = PaddingValues(14.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Belum punya akun? ",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkVariant
                    )
                    Text(
                        text = "Daftar di sini",
                        style = MaterialTheme.typography.labelLarge.copy(textDecoration = TextDecoration.Underline),
                        color = PrimaryPlum,
                        modifier = Modifier.clickable { onNavigateToRegister() }
                    )
                }

                JejakRpButton(
                    text = "Buat Akun Baru ✨",
                    onClick = onNavigateToRegister,
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = PastelButter,
                    contentColor = InkBlack,
                    shadowOffset = 3.dp
                )
            }
        }
    }
}

@Composable
internal fun CoinMascotIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val radius = size.minDimension * 0.36f

        // Bayangan bawah
        drawOval(
            color = InkBlack.copy(alpha = 0.14f),
            topLeft = Offset(cx - radius * 0.8f, cy + radius * 1.05f),
            size = Size(radius * 1.6f, radius * 0.3f)
        )

        // Kaki kiri & kanan
        drawOval(
            color = PrimaryPink,
            topLeft = Offset(cx - radius * 0.55f, cy + radius * 0.82f),
            size = Size(radius * 0.42f, radius * 0.28f)
        )
        drawOval(
            color = InkBlack,
            topLeft = Offset(cx - radius * 0.55f, cy + radius * 0.82f),
            size = Size(radius * 0.42f, radius * 0.28f),
            style = Stroke(width = 2.dp.toPx())
        )
        drawOval(
            color = PrimaryPink,
            topLeft = Offset(cx + radius * 0.13f, cy + radius * 0.82f),
            size = Size(radius * 0.42f, radius * 0.28f)
        )
        drawOval(
            color = InkBlack,
            topLeft = Offset(cx + radius * 0.13f, cy + radius * 0.82f),
            size = Size(radius * 0.42f, radius * 0.28f),
            style = Stroke(width = 2.dp.toPx())
        )

        // Badan koin utama
        drawCircle(color = PrimaryPink, radius = radius, center = Offset(cx, cy))
        drawCircle(
            color = InkBlack,
            radius = radius,
            center = Offset(cx, cy),
            style = Stroke(width = 2.5.dp.toPx())
        )

        // Garis putus-putus dalam koin
        drawCircle(
            color = OnPrimaryPink,
            radius = radius * 0.78f,
            center = Offset(cx, cy),
            style = Stroke(
                width = 1.5.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
            )
        )

        // Pipi merona
        drawOval(
            color = PrimaryPinkLight,
            topLeft = Offset(cx - radius * 0.58f, cy + radius * 0.08f),
            size = Size(radius * 0.28f, radius * 0.18f)
        )
        drawOval(
            color = PrimaryPinkLight,
            topLeft = Offset(cx + radius * 0.30f, cy + radius * 0.08f),
            size = Size(radius * 0.28f, radius * 0.18f)
        )

        // Mata kiri mengedip
        val winkPath = Path().apply {
            moveTo(cx - radius * 0.52f, cy - radius * 0.06f)
            quadraticTo(cx - radius * 0.38f, cy - radius * 0.24f, cx - radius * 0.24f, cy - radius * 0.06f)
        }
        drawPath(
            path = winkPath,
            color = InkBlack,
            style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
        )

        // Mata kanan berbinar
        drawCircle(
            color = InkBlack,
            radius = radius * 0.13f,
            center = Offset(cx + radius * 0.32f, cy - radius * 0.12f)
        )
        drawCircle(
            color = SurfaceWhite,
            radius = radius * 0.045f,
            center = Offset(cx + radius * 0.28f, cy - radius * 0.16f)
        )

        // Senyum
        val smilePath = Path().apply {
            moveTo(cx - radius * 0.22f, cy + radius * 0.18f)
            quadraticTo(cx, cy + radius * 0.42f, cx + radius * 0.22f, cy + radius * 0.18f)
            close()
        }
        drawPath(path = smilePath, color = PrimaryPinkDim)
        drawPath(
            path = smilePath,
            color = InkBlack,
            style = Stroke(width = 2.dp.toPx())
        )

        // Sparkle biru kecil kiri atas
        drawCircle(
            color = SecondarySky,
            radius = 4.dp.toPx(),
            center = Offset(cx - radius * 1.15f, cy - radius * 0.85f)
        )
        drawCircle(
            color = InkBlack,
            radius = 4.dp.toPx(),
            center = Offset(cx - radius * 1.15f, cy - radius * 0.85f),
            style = Stroke(width = 1.5.dp.toPx())
        )
    }
}
