package org.eris.event.impl.events;

import lombok.Getter;
import org.eris.event.impl.Event;
import net.minecraft.client.multiplayer.WorldClient;

@Getter
public class EventWorldLoad implements Event {
    private final WorldClient world;

    public EventWorldLoad(WorldClient world) {
        this.world = world;
    }
}
