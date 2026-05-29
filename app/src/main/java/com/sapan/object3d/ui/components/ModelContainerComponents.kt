package com.sapan.object3d.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ControlCamera
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

/**
 * loading overlay with a circular progress indicator.
 */
@Composable
fun ModelLoadingOverlay(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

/**
 * overlay to display error messages when a model fails to load.
 */
@Composable
fun ModelErrorOverlay(error: String, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(
            text = "Failed to load model:\n$error",
            color = Color.Red,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(16.dp)
        )
    }
}

/**
 * toggle button to switch between 3D interaction mode and Move/Resize mode.
 */
@Composable
fun ModelInteractionToggle(
    isInteracting: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    IconButton(
        onClick = onToggle,
        modifier = modifier
            .size(42.dp)
            .background(
                if (isInteracting) MaterialTheme.colorScheme.primary else Color.Black.copy(0.6f),
                CircleShape
            )
    ) {
        Icon(
            imageVector = if (isInteracting) Icons.Default.TouchApp else Icons.Default.ControlCamera,
            contentDescription = if (isInteracting) "Switch to Move/Resize" else "Switch to 3D Interaction",
            tint = Color.White
        )
    }
}

/**
 * remove the model from the scene.
 */
@Composable
fun ModelDeleteButton(
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    IconButton(
        onClick = onDelete,
        modifier = modifier
            .size(42.dp)
            .background(Color.Red.copy(0.7f), CircleShape)
    ) {
        Icon(
            imageVector = Icons.Default.Close,
            contentDescription = "Delete model",
            tint = Color.White
        )
    }
}

/**
 * label showing the current interaction mode of the model container.
 */
@Composable
fun ModelModeLabel(
    isInteracting: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        color = Color.Black.copy(0.5f),
        modifier = modifier
    ) {
        Text(
            text = if (isInteracting) " 3D INTERACTION " else " MOVE / RESIZE ",
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

/**
 * visual handle for resizing the model container.
 */
@Composable
fun ModelResizeHandle(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .padding(6.dp)
            .size(16.dp)
            .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(4.dp))
    )
}

/**
 * Container for model action buttons (Toggle Interaction and Delete).
 */
@Composable
fun ModelActionButtons(
    isInteracting: Boolean,
    onToggleInteraction: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.padding(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        ModelInteractionToggle(isInteracting = isInteracting, onToggle = onToggleInteraction)
        ModelDeleteButton(onDelete = onDelete)
    }
}

/**
 * overlay that handles pan and zoom gestures for moving and resizing the model container.
 */
@Composable
fun ModelTransformOverlay(
    onTransform: (pan: Offset, zoom: Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val currentOnTransform by rememberUpdatedState(onTransform)
    Box(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTransformGestures { _, pan, zoom, _ ->
                    currentOnTransform(pan, zoom)
                }
            }
    )
}

/**
 * overlay that handles drag gestures for resizing the model container via a handle.
 */
@Composable
fun ModelResizeOverlay(
    onResize: (dragAmount: Offset) -> Unit,
    modifier: Modifier = Modifier
) {
    val currentOnResize by rememberUpdatedState(onResize)
    Box(
        modifier = modifier
            .size(40.dp)
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    currentOnResize(dragAmount)
                }
            }
    ) {
        ModelResizeHandle(Modifier.align(Alignment.BottomEnd))
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewModelLoadingOverlay() {
    Box(Modifier.size(200.dp)) {
        ModelLoadingOverlay()
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewModelErrorOverlay() {
    Box(Modifier.size(200.dp)) {
        ModelErrorOverlay("Sample error message")
    }
}

@Preview
@Composable
fun PreviewModelInteractionToggle() {
    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        ModelInteractionToggle(isInteracting = true, onToggle = {})
        ModelInteractionToggle(isInteracting = false, onToggle = {})
    }
}

@Preview
@Composable
fun PreviewModelDeleteButton() {
    Box(modifier = Modifier.padding(16.dp)) {
        ModelDeleteButton(onDelete = {})
    }
}

@Preview
@Composable
fun PreviewModelModeLabel() {
    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        ModelModeLabel(isInteracting = true)
        ModelModeLabel(isInteracting = false)
    }
}

@Preview
@Composable
fun PreviewModelResizeHandle() {
    Box(modifier = Modifier.padding(16.dp)) {
        ModelResizeHandle()
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewModelActionButtons() {
    Box(modifier = Modifier.padding(16.dp)) {
        ModelActionButtons(isInteracting = false, onToggleInteraction = {}, onDelete = {})
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewModelTransformOverlay() {
    Box(
        modifier = Modifier
            .size(200.dp)
            .background(Color.LightGray)
    ) {
        ModelTransformOverlay(onTransform = { _, _ -> })
        Text("Transform Overlay Active", modifier = Modifier.align(Alignment.Center))
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewModelResizeOverlay() {
    Box(
        modifier = Modifier
            .size(200.dp)
            .background(Color.LightGray)
    ) {
        ModelResizeOverlay(
            onResize = {},
            modifier = Modifier.align(Alignment.BottomEnd)
        )
    }
}

