package com.jejakrp.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jejakrp.app.data.model.Transaction
import com.jejakrp.app.data.model.TransactionType
import com.jejakrp.app.ui.theme.ErrorCoral
import com.jejakrp.app.ui.theme.ErrorRed
import com.jejakrp.app.ui.theme.InkBlack
import com.jejakrp.app.ui.theme.InkVariant
import com.jejakrp.app.ui.theme.OutlineMuted
import com.jejakrp.app.ui.theme.OutlineVariant
import com.jejakrp.app.ui.theme.PastelLavender
import com.jejakrp.app.ui.theme.PrimaryPink
import com.jejakrp.app.ui.theme.PrimaryPinkLight
import com.jejakrp.app.ui.theme.PrimaryPlum
import com.jejakrp.app.ui.theme.SecondarySky
import com.jejakrp.app.ui.theme.SecondarySkyLight
import com.jejakrp.app.ui.theme.SecondaryTeal
import com.jejakrp.app.ui.theme.SurfaceLow
import com.jejakrp.app.ui.theme.SurfaceWhite
import com.jejakrp.app.ui.theme.isBoldUiStyle
import com.jejakrp.app.ui.util.formatRupiah
import com.jejakrp.app.ui.util.formatSignedRupiah

@Composable
fun TransactionRow(
    transaction: Transaction,
    modifier: Modifier = Modifier,
    compactMode: Boolean = true,
    onEditClick: (() -> Unit)? = null,
    onDeleteClick: (() -> Unit)? = null,
    onClick: (() -> Unit)? = null
) {
    val isIncome = transaction.type == TransactionType.INCOME
    val isTransfer = transaction.type == TransactionType.TRANSFER
    val amountColor = when {
        isIncome -> SecondaryTeal
        isTransfer -> PrimaryPlum
        else -> ErrorRed
    }
    val avatarBg = when {
        isTransfer -> PastelLavender
        isIncome -> if (compactMode) SecondarySkyLight else SecondarySky
        transaction.categoryId == "shopping" -> PrimaryPink
        transaction.categoryId == "transport" && !compactMode -> SecondarySkyLight
        else -> if (compactMode) ErrorCoral else PrimaryPinkLight
    }

    val isBold = isBoldUiStyle()
    var menuExpanded by remember { mutableStateOf(false) }

    JejakRpCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = if (compactMode) 14.dp else 18.dp,
        shadowOffset = 3.dp,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 11.dp),
        onClick = onClick ?: onEditClick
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
                Surface(
                    modifier = Modifier.size(42.dp),
                    shape = if (compactMode) CircleShape else RoundedCornerShape(14.dp),
                    color = avatarBg,
                    border = BorderStroke(
                        width = if (isBold) 1.5.dp else 1.dp,
                        color = if (isBold) InkBlack else OutlineVariant.copy(alpha = 0.7f)
                    )
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = transaction.emoji,
                            fontSize = 18.sp
                        )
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
                                shape = RoundedCornerShape(50),
                                color = SurfaceLow,
                                border = BorderStroke(
                                    width = if (isBold) 1.2.dp else 1.dp,
                                    color = if (isBold) InkBlack else OutlineVariant.copy(alpha = 0.75f)
                                )
                            ) {
                                Text(
                                    text = when {
                                        transaction.walletName.isBlank() && !transaction.destinationWalletName.isNullOrBlank() ->
                                            "Target → ${transaction.destinationWalletName}"
                                        !transaction.destinationWalletName.isNullOrBlank() ->
                                            "${transaction.walletName} → ${transaction.destinationWalletName}"
                                        else -> transaction.walletName
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = InkBlack,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(horizontalAlignment = Alignment.End) {
                val amountText = when {
                    isTransfer && transaction.targetId != null && !transaction.destinationWalletName.isNullOrBlank() ->
                        "+${formatRupiah(transaction.amount)}"
                    isTransfer && !transaction.destinationWalletName.isNullOrBlank() ->
                        formatRupiah(transaction.amount)
                    isTransfer ->
                        "-${formatRupiah(transaction.amount)}"
                    else ->
                        formatSignedRupiah(transaction.amount, isIncome)
                }
                Text(
                    text = amountText,
                    style = MaterialTheme.typography.titleMedium,
                    color = amountColor
                )
                Text(
                    text = if (compactMode) transaction.timeLabel else transaction.categoryName.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = OutlineMuted
                )
            }

            if (!compactMode && (onEditClick != null || onDeleteClick != null)) {
                Box {
                    IconButton(
                        onClick = { menuExpanded = true },
                        modifier = Modifier.size(30.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.MoreVert,
                            contentDescription = "Menu Transaksi",
                            tint = InkBlack,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false },
                        containerColor = SurfaceWhite
                    ) {
                        if (onEditClick != null) {
                            DropdownMenuItem(
                                text = { Text("Ubah", color = InkBlack) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Outlined.Edit,
                                        contentDescription = null,
                                        tint = InkBlack,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                onClick = {
                                    menuExpanded = false
                                    onEditClick()
                                }
                            )
                        }
                        if (onDeleteClick != null) {
                            DropdownMenuItem(
                                text = { Text("Hapus", color = ErrorRed) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Outlined.Delete,
                                        contentDescription = null,
                                        tint = ErrorRed,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                onClick = {
                                    menuExpanded = false
                                    onDeleteClick()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
