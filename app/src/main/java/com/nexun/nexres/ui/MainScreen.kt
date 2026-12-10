package com.nexun.nexres.ui

import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.exclude
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.nexun.nexres.Backend
import com.nexun.nexres.R
import com.nexun.nexres.ShizukuState
import com.nexun.nexres.UiState
import com.nexun.nexres.data.Accent
import com.nexun.nexres.data.AppSettings
import com.nexun.nexres.data.FontChoice
import com.nexun.nexres.data.Preset
import com.nexun.nexres.data.ThemeMode
import com.nexun.nexres.data.ThemeStyle
import com.nexun.nexres.ui.theme.AccentPalettes
import com.nexun.nexres.ui.theme.nexResTokens

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    state: UiState,
    presets: List<Preset>,
    settings: AppSettings,
    onRefresh: () -> Unit,
    onGrant: () -> Unit,
    onOpenShizuku: () -> Unit,
    onGetShizuku: () -> Unit,
    onApply: () -> Unit,
    onReset: () -> Unit,
    onWidth: (String) -> Unit,
    onHeight: (String) -> Unit,
    onDensity: (String) -> Unit,
    onPresetName: (String) -> Unit,
    onSavePreset: () -> Unit,
    onApplyPreset: (Preset) -> Unit,
    onDeletePreset: (Preset) -> Unit,
    onStyle: (ThemeStyle) -> Unit,
    onThemeMode: (ThemeMode) -> Unit,
    onAccent: (Accent) -> Unit,
    onFont: (FontChoice) -> Unit,
    onLanguage: (String) -> Unit,
    onDynamicColor: (Boolean) -> Unit,
    onConsumeMessage: () -> Unit,
) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    val snack = remember { SnackbarHostState() }
    val ctx = LocalContext.current
    val msg = state.message

    LaunchedEffect(msg) {
        if (msg != null) {
            val text = msg.text ?: msg.res?.let { ctx.getString(it, *msg.args.toTypedArray()) } ?: return@LaunchedEffect
            snack.showSnackbar(text)
            onConsumeMessage()
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing.exclude(WindowInsets.ime),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainerLow
                ),
                title = {
                    Text(
                        stringResource(R.string.app_name),
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                actions = {
                    BackendBadge(state = state)
                    Spacer(Modifier.size(8.dp))
                    Surface(
                        onClick = onRefresh,
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh
                    ) {
                        Icon(
                            Icons.Rounded.Refresh,
                            contentDescription = stringResource(R.string.action_refresh),
                            modifier = Modifier.padding(10.dp).size(20.dp),
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Spacer(Modifier.size(4.dp))
                }
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                tonalElevation = 0.dp
            ) {
                val navColors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    selectedTextColor = MaterialTheme.colorScheme.onSurface,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                NavigationBarItem(
                    selected = tab == 0,
                    onClick = { tab = 0 },
                    icon = { Icon(Icons.Rounded.PhoneAndroid, null) },
                    label = {
                        Text(
                            stringResource(R.string.tab_display),
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    colors = navColors
                )
                NavigationBarItem(
                    selected = tab == 1,
                    onClick = { tab = 1 },
                    icon = { Icon(Icons.Rounded.Settings, null) },
                    label = {
                        Text(
                            stringResource(R.string.tab_settings),
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    colors = navColors
                )
            }
        },
        snackbarHost = { SnackbarHost(snack, modifier = Modifier.imePadding()) }
    ) { inner ->
        if (tab == 0) {
            DisplayTab(
                inner = inner,
                state = state,
                presets = presets,
                settings = settings,
                onGrant = onGrant,
                onOpenShizuku = onOpenShizuku,
                onGetShizuku = onGetShizuku,
                onApply = onApply,
                onReset = onReset,
                onWidth = onWidth,
                onHeight = onHeight,
                onDensity = onDensity,
                onPresetName = onPresetName,
                onSavePreset = onSavePreset,
                onApplyPreset = onApplyPreset,
                onDeletePreset = onDeletePreset,
            )
        } else {
            SettingsTab(
                inner = inner,
                settings = settings,
                onStyle = onStyle,
                onThemeMode = onThemeMode,
                onAccent = onAccent,
                onFont = onFont,
                onLanguage = onLanguage,
                onDynamicColor = onDynamicColor,
            )
        }
    }
}

@Composable
private fun BackendBadge(state: UiState) {
    val (label, bg, fg) = when (state.backend) {
        Backend.SHIZUKU -> Triple(
            stringResource(R.string.backend_shizuku),
            MaterialTheme.colorScheme.primaryContainer,
            MaterialTheme.colorScheme.onPrimaryContainer
        )

        Backend.ROOT -> Triple(
            stringResource(R.string.backend_root_su),
            MaterialTheme.colorScheme.tertiaryContainer,
            MaterialTheme.colorScheme.onTertiaryContainer
        )

        Backend.NONE -> Triple(
            stringResource(R.string.backend_none),
            MaterialTheme.colorScheme.errorContainer,
            MaterialTheme.colorScheme.onErrorContainer
        )
    }
    Surface(color = bg, shape = CircleShape) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            style = MaterialTheme.typography.labelMedium,
            color = fg,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun DisplayTab(
    inner: PaddingValues,
    state: UiState,
    presets: List<Preset>,
    settings: AppSettings,
    onGrant: () -> Unit,
    onOpenShizuku: () -> Unit,
    onGetShizuku: () -> Unit,
    onApply: () -> Unit,
    onReset: () -> Unit,
    onWidth: (String) -> Unit,
    onHeight: (String) -> Unit,
    onDensity: (String) -> Unit,
    onPresetName: (String) -> Unit,
    onSavePreset: () -> Unit,
    onApplyPreset: (Preset) -> Unit,
    onDeletePreset: (Preset) -> Unit,
) {
    val tokens = nexResTokens(settings.themeStyle)
    val scroll = rememberScrollState()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(inner)
            .verticalScroll(scroll)
            .imePadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        StatusCard(state = state, onGrant = onGrant, onOpenShizuku = onOpenShizuku, onGetShizuku = onGetShizuku)

        SectionLabel(
            icon = { Icon(Icons.Rounded.PhoneAndroid, null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary) },
            text = stringResource(R.string.section_current)
        )
        NexusCard(shape = tokens.cardShape) {
            if (state.display != null) {
                val info = state.display
                InfoRow(stringResource(R.string.label_physical), "${info.physicalWidth} × ${info.physicalHeight}")
                InfoRow(stringResource(R.string.label_current), "${info.currentWidth} × ${info.currentHeight}")
                InfoRow(stringResource(R.string.label_density), "${info.currentDensity} dpi")
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (state.isInitializing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    } else {
                        Icon(Icons.Rounded.Info, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                    }
                    Text(
                        text = stringResource(R.string.status_checking),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        SectionLabel(
            icon = { Icon(Icons.Rounded.Tune, null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary) },
            text = stringResource(R.string.section_custom)
        )
        NexusCard(shape = tokens.cardShape) {
            Text(
                stringResource(R.string.section_custom_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = state.width,
                    onValueChange = onWidth,
                    label = { Text(stringResource(R.string.width), maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = MaterialTheme.shapes.medium
                )
                OutlinedTextField(
                    value = state.height,
                    onValueChange = onHeight,
                    label = { Text(stringResource(R.string.height), maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = MaterialTheme.shapes.medium
                )
            }
            OutlinedTextField(
                value = state.density,
                onValueChange = onDensity,
                label = { Text(stringResource(R.string.density), maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = MaterialTheme.shapes.medium
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onApply,
                    enabled = !state.busy,
                    modifier = Modifier.weight(1f).heightIn(min = 46.dp),
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Icon(Icons.Rounded.Check, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(6.dp))
                    Text(stringResource(R.string.action_apply), maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                }
                FilledTonalButton(
                    onClick = onReset,
                    enabled = !state.busy,
                    modifier = Modifier.weight(1f).heightIn(min = 46.dp),
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Icon(Icons.Rounded.RestartAlt, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(6.dp))
                    Text(stringResource(R.string.action_reset), maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                }
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = state.presetName,
                    onValueChange = onPresetName,
                    label = { Text(stringResource(R.string.preset_name), maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium
                )
                FilledTonalButton(
                    onClick = onSavePreset,
                    modifier = Modifier.heightIn(min = 46.dp),
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Text(stringResource(R.string.action_save), maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                }
            }
        }

        SectionLabel(
            icon = { Icon(Icons.Rounded.CheckCircle, null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary) },
            text = stringResource(R.string.section_presets)
        )
        if (presets.isEmpty()) {
            NexusCard(shape = tokens.cardShape) {
                Text(
                    stringResource(R.string.presets_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        } else {
            presets.forEach { p ->
                PresetRow(
                    preset = p,
                    onApply = { onApplyPreset(p) },
                    onDelete = { onDeletePreset(p) },
                    shape = tokens.cardShape
                )
            }
        }
        Spacer(Modifier.size(8.dp))
    }
}

@Composable
private fun StatusCard(
    state: UiState,
    onGrant: () -> Unit,
    onOpenShizuku: () -> Unit,
    onGetShizuku: () -> Unit,
) {
    val (icon, iconTint, titleRes, detailRes) = when {
        state.backend == Backend.ROOT && state.shizuku == ShizukuState.DENIED ->
            Quad(Icons.Rounded.WarningAmber, MaterialTheme.colorScheme.tertiary, R.string.status_root_active_title, R.string.status_root_shizuku_denied_detail)
        state.backend == Backend.ROOT ->
            Quad(Icons.Rounded.CheckCircle, MaterialTheme.colorScheme.tertiary, R.string.status_root_active_title, R.string.status_root_active_detail)
        state.shizuku == ShizukuState.READY ->
            Quad(Icons.Rounded.CheckCircle, MaterialTheme.colorScheme.primary, R.string.status_shizuku_ready_title, R.string.status_shizuku_ready_detail)
        state.shizuku == ShizukuState.NOT_INSTALLED ->
            Quad(Icons.Rounded.Info, MaterialTheme.colorScheme.error, R.string.status_shizuku_not_installed_title, R.string.status_shizuku_not_installed_detail)
        state.shizuku == ShizukuState.STOPPED ->
            Quad(Icons.Rounded.Info, MaterialTheme.colorScheme.error, R.string.status_shizuku_stopped_title2, R.string.status_shizuku_stopped_detail2)
        state.shizuku == ShizukuState.DENIED ->
            Quad(Icons.Rounded.WarningAmber, MaterialTheme.colorScheme.error, R.string.status_shizuku_denied_title2, R.string.status_shizuku_denied_detail2)
        else ->
            Quad(Icons.Rounded.Info, MaterialTheme.colorScheme.error, R.string.status_no_access_title, R.string.status_no_access_detail)
    }

    NexusCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(iconTint.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = iconTint, modifier = Modifier.size(22.dp))
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    stringResource(titleRes),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    stringResource(detailRes),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        when {
            state.backend == Backend.ROOT && state.shizuku == ShizukuState.DENIED -> {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    FilledTonalButton(
                        onClick = onGrant,
                        shape = CircleShape,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        modifier = Modifier.heightIn(min = 38.dp)
                    ) {
                        Text(
                            stringResource(R.string.action_grant_shizuku),
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            state.backend != Backend.ROOT && state.shizuku == ShizukuState.NOT_INSTALLED -> {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ActionPill(onClick = onGetShizuku, label = stringResource(R.string.action_get_shizuku), primary = true, modifier = Modifier.weight(1f))
                    ActionPill(onClick = onOpenShizuku, label = stringResource(R.string.action_open_shizuku), primary = false, modifier = Modifier.weight(1f))
                }
            }

            state.backend != Backend.ROOT && state.shizuku == ShizukuState.STOPPED -> {
                ActionPill(onClick = onOpenShizuku, label = stringResource(R.string.action_open_shizuku), primary = true, modifier = Modifier.fillMaxWidth())
            }

            state.backend != Backend.ROOT && state.shizuku == ShizukuState.DENIED -> {
                ActionPill(onClick = onGrant, label = stringResource(R.string.action_grant), primary = true, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

@Composable
private fun ActionPill(onClick: () -> Unit, label: String, primary: Boolean, modifier: Modifier = Modifier) {
    if (primary) {
        Button(
            onClick = onClick,
            modifier = modifier.heightIn(min = 42.dp),
            shape = CircleShape,
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Text(label, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
        }
    } else {
        OutlinedButton(
            onClick = onClick,
            modifier = modifier.heightIn(min = 42.dp),
            shape = CircleShape,
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Text(label, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun SettingsTab(
    inner: PaddingValues,
    settings: AppSettings,
    onStyle: (ThemeStyle) -> Unit,
    onThemeMode: (ThemeMode) -> Unit,
    onAccent: (Accent) -> Unit,
    onFont: (FontChoice) -> Unit,
    onLanguage: (String) -> Unit,
    onDynamicColor: (Boolean) -> Unit,
) {
    val tokens = nexResTokens(settings.themeStyle)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(inner)
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        SectionLabel(icon = { Icon(Icons.Rounded.Settings, null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary) }, text = stringResource(R.string.section_appearance))
        NexusCard(shape = tokens.cardShape) {
            Text(stringResource(R.string.section_ui_style), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ChoicePill(stringResource(R.string.style_material), settings.themeStyle == ThemeStyle.MATERIAL, { onStyle(ThemeStyle.MATERIAL) }, Modifier.weight(1f))
                ChoicePill(stringResource(R.string.style_miuix), settings.themeStyle == ThemeStyle.MIUIX, { onStyle(ThemeStyle.MIUIX) }, Modifier.weight(1f))
            }

            Text(stringResource(R.string.section_theme_mode), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ChoicePill(stringResource(R.string.mode_system), settings.themeMode == ThemeMode.SYSTEM, { onThemeMode(ThemeMode.SYSTEM) }, Modifier.weight(1f))
                ChoicePill(stringResource(R.string.mode_light), settings.themeMode == ThemeMode.LIGHT, { onThemeMode(ThemeMode.LIGHT) }, Modifier.weight(1f))
                ChoicePill(stringResource(R.string.mode_dark), settings.themeMode == ThemeMode.DARK, { onThemeMode(ThemeMode.DARK) }, Modifier.weight(1f))
                ChoicePill(stringResource(R.string.mode_amoled), settings.themeMode == ThemeMode.AMOLED, { onThemeMode(ThemeMode.AMOLED) }, Modifier.weight(1f))
            }

            Text(stringResource(R.string.section_typography), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ChoicePill(stringResource(R.string.font_choice_system), settings.font == FontChoice.SYSTEM, { onFont(FontChoice.SYSTEM) }, Modifier.weight(1f))
                ChoicePill(stringResource(R.string.font_choice_sans), settings.font == FontChoice.SANS, { onFont(FontChoice.SANS) }, Modifier.weight(1f))
                ChoicePill(stringResource(R.string.font_choice_serif), settings.font == FontChoice.SERIF, { onFont(FontChoice.SERIF) }, Modifier.weight(1f))
                ChoicePill(stringResource(R.string.font_choice_mono), settings.font == FontChoice.MONO, { onFont(FontChoice.MONO) }, Modifier.weight(1f))
            }

            val supportsDynamic = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.dynamic_color), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                    Text(stringResource(R.string.dynamic_color_desc), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
                Switch(checked = settings.useDynamicColor && supportsDynamic, onCheckedChange = onDynamicColor, enabled = supportsDynamic)
            }

            Text(stringResource(R.string.section_accent), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
            val accents = Accent.entries
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                accents.chunked(7).forEach { rowItems ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        rowItems.forEach { a ->
                            val c = AccentPalettes[a.name]?.seed ?: MaterialTheme.colorScheme.primary
                            AccentDot(color = c, selected = settings.accent == a, onClick = { onAccent(a) })
                        }
                    }
                }
            }
        }

        SectionLabel(icon = { Icon(Icons.Rounded.Info, null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary) }, text = stringResource(R.string.section_language))
        NexusCard(shape = tokens.cardShape) {
            val langs = listOf(
                "system" to R.string.lang_system,
                "en" to R.string.lang_en,
                "es" to R.string.lang_es,
                "pt" to R.string.lang_pt,
                "fr" to R.string.lang_fr,
                "de" to R.string.lang_de,
                "it" to R.string.lang_it,
                "ru" to R.string.lang_ru,
                "ar" to R.string.lang_ar,
                "hi" to R.string.lang_hi,
                "ja" to R.string.lang_ja,
                "ko" to R.string.lang_ko,
                "zh-CN" to R.string.lang_zh,
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                langs.chunked(2).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        row.forEach { (tag, labelRes) ->
                            ChoicePill(stringResource(labelRes), settings.language == tag, { onLanguage(tag) }, Modifier.weight(1f))
                        }
                        if (row.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        }

        SectionLabel(icon = { Icon(Icons.Rounded.Info, null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary) }, text = stringResource(R.string.section_about))
        NexusCard(shape = tokens.cardShape) {
            AboutRow(stringResource(R.string.about_app), stringResource(R.string.app_name))
            AboutRow(stringResource(R.string.about_developer), "Nexun")
            AboutRow(stringResource(R.string.about_version), "1.0.0")
        }
        Spacer(Modifier.size(8.dp))
    }
}

@Composable
private fun SectionLabel(icon: @Composable () -> Unit, text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(top = 2.dp, start = 4.dp)
    ) {
        icon()
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun NexusCard(
    shape: androidx.compose.ui.graphics.Shape = RoundedCornerShape(24.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        shape = shape,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp), content = content)
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
        Spacer(Modifier.size(8.dp))
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun PresetRow(preset: Preset, onApply: () -> Unit, onDelete: () -> Unit, shape: androidx.compose.ui.graphics.Shape) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        shape = shape,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.30f))
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(preset.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                Text("${preset.width}×${preset.height} · ${preset.density}dpi", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
            }
            FilledTonalButton(onClick = onApply, shape = CircleShape, contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp), modifier = Modifier.heightIn(min = 36.dp)) {
                Text(stringResource(R.string.action_apply), maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Rounded.DeleteOutline, contentDescription = stringResource(R.string.delete_preset), tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun ChoicePill(label: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val bg by animateColorAsState(if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh, label = "pillBg")
    val fg by animateColorAsState(if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface, label = "pillFg")
    val border = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
    Box(
        modifier = modifier
            .heightIn(min = 40.dp)
            .clip(CircleShape)
            .background(bg)
            .border(1.dp, border, CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = fg, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun AccentDot(color: Color, selected: Boolean, onClick: () -> Unit) {
    val border = if (selected) MaterialTheme.colorScheme.onSurface else Color.Transparent
    Box(
        modifier = Modifier
            .size(30.dp)
            .clip(CircleShape)
            .background(color)
            .border(BorderStroke(2.dp, border), CircleShape)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (selected) {
            Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
        }
    }
}

@Composable
private fun AboutRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
        Spacer(Modifier.size(8.dp))
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
    }
}
