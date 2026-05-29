package com.sapan.object3d.util

import android.content.ComponentCallbacks2
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for the MemoryManager.
 */
class MemoryManagerTest {

    @Before
    fun setup() {
        MemoryManager.clearStress()
    }

    @Test
    fun `simulateStress should enable low memory mode`() {
        assertFalse(MemoryManager.isLowMemoryMode)
        
        MemoryManager.simulateStress(10)
        
        assertTrue(MemoryManager.isLowMemoryMode)
    }

    @Test
    fun `clearStress should disable low memory mode`() {
        MemoryManager.simulateStress(5)
        assertTrue(MemoryManager.isLowMemoryMode)
        
        MemoryManager.clearStress()
        
        assertFalse(MemoryManager.isLowMemoryMode)
    }

    @Test
    fun `onTrimMemory with high level should trigger low memory mode`() {
        MemoryManager.onTrimMemory(ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW)
        assertTrue(MemoryManager.isLowMemoryMode)
    }
}
