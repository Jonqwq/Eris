package org.eris.modules.value.impl;

import lombok.Getter;
import lombok.Setter;
import org.eris.modules.value.Value;
import org.eris.utils.MSTimer;

@Setter
@Getter
public class TextValue extends Value<String> {
    private MSTimer timer;

    public TextValue(String name, String value) {
        super(name, 44.0f);
        this.timer = new MSTimer();
        this.setValue(value);
    }

    public TextValue(String name, String value, Dependency dependency) {
        super(name, dependency, 44.0f);
        this.timer = new MSTimer();
        this.setValue(value);
    }
}
