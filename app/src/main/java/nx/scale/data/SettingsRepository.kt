package nx.scale.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val accentPalette: AccentPalette = AccentPalette.DYNAMIC,
    val language: AppLanguage = AppLanguage.SPANISH,
    val liquidGlass: Boolean = true,
    val fontStyle: FontStyleOption = FontStyleOption.SYSTEM,
    val profiles: List<ResolutionProfile> = emptyList()
)

class SettingsRepository(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("nxscale_settings", Context.MODE_PRIVATE)

    fun readSnapshot(): AppSettings {
        val theme = runCatching { ThemeMode.valueOf(prefs.getString("theme_mode", ThemeMode.SYSTEM.name)!!) }.getOrDefault(ThemeMode.SYSTEM)
        val accent = runCatching { AccentPalette.valueOf(prefs.getString("accent_palette", AccentPalette.DYNAMIC.name)!!) }.getOrDefault(AccentPalette.DYNAMIC)
        val lang = AppLanguage.fromTag(prefs.getString("language", AppLanguage.SPANISH.tag) ?: AppLanguage.SPANISH.tag)
        val glass = prefs.getBoolean("liquid_glass", true)
        val font = runCatching { FontStyleOption.valueOf(prefs.getString("font_style", FontStyleOption.SYSTEM.name)!!) }.getOrDefault(FontStyleOption.SYSTEM)
        val profiles = decodeProfiles(prefs.getString("profiles_json", null))
        return AppSettings(theme, accent, lang, glass, font, profiles)
    }

    fun setThemeMode(mode: ThemeMode) { prefs.edit().putString("theme_mode", mode.name).apply() }
    fun setAccentPalette(palette: AccentPalette) { prefs.edit().putString("accent_palette", palette.name).apply() }
    fun setLanguage(language: AppLanguage) { prefs.edit().putString("language", language.tag).apply() }
    fun setLiquidGlass(enabled: Boolean) { prefs.edit().putBoolean("liquid_glass", enabled).apply() }
    fun setFontStyle(style: FontStyleOption) { prefs.edit().putString("font_style", style.name).apply() }

    fun saveProfile(name: String, width: Int, height: Int, density: Int): List<ResolutionProfile> {
        val current = decodeProfiles(prefs.getString("profiles_json", null)).toMutableList()
        current.add(ResolutionProfile(UUID.randomUUID().toString(), name.trim().ifBlank { "Profile" }, width, height, density))
        prefs.edit().putString("profiles_json", encodeProfiles(current)).apply()
        return current
    }

    fun deleteProfile(id: String): List<ResolutionProfile> {
        val current = decodeProfiles(prefs.getString("profiles_json", null)).filterNot { it.id == id }
        prefs.edit().putString("profiles_json", encodeProfiles(current)).apply()
        return current
    }

    private fun encodeProfiles(list: List<ResolutionProfile>): String {
        val arr = JSONArray()
        list.forEach { p ->
            arr.put(JSONObject().apply {
                put("id", p.id); put("name", p.name); put("width", p.width); put("height", p.height); put("density", p.density)
            })
        }
        return arr.toString()
    }

    private fun decodeProfiles(raw: String?): List<ResolutionProfile> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(ResolutionProfile(o.optString("id", UUID.randomUUID().toString()), o.optString("name", "Profile"), o.optInt("width", 1080), o.optInt("height", 1920), o.optInt("density", 420)))
                }
            }
        }.getOrElse { emptyList() }
    }
}
