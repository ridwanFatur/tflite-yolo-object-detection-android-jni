#include "types.h"
#include <jni.h>
#include <vector>
jobject yolo11_convert_to_kotlin_class_list(JNIEnv *env, const std::vector<YoloDetectionResult> &results)
{
	jclass detectionResultClass = env->FindClass(
            "com/ridwanfatur/runtflite/Yolo11Result");
	if (detectionResultClass == nullptr)
	{
		return nullptr;
	}
	jmethodID constructor = env->GetMethodID(detectionResultClass, "<init>", "(DDDDLjava/lang/String;D)V");
	if (constructor == nullptr)
	{
		return nullptr;
	}
	jclass arrayListClass = env->FindClass("java/util/ArrayList");
	if (arrayListClass == nullptr)
	{
		return nullptr;
	}
	jmethodID arrayListConstructor = env->GetMethodID(arrayListClass, "<init>", "()V");
	if (arrayListConstructor == nullptr)
	{
		return nullptr;
	}
	jmethodID addMethod = env->GetMethodID(arrayListClass, "add", "(Ljava/lang/Object;)Z");
	if (addMethod == nullptr)
	{
		return nullptr;
	}
	jobject arrayList = env->NewObject(arrayListClass, arrayListConstructor);
	if (arrayList == nullptr)
	{
		return nullptr;
	}
	for (const YoloDetectionResult &result : results)
	{
		jstring labelString = env->NewStringUTF(std::to_string(result.label_class).c_str());

		jobject detectionResultObj = env->NewObject(
				detectionResultClass,
				constructor,
				(jdouble)result.x,
				(jdouble)result.y,
				(jdouble)result.width,
				(jdouble)result.height,
				labelString,
				(jdouble)result.confidence);
		env->CallBooleanMethod(arrayList, addMethod, detectionResultObj);
		env->DeleteLocalRef(labelString);
		env->DeleteLocalRef(detectionResultObj);
	}

	env->DeleteLocalRef(detectionResultClass);
	env->DeleteLocalRef(arrayListClass);
	return arrayList;
}


jobject yolo11_create_dummy_kotlin_class_list(JNIEnv *env)
{
	jclass detectionResultClass = env->FindClass(
			"com/ridwanfatur/runtflite/Yolo11Result");
	if (detectionResultClass == nullptr)
	{
		return nullptr;
	}
	jmethodID constructor = env->GetMethodID(detectionResultClass, "<init>", "(DDDDLjava/lang/String;D)V");
	if (constructor == nullptr)
	{
		return nullptr;
	}
	jclass arrayListClass = env->FindClass("java/util/ArrayList");
	if (arrayListClass == nullptr)
	{
		return nullptr;
	}
	jmethodID arrayListConstructor = env->GetMethodID(arrayListClass, "<init>", "()V");
	if (arrayListConstructor == nullptr)
	{
		return nullptr;
	}
	jmethodID addMethod = env->GetMethodID(arrayListClass, "add", "(Ljava/lang/Object;)Z");
	if (addMethod == nullptr)
	{
		return nullptr;
	}
	jobject arrayList = env->NewObject(arrayListClass, arrayListConstructor);
	if (arrayList == nullptr)
	{
		return nullptr;
	}

	jstring labelString = env->NewStringUTF("person");
	jobject detectionResultObj = env->NewObject(
			detectionResultClass,
			constructor,
			(jdouble)100.0,
			(jdouble)150.0,
			(jdouble)200.0,
			(jdouble)300.0,
			labelString,
			(jdouble)0.85);
	env->CallBooleanMethod(arrayList, addMethod, detectionResultObj);
	env->DeleteLocalRef(labelString);
	env->DeleteLocalRef(detectionResultObj);

	env->DeleteLocalRef(detectionResultClass);
	env->DeleteLocalRef(arrayListClass);
	return arrayList;
}