package de.jendit.smartmirror.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.platform.LocalContext
import de.jendit.smartmirror.data.settings.MirrorThemeMode

@Immutable
data class DialogColorPalette(
    val background: Color,
    val header: Color,
    val card: Color,
    val border: Color,
    val accent: Color,
    val onAccent: Color,
    val primaryText: Color,
    val secondaryText: Color,
    val errorText: Color,
    val isHighContrastBorder: Boolean = false
)

@Immutable
data class MirrorVisuals(
    val themeMode: MirrorThemeMode = MirrorThemeMode.DARK,
    val useAlphaFade: Boolean = true,
    val weatherIconColorFilter: ColorFilter? = null,
    val dialogPalette: DialogColorPalette = DarkDialogPalette
) {
    fun temperatureColor(temp: Double): Color = when (themeMode) {
        MirrorThemeMode.DARK -> when {
            temp >= 25 -> temperatureHot
            temp >= 18 -> temperatureWarm
            temp >= 10 -> temperatureGood
            temp >= 0 -> temperatureCool
            temp < 0 -> temperatureCold
            else -> temperatureNeutral
        }
        MirrorThemeMode.LIGHT -> when {
            temp >= 25 -> lightTemperatureHot
            temp >= 18 -> lightTemperatureWarm
            temp >= 10 -> lightTemperatureGood
            temp >= 0 -> lightTemperatureCool
            temp < 0 -> lightTemperatureCold
            else -> lightTemperatureNeutral
        }
        MirrorThemeMode.E_INK -> Black
    }

    fun effectiveAlpha(requestedAlpha: Float): Float {
        return if (useAlphaFade) requestedAlpha else 1.0f
    }
}

val DarkDialogPalette = DialogColorPalette(
    background = Color(0xFF1E1E24),
    header = Color(0xFF272730),
    card = Color(0xFF2A2A34),
    border = Color(0xFF3E3E4C),
    accent = Color(0xFF8AB4F8),
    onAccent = Color(0xFF10131A),
    primaryText = Color(0xFFF2F2F7),
    secondaryText = Color(0xFFB4B4C4),
    errorText = Color(0xFFFF8A80),
    isHighContrastBorder = false
)

val LightDialogPalette = DialogColorPalette(
    background = Color(0xFFF2F4F8),
    header = Color(0xFFFFFFFF),
    card = Color(0xFFFFFFFF),
    border = Color(0xFFD1D5DB),
    accent = Color(0xFF1D4ED8),
    onAccent = Color(0xFFFFFFFF),
    primaryText = Color(0xFF111827),
    secondaryText = Color(0xFF4B5563),
    errorText = Color(0xFFB91C1C),
    isHighContrastBorder = false
)

val EInkDialogPalette = DialogColorPalette(
    background = Color(0xFFFFFFFF),
    header = Color(0xFFFFFFFF),
    card = Color(0xFFFFFFFF),
    border = Color(0xFF000000),
    accent = Color(0xFF000000),
    onAccent = Color(0xFFFFFFFF),
    primaryText = Color(0xFF000000),
    secondaryText = Color(0xFF000000),
    errorText = Color(0xFF000000),
    isHighContrastBorder = true
)

/**
 * Maps white cloud outlines (#F2F2F2) to dark slate (#334054), while keeping yellow sun (#FFF200 -> #E08701)
 * and cyan rain (#00AEEF -> #0380C7) colorful and readable on a white Light-Mode background.
 */
private val LightWeatherIconMatrix = ColorMatrix(
    floatArrayOf(
        -0.08f, 1.01f, -0.72f, 0f, 0f,
        -0.60f, 1.19f, -0.33f, 0f, 0f,
        -0.68f, 0.72f, 0.31f, 0f, 0f,
        0f, 0f, 0f, 1f, 0f
    )
)

val LocalMirrorVisuals = staticCompositionLocalOf { MirrorVisuals() }

private val DarkColorScheme = darkColorScheme(
    primary = Purple80,
    secondary = PurpleGrey80,
    tertiary = Pink80,
    background = Black,
    surface = Black,
    onBackground = White,
    onSurface = White
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF1D4ED8),
    secondary = PurpleGrey40,
    tertiary = Pink40,
    background = White,
    surface = White,
    onBackground = LightPrimaryText,
    onSurface = LightPrimaryText
)

private val EInkColorScheme = lightColorScheme(
    primary = Black,
    onPrimary = White,
    secondary = Black,
    onSecondary = White,
    tertiary = Black,
    background = White,
    surface = White,
    onBackground = Black,
    onSurface = Black
)

fun visualsForThemeMode(themeMode: MirrorThemeMode): MirrorVisuals = when (themeMode) {
    MirrorThemeMode.DARK -> MirrorVisuals(
        themeMode = MirrorThemeMode.DARK,
        useAlphaFade = true,
        weatherIconColorFilter = null,
        dialogPalette = DarkDialogPalette
    )
    MirrorThemeMode.LIGHT -> MirrorVisuals(
        themeMode = MirrorThemeMode.LIGHT,
        useAlphaFade = true,
        weatherIconColorFilter = ColorFilter.colorMatrix(LightWeatherIconMatrix),
        dialogPalette = LightDialogPalette
    )
    MirrorThemeMode.E_INK -> MirrorVisuals(
        themeMode = MirrorThemeMode.E_INK,
        useAlphaFade = false,
        weatherIconColorFilter = ColorFilter.tint(Black),
        dialogPalette = EInkDialogPalette
    )
}

@Composable
fun SmartMirrorTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    themeMode: MirrorThemeMode? = null,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val resolvedMode = themeMode ?: if (darkTheme) MirrorThemeMode.DARK else MirrorThemeMode.LIGHT

    val colorScheme = when {
        dynamicColor && themeMode == null -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        resolvedMode == MirrorThemeMode.DARK -> DarkColorScheme
        resolvedMode == MirrorThemeMode.LIGHT -> LightColorScheme
        resolvedMode == MirrorThemeMode.E_INK -> EInkColorScheme
        else -> DarkColorScheme
    }

    val visuals = visualsForThemeMode(resolvedMode)

    CompositionLocalProvider(LocalMirrorVisuals provides visuals) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
