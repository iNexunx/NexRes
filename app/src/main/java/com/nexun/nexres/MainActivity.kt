package com.nexun.nexres

import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nexun.nexres.data.ThemeMode
import com.nexun.nexres.ui.MainScreen
import com.nexun.nexres.ui.theme.NexResTheme
import rikka.shizuku.Shizuku

class MainActivity : AppCompatActivity() {
    private val vm: MainViewModel by viewModels()

    private val permListener = Shizuku.OnRequestPermissionResultListener { _, result ->
        vm.onPermissionResult(result == PackageManager.PERMISSION_GRANTED)
    }
    private val binderReceived = Shizuku.OnBinderReceivedListener { vm.refresh(force = true) }
    private val binderDead = Shizuku.OnBinderDeadListener { vm.refresh(force = true) }

    override fun onCreate(savedInstanceState: Bundle?) {
        applyWindowBackgroundForLaunch()
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        @Suppress("DEPRECATION")
        overridePendingTransition(0, 0)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        Shizuku.addRequestPermissionResultListener(permListener)
        Shizuku.addBinderReceivedListenerSticky(binderReceived)
        Shizuku.addBinderDeadListener(binderDead)

        setContent {
            val state by vm.state.collectAsStateWithLifecycle()
            val presets by vm.presets.collectAsStateWithLifecycle()
            val settings by vm.settings.collectAsStateWithLifecycle()
            val dark = when (settings.themeMode) {
                ThemeMode.DARK, ThemeMode.AMOLED -> true
                ThemeMode.LIGHT -> false
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
            }
            LaunchedEffect(dark, settings.themeStyle) {
                val bg = resolveBackgroundColor(dark, settings.themeMode == ThemeMode.AMOLED, settings.themeStyle)
                window.decorView.setBackgroundColor(bg)
                val barStyle = if (dark) {
                    SystemBarStyle.dark(Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = barStyle, navigationBarStyle = barStyle)
            }

            NexResTheme(settings = settings) {
                MainScreen(
                    state = state,
                    presets = presets,
                    settings = settings,
                    onRefresh = { vm.refresh(force = true) },
                    onGrant = { requestShizukuPermission() },
                    onOpenShizuku = { openShizukuApp() },
                    onGetShizuku = { openUrl("https://shizuku.rikka.app/") },
                    onApply = vm::applyCustom,
                    onReset = vm::reset,
                    onWidth = vm::setWidth,
                    onHeight = vm::setHeight,
                    onDensity = vm::setDensity,
                    onPresetName = vm::setPresetName,
                    onSavePreset = vm::savePreset,
                    onApplyPreset = vm::applyPreset,
                    onDeletePreset = vm::deletePreset,
                    onStyle = vm::setThemeStyle,
                    onThemeMode = vm::setThemeMode,
                    onAccent = vm::setAccent,
                    onFont = vm::setFont,
                    onLanguage = vm::setLanguage,
                    onDynamicColor = vm::setUseDynamicColor,
                    onConsumeMessage = vm::consumeMessage,
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        vm.refresh()
    }

    override fun finish() {
        super.finish()
        @Suppress("DEPRECATION")
        overridePendingTransition(0, 0)
    }

    override fun onDestroy() {
        super.onDestroy()
        Shizuku.removeRequestPermissionResultListener(permListener)
        Shizuku.removeBinderReceivedListener(binderReceived)
        Shizuku.removeBinderDeadListener(binderDead)
    }

    private fun requestShizukuPermission() {
        try {
            if (!Shizuku.pingBinder()) {
                vm.refresh(force = true)
                return
            }
            if (Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) {
                vm.refresh(force = true)
                return
            }
            if (Shizuku.shouldShowRequestPermissionRationale()) {
                vm.onPermissionResult(false)
                return
            }
            Shizuku.requestPermission(1001)
        } catch (_: Throwable) {
            vm.refresh(force = true)
        }
    }

    private fun openShizukuApp() {
        val pm = packageManager
        val pkgs = listOf("moe.shizuku.privileged.api", "moe.shizuku.manager")
        for (pkg in pkgs) {
            val intent = pm.getLaunchIntentForPackage(pkg)
            if (intent != null) {
                runCatching { startActivity(intent) }
                return
            }
        }
        openUrl("https://shizuku.rikka.app/")
    }

    private fun openUrl(url: String) {
        runCatching { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
    }

    private fun applyWindowBackgroundForLaunch() {
        val prefs = getSharedPreferences("nexres_boot", MODE_PRIVATE)
        val mode = prefs.getString("theme_mode", "SYSTEM") ?: "SYSTEM"
        val night = (resources.configuration.uiMode and android.content.res.Configuration.UI_MODE_NIGHT_MASK) ==
            android.content.res.Configuration.UI_MODE_NIGHT_YES
        val dark = when (mode) {
            "LIGHT" -> false
            "DARK", "AMOLED" -> true
            else -> night
        }
        val amoled = mode == "AMOLED"
        val bg = when {
            amoled -> Color.BLACK
            dark -> Color.parseColor("#101319")
            else -> Color.parseColor("#F6F7FB")
        }
        window.decorView.setBackgroundColor(bg)
        window.setBackgroundDrawableResource(android.R.color.transparent)
    }

    private fun resolveBackgroundColor(
        dark: Boolean,
        amoled: Boolean,
        style: com.nexun.nexres.data.ThemeStyle
    ): Int {
        return when {
            amoled -> Color.BLACK
            style == com.nexun.nexres.data.ThemeStyle.MIUIX && dark -> Color.parseColor("#0E1014")
            style == com.nexun.nexres.data.ThemeStyle.MIUIX && !dark -> Color.parseColor("#F1F2F4")
            dark -> Color.parseColor("#101319")
            else -> Color.parseColor("#F6F7FB")
        }
    }
}
