package com.sapan.object3d.ui.profile

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.sapan.object3d.BuildConfig
import com.sapan.object3d.util.GlobalRecompositionRegistry
import com.sapan.object3d.util.MemoryManager
import com.sapan.object3d.util.NativeMemoryProfiler
import com.sapan.object3d.util.PerformanceAuditor
import com.sapan.object3d.util.RecompositionCounter
import kotlinx.coroutines.delay
import kotlin.math.roundToInt


@Composable
fun PerformanceOverlay() {
    if (!BuildConfig.DEBUG) return

    val configuration = LocalConfiguration.current
    val isLargeScreen = configuration.screenWidthDp > 600

    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }

    var tick by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(500)
            tick++
        }
    }

    val memoryMB = remember(tick) { NativeMemoryProfiler.getTotalMemoryMB() }
    val stressMB = remember(tick) { MemoryManager.getStressMB() }
    val modelCount = remember(tick) { NativeMemoryProfiler.getActiveModelCount() }
    val recompositions = remember(tick) { GlobalRecompositionRegistry.getCounts() }

    Box(
        modifier = Modifier
            .offset { IntOffset(offsetX.roundToInt(), offsetY.roundToInt()) }
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    offsetX += dragAmount.x
                    offsetY += dragAmount.y
                }
            }
            .padding(16.dp)
            .fillMaxWidth(if (isLargeScreen) 0.5f else 0.95f)
            .background(Color.Black.copy(alpha = 0.7f), RoundedCornerShape(8.dp))
            .padding(12.dp),
    ) {
        Column {
            PerformanceHeader(isLowMemoryMode = MemoryManager.isLowMemoryMode)

            Spacer(modifier = Modifier.height(4.dp))

            MemoryStatItem(
                label = "Native Mem",
                valueMB = memoryMB,
                extraInfo = "($modelCount models)"
            )

            if (stressMB > 0) {
                MemoryStatItem(
                    label = "JVM Stress",
                    valueMB = stressMB.toFloat(),
                    color = Color.Red
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            RecompositionSection(recompositions = recompositions)

            Spacer(modifier = Modifier.height(8.dp))

            StressActionButtons(
                isLargeScreen = isLargeScreen,
                onStress = { MemoryManager.simulateStress(it) },
                onReset = { MemoryManager.clearStress() }
            )

            Spacer(modifier = Modifier.height(8.dp))

            PerformanceReportButton(
                onClick = {
                    Log.e("PERFORMANCE_REPORT", PerformanceAuditor.generateReport())
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun TrackRecompositions(composableName: String) {
    if (!BuildConfig.DEBUG) return
    val counter = remember { RecompositionCounter(composableName) }

    SideEffect {
        counter.increment()
    }

    DisposableEffect(composableName) {
        onDispose {
            GlobalRecompositionRegistry.remove(composableName)
        }
    }
}
