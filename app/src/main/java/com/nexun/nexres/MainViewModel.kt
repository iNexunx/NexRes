package com.nexun.nexres

import android.app.Application
import android.content.pm.PackageManager
import androidx.appcompat.app.AppCompatDelegate
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.nexun.nexres.data.Accent
import com.nexun.nexres.data.AppSettings
import com.nexun.nexres.data.FontChoice
import com.nexun.nexres.data.Preset
import com.nexun.nexres.data.PresetRepository
import com.nexun.nexres.data.SettingsStore
import com.nexun.nexres.data.ThemeMode
import com.nexun.nexres.data.ThemeStyle
import com.nexun.nexres.display.DisplayController
import com.nexun.nexres.display.DisplayInfo
import com.nexun.nexres.shell.CmdResult
import com.nexun.nexres.shell.Shell
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class Backend { NONE, SHIZUKU, ROOT }

enum class ShizukuState { NOT_INSTALLED, STOPPED, DENIED, READY }

data class UiMessage(val text: String? = null, val res: Int? = null, val args: List<Any> = emptyList())

data class UiState(
    val backend: Backend = Backend.NONE,
    val shizuku: ShizukuState = ShizukuState.STOPPED,
    val rootAvailable: Boolean = false,
    val display: DisplayInfo? = null,
    val isInitializing: Boolean = true,
    val busy: Boolean = false,
    val width: String = "",
    val height: String = "",
    val density: String = "",
    val presetName: String = "",
    val message: UiMessage? = null,
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = PresetRepository(application)
    private val settingsStore = SettingsStore(application)
    private val bootPrefs = application.getSharedPreferences("nexres_boot", 0)

    private var refreshJob: Job? = null

    private val cachedDisplay = loadLastDisplay()
    private val cachedStatus = loadLastStatus()
    private val _state = MutableStateFlow(
        UiState(
            backend = cachedStatus.backend,
            shizuku = cachedStatus.shizuku,
            rootAvailable = cachedStatus.rootAvailable,
            display = cachedDisplay,
            isInitializing = true,
            width = cachedDisplay?.currentWidth?.takeIf { it > 0 }?.toString().orEmpty(),
            height = cachedDisplay?.currentHeight?.takeIf { it > 0 }?.toString().orEmpty(),
            density = cachedDisplay?.currentDensity?.takeIf { it > 0 }?.toString().orEmpty(),
        )
    )
    val state: StateFlow<UiState> = _state.asStateFlow()

    val presets: StateFlow<List<Preset>> = repo.presets.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )
    val settings: StateFlow<AppSettings> = settingsStore.settings.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        AppSettings()
    )

    init {
        refresh(force = true)
    }

    fun refresh(force: Boolean = false) {
        if (refreshJob?.isActive == true && !force) return
        refreshJob = viewModelScope.launch {
            val status = withContext(Dispatchers.IO) { detectStatus() }
            val info = if (status.backend != Backend.NONE) {
                withContext(Dispatchers.IO) { DisplayController.read(status.backend) }
            } else {
                null
            }
            _state.update { s ->
                val resolvedDisplay = info ?: s.display
                saveLastDisplay(resolvedDisplay)
                saveLastStatus(status)
                val w = s.width.ifBlank { resolvedDisplay?.currentWidth?.takeIf { it > 0 }?.toString().orEmpty() }
                val h = s.height.ifBlank { resolvedDisplay?.currentHeight?.takeIf { it > 0 }?.toString().orEmpty() }
                val d = s.density.ifBlank { resolvedDisplay?.currentDensity?.takeIf { it > 0 }?.toString().orEmpty() }
                s.copy(
                    backend = status.backend,
                    shizuku = status.shizuku,
                    rootAvailable = status.rootAvailable,
                    display = resolvedDisplay,
                    isInitializing = false,
                    busy = false,
                    width = w,
                    height = h,
                    density = d
                )
            }
        }
    }

    fun onPermissionResult(granted: Boolean) {
        _state.update {
            it.copy(
                message = UiMessage(res = if (granted) R.string.msg_perm_granted else R.string.msg_perm_denied)
            )
        }
        refresh(force = true)
    }

    fun reportShizukuNotReady() {
        _state.update { it.copy(message = UiMessage(res = R.string.msg_shizuku_not_ready)) }
        refresh(force = true)
    }

    fun setWidth(v: String) = _state.update { it.copy(width = v.filter(Char::isDigit).take(5)) }
    fun setHeight(v: String) = _state.update { it.copy(height = v.filter(Char::isDigit).take(5)) }
    fun setDensity(v: String) = _state.update { it.copy(density = v.filter(Char::isDigit).take(4)) }
    fun setPresetName(v: String) = _state.update { it.copy(presetName = v.take(24)) }
    fun consumeMessage() = _state.update { it.copy(message = null) }

    fun applyCustom() {
        val w = _state.value.width.toIntOrNull()
        val h = _state.value.height.toIntOrNull()
        val d = _state.value.density.toIntOrNull()
        if (w == null || h == null || d == null || w < 320 || h < 320 || d < 72) {
            _state.update { it.copy(message = UiMessage(res = R.string.msg_invalid_values)) }
            return
        }
        runCommand(resOk = R.string.msg_applied, okArgs = listOf(w, h, d)) { b ->
            DisplayController.apply(b, w, h, d)
        }
    }

    fun reset() = runCommand(resOk = R.string.msg_reset_done) { b -> DisplayController.reset(b) }

    fun applyPreset(p: Preset) {
        _state.update {
            it.copy(
                width = p.width.toString(),
                height = p.height.toString(),
                density = p.density.toString()
            )
        }
        runCommand(resOk = R.string.msg_applied, okArgs = listOf(p.width, p.height, p.density)) { b ->
            DisplayController.apply(b, p.width, p.height, p.density)
        }
    }

    fun savePreset() {
        val w = _state.value.width.toIntOrNull()
        val h = _state.value.height.toIntOrNull()
        val d = _state.value.density.toIntOrNull()
        if (w == null || h == null || d == null || w < 320 || h < 320 || d < 72) {
            _state.update { it.copy(message = UiMessage(res = R.string.msg_enter_valid)) }
            return
        }
        viewModelScope.launch {
            val current = presets.value.toMutableList()
            val name = _state.value.presetName.trim().ifBlank { "${w}x${h} ·${d}dpi" }
            current.removeAll { it.width == w && it.height == h && it.density == d }
            current.add(0, Preset(name, w, h, d))
            repo.save(current.take(12))
            _state.update {
                it.copy(
                    presetName = "",
                    message = UiMessage(res = R.string.msg_preset_saved)
                )
            }
        }
    }

    fun deletePreset(p: Preset) {
        viewModelScope.launch { repo.save(presets.value.filterNot { it == p }) }
    }

    fun setThemeStyle(v: ThemeStyle) = viewModelScope.launch { settingsStore.setThemeStyle(v) }

    fun setThemeMode(v: ThemeMode) {
        viewModelScope.launch { settingsStore.setThemeMode(v) }
        bootPrefs.edit().putString("theme_mode", v.name).apply()
        val mode = when (v) {
            ThemeMode.LIGHT -> AppCompatDelegate.MODE_NIGHT_NO
            ThemeMode.DARK, ThemeMode.AMOLED -> AppCompatDelegate.MODE_NIGHT_YES
            ThemeMode.SYSTEM -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        }
        AppCompatDelegate.setDefaultNightMode(mode)
    }

    fun setAccent(v: Accent) = viewModelScope.launch { settingsStore.setAccent(v) }
    fun setFont(v: FontChoice) = viewModelScope.launch { settingsStore.setFont(v) }
    fun setUseDynamicColor(v: Boolean) = viewModelScope.launch { settingsStore.setUseDynamicColor(v) }

    fun setLanguage(tag: String) {
        viewModelScope.launch { settingsStore.setLanguage(tag) }
        bootPrefs.edit().putString("language", tag).apply()
        // UI updates reactively via CompositionLocal; locale is applied on next launch to avoid recreate/flash.
    }

    private fun saveLastDisplay(info: DisplayInfo?) {
        if (info == null) return
        bootPrefs.edit()
            .putInt("phys_w", info.physicalWidth)
            .putInt("phys_h", info.physicalHeight)
            .putInt("phys_d", info.physicalDensity)
            .putInt("cur_w", info.currentWidth)
            .putInt("cur_h", info.currentHeight)
            .putInt("cur_d", info.currentDensity)
            .apply()
    }

    private fun loadLastDisplay(): DisplayInfo? {
        val cw = bootPrefs.getInt("cur_w", 0)
        val ch = bootPrefs.getInt("cur_h", 0)
        val cd = bootPrefs.getInt("cur_d", 0)
        if (cw <= 0 || ch <= 0 || cd <= 0) return null
        return DisplayInfo(
            physicalWidth = bootPrefs.getInt("phys_w", cw),
            physicalHeight = bootPrefs.getInt("phys_h", ch),
            physicalDensity = bootPrefs.getInt("phys_d", cd),
            currentWidth = cw,
            currentHeight = ch,
            currentDensity = cd,
        )
    }

    private data class Status(
        val backend: Backend,
        val shizuku: ShizukuState,
        val rootAvailable: Boolean,
    )

    private fun saveLastStatus(status: Status) {
        bootPrefs.edit()
            .putString("backend", status.backend.name)
            .putString("shizuku_state", status.shizuku.name)
            .putBoolean("root_available", status.rootAvailable)
            .apply()
    }

    private fun loadLastStatus(): Status {
        val backend = runCatching {
            Backend.valueOf(bootPrefs.getString("backend", Backend.NONE.name) ?: Backend.NONE.name)
        }.getOrDefault(Backend.NONE)
        val shizuku = runCatching {
            ShizukuState.valueOf(bootPrefs.getString("shizuku_state", ShizukuState.STOPPED.name) ?: ShizukuState.STOPPED.name)
        }.getOrDefault(ShizukuState.STOPPED)
        val rootAvailable = bootPrefs.getBoolean("root_available", false)
        return Status(backend = backend, shizuku = shizuku, rootAvailable = rootAvailable)
    }

    private fun runCommand(
        resOk: Int,
        okArgs: List<Any> = emptyList(),
        block: suspend (Backend) -> CmdResult
    ) {
        viewModelScope.launch {
            _state.update { it.copy(busy = true, message = null) }
            val status = withContext(Dispatchers.IO) { detectStatus() }
            val backend = status.backend
            val shizuku = status.shizuku
            val rootAvailable = status.rootAvailable
            if (backend == Backend.NONE) {
                saveLastStatus(status)
                _state.update {
                    it.copy(
                        isInitializing = false,
                        busy = false,
                        backend = backend,
                        shizuku = shizuku,
                        rootAvailable = rootAvailable,
                        message = UiMessage(res = R.string.msg_no_access)
                    )
                }
                return@launch
            }

            val result = withContext(Dispatchers.IO) { block(backend) }
            val final = if (!result.ok && shouldRetryWithRoot(backend, rootAvailable, result)) {
                withContext(Dispatchers.IO) { block(Backend.ROOT) }
            } else {
                result
            }
            val finalBackend = if (final !== result) Backend.ROOT else backend
            val info = withContext(Dispatchers.IO) { DisplayController.read(finalBackend) }
            val finalStatus = withContext(Dispatchers.IO) { detectStatus() }
            saveLastStatus(finalStatus)

            _state.update {
                val resolvedDisplay = info ?: it.display
                saveLastDisplay(resolvedDisplay)
                it.copy(
                    isInitializing = false,
                    busy = false,
                    backend = finalStatus.backend,
                    shizuku = finalStatus.shizuku,
                    rootAvailable = finalStatus.rootAvailable,
                    display = resolvedDisplay,
                    message = if (final.ok) {
                        UiMessage(res = resOk, args = okArgs)
                    } else {
                        friendlyError(final, finalBackend)
                    }
                )
            }
        }
    }

    private fun shouldRetryWithRoot(backend: Backend, rootAvailable: Boolean, r: CmdResult): Boolean {
        if (backend != Backend.SHIZUKU || !rootAvailable) return false
        val raw = "${r.error}\n${r.output}".lowercase()
        return raw.contains("securityexception") ||
            raw.contains("permission denial") ||
            raw.contains("write_secure_settings") ||
            raw.contains("not allowed") ||
            raw.contains("requires")
    }

    private fun friendlyError(result: CmdResult, backend: Backend): UiMessage {
        val raw = "${result.error}\n${result.output}".lowercase()
        return when {
            raw.contains("securityexception") ||
                raw.contains("permission denial") ||
                raw.contains("write_secure_settings") ||
                raw.contains("not allowed") ||
                raw.contains("requires android.permission") ->
                UiMessage(
                    res = if (backend == Backend.SHIZUKU) {
                        R.string.msg_perm_missing_shizuku
                    } else {
                        R.string.msg_perm_missing_root
                    }
                )

            raw.contains("unknown command") || raw.contains("not found") || raw.contains("no such") ->
                UiMessage(res = R.string.msg_cmd_unsupported)

            raw.contains("shizuku not ready") || raw.contains("permission denial: shizuku") ->
                UiMessage(res = R.string.msg_shizuku_not_ready)

            raw.contains("no backend") ->
                UiMessage(res = R.string.msg_no_access)

            else -> UiMessage(res = R.string.msg_apply_failed_detail)
        }
    }

    private fun detectStatus(): Status {
        val shizuku = detectShizukuState()
        val rootAvailable = Shell.isRootAvailable()
        val backend = when {
            shizuku == ShizukuState.READY -> Backend.SHIZUKU
            rootAvailable -> Backend.ROOT
            else -> Backend.NONE
        }
        return Status(backend = backend, shizuku = shizuku, rootAvailable = rootAvailable)
    }

    private fun detectShizukuState(): ShizukuState {
        val pm = getApplication<Application>().packageManager
        val installed = listOf("moe.shizuku.privileged.api", "moe.shizuku.manager").any { pkg ->
            try {
                pm.getPackageInfo(pkg, 0)
                true
            } catch (_: Throwable) {
                false
            }
        }
        return try {
            val binder = rikka.shizuku.Shizuku.pingBinder()
            val granted = binder &&
                rikka.shizuku.Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
            when {
                granted -> ShizukuState.READY
                binder -> ShizukuState.DENIED
                installed -> ShizukuState.STOPPED
                else -> ShizukuState.NOT_INSTALLED
            }
        } catch (_: Throwable) {
            if (installed) ShizukuState.STOPPED else ShizukuState.NOT_INSTALLED
        }
    }
}
