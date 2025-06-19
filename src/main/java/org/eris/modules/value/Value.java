package org.eris.modules.value;

import lombok.Getter;
import lombok.Setter;
import org.eris.utils.render.animation.impl.DecelerateAnimation;
import org.eris.utils.render.animation.impl.EaseBackIn;
import org.eris.utils.render.animation.impl.OutputAnimation;

@Getter
@Setter
public abstract class Value<V> {
    public final DecelerateAnimation decelerateAnimation = new DecelerateAnimation(200, 1.0);
    public final EaseBackIn easeBackIn = new EaseBackIn(200, 0.2f, 1.0f);
    public final OutputAnimation numberAnim = new OutputAnimation(0);
    private final Dependency dependency;
    public float animation = 0;
    private float normalHeight;
    private float aimHeight;
    private float height;
    private String name;
    private V value;

    public Value(String name, Dependency dependency, float height) {
        this.name = name;
        this.height = this.aimHeight = this.normalHeight = height;
        this.dependency = dependency;
    }

    public Value(String name, float height) {
        this.name = name;
        this.height = this.aimHeight = this.normalHeight = height;
        this.dependency = () -> true;
    }

    public boolean isHidden() {
        return !this.isAvailable();
    }

    public boolean isAvailable() {
        return this.dependency != null && this.dependency.check();
    }

    @FunctionalInterface
    public interface Dependency {
        boolean check();
    }
}
