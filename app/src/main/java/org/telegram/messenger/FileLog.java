package org.telegram.messenger;

import android.util.Log;

public final class FileLog {
    private static final String TAG = "TafelCore";

    public static void e(Throwable e) {
        if (e != null) {
            Log.e(TAG, e.getMessage(), e);
        }
    }

    public static void e(String message, Throwable e) {
        Log.e(TAG, message, e);
    }

    public static void e(String message) {
        Log.e(TAG, message);
    }

    public static void d(String message) {
        Log.d(TAG, message);
    }
}
