package org.eris.event.impl.events;

import lombok.Getter;
import lombok.Setter;
import org.eris.event.impl.CancellableEvent;

@Getter
@Setter
public class EventMoveInput extends CancellableEvent {
    private float forward, strafe;
    private boolean jump, sneak;
    private double sneakSlowDownMultiplier;

    public EventMoveInput(float forward, float strafe, boolean jump, boolean sneak, double sneakSlowDownMultiplier) {
        this.forward = forward;
        this.strafe = strafe;
        this.jump = jump;
        this.sneak = sneak;
        this.sneakSlowDownMultiplier = sneakSlowDownMultiplier;
    }
}
