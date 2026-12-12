package com.jejakrp.app.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jejakrp.app.data.notification.DailyReminderScheduler
import com.jejakrp.app.ui.components.JejakRpButton
import com.jejakrp.app.ui.components.JejakRpCard
import com.jejakrp.app.ui.components.JejakRpChip
import com.jejakrp.app.ui.components.JejakRpTextField
import com.jejakrp.app.ui.theme.ErrorCoral
import com.jejakrp.app.ui.theme.ErrorRed
import com.jejakrp.app.ui.theme.InkBlack
import com.jejakrp.app.ui.theme.InkVariant
import com.jejakrp.app.ui.theme.OnErrorCoral
import com.jejakrp.app.ui.theme.PastelButter
import com.jejakrp.app.ui.theme.PastelMint
import com.jejakrp.app.ui.theme.PrimaryPink
import com.jejakrp.app.ui.theme.PrimaryPinkLight
import com.jejakrp.app.ui.theme.PrimaryPlum
import com.jejakrp.app.ui.theme.SecondarySkyLight
import com.jejakrp.app.ui.theme.SurfaceCream
import com.jejakrp.app.ui.theme.SurfaceWhite

private val profileAvatarOptions = listOf("👩🏽", "👨🏽", "🧑🏽‍💻", "👩🏽‍🎓", "🦊", "🐱", "🪙", "😎")

