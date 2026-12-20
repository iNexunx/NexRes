package com.nexun.nexres.data

enum class ThemeMode { SYSTEM, LIGHT, DARK, AMOLED }

enum class AccentPalette { DYNAMIC, COBALT, EMERALD, PURPLE, AMBER, CRIMSON }

enum class AppLanguage(val tag: String) {
    SPANISH("es"),
    ENGLISH("en"),
    PORTUGUESE("pt");

    companion object {
        fun fromTag(tag: String): AppLanguage = entries.firstOrNull { it.tag == tag } ?: SPANISH
    }
}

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
    val density: Int,
    val isPreset: Boolean = false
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
