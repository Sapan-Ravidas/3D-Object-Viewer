package com.sapan.object3d.viewmodel

import android.content.Context
import android.net.Uri
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sapan.object3d.data.ModelAsset
import com.sapan.object3d.data.ModelRepository
import com.sapan.object3d.util.MemoryManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicLong
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    val repository: ModelRepository
) : ViewModel() {

    private val idGenerator = AtomicLong(1)
    val availableModels = repository.getAvailableModels()

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    fun addModel(asset: ModelAsset) {
        if (MemoryManager.isLowMemoryMode && _uiState.value.models.size >= 10) {
            _uiState.update { it.copy(errorMessage = "System memory is too low to add more models safely.") }
            return
        }

        val newModel = ModelItemState(
            id = idGenerator.getAndIncrement(),
            assetPath = asset.path,
            name = asset.name,
            initialOffset = DpOffset(50.dp, 50.dp),
            initialSize = DpSize(250.dp, 250.dp)
        )

        _uiState.update { it.copy(models = it.models + newModel) }
    }

    fun removeModel(state: ModelItemState) {
        _uiState.update { it.copy(models = it.models.filter { m -> m.id != state.id }) }
        viewModelScope.launch {
            repository.deleteCachedModel(state.assetPath)
        }
    }

    fun addLocalModel(context: Context, uri: Uri) {
        if (MemoryManager.isLowMemoryMode && _uiState.value.models.size >= 10) {
            _uiState.update { it.copy(errorMessage = "System memory is too low to add more models safely.") }
            return
        }

        val originalFileName = uri.lastPathSegment?.substringAfterLast(':') ?: "local_model.glb"
        viewModelScope.launch {
            repository.cacheLocalModel(context, uri)?.let { cachedPath ->
                val newModel = ModelItemState(
                    id = idGenerator.getAndIncrement(),
                    assetPath = cachedPath,
                    name = originalFileName,
                    initialOffset = DpOffset(80.dp, 80.dp),
                    initialSize = DpSize(250.dp, 250.dp)
                )
                _uiState.update { it.copy(models = it.models + newModel) }
            } ?: run {
                _uiState.update { it.copy(errorMessage = "Failed to cache or read the local GLB file.") }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}
