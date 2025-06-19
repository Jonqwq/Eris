package org.eris.modules.value.impl;

import org.eris.modules.value.Value;

public class BoolValue extends Value<Boolean> {
    public BoolValue(String name, Boolean value) {
        super(name, 22.0f);
        this.setValue(value);
    }

    public BoolValue(String name, Boolean value, Dependency dependency) {
        super(name, dependency, 22.0f);
        this.setValue(value);
    }
}
