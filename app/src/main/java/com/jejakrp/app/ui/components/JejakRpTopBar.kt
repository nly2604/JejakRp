package com.jejakrp.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jejakrp.app.R
import com.jejakrp.app.ui.theme.ErrorRed
import com.jejakrp.app.ui.theme.InkBlack
import com.jejakrp.app.ui.theme.OutlineVariant
import com.jejakrp.app.ui.theme.PrimaryPink
import com.jejakrp.app.ui.theme.PrimaryPlum
import com.jejakrp.app.ui.theme.SurfaceCream
import com.jejakrp.app.ui.theme.SurfaceWhite
import com.jejakrp.app.ui.theme.isBoldUiStyle
import com.jejakrp.app.ui.theme.neoBrutalShadow

@Composable
fun JejakRpTopBar(
    title: String,
    showBackButton: Boolean = false,
    onBackClick: () -> Unit = {},
    hasUnreadNotifications: Boolean = false,
    onNotificationsClick: (() -> Unit)? = null,
    avatarEmoji: String? = null,
    leadingEmoji: String? = null
) {
    val isBold = isBoldUiStyle()
    val badgeBorder = if (isBold) BorderStroke(1.8.dp, InkBlack) else BorderStroke(1.dp, OutlineVariant)
    Surface(
        color = SurfaceCream,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                if (showBackButton) {
                    Surface(
                        modifier = Modifier
                            .size(38.dp)
                            .then(if (isBold) Modifier.neoBrutalShadow(2.dp, isPill = true) else Modifier)
                            .clip(CircleShape)
                            .clickable(onClick = onBackClick),
                        shape = CircleShape,
                        color = SurfaceWhite,
                        border = badgeBorder
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                                contentDescription = "Kembali",
                                tint = if (isBold) InkBlack else PrimaryPlum,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                }

                if (avatarEmoji != null) {
                    Surface(
                        modifier = Modifier.size(36.dp),
                        shape = CircleShape,
                        color = PrimaryPink,
                        border = if (isBold) BorderStroke(1.8.dp, InkBlack) else BorderStroke(1.2.dp, PrimaryPlum.copy(alpha = 0.45f))
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(text = avatarEmoji, fontSize = 18.sp)
                        }
                    }
                } else if (leadingEmoji != null) {
                    Surface(
                        modifier = Modifier.size(34.dp),
                        shape = RoundedCornerShape(11.dp),
                        color = SurfaceWhite,
                        border = badgeBorder
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(text = leadingEmoji, fontSize = 18.sp)
                        }
                    }
                } else {
                    Surface(
                        modifier = Modifier.size(34.dp),
                        shape = RoundedCornerShape(11.dp),
                        border = badgeBorder
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.logo_jejakrp),
                            contentDescription = "JejakRp",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (isBold) InkBlack else PrimaryPlum,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (onNotificationsClick != null) {
                Box {
                    Surface(
                        modifier = Modifier
                            .size(36.dp)
                            .then(if (isBold) Modifier.neoBrutalShadow(2.dp, isPill = true) else Modifier)
                            .clip(CircleShape)
                            .clickable(onClick = onNotificationsClick),
                        shape = CircleShape,
                        color = SurfaceWhite,
                        border = badgeBorder
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.Notifications,
                                contentDescription = "Notifikasi",
                                tint = if (isBold) InkBlack else PrimaryPlum,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    if (hasUnreadNotifications) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 5.dp, end = 5.dp)
                                .size(8.dp)
                                .background(ErrorRed, CircleShape)
                        )
                    }
                }
            }
        }
    }
}
