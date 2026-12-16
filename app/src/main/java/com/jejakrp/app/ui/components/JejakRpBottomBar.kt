package com.jejakrp.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.QueryStats
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.jejakrp.app.navigation.MainTab
import com.jejakrp.app.ui.theme.InkBlack
import com.jejakrp.app.ui.theme.InkVariant
import com.jejakrp.app.ui.theme.OutlineVariant
import com.jejakrp.app.ui.theme.PrimaryPink
import com.jejakrp.app.ui.theme.PrimaryPlum
import com.jejakrp.app.ui.theme.SurfaceCream
import com.jejakrp.app.ui.theme.isBoldUiStyle
import com.jejakrp.app.ui.theme.neoBrutalShadow

@Composable
fun JejakRpBottomBar(
    currentTab: MainTab,
    onTabSelected: (MainTab) -> Unit,
    onQuickAddClick: () -> Unit
) {
    val isBold = isBoldUiStyle()
    // Box luar menampung ruang ekstra 14.dp di atas garis bar agar tombol '+' tidak terpotong
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.Transparent)
            .navigationBarsPadding()
    ) {
        Surface(
            color = SurfaceCream,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 14.dp)
                .align(Alignment.BottomCenter)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                HorizontalDivider(
                    thickness = if (isBold) 2.dp else 1.dp,
                    color = if (isBold) InkBlack else OutlineVariant.copy(alpha = 0.7f)
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp)
                        .padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BottomNavItem(
                        label = "Beranda",
                        icon = Icons.Outlined.Home,
                        selected = currentTab == MainTab.HOME,
                        onClick = { onTabSelected(MainTab.HOME) },
                        modifier = Modifier.weight(1f)
                    )
                    BottomNavItem(
                        label = "Transaksi",
                        icon = Icons.AutoMirrored.Outlined.ReceiptLong,
                        selected = currentTab == MainTab.TRANSACTIONS,
                        onClick = { onTabSelected(MainTab.TRANSACTIONS) },
                        modifier = Modifier.weight(1f)
                    )

                    // Ruang tengah untuk tombol '+' yang menonjol di atas
                    Spacer(modifier = Modifier.width(62.dp))

                    BottomNavItem(
                        label = "Laporan",
                        icon = Icons.Outlined.QueryStats,
                        selected = currentTab == MainTab.REPORT,
                        onClick = { onTabSelected(MainTab.REPORT) },
                        modifier = Modifier.weight(1f)
                    )
                    BottomNavItem(
                        label = "Profil",
                        icon = Icons.Outlined.Person,
                        selected = currentTab == MainTab.PROFILE,
                        onClick = { onTabSelected(MainTab.PROFILE) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Tombol '+' di tengah bottomBar
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .then(if (isBold) Modifier.neoBrutalShadow(2.5.dp, isPill = true) else Modifier)
        ) {
            Surface(
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onQuickAddClick),
                shape = CircleShape,
                color = PrimaryPink,
                border = BorderStroke(if (isBold) 2.dp else 1.5.dp, if (isBold) InkBlack else PrimaryPlum),
                shadowElevation = if (isBold) 0.dp else 3.dp
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Outlined.Add,
                        contentDescription = "Tambah",
                        tint = if (isBold) InkBlack else PrimaryPlum,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun BottomNavItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tint = if (selected) PrimaryPlum else InkVariant
    Column(
        modifier = modifier
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(22.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = tint,
            maxLines = 1,
            softWrap = false
        )
    }
}
