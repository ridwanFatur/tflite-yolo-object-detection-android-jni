package com.ridwanfatur.runtflite.components.camera.camera_preview

import android.content.Context
import android.util.Log
import android.view.ViewGroup
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntSize
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.atomic.AtomicBoolean


private const val TAG = "CameraContentView"

data class CameraContentState(
    val cameraOptions: List<Pair<String, CameraSelector>> = listOf(
        "Back Camera" to CameraSelector.DEFAULT_BACK_CAMERA,
        "Front Camera" to CameraSelector.DEFAULT_FRONT_CAMERA
    ),
    var cameraSelector: CameraSelector,
    var expanded: Boolean = false,
    var cameraSize: Size? = null,
    val isComponentActive: Boolean = true,
    val onClickDropdown: () -> Unit,
    val onSetExpanded: (Boolean) -> Unit,
    val onSelectCameraOption: (CameraSelector) -> Unit,
    val onSizeChanged: (IntSize) -> Unit,
    val onSetFactoryAndroidView: (Context) -> PreviewView
)

@Composable
fun rememberCameraContent(
    onImageUpdated: (ImageProxy, Size, CameraSelector, onSuccess: () -> Unit) -> Unit,
    defaultCameraSelector: CameraSelector = CameraSelector.DEFAULT_BACK_CAMERA,
): CameraContentState {
    val context = LocalContext.current
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current

    var cameraSelector by remember { mutableStateOf(defaultCameraSelector) }
    var expanded by remember { mutableStateOf(false) }
    var preview by remember { mutableStateOf<androidx.camera.core.Preview?>(null) }
    var cameraProvider by remember { mutableStateOf<ProcessCameraProvider?>(null) }
    var previewView by remember { mutableStateOf<PreviewView?>(null) }
    var imageAnalysis by remember { mutableStateOf<ImageAnalysis?>(null) }
    val coroutineScope = rememberCoroutineScope()
    var cameraSize by remember { mutableStateOf<Size?>(null) }

    val isComponentActive = remember { AtomicBoolean(true) }
    val isProcessing = remember { AtomicBoolean(false) }
    var currentProcessingJob by remember { mutableStateOf<Job?>(null) }

    val cameraOptions = listOf(
        "Back Camera" to CameraSelector.DEFAULT_BACK_CAMERA,
        "Front Camera" to CameraSelector.DEFAULT_FRONT_CAMERA
    )

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> {
                    Log.d(TAG, "Lifecycle ON_PAUSE - stopping processing")
                    isComponentActive.set(false)
                    currentProcessingJob?.cancel()
                }

                Lifecycle.Event.ON_RESUME -> {
                    Log.d(TAG, "Lifecycle ON_RESUME - resuming processing")
                    isComponentActive.set(true)
                }

                Lifecycle.Event.ON_DESTROY -> {
                    Log.d(TAG, "Lifecycle ON_DESTROY - cleaning up")
                    isComponentActive.set(false)
                    currentProcessingJob?.cancel()
                    cameraProvider?.unbindAll()
                }

                else -> {}
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            Log.d(TAG, "Disposing CameraContentView")
            isComponentActive.set(false)
            currentProcessingJob?.cancel()
            lifecycleOwner.lifecycle.removeObserver(observer)
            cameraProvider?.unbindAll()
        }
    }

    fun bindCamera(provider: ProcessCameraProvider, selector: CameraSelector) {
        try {
            if (!isComponentActive.get()) {
                Log.d(TAG, "Component not active, skipping camera binding")
                return
            }

            provider.unbindAll()

            val newPreview = androidx.camera.core.Preview.Builder().build()
            preview = newPreview

            val newImageAnalysis = ImageAnalysis.Builder()
                .setOutputImageFormat(ImageAnalysis.OUTPUT_IMAGE_FORMAT_RGBA_8888)
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .build()

            newImageAnalysis.setAnalyzer(ContextCompat.getMainExecutor(context)) { imageProxy ->
                if (!isComponentActive.get() || !isProcessing.compareAndSet(false, true)) {
                    imageProxy.close()
                    return@setAnalyzer
                }

                if (cameraSize == null) {
                    isProcessing.set(false)
                    imageProxy.close()
                    return@setAnalyzer
                }

                currentProcessingJob?.cancel()

                currentProcessingJob = coroutineScope.launch {
                    try {
                        withContext(Dispatchers.Default) {
                            if (!isComponentActive.get() || !isActive) {
                                return@withContext
                            }

                            try {
                                onImageUpdated(
                                    imageProxy,
                                    cameraSize!!,
                                    cameraSelector,
                                    {
                                        isProcessing.set(false)
                                    }
                                )
                            } catch (e: Exception) {
                                Log.e(TAG, "Error processing image", e)
                            }
                        }
                    } catch (e: Exception) {
                        Log.e(TAG, "Error in processing coroutine", e)
                    } finally {
//                        isProcessing.set(false)
                        try {
                            imageProxy.close()
                        } catch (e: Exception) {
                            Log.e(TAG, "Error closing image proxy", e)
                        }
                    }
                }
            }

            imageAnalysis = newImageAnalysis

            previewView?.let { pv ->
                if (isComponentActive.get()) {
                    newPreview.setSurfaceProvider(pv.surfaceProvider)
                    provider.bindToLifecycle(
                        lifecycleOwner,
                        selector,
                        newPreview,
                        newImageAnalysis
                    )
                }
            }
        } catch (exc: Exception) {
            Log.e(TAG, "Use case binding failed", exc)
        }
    }

    fun onClickDropdown() {
        if (isComponentActive.get()) {
            expanded = !expanded
        }
    }

    fun onSetExpanded(newExpanded: Boolean) {
        expanded = newExpanded
    }

    fun onSelectCameraOption(selector: CameraSelector) {
        if (isComponentActive.get()) {
            expanded = false
            cameraSelector = selector
            currentProcessingJob?.cancel()
            cameraProvider?.let { provider ->
                bindCamera(provider, selector)
            }
        }
    }

    fun onSizeChanged(size: IntSize) {
        if (cameraSize == null && isComponentActive.get()) {
            cameraSize = Size(size.width.toFloat(), size.height.toFloat())
            Log.d(
                TAG,
                "Camera size initialized: ${cameraSize?.width} | ${cameraSize?.height}"
            )
        }
    }

    fun onSetFactoryAndroidView(ctx: Context): PreviewView {
        val newPreviewView = PreviewView(ctx).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            scaleType = PreviewView.ScaleType.FILL_CENTER
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
        }
        previewView = newPreviewView

        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        cameraProviderFuture.addListener({
            if (isComponentActive.get()) {
                try {
                    val provider = cameraProviderFuture.get()
                    cameraProvider = provider
                    bindCamera(provider, cameraSelector)
                } catch (e: Exception) {
                    Log.e(TAG, "Error getting camera provider", e)
                }
            }
        }, ContextCompat.getMainExecutor(context))

        return newPreviewView
    }

    return CameraContentState(
        cameraOptions = cameraOptions,
        cameraSelector = cameraSelector,
        expanded = expanded,
        cameraSize = cameraSize,
        isComponentActive = isComponentActive.get(),
        onClickDropdown = { onClickDropdown() },
        onSetExpanded = { newExpanded ->
            onSetExpanded(newExpanded)
        },
        onSelectCameraOption = { selector ->
            onSelectCameraOption(selector)
        },
        onSizeChanged = { size ->
            onSizeChanged(size)
        },
        onSetFactoryAndroidView = { ctx ->
            onSetFactoryAndroidView(ctx)
        }
    )
}