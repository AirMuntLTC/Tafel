#include <jni.h>
#include <string>
#include <algorithm>
#include <cctype>

extern "C" JNIEXPORT jboolean JNICALL
Java_com_tafel_app_nativecore_TafelDispatchEngine_nativeMatch(
        JNIEnv* env,
        jobject /* this */,
        jstring text_,
        jstring query_) {
    const char* txt = env->GetStringUTFChars(text_, nullptr);
    const char* qry = env->GetStringUTFChars(query_, nullptr);
    std::string t(txt);
    std::string q(qry);
    env->ReleaseStringUTFChars(text_, txt);
    env->ReleaseStringUTFChars(query_, qry);

    if (q.empty()) return JNI_TRUE;
    auto it = std::search(
        t.begin(), t.end(),
        q.begin(), q.end(),
        [](unsigned char a, unsigned char b) { return std::tolower(a) == std::tolower(b); }
    );
    return (it != t.end()) ? JNI_TRUE : JNI_FALSE;
}
