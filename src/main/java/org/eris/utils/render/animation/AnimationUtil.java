package org.eris.utils.render.animation;

import lombok.Setter;

public class AnimationUtil {
    @Setter
    private static long delta;

    /**
     * @param target The target number
     * @param current The raw number
     * @param speed The animation speed (The speed increases as this value increases)
     * @return The animated number
     */
    public static double animate(double target, double current, double speed) {
        if (current == target) return current;

        boolean larger = target > current;
        if (speed < 0) {
            speed = 0;
        } else if (speed > 1) {
            speed = 1;
        }

        double dif = Math.max(target, current) - Math.min(target, current);
        double factor = dif * speed;
        if (factor < 0.01) {
            factor = 0.01;
        }

        if (larger) {
            current += factor;
            if (current >= target) current = target;
        } else {
            current -= factor;
            if (current <= target) current = target;
        }

        return current;
    }

    public static float animate(float target, float current, float speed) {
        return (float) animate((double) target, current, speed);
    }

    /**
     * @param current The raw number
     * @param target The target number
     * @param speed The animation speed (The speed increases as this value increases)
     * @return The animated number
     */
    public static float smooth(float current, float target, float speed) {
        long deltaTime = delta;

        speed = Math.abs(target - current) * speed;

        if (deltaTime < 1L) {
            deltaTime = 1L;
        }

        final float difference = current - target;
        final float smoothing = Math.max(speed * (deltaTime / 16F), .15F);

        if (difference > speed) {
            current = Math.max(current - smoothing, target);
        } else if (difference < -speed) {
            current = Math.min(current + smoothing, target);
        } else {
            current = target;
        }

        return current;
    }

    public static double smooth(double current, double target, double speed) {
        long deltaTime = delta;

        speed = Math.abs(target - current) * speed;

        if (deltaTime < 1L) {
            deltaTime = 1L;
        }

        final double difference = current - target;
        final double smoothing = Math.max(speed * (deltaTime / 16F), .15F);

        if (difference > speed) {
            current = Math.max(current - smoothing, target);
        } else if (difference < -speed) {
            current = Math.min(current + smoothing, target);
        } else {
            current = target;
        }

        return current;
    }
//
//    public static double purse(double target, double current, long delta, double speed) {
//        if (delta < 1L) {
//            delta = 1L;
//        }
//
//        final double difference = current - target;
//        final double smoothing = Math.max(speed * (delta / 16F), .15F);
//
//        if (difference > speed) {
//            current = Math.max(current - smoothing, target);
//        } else if (difference < -speed) {
//            current = Math.min(current + smoothing, target);
//        } else {
//            current = target;
//        }
//
//        return current;
//    }
}
