#ifndef YOLO11_TENSORFLOW_LITE_CONVERT_TO_KOTLIN_CLASS_LIST_H
#define YOLO11_TENSORFLOW_LITE_CONVERT_TO_KOTLIN_CLASS_LIST_H

#include "types.h"
#include <jni.h>
#include <vector>

jobject yolo11_convert_to_kotlin_class_list(JNIEnv *env, const std::vector<YoloDetectionResult> &results);
jobject yolo11_create_dummy_kotlin_class_list(JNIEnv *env);

#endif //YOLO11_TENSORFLOW_LITE_CONVERT_TO_KOTLIN_CLASS_LIST_H
