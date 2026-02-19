package com.ridwanfatur.runtflite

data class Yolo11Result(
    val x: Double,
    val y: Double,
    val width: Double,
    val height: Double,
    val label: String,
    val confidence: Double
)