@Composable
fun ProfileScreen(
    userName: String,
    userEmail: String,
    userAvatar: String,
    walletCount: Int,
    transactionCount: Int,
    targetCount: Int,
    hasAppPin: Boolean,
    deviceLockSupported: Boolean,
    deviceUnlockEnabled: Boolean,
    reminderEnabled: Boolean,
    onUpdateProfile: (newName: String, newAvatar: String) -> Unit,
    onSetupOrChangePin: () -> Unit,
    onToggleDeviceUnlock: (Boolean) -> Unit,
    onDisablePin: () -> Unit,
    onLockAppNow: () -> Unit,
    onToggleReminder: (Boolean) -> Unit,
    onChangePassword: (oldPassword: String, newPassword: String, confirmPassword: String) -> String?,
    onDeleteAccount: (password: String) -> String?,
    onShowMessage: (String) -> Unit,
    onLogoutClick: () -> Unit
) {
    val context = LocalContext.current
    var showEditProfileDialog by remember { mutableStateOf(false) }
    var showChangePasswordDialog by remember { mutableStateOf(false) }
    var showLogoutConfirmDialog by remember { mutableStateOf(false) }
    var showDeleteAccountDialog by remember { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        onToggleReminder(granted)
    }

    val dynamicBadge = when {
        transactionCount >= 30 -> "Master Keuangan 🏆"
        transactionCount >= 10 -> "Rajin Catat 🔥"
        transactionCount >= 1 -> "Mulai Rutin ✨"
        else -> "Pemula 🌱"
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
            // Kartu Profil Pengguna
            item {
                JejakRpCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = PrimaryPinkLight,
                    shadowOffset = 4.dp,
                    cornerRadius = 20.dp,
                    contentPadding = PaddingValues(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(modifier = Modifier.padding(end = 2.dp, bottom = 2.dp)) {
                                Box(
                                    modifier = Modifier
                                        .size(62.dp)
                                        .offset(x = 2.dp, y = 2.dp)
                                        .background(InkBlack, CircleShape)
                                )
                                Surface(
                                    modifier = Modifier.size(62.dp),
                                    shape = CircleShape,
                                    color = PrimaryPink,
                                    border = BorderStroke(2.dp, InkBlack)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(text = userAvatar, fontSize = 30.sp)
                                    }
                                }
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = userName,
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = InkBlack
                                )
                                Text(
                                    text = userEmail,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkVariant
                                )
                                JejakRpChip(
                                    label = dynamicBadge,
                                    selected = true,
                                    selectedColor = SecondarySkyLight,
                                    selectedTextColor = InkBlack,
                                    shadowOffset = 1.5.dp
                                )
                            }
                        }

                        JejakRpChip(
                            label = "Edit",
                            onClick = { showEditProfileDialog = true },
                            unselectedColor = SurfaceWhite,
                            unselectedTextColor = InkBlack,
                            shadowOffset = 1.5.dp,
                            leadingContent = {
                                Icon(
                                    imageVector = Icons.Outlined.Edit,
                                    contentDescription = "Edit Profil",
                                    tint = InkBlack,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ProfileStatBox("$walletCount", "Dompet", Modifier.weight(1f))
                        ProfileStatBox("$transactionCount", "Transaksi", Modifier.weight(1f))
                        ProfileStatBox("$targetCount", "Target", Modifier.weight(1f))
                    }
                }
            }

            item {
                Text(
                    text = "Keamanan Aplikasi",
                    style = MaterialTheme.typography.titleMedium,
                    color = InkBlack
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    ProfileMenuCard(
                        emoji = "🔐",
                        title = if (hasAppPin) "Ubah PIN Aplikasi (6 Digit)" else "Pasang Kunci PIN Aplikasi",
                        subtitle = if (hasAppPin) "Status: Aktif • Lindungi catatan keuangan" else "Belum aktif • Pasang PIN 6 digit",
                        badgeColor = if (hasAppPin) PastelMint else PastelButter,
                        onClick = onSetupOrChangePin
                    )

                    if (hasAppPin && deviceLockSupported) {
                        JejakRpCard(
                            modifier = Modifier.fillMaxWidth(),
                            containerColor = SurfaceWhite,
                            shadowOffset = 3.dp,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "👆 Buka Pakai Sidik Jari",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = InkBlack
                                    )
                                    Text(
                                        text = "Buka cepat menggunakan sidik jari selain 6 digit PIN aplikasi",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = InkVariant
                                    )
                                }
                                Switch(
                                    checked = deviceUnlockEnabled,
                                    onCheckedChange = onToggleDeviceUnlock
                                )
                            }
                        }
                    }

                    if (hasAppPin) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            JejakRpButton(
                                text = "Kunci Sekarang",
                                onClick = onLockAppNow,
                                modifier = Modifier.weight(1f),
                                containerColor = PastelButter,
                                contentColor = InkBlack,
                                shadowOffset = 3.dp
                            )
                            JejakRpButton(
                                text = "Matikan PIN",
                                onClick = onDisablePin,
                                modifier = Modifier.weight(1f),
                                containerColor = SurfaceWhite,
                                contentColor = OnErrorCoral,
                                shadowOffset = 3.dp
                            )
                        }
                    }
                    ProfileMenuCard(
                        emoji = "🔑",
                        title = "Ubah Kata Sandi",
                        subtitle = "Ganti kata sandi masuk akun JejakRp Anda",
                        badgeColor = SecondarySkyLight,
                        onClick = { showChangePasswordDialog = true }
                    )
                }
            }

            item {
                JejakRpCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = SurfaceWhite,
                    shadowOffset = 3.dp,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Pengingat Catat Harian",
                                style = MaterialTheme.typography.titleSmall,
                                color = InkBlack
                            )
                            Text(
                                text = "Notifikasi pengingat setiap malam pukul 20:00",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkVariant
                            )
                        }
                        Switch(
                            checked = reminderEnabled,
                            onCheckedChange = { wantEnable ->
                                if (!wantEnable) {
                                    onToggleReminder(false)
                                } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                    !DailyReminderScheduler.hasNotificationPermission(context)
                                ) {
                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    onToggleReminder(true)
                                }
                            }
                        )
                    }
                }
            }

            item {
                JejakRpButton(
                    text = "Keluar dari Akun",
                    onClick = { showLogoutConfirmDialog = true },
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = ErrorCoral,
                    contentColor = OnErrorCoral,
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.Logout,
                            contentDescription = null,
                            tint = OnErrorCoral,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                )
                Spacer(modifier = Modifier.height(10.dp))
                JejakRpButton(
                    text = "Hapus Akun",
                    onClick = { showDeleteAccountDialog = true },
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = SurfaceWhite,
                    contentColor = ErrorRed,
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = null,
                            tint = ErrorRed,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                )
                Spacer(modifier = Modifier.height(14.dp))
            }
        }

    if (showEditProfileDialog) {
        var nameInput by remember(userName) { mutableStateOf(userName) }
        var avatarInput by remember(userAvatar) { mutableStateOf(userAvatar) }
        AlertDialog(
            onDismissRequest = { showEditProfileDialog = false },
            containerColor = SurfaceWhite,
            title = {
                Text("Edit Profil", style = MaterialTheme.typography.titleMedium, color = InkBlack)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    JejakRpTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        placeholder = "Nama tampilan"
                    )
                    Text("Pilih Avatar:", style = MaterialTheme.typography.labelSmall, color = InkVariant)
                    profileAvatarOptions.chunked(4).forEach { rowAvatars ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            rowAvatars.forEach { emoji ->
                                val chosen = emoji == avatarInput
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { avatarInput = emoji },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (chosen) PrimaryPinkLight else SurfaceCream,
                                    border = BorderStroke(if (chosen) 2.dp else 1.dp, InkBlack)
                                ) {
                                    Box(
                                        modifier = Modifier.padding(vertical = 6.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(emoji, fontSize = 20.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val clean = nameInput.trim()
                    if (clean.isEmpty()) {
                        onShowMessage("Nama tidak boleh kosong.")
                    } else {
                        onUpdateProfile(clean, avatarInput)
                        showEditProfileDialog = false
                    }
                }) {
                    Text("Simpan", color = PrimaryPlum)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditProfileDialog = false }) {
                    Text("Batal", color = InkVariant)
                }
            }
        )
    }

    if (showLogoutConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutConfirmDialog = false },
            containerColor = SurfaceWhite,
            title = {
                Text("Keluar dari Akun?", style = MaterialTheme.typography.titleMedium, color = InkBlack)
            },
            text = {
                Text(
                    text = "Anda perlu masuk kembali menggunakan email dan kata sandi untuk mengakses catatan keuangan Anda.",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkVariant
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showLogoutConfirmDialog = false
                    onLogoutClick()
                }) {
                    Text("Ya, Keluar", color = ErrorRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutConfirmDialog = false }) {
                    Text("Batal", color = InkVariant)
                }
            }
        )
    }

    if (showChangePasswordDialog) {
        var oldPass by remember { mutableStateOf("") }
        var newPass by remember { mutableStateOf("") }
        var confirmPass by remember { mutableStateOf("") }
        var oldVisible by remember { mutableStateOf(false) }
        var newVisible by remember { mutableStateOf(false) }
        var confirmVisible by remember { mutableStateOf(false) }
        var dialogError by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showChangePasswordDialog = false },
            containerColor = SurfaceWhite,
            title = {
                Text("Ubah Kata Sandi 🔑", style = MaterialTheme.typography.titleMedium, color = InkBlack)
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    JejakRpTextField(
                        value = oldPass,
                        onValueChange = {
                            oldPass = it
                            dialogError = null
                        },
                        placeholder = "Kata sandi saat ini",
                        trailingIcon = {
                            PasswordVisibilityToggle(
                                visible = oldVisible,
                                onToggle = { oldVisible = !oldVisible }
                            )
                        },
                        visualTransformation = if (oldVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                    )
                    JejakRpTextField(
                        value = newPass,
                        onValueChange = {
                            newPass = it
                            dialogError = null
                        },
                        placeholder = "Kata sandi baru (min. 6 karakter)",
                        trailingIcon = {
                            PasswordVisibilityToggle(
                                visible = newVisible,
                                onToggle = { newVisible = !newVisible }
                            )
                        },
                        visualTransformation = if (newVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                    )
                    JejakRpTextField(
                        value = confirmPass,
                        onValueChange = {
                            confirmPass = it
                            dialogError = null
                        },
                        placeholder = "Ulangi kata sandi baru",
                        trailingIcon = {
                            PasswordVisibilityToggle(
                                visible = confirmVisible,
                                onToggle = { confirmVisible = !confirmVisible }
                            )
                        },
                        visualTransformation = if (confirmVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                    )
                    if (dialogError != null) {
                        Text(
                            text = dialogError.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = ErrorRed
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val err = onChangePassword(oldPass, newPass, confirmPass)
                    if (err == null) {
                        showChangePasswordDialog = false
                        onShowMessage("Kata sandi berhasil diperbarui.")
                    } else {
                        dialogError = err
                    }
                }) {
                    Text("Simpan", color = PrimaryPlum)
                }
            },
            dismissButton = {
                TextButton(onClick = { showChangePasswordDialog = false }) {
                    Text("Batal", color = InkVariant)
                }
            }
        )
    }

    if (showDeleteAccountDialog) {
        var confirmPass by remember { mutableStateOf("") }
        var passVisible by remember { mutableStateOf(false) }
        var deleteError by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showDeleteAccountDialog = false },
            containerColor = SurfaceWhite,
            title = {
                Text("Hapus Akun?", style = MaterialTheme.typography.titleMedium, color = ErrorRed)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Tindakan ini akan menghapus akun serta seluruh transaksi, kantong keuangan, dan target tabungan Anda di perangkat ini secara permanen.",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkVariant
                    )
                    JejakRpTextField(
                        value = confirmPass,
                        onValueChange = {
                            confirmPass = it
                            deleteError = null
                        },
                        placeholder = "Masukkan kata sandi untuk konfirmasi",
                        trailingIcon = {
                            PasswordVisibilityToggle(
                                visible = passVisible,
                                onToggle = { passVisible = !passVisible }
                            )
                        },
                        visualTransformation = if (passVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                    )
                    if (deleteError != null) {
                        Text(
                            text = deleteError.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = ErrorRed
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val err = onDeleteAccount(confirmPass)
                    if (err == null) {
                        showDeleteAccountDialog = false
                    } else {
                        deleteError = err
                    }
                }) {
                    Text("Hapus Permanen", color = ErrorRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteAccountDialog = false }) {
                    Text("Batal", color = InkVariant)
                }
            }
        )
    }
}

