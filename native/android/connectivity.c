// Connectivity on Android: the externs of src/services/connectivity.esk, calling
// Connectivity.java through JNI, which watches ConnectivityManager.
#include <jni.h>
#include "ui_native.h"

static void call(const char *method) {
    JNIEnv *env = ui_jni_env();
    jclass type = ui_find_class("org.example.starter.Connectivity");
    if (!type) return;
    jmethodID id = (*env)->GetStaticMethodID(env, type, method, "()V");
    if (id) (*env)->CallStaticVoidMethod(env, type, id);
    (*env)->DeleteLocalRef(env, type);
}

void connectivity_start(void) { call("start"); }

void connectivity_stop(void) { call("stop"); }
