package com.ridwanfatur.runtflite.components.camera.camera_preview

import android.util.Log
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageProxy
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.viewinterop.AndroidView


@Composable
fun CameraContentView(
    boxView: (@Composable (cameraSize: Size?) -> Unit)? = null,
    onImageUpdated: (ImageProxy, Size, CameraSelector, () -> Unit) -> Unit,
    defaultCameraSelector: CameraSelector = CameraSelector.DEFAULT_BACK_CAMERA,
    hideCameraSelector: Boolean = false,
) {
    val cameraContentState = rememberCameraContent(
        onImageUpdated = onImageUpdated,
        defaultCameraSelector = defaultCameraSelector
    )

    Column(modifier = Modifier.fillMaxSize()) {
        if (!hideCameraSelector) {
            CameraSelectorDropdown(
                expanded = cameraContentState.expanded,
                onClickDropdown = {
                    cameraContentState.onClickDropdown()
                },
                cameraOptions = cameraContentState.cameraOptions,
                cameraSelector = cameraContentState.cameraSelector,
                onSetExpanded = { newExpanded ->
                    cameraContentState.onSetExpanded(newExpanded)
                },
                onSelectCameraOption = { selector ->
                    cameraContentState.onSelectCameraOption(selector)
                }
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .onSizeChanged { size ->
                    cameraContentState.onSizeChanged(size)
                }
        ) {
            AndroidView(
                factory = { ctx ->
                    cameraContentState.onSetFactoryAndroidView(ctx)
                },
                modifier = Modifier.fillMaxSize(),
            )

            if (cameraContentState.isComponentActive) {
                boxView?.invoke(cameraContentState.cameraSize)
            }
        }
    }
}