#include <jni.h>
#include <vector>
#include "ansi.h"
extern "C" JNIEXPORT jbyteArray JNICALL
Java_dev_dockdroid_Clean_stripAnsi(JNIEnv *env, jobject, jbyteArray data) {
    jsize n = env->GetArrayLength(data);
    std::vector<unsigned char> in(n), out(n);
    env->GetByteArrayRegion(data, 0, n, reinterpret_cast<jbyte *>(in.data()));
    jsize len = static_cast<jsize>(strip_ansi(in.data(), in.size(), out.data()));
    jbyteArray result = env->NewByteArray(len);
    env->SetByteArrayRegion(result, 0, len, reinterpret_cast<const jbyte *>(out.data()));
    return result;
}
