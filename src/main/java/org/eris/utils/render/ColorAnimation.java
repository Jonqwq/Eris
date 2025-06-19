package org.eris.utils.render;

import lombok.Getter;
import lombok.Setter;
import org.eris.utils.render.animation.AnimationUtil;

import java.awt.Color;

public class ColorAnimation {
    @Setter
    @Getter
    private Color color;
    private float r;
    private float g;
    private float b;
    private float a;

    public ColorAnimation(Color color) {
        this.color = color;
    }

    public void animateTo(Color color, float speed) {
        this.r = AnimationUtil.animate(this.r, color.getRed(), speed);
        this.g = AnimationUtil.animate(this.g, color.getGreen(), speed);
        this.b = AnimationUtil.animate(this.b, color.getBlue(), speed);
        this.a = AnimationUtil.animate(this.a, color.getAlpha(), speed);
        this.color = new Color((int)this.r, (int)this.g, (int)this.b, (int)this.a);
    }
}
