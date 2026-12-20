package nex.res.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import nex.res.data.AccentPalette
import nex.res.data.AppLanguage
import nex.res.data.FontStyleOption
import nex.res.data.PrivilegeStatus
import nex.res.data.ThemeMode
import nex.res.ui.GlassCard
import nex.res.ui.InfoRow
import nex.res.ui.PillButton
import nex.res.ui.PillOutlinedButton
import nex.res.ui.SectionTitle
import nex.res.ui.SegmentedPillOption
import nex.res.ui.theme.AmberPrimary
import nex.res.ui.theme.CobaltPrimary
import nex.res.ui.theme.CrimsonPrimary
import nex.res.ui.theme.CyanPrimary
import nex.res.ui.theme.EmeraldPrimary
import nex.res.ui.theme.IndigoPrimary
import nex.res.ui.theme.LimePrimary
import nex.res.ui.theme.OrangePrimary
import nex.res.ui.theme.PinkPrimary
import nex.res.ui.theme.PurplePrimary
import nex.res.ui.theme.TealPrimary
import nex.res.util.LocalAppStrings

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ScreenSettings(
    themeMode: ThemeMode,
    accentPalette: AccentPalette,
    language: AppLanguage,
    liquidGlass: Boolean,
    fontStyle: FontStyleOption,
    privilegeStatus: PrivilegeStatus,
    onThemeChange: (ThemeMode) -> Unit,
    onAccentChange: (AccentPalette) -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onLiquidGlassChange: (Boolean) -> Unit,
    onFontStyleChange: (FontStyleOption) -> Unit,
    onRequestPermission: () -> Unit,
    onRecheck: () -> Unit
) {
    val s = LocalAppStrings.current
    val accentOptions = remember {
        listOf(
            null to AccentPalette.DYNAMIC,
            CobaltPrimary to AccentPalette.COBALT,
            EmeraldPrimary to AccentPalette.EMERALD,
            PurplePrimary to AccentPalette.PURPLE,
            AmberPrimary to AccentPalette.AMBER,
            CrimsonPrimary to AccentPalette.CRIMSON,
            TealPrimary to AccentPalette.TEAL,
            PinkPrimary to AccentPalette.PINK,
            LimePrimary to AccentPalette.LIME,
            IndigoPrimary to AccentPalette.INDIGO,
            OrangePrimary to AccentPalette.ORANGE,
            CyanPrimary to AccentPalette.CYAN
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "title") {
            Text(s.navSettings, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground, maxLines = 1)
        }

        item(key = "theme") {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionTitle(s.settingsTheme)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SegmentedPillOption(themeMode == ThemeMode.SYSTEM, s.themeSystem, { onThemeChange(ThemeMode.SYSTEM) })
                        SegmentedPillOption(themeMode == ThemeMode.LIGHT, s.themeLight, { onThemeChange(ThemeMode.LIGHT) })
                        SegmentedPillOption(themeMode == ThemeMode.DARK, s.themeDark, { onThemeChange(ThemeMode.DARK) })
                        SegmentedPillOption(themeMode == ThemeMode.AMOLED, s.themeAmoled, { onThemeChange(ThemeMode.AMOLED) })
                    }
                }
            }
        }

        item(key = "visual") {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionTitle(s.settingsVisual)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(s.liquidGlass, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(s.liquidGlassDesc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        }
                        Switch(checked = liquidGlass, onCheckedChange = onLiquidGlassChange)
                    }
                }
            }
        }

        item(key = "accent") {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionTitle(s.settingsAccent)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        accentOptions.forEach { (color, palette) ->
                            val label = when (palette) {
                                AccentPalette.DYNAMIC -> s.accentDynamic
                                AccentPalette.COBALT -> "Cobalt"
                                AccentPalette.EMERALD -> "Emerald"
                                AccentPalette.PURPLE -> "Purple"
                                AccentPalette.AMBER -> "Amber"
                                AccentPalette.CRIMSON -> "Crimson"
                                AccentPalette.TEAL -> "Teal"
                                AccentPalette.PINK -> "Pink"
                                AccentPalette.LIME -> "Lime"
                                AccentPalette.INDIGO -> "Indigo"
                                AccentPalette.ORANGE -> "Orange"
                                AccentPalette.CYAN -> "Cyan"
                            }
                            AccentDot(color = color, label = label, selected = accentPalette == palette, onClick = { onAccentChange(palette) })
                        }
                    }
                }
            }
        }

        item(key = "language") {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionTitle(s.settingsLanguage)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        AppLanguage.entries.forEach { lang ->
                            SegmentedPillOption(language == lang, lang.label, { onLanguageChange(lang) })
                        }
                    }
                }
            }
        }

        item(key = "font") {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionTitle(s.settingsFont)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SegmentedPillOption(fontStyle == FontStyleOption.SYSTEM, s.fontSystem, { onFontStyleChange(FontStyleOption.SYSTEM) })
                        SegmentedPillOption(fontStyle == FontStyleOption.SANS_SERIF, s.fontSans, { onFontStyleChange(FontStyleOption.SANS_SERIF) })
                        SegmentedPillOption(fontStyle == FontStyleOption.SERIF, s.fontSerif, { onFontStyleChange(FontStyleOption.SERIF) })
                        SegmentedPillOption(fontStyle == FontStyleOption.MONOSPACE, s.fontMono, { onFontStyleChange(FontStyleOption.MONOSPACE) })
                        SegmentedPillOption(fontStyle == FontStyleOption.CURSIVE_DISPLAY, s.fontDisplay, { onFontStyleChange(FontStyleOption.CURSIVE_DISPLAY) })
                    }
                }
            }
        }

        item(key = "privileges") {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionTitle(s.settingsPrivileges)
                    val methodLabel = when (privilegeStatus) {
                        PrivilegeStatus.ROOT -> s.methodRoot
                        PrivilegeStatus.SHIZUKU -> s.methodShizuku
                        PrivilegeStatus.NONE -> s.methodNone
                        PrivilegeStatus.CHECKING -> s.statusChecking
                    }
                    InfoRow(s.activeMethod, methodLabel)
                    Text(s.privilegeHint, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        PillOutlinedButton(text = s.recheckPermissions, onClick = onRecheck, modifier = Modifier.weight(1f))
                        PillButton(text = s.grantPermission, onClick = onRequestPermission, modifier = Modifier.weight(1f), enabled = privilegeStatus != PrivilegeStatus.ROOT)
                    }
                }
            }
        }

        item(key = "bottom") { Spacer(Modifier.height(8.dp)) }
    }
}

@Composable
private fun AccentDot(color: Color?, label: String, selected: Boolean, onClick: () -> Unit) {
    val brush = if (color == null) Brush.sweepGradient(listOf(Color(0xFF4285F4), Color(0xFF34A853), Color(0xFFFBBC05), Color(0xFFEA4335), Color(0xFF4285F4))) else null
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(horizontal = 2.dp)) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .then(if (brush != null) Modifier.background(brush) else Modifier.background(color!!))
                .border(
                    width = if (selected) 2.dp else 1.dp,
                    color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                    shape = CircleShape
                )
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            if (selected) {
                Icon(Icons.Default.Check, contentDescription = label, tint = Color.White, modifier = Modifier.size(20.dp))
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, softWrap = false)
    }
}
