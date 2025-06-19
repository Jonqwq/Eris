package org.eris.modules.value.impl;

import lombok.Getter;
import lombok.Setter;
import org.eris.modules.value.Value;

@Getter
@Setter
public class ModeValue extends Value<String> {
    private final String[] modes;
    private boolean isUnfold;
    private float yAnimation;

    public ModeValue(String name, String[] modes, String value) {
        super(name, 44.0f);
        this.modes = modes;
        this.setValue(value);
    }

    public ModeValue(String name, String[] modes, String value, Dependency dependency) {
        super(name, dependency, 44.0f);
        this.modes = modes;
        this.setValue(value);
    }

    public boolean is(String mode) {
        return this.getValue().equalsIgnoreCase(mode);
    }

    public void setMode(String mode) {
        for (String modes : this.modes) {
            if (modes != null && modes.equalsIgnoreCase(mode)) {
                this.setValue(modes);
            }
        }
    }
}
