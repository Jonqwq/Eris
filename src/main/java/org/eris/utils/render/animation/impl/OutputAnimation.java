package org.eris.utils.render.animation.impl;

import org.eris.utils.render.animation.AnimationUtil;

public class OutputAnimation {
    private double now;

    public OutputAnimation(int now) {
        this.now = now;
    }

    public void animate(double target, float speed) {
        this.now = AnimationUtil.animate(target, this.now, speed);
    }

    public double getOutput() {
        return this.now;
    }

    public void setNow(int now) {
        this.now = now;
    }
}

