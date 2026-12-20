package com.nexun.nexres

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DisplaySettings
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nexun.nexres.data.AppLanguage
import com.nexun.nexres.ui.MainViewModel
import com.nexun.nexres.ui.screens.ScreenHome
import com.nexun.nexres.ui.screens.ScreenSettings
import com.nexun.nexres.ui.theme.LocalNexResExtra
import com.nexun.nexres.ui.theme.NexResTheme
import com.nexun.nexres.util.LocalAppStrings
import com.nexun.nexres.util.stringsFor

class MainActivity : ComponentActivity() {
    private val vm: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val settings by vm.settings.collectAsStateWithLifecycle()
            val uiState by vm.uiState.collectAsStateWithLifecycle()
            val strings = stringsFor(settings.language)

            CompositionLocalProvider(LocalAppStrings provides strings) {
                NexResTheme(
                    themeMode = settings.themeMode,
                    accentPalette = settings.accentPalette,
                    liquidGlass = settings.liquidGlass
                ) {
                    NexResAppRoot(
                        vm = vm,
                        uiState = uiState,
                        settings = settings
                    )
                }
            }
        }
    }
}

@Composable
private fun NexResAppRoot(
    vm: MainViewModel,
    uiState: com.nexun.nexres.ui.MainUiState,
    settings: com.nexun.nexres.data.AppSettings
) {
    val strings = LocalAppStrings.current
    val extra = LocalNexResExtra.current
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val snackbarHostState = remember { SnackbarHostState() }

    // Message handling
    LaunchedEffect(uiState.message) {
        val msg = uiState.message ?: return@LaunchedEffect
        val text = when (msg.text) {
            "PERMISSION_GRANTED" -> strings.permissionGranted
            "PERMISSION_DENIED" -> strings.permissionDenied
            "NO_PRIVILEGE" -> strings.errorNoPrivilege
            "INVALID_VALUES" -> strings.errorInvalidValues
            "COMMAND_FAILED" -> strings.errorCommandFailed
            "SHIZUKU_NOT_AVAILABLE" -> strings.errorShizukuNotAvailable
            "APPLIED" -> strings.changesApplied
            "REVERTED" -> strings.changesReverted
            "REVERTED_AUTO" -> strings.revertedAuto
            "RESET_DONE" -> strings.resetDone
            "PROFILE_SAVED" -> strings.profileSaved
            else -> msg.text
        }
        snackbarHostState.showSnackbar(text)
        vm.consumeMessage()
    }

    val backgroundModifier = if (extra.isLiquidGlass) {
        val accent = extra.accent
        Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = if (extra.isAmoled) listOf(
                        Color(0xFF000000),
                        accent.copy(alpha = 0.10f),
                        Color(0xFF000000)
                    ) else listOf(
                        MaterialTheme.colorScheme.background,
                        accent.copy(alpha = 0.10f),
                        MaterialTheme.colorScheme.background
                    )
                )
            )
    } else {
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    }

    Box(modifier = backgroundModifier) {
        Scaffold(
            containerColor = Color.Transparent,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                NavigationBar(
                    containerColor = if (extra.isLiquidGlass)
                        MaterialTheme.colorScheme.surface.copy(alpha = 0.78f)
                    else MaterialTheme.colorScheme.surface
                ) {
                    NavigationBarItem(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        icon = { Icon(Icons.Default.DisplaySettings, contentDescription = strings.navDisplay) },
                        label = { Text(strings.navDisplay) }
                    )
                    NavigationBarItem(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        icon = { Icon(Icons.Default.Tune, contentDescription = strings.navSettings) },
                        label = { Text(strings.navSettings) }
                    )
                }
            }
        ) { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding)) {
                when (selectedTab) {
                    0 -> ScreenHome(
                        privilegeStatus = uiState.privilegeStatus,
                        displayState = uiState.displayState,
                        isLoading = uiState.isLoading,
                        pendingChange = uiState.pendingChange,
                        countdownSeconds = uiState.countdownSeconds,
                        profiles = settings.profiles,
                        onRequestPermission = {
                            when (uiState.privilegeStatus) {
                                com.nexun.nexres.data.PrivilegeStatus.NONE -> vm.requestShizukuPermission()
                                else -> vm.refreshPrivilegeStatus()
                            }
                        },
                        onRefresh = {
                            vm.refreshPrivilegeStatus()
                            vm.refreshDisplayState()
                        },
                        onApply = { w, h, d, ar, ad -> vm.applyChanges(w, h, d, ar, ad) },
                        onReset = { vm.resetToOriginal() },
                        onConfirm = { vm.confirmPending() },
                        onRevert = { vm.revertPending(false) },
                        onSaveProfile = { name, w, h, d -> vm.saveProfile(name, w, h, d) },
                        onDeleteProfile = { id -> vm.deleteProfile(id) },
                        onApplyProfile = { p -> vm.applyProfile(p) }
                    )

                    1 -> ScreenSettings(
                        themeMode = settings.themeMode,
                        accentPalette = settings.accentPalette,
                        language = settings.language,
                        liquidGlass = settings.liquidGlass,
                        privilegeStatus = uiState.privilegeStatus,
                        onThemeChange = { vm.setThemeMode(it) },
                        onAccentChange = { vm.setAccentPalette(it) },
                        onLanguageChange = { vm.setLanguage(it) },
                        onLiquidGlassChange = { vm.setLiquidGlass(it) },
                        onRequestPermission = { vm.requestShizukuPermission() },
                        onRecheck = { vm.refreshPrivilegeStatus() }
                    )
                }
            }
        }
    }
}
