package nx.scale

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
import nx.scale.data.AppSettings
import nx.scale.data.PrivilegeStatus
import nx.scale.ui.AppIcons
import nx.scale.ui.MainUiState
import nx.scale.ui.MainViewModel
import nx.scale.ui.screens.ScreenHome
import nx.scale.ui.screens.ScreenSettings
import nx.scale.ui.theme.LocalNexScaleExtra
import nx.scale.ui.theme.NexScaleTheme
import nx.scale.util.LocalAppStrings
import nx.scale.util.stringsFor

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
                NexScaleTheme(
                    themeMode = settings.themeMode,
                    accentPalette = settings.accentPalette,
                    liquidGlass = settings.liquidGlass,
                    fontStyle = settings.fontStyle
                ) {
                    NexScaleAppRoot(vm = vm, uiState = uiState, settings = settings)
                }
            }
        }
    }
}

@Composable
private fun NexScaleAppRoot(vm: MainViewModel, uiState: MainUiState, settings: AppSettings) {
    val strings = LocalAppStrings.current
    val extra = LocalNexScaleExtra.current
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
            val diagonal = Brush.linearGradient(
                colors = listOf(accent.copy(alpha = 0.16f), Color.Transparent, tertiary.copy(alpha = 0.10f)),
                start = Offset(0f, 0f),
                end = Offset(size.width, size.height)
            )
            val softBottom = Brush.radialGradient(
                colors = listOf(tertiary.copy(alpha = 0.10f), Color.Transparent),
                center = Offset(size.width * 0.85f, size.height * 0.92f),
                radius = size.minDimension * 0.9f
            )
            onDrawBehind {
                drawRect(color = base)
                drawRect(brush = diagonal)
                drawRect(brush = softBottom)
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
                    if (extra.isDark) MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.42f) else Color.White.copy(alpha = 0.72f)
                } else {
                    MaterialTheme.colorScheme.surfaceContainerLow
                }
                val navBorderEnd = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)
                val navModifier = if (extra.isLiquidGlass) {
                    val navBorderStart = Color.White.copy(alpha = if (extra.isDark) 0.32f else 0.90f)
                    Modifier.navigationBarsPadding().drawWithCache {
                        val borderBrush = Brush.linearGradient(
                            colors = listOf(navBorderStart, navBorderEnd),
                            start = Offset(0f, 0f),
                            end = Offset(size.width, size.height)
                        )
                        val topLine = Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.10f), Color.Transparent))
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
