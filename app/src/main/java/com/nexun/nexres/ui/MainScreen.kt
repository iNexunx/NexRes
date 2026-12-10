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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
        contentWindowInsets = WindowInsets.safeDrawing,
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
            MaterialTheme.colorScheme.surfaceContainerHigh,
            MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
    Surface(shape = CircleShape, color = bg) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = fg,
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
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(inner)
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = tokens.containerPadding, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(tokens.itemSpacing)
    ) {
        StatusCard(state, settings, onGrant, onOpenShizuku, onGetShizuku)
        CurrentCard(state, settings)
        CustomCard(state, settings, onWidth, onHeight, onDensity, onApply, onReset)
        PresetCard(state, presets, settings, onPresetName, onSavePreset, onApplyPreset, onDeletePreset)
        Spacer(Modifier.size(8.dp))
    }
}

@Composable
private fun StatusCard(
    state: UiState,
    settings: AppSettings,
    onGrant: () -> Unit,
    onOpen: () -> Unit,
    onGet: () -> Unit,
) {
    val ready = state.backend == Backend.SHIZUKU || state.backend == Backend.ROOT
    val checking = state.isInitializing

    val title = when {
        checking -> R.string.status_checking
        state.backend == Backend.SHIZUKU -> R.string.status_shizuku_connected_title
        state.backend == Backend.ROOT -> R.string.status_root_title
        state.shizuku == ShizukuState.DENIED -> R.string.status_shizuku_denied_title
        state.shizuku == ShizukuState.STOPPED -> R.string.status_shizuku_stopped_title
        state.shizuku == ShizukuState.NOT_INSTALLED -> R.string.status_none_title
        else -> R.string.status_none_title
    }
    val detail = when {
        checking -> R.string.app_tagline
        state.backend == Backend.SHIZUKU -> R.string.status_shizuku_connected_detail
        state.backend == Backend.ROOT -> R.string.status_root_detail
        state.shizuku == ShizukuState.DENIED -> R.string.status_shizuku_denied_detail
        state.shizuku == ShizukuState.STOPPED -> R.string.status_shizuku_stopped_detail
        state.shizuku == ShizukuState.NOT_INSTALLED -> R.string.status_none_detail
        else -> R.string.status_none_detail
    }

    val (actionLabel, action) = when {
        checking -> null to null
        state.shizuku == ShizukuState.DENIED -> R.string.action_grant to onGrant
        state.shizuku == ShizukuState.STOPPED -> R.string.action_open to onOpen
        state.shizuku == ShizukuState.NOT_INSTALLED && !state.rootAvailable -> R.string.action_get to onGet
        state.backend == Backend.ROOT && state.shizuku == ShizukuState.STOPPED -> R.string.action_open to onOpen
        state.backend == Backend.ROOT && state.shizuku == ShizukuState.NOT_INSTALLED -> R.string.action_get to onGet
        else -> null to null
    }

    val container = when {
        ready -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
        checking -> MaterialTheme.colorScheme.surfaceContainer
        else -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f)
    }

    SettingsCard(settings, pad = 16.dp, gap = 12.dp, container = container) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = when {
                    ready -> MaterialTheme.colorScheme.primaryContainer
                    checking -> MaterialTheme.colorScheme.surfaceContainerHigh
                    else -> MaterialTheme.colorScheme.errorContainer
                }
            ) {
                if (checking) {
                    Box(modifier = Modifier.padding(10.dp).size(24.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.5.dp)
                    }
                } else {
                    Icon(
                        if (ready) Icons.Rounded.CheckCircle else Icons.Rounded.WarningAmber,
                        contentDescription = null,
                        tint = if (ready) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(10.dp).size(24.dp)
                    )
                }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    stringResource(title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    stringResource(detail),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (actionLabel != null && action != null) {
                FilledTonalButton(
                    onClick = action,
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Text(
                        stringResource(actionLabel),
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StatusPill(
                modifier = Modifier.weight(1f),
                label = stringResource(R.string.active_backend),
                value = when (state.backend) {
                    Backend.SHIZUKU -> stringResource(R.string.backend_shizuku)
                    Backend.ROOT -> stringResource(R.string.backend_root_su)
                    Backend.NONE -> stringResource(R.string.backend_none)
                },
                highlighted = ready
            )
            StatusPill(
                modifier = Modifier.weight(1f),
                label = stringResource(R.string.shizuku_label),
                value = shizukuLabel(state.shizuku),
                highlighted = state.shizuku == ShizukuState.READY
            )
            StatusPill(
                modifier = Modifier.weight(1f),
                label = stringResource(R.string.root_label),
                value = stringResource(if (state.rootAvailable) R.string.root_available else R.string.root_unavailable),
                highlighted = state.rootAvailable
            )
        }
    }
}

@Composable
private fun shizukuLabel(state: ShizukuState): String = when (state) {
    ShizukuState.READY -> stringResource(R.string.shizuku_state_ready)
    ShizukuState.DENIED -> stringResource(R.string.shizuku_state_denied)
    ShizukuState.STOPPED -> stringResource(R.string.shizuku_state_stopped)
    ShizukuState.NOT_INSTALLED -> stringResource(R.string.shizuku_state_not_installed)
}

@Composable
private fun StatusPill(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    highlighted: Boolean,
) {
    val bg = if (highlighted) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh
    val fg = if (highlighted) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurface
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = bg,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                value,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = fg,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun CurrentCard(state: UiState, settings: AppSettings) {
    val info = state.display
    SettingsCard(settings, pad = 16.dp, gap = 12.dp) {
        Text(
            stringResource(R.string.section_current_resolution),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatPill(
                mod = Modifier.weight(1f),
                label = stringResource(R.string.current_resolution),
                value = if (info != null) stringResource(R.string.size_format, info.currentWidth, info.currentHeight) else "—"
            )
            StatPill(
                mod = Modifier.weight(1f),
                label = stringResource(R.string.field_density),
                value = info?.currentDensity?.let { stringResource(R.string.unit_dpi, it) } ?: "—"
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatPill(
                mod = Modifier.weight(1f),
                label = stringResource(R.string.physical),
                value = if (info != null) stringResource(R.string.size_format, info.physicalWidth, info.physicalHeight) else "—"
            )
            StatPill(
                mod = Modifier.weight(1f),
                label = stringResource(R.string.mode),
                value = when {
                    info == null -> "—"
                    info.isOverride -> stringResource(R.string.mode_custom)
                    else -> stringResource(R.string.mode_default)
                }
            )
        }
    }
}

@Composable
private fun StatPill(mod: Modifier, label: String, value: String) {
    Surface(
        modifier = mod,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun CustomCard(
    state: UiState,
    settings: AppSettings,
    onWidth: (String) -> Unit,
    onHeight: (String) -> Unit,
    onDensity: (String) -> Unit,
    onApply: () -> Unit,
    onReset: () -> Unit,
) {
    val tokens = nexResTokens(settings.themeStyle)
    SettingsCard(settings, pad = 16.dp, gap = 12.dp) {
        Text(
            stringResource(R.string.section_custom_resolution),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SmallField(state.width, onWidth, R.string.field_width, Modifier.weight(1f), tokens.fieldShape)
            SmallField(state.height, onHeight, R.string.field_height, Modifier.weight(1f), tokens.fieldShape)
            SmallField(state.density, onDensity, R.string.field_density, Modifier.weight(1f), tokens.fieldShape)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = onApply,
                enabled = !state.busy,
                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Icon(Icons.Rounded.Tune, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.size(6.dp))
                Text(stringResource(R.string.action_apply), maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.SemiBold)
            }
            OutlinedButton(
                onClick = onReset,
                enabled = !state.busy,
                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                shape = CircleShape,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Icon(Icons.Rounded.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.size(6.dp))
                Text(stringResource(R.string.action_reset), maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.Medium)
            }
        }
    }
}

@Composable
private fun SmallField(
    value: String,
    onValue: (String) -> Unit,
    label: Int,
    mod: Modifier,
    shape: androidx.compose.foundation.shape.CornerBasedShape,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValue,
        modifier = mod,
        label = { Text(stringResource(label), maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        shape = shape
    )
}

@Composable
private fun PresetCard(
    state: UiState,
    presets: List<Preset>,
    settings: AppSettings,
    onPresetName: (String) -> Unit,
    onSavePreset: () -> Unit,
    onApply: (Preset) -> Unit,
    onDelete: (Preset) -> Unit,
) {
    val tokens = nexResTokens(settings.themeStyle)
    SettingsCard(settings, pad = 16.dp, gap = 12.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                stringResource(R.string.presets_title),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.secondaryContainer) {
                Text(
                    "${presets.size}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = state.presetName,
                onValueChange = onPresetName,
                modifier = Modifier.weight(1f),
                label = { Text(stringResource(R.string.preset_name_hint), maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                singleLine = true,
                shape = tokens.fieldShape
            )
            FilledTonalButton(
                onClick = onSavePreset,
                enabled = !state.busy,
                shape = CircleShape,
                modifier = Modifier.heightIn(min = 48.dp),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp)
            ) {
                Text(stringResource(R.string.action_save), maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.SemiBold)
            }
        }

        if (presets.isEmpty()) {
            Text(
                stringResource(R.string.presets_empty),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                presets.forEach { p ->
                    Surface(
                        onClick = { onApply(p) },
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        border = BorderStroke(
                            1.dp,
                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (tokens.cardBorder) 0.55f else 0.35f)
                        )
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    p.name,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    stringResource(R.string.preset_summary, p.width, p.height, p.density),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            IconButton(onClick = { onDelete(p) }, modifier = Modifier.size(36.dp)) {
                                Icon(
                                    Icons.Rounded.DeleteOutline,
                                    contentDescription = stringResource(R.string.action_delete),
                                    modifier = Modifier.size(18.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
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
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = tokens.containerPadding, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(tokens.itemSpacing)
    ) {
        SettingsCard(settings, pad = 16.dp, gap = 12.dp) {
            Text(
                stringResource(R.string.section_appearance),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )

            SectionLabel(R.string.theme_style)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ChoicePill(stringResource(R.string.style_material), settings.themeStyle == ThemeStyle.MATERIAL, Modifier.weight(1f)) { onStyle(ThemeStyle.MATERIAL) }
                ChoicePill(stringResource(R.string.style_miuix), settings.themeStyle == ThemeStyle.MIUIX, Modifier.weight(1f)) { onStyle(ThemeStyle.MIUIX) }
            }

            SectionLabel(R.string.theme_mode)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ChoicePill(stringResource(R.string.mode_system), settings.themeMode == ThemeMode.SYSTEM, Modifier.weight(1f)) { onThemeMode(ThemeMode.SYSTEM) }
                    ChoicePill(stringResource(R.string.mode_light), settings.themeMode == ThemeMode.LIGHT, Modifier.weight(1f)) { onThemeMode(ThemeMode.LIGHT) }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ChoicePill(stringResource(R.string.mode_dark), settings.themeMode == ThemeMode.DARK, Modifier.weight(1f)) { onThemeMode(ThemeMode.DARK) }
                    ChoicePill(stringResource(R.string.mode_amoled), settings.themeMode == ThemeMode.AMOLED, Modifier.weight(1f)) { onThemeMode(ThemeMode.AMOLED) }
                }
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        stringResource(R.string.dynamic_color),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                    Switch(checked = settings.useDynamicColor, onCheckedChange = onDynamicColor)
                }
            }

            SectionLabel(R.string.accent_color)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()).padding(vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Accent.entries.forEach { a ->
                    val swatchColor = accentColor(a)
                    val selected = settings.accent == a
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(swatchColor)
                            .border(
                                width = if (selected) 2.5.dp else 1.dp,
                                color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outlineVariant,
                                shape = CircleShape
                            )
                            .clickable(role = Role.RadioButton, onClick = { onAccent(a) }),
                        contentAlignment = Alignment.Center
                    ) {
                        if (selected) {
                            Icon(Icons.Rounded.Check, contentDescription = a.name, tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }

            SectionLabel(R.string.section_typography)
            val fonts = listOf(
                FontChoice.SYSTEM to R.string.font_choice_system,
                FontChoice.SANS to R.string.font_choice_sans,
                FontChoice.SERIF to R.string.font_choice_serif,
                FontChoice.MONO to R.string.font_choice_mono
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                fonts.chunked(2).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        row.forEach { (choice, labelRes) ->
                            ChoicePill(
                                label = stringResource(labelRes),
                                selected = settings.font == choice,
                                modifier = Modifier.weight(1f),
                                onClick = { onFont(choice) }
                            )
                        }
                    }
                }
            }
        }

        SettingsCard(settings, pad = 16.dp, gap = 12.dp) {
            SectionLabel(R.string.section_language)
            val langs = listOf(
                "system" to R.string.lang_system,
                "es" to R.string.lang_es,
                "en" to R.string.lang_en,
                "pt" to R.string.lang_pt,
                "fr" to R.string.lang_fr,
                "de" to R.string.lang_de,
                "it" to R.string.lang_it,
                "ru" to R.string.lang_ru,
                "ar" to R.string.lang_ar,
                "hi" to R.string.lang_hi,
                "ja" to R.string.lang_ja,
                "ko" to R.string.lang_ko,
                "zh-CN" to R.string.lang_zh
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                langs.chunked(3).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        row.forEach { (tag, label) ->
                            ChoicePill(
                                label = stringResource(label),
                                selected = settings.language == tag,
                                modifier = Modifier.weight(1f),
                                onClick = { onLanguage(tag) }
                            )
                        }
                        repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
        }

        SettingsCard(settings, pad = 16.dp, gap = 8.dp) {
            Text(
                stringResource(R.string.about_title),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.Info, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                Text(
                    stringResource(R.string.app_name) + " v1.0.0 · Nexun",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                "github.com/iNexunx/NexRes",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(Modifier.size(8.dp))
    }
}

@Composable
private fun SectionLabel(res: Int) {
    Text(
        stringResource(res),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        softWrap = false,
        overflow = TextOverflow.Ellipsis
    )
}

@Composable
private fun SettingsCard(
    settings: AppSettings,
    pad: Dp = 14.dp,
    gap: Dp = 10.dp,
    container: Color = MaterialTheme.colorScheme.surfaceContainer,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val t = nexResTokens(settings.themeStyle)
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = t.cardShape,
        colors = CardDefaults.cardColors(containerColor = container),
        border = BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (t.cardBorder) 0.7f else 0.35f)
        )
    ) {
        Column(
            modifier = Modifier.padding(pad),
            verticalArrangement = Arrangement.spacedBy(gap),
            content = content
        )
    }
}

@Composable
private fun ChoicePill(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val bgColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
        label = "pillBg"
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
        label = "pillFg"
    )
    val borderColor = if (selected) {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
    } else {
        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
    }

    Surface(
        onClick = onClick,
        modifier = modifier.heightIn(min = 40.dp),
        shape = CircleShape,
        color = bgColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Box(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 9.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                color = contentColor,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun accentColor(a: Accent): Color {
    return if (a == Accent.DEFAULT) {
        MaterialTheme.colorScheme.primary
    } else {
        (AccentPalettes[a.name] ?: AccentPalettes.getValue("BLUE")).seed
    }
}
