package com.ridwanfatur.runtflite.pages.yolo11

import android.Manifest
import android.util.Log
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.ridwanfatur.runtflite.Yolo11Result
import com.ridwanfatur.runtflite.components.camera.CameraPermissionRequestView
import com.ridwanfatur.runtflite.components.camera.camera_preview.CameraContentView
import com.ridwanfatur.runtflite.components.camera.rememberCameraPermission
import android.graphics.Bitmap
import androidx.compose.ui.geometry.Size
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.runtime.LaunchedEffect
import com.ridwanfatur.runtflite.utils.ImageUtils

@Composable
fun Yolo11CppPage(
    loadModel: () -> Unit,
    releaseModel: () -> Unit,
    inferenceModel: (Bitmap, Size) -> List<Yolo11Result>
) {
    val cameraPermissionState = rememberCameraPermission()
    var detectionResults by remember { mutableStateOf<List<Yolo11Result>>(emptyList()) }

    var isModelLoaded by remember { mutableStateOf(false) }
    var isLoadingModel by remember { mutableStateOf(false) }
    var loadingError by remember { mutableStateOf<String?>(null) }
    var isProcessingInference by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        isLoadingModel = true
        loadingError = null
        try {
            withContext(Dispatchers.IO) {
                loadModel()
            }
            isModelLoaded = true
        } catch (e: Exception) {
            loadingError = e.message
        } finally {
            isLoadingModel = false
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            isProcessingInference = false
            isModelLoaded = false
            releaseModel()
        }
    }

    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
        ) {
            if (cameraPermissionState.hasPermission) {
                CameraContentView(
                    boxView = { _ ->
                        Yolo11Canvas(detectionResults)
                    },
                    onImageUpdated = { imageProxy, cameraSize, cameraSelector, onSuccess ->
                        try {
                            val newImage = ImageUtils.preprocessImageProxy(
                                imageProxy,
                                screenSize = cameraSize,
                                cameraSelector = cameraSelector
                            )

                            if (isModelLoaded && !isProcessingInference) {
                                isProcessingInference = true
                                val results = inferenceModel(newImage, cameraSize)
                                detectionResults = results.map { result ->
                                    val classIndex = result.label.toIntOrNull() ?: -1
                                    val labelName = Yolo11CocoClassNames.VALUES.getOrElse(classIndex) { "unknown" }

                                    Yolo11Result(
                                        x = result.x,
                                        y = result.y,
                                        width = result.width,
                                        height = result.height,
                                        label = labelName,
                                        confidence = result.confidence
                                    )
                                }
                                isProcessingInference = false
                            }
                            newImage.recycle()
                            onSuccess()
                        } catch (e: Exception) {
                            isProcessingInference = false
                            Log.d("Yolo11", e.toString())
                        }
                    }
                )
            } else {
                CameraPermissionRequestView(
                    onRequestPermission = {
                        cameraPermissionState.permissionLauncher.launch(Manifest.permission.CAMERA)
                    }
                )
            }
        }
    }
}