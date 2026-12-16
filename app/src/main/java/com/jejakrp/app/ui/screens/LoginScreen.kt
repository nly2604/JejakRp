package com.jejakrp.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jejakrp.app.ui.theme.ErrorCoral
import com.jejakrp.app.ui.theme.ErrorRed
import com.jejakrp.app.ui.theme.InkBlack
import com.jejakrp.app.ui.theme.InkVariant
import com.jejakrp.app.ui.theme.OnPrimaryPink
import com.jejakrp.app.ui.theme.OutlineMuted
import com.jejakrp.app.ui.theme.OutlineVariant
import com.jejakrp.app.ui.theme.PastelButter
import com.jejakrp.app.ui.theme.PrimaryPink
import com.jejakrp.app.ui.theme.PrimaryPinkDim
import com.jejakrp.app.ui.theme.PrimaryPinkLight
import com.jejakrp.app.ui.theme.PrimaryPlum
import com.jejakrp.app.ui.theme.SecondarySky
import com.jejakrp.app.ui.theme.SurfaceCream
import com.jejakrp.app.ui.theme.SurfaceLow
import com.jejakrp.app.ui.theme.SurfaceWhite
import com.jejakrp.app.ui.theme.isBoldUiStyle
import com.jejakrp.app.ui.theme.neoBrutalShadow

@Composable
fun LoginScreen(
    hasRegisteredAccount: Boolean,
    onLoginSubmit: (username: String, password: String) -> String?,
    onNavigateToRegister: () -> Unit,
    onForgotPasswordClick: () -> Unit
) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var passwordFocused by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceCream)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 28.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "JejakRp.",
            style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.ExtraBold),
            color = PrimaryPlum,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Masuk ke JejakRp :)",
            style = MaterialTheme.typography.bodyMedium,
            color = InkVariant,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(20.dp))

        AuthCoinHero(
            coverEyes = passwordFocused && !passwordVisible,
            showBubble = !passwordFocused
        )

        Spacer(modifier = Modifier.height(22.dp))

        AuthPillTextField(
            value = username,
            onValueChange = {
                username = it
                errorMessage = null
            },
            placeholder = "Nama Pengguna",
            leadingEmoji = "👤",
            isFocusedHighlight = false,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Next
            )
        )

        Spacer(modifier = Modifier.height(12.dp))

        AuthPillTextField(
            value = password,
            onValueChange = {
                password = it
                errorMessage = null
            },
            placeholder = "Kata Sandi",
            leadingEmoji = "🔑",
            isFocusedHighlight = passwordFocused,
            onFocusChange = { passwordFocused = it },
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done
            ),
            trailingIcon = {
                IconButton(
                    onClick = { passwordVisible = !passwordVisible },
                    modifier = Modifier.size(30.dp)
                ) {
                    Icon(
                        imageVector = if (passwordVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                        contentDescription = if (passwordVisible) "Sembunyikan kata sandi" else "Tampilkan kata sandi",
                        tint = InkVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        )

        if (errorMessage != null) {
            Spacer(modifier = Modifier.height(12.dp))
            AuthErrorBanner(message = errorMessage.orEmpty())
        }

        Spacer(modifier = Modifier.height(18.dp))

        AuthPrimaryPillButton(
            text = "MASUK",
            containerColor = PrimaryPlum,
            contentColor = SurfaceWhite,
            onClick = {
                errorMessage = onLoginSubmit(username, password)
            }
        )

        Spacer(modifier = Modifier.height(18.dp))

        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Lupa Kata Sandi? ",
                style = MaterialTheme.typography.bodySmall,
                color = InkVariant
            )
            Text(
                text = "Klik di sini",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = PrimaryPlum,
                modifier = Modifier.clickable { onForgotPasswordClick() }
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (hasRegisteredAccount) "Belum punya akun? " else "Belum punya akun? ",
                style = MaterialTheme.typography.bodySmall,
                color = InkVariant
            )
            Text(
                text = "Daftar",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = InkBlack,
                modifier = Modifier.clickable { onNavigateToRegister() }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
internal fun AuthCoinHero(
    coverEyes: Boolean,
    showBubble: Boolean,
    bubbleText: String = "Hai!"
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(148.dp),
        contentAlignment = Alignment.Center
    ) {
        CoinMascotIllustration(
            modifier = Modifier.size(136.dp),
            coverEyes = coverEyes
        )
        if (showBubble) {
            val isBold = isBoldUiStyle()
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(x = (-68).dp, y = 18.dp)
                    .then(if (isBold) Modifier.neoBrutalShadow(2.dp, isPill = true) else Modifier)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = SurfaceWhite,
                    border = BorderStroke(
                        width = if (isBold) 2.dp else 1.5.dp,
                        color = if (isBold) InkBlack else OutlineVariant
                    ),
                    shadowElevation = if (isBold) 0.dp else 2.dp
                ) {
                    Text(
                        text = bubbleText,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (isBold) InkBlack else PrimaryPlum,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
internal fun AuthPillTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    leadingEmoji: String,
    isFocusedHighlight: Boolean = false,
    onFocusChange: ((Boolean) -> Unit)? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    trailingIcon: (@Composable () -> Unit)? = null
) {
    val isBold = isBoldUiStyle()
    var localFocused by remember { mutableStateOf(false) }
    val active = isFocusedHighlight || localFocused
    val shape = RoundedCornerShape(50)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (isBold) Modifier.neoBrutalShadow(2.5.dp, isPill = true) else Modifier),
        propagateMinConstraints = true
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = shape,
            color = if (isBold || active) SurfaceWhite else SurfaceLow,
            border = when {
                isBold -> BorderStroke(if (active) 2.4.dp else 2.dp, InkBlack)
                active -> BorderStroke(1.5.dp, PrimaryPlum)
                else -> BorderStroke(1.dp, OutlineVariant.copy(alpha = 0.7f))
            }
        ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = leadingEmoji, fontSize = 15.sp)
            Spacer(modifier = Modifier.width(12.dp))
            Box(modifier = Modifier.weight(1f)) {
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyMedium,
                        color = OutlineMuted
                    )
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = InkBlack),
                    singleLine = true,
                    keyboardOptions = keyboardOptions,
                    visualTransformation = visualTransformation,
                    cursorBrush = SolidColor(PrimaryPlum),
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged { state ->
                            localFocused = state.isFocused
                            onFocusChange?.invoke(state.isFocused)
                        }
                )
            }
            if (trailingIcon != null) {
                Spacer(modifier = Modifier.width(8.dp))
                trailingIcon()
            }
        }
        }
    }
}

