@file:OptIn(androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)

package ai.devcodex.agent.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

enum class ColorMode { SYSTEM, LIGHT, DARK }

data class ThemePrefs(
    val presetId2: String = "claude",
    val colorMode: ColorMode = ColorMode.SYSTEM,
    val dynamicColor: Boolean = false,
    val amoled: Boolean = false,
    val appFont: String = "gsf",      // gsf | system
    val chatFont: String = "gsf",     // gsf | mono | system
)

private val AMOLED_BG = Color(0xFF000000)

/**
 * M3E 形状刻度（8 档）：
 * none=0 / extraSmall=4 / small=8 / medium=12 / large=16 /
 * largeIncreased=20(M3E 新增) / extraLarge=28 / extraLargeIncreased=32(M3E 新增) / extraExtraLarge=48(M3E 新增)
 */
val DcShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    largeIncreased = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
    extraLargeIncreased = RoundedCornerShape(32.dp),
    extraExtraLarge = RoundedCornerShape(48.dp),
)

@Composable
fun DcTheme(
    prefs: ThemePrefs,
    content: @Composable () -> Unit,
) {
    val darkTheme = when (prefs.colorMode) {
        ColorMode.SYSTEM -> isSystemInDarkTheme()
        ColorMode.LIGHT -> false
        ColorMode.DARK -> true
    }
    val base: ColorScheme = if (prefs.dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val ctx = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(ctx) else dynamicLightColorScheme(ctx)
    } else {
        findPresetTheme(prefs.presetId2).scheme(darkTheme)
    }
    val scheme = if (darkTheme && prefs.amoled) {
        base.copy(
            background = AMOLED_BG,
            surface = AMOLED_BG,
            surfaceContainerLowest = AMOLED_BG,
            surfaceContainerLow = Color(0xFF0A0A0A),
        )
    } else base

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? android.app.Activity)?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !darkTheme
            controller.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    MaterialExpressiveTheme(
        colorScheme = scheme,
        motionScheme = MotionScheme.expressive(),
        typography = dcTypography(appFont = prefs.appFont, chatFont = prefs.chatFont),
        shapes = DcShapes,
        content = content,
    )
}
