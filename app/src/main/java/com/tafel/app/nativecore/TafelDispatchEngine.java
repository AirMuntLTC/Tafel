package com.tafel.app.nativecore;

import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;

public final class TafelDispatchEngine {
    private static boolean nativeLoaded = false;

    static {
        try {
            System.loadLibrary("tafel_native");
            nativeLoaded = true;
        } catch (Throwable t) {
            nativeLoaded = false;
        }
    }

    private static final HandlerThread QUEUE = new HandlerThread("TafelBackgroundQueue");
    private static final Handler WORKER;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    static {
        QUEUE.start();
        WORKER = new Handler(QUEUE.getLooper());
    }

    private static native boolean nativeMatch(String text, String query);

    public static boolean match(String text, String query) {
        if (query == null || query.isEmpty()) return true;
        if (text == null) return false;
        if (nativeLoaded) {
            try {
                return nativeMatch(text, query);
            } catch (Throwable ignored) {}
        }
        return text.toLowerCase().contains(query.toLowerCase());
    }

    public static void postWorker(Runnable task) {
        WORKER.post(task);
    }

    public static void postUI(Runnable task) {
        MAIN.post(task);
    }
}
