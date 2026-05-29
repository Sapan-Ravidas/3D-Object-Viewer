package com.sapan.object3d.data

import android.content.Context
import android.net.Uri
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer

class ModelRepository {

    private val TAG = "ModelRepository"

    fun getAvailableModels(): List<ModelAsset> = listOf(
        ModelAsset("Boat", "models/toy_boat.glb"),
        ModelAsset("Broken Egg", "models/st_happens.glb"),
        ModelAsset("Soft Toy", "models/shiba.glb"),
        ModelAsset("Harley Davidson", "models/harley-davidson_police.glb"),
        ModelAsset("Porsche 911", "models/free_1975_porsche_911_930_turbo.glb")
    )

    suspend fun cacheLocalModel(context: Context, uri: Uri): String? = withContext(Dispatchers.IO) {
        try {
            val modelsDir = File(context.filesDir, "models").apply { mkdirs() }
            val fileName = "model_${System.currentTimeMillis()}.glb"
            val targetFile = File(modelsDir, fileName)

            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(targetFile).use { output ->
                    input.copyTo(output)
                }
            }

            if (targetFile.exists() && targetFile.length() > 0) {
                val absolutePath = targetFile.absolutePath
                Log.d(TAG, "Model persisted: $absolutePath")
                absolutePath
            } else {
                Log.e(TAG, "Target file is empty")
                null
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to persist model", e)
            null
        }
    }

    suspend fun deleteCachedModel(path: String) = withContext(Dispatchers.IO) {
        if (path.startsWith("/")) {
            val file = File(path)
            if (file.exists()) {
                file.delete()
                Log.d("Object3D", "Deleted local model: $path")
            }
        }
    }

    suspend fun loadModelAsByteBuffer(context: Context, path: String): ByteBuffer? = withContext(Dispatchers.IO) {
        try {
            if (path.startsWith("/")) {
                val file = File(path)
                java.io.RandomAccessFile(file, "r").use { raf ->
                    raf.channel.map(java.nio.channels.FileChannel.MapMode.READ_ONLY, 0, raf.length())
                }
            } else {
                context.assets.open(path).use { stream ->
                    val bytes = stream.readBytes()
                    val buffer = ByteBuffer.allocateDirect(bytes.size)
                    buffer.put(bytes)
                    buffer.rewind()
                    buffer
                }
            }
        } catch (e: Throwable) {
            Log.e(TAG, "error loading model: $path", e)
            null
        }
    }
}