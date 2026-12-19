#include <jni.h>
#include <string>
#include <algorithm>
#include <cctype>

extern "C" JNIEXPORT jboolean JNICALL
Java_com_tafel_app_nativecore_TafelDispatchEngine_nativeTextMatch(
        JNIEnv* env,
        jobject /* this */,
        jstring source_,
        jstring query_) {
    const char* src = env->GetStringUTFChars(source_, nullptr);
    const char* qry = env->GetStringUTFChars(query_, nullptr);
    std::string s(src);
    std::string q(qry);
    env->ReleaseStringUTFChars(source_, src);
    env->ReleaseStringUTFChars(query_, qry);

    if (q.empty()) return JNI_TRUE;
    auto it = std::search(
        s.begin(), s.end(),
        q.begin(), q.end(),
        [](unsigned char a, unsigned char b) { return std::tolower(a) == std::tolower(b); }
    );
    return (it != s.end()) ? JNI_TRUE : JNI_FALSE;
}
