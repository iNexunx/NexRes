package nx.scale.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Lightweight Material 3-like tonal palette generator (pure Kotlin, no dependencies).
 * Generates a full ColorScheme from a seed color.
 */
object TonalPaletteGenerator {

    fun schemeFromSeed(seed: Color, dark: Boolean, amoled: Boolean): ColorScheme {
        val hsl = rgbToHsl(seed)
        val h = hsl[0]
        val s = hsl[1].coerceIn(0.20f, 1f)
        return if (dark) darkScheme(h, s, amoled) else lightScheme(h, s)
    }

    private fun lightScheme(h: Float, s: Float): ColorScheme {
        val primary = hslColor(h, s, 0.40f)
        val onPrimary = Color(0xFFFFFFFF)
        val primaryContainer = hslColor(h, (s * 0.60f).coerceAtMost(0.90f), 0.90f)
        val onPrimaryContainer = hslColor(h, s, 0.15f)
        val secondary = hslColor(h, (s * 0.45f).coerceIn(0.10f, 0.70f), 0.42f)
        val secondaryContainer = hslColor(h, (s * 0.35f).coerceIn(0.10f, 0.60f), 0.88f)
        val onSecondaryContainer = hslColor(h, (s * 0.40f).coerceIn(0.10f, 0.70f), 0.16f)
        val tertiary = hslColor((h + 45f) % 360f, (s * 0.55f).coerceIn(0.15f, 0.80f), 0.42f)
        val tertiaryContainer = hslColor((h + 45f) % 360f, (s * 0.35f).coerceIn(0.10f, 0.60f), 0.90f)
        val background = hslColor(h, (s * 0.18f).coerceIn(0.04f, 0.20f), 0.985f)
        val onBackground = hslColor(h, (s * 0.20f).coerceIn(0.02f, 0.20f), 0.10f)
        val surface = hslColor(h, (s * 0.16f).coerceIn(0.03f, 0.18f), 0.985f)
        val onSurface = onBackground
        val surfaceVariant = hslColor(h, (s * 0.20f).coerceIn(0.05f, 0.25f), 0.90f)
        val onSurfaceVariant = hslColor(h, (s * 0.20f).coerceIn(0.05f, 0.25f), 0.30f)
        val outline = hslColor(h, (s * 0.18f).coerceIn(0.04f, 0.22f), 0.55f)
        val outlineVariant = hslColor(h, (s * 0.16f).coerceIn(0.04f, 0.20f), 0.80f)

        return lightColorScheme(
            primary = primary,
            onPrimary = onPrimary,
            primaryContainer = primaryContainer,
            onPrimaryContainer = onPrimaryContainer,
            secondary = secondary,
            onSecondary = Color.White,
            secondaryContainer = secondaryContainer,
            onSecondaryContainer = onSecondaryContainer,
            tertiary = tertiary,
            onTertiary = Color.White,
            tertiaryContainer = tertiaryContainer,
            onTertiaryContainer = hslColor((h + 45f) % 360f, s * 0.4f, 0.15f),
            background = background,
            onBackground = onBackground,
            surface = surface,
            onSurface = onSurface,
            surfaceVariant = surfaceVariant,
            onSurfaceVariant = onSurfaceVariant,
            surfaceTint = primary,
            inverseSurface = hslColor(h, (s * 0.12f).coerceIn(0.02f, 0.15f), 0.20f),
            inverseOnSurface = hslColor(h, (s * 0.10f).coerceIn(0.02f, 0.12f), 0.95f),
            outline = outline,
            outlineVariant = outlineVariant,
            surfaceContainerLowest = hslColor(h, (s * 0.12f).coerceIn(0.03f, 0.16f), 1.0f),
            surfaceContainerLow = hslColor(h, (s * 0.18f).coerceIn(0.04f, 0.22f), 0.975f),
            surfaceContainer = hslColor(h, (s * 0.20f).coerceIn(0.05f, 0.24f), 0.96f),
            surfaceContainerHigh = hslColor(h, (s * 0.22f).coerceIn(0.05f, 0.26f), 0.94f),
            surfaceContainerHighest = hslColor(h, (s * 0.24f).coerceIn(0.06f, 0.28f), 0.92f),
        )
    }

