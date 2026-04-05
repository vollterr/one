package com.example.openweights.data

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import android.os.StatFs
import com.example.openweights.model.HardwareProfile
import com.example.openweights.model.ModelSpec

class HardwareAssessor(private val context: Context) {

    fun getHardwareProfile(): HardwareProfile {
        val memoryInfo = ActivityManager.MemoryInfo()
        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        activityManager.getMemoryInfo(memoryInfo)
        val totalRamGb = (memoryInfo.totalMem / (1024.0 * 1024.0 * 1024.0)).toInt()

        val stat = StatFs(context.filesDir.absolutePath)
        val freeBytes = stat.availableBytes
        val freeGb = (freeBytes / (1024.0 * 1024.0 * 1024.0)).toInt()

        return HardwareProfile(
            totalRamGb = totalRamGb,
            abi = Build.SUPPORTED_ABIS.firstOrNull().orEmpty(),
            hasNpu = Build.HARDWARE.contains("tensor", true) || Build.HARDWARE.contains("neural", true),
            storageFreeGb = freeGb
        )
    }

    fun recommend(profile: HardwareProfile, candidates: List<ModelSpec>): List<ModelSpec> {
        return candidates
            .filter { it.minimumRamGb <= profile.totalRamGb && it.sizeGb + 2 <= profile.storageFreeGb }
            .sortedWith(compareBy<ModelSpec> { kotlin.math.abs(profile.totalRamGb - it.minimumRamGb) }.thenBy { it.sizeGb })
            .ifEmpty { candidates.sortedBy { it.minimumRamGb }.take(2) }
    }
}
