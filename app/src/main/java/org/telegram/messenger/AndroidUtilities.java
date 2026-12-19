package org.telegram.messenger;

public final class AndroidUtilities {
    public static float lerp(float a, float b, float f) {
        return a + f * (b - a);
    }

    public static int lerp(int a, int b, float f) {
        return (int) (a + f * (b - a));
    }

    public static double lerp(double a, double b, double f) {
        return a + f * (b - a);
    }
}
