package com.nexun.nexres.shell

import android.util.Log
import com.nexun.nexres.data.PrivilegeStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import rikka.shizuku.Shizuku
import java.io.BufferedReader
import java.io.File
import java.io.InputStreamReader
import java.util.concurrent.TimeUnit

data class CommandResult(
    val exitCode: Int,
    val output: String,
    val error: String,
    val method: PrivilegeStatus
) {
    val isSuccess: Boolean get() = exitCode == 0
}

object ShellExecutor {
    private const val TAG = "NexResShell"

    suspend fun isRootAvailable(): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            // Quick check for su binary
            val suPaths = listOf(
                "/system/bin/su", "/system/xbin/su", "/sbin/su",
                "/system/app/Superuser.apk", "/magisk/.core"
            )
            val hasSuBinary = suPaths.any { File(it).exists() }
            // Actual execution check
            val process = Runtime.getRuntime().exec(arrayOf("su", "-c", "id"))
            val output = BufferedReader(InputStreamReader(process.inputStream)).use { it.readText() }
            val finished = process.waitFor(3, TimeUnit.SECONDS)
            if (!finished) {
                process.destroy()
                return@runCatching false
            }
            val exit = process.exitValue()
            val rooted = exit == 0 && output.contains("uid=0")
            Log.d(TAG, "Root check: hasSuBinary=$hasSuBinary exit=$exit output=$output rooted=$rooted")
            rooted
        }.getOrElse {
            Log.d(TAG, "Root check failed: ${it.message}")
            false
        }
    }

    fun isShizukuAvailable(): Boolean {
        return runCatching { Shizuku.pingBinder() }.getOrDefault(false)
    }

    fun hasShizukuPermission(): Boolean {
        return runCatching {
            if (!Shizuku.pingBinder()) return false
            if (Shizuku.isPreV11()) return false
            Shizuku.checkSelfPermission() == android.content.pm.PackageManager.PERMISSION_GRANTED
        }.getOrDefault(false)
    }

    fun requestShizukuPermission(requestCode: Int = 1001) {
        runCatching {
            if (!Shizuku.pingBinder()) return
            if (Shizuku.isPreV11()) return
            if (Shizuku.checkSelfPermission() == android.content.pm.PackageManager.PERMISSION_GRANTED) return
            if (Shizuku.shouldShowRequestPermissionRationale()) {
                // Still request; user can decide
            }
            Shizuku.requestPermission(requestCode)
        }.onFailure { Log.w(TAG, "Shizuku permission request failed: ${it.message}") }
    }

    suspend fun execute(command: String, preferred: PrivilegeStatus = PrivilegeStatus.ROOT): CommandResult =
        withContext(Dispatchers.IO) {
            // Determine method
            val rootOk = isRootAvailable()
            val shizukuOk = !rootOk && isShizukuAvailable() && hasShizukuPermission()

            when {
                rootOk && (preferred == PrivilegeStatus.ROOT || preferred == PrivilegeStatus.NONE || preferred == PrivilegeStatus.CHECKING) -> {
                    execRoot(command)
                }
                shizukuOk -> execShizuku(command)
                // Fallback tries
                rootOk -> execRoot(command)
                isShizukuAvailable() && hasShizukuPermission() -> execShizuku(command)
                else -> CommandResult(
                    exitCode = -1,
                    output = "",
                    error = "NO_PRIVILEGE",
                    method = PrivilegeStatus.NONE
                )
            }
        }

    private fun execRoot(command: String): CommandResult {
        return runCatching {
            val process = Runtime.getRuntime().exec(arrayOf("su", "-c", command))
            val output = BufferedReader(InputStreamReader(process.inputStream)).use { it.readText().trim() }
            val error = BufferedReader(InputStreamReader(process.errorStream)).use { it.readText().trim() }
            val finished = process.waitFor(10, TimeUnit.SECONDS)
            if (!finished) {
                process.destroy()
                return CommandResult(-1, output, "Timeout", PrivilegeStatus.ROOT)
            }
            CommandResult(process.exitValue(), output, error, PrivilegeStatus.ROOT)
        }.getOrElse {
            CommandResult(-1, "", it.message ?: "Root exec error", PrivilegeStatus.ROOT)
        }
    }

    private fun execShizuku(command: String): CommandResult {
        return runCatching {
            val process = newShizukuProcess(arrayOf("sh", "-c", command))
            val output = BufferedReader(InputStreamReader(process.inputStream)).use { it.readText().trim() }
            val error = BufferedReader(InputStreamReader(process.errorStream)).use { it.readText().trim() }
            val exitCode = process.waitFor()
            CommandResult(exitCode, output, error, PrivilegeStatus.SHIZUKU)
        }.getOrElse {
            Log.e(TAG, "Shizuku exec failed", it)
            CommandResult(-1, "", it.message ?: "Shizuku exec error", PrivilegeStatus.SHIZUKU)
        }
    }

    /**
     * Uses Shizuku.newProcess via reflection (method is private/hidden across versions).
     * Signature: newProcess(String[] cmd, String[] env, String dir)
     */
    private fun newShizukuProcess(cmd: Array<String>): ProcessLike {
        val method = Shizuku::class.java.getDeclaredMethod(
            "newProcess",
            Array<String>::class.java,
            Array<String>::class.java,
            String::class.java
        )
        method.isAccessible = true
        val remote = method.invoke(null, cmd, null, null)
            ?: throw IllegalStateException("Shizuku.newProcess returned null")

        val cls = remote.javaClass
        val input = cls.getMethod("getInputStream").invoke(remote) as java.io.InputStream
        val error = cls.getMethod("getErrorStream").invoke(remote) as java.io.InputStream
        val output = cls.getMethod("getOutputStream").invoke(remote) as java.io.OutputStream
        val waitFor = cls.getMethod("waitFor")
        val destroy = cls.getMethod("destroy")

        return ProcessLike(
            inputStream = input,
            errorStream = error,
            outputStream = output,
            waitForFn = { (waitFor.invoke(remote) as? Int) ?: -1 },
            destroyFn = { runCatching { destroy.invoke(remote) } }
        )
    }

    private class ProcessLike(
        val inputStream: java.io.InputStream,
        val errorStream: java.io.InputStream,
        val outputStream: java.io.OutputStream,
        private val waitForFn: () -> Int,
        private val destroyFn: () -> Unit
    ) {
        fun waitFor(): Int = waitForFn()
        fun destroy() = destroyFn()
    }
}
