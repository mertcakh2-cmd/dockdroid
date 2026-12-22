#include <jni.h>
#include <vector>
#include "demux.h"
extern "C" JNIEXPORT jbyteArray JNICALL
Java_dev_dockdroid_Logs_demux(JNIEnv *env, jobject, jbyteArray data) {
    jsize n = env->GetArrayLength(data);
    std::vector<unsigned char> in(n), out(n);
    env->GetByteArrayRegion(data, 0, n, reinterpret_cast<jbyte *>(in.data()));
    jsize len = static_cast<jsize>(demux(in.data(), in.size(), out.data()));
    jbyteArray result = env->NewByteArray(len);
    env->SetByteArrayRegion(result, 0, len, reinterpret_cast<const jbyte *>(out.data()));
    return result;
}
