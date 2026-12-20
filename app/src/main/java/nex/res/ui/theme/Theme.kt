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

private fun dynamicWithAmoled(base: ColorScheme, amoled: Boolean, accent: Color): ColorScheme {
    if (!amoled) return base
    val tint = accent
    fun blend(a: Color, b: Color, t: Float) = Color(
        red = a.red + (b.red - a.red) * t,
        green = a.green + (b.green - a.green) * t,
        blue = a.blue + (b.blue - a.blue) * t,
        alpha = 1f
    )
    return base.copy(
        background = Color.Black,
        surface = Color.Black,
        surfaceContainerLowest = blend(Color(0xFF0B0B0B), tint, 0.06f),
        surfaceContainerLow = blend(Color(0xFF0B0B0B), tint, 0.06f),
        surfaceContainer = blend(Color(0xFF101010), tint, 0.07f),
        surfaceContainerHigh = blend(Color(0xFF141414), tint, 0.08f),
        surfaceContainerHighest = blend(Color(0xFF181818), tint, 0.09f),
        outline = blend(Color(0xFF3A3A3A), tint, 0.18f),
        outlineVariant = blend(Color(0xFF242424), tint, 0.14f),
        secondaryContainer = blend(Color(0xFF151515), tint, 0.14f),
        onSecondaryContainer = base.onSecondaryContainer,
        onBackground = Color(0xFFECECEC),
        onSurface = Color(0xFFECECEC)
    )
}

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
            val dyn = if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            dynamicWithAmoled(dyn, amoled, dyn.primary)
        }
        else -> TonalPaletteGenerator.schemeFromSeed(paletteSeed(effectivePalette), dark = dark, amoled = amoled)
    }

    val accent = baseScheme.primary

    val cardContainer = when {
        liquidGlass && amoled -> blendColor(Color(0xFF0B0B0B), accent, 0.08f).copy(alpha = 0.82f)
        liquidGlass && dark -> baseScheme.surfaceContainerLow.copy(alpha = 0.72f)
        liquidGlass -> baseScheme.surfaceContainerLow.copy(alpha = 0.78f)
        amoled -> baseScheme.surfaceContainerLow
        else -> baseScheme.surfaceContainerLow
    }
    val cardBorder = when {
        liquidGlass && amoled -> blendColor(Color(0xFF3A3A3A), accent, 0.22f).copy(alpha = 0.75f)
        liquidGlass && dark -> baseScheme.outline.copy(alpha = 0.45f)
        liquidGlass -> baseScheme.outlineVariant.copy(alpha = 0.70f)
        amoled -> baseScheme.outlineVariant
        else -> baseScheme.outlineVariant.copy(alpha = 0.75f)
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
            colorScheme = baseScheme,
            typography = typographyFor(fontStyle),
            content = content
        )
    }
}

private fun blendColor(base: Color, accent: Color, t: Float): Color = Color(
    red = base.red + (accent.red - base.red) * t,
    green = base.green + (accent.green - base.green) * t,
    blue = base.blue + (accent.blue - base.blue) * t,
    alpha = 1f
)
