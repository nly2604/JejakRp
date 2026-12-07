package com.jejakrp.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Visibility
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jejakrp.app.data.model.Transaction
import com.jejakrp.app.data.model.TransactionType
import com.jejakrp.app.ui.theme.ErrorCoral
import com.jejakrp.app.ui.theme.ErrorRed
import com.jejakrp.app.ui.theme.InkBlack
import com.jejakrp.app.ui.theme.InkVariant
import com.jejakrp.app.ui.theme.OnErrorCoral
import com.jejakrp.app.ui.theme.OnPrimaryPinkDark
import com.jejakrp.app.ui.theme.OnSecondarySky
import com.jejakrp.app.ui.theme.OutlineMuted
import com.jejakrp.app.ui.theme.OutlineVariant
import com.jejakrp.app.ui.theme.PrimaryPink
import com.jejakrp.app.ui.theme.PrimaryPinkLight
import com.jejakrp.app.ui.theme.SecondarySky
import com.jejakrp.app.ui.theme.SecondarySkyLight
import com.jejakrp.app.ui.theme.SecondaryTeal
import com.jejakrp.app.ui.theme.SurfaceLow
import com.jejakrp.app.ui.util.formatSignedRupiah

@Composable
fun TransactionRow(
    transaction: Transaction,
    modifier: Modifier = Modifier,
    compactMode: Boolean = true,
    onEditClick: (() -> Unit)? = null,
    onDeleteClick: (() -> Unit)? = null,
    onReceiptClick: (() -> Unit)? = null,
    onClick: (() -> Unit)? = null
) {
    val isIncome = transaction.type == TransactionType.INCOME
    val amountColor = if (isIncome) SecondaryTeal else ErrorRed
    val avatarBg = when {
        isIncome -> if (compactMode) SecondarySkyLight else SecondarySky
        transaction.categoryId == "shopping" -> PrimaryPink
        transaction.categoryId == "transport" && !compactMode -> SecondarySkyLight
        else -> if (compactMode) ErrorCoral else PrimaryPinkLight
    }

    JejakRpCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = if (compactMode) 14.dp else 18.dp,
        shadowOffset = 3.dp,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 11.dp),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(modifier = Modifier.padding(end = 2.dp, bottom = 2.dp)) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .offset(x = 2.dp, y = 2.dp)
                            .background(InkBlack, if (compactMode) CircleShape else RoundedCornerShape(14.dp))
                    )
                    Surface(
                        modifier = Modifier.size(42.dp),
                        shape = if (compactMode) CircleShape else RoundedCornerShape(14.dp),
                        color = avatarBg,
                        border = BorderStroke(1.5.dp, InkBlack)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = transaction.emoji,
                                fontSize = 18.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = transaction.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = InkBlack,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!compactMode) {
                        Spacer(modifier = Modifier.height(3.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = transaction.timeLabel,
                                style = MaterialTheme.typography.bodySmall,
                                color = InkVariant
                            )
                            Text("•", style = MaterialTheme.typography.bodySmall, color = OutlineMuted)
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = SurfaceLow,
                                border = BorderStroke(1.dp, InkBlack)
                            ) {
                                Text(
                                    text = transaction.walletName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = InkBlack,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = formatSignedRupiah(transaction.amount, isIncome),
                    style = MaterialTheme.typography.titleMedium,
                    color = amountColor
                )
                Text(
                    text = if (compactMode) transaction.timeLabel else transaction.categoryName.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = OutlineMuted
                )
            }
        }

        if (!compactMode) {
            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(thickness = 1.dp, color = OutlineVariant.copy(alpha = 0.6f))
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    if (transaction.hasReceipt) {
                        StatusMiniPill(
                            text = "🧾 Struk Scan Terlampir",
                            bgColor = PrimaryPinkLight,
                            textColor = OnPrimaryPinkDark,
                            showEye = true,
                            onClick = onReceiptClick
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (onEditClick != null) {
                        SmallActionSquare(
                            icon = Icons.Outlined.Edit,
                            bgColor = SurfaceLow,
                            tint = InkBlack,
                            contentDescription = "Edit Transaksi",
                            onClick = onEditClick
                        )
                    }
                    if (onDeleteClick != null) {
                        SmallActionSquare(
                            icon = Icons.Outlined.Delete,
                            bgColor = ErrorCoral,
                            tint = OnErrorCoral,
                            contentDescription = "Hapus Transaksi",
                            onClick = onDeleteClick
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusMiniPill(
    text: String,
    bgColor: Color,
    textColor: Color,
    showEye: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    val shape = RoundedCornerShape(50)
    Box(modifier = Modifier.padding(end = 1.dp, bottom = 1.dp)) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = 1.dp, y = 1.dp)
                .background(InkBlack, shape)
        )
        Surface(
            modifier = Modifier
                .clip(shape)
                .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
            shape = shape,
            color = bgColor,
            border = BorderStroke(1.5.dp, InkBlack)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelSmall,
                    color = textColor,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
                if (showEye) {
                    Icon(
                        imageVector = Icons.Outlined.Visibility,
                        contentDescription = null,
                        tint = textColor,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SmallActionSquare(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    bgColor: Color,
    tint: Color,
    contentDescription: String,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(8.dp)
    Box(modifier = Modifier.padding(end = 1.5.dp, bottom = 1.5.dp)) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .offset(x = 1.5.dp, y = 1.5.dp)
                .background(InkBlack, shape)
        )
        Surface(
            modifier = Modifier
                .size(28.dp)
                .clip(shape)
                .clickable(onClick = onClick),
            shape = shape,
            color = bgColor,
            border = BorderStroke(1.5.dp, InkBlack)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = contentDescription,
                    tint = tint,
                    modifier = Modifier.size(15.dp)
                )
            }
        }
    }
}
