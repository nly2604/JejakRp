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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
                            Text(
                                text = if (newPassVisible) "🙈" else "👁️",
                                fontSize = 16.sp,
                                modifier = Modifier.clickable { newPassVisible = !newPassVisible }
                            )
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
                            Text(
                                text = if (confirmPassVisible) "🙈" else "👁️",
                                fontSize = 16.sp,
                                modifier = Modifier.clickable { confirmPassVisible = !confirmPassVisible }
                            )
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
                            val err = onResetPasswordSubmit(email, newPassword, confirmPassword)
                            if (err == null) {
                                resetSuccess = true
                            } else {
                                errorMessage = err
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
}
