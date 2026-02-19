package com.ridwanfatur.runtflite.utils
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Matrix
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageProxy
import androidx.compose.ui.geometry.Size
import androidx.core.graphics.blue
import androidx.core.graphics.green
import androidx.core.graphics.red
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.ByteArrayOutputStream

class ImageUtils {
    companion object {
        fun convertBitmapToArray(bitmap: Bitmap): Array<Array<Array<FloatArray>>> {
            val width = bitmap.width
            val height = bitmap.height

            val output = Array(1) {
                Array(height) {
                    Array(width) {
                        FloatArray(3)
                    }
                }
            }
            for (y in 0 until height) {
                for (x in 0 until width) {
                    val pixel = bitmap.getPixel(x, y)
                    output[0][y][x][0] = pixel.red / 255f
                    output[0][y][x][1] = pixel.green / 255f
                    output[0][y][x][2] = pixel.blue / 255f
                }
            }

            return output
        }

        fun bitmapToMultipartBodyPart(bitmap: Bitmap, fileName: String = "image.jpg"): MultipartBody.Part {
            val stream = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, stream)
            val byteArray = stream.toByteArray()
            val requestBody = byteArray.toRequestBody("image/jpeg".toMediaType())
            return MultipartBody.Part.createFormData("file", fileName, requestBody)
        }

        fun preprocessImageProxy(origin: ImageProxy, screenSize: Size, cameraSelector: CameraSelector): Bitmap {
            fun cropBitmapCenter(source: Bitmap) : Bitmap {
                val targetHeight = ((screenSize.width * source.width) / screenSize.height).toInt()
                val targetWidth = source.width

                val xOffset = (source.width - targetWidth) / 2
                val yOffset = (source.height - targetHeight) / 2

                val safeX = xOffset.coerceAtLeast(0)
                val safeY = yOffset.coerceAtLeast(0)
                val safeWidth = targetWidth.coerceAtMost(source.width)
                val safeHeight = targetHeight.coerceAtMost(source.height)

                return Bitmap.createBitmap(source, safeX, safeY, safeWidth, safeHeight)
            }

            val bitmap = origin.toBitmap()
            val croppedImage = cropBitmapCenter(bitmap)

            val degrees = origin.imageInfo.rotationDegrees
            val matrix = Matrix()
            matrix.postRotate(degrees.toFloat())

            if (cameraSelector == CameraSelector.DEFAULT_FRONT_CAMERA) {
                matrix.postScale(-1f, 1f)
            }

            return Bitmap.createBitmap(
                croppedImage,
                0,
                0,
                croppedImage.width,
                croppedImage.height,
                matrix,
                true
            )
        }
    }
}