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
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jejakrp.app.ui.components.JejakRpCard
import com.jejakrp.app.ui.components.JejakRpChip
import com.jejakrp.app.ui.components.JejakRpGradientButton
import com.jejakrp.app.ui.components.JejakRpOutlinedButton
import com.jejakrp.app.ui.components.JejakRpTextField
import com.jejakrp.app.ui.components.JejakRpTopBar
import com.jejakrp.app.ui.theme.ErrorCoral
import com.jejakrp.app.ui.theme.ErrorRed
import com.jejakrp.app.ui.theme.InkBlack
import com.jejakrp.app.ui.theme.InkVariant
import com.jejakrp.app.ui.theme.PastelButter
import com.jejakrp.app.ui.theme.PastelMint
import com.jejakrp.app.ui.theme.PrimaryPink
import com.jejakrp.app.ui.theme.PrimaryPlum
import com.jejakrp.app.ui.theme.SecondarySky
import com.jejakrp.app.ui.theme.SecondarySkyLight
import com.jejakrp.app.ui.theme.SurfaceCream
import com.jejakrp.app.ui.theme.SurfaceWhite

@Composable
fun RegisterScreen(
    onBackToLogin: () -> Unit,
    onRegisterSubmit: (name: String, email: String, password: String, confirmPassword: String) -> String?
) {
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Scaffold(
        containerColor = SurfaceCream,
        topBar = {
            Box(modifier = Modifier.statusBarsPadding()) {
                JejakRpTopBar(
                    title = "Daftar Akun",
                    showBackButton = true,
                    onBackClick = onBackToLogin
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
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Hero card registrasi bernuansa Mint & Sky
            JejakRpCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = PastelMint.copy(alpha = 0.85f),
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
                        modifier = Modifier.size(76.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CoinMascotIllustration(modifier = Modifier.size(70.dp))
                        Surface(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = 6.dp, y = (-2).dp),
                            shape = RoundedCornerShape(50),
                            color = SecondarySkyLight,
                            border = BorderStroke(1.5.dp, InkBlack)
                        ) {
                            Text(
                                text = "Baru!",
                                style = MaterialTheme.typography.labelSmall,
                                color = InkBlack,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Buat Akun Baru 🎉",
                            style = MaterialTheme.typography.headlineSmall,
                            color = InkBlack
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Lengkapi data singkat untuk mulai mencatat keuangan harian.",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkVariant
                        )
                    }
                }
            }

            // Form registrasi terpisah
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
                        text = "Nama Lengkap",
                        style = MaterialTheme.typography.labelMedium,
                        color = InkBlack
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    JejakRpTextField(
                        value = fullName,
                        onValueChange = {
                            fullName = it
                            errorMessage = null
                        },
                        placeholder = "Contoh: Budi Santoso",
                        leadingIcon = { Text(text = "😊", fontSize = 15.sp) },
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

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

                    Text(
                        text = "Kata Sandi",
                        style = MaterialTheme.typography.labelMedium,
                        color = InkBlack
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    JejakRpTextField(
                        value = password,
                        onValueChange = {
                            password = it
                            errorMessage = null
                        },
                        placeholder = "Minimal 6 karakter",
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

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Ulangi Kata Sandi",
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
                        placeholder = "Ketik ulang kata sandi",
                        leadingIcon = { Text(text = "🔑", fontSize = 15.sp) },
                        trailingIcon = {
                            IconButton(
                                onClick = { confirmPasswordVisible = !confirmPasswordVisible },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = if (confirmPasswordVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                    contentDescription = if (confirmPasswordVisible) "Sembunyikan kata sandi" else "Tampilkan kata sandi",
                                    tint = InkVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        },
                        visualTransformation = if (confirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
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
                        text = "Daftar & Masuk 🚀",
                        brush = Brush.horizontalGradient(listOf(SecondarySky, PrimaryPink)),
                        onClick = {
                            errorMessage = onRegisterSubmit(fullName, email, password, confirmPassword)
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(end = 16.dp)
                        .rotate(-3f)
                ) {
                    JejakRpChip(
                        label = "🏷️ GRATIS",
                        selected = true,
                        selectedColor = PastelButter,
                        selectedTextColor = InkBlack,
                        shadowOffset = 2.dp
                    )
                }
            }

            // Arahkan kembali ke halaman Login bila sudah punya akun
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Sudah punya akun? ",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkVariant
                    )
                    Text(
                        text = "Masuk di sini",
                        style = MaterialTheme.typography.labelLarge.copy(textDecoration = TextDecoration.Underline),
                        color = PrimaryPlum,
                        modifier = Modifier.clickable { onBackToLogin() }
                    )
                }

                JejakRpOutlinedButton(
                    text = "Kembali ke Halaman Masuk",
                    onClick = onBackToLogin,
                    modifier = Modifier.fillMaxWidth(),
                    shadowOffset = 3.dp
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}
