package com.sapan.object3d.viewmodel

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.DpSize

@Stable
class ModelItemState(
    val id: Long,
    val assetPath: String,
    val name: String,
    initialOffset: DpOffset,
    initialSize: DpSize,
) {
    var offset by mutableStateOf(initialOffset)
    var size by mutableStateOf(initialSize)
    var isInteracting by mutableStateOf(value = false)
}

data class MainUiState(
    val models: List<ModelItemState> = emptyList(),
    val errorMessage: String? = null
)
