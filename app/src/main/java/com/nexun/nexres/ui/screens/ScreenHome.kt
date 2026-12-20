package com.nexun.nexres.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.LinkOff
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RestartAlt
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.nexun.nexres.data.DisplayState
import com.nexun.nexres.data.PendingChange
import com.nexun.nexres.data.PrivilegeStatus
import com.nexun.nexres.data.ResolutionProfile
import com.nexun.nexres.ui.GlassCard
import com.nexun.nexres.ui.InfoRow
import com.nexun.nexres.ui.PillButton
import com.nexun.nexres.ui.PillOutlinedButton
import com.nexun.nexres.ui.SectionTitle
import com.nexun.nexres.ui.StatusChip
import com.nexun.nexres.util.LocalAppStrings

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
    val scroll = rememberScrollState()

    var widthText by rememberSaveable { mutableStateOf("") }
    var heightText by rememberSaveable { mutableStateOf("") }
    var densityText by rememberSaveable { mutableStateOf("") }
    var keepAspect by rememberSaveable { mutableStateOf(true) }
    var showSaveDialog by rememberSaveable { mutableStateOf(false) }
    var profileName by rememberSaveable { mutableStateOf("") }

    // Sync fields when display state updates
    LaunchedEffect(displayState.currentWidth, displayState.currentHeight, displayState.currentDensity) {
        val cw = displayState.currentWidth
        val ch = displayState.currentHeight
        val cd = displayState.currentDensity
        if (cw != null) widthText = cw.toString()
        if (ch != null) heightText = ch.toString()
        if (cd != null) densityText = cd.toString()
    }

    fun syncFromCurrent() {
        displayState.currentWidth?.let { widthText = it.toString() }
        displayState.currentHeight?.let { heightText = it.toString() }
        displayState.currentDensity?.let { densityText = it.toString() }
    }

    val physicalW = displayState.physicalWidth
    val physicalH = displayState.physicalHeight
    val aspectRatio = if (physicalW != null && physicalH != null && physicalH != 0) physicalW.toFloat() / physicalH.toFloat() else null

    fun onWidthChanged(newVal: String) {
        val filtered = newVal.filter { it.isDigit() }.take(5)
        widthText = filtered
        if (keepAspect && aspectRatio != null) {
            val w = filtered.toIntOrNull()
            if (w != null && w > 0) {
                val h = (w / aspectRatio).toInt().coerceAtLeast(1)
                heightText = h.toString()
            }
        }
    }

    fun onHeightChanged(newVal: String) {
        val filtered = newVal.filter { it.isDigit() }.take(5)
        heightText = filtered
        if (keepAspect && aspectRatio != null) {
            val h = filtered.toIntOrNull()
            if (h != null && h > 0) {
                val w = (h * aspectRatio).toInt().coerceAtLeast(1)
                widthText = w.toString()
            }
        }
    }

    val builtInProfiles = remember(displayState.physicalWidth, displayState.physicalHeight, displayState.physicalDensity) {
        val pw = displayState.physicalWidth ?: 1080
        val ph = displayState.physicalHeight ?: 2400
        val pd = displayState.physicalDensity ?: 420
        listOf(
            ResolutionProfile("preset_native", "Nativo", pw, ph, pd, true),
            ResolutionProfile("preset_compact", "Compacto 1080p", 1080, 1920, 420, true),
            ResolutionProfile("preset_gaming", "Gaming 720p", 720, 1280, 320, true)
        )
    }

    val allProfiles = builtInProfiles + profiles

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scroll)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "NexRes",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = s.manualAdjust,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            StatusChip(
                status = privilegeStatus,
                onClick = {
                    if (privilegeStatus == PrivilegeStatus.NONE) onRequestPermission() else onRefresh()
                }
            )
        }

        // Current state card
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SectionTitle(s.currentState)
                    Row {
                        IconButton(onClick = { onRefresh(); syncFromCurrent() }) {
                            Icon(Icons.Default.Refresh, contentDescription = s.refresh, tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }

                val physRes = if (displayState.physicalWidth != null && displayState.physicalHeight != null)
                    "${displayState.physicalWidth} x ${displayState.physicalHeight}" else s.unknown
                val curRes = if (displayState.currentWidth != null && displayState.currentHeight != null)
                    "${displayState.currentWidth} x ${displayState.currentHeight}" else s.unknown
                val physDen = displayState.physicalDensity?.let { "$it dpi" } ?: s.unknown
                val curDen = displayState.currentDensity?.let { "$it dpi" } ?: s.unknown

                InfoRow(s.physicalResolution, physRes)
                InfoRow(s.currentResolution, curRes)
                InfoRow(s.physicalDensity, physDen)
                InfoRow(s.currentDensity, curDen)

                Spacer(Modifier.height(4.dp))
                PillOutlinedButton(
                    text = s.resetOriginal,
                    onClick = onReset,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isLoading
                )
            }
        }

        // Manual adjustment
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionTitle(s.manualAdjust)

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = widthText,
                        onValueChange = { onWidthChanged(it) },
                        label = { Text(s.widthPx) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp)
                    )
                    OutlinedTextField(
                        value = heightText,
                        onValueChange = { onHeightChanged(it) },
                        label = { Text(s.heightPx) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp)
                    )
                }

                OutlinedTextField(
                    value = densityText,
                    onValueChange = { densityText = it.filter { c -> c.isDigit() }.take(4) },
                    label = { Text(s.densityDpi) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            if (keepAspect) Icons.Default.Link else Icons.Default.LinkOff,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(s.keepAspectRatio, style = MaterialTheme.typography.bodyMedium)
                    }
                    Switch(checked = keepAspect, onCheckedChange = { keepAspect = it })
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    PillOutlinedButton(
                        text = s.applyResolution,
                        onClick = {
                            val w = widthText.toIntOrNull()
                            val h = heightText.toIntOrNull()
                            onApply(w, h, null, true, false)
                        },
                        modifier = Modifier.weight(1f),
                        enabled = !isLoading
                    )
                    PillOutlinedButton(
                        text = s.applyDensity,
                        onClick = {
                            val d = densityText.toIntOrNull()
                            onApply(null, null, d, false, true)
                        },
                        modifier = Modifier.weight(1f),
                        enabled = !isLoading
                    )
                }

                PillButton(
                    text = s.applyChanges,
                    onClick = {
                        val w = widthText.toIntOrNull()
                        val h = heightText.toIntOrNull()
                        val d = densityText.toIntOrNull()
                        onApply(w, h, d, true, true)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isLoading
                )
            }
        }

        // Profiles
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SectionTitle(s.profiles)
                    IconButton(onClick = {
                        profileName = "${widthText}x${heightText}@${densityText}"
                        showSaveDialog = true
                    }) {
                        Icon(Icons.Default.Add, contentDescription = s.saveProfile, tint = MaterialTheme.colorScheme.primary)
                    }
                }

                allProfiles.forEach { profile ->
                    val displayName = when (profile.id) {
                        "preset_native" -> s.presetNative
                        "preset_compact" -> s.presetCompact
                        "preset_gaming" -> s.presetGaming
                        else -> profile.name
                    }
                    ProfileRow(
                        name = displayName,
                        subtitle = "${profile.width} x ${profile.height} · ${profile.density} dpi",
                        isPreset = profile.isPreset,
                        onApply = { onApplyProfile(profile) },
                        onDelete = { onDeleteProfile(profile.id) }
                    )
                }
            }
        }

        Spacer(Modifier.height(8.dp))
    }

    // Save profile dialog
    if (showSaveDialog) {
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            title = { Text(s.saveProfile) },
            text = {
                OutlinedTextField(
                    value = profileName,
                    onValueChange = { profileName = it.take(40) },
                    label = { Text(s.profileName) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp)
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val w = widthText.toIntOrNull() ?: displayState.currentWidth ?: return@TextButton
                    val h = heightText.toIntOrNull() ?: displayState.currentHeight ?: return@TextButton
                    val d = densityText.toIntOrNull() ?: displayState.currentDensity ?: return@TextButton
                    onSaveProfile(profileName.ifBlank { "${w}x${h}@${d}" }, w, h, d)
                    showSaveDialog = false
                }) { Text(s.save) }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) { Text(s.cancel) }
            }
        )
    }

    // Confirmation dialog with countdown
    if (pendingChange != null) {
        AlertDialog(
            onDismissRequest = { /* block dismiss; force choice or countdown */ },
            title = { Text(s.confirmTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(s.confirmMessage)
                    val details = buildList {
                        if (pendingChange.applyResolution && pendingChange.newWidth != null && pendingChange.newHeight != null) {
                            add("${s.currentResolution}: ${pendingChange.newWidth} x ${pendingChange.newHeight}")
                        }
                        if (pendingChange.applyDensity && pendingChange.newDensity != null) {
                            add("${s.currentDensity}: ${pendingChange.newDensity} dpi")
                        }
                    }.joinToString("\n")
                    if (details.isNotBlank()) {
                        Text(details, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        s.autoRevertIn(countdownSeconds),
                        style = MaterialTheme.typography.titleMedium,
                        color = if (countdownSeconds <= 5) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            confirmButton = {
                PillButton(text = s.confirmKeep, onClick = onConfirm)
            },
            dismissButton = {
                PillOutlinedButton(text = s.confirmRevert, onClick = onRevert)
            }
        )
    }
}

@Composable
private fun ProfileRow(
    name: String,
    subtitle: String,
    isPreset: Boolean,
    onApply: () -> Unit,
    onDelete: () -> Unit
) {
    val s = LocalAppStrings.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        PillOutlinedButton(text = s.apply, onClick = onApply, modifier = Modifier.height(38.dp))
        if (!isPreset) {
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = s.delete, tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f))
            }
        } else {
            Spacer(Modifier.width(4.dp))
        }
    }
}
