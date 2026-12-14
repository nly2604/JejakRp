package com.jejakrp.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.jejakrp.app.ui.theme.InkBlack
import com.jejakrp.app.ui.theme.OutlineVariant
import com.jejakrp.app.ui.theme.PrimaryPlum
import com.jejakrp.app.ui.theme.SurfaceWhite

@Composable
fun JejakRpCard(
    modifier: Modifier = Modifier,
    containerColor: Color = SurfaceWhite,
    borderColor: Color = OutlineVariant,
    borderWidth: Dp = 1.dp,
    shadowOffset: Dp = 0.dp,
    cornerRadius: Dp = 20.dp,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val effectiveBorderColor = if (borderColor == InkBlack) {
        OutlineVariant.copy(alpha = 0.85f)
    } else {
        borderColor
    }
    val effectiveBorderWidth = if (borderWidth > 0.dp) borderWidth.coerceAtMost(1.5.dp) else 0.dp
    Surface(
        modifier = modifier
            .clip(shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = shape,
        color = containerColor,
        border = if (effectiveBorderWidth > 0.dp) BorderStroke(effectiveBorderWidth, effectiveBorderColor) else null,
        shadowElevation = if (shadowOffset > 0.dp) 1.dp else 0.dp
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            content = content
        )
    }
}

@Composable
fun JejakRpButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = PrimaryPlum,
    contentColor: Color = Color.White,
    borderColor: Color = InkBlack,
    shadowOffset: Dp = 0.dp,
    leadingIcon: (@Composable () -> Unit)? = null
) {
    val shape = RoundedCornerShape(50)
    val effectiveBorder = when {
        containerColor == SurfaceWhite && borderColor == InkBlack ->
            BorderStroke(1.2.dp, PrimaryPlum.copy(alpha = 0.3f))
        borderColor == InkBlack ->
            BorderStroke(1.5.dp, PrimaryPlum.copy(alpha = 0.65f))
        else ->
            BorderStroke(1.2.dp, borderColor)
    }
    Surface(
        modifier = modifier
            .defaultMinSize(minHeight = 46.dp)
            .clip(shape)
            .clickable(onClick = onClick),
        shape = shape,
        color = containerColor,
        border = effectiveBorder,
        shadowElevation = if (shadowOffset > 0.dp) 1.dp else 0.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 11.dp),
            horizontalArrangement = Arrangement.spacedBy(7.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (leadingIcon != null) {
                leadingIcon()
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = contentColor,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun JejakRpGradientButton(
    text: String,
    brush: Brush,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentColor: Color = InkBlack,
    shadowOffset: Dp = 0.dp
) {
    val shape = RoundedCornerShape(50)
    Box(
        modifier = modifier
            .defaultMinSize(minHeight = 50.dp)
            .clip(shape)
            .background(brush, shape)
            .border(1.2.dp, PrimaryPlum.copy(alpha = 0.4f), shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            color = contentColor,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun JejakRpOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = SurfaceWhite,
    contentColor: Color = PrimaryPlum,
    borderColor: Color = PrimaryPlum.copy(alpha = 0.35f),
    shadowOffset: Dp = 0.dp,
    leadingIcon: (@Composable () -> Unit)? = null
) {
    JejakRpButton(
        text = text,
        onClick = onClick,
        modifier = modifier,
        containerColor = containerColor,
        contentColor = if (contentColor == InkBlack && containerColor == SurfaceWhite) PrimaryPlum else contentColor,
        borderColor = borderColor,
        shadowOffset = shadowOffset,
        leadingIcon = leadingIcon
    )
}

@Composable
fun JejakRpChip(
    label: String,
    selected: Boolean = false,
    onClick: (() -> Unit)? = null,
    selectedColor: Color = PrimaryPlum,
    selectedTextColor: Color = Color.White,
    unselectedColor: Color = SurfaceWhite,
    unselectedTextColor: Color = InkBlack,
    shadowOffset: Dp = 0.dp,
    modifier: Modifier = Modifier,
    leadingContent: (@Composable RowScope.() -> Unit)? = null
) {
    val shape = RoundedCornerShape(50)
    val effectiveSelectedColor = if (selectedColor == InkBlack) PrimaryPlum else selectedColor
    val effectiveBorderColor = if (selected) {
        effectiveSelectedColor
    } else {
        OutlineVariant.copy(alpha = 0.85f)
    }
    Surface(
        modifier = modifier
            .clip(shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = shape,
        color = if (selected) effectiveSelectedColor else unselectedColor,
        border = BorderStroke(1.dp, effectiveBorderColor)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (leadingContent != null) {
                leadingContent()
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) selectedTextColor else unselectedTextColor,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
