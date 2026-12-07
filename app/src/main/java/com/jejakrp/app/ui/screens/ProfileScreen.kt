package com.jejakrp.app.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jejakrp.app.data.dummy.DummyFinanceData
import com.jejakrp.app.data.notification.DailyReminderScheduler
import com.jejakrp.app.ui.components.JejakRpButton
import com.jejakrp.app.ui.components.JejakRpCard
import com.jejakrp.app.ui.components.JejakRpChip
import com.jejakrp.app.ui.components.JejakRpTopBar
import com.jejakrp.app.ui.theme.ErrorCoral
import com.jejakrp.app.ui.theme.InkBlack
import com.jejakrp.app.ui.theme.InkVariant
import com.jejakrp.app.ui.theme.OnErrorCoral
import com.jejakrp.app.ui.theme.PastelButter
import com.jejakrp.app.ui.theme.PastelMint
import com.jejakrp.app.ui.theme.PrimaryPink
import com.jejakrp.app.ui.theme.PrimaryPinkLight
import com.jejakrp.app.ui.theme.SecondarySkyLight
import com.jejakrp.app.ui.theme.SurfaceCream
import com.jejakrp.app.ui.theme.SurfaceWhite

@Composable
fun ProfileScreen(
    userName: String,
    userEmail: String,
    walletCount: Int,
    transactionCount: Int,
    targetCount: Int,
    hasAppPin: Boolean,
    deviceLockSupported: Boolean,
    deviceUnlockEnabled: Boolean,
    reminderEnabled: Boolean,
    onBackClick: () -> Unit,
    onOpenWallets: () -> Unit,
    onOpenTargets: () -> Unit,
    onOpenNotifications: () -> Unit,
    onSetupOrChangePin: () -> Unit,
    onToggleDeviceUnlock: (Boolean) -> Unit,
    onDisablePin: () -> Unit,
    onLockAppNow: () -> Unit,
    onToggleReminder: (Boolean) -> Unit,
    onLogoutClick: () -> Unit
) {
    val context = LocalContext.current
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        onToggleReminder(granted)
    }

    Scaffold(
        containerColor = SurfaceCream,
        topBar = {
            Box(modifier = Modifier.statusBarsPadding()) {
                JejakRpTopBar(
                    title = "Profil & Akun",
                    showBackButton = true,
                    onBackClick = onBackClick
                )
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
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
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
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
                                    Text(text = "👩🏽", fontSize = 30.sp)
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
                                label = "${DummyFinanceData.userBadge} 🏆",
                                selected = true,
                                selectedColor = SecondarySkyLight,
                                selectedTextColor = InkBlack,
                                shadowOffset = 1.5.dp
                            )
                        }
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
                    text = "Menu Keuangan",
                    style = MaterialTheme.typography.titleMedium,
                    color = InkBlack
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    ProfileMenuCard(
                        emoji = "💼",
                        title = "Kelola Kantong Keuangan",
                        subtitle = "Atur pos uang harian & tabungan",
                        onClick = onOpenWallets
                    )
                    ProfileMenuCard(
                        emoji = "🎯",
                        title = "Target Tabungan",
                        subtitle = "Pantau progres tabungan & tambah setoran",
                        onClick = onOpenTargets
                    )
                    ProfileMenuCard(
                        emoji = "🔔",
                        title = "Pusat Notifikasi",
                        subtitle = "Pengingat anggaran dan info transaksi",
                        onClick = onOpenNotifications
                    )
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
                                        text = "🔑 Buka Pakai Kunci HP / Sidik Jari",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = InkBlack
                                    )
                                    Text(
                                        text = "Buka cepat selain memasukkan 6 digit PIN aplikasi",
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
                    onClick = onLogoutClick,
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
                Spacer(modifier = Modifier.height(14.dp))
            }
        }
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
