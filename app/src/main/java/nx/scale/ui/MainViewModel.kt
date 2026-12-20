package nx.scale.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import nx.scale.data.AccentPalette
import nx.scale.data.AppLanguage
import nx.scale.data.AppSettings
import nx.scale.data.DisplayState
import nx.scale.data.FontStyleOption
import nx.scale.data.PendingChange
import nx.scale.data.PrivilegeStatus
import nx.scale.data.ResolutionProfile
import nx.scale.data.SettingsRepository
import nx.scale.data.ThemeMode
import nx.scale.shell.DisplayManager
import nx.scale.shell.ShellExecutor
import rikka.shizuku.Shizuku

data class UiMessage(val code: String, val isError: Boolean = false)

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

    private val _settings = MutableStateFlow(repo.readSnapshot())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    private var countdownJob: Job? = null
    private var refreshJob: Job? = null

    private val permissionResultListener = Shizuku.OnRequestPermissionResultListener { _, grantResult ->
        val granted = grantResult == android.content.pm.PackageManager.PERMISSION_GRANTED
        postMessage(if (granted) "PERMISSION_GRANTED" else "PERMISSION_DENIED", !granted)
        refreshPrivilegeStatus()
    }
    private val binderReceivedListener = Shizuku.OnBinderReceivedListener { refreshPrivilegeStatus() }
    private val binderDeadListener = Shizuku.OnBinderDeadListener { refreshPrivilegeStatus() }

    init {
        runCatching { Shizuku.addRequestPermissionResultListener(permissionResultListener) }
        runCatching { Shizuku.addBinderReceivedListenerSticky(binderReceivedListener) }
        runCatching { Shizuku.addBinderDeadListener(binderDeadListener) }
        refreshPrivilegeStatus(silent = true)
        refreshDisplayState(silent = true)
    }

    override fun onCleared() {
        super.onCleared()
        runCatching { Shizuku.removeRequestPermissionResultListener(permissionResultListener) }
        runCatching { Shizuku.removeBinderReceivedListener(binderReceivedListener) }
        runCatching { Shizuku.removeBinderDeadListener(binderDeadListener) }
        countdownJob?.cancel()
        refreshJob?.cancel()
    }

    fun refreshPrivilegeStatus(silent: Boolean = false) {
        viewModelScope.launch {
            if (!silent) _uiState.update { it.copy(privilegeStatus = PrivilegeStatus.CHECKING) }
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
        if (!ShellExecutor.isShizukuAvailable()) {
            postMessage("SHIZUKU_NOT_AVAILABLE", true)
            return
        }
        if (ShellExecutor.hasShizukuPermission()) {
            refreshPrivilegeStatus()
            return
        }
        ShellExecutor.requestShizukuPermission(1001)
    }

    fun refreshDisplayState(silent: Boolean = false) {
        refreshJob?.cancel()
        refreshJob = viewModelScope.launch {
            if (!silent) _uiState.update { it.copy(isLoading = true) }
            val state = runCatching { DisplayManager.readDisplayState() }.getOrDefault(_uiState.value.displayState)
            _uiState.update { it.copy(displayState = state, isLoading = false) }
        }
    }

    fun onResumeRefresh() {
        refreshPrivilegeStatus(silent = true)
        refreshDisplayState(silent = true)
    }

    fun setThemeMode(mode: ThemeMode) { repo.setThemeMode(mode); _settings.value = repo.readSnapshot() }
    fun setAccentPalette(palette: AccentPalette) { repo.setAccentPalette(palette); _settings.value = repo.readSnapshot() }
    fun setLanguage(language: AppLanguage) { repo.setLanguage(language); _settings.value = repo.readSnapshot() }
    fun setLiquidGlass(enabled: Boolean) { repo.setLiquidGlass(enabled); _settings.value = repo.readSnapshot() }
    fun setFontStyle(style: FontStyleOption) { repo.setFontStyle(style); _settings.value = repo.readSnapshot() }
    fun saveProfile(name: String, width: Int, height: Int, density: Int) {
        repo.saveProfile(name, width, height, density)
        _settings.value = repo.readSnapshot()
        postMessage("PROFILE_SAVED")
    }
    fun deleteProfile(id: String) {
        repo.deleteProfile(id)
        _settings.value = repo.readSnapshot()
    }
    fun consumeMessage() { _uiState.update { it.copy(message = null) } }
    private fun postMessage(code: String, isError: Boolean = false) {
        _uiState.update { it.copy(message = UiMessage(code, isError)) }
    }

    fun applyChanges(width: Int?, height: Int?, density: Int?, applyResolution: Boolean, applyDensity: Boolean) {
        viewModelScope.launch {
            val status = when {
                ShellExecutor.isRootAvailable() -> PrivilegeStatus.ROOT
                ShellExecutor.hasShizukuPermission() -> PrivilegeStatus.SHIZUKU
                else -> PrivilegeStatus.NONE
            }
            _uiState.update { it.copy(privilegeStatus = status) }
            if (status == PrivilegeStatus.NONE) { postMessage("NO_PRIVILEGE", true); return@launch }

            val validationError = DisplayManager.validate(width, height, density, applyResolution, applyDensity)
            if (validationError != null) { postMessage("INVALID_VALUES", true); return@launch }

            _uiState.update { it.copy(isLoading = true) }
            val current = runCatching { DisplayManager.readDisplayState() }.getOrDefault(_uiState.value.displayState)
            val prevW = current.currentWidth
            val prevH = current.currentHeight
            val prevD = current.currentDensity

            var ok = true
            if (applyResolution && width != null && height != null) ok = DisplayManager.applyResolution(width, height).isSuccess
            if (ok && applyDensity && density != null) ok = DisplayManager.applyDensity(density).isSuccess

            if (!ok) {
                _uiState.update { it.copy(isLoading = false) }
                postMessage("COMMAND_FAILED", true)
                refreshDisplayState(silent = true)
                return@launch
            }

            _uiState.update {
                it.copy(
                    isLoading = false,
                    pendingChange = PendingChange(prevW, prevH, prevD, width, height, density, applyResolution, applyDensity),
                    countdownSeconds = 7
                )
            }
            startCountdown()
            refreshDisplayState(silent = true)
        }
    }

    private fun startCountdown() {
        countdownJob?.cancel()
        countdownJob = viewModelScope.launch {
            var remaining = 7
            while (remaining > 0) {
                _uiState.update { it.copy(countdownSeconds = remaining) }
                delay(1000)
                if (_uiState.value.pendingChange == null) return@launch
                remaining--
            }
            if (_uiState.value.pendingChange != null) revertPending(auto = true)
        }
    }

    fun confirmPending() {
        countdownJob?.cancel()
        _uiState.update { it.copy(pendingChange = null, countdownSeconds = 0) }
        postMessage("APPLIED")
        refreshDisplayState(silent = true)
        refreshPrivilegeStatus(silent = true)
    }

    fun revertPending(auto: Boolean = false) {
        val pending = _uiState.value.pendingChange ?: return
        countdownJob?.cancel()
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            if (pending.applyResolution) {
                val prevW = pending.previousWidth
                val prevH = pending.previousHeight
                if (prevW != null && prevH != null) {
                    val current = runCatching { DisplayManager.readDisplayState() }.getOrDefault(DisplayState())
                    if (current.physicalWidth == prevW && current.physicalHeight == prevH) DisplayManager.resetSize()
                    else DisplayManager.applyResolution(prevW, prevH)
                } else DisplayManager.resetSize()
            }
            if (pending.applyDensity) {
                val prevD = pending.previousDensity
                if (prevD != null) {
                    val current = runCatching { DisplayManager.readDisplayState() }.getOrDefault(DisplayState())
                    if (current.physicalDensity == prevD) DisplayManager.resetDensity()
                    else DisplayManager.applyDensity(prevD)
                } else DisplayManager.resetDensity()
            }
            _uiState.update { it.copy(isLoading = false, pendingChange = null, countdownSeconds = 0) }
            postMessage(if (auto) "REVERTED_AUTO" else "REVERTED")
            refreshDisplayState(silent = true)
        }
    }

    fun resetToOriginal() {
        viewModelScope.launch {
            val status = when {
                ShellExecutor.isRootAvailable() -> PrivilegeStatus.ROOT
                ShellExecutor.hasShizukuPermission() -> PrivilegeStatus.SHIZUKU
                else -> PrivilegeStatus.NONE
            }
            _uiState.update { it.copy(privilegeStatus = status) }
            if (status == PrivilegeStatus.NONE) { postMessage("NO_PRIVILEGE", true); return@launch }
            _uiState.update { it.copy(isLoading = true) }
            val (a, b) = DisplayManager.resetAll()
            _uiState.update { it.copy(isLoading = false) }
            postMessage(if (a.isSuccess && b.isSuccess) "RESET_DONE" else "COMMAND_FAILED", !(a.isSuccess && b.isSuccess))
            refreshDisplayState(silent = true)
        }
    }

    fun applyProfile(profile: ResolutionProfile) {
        applyChanges(profile.width, profile.height, profile.density, applyResolution = true, applyDensity = true)
    }
}
