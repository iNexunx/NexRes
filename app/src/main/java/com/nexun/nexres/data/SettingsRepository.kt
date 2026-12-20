package com.nexun.nexres.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

private val Context.dataStore by preferencesDataStore(name = "nexres_settings")

data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val accentPalette: AccentPalette = AccentPalette.DYNAMIC,
    val language: AppLanguage = AppLanguage.SPANISH,
    val liquidGlass: Boolean = true,
    val profiles: List<ResolutionProfile> = emptyList()
)

class SettingsRepository(private val context: Context) {

    private object Keys {
        val THEME = stringPreferencesKey("theme_mode")
        val ACCENT = stringPreferencesKey("accent_palette")
        val LANGUAGE = stringPreferencesKey("language")
        val LIQUID_GLASS = booleanPreferencesKey("liquid_glass")
        val PROFILES = stringPreferencesKey("profiles_json")
    }

    val settingsFlow: Flow<AppSettings> = context.dataStore.data.map { prefs ->
        val theme = runCatching { ThemeMode.valueOf(prefs[Keys.THEME] ?: ThemeMode.SYSTEM.name) }
            .getOrDefault(ThemeMode.SYSTEM)
        val accent = runCatching { AccentPalette.valueOf(prefs[Keys.ACCENT] ?: AccentPalette.DYNAMIC.name) }
            .getOrDefault(AccentPalette.DYNAMIC)
        val lang = AppLanguage.fromTag(prefs[Keys.LANGUAGE] ?: AppLanguage.SPANISH.tag)
        val glass = prefs[Keys.LIQUID_GLASS] ?: true
        val profiles = decodeProfiles(prefs[Keys.PROFILES])
        AppSettings(theme, accent, lang, glass, profiles)
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME] = mode.name }
    }

    suspend fun setAccentPalette(palette: AccentPalette) {
        context.dataStore.edit { it[Keys.ACCENT] = palette.name }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { it[Keys.LANGUAGE] = language.tag }
    }

    suspend fun setLiquidGlass(enabled: Boolean) {
        context.dataStore.edit { it[Keys.LIQUID_GLASS] = enabled }
    }

    suspend fun saveProfile(name: String, width: Int, height: Int, density: Int) {
        context.dataStore.edit { prefs ->
            val current = decodeProfiles(prefs[Keys.PROFILES]).toMutableList()
            current.add(
                ResolutionProfile(
                    id = UUID.randomUUID().toString(),
                    name = name.trim().ifBlank { "Perfil" },
                    width = width,
                    height = height,
                    density = density,
                    isPreset = false
                )
            )
            prefs[Keys.PROFILES] = encodeProfiles(current)
        }
    }

    suspend fun deleteProfile(id: String) {
        context.dataStore.edit { prefs ->
            val current = decodeProfiles(prefs[Keys.PROFILES]).filterNot { it.id == id || it.isPreset && false }
            prefs[Keys.PROFILES] = encodeProfiles(current.filterNot { it.id == id })
        }
    }

    private fun encodeProfiles(list: List<ResolutionProfile>): String {
        val arr = JSONArray()
        list.forEach { p ->
            arr.put(JSONObject().apply {
                put("id", p.id)
                put("name", p.name)
                put("width", p.width)
                put("height", p.height)
                put("density", p.density)
                put("isPreset", p.isPreset)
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
                    add(
                        ResolutionProfile(
                            id = o.optString("id", UUID.randomUUID().toString()),
                            name = o.optString("name", "Perfil"),
                            width = o.optInt("width", 1080),
                            height = o.optInt("height", 1920),
                            density = o.optInt("density", 420),
                            isPreset = o.optBoolean("isPreset", false)
                        )
                    )
                }
            }
        }.getOrElse { emptyList() }
    }
}
