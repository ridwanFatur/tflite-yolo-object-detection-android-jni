package com.ridwanfatur.runtflite.pages.yolo11

import androidx.compose.ui.geometry.Size
import com.ridwanfatur.runtflite.Yolo11Result
import okhttp3.MultipartBody
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part


data class YoloResponse(
    val boxes: List<List<Float>>,
    val scores: List<Float>,
    val classes: List<Float>
)

interface YoloApiService {
    @Multipart
    @POST("/yolo")
    suspend fun uploadImage(@Part image: MultipartBody.Part): YoloResponse
}

object RetrofitClient {
    private const val BASE_URL = "http://10.11.131.209:8003/"

    val apiService: YoloApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(YoloApiService::class.java)
    }
}

class Yolo11KotlinTritonUtils {
    companion object {
        fun postprocess(response: YoloResponse, cameraSize: Size): List<Yolo11Result>  {
            val boxes = response.boxes
            val scores = response.scores
            val classes = response.classes.map { it.toInt() }
            val inputSize = 640

            val results = mutableListOf<Yolo11Result>()
            val scaleX = cameraSize.width / inputSize
            val scaleY = cameraSize.height / inputSize

            for (i in boxes.indices) {
                val detectedBox = boxes[i]
                val detectedScore = scores[i]
                val detectedClass = classes[i]

                val xMin = detectedBox[0] * scaleX
                val yMin = detectedBox[1] * scaleY
                val xMax = detectedBox[2] * scaleX
                val yMax = detectedBox[3] * scaleY

                val x = xMin
                val y = yMin
                val width = xMax - xMin
                val height = yMax - yMin

                val box = Yolo11Result(
                    x = x.toDouble(),
                    y = y.toDouble(),
                    width = width.toDouble(),
                    height = height.toDouble(),
                    label = Yolo11CocoClassNames.VALUES.getOrElse(detectedClass) { "Unknown" },
                    confidence = detectedScore.toDouble()
                )

                results.add(box)
            }

            return results
        }
    }
}