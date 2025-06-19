package org.eris.modules.value.impl;

import lombok.Getter;
import lombok.Setter;
import net.minecraft.client.Minecraft;
import org.eris.modules.value.Value;
import org.eris.utils.client.MathUtil;

@Getter
@Setter
public class MultiNumberValue extends Value<double[]> {
    private float animatedL;
    private float animatedR;
    private float LSliderSize;
    private float RSliderSize;
    private boolean isSlidingL;
    private boolean isSlidingR;
    private double max;
    private double min;
    private double inc;

    public MultiNumberValue(String name, double[] value, double min, double max, double inc) {
        super(name, 30.0f);
        this.min = min;
        this.max = max;
        this.inc = inc;
        this.setValue(value);
    }

    public MultiNumberValue(String name, double[] value, double min, double max, double inc, Dependency dependency) {
        super(name, dependency, 30.0f);
        this.min = min;
        this.max = max;
        this.inc = inc;
        this.setValue(value);
    }

    public Double getRadomValue() {
        return MathUtil.getRandom(this.getValue()[0], this.getValue()[0]);
    }

    @Override
    public void setValue(double[] value) {
        if (value.length == 2) {
            if (value[0] > value[1]) {
                value[0] = value[1];
            }

            if (value[1] < value[0]) {
                value[1] = value[0];
            }

            super.setValue(value);
        } else {
            Minecraft.getMinecraft().shutdown();
        }
    }
}
