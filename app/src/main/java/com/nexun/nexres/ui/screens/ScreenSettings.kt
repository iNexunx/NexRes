package com.nexun.nexres.ui.screens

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nexun.nexres.data.AccentPalette
import com.nexun.nexres.data.AppLanguage
import com.nexun.nexres.data.PrivilegeStatus
import com.nexun.nexres.data.ThemeMode
import com.nexun.nexres.ui.GlassCard
import com.nexun.nexres.ui.InfoRow
import com.nexun.nexres.ui.PillButton
import com.nexun.nexres.ui.PillOutlinedButton
import com.nexun.nexres.ui.SectionTitle
import com.nexun.nexres.ui.SegmentedPillOption
import com.nexun.nexres.ui.theme.AmberPrimary
import com.nexun.nexres.ui.theme.CobaltPrimary
import com.nexun.nexres.ui.theme.CrimsonPrimary
import com.nexun.nexres.ui.theme.EmeraldPrimary
import com.nexun.nexres.ui.theme.PurplePrimary
import com.nexun.nexres.util.LocalAppStrings

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ScreenSettings(
    themeMode: ThemeMode,
    accentPalette: AccentPalette,
    language: AppLanguage,
    liquidGlass: Boolean,
    privilegeStatus: PrivilegeStatus,
    onThemeChange: (ThemeMode) -> Unit,
    onAccentChange: (AccentPalette) -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onLiquidGlassChange: (Boolean) -> Unit,
    onRequestPermission: () -> Unit,
    onRecheck: () -> Unit
) {
    val s = LocalAppStrings.current
    val scroll = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scroll)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = s.navSettings,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        // Theme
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

        // LiquidGlass
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionTitle(s.settingsVisual)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(s.liquidGlass, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                        Text(s.liquidGlassDesc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(checked = liquidGlass, onCheckedChange = onLiquidGlassChange)
                }
            }
        }

        // Accent color
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionTitle(s.settingsAccent)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    AccentDot(
                        color = null,
                        label = s.accentDynamic,
                        selected = accentPalette == AccentPalette.DYNAMIC,
                        onClick = { onAccentChange(AccentPalette.DYNAMIC) }
                    )
                    AccentDot(
                        color = CobaltPrimary,
                        label = s.accentCobalt,
                        selected = accentPalette == AccentPalette.COBALT,
                        onClick = { onAccentChange(AccentPalette.COBALT) }
                    )
                    AccentDot(
                        color = EmeraldPrimary,
                        label = s.accentEmerald,
                        selected = accentPalette == AccentPalette.EMERALD,
                        onClick = { onAccentChange(AccentPalette.EMERALD) }
                    )
                    AccentDot(
                        color = PurplePrimary,
                        label = s.accentPurple,
                        selected = accentPalette == AccentPalette.PURPLE,
                        onClick = { onAccentChange(AccentPalette.PURPLE) }
                    )
                    AccentDot(
                        color = AmberPrimary,
                        label = s.accentAmber,
                        selected = accentPalette == AccentPalette.AMBER,
                        onClick = { onAccentChange(AccentPalette.AMBER) }
                    )
                    AccentDot(
                        color = CrimsonPrimary,
                        label = s.accentCrimson,
                        selected = accentPalette == AccentPalette.CRIMSON,
                        onClick = { onAccentChange(AccentPalette.CRIMSON) }
                    )
                }
            }
        }

        // Language
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionTitle(s.settingsLanguage)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SegmentedPillOption(language == AppLanguage.SPANISH, s.langSpanish, { onLanguageChange(AppLanguage.SPANISH) })
                    SegmentedPillOption(language == AppLanguage.ENGLISH, s.langEnglish, { onLanguageChange(AppLanguage.ENGLISH) })
                    SegmentedPillOption(language == AppLanguage.PORTUGUESE, s.langPortuguese, { onLanguageChange(AppLanguage.PORTUGUESE) })
                }
            }
        }

        // Privileges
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
                Text(
                    s.privilegeHint,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    PillOutlinedButton(
                        text = s.recheckPermissions,
                        onClick = onRecheck,
                        modifier = Modifier.weight(1f)
                    )
                    PillButton(
                        text = s.grantPermission,
                        onClick = onRequestPermission,
                        modifier = Modifier.weight(1f),
                        enabled = privilegeStatus != PrivilegeStatus.ROOT
                    )
                }
            }
        }

        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun AccentDot(
    color: Color?,
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val brush = if (color == null) {
        Brush.sweepGradient(
            listOf(
                Color(0xFF4285F4),
                Color(0xFF34A853),
                Color(0xFFFBBC05),
                Color(0xFFEA4335),
                Color(0xFF4285F4)
            )
        )
    } else null

    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(horizontal = 2.dp)) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .then(
                    if (brush != null) Modifier.background(brush) else Modifier.background(color!!)
                )
                .border(
                    width = if (selected) 2.dp else 1.dp,
                    color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                    shape = CircleShape
                )
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            if (selected) {
                Icon(
                    Icons.Default.Check,
                    contentDescription = label,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = when (label) {
                "Dinámico", "Dynamic", "Dinâmico" -> "Auto"
                "Azul Cobalto", "Cobalt Blue" -> "Azul"
                "Esmeralda", "Emerald" -> "Green"
                "Púrpura Neón", "Neon Purple", "Roxo Neon" -> "Purple"
                "Ámbar", "Amber", "Âmbar" -> "Amber"
                "Carmesí", "Crimson", "Carmesim" -> "Red"
                else -> label.take(5)
            },
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
