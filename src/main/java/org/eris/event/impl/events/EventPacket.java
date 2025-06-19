package org.eris.event.impl.events;

import org.eris.event.impl.CancellableEvent;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.network.Packet;

@Getter
@Setter
public class EventPacket extends CancellableEvent {
    private final EventState eventType;
    public Packet<?> packet;

    public EventPacket(EventState eventType, Packet<?> packet) {
        this.eventType = eventType;
        this.packet = packet;
    }

    public enum EventState {
        SEND,
        RECEIVE
    }
}
