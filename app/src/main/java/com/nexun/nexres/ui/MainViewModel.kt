package com.nexun.nexres.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.nexun.nexres.data.AccentPalette
import com.nexun.nexres.data.AppLanguage
import com.nexun.nexres.data.DisplayState
import com.nexun.nexres.data.PendingChange
import com.nexun.nexres.data.PrivilegeStatus
import com.nexun.nexres.data.ResolutionProfile
import com.nexun.nexres.data.SettingsRepository
import com.nexun.nexres.data.ThemeMode
import com.nexun.nexres.shell.DisplayManager
import com.nexun.nexres.shell.ShellExecutor
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import rikka.shizuku.Shizuku

data class UiMessage(val text: String, val isError: Boolean = false)

data class MainUiState(
    val privilegeStatus: PrivilegeStatus = PrivilegeStatus.CHECKING,
    val displayState: DisplayState = DisplayState(),
    val isLoading: Boolean = false,
    val pendingChange: PendingChange? = null,
    val countdownSeconds: Int = 0,
    val message: UiMessage? = null
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = SettingsRepository(application.applicationContext)

    val settings = repo.settingsFlow.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        com.nexun.nexres.data.AppSettings()
    )

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    private var countdownJob: Job? = null

    private val permissionResultListener = Shizuku.OnRequestPermissionResultListener { _, grantResult ->
        val granted = grantResult == android.content.pm.PackageManager.PERMISSION_GRANTED
        postMessage(if (granted) "PERMISSION_GRANTED" else "PERMISSION_DENIED", !granted)
        refreshPrivilegeStatus()
    }
    private val binderReceivedListener = Shizuku.OnBinderReceivedListener {
        refreshPrivilegeStatus()
    }
    private val binderDeadListener = Shizuku.OnBinderDeadListener {
        refreshPrivilegeStatus()
    }

    init {
        runCatching { Shizuku.addRequestPermissionResultListener(permissionResultListener) }
        runCatching { Shizuku.addBinderReceivedListenerSticky(binderReceivedListener) }
        runCatching { Shizuku.addBinderDeadListener(binderDeadListener) }
        refreshPrivilegeStatus()
        refreshDisplayState()
    }

    override fun onCleared() {
        super.onCleared()
        runCatching { Shizuku.removeRequestPermissionResultListener(permissionResultListener) }
        runCatching { Shizuku.removeBinderReceivedListener(binderReceivedListener) }
        runCatching { Shizuku.removeBinderDeadListener(binderDeadListener) }
        countdownJob?.cancel()
    }

    fun refreshPrivilegeStatus() {
        viewModelScope.launch {
            _uiState.update { it.copy(privilegeStatus = PrivilegeStatus.CHECKING) }
            val root = ShellExecutor.isRootAvailable()
            val status = when {
                root -> PrivilegeStatus.ROOT
                ShellExecutor.hasShizukuPermission() -> PrivilegeStatus.SHIZUKU
                else -> PrivilegeStatus.NONE
            }
            _uiState.update { it.copy(privilegeStatus = status) }
        }
    }

    fun requestShizukuPermission() {
        val available = ShellExecutor.isShizukuAvailable()
        if (!available) {
            postMessage("SHIZUKU_NOT_AVAILABLE", true)
            return
        }
        if (ShellExecutor.hasShizukuPermission()) {
            refreshPrivilegeStatus()
            return
        }
        ShellExecutor.requestShizukuPermission(1001)
    }

    fun refreshDisplayState() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val state = runCatching { DisplayManager.readDisplayState() }.getOrElse { DisplayState() }
            _uiState.update { it.copy(displayState = state, isLoading = false) }
        }
    }

    fun setThemeMode(mode: ThemeMode) = viewModelScope.launch { repo.setThemeMode(mode) }
    fun setAccentPalette(palette: AccentPalette) = viewModelScope.launch { repo.setAccentPalette(palette) }
    fun setLanguage(language: AppLanguage) = viewModelScope.launch { repo.setLanguage(language) }
    fun setLiquidGlass(enabled: Boolean) = viewModelScope.launch { repo.setLiquidGlass(enabled) }

    fun saveProfile(name: String, width: Int, height: Int, density: Int) = viewModelScope.launch {
        repo.saveProfile(name, width, height, density)
        postMessage("PROFILE_SAVED")
    }

    fun deleteProfile(id: String) = viewModelScope.launch { repo.deleteProfile(id) }

    fun consumeMessage() { _uiState.update { it.copy(message = null) } }

    private fun postMessage(code: String, isError: Boolean = false) {
        _uiState.update { it.copy(message = UiMessage(code, isError)) }
    }

    fun applyChanges(
        width: Int?,
        height: Int?,
        density: Int?,
        applyResolution: Boolean,
        applyDensity: Boolean
    ) {
        viewModelScope.launch {
            // Ensure privilege status is fresh
            val currentStatus = when {
                ShellExecutor.isRootAvailable() -> PrivilegeStatus.ROOT
                ShellExecutor.hasShizukuPermission() -> PrivilegeStatus.SHIZUKU
                else -> PrivilegeStatus.NONE
            }
            _uiState.update { it.copy(privilegeStatus = currentStatus) }
            if (currentStatus == PrivilegeStatus.NONE) {
                postMessage("NO_PRIVILEGE", true)
                return@launch
            }

            val validationError = DisplayManager.validate(width, height, density, applyResolution, applyDensity)
            if (validationError != null) {
                postMessage("INVALID_VALUES", true)
                return@launch
            }

            _uiState.update { it.copy(isLoading = true) }
            val current = runCatching { DisplayManager.readDisplayState() }.getOrDefault(_uiState.value.displayState)

            val prevW = current.currentWidth
            val prevH = current.currentHeight
            val prevD = current.currentDensity

            var ok = true
            if (applyResolution && width != null && height != null) {
                val res = DisplayManager.applyResolution(width, height)
                if (!res.isSuccess) ok = false
            }
            if (ok && applyDensity && density != null) {
                val res = DisplayManager.applyDensity(density)
                if (!res.isSuccess) ok = false
            }

            if (!ok) {
                _uiState.update { it.copy(isLoading = false) }
                postMessage("COMMAND_FAILED", true)
                refreshDisplayState()
                return@launch
            }

            val pending = PendingChange(
                previousWidth = prevW,
                previousHeight = prevH,
                previousDensity = prevD,
                newWidth = if (applyResolution) width else null,
                newHeight = if (applyResolution) height else null,
                newDensity = if (applyDensity) density else null,
                applyResolution = applyResolution,
                applyDensity = applyDensity
            )

            _uiState.update { it.copy(isLoading = false, pendingChange = pending, countdownSeconds = 15) }
            startCountdown()
            refreshDisplayState()
        }
    }

    private fun startCountdown() {
        countdownJob?.cancel()
        countdownJob = viewModelScope.launch {
            var remaining = 15
            while (remaining > 0) {
                _uiState.update { it.copy(countdownSeconds = remaining) }
                delay(1000)
                // If dialog dismissed/confirmed
                if (_uiState.value.pendingChange == null) return@launch
                remaining--
            }
            // Auto revert
            if (_uiState.value.pendingChange != null) {
                revertPending(auto = true)
            }
        }
    }

    fun confirmPending() {
        countdownJob?.cancel()
        _uiState.update { it.copy(pendingChange = null, countdownSeconds = 0) }
        postMessage("APPLIED")
        refreshDisplayState()
        refreshPrivilegeStatus()
    }

    fun revertPending(auto: Boolean = false) {
        val pending = _uiState.value.pendingChange ?: return
        countdownJob?.cancel()
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            // Revert to previous values (or reset if previous unknown)
            val prevW = pending.previousWidth
            val prevH = pending.previousHeight
            val prevD = pending.previousDensity

            if (pending.applyResolution) {
                if (prevW != null && prevH != null) {
                    // If previous was same as physical (no override originally), safest is reset.
                    // But we only know current/physical from snapshot; we stored previous current values.
                    // If previous equals physical at time of apply, we should reset. We'll attempt reset when override not needed.
                    // Simpler: if previous matches physical now, reset; else apply previous.
                    val current = DisplayManager.readDisplayState()
                    if (current.physicalWidth == prevW && current.physicalHeight == prevH) {
                        DisplayManager.resetSize()
                    } else {
                        DisplayManager.applyResolution(prevW, prevH)
                    }
                } else {
                    DisplayManager.resetSize()
                }
            }
            if (pending.applyDensity) {
                if (prevD != null) {
                    val current = DisplayManager.readDisplayState()
                    if (current.physicalDensity == prevD) {
                        DisplayManager.resetDensity()
                    } else {
                        DisplayManager.applyDensity(prevD)
                    }
                } else {
                    DisplayManager.resetDensity()
                }
            }

            _uiState.update { it.copy(isLoading = false, pendingChange = null, countdownSeconds = 0) }
            postMessage(if (auto) "REVERTED_AUTO" else "REVERTED")
            refreshDisplayState()
        }
    }

    fun resetToOriginal() {
        viewModelScope.launch {
            if (_uiState.value.privilegeStatus == PrivilegeStatus.NONE) {
                postMessage("NO_PRIVILEGE", true)
                return@launch
            }
            _uiState.update { it.copy(isLoading = true) }
            val (a, b) = DisplayManager.resetAll()
            _uiState.update { it.copy(isLoading = false) }
            if (a.isSuccess && b.isSuccess) {
                postMessage("RESET_DONE")
            } else {
                postMessage("COMMAND_FAILED", true)
            }
            refreshDisplayState()
        }
    }

    fun applyProfile(profile: ResolutionProfile) {
        applyChanges(
            width = profile.width,
            height = profile.height,
            density = profile.density,
            applyResolution = true,
            applyDensity = true
        )
    }
}
