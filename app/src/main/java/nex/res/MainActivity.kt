package nex.res

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import nex.res.data.AppSettings
import nex.res.data.PrivilegeStatus
import nex.res.ui.AppIcons
import nex.res.ui.MainUiState
import nex.res.ui.MainViewModel
import nex.res.ui.screens.ScreenHome
import nex.res.ui.screens.ScreenSettings
import nex.res.ui.theme.LocalNxResExtra
import nex.res.ui.theme.NxResTheme
import nex.res.util.LocalAppStrings
import nex.res.util.stringsFor

private enum class Tab { DISPLAY, SETTINGS }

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
    val snackbarHostState = remember { SnackbarHostState() }
    val lifecycleOwner = LocalLifecycleOwner.current
    var tabIndex by rememberSaveable { mutableIntStateOf(0) }
    val currentTab = if (tabIndex == 0) Tab.DISPLAY else Tab.SETTINGS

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
        val tertiary = extra.tertiary
        val base = MaterialTheme.colorScheme.background
        Modifier.fillMaxSize().background(base).drawWithCache {
            val r1 = size.minDimension * 0.85f
            val r2 = size.minDimension * 0.75f
            val r3 = size.minDimension * 0.55f
            val orb1 = Brush.radialGradient(listOf(accent.copy(alpha = 0.38f), Color.Transparent), center = Offset(size.width * 0.18f, size.height * 0.18f), radius = r1)
            val orb2 = Brush.radialGradient(listOf(tertiary.copy(alpha = 0.30f), Color.Transparent), center = Offset(size.width * 0.85f, size.height * 0.55f), radius = r2)
            val orb3 = Brush.radialGradient(listOf(accent.copy(alpha = 0.20f), Color.Transparent), center = Offset(size.width * 0.30f, size.height * 0.88f), radius = r3)
            onDrawBehind {
                drawRect(color = base)
                drawRect(brush = orb1)
                drawRect(brush = orb2)
                drawRect(brush = orb3)
            }
        }
    } else {
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
    }

    Box(modifier = bgModifier) {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                val navContainer = if (extra.isLiquidGlass) {
                    if (extra.isDark) MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.52f) else Color.White.copy(alpha = 0.62f)
                } else {
                    MaterialTheme.colorScheme.surfaceContainerLow
                }
                val navModifier = if (extra.isLiquidGlass) {
                    Modifier.navigationBarsPadding().drawWithCache {
                        val borderBrush = Brush.linearGradient(
                            colors = listOf(Color.White.copy(alpha = 0.45f), extra.accent.copy(alpha = 0.18f), Color.White.copy(alpha = 0.06f)),
                            start = Offset(0f, 0f),
                            end = Offset(size.width, size.height)
                        )
                        val topLine = Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.14f), Color.Transparent))
                        onDrawWithContent {
                            drawContent()
                            drawRect(brush = topLine)
                            drawRect(brush = borderBrush, topLeft = Offset.Zero, size = Size(size.width, 1.2.dp.toPx()))
                        }
                    }
                } else Modifier.navigationBarsPadding()
                NavigationBar(
                    containerColor = navContainer,
                    tonalElevation = 0.dp,
                    modifier = navModifier
                ) {
                    NavigationBarItem(
                        selected = currentTab == Tab.DISPLAY,
                        onClick = { tabIndex = 0 },
                        icon = { Icon(AppIcons.Display, contentDescription = strings.navDisplay) },
                        label = { Text(strings.navDisplay, maxLines = 1, softWrap = false) },
                        colors = navItemColors()
                    )
                    NavigationBarItem(
                        selected = currentTab == Tab.SETTINGS,
                        onClick = { tabIndex = 1 },
                        icon = { Icon(AppIcons.Tune, contentDescription = strings.navSettings) },
                        label = { Text(strings.navSettings, maxLines = 1, softWrap = false) },
                        colors = navItemColors()
                    )
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .padding(innerPadding)
                    .statusBarsPadding()
                    .fillMaxSize()
            ) {
                Crossfade(targetState = currentTab, animationSpec = tween(120), label = "tab") { tab ->
                    when (tab) {
                        Tab.DISPLAY -> ScreenHome(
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
                        Tab.SETTINGS -> ScreenSettings(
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
}

@Composable
private fun navItemColors() = NavigationBarItemDefaults.colors(
    indicatorColor = MaterialTheme.colorScheme.secondaryContainer,
    selectedIconColor = MaterialTheme.colorScheme.onSecondaryContainer,
    selectedTextColor = MaterialTheme.colorScheme.onSurface,
    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
)
