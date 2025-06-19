package org.eris.utils.client;

import java.util.concurrent.ThreadLocalRandom;

public class MathUtil {
    public static int getRandom(int min, int max) {
        if (min == max) {
            return min;
        }

        if (min > max) {
            final int temp = min;
            min = max;
            max = temp;
        }

        return ThreadLocalRandom.current().nextInt(min, max);
    }

    public static double getRandom(double min, double max) {
        if (min == max) {
            return min;
        }

        if (min > max) {
            final double temp = min;
            min = max;
            max = temp;
        }

        return ThreadLocalRandom.current().nextDouble(min, max);
    }

    public static double linearInterpolate(double pct, double start, double end) {
        return start + pct * (end - start);
    }

    public static double clamp(double min, double max, double n) {
        return Math.max(min, Math.min(max, n));
    }

    public static double getRandomBetween(double min, double max) {
        if (min == max) {
            return min;
        } else if (min > max) {
            final double d = min;
            min = max;
            max = d;
        }
        return min + (max - min) * Math.random() * Math.random();
    }

    public static float calculateGaussianValue(float x, float sigma) {
        double PI = Math.PI;
        double output = 1.0 / Math.sqrt(2.0 * PI * (sigma * sigma));
        return (float) (output * Math.exp(-(x * x) / (2.0 * (sigma * sigma))));
    }

    public static float lerp(float min, float max, float delta) {
        return min + (max - min) * delta;
    }

    public static double randomizeDouble(double min, double max) {
        return Math.random() * (max - min) + min;
    }

    public static Double interpolate(double oldValue, double newValue, double interpolationValue) {
        return oldValue + (newValue - oldValue) * interpolationValue;
    }

    public static float interpolate(float old, float now, float partialTicks) {
        return old + (now - old) * partialTicks;
    }

    public static int interpolateInt(int oldValue, int newValue, double interpolationValue) {
        return MathUtil.interpolate(oldValue, newValue, interpolationValue).intValue();
    }
}
