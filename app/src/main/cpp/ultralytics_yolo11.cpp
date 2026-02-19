#include <jni.h>
#include "tensorflow/lite/c/c_api.h"
#include "tensorflow/lite/delegates/gpu/delegate.h"

#include <android/asset_manager.h>
#include <android/asset_manager_jni.h>
#include <android/bitmap.h>
#include <android/log.h>
#include <vector>
#include <string>
#include <memory>

#include "ultralytics_yolo11/types.h"
#include "ultralytics_yolo11/config.h"
#include "ultralytics_yolo11/to_image_calculator.h"
#include "ultralytics_yolo11/image_to_tensor_calculator.h"
#include "ultralytics_yolo11/inference_calculator.h"
#include "ultralytics_yolo11/tensors_to_detections_calculator.h"
#include "ultralytics_yolo11/convert_detection_calculator.h"
#include "ultralytics_yolo11/adjust_image_calculator.h"
#include "ultralytics_yolo11/convert_to_kotlin_class_list.h"

static TfLiteModel *model = nullptr;
static TfLiteInterpreter *interpreter = nullptr;
static TfLiteDelegate *gpu_delegate = nullptr;

extern "C" JNIEXPORT void JNICALL
Java_com_ridwanfatur_runtflite_MainActivity_releaseYolo11Model(JNIEnv *env, jobject thiz) {
    if (interpreter) {
        TfLiteInterpreterDelete(interpreter);
        interpreter = nullptr;
    }
    if (model) {
        TfLiteModelDelete(model);
        model = nullptr;
    }
    if (gpu_delegate) {
        TfLiteGpuDelegateV2Delete(gpu_delegate);
        gpu_delegate = nullptr;
    }
}

extern "C" JNIEXPORT void JNICALL
Java_com_ridwanfatur_runtflite_MainActivity_loadYolo11Model(JNIEnv *env, jobject thiz) {
    const char *model_path = "yolo11n_float16.tflite";
    if (interpreter) {
        TfLiteInterpreterDelete(interpreter);
        interpreter = nullptr;
    }
    if (model) {
        TfLiteModelDelete(model);
        model = nullptr;
    }

    jclass contextClass = env->GetObjectClass(thiz);
    jmethodID getAssetsMethod = env->GetMethodID(
            contextClass,
            "getAssets",
            "()Landroid/content/res/AssetManager;");
    jobject assetManager = env->CallObjectMethod(thiz, getAssetsMethod);
    AAssetManager *mgr = AAssetManager_fromJava(env, assetManager);
    if (!mgr) {
        return;
    }
    AAsset *asset = AAssetManager_open(
            mgr,
            model_path,
            AASSET_MODE_BUFFER);
    if (!asset) {
        return;
    }

    size_t fileSize = AAsset_getLength(asset);
    char *buffer = new char[fileSize];
    int bytesRead = AAsset_read(asset, buffer, fileSize);
    AAsset_close(asset);

    if (bytesRead != fileSize) {
        delete[] buffer;
        return;
    }

    model = TfLiteModelCreate(buffer, fileSize);
    if (!model) {
        delete[] buffer;
        return;
    }

    /** Check GPU */
    TfLiteGpuDelegateOptionsV2 gpu_opts = TfLiteGpuDelegateOptionsV2Default();
    gpu_opts.inference_preference = TFLITE_GPU_INFERENCE_PREFERENCE_SUSTAINED_SPEED;
    gpu_delegate = TfLiteGpuDelegateV2Create(&gpu_opts);
    TfLiteInterpreterOptions *options = TfLiteInterpreterOptionsCreate();

//    if (gpu_delegate) {
//        __android_log_print(ANDROID_LOG_INFO, "GPU_CHECK", "✅ GPU delegate created successfully.");
//        TfLiteInterpreterOptionsAddDelegate(options, gpu_delegate);
//    } else {
//        __android_log_print(ANDROID_LOG_ERROR, "GPU_CHECK", "❌ Failed to create GPU delegate.");
//    }

    interpreter = TfLiteInterpreterCreate(model, options);
    TfLiteInterpreterOptionsDelete(options);

    if (!interpreter) {
        return;
    }

    TfLiteStatus allocate_status = TfLiteInterpreterAllocateTensors(interpreter);
    if (allocate_status != kTfLiteOk) {
        return;
    }
    __android_log_print(ANDROID_LOG_INFO, "GPU_CHECK", "Finished");
}

extern "C" JNIEXPORT jobject JNICALL
Java_com_ridwanfatur_runtflite_MainActivity_inferenceYolo11Model(
        JNIEnv *env, jobject thiz,
        jobject bitmap, int size_width, int size_height) {
    auto image = yolo11_to_image_calculator(env, bitmap);
    ImageWithPadding image_with_padding = yolo11_image_to_tensor_calculator(
            *image,
            config.tensor_width,
            config.tensor_height,
            config.tensor_float_min,
            config.tensor_float_max);

    YoloInferenceOutput inference_output = yolo11_inference_calculator(
            image_with_padding.image,
            model,
            interpreter
    );

    std::vector<YoloDetectionResult> detections = yolo11_tensors_to_detections_calculator(
            inference_output,
            config.conf_threshold,
            config.iou_threshold,
            config.num_classes,
            config.image_size);
    std::vector<YoloDetectionResult> final_detections = yolo11_convert_detection_calculator(
            image->width,
            image->height,
            image_with_padding.padding_vertical,
            image_with_padding.padding_horizontal,
            config.tensor_width,
            config.tensor_height,
            detections);
    std::vector<YoloDetectionResult> adjusted_detections = yolo11_adjust_image_calculator(
            size_width,
            size_height,
            image->width,
            image->height,
            final_detections);
    jobject results = yolo11_convert_to_kotlin_class_list(env, adjusted_detections);
    return results;
}