package com.sapan.object3d

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.sapan.object3d.ui.screens.MainScreen
import com.sapan.object3d.ui.theme.Object3DTheme
import com.sapan.object3d.util.MemoryManager
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        registerComponentCallbacks(MemoryManager)
        enableEdgeToEdge()
        setContent {
            Object3DTheme {
                MainScreen()
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        unregisterComponentCallbacks(MemoryManager)
    }
}
