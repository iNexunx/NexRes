package nx.scale.data

enum class ThemeMode { SYSTEM, LIGHT, DARK, AMOLED }

enum class AccentPalette {
    DYNAMIC, COBALT, EMERALD, PURPLE, AMBER, CRIMSON,
    TEAL, PINK, LIME, INDIGO, ORANGE, CYAN
}

enum class AppLanguage(val tag: String, val label: String) {
    SPANISH("es", "Español"),
    ENGLISH("en", "English"),
    PORTUGUESE("pt", "Português"),
    FRENCH("fr", "Français"),
    GERMAN("de", "Deutsch"),
    ITALIAN("it", "Italiano"),
    JAPANESE("ja", "日本語"),
    KOREAN("ko", "한국어");

    companion object {
        fun fromTag(tag: String): AppLanguage = entries.firstOrNull { it.tag == tag } ?: SPANISH
    }
}

enum class FontStyleOption { SYSTEM, SANS_SERIF, SERIF, MONOSPACE, CURSIVE_DISPLAY }

enum class PrivilegeStatus { CHECKING, ROOT, SHIZUKU, NONE }

data class DisplayState(
    val physicalWidth: Int? = null,
    val physicalHeight: Int? = null,
    val overrideWidth: Int? = null,
    val overrideHeight: Int? = null,
    val physicalDensity: Int? = null,
    val overrideDensity: Int? = null
) {
    val currentWidth: Int? get() = overrideWidth ?: physicalWidth
    val currentHeight: Int? get() = overrideHeight ?: physicalHeight
    val currentDensity: Int? get() = overrideDensity ?: physicalDensity
}

data class ResolutionProfile(
    val id: String,
    val name: String,
    val width: Int,
    val height: Int,
    val density: Int
)

data class PendingChange(
    val previousWidth: Int?,
    val previousHeight: Int?,
    val previousDensity: Int?,
    val newWidth: Int?,
    val newHeight: Int?,
    val newDensity: Int?,
    val applyResolution: Boolean,
    val applyDensity: Boolean
)
