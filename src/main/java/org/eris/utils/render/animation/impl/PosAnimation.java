package org.eris.utils.render.animation.impl;

import org.eris.utils.render.animation.AnimationUtil;

public class PosAnimation {
    private final SimpleAnimation x;
    private final SimpleAnimation y;
    private final SimpleAnimation z;

    public PosAnimation(float speed) {
        this.x = new SimpleAnimation(speed);
        this.y = new SimpleAnimation(speed);
        this.z = new SimpleAnimation(speed);
    }

    public void setTarget(double x, double y, double z) {
        this.x.target = x;
        this.y.target = y;
        this.z.target = z;
    }

    public double[] animate() {
        return new double[]{this.x.animate(), this.y.animate(), this.z.animate()};
    }

    private static class SimpleAnimation {
        private double current = 0.0f;
        private double target = 0.0f;
        private final double speed;

        private SimpleAnimation(double speed) {
            this.speed = speed;
        }

        private double animate() {
            this.current = AnimationUtil.smooth(this.current, this.target, this.speed);

            if (this.isFinished()) {
                this.current = this.target;
            }

            return this.current;
        }

        private boolean isFinished() {
            return Math.abs(this.current - this.target) < 0.01f;
        }
    }
}
