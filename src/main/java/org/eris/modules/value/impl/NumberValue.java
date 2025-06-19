package org.eris.modules.value.impl;

import lombok.Getter;
import lombok.Setter;
import org.eris.modules.value.Value;

@Getter
@Setter
public class NumberValue extends Value<Double> {
    private float animatedLength;
    private float sliderSize;
    private boolean sliding;
    private double max;
    private double min;
    private double inc;

    public NumberValue(String name, double value, double min, double max, double inc) {
        super(name, 30.0f);
        this.setValue(value);
        this.max = max;
        this.min = min;
        this.inc = inc;
    }

    public NumberValue(String name, double val, double min, double max, double inc, Dependency dependency) {
        super(name, dependency, 30.0f);
        this.setValue(val);
        this.max = max;
        this.min = min;
        this.inc = inc;
    }
}
