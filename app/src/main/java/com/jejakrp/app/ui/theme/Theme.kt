package com.jejakrp.app.ui.theme

import android.content.Context
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class JejakRpUiStyle(val storageValue: String) {
    SOFT("soft"),
    BOLD("bold");

    companion object {
        fun fromStorage(raw: String?): JejakRpUiStyle =
            entries.firstOrNull { it.storageValue == raw } ?: SOFT
    }
}

val LocalJejakRpUiStyle = staticCompositionLocalOf { JejakRpUiStyle.SOFT }

@Composable
fun isBoldUiStyle(): Boolean = LocalJejakRpUiStyle.current == JejakRpUiStyle.BOLD

object UiStylePreferences {
    private const val PREFS_NAME = "jejakrp_ui_prefs"
    private const val KEY_UI_STYLE = "ui_style"

    fun load(context: Context): JejakRpUiStyle {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return JejakRpUiStyle.fromStorage(prefs.getString(KEY_UI_STYLE, null))
    }

    fun save(context: Context, style: JejakRpUiStyle) {
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_UI_STYLE, style.storageValue)
            .apply()
    }
}

fun Modifier.neoBrutalShadow(
    offset: Dp,
    cornerRadius: Dp = 20.dp,
    isPill: Boolean = false,
    shadowColor: Color = InkBlack
): Modifier {
    if (offset <= 0.dp) return this
    return this
        .drawBehind {
            val shadowPx = offset.toPx()
            val w = (size.width - shadowPx).coerceAtLeast(0f)
            val h = (size.height - shadowPx).coerceAtLeast(0f)
            if (w > 0f && h > 0f) {
                val rPx = if (isPill) h / 2f else minOf(cornerRadius.toPx(), h / 2f, w / 2f)
                drawRoundRect(
                    color = shadowColor,
                    topLeft = Offset(shadowPx, shadowPx),
                    size = Size(w, h),
                    cornerRadius = CornerRadius(rPx, rPx)
                )
                // Prevent semi-transparent cards/buttons from turning muddy against the shadow backing.
                drawRoundRect(
                    color = SurfaceCream,
                    topLeft = Offset.Zero,
                    size = Size(w, h),
                    cornerRadius = CornerRadius(rPx, rPx)
                )
            }
        }
        .padding(end = offset, bottom = offset)
}

private val JejakRpLightColorScheme = lightColorScheme(
    primary = PrimaryPlum,
    onPrimary = Color.White,
    primaryContainer = PrimaryPink,
    onPrimaryContainer = OnPrimaryPink,
    secondary = SecondaryTeal,
    onSecondary = Color.White,
    secondaryContainer = SecondarySky,
    onSecondaryContainer = OnSecondarySky,
    tertiary = OnTertiarySage,
    onTertiary = Color.White,
    tertiaryContainer = TertiarySageContainer,
    onTertiaryContainer = OnTertiarySage,
    background = SurfaceCream,
    onBackground = InkBlack,
    surface = SurfaceCream,
    onSurface = InkBlack,
    surfaceVariant = SurfaceLow,
    onSurfaceVariant = InkVariant,
    outline = OutlineMuted,
    outlineVariant = OutlineVariant,
    error = ErrorRed,
    onError = Color.White,
    errorContainer = ErrorCoral,
    onErrorContainer = OnErrorCoral
)

@Composable
fun JejakRpTheme(
    uiStyle: JejakRpUiStyle = JejakRpUiStyle.SOFT,
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalJejakRpUiStyle provides uiStyle) {
        MaterialTheme(
            colorScheme = JejakRpLightColorScheme,
            typography = JejakRpTypography,
            shapes = JejakRpShapes,
            content = content
        )
    }
}
