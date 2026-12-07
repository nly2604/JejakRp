package com.jejakrp.app.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jejakrp.app.data.model.AppNotification
import com.jejakrp.app.ui.components.JejakRpCard
import com.jejakrp.app.ui.components.JejakRpChip
import com.jejakrp.app.ui.components.JejakRpTopBar
import com.jejakrp.app.ui.theme.InkBlack
import com.jejakrp.app.ui.theme.InkVariant
import com.jejakrp.app.ui.theme.OnPrimaryPinkDark
import com.jejakrp.app.ui.theme.OutlineMuted
import com.jejakrp.app.ui.theme.PrimaryPink
import com.jejakrp.app.ui.theme.PrimaryPinkLight
import com.jejakrp.app.ui.theme.SecondarySkyLight
import com.jejakrp.app.ui.theme.SurfaceCream
import com.jejakrp.app.ui.theme.SurfaceWhite

@Composable
fun NotificationsScreen(
    notifications: List<AppNotification>,
    onBackClick: () -> Unit,
    onMarkAllRead: () -> Unit,
    onToggleRead: (String) -> Unit
) {
    val unreadCount = notifications.count { !it.isRead }

    Scaffold(
        containerColor = SurfaceCream,
        topBar = {
            Box(modifier = Modifier.statusBarsPadding()) {
                JejakRpTopBar(
                    title = "Notifikasi",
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "$unreadCount Belum Dibaca",
                        style = MaterialTheme.typography.titleMedium,
                        color = InkBlack
                    )
                    if (unreadCount > 0) {
                        JejakRpChip(
                            label = "✓ Tandai Dibaca",
                            selected = true,
                            onClick = onMarkAllRead,
                            selectedColor = PrimaryPinkLight,
                            selectedTextColor = OnPrimaryPinkDark,
                            shadowOffset = 2.dp
                        )
                    }
                }
            }

            if (notifications.isEmpty()) {
                item {
                    JejakRpCard(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(20.dp)
                    ) {
                        Text(
                            text = "Belum ada notifikasi saat ini.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkVariant
                        )
                    }
                }
            } else {
                items(notifications, key = { it.id }) { notif ->
                    JejakRpCard(
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = if (notif.isRead) SurfaceWhite else SecondarySkyLight.copy(alpha = 0.7f),
                        shadowOffset = 3.dp,
                        contentPadding = PaddingValues(14.dp),
                        onClick = { onToggleRead(notif.id) }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(modifier = Modifier.padding(end = 2.dp, bottom = 2.dp)) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .offset(x = 2.dp, y = 2.dp)
                                        .background(InkBlack, CircleShape)
                                )
                                Surface(
                                    modifier = Modifier.size(40.dp),
                                    shape = CircleShape,
                                    color = if (notif.isRead) PrimaryPinkLight else PrimaryPink,
                                    border = BorderStroke(1.5.dp, InkBlack)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(text = notif.emoji, fontSize = 18.sp)
                                    }
                                }
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = notif.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = InkBlack,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = notif.timeLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = OutlineMuted
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = notif.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
