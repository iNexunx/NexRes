package nex.res.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import nex.res.data.AccentPalette
import nex.res.data.FontStyleOption
import nex.res.data.ThemeMode

data class NxResExtraColors(
    val isLiquidGlass: Boolean = false,
    val isAmoled: Boolean = false,
    val accent: Color = CobaltPrimary,
    val cardContainer: Color = Color.Unspecified,
    val cardBorder: Color = Color.Unspecified
)

val LocalNxResExtra = staticCompositionLocalOf { NxResExtraColors() }

private fun paletteSeed(p: AccentPalette): Color = when (p) {
    AccentPalette.DYNAMIC -> CobaltPrimary
    AccentPalette.COBALT -> CobaltPrimary
    AccentPalette.EMERALD -> EmeraldPrimary
    AccentPalette.PURPLE -> PurplePrimary
    AccentPalette.AMBER -> AmberPrimary
    AccentPalette.CRIMSON -> CrimsonPrimary
    AccentPalette.TEAL -> TealPrimary
    AccentPalette.PINK -> PinkPrimary
    AccentPalette.LIME -> LimePrimary
    AccentPalette.INDIGO -> IndigoPrimary
    AccentPalette.ORANGE -> OrangePrimary
    AccentPalette.CYAN -> CyanPrimary
}

private fun lightSchemeFor(p: AccentPalette): ColorScheme = lightColorScheme(
    primary = paletteSeed(p),
    secondary = when (p) {
        AccentPalette.EMERALD -> EmeraldSecondary
        AccentPalette.PURPLE -> PurpleSecondary
        AccentPalette.AMBER -> AmberSecondary
        AccentPalette.CRIMSON -> CrimsonSecondary
        AccentPalette.TEAL -> TealSecondary
        AccentPalette.PINK -> PinkSecondary
        AccentPalette.LIME -> LimeSecondary
        AccentPalette.INDIGO -> IndigoSecondary
        AccentPalette.ORANGE -> OrangeSecondary
        AccentPalette.CYAN -> CyanSecondary
        else -> CobaltSecondary
    }
)

private fun darkSchemeFor(p: AccentPalette): ColorScheme = darkColorScheme(
    primary = paletteSeed(p),
    secondary = when (p) {
        AccentPalette.EMERALD -> EmeraldSecondary
        AccentPalette.PURPLE -> PurpleSecondary
        AccentPalette.AMBER -> AmberSecondary
        AccentPalette.CRIMSON -> CrimsonSecondary
        AccentPalette.TEAL -> TealSecondary
        AccentPalette.PINK -> PinkSecondary
        AccentPalette.LIME -> LimeSecondary
        AccentPalette.INDIGO -> IndigoSecondary
        AccentPalette.ORANGE -> OrangeSecondary
        AccentPalette.CYAN -> CyanSecondary
        else -> CobaltSecondary
    }
)

@Composable
fun NxResTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    accentPalette: AccentPalette = AccentPalette.DYNAMIC,
    liquidGlass: Boolean = true,
    fontStyle: FontStyleOption = FontStyleOption.SYSTEM,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val dark = when (themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK, ThemeMode.AMOLED -> true
    }
    val amoled = themeMode == ThemeMode.AMOLED
    val context = LocalContext.current
    val supportsDynamic = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val effectivePalette = if (accentPalette == AccentPalette.DYNAMIC && !supportsDynamic) AccentPalette.COBALT else accentPalette

    val baseScheme: ColorScheme = when {
        effectivePalette == AccentPalette.DYNAMIC && supportsDynamic -> {
            if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        dark -> darkSchemeFor(effectivePalette)
        else -> lightSchemeFor(effectivePalette)
    }

    val scheme = when {
        amoled -> baseScheme.copy(
            background = AmoledBlack,
            surface = AmoledSurface,
            surfaceVariant = AmoledSurface2,
            surfaceContainer = AmoledSurface,
            surfaceContainerLow = AmoledSurface,
            surfaceContainerLowest = AmoledBlack,
            surfaceContainerHigh = AmoledSurface2,
            surfaceContainerHighest = Color(0xFF1C1C1C),
            onBackground = Color(0xFFECECEC),
            onSurface = Color(0xFFECECEC),
            outline = Color(0xFF2A2A2A),
            outlineVariant = Color(0xFF222222)
        )
        dark -> baseScheme.copy(
            background = if (effectivePalette == AccentPalette.DYNAMIC) baseScheme.background else DarkBackground,
            surface = if (effectivePalette == AccentPalette.DYNAMIC) baseScheme.surface else DarkSurface
        )
        else -> baseScheme.copy(
            background = if (effectivePalette == AccentPalette.DYNAMIC) baseScheme.background else LightBackground,
            surface = if (effectivePalette == AccentPalette.DYNAMIC) baseScheme.surface else LightSurface
        )
    }

    val accent = if (effectivePalette == AccentPalette.DYNAMIC && supportsDynamic) scheme.primary else paletteSeed(effectivePalette)

    val cardContainer = when {
        liquidGlass && amoled -> Color(0xCC0D0D0D)
        liquidGlass && dark -> scheme.surface.copy(alpha = 0.62f)
        liquidGlass -> scheme.surface.copy(alpha = 0.72f)
        amoled -> AmoledSurface
        else -> scheme.surface
    }
    val cardBorder = when {
        liquidGlass && amoled -> Color(0x33FFFFFF)
        liquidGlass && dark -> Color(0x33FFFFFF)
        liquidGlass -> Color(0x55FFFFFF)
        amoled -> Color(0xFF242424)
        else -> scheme.outlineVariant.copy(alpha = 0.6f)
    }

    CompositionLocalProvider(
        LocalNxResExtra provides NxResExtraColors(
            isLiquidGlass = liquidGlass,
            isAmoled = amoled,
            accent = accent,
            cardContainer = cardContainer,
            cardBorder = cardBorder
        )
    ) {
        MaterialTheme(
            colorScheme = scheme,
            typography = typographyFor(fontStyle),
            content = content
        )
    }
}
