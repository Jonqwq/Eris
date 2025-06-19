package org.eris.event.impl.events;

import org.eris.event.impl.CancellableEvent;
import org.eris.utils.msic.MinecraftInstance;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EventStrafe extends CancellableEvent implements MinecraftInstance {
    public float strafe;
    public float forward;
    public float friction;
    public float yaw;

    public EventStrafe(float Strafe, float Forward, float Friction, float Yaw) {
        this.strafe = Strafe;
        this.forward = Forward;
        this.friction = Friction;
        this.yaw = Yaw;
    }

    public void setSpeed(final double speed) {
        setFriction((float) (getForward() != 0 && getStrafe() != 0 ? speed * 0.98F : speed));
        mc.thePlayer.motionX = 0.0;
        mc.thePlayer.motionZ = 0.0;
    }
}
