package nex.res.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.LinkOff
import androidx.compose.material.icons.filled.Refresh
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import nex.res.data.DisplayState
import nex.res.data.PendingChange
import nex.res.data.PrivilegeStatus
import nex.res.data.ResolutionProfile
import nex.res.ui.GlassCard
import nex.res.ui.InfoRow
import nex.res.ui.PillButton
import nex.res.ui.PillOutlinedButton
import nex.res.ui.SectionTitle
import nex.res.ui.StatusChip
import nex.res.util.LocalAppStrings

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

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "header") {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("NxRes", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground, maxLines = 1)
                    Text(s.manualAdjust, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Spacer(Modifier.width(8.dp))
                StatusChip(status = privilegeStatus, onClick = {
                    if (privilegeStatus == PrivilegeStatus.NONE) onRequestPermission() else onRefresh()
                })
            }
        }

        item(key = "state") {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        SectionTitle(s.currentState)
                        IconButton(onClick = onRefresh) {
                            Icon(Icons.Default.Refresh, contentDescription = s.refresh, tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                    val physRes = if (displayState.physicalWidth != null && displayState.physicalHeight != null) "${displayState.physicalWidth} x ${displayState.physicalHeight}" else s.unknown
                    val curRes = if (displayState.currentWidth != null && displayState.currentHeight != null) "${displayState.currentWidth} x ${displayState.currentHeight}" else s.unknown
                    val physDen = displayState.physicalDensity?.let { "$it dpi" } ?: s.unknown
                    val curDen = displayState.currentDensity?.let { "$it dpi" } ?: s.unknown
                    InfoRow(s.physicalResolution, physRes)
                    InfoRow(s.currentResolution, curRes)
                    InfoRow(s.physicalDensity, physDen)
                    InfoRow(s.currentDensity, curDen)
                    Spacer(Modifier.height(4.dp))
                    PillOutlinedButton(text = s.resetOriginal, onClick = onReset, modifier = Modifier.fillMaxWidth(), enabled = !isLoading)
                }
            }
        }

        item(key = "manual") {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionTitle(s.manualAdjust)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = widthText,
                            onValueChange = { onWidthChanged(it) },
                            label = { Text(s.widthPx, maxLines = 1) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                            shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp)
                        )
                        OutlinedTextField(
                            value = heightText,
                            onValueChange = { onHeightChanged(it) },
                            label = { Text(s.heightPx, maxLines = 1) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                            shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp)
                        )
                    }
                    OutlinedTextField(
                        value = densityText,
                        onValueChange = { densityText = it.filter { c -> c.isDigit() }.take(4) },
                        label = { Text(s.densityDpi, maxLines = 1) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp)
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(if (keepAspect) Icons.Default.Link else Icons.Default.LinkOff, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(s.keepAspectRatio, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Switch(checked = keepAspect, onCheckedChange = { keepAspect = it })
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        PillOutlinedButton(text = s.applyResolution, onClick = { onApply(widthText.toIntOrNull(), heightText.toIntOrNull(), null, true, false) }, modifier = Modifier.weight(1f), enabled = !isLoading)
                        PillOutlinedButton(text = s.applyDensity, onClick = { onApply(null, null, densityText.toIntOrNull(), false, true) }, modifier = Modifier.weight(1f), enabled = !isLoading)
                    }
                    PillButton(text = s.applyChanges, onClick = { onApply(widthText.toIntOrNull(), heightText.toIntOrNull(), densityText.toIntOrNull(), true, true) }, modifier = Modifier.fillMaxWidth(), enabled = !isLoading)
                }
            }
        }

        item(key = "profiles_header") {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        SectionTitle(s.profiles)
                        IconButton(onClick = {
                            profileName = "${widthText}x${heightText}@${densityText}"
                            showSaveDialog = true
                        }) {
                            Icon(Icons.Default.Add, contentDescription = s.saveProfile, tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                    if (profiles.isEmpty()) {
                        Text(s.profilesEmpty, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        items(profiles, key = { it.id }) { profile ->
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(profile.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("${profile.width} x ${profile.height} · ${profile.density} dpi", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    PillOutlinedButton(text = s.apply, onClick = { onApplyProfile(profile) }, modifier = Modifier.height(38.dp))
                    IconButton(onClick = { onDeleteProfile(profile.id) }) {
                        Icon(Icons.Default.Delete, contentDescription = s.delete, tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f))
                    }
                }
            }
        }

        item(key = "bottom_spacer") { Spacer(Modifier.height(8.dp)) }
    }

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
                }) { Text(s.save) }
            },
            dismissButton = { TextButton(onClick = { showSaveDialog = false }) { Text(s.cancel) } }
        )
    }

    if (pendingChange != null) {
        AlertDialog(
            onDismissRequest = { /* block dismiss */ },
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
                    if (details.isNotBlank()) Text(details, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        s.autoRevertIn(countdownSeconds),
                        style = MaterialTheme.typography.titleMedium,
                        color = if (countdownSeconds <= 3) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            confirmButton = { PillButton(text = s.confirmKeep, onClick = onConfirm) },
            dismissButton = { PillOutlinedButton(text = s.confirmRevert, onClick = onRevert) }
        )
    }
}
