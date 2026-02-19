#include "types.h"
#include <iostream>
#include "tensorflow/lite/c/c_api.h"
#include <cstring>
#include <android/log.h>

YoloInferenceOutput yolo11_inference_calculator(
        const Image &input_image,
        TfLiteModel *model,
        TfLiteInterpreter *interpreter
) {
    YoloInferenceOutput output;
    TfLiteTensor *input_tensor = TfLiteInterpreterGetInputTensor(interpreter, 0);
    TfLiteTensorCopyFromBuffer(input_tensor, input_image.pixels.data(),
                               640 * 640 * 3 * sizeof(float));

    if (TfLiteInterpreterInvoke(interpreter) != kTfLiteOk) {
        TfLiteInterpreterDelete(interpreter);
        TfLiteModelDelete(model);
        return output;
    }

    const TfLiteTensor *identity = TfLiteInterpreterGetOutputTensor(interpreter, 0);
    std::memcpy(output.identity.data(), TfLiteTensorData(identity), 1 * 84 * 8400 * sizeof(float));
    return output;
}