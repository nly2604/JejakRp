package com.jejakrp.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.jejakrp.app.ui.theme.InkBlack
import com.jejakrp.app.ui.theme.InkVariant
import com.jejakrp.app.ui.theme.OutlineVariant
import com.jejakrp.app.ui.theme.PrimaryPlum
import com.jejakrp.app.ui.theme.SurfaceLow
import com.jejakrp.app.ui.theme.SurfaceWhite
import com.jejakrp.app.ui.theme.isBoldUiStyle
import com.jejakrp.app.ui.theme.neoBrutalShadow

@Composable
fun SegmentedTabs(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    selectedContainerColor: Color = PrimaryPlum,
    selectedContentColor: Color = Color.White,
    cornerRadius: Dp = 50.dp,
    shadowOffset: Dp = 0.dp
) {
    val isBold = isBoldUiStyle()
    val isPill = cornerRadius >= 30.dp
    val outerShape = RoundedCornerShape(cornerRadius)
    val innerShape = RoundedCornerShape(if (isPill) 50.dp else 14.dp)
    val effectiveSelectedColor = if (!isBold && selectedContainerColor == InkBlack) PrimaryPlum else selectedContainerColor
    val effectiveShadow = if (isBold) (if (shadowOffset > 0.dp) shadowOffset else 2.5.dp) else 0.dp

    Box(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (isBold && effectiveShadow > 0.dp) {
                    Modifier.neoBrutalShadow(
                        offset = effectiveShadow,
                        cornerRadius = cornerRadius,
                        isPill = isPill
                    )
                } else {
                    Modifier
                }
            ),
        propagateMinConstraints = true
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = outerShape,
            color = if (isBold) SurfaceWhite else SurfaceLow,
            border = if (isBold) {
                BorderStroke(2.dp, InkBlack)
            } else {
                BorderStroke(1.dp, OutlineVariant.copy(alpha = 0.75f))
            }
        ) {
            Row(
                modifier = Modifier.padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                options.forEachIndexed { index, title ->
                    val isSelected = index == selectedIndex
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(innerShape)
                            .clickable { onSelect(index) },
                        shape = innerShape,
                        color = if (isSelected) effectiveSelectedColor else Color.Transparent,
                        border = when {
                            isSelected && isBold -> BorderStroke(1.5.dp, InkBlack)
                            isSelected -> BorderStroke(1.dp, PrimaryPlum.copy(alpha = 0.25f))
                            else -> null
                        }
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 9.dp, horizontal = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isSelected) selectedContentColor else InkVariant,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}