@Composable
internal fun AuthPrimaryPillButton(
    text: String,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit
) {
    val isBold = isBoldUiStyle()
    val shape = RoundedCornerShape(50)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (isBold) Modifier.neoBrutalShadow(3.5.dp, isPill = true) else Modifier),
        propagateMinConstraints = true
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 50.dp)
                .clip(shape)
                .clickable(onClick = onClick),
            shape = shape,
            color = containerColor,
            border = BorderStroke(if (isBold) 2.dp else 1.5.dp, InkBlack)
        ) {
            Box(
                modifier = Modifier.padding(vertical = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    ),
                    color = contentColor
                )
            }
        }
    }
}

@Composable
internal fun AuthErrorBanner(message: String) {
    val isBold = isBoldUiStyle()
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(50),
        color = ErrorCoral,
        border = BorderStroke(
            width = if (isBold) 1.8.dp else 1.dp,
            color = if (isBold) InkBlack else ErrorRed.copy(alpha = 0.45f)
        )
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall,
            color = ErrorRed,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp)
        )
    }
}

@Composable
internal fun CoinMascotIllustration(
    modifier: Modifier = Modifier,
    coverEyes: Boolean = false
) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val radius = size.minDimension * 0.36f

        // Top little hat/sparkle accent (mirip topi kecil di referensi)
        drawOval(
            color = SecondarySky,
            topLeft = Offset(cx - radius * 0.22f, cy - radius * 1.12f),
            size = Size(radius * 0.44f, radius * 0.24f)
        )
        drawOval(
            color = InkBlack,
            topLeft = Offset(cx - radius * 0.22f, cy - radius * 1.12f),
            size = Size(radius * 0.44f, radius * 0.24f),
            style = Stroke(width = 1.6.dp.toPx())
        )

        // Bayangan bawah
        drawOval(
            color = InkBlack.copy(alpha = 0.12f),
            topLeft = Offset(cx - radius * 0.8f, cy + radius * 1.05f),
            size = Size(radius * 1.6f, radius * 0.26f)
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

        if (coverEyes) {
            // Senyum kecil di bawah tangan
            val shySmile = Path().apply {
                moveTo(cx - radius * 0.18f, cy + radius * 0.28f)
                quadraticTo(cx, cy + radius * 0.42f, cx + radius * 0.18f, cy + radius * 0.28f)
            }
            drawPath(
                path = shySmile,
                color = InkBlack,
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
            )

            // Tangan kiri menutup mata
            drawRoundRect(
                color = PrimaryPinkLight,
                topLeft = Offset(cx - radius * 0.78f, cy - radius * 0.32f),
                size = Size(radius * 0.62f, radius * 0.75f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(radius * 0.28f, radius * 0.28f)
            )
            drawRoundRect(
                color = InkBlack,
                topLeft = Offset(cx - radius * 0.78f, cy - radius * 0.32f),
                size = Size(radius * 0.62f, radius * 0.75f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(radius * 0.28f, radius * 0.28f),
                style = Stroke(width = 2.dp.toPx())
            )

            // Tangan kanan menutup mata
            drawRoundRect(
                color = PrimaryPinkLight,
                topLeft = Offset(cx + radius * 0.16f, cy - radius * 0.32f),
                size = Size(radius * 0.62f, radius * 0.75f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(radius * 0.28f, radius * 0.28f)
            )
            drawRoundRect(
                color = InkBlack,
                topLeft = Offset(cx + radius * 0.16f, cy - radius * 0.32f),
                size = Size(radius * 0.62f, radius * 0.75f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(radius * 0.28f, radius * 0.28f),
                style = Stroke(width = 2.dp.toPx())
            )
        } else {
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
        }

        // Sparkle kuning kecil kiri atas
        drawCircle(
            color = PastelButter,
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
