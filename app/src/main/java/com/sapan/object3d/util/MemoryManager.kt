package com.sapan.object3d.util

import android.content.ComponentCallbacks2
import android.content.res.Configuration
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

object MemoryManager : ComponentCallbacks2 {

    private val TAG = "MemoryManager"
    var isLowMemoryMode by mutableStateOf(false)
        private set

    override fun onTrimMemory(level: Int) {
        if (level >= ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW) {
            isLowMemoryMode = true
            Log.e(TAG, "SYSTEM LOW MEMORY DETECTED! Level: $level")
        }
    }

    override fun onConfigurationChanged(newConfig: Configuration) {}
    
    @Deprecated("Deprecated in Java")
    override fun onLowMemory() {
        isLowMemoryMode = true
        Log.e(TAG, "CRITICAL LOW MEMORY SIGNAL RECEIVED")
    }

    /**
     * STRESS TEST: Simulates a high-pressure scenario.
     */
    private var stressBuffer = mutableListOf<ByteArray>()

    // Allocate memory to actually put pressure on the JVM/GC
    fun simulateStress(mbToAllocate: Int) {
        isLowMemoryMode = true
        try {
            repeat(mbToAllocate) {
                stressBuffer.add(ByteArray(1024 * 1024))
            }
            Log.w(TAG, "STRESS TEST ACTIVE: Allocated ${stressBuffer.size} MB")
        } catch (e: OutOfMemoryError) {
            Log.e(TAG, "STRESS TEST reached OOM limit! Releasing safety buffer...")
            repeat(5.coerceAtMost(stressBuffer.size)) {
                if (stressBuffer.isNotEmpty()) stressBuffer.removeAt(stressBuffer.size - 1)
            }
            System.gc()
        }
    }

    fun getStressMB(): Int = stressBuffer.size

    fun clearStress() {
        stressBuffer.clear()
        isLowMemoryMode = false
        System.gc()
        Log.i(TAG, "STRESS TEST CLEARED")
    }
}
