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
    val isDark: Boolean = false,
    val accent: Color = CobaltPrimary,
    val tertiary: Color = Color(0xFF7C6EE6),
    val cardContainer: Color = Color.Unspecified,
    val cardBorder: Color = Color.Unspecified,
    val glassTop: Color = Color.White.copy(alpha = 0.14f),
    val glassBottom: Color = Color.Transparent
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
        onBackground = Color(0xFFF2F2F2),
        onSurface = Color(0xFFF2F2F2),
        onSurfaceVariant = Color(0xFFD0D0D0)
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
    val tertiary = baseScheme.tertiary

    // Liquid glass: real translucent material as requested
    val cardContainer = when {
        liquidGlass && !dark -> Color.White.copy(alpha = 0.62f)
        liquidGlass -> baseScheme.surfaceContainer.copy(alpha = 0.52f)
        amoled -> baseScheme.surfaceContainerLow
        else -> baseScheme.surfaceContainerLow
    }
    val cardBorder = when {
        liquidGlass -> Color.Transparent // drawn as gradient border in GlassCard
        amoled -> baseScheme.outlineVariant
        else -> baseScheme.outlineVariant.copy(alpha = 0.75f)
    }

    CompositionLocalProvider(
        LocalNxResExtra provides NxResExtraColors(
            isLiquidGlass = liquidGlass,
            isAmoled = amoled,
            isDark = dark,
            accent = accent,
            tertiary = tertiary,
            cardContainer = cardContainer,
            cardBorder = cardBorder,
            glassTop = Color.White.copy(alpha = if (dark) 0.14f else 0.22f),
            glassBottom = Color.Transparent
        )
    ) {
        MaterialTheme(
            colorScheme = baseScheme,
            typography = typographyFor(fontStyle),
            content = content
        )
    }
}
