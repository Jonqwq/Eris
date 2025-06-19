package org.eris.utils.render.animation.impl;

import org.eris.utils.client.MathUtil;

public class LerpAnimation {
    private long mc;
    public float anim;
    public float to;
    private final float speed;

    public LerpAnimation(float anim, float to, float speed) {
        this.anim = anim;
        this.to = to;
        this.speed = speed;
        this.mc = System.currentTimeMillis();
    }

    public float getAnim() {
        int count = (int) ((System.currentTimeMillis() - this.mc) / 5L);
        if (count > 0) {
            this.mc = System.currentTimeMillis();
        }
        for (int i = 0; i < count; ++i) {
            this.anim = MathUtil.lerp(this.anim, this.to, this.speed);
        }
        return this.anim;
    }

    public void setAnim(float anim) {
        this.anim = anim;
        this.mc = System.currentTimeMillis();
    }
}
