package com.nexun.nexres.shell

import android.util.Log
import com.nexun.nexres.data.DisplayState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object DisplayManager {
    private const val TAG = "NexResDisplay"

    private val sizePhysicalRegex = Regex("""Physical size:\s*(\d+)x(\d+)""", RegexOption.IGNORE_CASE)
    private val sizeOverrideRegex = Regex("""Override size:\s*(\d+)x(\d+)""", RegexOption.IGNORE_CASE)
    private val densityPhysicalRegex = Regex("""Physical density:\s*(\d+)""", RegexOption.IGNORE_CASE)
    private val densityOverrideRegex = Regex("""Override density:\s*(\d+)""", RegexOption.IGNORE_CASE)

    fun parseSizeOutput(output: String): Pair<Pair<Int, Int>?, Pair<Int, Int>?> {
        val physical = sizePhysicalRegex.find(output)?.let {
            val w = it.groupValues[1].toIntOrNull()
            val h = it.groupValues[2].toIntOrNull()
            if (w != null && h != null) w to h else null
        }
        val override = sizeOverrideRegex.find(output)?.let {
            val w = it.groupValues[1].toIntOrNull()
            val h = it.groupValues[2].toIntOrNull()
            if (w != null && h != null) w to h else null
        }
        return physical to override
    }

    fun parseDensityOutput(output: String): Pair<Int?, Int?> {
        val physical = densityPhysicalRegex.find(output)?.groupValues?.getOrNull(1)?.toIntOrNull()
        val override = densityOverrideRegex.find(output)?.groupValues?.getOrNull(1)?.toIntOrNull()
        return physical to override
    }

    suspend fun readDisplayState(): DisplayState = withContext(Dispatchers.IO) {
        val sizeRes = ShellExecutor.execute("wm size")
        val densityRes = ShellExecutor.execute("wm density")

        val sizeOutput = listOf(sizeRes.output, sizeRes.error).filter { it.isNotBlank() }.joinToString("\n")
        val densityOutput = listOf(densityRes.output, densityRes.error).filter { it.isNotBlank() }.joinToString("\n")

        Log.d(TAG, "wm size out: $sizeOutput")
        Log.d(TAG, "wm density out: $densityOutput")

        val (physicalSize, overrideSize) = parseSizeOutput(sizeOutput)
        val (physicalDensity, overrideDensity) = parseDensityOutput(densityOutput)

        DisplayState(
            physicalWidth = physicalSize?.first,
            physicalHeight = physicalSize?.second,
            overrideWidth = overrideSize?.first,
            overrideHeight = overrideSize?.second,
            physicalDensity = physicalDensity,
            overrideDensity = overrideDensity
        )
    }

    fun validate(width: Int?, height: Int?, density: Int?, checkResolution: Boolean, checkDensity: Boolean): String? {
        if (checkResolution) {
            val w = width ?: return "Missing width"
            val h = height ?: return "Missing height"
            if (w < 360) return "Width < 360"
            if (h < 640) return "Height < 640"
            if (w > 4096 || h > 4096) return "Resolution too large"
        }
        if (checkDensity) {
            val d = density ?: return "Missing density"
            if (d < 120 || d > 800) return "Density out of range"
        }
        return null
    }

    suspend fun applyResolution(width: Int, height: Int): CommandResult {
        return ShellExecutor.execute("wm size ${width}x${height}")
    }

    suspend fun applyDensity(density: Int): CommandResult {
        return ShellExecutor.execute("wm density $density")
    }

    suspend fun resetSize(): CommandResult = ShellExecutor.execute("wm size reset")

    suspend fun resetDensity(): CommandResult = ShellExecutor.execute("wm density reset")

    suspend fun resetAll(): Pair<CommandResult, CommandResult> = withContext(Dispatchers.IO) {
        val a = resetSize()
        val b = resetDensity()
        a to b
    }
}