@Composable
private fun PasswordVisibilityToggle(
    visible: Boolean,
    onToggle: () -> Unit
) {
    IconButton(
        onClick = onToggle,
        modifier = Modifier.size(32.dp)
    ) {
        Icon(
            imageVector = if (visible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
            contentDescription = if (visible) "Sembunyikan kata sandi" else "Tampilkan kata sandi",
            tint = InkVariant,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun ProfileStatBox(value: String, label: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = SurfaceWhite,
        border = BorderStroke(1.5.dp, InkBlack)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = value, style = MaterialTheme.typography.titleMedium, color = InkBlack)
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = InkVariant)
        }
    }
}

@Composable
private fun ProfileMenuCard(
    emoji: String,
    title: String,
    subtitle: String,
    badgeColor: androidx.compose.ui.graphics.Color = PrimaryPinkLight,
    onClick: () -> Unit
) {
    JejakRpCard(
        modifier = Modifier.fillMaxWidth(),
        shadowOffset = 3.dp,
        contentPadding = PaddingValues(14.dp),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    modifier = Modifier.size(38.dp),
                    shape = RoundedCornerShape(10.dp),
                    color = badgeColor,
                    border = BorderStroke(1.5.dp, InkBlack)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(text = emoji, fontSize = 18.sp)
                    }
                }
                Column {
                    Text(text = title, style = MaterialTheme.typography.titleSmall, color = InkBlack)
                    Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = InkVariant)
                }
            }
            Icon(
                imageVector = Icons.Outlined.ChevronRight,
                contentDescription = null,
                tint = InkBlack,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
