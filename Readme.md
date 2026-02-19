# Run TFLite with C++ JNI and Kotlin

This project demonstrates how to run **TensorFlow Lite** models on Android using both **C++ JNI** and **pure Kotlin** implementations.  
It combines high-performance native inference with easy Kotlin integration for building real-time applications.

## Requirements

Make sure you have the following libraries in your Android project:

- `D:/SDK/Tensorflow/libs/android/arm64/libtensorflowlite_c.so`  
- `D:/SDK/Tensorflow/libs/android/arm64/libtensorflowlite_gpu_delegate.so`

These libraries are required for the **C++ JNI** implementations.

## Features

The app provides four main features:

1. **YOLOv11 Object Detection (Kotlin)**  
   Advanced object detection with the **YOLOv11 nano model** from Ultralytics, implemented in pure Kotlin.

2. **YOLOv11 High Performance (JNI C++)**  
   High-speed YOLOv11 object detection using JNI C++ backend for maximum efficiency in real-time scenarios.

## Screenshots

![RunTflite2](RunTflite3.jpeg)

---

## Tech Stack

- **TensorFlow Lite** (C++ JNI + Kotlin APIs)  
- **YOLOv11** object detection model  
- **Jetpack Compose** for UI  

---
