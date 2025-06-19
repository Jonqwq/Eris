package org.eris.modules.value.impl;

import lombok.Getter;
import lombok.Setter;
import org.eris.modules.value.Value;

import java.awt.*;

@Getter
@Setter
public class ColorValue extends Value<Integer> {
    private float sliderSize;
    private float colorBarY;
    private boolean sliding;
    private boolean alphaChangeable = false;
    private float[] posAnimation = new float[]{0, 0};

    public ColorValue(String name, int color, Dependency dependency) {
        super(name, dependency, 95.0f);
        this.setValue(color);
    }

    public ColorValue(String name, int color) {
        super(name, 95.0f);
        this.setValue(color);
    }

    public Color getColor() {
        return new Color(this.getValue());
    }

    public int getColorAsInt() {
        return this.getValue();
    }
}
