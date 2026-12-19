package com.tafel.app.nativecore;

import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;

public final class TafelDispatchEngine {
    static {
        System.loadLibrary("tafel_native");
    }

    private static final HandlerThread QUEUE = new HandlerThread("TafelBackgroundQueue");
    private static final Handler WORKER;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    static {
        QUEUE.start();
        WORKER = new Handler(QUEUE.getLooper());
    }

    public static native boolean nativeMatch(String text, String query);

    public static void postWorker(Runnable task) {
        WORKER.post(task);
    }

    public static void postUI(Runnable task) {
        MAIN.post(task);
    }
}
