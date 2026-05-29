package com.sapan.object3d.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import com.sapan.object3d.data.ModelAsset
import com.sapan.object3d.data.ModelRepository
import com.sapan.object3d.ui.components.ModelContainer
import com.sapan.object3d.viewmodel.MainViewModel
import com.sapan.object3d.viewmodel.ModelItemState
import io.github.sceneview.rememberEngine
import io.github.sceneview.rememberModelLoader
import com.google.android.filament.Engine
import io.github.sceneview.loaders.ModelLoader

import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.sapan.object3d.ui.profile.PerformanceOverlay
import com.sapan.object3d.ui.profile.TrackRecompositions
import com.sapan.object3d.ui.theme.Object3DTheme

@Composable
fun MainScreen(viewModel: MainViewModel = hiltViewModel()) {
    TrackRecompositions("MainScreen")
    val context = LocalContext.current
    val engine = rememberEngine()
    val modelLoader = rememberModelLoader(engine)

    val uiState by viewModel.uiState.collectAsState()

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let { viewModel.addLocalModel(context, it) }
    }

    StatelessMainScreen(
        models = uiState.models,
        availableModels = viewModel.availableModels,
        engine = engine,
        modelLoader = modelLoader,
        repository = viewModel.repository,
        onAddModel = { viewModel.addModel(it) },
        onRemoveModel = { viewModel.removeModel(it) },
        onPickLocal = { filePickerLauncher.launch("*/*") }
    )

    // Error handling via Snackbar or similar could be added here using uiState.errorMessage
    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let {
            viewModel.clearError()
        }
    }
}

@Composable
fun StatelessMainScreen(
    models: List<ModelItemState>,
    availableModels: List<ModelAsset>,
    engine: Engine?,
    modelLoader: ModelLoader?,
    repository: ModelRepository?,
    onAddModel: (ModelAsset) -> Unit,
    onRemoveModel: (ModelItemState) -> Unit,
    onPickLocal: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        floatingActionButton = {
            ModelFAB(
                availableModels = availableModels,
                onAddAsset = onAddModel,
                onPickLocal = onPickLocal
            )
        }
    ) { innerPadding ->
        MainScreenContent(
            modifier = Modifier.padding(innerPadding),
            models = models,
            engine = engine,
            modelLoader = modelLoader,
            repository = repository,
            onRemoveModel = onRemoveModel
        )
    }
}

@Composable
fun ModelFAB(
    availableModels: List<ModelAsset>,
    onAddAsset: (ModelAsset) -> Unit,
    onPickLocal: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showMenu by remember { mutableStateOf(false) }
    Box(modifier) {
        FloatingActionButton(
            onClick = { showMenu = true },
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ) {
            Text("+", style = MaterialTheme.typography.headlineMedium)
        }
        DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
            availableModels.forEach { asset ->
                DropdownMenuItem(
                    text = { Text(asset.name) },
                    onClick = {
                        onAddAsset(asset)
                        showMenu = false
                    }
                )
            }
            HorizontalDivider()
            DropdownMenuItem(
                text = { Text("Pick Local (.glb)") },
                onClick = {
                    onPickLocal()
                    showMenu = false
                }
            )
        }
    }
}

@Composable
fun MainScreenContent(
    models: List<ModelItemState>,
    engine: Engine?,
    modelLoader: ModelLoader?,
    repository: ModelRepository?,
    onRemoveModel: (ModelItemState) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFE0E0E0))
    ) {
        if (engine != null && modelLoader != null && repository != null) {
            models.forEach { modelState ->
                key(modelState.id) {
                    ModelContainer(
                        state = modelState,
                        engine = engine,
                        modelLoader = modelLoader,
                        repository = repository,
                        onDelete = { onRemoveModel(modelState) }
                    )
                }
            }
        } else {
            // Placeholder for Preview
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("3D Scene Container", color = Color.Gray)
                if (models.isNotEmpty()) {
                    Text("${models.size} models added", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
            }
        }

        if (models.isEmpty()) {
            Text(
                "Tap + to add a model",
                modifier = Modifier.align(Alignment.Center),
                color = Color.DarkGray
            )
        }

        // Real-time Performance Monitor
        PerformanceOverlay()
    }
}

// region Previews

@Preview(showBackground = true)
@Composable
fun PreviewStatelessMainScreen() {
    Object3DTheme {
        StatelessMainScreen(
            models = listOf(),
            availableModels = listOf(ModelAsset("Boat", "models/toy_boat.glb")),
            engine = null,
            modelLoader = null,
            repository = null,
            onAddModel = {},
            onRemoveModel = {},
            onPickLocal = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewModelFAB() {
    Object3DTheme {
        Box(Modifier.padding(50.dp)) {
            ModelFAB(
                availableModels = listOf(ModelAsset("Boat", "models/toy_boat.glb")),
                onAddAsset = {},
                onPickLocal = {}
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewMainScreenContent() {
    Object3DTheme {
        MainScreenContent(
            models = listOf(),
            engine = null,
            modelLoader = null,
            repository = null,
            onRemoveModel = {}
        )
    }
}

// endregion
