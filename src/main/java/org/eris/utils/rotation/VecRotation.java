package org.eris.utils.rotation;

import lombok.Getter;
import net.minecraft.util.Vec3;

public class VecRotation {
    Vec3 vec3;
    @Getter
    Rotation rotation;

    public VecRotation(Vec3 vec3, Rotation rotation) {
        this.vec3 = vec3;
        this.rotation = rotation;
    }
}
