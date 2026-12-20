package nex.res

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import nex.res.data.AppSettings
import nex.res.data.PrivilegeStatus
import nex.res.ui.MainUiState
import nex.res.ui.MainViewModel
import nex.res.ui.screens.ScreenHome
import nex.res.ui.screens.ScreenSettings
import nex.res.ui.theme.LocalNxResExtra
import nex.res.ui.theme.NxResTheme
import nex.res.util.LocalAppStrings
import nex.res.util.stringsFor

private object Routes {
    const val DISPLAY = "display"
    const val SETTINGS = "settings"
}

class MainActivity : ComponentActivity() {
    private val vm: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Synchronous snapshot before setContent to avoid initial flash/old state.
        val initialSettings = vm.settings.value
        val initialUi = vm.uiState.value

        setContent {
            val settings by vm.settings.collectAsStateWithLifecycle(initialValue = initialSettings)
            val uiState by vm.uiState.collectAsStateWithLifecycle(initialValue = initialUi)
            val strings = remember(settings.language) { stringsFor(settings.language) }

            CompositionLocalProvider(LocalAppStrings provides strings) {
                NxResTheme(
                    themeMode = settings.themeMode,
                    accentPalette = settings.accentPalette,
                    liquidGlass = settings.liquidGlass,
                    fontStyle = settings.fontStyle
                ) {
                    NxResAppRoot(vm = vm, uiState = uiState, settings = settings)
                }
            }
        }
    }
}

@Composable
private fun NxResAppRoot(vm: MainViewModel, uiState: MainUiState, settings: AppSettings) {
    val strings = LocalAppStrings.current
    val extra = LocalNxResExtra.current
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) vm.onResumeRefresh()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(uiState.message) {
        val msg = uiState.message ?: return@LaunchedEffect
        val text = when (msg.code) {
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
            else -> msg.code
        }
        snackbarHostState.showSnackbar(text)
        vm.consumeMessage()
    }

    val bgModifier = if (extra.isLiquidGlass) {
        val accent = extra.accent
        Modifier.fillMaxSize().background(
            Brush.verticalGradient(
                if (extra.isAmoled) listOf(Color(0xFF000000), accent.copy(alpha = 0.10f), Color(0xFF000000))
                else listOf(MaterialTheme.colorScheme.background, accent.copy(alpha = 0.10f), MaterialTheme.colorScheme.background)
            )
        )
    } else {
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
    }

    val navBackStack by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStack?.destination?.route ?: Routes.DISPLAY

    Box(modifier = bgModifier) {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                NavigationBar(
                    containerColor = if (extra.isLiquidGlass) MaterialTheme.colorScheme.surface.copy(alpha = 0.78f) else MaterialTheme.colorScheme.surface,
                    modifier = Modifier.navigationBarsPadding()
                ) {
                    NavigationBarItem(
                        selected = currentRoute == Routes.DISPLAY,
                        onClick = {
                            navController.navigate(Routes.DISPLAY) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(Icons.Default.DisplaySettings, contentDescription = strings.navDisplay) },
                        label = { Text(strings.navDisplay, maxLines = 1, softWrap = false) }
                    )
                    NavigationBarItem(
                        selected = currentRoute == Routes.SETTINGS,
                        onClick = {
                            navController.navigate(Routes.SETTINGS) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(Icons.Default.Tune, contentDescription = strings.navSettings) },
                        label = { Text(strings.navSettings, maxLines = 1, softWrap = false) }
                    )
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = Routes.DISPLAY,
                modifier = Modifier
                    .padding(innerPadding)
                    .statusBarsPadding()
                    .imePadding(),
                enterTransition = { EnterTransition.None },
                exitTransition = { ExitTransition.None },
                popEnterTransition = { EnterTransition.None },
                popExitTransition = { ExitTransition.None }
            ) {
                composable(Routes.DISPLAY) {
                    ScreenHome(
                        privilegeStatus = uiState.privilegeStatus,
                        displayState = uiState.displayState,
                        isLoading = uiState.isLoading,
                        pendingChange = uiState.pendingChange,
                        countdownSeconds = uiState.countdownSeconds,
                        profiles = settings.profiles,
                        onRequestPermission = {
                            if (uiState.privilegeStatus == PrivilegeStatus.NONE) vm.requestShizukuPermission() else vm.refreshPrivilegeStatus()
                        },
                        onRefresh = { vm.refreshPrivilegeStatus(); vm.refreshDisplayState() },
                        onApply = { w, h, d, ar, ad -> vm.applyChanges(w, h, d, ar, ad) },
                        onReset = { vm.resetToOriginal() },
                        onConfirm = { vm.confirmPending() },
                        onRevert = { vm.revertPending(false) },
                        onSaveProfile = { name, w, h, d -> vm.saveProfile(name, w, h, d) },
                        onDeleteProfile = { id -> vm.deleteProfile(id) },
                        onApplyProfile = { p -> vm.applyProfile(p) }
                    )
                }
                composable(Routes.SETTINGS) {
                    ScreenSettings(
                        themeMode = settings.themeMode,
                        accentPalette = settings.accentPalette,
                        language = settings.language,
                        liquidGlass = settings.liquidGlass,
                        fontStyle = settings.fontStyle,
                        privilegeStatus = uiState.privilegeStatus,
                        onThemeChange = { vm.setThemeMode(it) },
                        onAccentChange = { vm.setAccentPalette(it) },
                        onLanguageChange = { vm.setLanguage(it) },
                        onLiquidGlassChange = { vm.setLiquidGlass(it) },
                        onFontStyleChange = { vm.setFontStyle(it) },
                        onRequestPermission = { vm.requestShizukuPermission() },
                        onRecheck = { vm.refreshPrivilegeStatus() }
                    )
                }
            }
        }
    }
}
