cmake_minimum_required(VERSION 3.10)
project(tensorflow_project)

include_directories("D:/SDK/Tensorflow/tensorflow_src")

add_library(native-lib SHARED
        ultralytics_yolo11.cpp
				ultralytics_yolo11/to_image_calculator.cc
				ultralytics_yolo11/image_to_tensor_calculator.cc
				ultralytics_yolo11/inference_calculator.cc
				ultralytics_yolo11/tensors_to_detections_calculator.cc
				ultralytics_yolo11/convert_detection_calculator.cc
				ultralytics_yolo11/adjust_image_calculator.cc
				ultralytics_yolo11/convert_to_kotlin_class_list.cc
				ultralytics_yolo11/types.h
				ultralytics_yolo11/config.h
)

find_library(log-lib log)
find_library(android-lib android)
find_library(jnigraphics-lib jnigraphics)

target_link_libraries(native-lib
        ${log-lib}
        ${android-lib}
        ${jnigraphics-lib}
        "D:/SDK/Tensorflow/libs/android/arm64/libtensorflowlite_c.so"
        "D:/SDK/Tensorflow/libs/android/arm64/libtensorflowlite_gpu_delegate.so"
)