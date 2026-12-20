package nx.scale.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import nx.scale.data.DisplayState
import nx.scale.data.PendingChange
import nx.scale.data.PrivilegeStatus
import nx.scale.data.ResolutionProfile
import nx.scale.ui.AppIcons
import nx.scale.ui.GlassCard
import nx.scale.ui.PillButton
import nx.scale.ui.PillOutlinedButton
import nx.scale.ui.SectionTitle
import nx.scale.ui.StatusChip
import nx.scale.ui.glassDialogContainerColor
import nx.scale.ui.glassDialogModifier
import nx.scale.util.LocalAppStrings

@Composable
fun ScreenHome(
    privilegeStatus: PrivilegeStatus,
    displayState: DisplayState,
    isLoading: Boolean,
    pendingChange: PendingChange?,
    countdownSeconds: Int,
    profiles: List<ResolutionProfile>,
    onRequestPermission: () -> Unit,
    onRefresh: () -> Unit,
    onApply: (width: Int?, height: Int?, density: Int?, applyRes: Boolean, applyDen: Boolean) -> Unit,
    onReset: () -> Unit,
    onConfirm: () -> Unit,
    onRevert: () -> Unit,
    onSaveProfile: (String, Int, Int, Int) -> Unit,
    onDeleteProfile: (String) -> Unit,
    onApplyProfile: (ResolutionProfile) -> Unit
) {
    val s = LocalAppStrings.current
    var widthText by rememberSaveable { mutableStateOf(displayState.currentWidth?.toString() ?: "") }
    var heightText by rememberSaveable { mutableStateOf(displayState.currentHeight?.toString() ?: "") }
    var densityText by rememberSaveable { mutableStateOf(displayState.currentDensity?.toString() ?: "") }
    var keepAspect by rememberSaveable { mutableStateOf(true) }
    var showSaveDialog by rememberSaveable { mutableStateOf(false) }
    var profileName by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(displayState.currentWidth, displayState.currentHeight, displayState.currentDensity) {
        displayState.currentWidth?.let { widthText = it.toString() }
        displayState.currentHeight?.let { heightText = it.toString() }
        displayState.currentDensity?.let { densityText = it.toString() }
    }

    val aspectRatio by remember(displayState.physicalWidth, displayState.physicalHeight) {
        derivedStateOf {
            val w = displayState.physicalWidth
            val h = displayState.physicalHeight
            if (w != null && h != null && h != 0) w.toFloat() / h.toFloat() else null
        }
    }

    fun onWidthChanged(newVal: String) {
        val filtered = newVal.filter { it.isDigit() }.take(5)
        widthText = filtered
        val ratio = aspectRatio
        if (keepAspect && ratio != null) {
            val w = filtered.toIntOrNull()
            if (w != null && w > 0) heightText = (w / ratio).toInt().coerceAtLeast(1).toString()
        }
    }
    fun onHeightChanged(newVal: String) {
        val filtered = newVal.filter { it.isDigit() }.take(5)
        heightText = filtered
        val ratio = aspectRatio
        if (keepAspect && ratio != null) {
            val h = filtered.toIntOrNull()
            if (h != null && h > 0) widthText = (h * ratio).toInt().coerceAtLeast(1).toString()
        }
    }

    val focusManager = LocalFocusManager.current
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .imePadding()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Header compact one line
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text("NexScale", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(s.manualAdjust, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            StatusChip(status = privilegeStatus, compact = true, onClick = {
                if (privilegeStatus == PrivilegeStatus.NONE) onRequestPermission() else onRefresh()
            })
        }

        // Estado actual: 2 columns side by side, Reset in header
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    SectionTitle(s.currentState)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onRefresh, modifier = Modifier.size(32.dp)) {
                            Icon(AppIcons.Refresh, contentDescription = s.refresh, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        }
                        PillOutlinedButton(text = s.resetOriginal, onClick = onReset, modifier = Modifier.height(32.dp), compact = true, enabled = !isLoading)
                    }
                }
                val physRes = if (displayState.physicalWidth != null && displayState.physicalHeight != null) "${displayState.physicalWidth}×${displayState.physicalHeight}" else s.unknown
                val curRes = if (displayState.currentWidth != null && displayState.currentHeight != null) "${displayState.currentWidth}×${displayState.currentHeight}" else s.unknown
                val physDen = displayState.physicalDensity?.let { "$it dpi" } ?: s.unknown
                val curDen = displayState.currentDensity?.let { "$it dpi" } ?: s.unknown
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(s.physicalLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                        Text(physRes, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, maxLines = 1, color = MaterialTheme.colorScheme.onSurface)
                        Text(physDen, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(s.currentLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, maxLines = 1)
                        Text(curRes, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, maxLines = 1, color = MaterialTheme.colorScheme.onSurface)
                        Text(curDen, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                    }
                }
            }
        }

        // Ajuste manual: 3 columns row + keep aspect row + single apply button
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionTitle(s.manualAdjust)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    CompactNumField(
                        value = widthText,
                        onValue = { onWidthChanged(it) },
                        label = s.widthPx,
                        modifier = Modifier.weight(1f),
                        imeAction = ImeAction.Next,
                        keyboardActions = KeyboardActions(onNext = { })
                    )
                    CompactNumField(
                        value = heightText,
                        onValue = { onHeightChanged(it) },
                        label = s.heightPx,
                        modifier = Modifier.weight(1f),
                        imeAction = ImeAction.Next,
                        keyboardActions = KeyboardActions(onNext = { })
                    )
                    CompactNumField(
                        value = densityText,
                        onValue = { densityText = it.filter { c -> c.isDigit() }.take(4) },
                        label = s.densityDpi,
                        modifier = Modifier.weight(1f),
                        imeAction = ImeAction.Done,
                        keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() })
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(if (keepAspect) AppIcons.Link else AppIcons.LinkOff, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(s.keepAspectRatio, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis, color = MaterialTheme.colorScheme.onSurface)
                    }
                    Switch(checked = keepAspect, onCheckedChange = { keepAspect = it })
                }
                PillButton(
                    text = s.applyChanges,
                    onClick = {
                        val w = widthText.toIntOrNull()
                        val h = heightText.toIntOrNull()
                        val d = densityText.toIntOrNull()
                        val cur = displayState
                        val resChanged = (w != null && h != null && (cur.currentWidth == null || cur.currentHeight == null || w != cur.currentWidth || h != cur.currentHeight))
                        val denChanged = (d != null && (cur.currentDensity == null || d != cur.currentDensity))
                        onApply(w, h, d, resChanged, denChanged)
                    },
                    modifier = Modifier.fillMaxWidth().height(42.dp),
                    enabled = !isLoading
                )
            }
        }

        // Perfiles guardados: visible at bottom, compact 44dp rows
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    SectionTitle(s.profiles)
                    IconButton(onClick = {
                        profileName = "${widthText}x${heightText}@${densityText}"
                        showSaveDialog = true
                    }, modifier = Modifier.size(32.dp)) {
                        Icon(AppIcons.Add, contentDescription = s.saveProfile, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                    }
                }
                if (profiles.isEmpty()) {
                    Text(s.profilesEmpty, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                } else {
                    profiles.take(3).forEach { profile ->
                        Row(modifier = Modifier.fillMaxWidth().height(44.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(profile.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis, color = MaterialTheme.colorScheme.onSurface)
                                Text("${profile.width}×${profile.height} · ${profile.density}dpi", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            PillOutlinedButton(text = s.apply, onClick = { onApplyProfile(profile) }, modifier = Modifier.height(30.dp), compact = true)
                            IconButton(onClick = { onDeleteProfile(profile.id) }, modifier = Modifier.size(32.dp)) {
                                Icon(AppIcons.Delete, contentDescription = s.delete, tint = MaterialTheme.colorScheme.error.copy(alpha = 0.85f), modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showSaveDialog) {
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            modifier = glassDialogModifier(),
            containerColor = glassDialogContainerColor(),
            tonalElevation = 0.dp,
            shape = androidx.compose.foundation.shape.RoundedCornerShape(24.dp),
            title = { Text(s.saveProfile, maxLines = 1, color = MaterialTheme.colorScheme.onSurface) },
            text = {
                OutlinedTextField(
                    value = profileName,
                    onValueChange = { profileName = it.take(40) },
                    label = { Text(s.profileName, maxLines = 1) },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(14.dp)
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val w = widthText.toIntOrNull() ?: displayState.currentWidth ?: return@TextButton
                    val h = heightText.toIntOrNull() ?: displayState.currentHeight ?: return@TextButton
                    val d = densityText.toIntOrNull() ?: displayState.currentDensity ?: return@TextButton
                    onSaveProfile(profileName.ifBlank { "${w}x${h}@${d}" }, w, h, d)
                    showSaveDialog = false
                }) { Text(s.save, color = MaterialTheme.colorScheme.primary) }
            },
            dismissButton = { TextButton(onClick = { showSaveDialog = false }) { Text(s.cancel, color = MaterialTheme.colorScheme.onSurfaceVariant) } }
        )
    }

    if (pendingChange != null) {
        AlertDialog(
            onDismissRequest = { /* block dismiss */ },
            modifier = glassDialogModifier(),
            containerColor = glassDialogContainerColor(),
            tonalElevation = 0.dp,
            shape = androidx.compose.foundation.shape.RoundedCornerShape(24.dp),
            title = { Text(s.confirmTitle, maxLines = 1, color = MaterialTheme.colorScheme.onSurface) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(s.confirmMessage, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                    val details = buildList {
                        if (pendingChange.applyResolution && pendingChange.newWidth != null && pendingChange.newHeight != null) add("${s.currentResolution}: ${pendingChange.newWidth}×${pendingChange.newHeight}")
                        if (pendingChange.applyDensity && pendingChange.newDensity != null) add("${s.currentDensity}: ${pendingChange.newDensity} dpi")
                    }.joinToString("\n")
                    if (details.isNotBlank()) Text(details, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                    Text(
                        s.autoRevertIn(countdownSeconds),
                        style = MaterialTheme.typography.titleSmall,
                        color = if (countdownSeconds <= 3) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            confirmButton = { PillButton(text = s.confirmKeep, onClick = onConfirm, modifier = Modifier.height(40.dp), compact = true) },
            dismissButton = { PillOutlinedButton(text = s.confirmRevert, onClick = onRevert, modifier = Modifier.height(40.dp), compact = true) }
        )
    }
}

@Composable
private fun CompactNumField(
    value: String,
    onValue: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    imeAction: ImeAction = ImeAction.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default
) {
    val extra = nx.scale.ui.theme.LocalNexScaleExtra.current
    val glassColors = if (extra.isLiquidGlass) {
        androidx.compose.material3.OutlinedTextFieldDefaults.colors(
            focusedContainerColor = extra.cardContainer.copy(alpha = 0.55f),
            unfocusedContainerColor = extra.cardContainer.copy(alpha = 0.35f),
            focusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
            unfocusedBorderColor = Color.White.copy(alpha = if (extra.isDark) 0.22f else 0.55f),
            focusedTextColor = MaterialTheme.colorScheme.onSurface,
            unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
            focusedLabelColor = MaterialTheme.colorScheme.primary,
            unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
            cursorColor = MaterialTheme.colorScheme.primary
        )
    } else {
        androidx.compose.material3.OutlinedTextFieldDefaults.colors()
    }
    OutlinedTextField(
        value = value,
        onValueChange = onValue,
        label = { Text(label, maxLines = 1, style = MaterialTheme.typography.labelSmall) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = imeAction),
        keyboardActions = keyboardActions,
        modifier = modifier.heightIn(min = 54.dp),
        textStyle = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(14.dp),
        colors = glassColors
    )
}
