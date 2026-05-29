package com.sapan.object3d.viewmodel

import com.sapan.object3d.data.ModelAsset
import com.sapan.object3d.data.ModelRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class MainViewModelTest {

    private lateinit var viewModel: MainViewModel
    private lateinit var repository: ModelRepository

    @Before
    fun setup() {
        repository = ModelRepository()
        viewModel = MainViewModel(repository)
    }

    @Test
    fun `addModel should increase the size of models list`() {
        val asset = ModelAsset("Boat", "models/toy_boat.glb")
        viewModel.addModel(asset)
        
        assertEquals(1, viewModel.models.size)
        assertEquals("Boat", viewModel.models[0].name)
    }

    @Test
    fun `removeModel should decrease the size of models list`() {
        val asset = ModelAsset("Boat", "models/toy_boat.glb")
        viewModel.addModel(asset)
        val modelState = viewModel.models[0]
        
        viewModel.removeModel(modelState)
        
        assertTrue(viewModel.models.isEmpty())
    }

    @Test
    fun `multiple models should have unique incrementing IDs`() {
        val asset = ModelAsset("Boat", "models/toy_boat.glb")
        viewModel.addModel(asset)
        viewModel.addModel(asset)
        
        assertEquals(1L, viewModel.models[0].id)
        assertEquals(2L, viewModel.models[1].id)
    }
}