    private fun darkScheme(h: Float, s: Float, amoled: Boolean): ColorScheme {
        val primary = hslColor(h, (s * 0.85f).coerceIn(0.25f, 1f), 0.72f)
        val onPrimary = hslColor(h, s, 0.18f)
        val primaryContainer = hslColor(h, (s * 0.70f).coerceIn(0.20f, 0.90f), 0.28f)
        val onPrimaryContainer = hslColor(h, (s * 0.50f).coerceIn(0.15f, 0.80f), 0.90f)
        val secondary = hslColor(h, (s * 0.35f).coerceIn(0.10f, 0.55f), 0.72f)
        val secondaryContainer = hslColor(h, (s * 0.45f).coerceIn(0.12f, 0.60f), 0.26f)
        val onSecondaryContainer = hslColor(h, (s * 0.30f).coerceIn(0.10f, 0.50f), 0.90f)
        val tertiary = hslColor((h + 45f) % 360f, (s * 0.45f).coerceIn(0.12f, 0.70f), 0.74f)
        val tertiaryContainer = hslColor((h + 45f) % 360f, (s * 0.40f).coerceIn(0.10f, 0.60f), 0.28f)

        val bgL = if (amoled) 0f else 0.075f
        val surfL = if (amoled) 0f else 0.10f
        val bgS = if (amoled) 0f else (s * 0.18f).coerceIn(0.04f, 0.20f)
        val surfS = if (amoled) 0f else (s * 0.16f).coerceIn(0.04f, 0.20f)

        val background = if (amoled) Color(0xFF000000) else hslColor(h, bgS, bgL)
        val surface = if (amoled) Color(0xFF000000) else hslColor(h, surfS, surfL)
        val onBackground = Color(0xFFECECEC)
        val onSurface = Color(0xFFECECEC)

        // AMOLED: tint surfaceContainerLow with accent at ~6%
        val amoledTint = hslColor(h, (s * 0.50f).coerceIn(0.15f, 0.70f), 0.55f)
        fun amoledContainer(baseL: Float): Color {
            val base = Color(0xFF0B0B0B)
            val t = 0.06f + (baseL * 0.02f)
            return blend(base, amoledTint, t)
        }

        val surfaceContainerLowest = if (amoled) amoledContainer(0f) else hslColor(h, surfS, 0.06f)
        val surfaceContainerLow = if (amoled) blend(Color(0xFF0B0B0B), amoledTint, 0.06f) else hslColor(h, (s * 0.18f).coerceIn(0.04f, 0.22f), 0.10f)
        val surfaceContainer = if (amoled) amoledContainer(0.01f) else hslColor(h, (s * 0.20f).coerceIn(0.05f, 0.24f), 0.12f)
        val surfaceContainerHigh = if (amoled) amoledContainer(0.02f) else hslColor(h, (s * 0.20f).coerceIn(0.05f, 0.24f), 0.15f)
        val surfaceContainerHighest = if (amoled) amoledContainer(0.03f) else hslColor(h, (s * 0.22f).coerceIn(0.05f, 0.26f), 0.18f)
        val surfaceVariant = if (amoled) blend(Color(0xFF141414), amoledTint, 0.08f) else hslColor(h, (s * 0.18f).coerceIn(0.05f, 0.22f), 0.24f)
        val onSurfaceVariant = hslColor(h, (s * 0.15f).coerceIn(0.04f, 0.20f), 0.78f)
        val outline = if (amoled) blend(Color(0xFF3A3A3A), amoledTint, 0.18f) else hslColor(h, (s * 0.14f).coerceIn(0.04f, 0.18f), 0.45f)
        val outlineVariant = if (amoled) blend(Color(0xFF242424), amoledTint, 0.14f) else hslColor(h, (s * 0.14f).coerceIn(0.04f, 0.18f), 0.30f)

        return darkColorScheme(
            primary = primary,
            onPrimary = onPrimary,
            primaryContainer = primaryContainer,
            onPrimaryContainer = onPrimaryContainer,
            secondary = secondary,
            onSecondary = hslColor(h, s * 0.3f, 0.16f),
            secondaryContainer = if (amoled) blend(Color(0xFF151515), amoledTint, 0.14f) else secondaryContainer,
            onSecondaryContainer = onSecondaryContainer,
            tertiary = tertiary,
            onTertiary = hslColor((h + 45f) % 360f, s * 0.3f, 0.16f),
            tertiaryContainer = tertiaryContainer,
            onTertiaryContainer = hslColor((h + 45f) % 360f, s * 0.3f, 0.90f),
            background = background,
            onBackground = onBackground,
            surface = surface,
            onSurface = onSurface,
            surfaceVariant = surfaceVariant,
            onSurfaceVariant = onSurfaceVariant,
            surfaceTint = primary,
            inverseSurface = hslColor(h, (s * 0.10f).coerceIn(0.02f, 0.12f), 0.90f),
            inverseOnSurface = hslColor(h, (s * 0.12f).coerceIn(0.02f, 0.15f), 0.20f),
            outline = outline,
            outlineVariant = outlineVariant,
            surfaceContainerLowest = surfaceContainerLowest,
            surfaceContainerLow = surfaceContainerLow,
            surfaceContainer = surfaceContainer,
            surfaceContainerHigh = surfaceContainerHigh,
            surfaceContainerHighest = surfaceContainerHighest,
        )
    }

