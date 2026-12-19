package com.tafel.app.nativecore;

import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;

public final class TafelDispatchEngine {
    static {
        System.loadLibrary("tafel_engine");
    }

    private static final HandlerThread WORKER_THREAD = new HandlerThread("TafelDispatchQueue");
    private static final Handler WORKER_HANDLER;
    private static final Handler UI_HANDLER = new Handler(Looper.getMainLooper());

    static {
        WORKER_THREAD.start();
        WORKER_HANDLER = new Handler(WORKER_THREAD.getLooper());
    }

    public static native boolean nativeTextMatch(String source, String query);

    public static void postWorker(Runnable r) {
        WORKER_HANDLER.post(r);
    }

    public static void postUI(Runnable r) {
        UI_HANDLER.post(r);
    }
}
