#include <string>
#include <jni.h>
#include "types.h"
#include <android/bitmap.h>
#include <memory>

std::unique_ptr<Image> yolo11_to_image_calculator(JNIEnv *env, jobject bitmap)
{
	AndroidBitmapInfo info;
	void *pixels;
	if (AndroidBitmap_getInfo(env, bitmap, &info) < 0)
	{
		return std::make_unique<Image>(0, 0);
	}

	if (AndroidBitmap_lockPixels(env, bitmap, &pixels) < 0)
	{
		return std::make_unique<Image>(0, 0);
	}

	auto result = std::make_unique<Image>(info.width, info.height);
	uint32_t *srcPixels = (uint32_t *)pixels;
	float *destPixels = result->pixels.data();

	for (int y = 0; y < info.height; y++)
	{
		for (int x = 0; x < info.width; x++)
		{
			uint32_t pixel = srcPixels[y * info.width + x];

			uint8_t b = (pixel >> 16) & 0xFF;
			uint8_t g = (pixel >> 8) & 0xFF;
			uint8_t r = pixel & 0xFF;

			int idx = (y * info.width + x) * 3;
			destPixels[idx + 0] = static_cast<float>(r);
			destPixels[idx + 1] = static_cast<float>(g);
			destPixels[idx + 2] = static_cast<float>(b);
		}
	}

	AndroidBitmap_unlockPixels(env, bitmap);
	return result;
}