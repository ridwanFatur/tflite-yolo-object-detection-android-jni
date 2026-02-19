#ifndef YOLO11_TO_IMAGE_CALCULATOR_H
#define YOLO11_TO_IMAGE_CALCULATOR_H

#include <string>
#include <memory>
#include <jni.h>

class Image;

std::unique_ptr<Image> yolo11_to_image_calculator(JNIEnv *env, jobject bitmap);

#endif
