package com.ridwanfatur.runtflite.pages.yolo11

import android.Manifest
import android.util.Log
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import com.ridwanfatur.runtflite.ModelPathConstants
import com.ridwanfatur.runtflite.Yolo11Result
import com.ridwanfatur.runtflite.components.camera.CameraPermissionRequestView
import com.ridwanfatur.runtflite.components.camera.camera_preview.CameraContentView
import com.ridwanfatur.runtflite.components.camera.rememberCameraPermission
import com.ridwanfatur.runtflite.utils.ImageUtils
import com.ridwanfatur.runtflite.utils.TensorflowLiteUtils
import org.tensorflow.lite.Interpreter
import org.tensorflow.lite.gpu.GpuDelegate

@Preview(showBackground = true)
@Composable
fun Yolo11Page() {
    val context = LocalContext.current
    val cameraPermissionState = rememberCameraPermission()
    var detectionResults by remember { mutableStateOf<List<Yolo11Result>>(emptyList()) }

    val interpreter = remember {
        try {
            val modelBuffer = TensorflowLiteUtils.loadModelFile(context.assets, ModelPathConstants.YOLO_11)

            val options = Interpreter.Options()
            try {
                val gpuDelegate = GpuDelegate()
                options.addDelegate(gpuDelegate)
                Log.d("GPU_CHECK", "GPU Delegate created")
            } catch (e: Exception) {
                Log.d("GPU_CHECK", "Failed to create GPU Delegate: ${e.message}")
            }

            Interpreter(modelBuffer, options)
        } catch (e: Exception) {
            Log.e("ModelLoad", "Failed to load model: ${e.message}")
            null
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            interpreter?.close()
        }
    }

    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
        ) {
            if (cameraPermissionState.hasPermission) {
                if (interpreter != null){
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

                                val input = Yolo11KotlinUtils.preprocessInput(newImage)
                                val output = Yolo11KotlinUtils.runInference(interpreter, input)
                                val results = Yolo11KotlinUtils.postprocessingOutput(output, cameraSize)
                                detectionResults = results
                                onSuccess()
                            } catch (e: Exception) {
                                Log.d("Yolo11", e.toString())
                            }

                        }
                    )
                } else {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Failed to load model")
                    }
                }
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