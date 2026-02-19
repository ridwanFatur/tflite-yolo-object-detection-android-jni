package com.ridwanfatur.runtflite

import android.graphics.Bitmap
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.ridwanfatur.runtflite.pages.home.HomePage
import com.ridwanfatur.runtflite.pages.yolo11.Yolo11CppPage
import com.ridwanfatur.runtflite.pages.yolo11.Yolo11Page
import com.ridwanfatur.runtflite.ui.theme.RunTfliteTheme

class MainActivity : ComponentActivity() {
    external fun releaseYolo11Model()
    external fun loadYolo11Model()
    external fun inferenceYolo11Model(
        bitmap: Bitmap,
        sizeWidth: Int,
        sizeHeight: Int
    ): List<Yolo11Result>

    companion object {
        init {
            System.loadLibrary("native-lib")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RunTfliteTheme {
                val navController = rememberNavController()

                NavHost(navController, startDestination = RouteConstants.HOME_PAGE) {
                    composable(RouteConstants.HOME_PAGE) { HomePage(navController) }
                    composable(RouteConstants.YOLO_11_KOTLIN_PAGE) { Yolo11Page() }
                    composable(RouteConstants.YOLO_11_CPP_PAGE) {
                        Yolo11CppPage(
                            loadModel = { loadYolo11Model() },
                            releaseModel = {
                                releaseYolo11Model()
                            },
                            inferenceModel = { bitmap, size ->
                                inferenceYolo11Model(
                                    bitmap,
                                    size.width.toInt(),
                                    size.height.toInt()
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}
