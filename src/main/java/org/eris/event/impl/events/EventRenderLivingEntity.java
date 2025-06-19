package org.eris.event.impl.events;

import net.minecraft.entity.EntityLivingBase;
import org.eris.event.impl.Event;

public record EventRenderLivingEntity(EntityLivingBase entity, Runnable modelRenderer, EventState state) implements Event {

    public void drawModel() {
        this.modelRenderer.run();
    }

    public enum EventState {
        PRE,
        POST
    }
}
