package nx.scale.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import nx.scale.data.AccentPalette
import nx.scale.data.AppLanguage
import nx.scale.data.FontStyleOption
import nx.scale.data.PrivilegeStatus
import nx.scale.data.ThemeMode
import nx.scale.ui.AppIcons
import nx.scale.ui.GlassCard
import nx.scale.ui.PillButton
import nx.scale.ui.PillOutlinedButton
import nx.scale.ui.SectionTitle
import nx.scale.ui.SegmentedPillOption
import nx.scale.ui.theme.AmberPrimary
import nx.scale.ui.theme.CobaltPrimary
import nx.scale.ui.theme.CrimsonPrimary
import nx.scale.ui.theme.CyanPrimary
import nx.scale.ui.theme.EmeraldPrimary
import nx.scale.ui.theme.IndigoPrimary
import nx.scale.ui.theme.LimePrimary
import nx.scale.ui.theme.OrangePrimary
import nx.scale.ui.theme.PinkPrimary
import nx.scale.ui.theme.PurplePrimary
import nx.scale.ui.theme.TealPrimary
import nx.scale.util.LocalAppStrings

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
    val accentName = when (accentPalette) {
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

    val scrollState = rememberScrollState()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .imePadding()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(s.navSettings, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground, maxLines = 1)

        // Theme: 4 chips in one row
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionTitle(s.settingsTheme)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    SegmentedPillOption(themeMode == ThemeMode.SYSTEM, s.themeSystem, { onThemeChange(ThemeMode.SYSTEM) }, Modifier.weight(1f))
                    SegmentedPillOption(themeMode == ThemeMode.LIGHT, s.themeLight, { onThemeChange(ThemeMode.LIGHT) }, Modifier.weight(1f))
                    SegmentedPillOption(themeMode == ThemeMode.DARK, s.themeDark, { onThemeChange(ThemeMode.DARK) }, Modifier.weight(1f))
                    SegmentedPillOption(themeMode == ThemeMode.AMOLED, s.themeAmoled, { onThemeChange(ThemeMode.AMOLED) }, Modifier.weight(1f))
                }
            }
        }

        // LiquidGlass single row
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(s.liquidGlass, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(s.liquidGlassDesc, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Switch(checked = liquidGlass, onCheckedChange = onLiquidGlassChange)
            }
        }

        // Accent color: 2 rows of 6 compact 28dp circles, no labels, selected name in header
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    SectionTitle(s.settingsAccent)
                    Text(accentName, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold, maxLines = 1)
                }
                val rows = accentOptions.chunked(6)
                rows.forEach { rowItems ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        rowItems.forEach { (color, palette) ->
                            AccentDot(color = color, selected = accentPalette == palette, onClick = { onAccentChange(palette) })
                        }
                    }
                }
            }
        }

        // Language + Font side by side dropdowns
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            GlassCard(modifier = Modifier.weight(1f)) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    SectionTitle(s.settingsLanguage)
                    CompactDropdown(
                        value = language.label,
                        options = AppLanguage.entries.map { it.label },
                        onSelect = { idx -> onLanguageChange(AppLanguage.entries[idx]) }
                    )
                }
            }
            GlassCard(modifier = Modifier.weight(1f)) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    SectionTitle(s.settingsFont)
                    val fontOptions = listOf(
                        FontStyleOption.SYSTEM to s.fontSystem,
                        FontStyleOption.SANS_SERIF to s.fontSans,
                        FontStyleOption.SERIF to s.fontSerif,
                        FontStyleOption.MONOSPACE to s.fontMono,
                        FontStyleOption.CURSIVE_DISPLAY to s.fontDisplay
                    )
                    val currentFontLabel = fontOptions.firstOrNull { it.first == fontStyle }?.second ?: s.fontSystem
                    CompactDropdown(
                        value = currentFontLabel,
                        options = fontOptions.map { it.second },
                        onSelect = { idx -> onFontStyleChange(fontOptions[idx].first) }
                    )
                }
            }
        }

        // Privileges compact 2 lines + action buttons in row
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionTitle(s.settingsPrivileges)
                val methodLabel = when (privilegeStatus) {
                    PrivilegeStatus.ROOT -> s.methodRoot
                    PrivilegeStatus.SHIZUKU -> s.methodShizuku
                    PrivilegeStatus.NONE -> s.methodNone
                    PrivilegeStatus.CHECKING -> s.statusChecking
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(s.activeMethod, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, modifier = Modifier.weight(1f))
                    Text(methodLabel, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary, maxLines = 1)
                }
                Text(s.privilegeHint, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    PillOutlinedButton(text = s.recheckPermissions, onClick = onRecheck, modifier = Modifier.weight(1f).height(36.dp), compact = true)
                    PillButton(text = s.grantPermission, onClick = onRequestPermission, modifier = Modifier.weight(1f).height(36.dp), compact = true, enabled = privilegeStatus != PrivilegeStatus.ROOT)
                }
            }
        }
    }
}

@Composable
private fun AccentDot(color: Color?, selected: Boolean, onClick: () -> Unit) {
    val brush = if (color == null) Brush.sweepGradient(listOf(Color(0xFF4285F4), Color(0xFF34A853), Color(0xFFFBBC05), Color(0xFFEA4335), Color(0xFF4285F4))) else null
    Box(
        modifier = Modifier
            .size(28.dp)
            .clip(CircleShape)
            .then(if (brush != null) Modifier.background(brush) else Modifier.background(color!!))
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                shape = CircleShape
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (selected) {
            Icon(AppIcons.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
        }
    }
}

@Composable
private fun CompactDropdown(value: String, options: List<String>, onSelect: (Int) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        OutlinedTextField(
            value = value,
            onValueChange = {},
            readOnly = true,
            singleLine = true,
            textStyle = MaterialTheme.typography.bodySmall,
            trailingIcon = {
                Text(if (expanded) "▲" else "▼", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            },
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = RoundedCornerShape(12.dp),
            enabled = false,
            colors = OutlinedTextFieldDefaults.colors(
                disabledTextColor = MaterialTheme.colorScheme.onSurface,
                disabledBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f),
                disabledTrailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                disabledContainerColor = Color.Transparent
            )
        )
        Box(modifier = Modifier.matchParentSize().clip(RoundedCornerShape(12.dp)).clickable { expanded = true })
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEachIndexed { index, option ->
                DropdownMenuItem(
                    text = { Text(option, maxLines = 1, style = MaterialTheme.typography.bodySmall) },
                    onClick = { onSelect(index); expanded = false }
                )
            }
        }
    }
}
