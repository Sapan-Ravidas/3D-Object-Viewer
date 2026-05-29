package com.sapan.object3d.util

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.sapan.object3d.BuildConfig
import com.sapan.object3d.ui.components.*
import kotlinx.coroutines.delay
import java.util.*
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger
import kotlin.math.roundToInt

object PerformanceAuditor {
    fun generateReport(): String {
        val memoryMB = NativeMemoryProfiler.getTotalMemoryMB()
        val modelCount = NativeMemoryProfiler.getActiveModelCount()
        val recompositions = GlobalRecompositionRegistry.getCounts()
        val details = NativeMemoryProfiler.getActiveDetails()

        return """
            ====================================================
            OBJECT3D PERFORMANCE AUDIT REPORT
            ====================================================
            
            1. NATIVE GLB MEMORY
            ----------------------------------------------------
            Active Models     : $modelCount
            Instance Details  : ${details.joinToString(", ")}
            Total Native Mem  : ${String.format(Locale.US, "%.2f", memoryMB)} MB
            
            2. UI STABILITY (RECOMPOSITIONS)
            ----------------------------------------------------
            ${recompositions.entries.joinToString("\n") { "${it.key.padEnd(20)} : ${it.value} times" }}
            ====================================================
        """.trimIndent()
    }
}

object NativeMemoryProfiler {
    private val TAG = "NativeMemoryProfiler"
    private val activeAllocations = ConcurrentHashMap<Long, Triple<String, Int, String>>()

    fun logModelAllocation(instanceId: Long, path: String, bufferSize: Int) {
        if (BuildConfig.DEBUG) {
            val source = if (path.startsWith("/")) "EXTERNAL" else "ASSETS"
            activeAllocations[instanceId] = Triple(path, bufferSize, source)
            val sizeInMB = bufferSize / (1024f * 1024f)
            Log.i(TAG, "[$source] ALLOCATING ID:$instanceId | ${path.takeLast(20)} | ${String.format(Locale.US, "%.2f", sizeInMB)} MB")
        }
    }

    fun logModelDeallocation(instanceId: Long) {
        if (BuildConfig.DEBUG) {
            val data = activeAllocations.remove(instanceId)
            data?.let {
                Log.w(TAG, "[${it.third}] DEALLOCATING ID:$instanceId")
            }
        }
    }

    fun getActiveModelCount() = activeAllocations.size
    fun getTotalMemoryMB() = activeAllocations.values.sumOf { it.second }.toFloat() / (1024 * 1024)
    fun getActiveDetails() = activeAllocations.map { "ID:${it.key} (${it.value.third})" }

    fun getMemoryReport(): String {
        return """
            --- NATIVE MEMORY ---
            Models: ${getActiveModelCount()}
            Memory: ${String.format(Locale.US, "%.2f", getTotalMemoryMB())} MB
        """.trimIndent()
    }
}

object GlobalRecompositionRegistry {
    private val counts = ConcurrentHashMap<String, AtomicInteger>()

    fun increment(name: String) {
        counts.getOrPut(name) { AtomicInteger(0) }.incrementAndGet()
    }

    fun remove(name: String) {
        counts.remove(name)
    }

    fun getCounts(): Map<String, Int> = counts.mapValues { it.value.get() }.toSortedMap()

    fun clear() = counts.clear()
}

class RecompositionCounter(val composableName: String) {
    fun increment() {
        GlobalRecompositionRegistry.increment(composableName)
    }
}
