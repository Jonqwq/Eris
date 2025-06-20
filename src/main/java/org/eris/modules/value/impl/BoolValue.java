package org.eris.modules.value.impl;

import lombok.Getter;
import lombok.Setter;
import org.eris.modules.value.Value;
import org.eris.utils.render.animation.Animation;
import org.eris.utils.render.animation.impl.DecelerateAnimation;

@Getter
@Setter
public class BoolValue extends Value<Boolean> {
    private final Animation menuButtonSize = new DecelerateAnimation(200, 1);
    private boolean canChangValue;

    public BoolValue(String name, Boolean value) {
        super(name, 22.0f);
        this.setValue(value);
    }

    public BoolValue(String name, Boolean value, Dependency dependency) {
        super(name, dependency, 22.0f);
        this.setValue(value);
    }
}
