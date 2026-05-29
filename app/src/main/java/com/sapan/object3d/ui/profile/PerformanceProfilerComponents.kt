package com.sapan.object3d.ui.profile

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import java.util.*

/**
 * header for the performance overlay.
 */
@Composable
fun PerformanceHeader(isLowMemoryMode: Boolean, modifier: Modifier = Modifier) {
    Text(
        text = if (isLowMemoryMode) "CRITICAL: LOW RAM MODE" else "SYSTEM PERFORMANCE",
        color = if (isLowMemoryMode) Color.Red else Color.Yellow,
        style = MaterialTheme.typography.labelLarge,
        modifier = modifier
    )
}

/**
 * displays a single memory statistic.
 */
@Composable
fun MemoryStatItem(
    label: String,
    valueMB: Float,
    modifier: Modifier = Modifier,
    extraInfo: String = "",
    color: Color = Color.White
) {
    Text(
        text = "$label: ${String.format(Locale.US, "%.2f", valueMB)} MB $extraInfo",
        color = color,
        style = MaterialTheme.typography.bodySmall,
        modifier = modifier
    )
}

/**
 * displays a section for recomposition counts.
 */
@Composable
fun RecompositionSection(
    recompositions: Map<String, Int>,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = "RECOMPOSITIONS:",
            color = Color.Cyan,
            style = MaterialTheme.typography.labelSmall
        )
        recompositions.forEach { (name, count) ->
            Text(
                text = "$name: $count",
                color = Color.LightGray,
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}

/**
 * simulating memory stress and resetting it.
 */
@Composable
fun StressActionButtons(
    isLargeScreen: Boolean,
    onStress: (Int) -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (isLargeScreen) {
        Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StressButton(onClick = { onStress(50) }, text = "STRESS (50MB)", modifier = Modifier.weight(1f))
            ResetButton(onClick = onReset, modifier = Modifier.weight(1f))
        }
    } else {
        Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            StressButton(onClick = { onStress(50) }, text = "STRESS (50MB)", modifier = Modifier.fillMaxWidth())
            ResetButton(onClick = onReset, modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun StressButton(onClick: () -> Unit, text: String, modifier: Modifier = Modifier) {
    Button(
        onClick = onClick,
        modifier = modifier,
        colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
        contentPadding = PaddingValues(2.dp)
    ) {
        Text(text, color = Color.White, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun ResetButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Button(
        onClick = onClick,
        modifier = modifier,
        colors = ButtonDefaults.buttonColors(containerColor = Color.Gray),
        contentPadding = PaddingValues(2.dp)
    ) {
        Text("RESET", color = Color.White, style = MaterialTheme.typography.labelSmall)
    }
}

/**
 * trigger a performance report print.
 */
@Composable
fun PerformanceReportButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        colors = ButtonDefaults.buttonColors(containerColor = Color.Yellow),
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
    ) {
        Text("PRINT REPORT TO LOGCAT", color = Color.Black, style = MaterialTheme.typography.labelSmall)
    }
}

@Preview
@Composable
fun PreviewPerformanceHeader() {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        PerformanceHeader(isLowMemoryMode = false)
        PerformanceHeader(isLowMemoryMode = true)
    }
}

@Preview
@Composable
fun PreviewMemoryStatItem() {
    MemoryStatItem(label = "Native Mem", valueMB = 12.34f, extraInfo = "(2 models)")
}

@Preview
@Composable
fun PreviewRecompositionSection() {
    RecompositionSection(
        recompositions = mapOf(
            "MainScreen" to 5,
            "ModelContainer" to 12,
            "PerformanceOverlay" to 42
        )
    )
}

@Preview
@Composable
fun PreviewStressActionButtons() {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        StressActionButtons(isLargeScreen = true, onStress = {}, onReset = {})
        StressActionButtons(isLargeScreen = false, onStress = {}, onReset = {})
    }
}

@Preview
@Composable
fun PreviewPerformanceReportButton() {
    PerformanceReportButton(onClick = {})
}
