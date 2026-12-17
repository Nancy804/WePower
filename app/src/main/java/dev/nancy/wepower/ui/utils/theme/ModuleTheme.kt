package dev.nancy.wepower.ui.utils.theme

import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

/**
 * Material 3 theme for the module's own UI (settings page + module dialogs), driven by
 * [ThemeSettings]:
 *
 * - the palette style + color spec generated from the selected seed
 *   ([SeedResolver.customSeed]: wallpaper accent when 动态壁纸取色 is on, else the chosen seed color).
 * - refined neutral canvas and card surfaces for clean iOS/HyperOS-grade visual contrast.
 *
 * Re-themes live: every [ThemeSettings] value is observable, so a settings row change recomposes.
 *
 * NEVER CALL THIS INSIDE MODULE APP.
 */
@Composable
fun ModuleTheme(
    darkTheme: Boolean = ThemeSettings.themeMode.resolve(),
    content: @Composable () -> Unit
) {
    val context = LocalContext.current

    val baseScheme = SeedResolver.materialScheme(
        SeedResolver.customSeed(context, darkTheme),
        darkTheme,
    )
    val refinedScheme = if (darkTheme) {
        baseScheme.copy(
            background = Color(0xFF0B0D10),
            surface = Color(0xFF0B0D10),
            surfaceDim = Color(0xFF0B0D10),
            surfaceContainerLowest = Color(0xFF080A0D),
            surfaceContainerLow = Color(0xFF111419),
            surfaceContainer = Color(0xFF0B0D10),
            surfaceBright = Color(0xFF16191F),
            surfaceContainerHigh = Color(0xFF1C2028),
            surfaceContainerHighest = Color(0xFF242934),
            outlineVariant = Color(0xFF252A34),
        )
    } else {
        baseScheme.copy(
            background = Color(0xFFF2F4F7),
            surface = Color(0xFFF2F4F7),
            surfaceDim = Color(0xFFE6E9EF),
            surfaceContainerLowest = Color(0xFFFFFFFF),
            surfaceContainerLow = Color(0xFFF8FAFC),
            surfaceContainer = Color(0xFFF2F4F7),
            surfaceBright = Color(0xFFFFFFFF),
            surfaceContainerHigh = Color(0xFFECEFF4),
            surfaceContainerHighest = Color(0xFFE5E9F0),
            outlineVariant = Color(0xFFE5E7EB),
        )
    }

    MaterialExpressiveTheme(
        colorScheme = refinedScheme,
        motionScheme = MotionScheme.expressive(),
        content = content,
    )
}
