package com.sapan.object3d.ui.components

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.google.android.filament.Engine
import com.sapan.object3d.data.ModelRepository
import com.sapan.object3d.util.NativeMemoryProfiler
import com.sapan.object3d.viewmodel.ModelItemState
import io.github.sceneview.SceneView
import io.github.sceneview.loaders.ModelLoader
import io.github.sceneview.math.Position
import io.github.sceneview.model.ModelInstance
import io.github.sceneview.rememberCameraManipulator
import androidx.compose.ui.tooling.preview.Preview
import com.sapan.object3d.ui.profile.TrackRecompositions

@Composable
fun ModelContainer(
    state: ModelItemState,
    engine: Engine,
    modelLoader: ModelLoader,
    repository: ModelRepository,
    onDelete: () -> Unit,
) {
    val tag = "ModelContainer"
    val context = LocalContext.current
    val fileName = state.assetPath.substringAfterLast('/')
    TrackRecompositions("$fileName [ID:${state.id}]")
    val cameraManipulator = rememberCameraManipulator()

    var modelInstance by remember { mutableStateOf<ModelInstance?>(null) }
    var isLoading by remember { mutableStateOf(value = true) }
    var loadError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(state.assetPath) {
        isLoading = true
        loadError = null

        try {
            Log.d(tag, "Loading: ${state.assetPath.takeLast(50)}...")
            val byteBuffer = repository.loadModelAsByteBuffer(context, state.assetPath)

            if (byteBuffer != null) {
                NativeMemoryProfiler.logModelAllocation(state.id, state.assetPath, byteBuffer.remaining())
                val instance = modelLoader.createModelInstance(byteBuffer)
                modelInstance = instance
                Log.d(tag, "Successfully loaded via ByteBuffer")
            } else {
                loadError = if (com.sapan.object3d.util.MemoryManager.isLowMemoryMode) {
                    "Out of Memory: The system is under too much pressure to load this model."
                } else {
                    "Could not read model file. Check if it's a valid GLB."
                }
            }
        } catch (e: Exception) {
            loadError = e.message ?: "Unknown error"
            Log.e(tag, "Failed to load model", e)
        } finally {
            isLoading = false
        }
    }

    DisposableEffect(state.id) {
        onDispose {
            NativeMemoryProfiler.logModelDeallocation(state.id)
        }
    }

    StatelessModelContainer(
        offset = state.offset,
        size = state.size,
        isInteracting = state.isInteracting,
        isLoading = isLoading,
        loadError = loadError,
        modelInstance = modelInstance,
        engine = engine,
        modelLoader = modelLoader,
        cameraManipulator = cameraManipulator,
        onOffsetChange = { state.offset = it },
        onSizeChange = { state.size = it },
        onToggleInteraction = { state.isInteracting = !state.isInteracting },
        onDelete = onDelete
    )
}

@Composable
fun StatelessModelContainer(
    offset: DpOffset,
    size: DpSize,
    isInteracting: Boolean,
    isLoading: Boolean,
    loadError: String?,
    modelInstance: ModelInstance?,
    engine: Engine?,
    modelLoader: ModelLoader?,
    cameraManipulator: io.github.sceneview.gesture.CameraGestureDetector.CameraManipulator?,
    onOffsetChange: (DpOffset) -> Unit,
    onSizeChange: (DpSize) -> Unit,
    onToggleInteraction: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current

    Box(
        modifier = modifier
            .offset(offset.x, offset.y)
            .size(size)
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .border(
                width = if (isInteracting) 4.dp else 2.dp,
                color = if (isInteracting) MaterialTheme.colorScheme.primary else Color.LightGray.copy(alpha = 0.5f),
                shape = RoundedCornerShape(16.dp)
            )
    ) {
        if (engine != null && modelLoader != null) {
            SceneView(
                modifier = Modifier.fillMaxSize(),
                engine = engine,
                modelLoader = modelLoader,
                cameraManipulator = if (isInteracting) cameraManipulator else null,
                isOpaque = false
            ) {
                modelInstance?.let {
                    ModelNode(
                        modelInstance = it,
                        scaleToUnits = 1.0f,
                        centerOrigin = Position(x = 0f, y = 0f, z = 0f)
                    )
                }
            }
        } else {
            // Placeholder for Preview
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.DarkGray),
                contentAlignment = Alignment.Center
            ) {
                Text("3D Scene Placeholder", color = Color.White)
            }
        }

        if (isLoading) {
            ModelLoadingOverlay()
        }

        loadError?.let {
            ModelErrorOverlay(it)
        }

        // Gesture Overlay
        if (!isInteracting) {
            ModelTransformOverlay(
                onTransform = { pan, zoom ->
                    with(density) {
                        val newOffset = DpOffset(offset.x + pan.x.toDp(), offset.y + pan.y.toDp())
                        onOffsetChange(newOffset)
                        val newWidth = (size.width * zoom).coerceIn(120.dp, 1000.dp)
                        val newHeight = (size.height * zoom).coerceIn(120.dp, 1000.dp)
                        onSizeChange(DpSize(newWidth, newHeight))
                    }
                }
            )
        }

        // Buttons
        ModelActionButtons(
            isInteracting = isInteracting,
            onToggleInteraction = onToggleInteraction,
            onDelete = onDelete,
            modifier = Modifier.align(Alignment.TopEnd)
        )

        // Mode Label
        ModelModeLabel(
            isInteracting = isInteracting,
            modifier = Modifier.align(Alignment.BottomStart)
        )

        // Resize Handle
        if (!isInteracting) {
            ModelResizeOverlay(
                onResize = { dragAmount ->
                    with(density) {
                        val newWidth = (size.width + dragAmount.x.toDp()).coerceIn(120.dp, 1000.dp)
                        val newHeight = (size.height + dragAmount.y.toDp()).coerceIn(120.dp, 1000.dp)
                        onSizeChange(DpSize(newWidth, newHeight))
                    }
                },
                modifier = Modifier.align(Alignment.BottomEnd)
            )
        }
    }
}

@Preview
@Composable
fun PreviewStatelessModelContainer() {
    Box(Modifier.fillMaxSize()) {
        StatelessModelContainer(
            offset = DpOffset(20.dp, 20.dp),
            size = DpSize(250.dp, 250.dp),
            isInteracting = false,
            isLoading = false,
            loadError = null,
            modelInstance = null,
            engine = null,
            modelLoader = null,
            cameraManipulator = null,
            onOffsetChange = {},
            onSizeChange = {},
            onToggleInteraction = {},
            onDelete = {}
        )
    }
}
