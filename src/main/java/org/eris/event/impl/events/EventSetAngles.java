package org.eris.event.impl.events;

import lombok.Getter;
import lombok.Setter;
import org.eris.event.impl.CancellableEvent;

@Setter
@Getter
public class EventSetAngles extends CancellableEvent {
    private float yaw;
    private float pitch;
    private float partialTicks;
    private int invert;

    public EventSetAngles(float yaw, float pitch, float partialTicks, int invert) {
        this.yaw = yaw;
        this.pitch = pitch;
        this.partialTicks = partialTicks;
        this.invert = invert;
    }
}
