package org.eris.modules.value.impl;

import lombok.Getter;
import lombok.Setter;
import org.eris.modules.value.Value;

@Setter
@Getter
public class TextValue extends Value<String> {
    public String text = "";
    private int count;

    public TextValue(String name, String value) {
        super(name, 44.0f);
        this.setValue(value);
    }

    public TextValue(String name, String value, Dependency dependency) {
        super(name, dependency, 44.0f);
        this.setValue(value);
    }
}
