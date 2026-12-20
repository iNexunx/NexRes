package com.nexun.nexres.ui.theme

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
import com.nexun.nexres.data.AccentPalette
import com.nexun.nexres.data.ThemeMode

data class NexResExtraColors(
    val isLiquidGlass: Boolean = false,
    val isAmoled: Boolean = false,
    val accent: Color = CobaltPrimary,
    val cardContainer: Color = Color.Unspecified,
    val cardBorder: Color = Color.Unspecified
)

val LocalNexResExtra = staticCompositionLocalOf { NexResExtraColors() }

private fun accentFor(palette: AccentPalette, fallback: Color): Color = when (palette) {
    AccentPalette.DYNAMIC -> fallback
    AccentPalette.COBALT -> CobaltPrimary
    AccentPalette.EMERALD -> EmeraldPrimary
    AccentPalette.PURPLE -> PurplePrimary
    AccentPalette.AMBER -> AmberPrimary
    AccentPalette.CRIMSON -> CrimsonPrimary
}

private fun lightSchemeFor(palette: AccentPalette): ColorScheme = when (palette) {
    AccentPalette.COBALT -> lightColorScheme(primary = CobaltPrimary, secondary = CobaltSecondary, tertiary = CobaltTertiary)
    AccentPalette.EMERALD -> lightColorScheme(primary = EmeraldPrimary, secondary = EmeraldSecondary, tertiary = EmeraldTertiary)
    AccentPalette.PURPLE -> lightColorScheme(primary = PurplePrimary, secondary = PurpleSecondary, tertiary = PurpleTertiary)
    AccentPalette.AMBER -> lightColorScheme(primary = AmberPrimary, secondary = AmberSecondary, tertiary = AmberTertiary)
    AccentPalette.CRIMSON -> lightColorScheme(primary = CrimsonPrimary, secondary = CrimsonSecondary, tertiary = CrimsonTertiary)
    AccentPalette.DYNAMIC -> lightColorScheme(primary = CobaltPrimary, secondary = CobaltSecondary, tertiary = CobaltTertiary)
}

private fun darkSchemeFor(palette: AccentPalette): ColorScheme = when (palette) {
    AccentPalette.COBALT -> darkColorScheme(primary = CobaltPrimary, secondary = CobaltSecondary, tertiary = CobaltTertiary)
    AccentPalette.EMERALD -> darkColorScheme(primary = EmeraldPrimary, secondary = EmeraldSecondary, tertiary = EmeraldTertiary)
    AccentPalette.PURPLE -> darkColorScheme(primary = PurplePrimary, secondary = PurpleSecondary, tertiary = PurpleTertiary)
    AccentPalette.AMBER -> darkColorScheme(primary = AmberPrimary, secondary = AmberSecondary, tertiary = AmberTertiary)
    AccentPalette.CRIMSON -> darkColorScheme(primary = CrimsonPrimary, secondary = CrimsonSecondary, tertiary = CrimsonTertiary)
    AccentPalette.DYNAMIC -> darkColorScheme(primary = CobaltPrimary, secondary = CobaltSecondary, tertiary = CobaltTertiary)
}

@Composable
fun NexResTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    accentPalette: AccentPalette = AccentPalette.DYNAMIC,
    liquidGlass: Boolean = true,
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
    val baseScheme: ColorScheme = when {
        accentPalette == AccentPalette.DYNAMIC && supportsDynamic -> {
            if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        dark -> darkSchemeFor(if (accentPalette == AccentPalette.DYNAMIC) AccentPalette.COBALT else accentPalette)
        else -> lightSchemeFor(if (accentPalette == AccentPalette.DYNAMIC) AccentPalette.COBALT else accentPalette)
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
            background = if (accentPalette == AccentPalette.DYNAMIC && supportsDynamic) baseScheme.background else DarkBackground,
            surface = if (accentPalette == AccentPalette.DYNAMIC && supportsDynamic) baseScheme.surface else DarkSurface
        )
        else -> baseScheme.copy(
            background = if (accentPalette == AccentPalette.DYNAMIC && supportsDynamic) baseScheme.background else LightBackground,
            surface = if (accentPalette == AccentPalette.DYNAMIC && supportsDynamic) baseScheme.surface else LightSurface
        )
    }

    val accent = when {
        accentPalette == AccentPalette.DYNAMIC && supportsDynamic -> scheme.primary
        accentPalette == AccentPalette.DYNAMIC -> CobaltPrimary
        else -> accentFor(accentPalette, CobaltPrimary)
    }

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

    val extra = NexResExtraColors(
        isLiquidGlass = liquidGlass,
        isAmoled = amoled,
        accent = accent,
        cardContainer = cardContainer,
        cardBorder = cardBorder
    )

    CompositionLocalProvider(LocalNexResExtra provides extra) {
        MaterialTheme(
            colorScheme = scheme,
            typography = Typography,
            content = content
        )
    }
}
