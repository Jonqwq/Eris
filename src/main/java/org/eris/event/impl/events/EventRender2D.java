package org.eris.event.impl.events;

import lombok.Getter;
import lombok.Setter;
import org.eris.event.impl.Event;
import net.minecraft.client.gui.ScaledResolution;

@Getter
public class EventRender2D implements Event {
    private final float partialTicks;
    private final ScaledResolution scaledResolution;

    public EventRender2D(float partialTicks, ScaledResolution scaledResolution) {
        this.partialTicks = partialTicks;
        this.scaledResolution = scaledResolution;
    }
}