    private fun blend(base: Color, accent: Color, t: Float): Color {
        val clamped = t.coerceIn(0f, 1f)
        return Color(
            red = base.red + (accent.red - base.red) * clamped,
            green = base.green + (accent.green - base.green) * clamped,
            blue = base.blue + (accent.blue - base.blue) * clamped,
            alpha = 1f
        )
    }

    private fun hslColor(h: Float, s: Float, l: Float): Color {
        val rgb = hslToRgb(h, s.coerceIn(0f, 1f), l.coerceIn(0f, 1f))
        return Color(rgb[0], rgb[1], rgb[2], 1f)
    }

    private fun rgbToHsl(color: Color): FloatArray {
        val r = color.red; val g = color.green; val b = color.blue
        val maxC = max(r, max(g, b)); val minC = min(r, min(g, b))
        val l = (maxC + minC) / 2f
        val d = maxC - minC
        if (d == 0f) return floatArrayOf(0f, 0f, l)
        val s = if (l > 0.5f) d / (2f - maxC - minC) else d / (maxC + minC)
        val h = when (maxC) {
            r -> ((g - b) / d + (if (g < b) 6f else 0f)) * 60f
            g -> ((b - r) / d + 2f) * 60f
            else -> ((r - g) / d + 4f) * 60f
        }
        return floatArrayOf(h % 360f, s, l)
    }

    private fun hslToRgb(h: Float, s: Float, l: Float): FloatArray {
        if (s == 0f) return floatArrayOf(l, l, l)
        val q = if (l < 0.5f) l * (1f + s) else l + s - l * s
        val p = 2f * l - q
        val hk = h / 360f
        fun hue2rgb(t0: Float): Float {
            var t = t0
            if (t < 0f) t += 1f
            if (t > 1f) t -= 1f
            return when {
                t < 1f / 6f -> p + (q - p) * 6f * t
                t < 1f / 2f -> q
                t < 2f / 3f -> p + (q - p) * (2f / 3f - t) * 6f
                else -> p
            }
        }
        return floatArrayOf(hue2rgb(hk + 1f / 3f), hue2rgb(hk), hue2rgb(hk - 1f / 3f))
    }
}
