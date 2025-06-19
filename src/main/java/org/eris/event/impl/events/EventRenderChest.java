package org.eris.event.impl.events;

import lombok.Getter;
import net.minecraft.tileentity.TileEntityChest;
import org.eris.event.impl.CancellableEvent;

public class EventRenderChest extends CancellableEvent {
    @Getter
    private final TileEntityChest entity;
    private final Runnable chestRenderer;
    @Getter
    private final float partialTicks;

    public EventRenderChest(TileEntityChest entity, float partialTicks, Runnable chestRenderer) {
        this.entity = entity;
        this.partialTicks = partialTicks;
        this.chestRenderer = chestRenderer;
    }

    public void drawChest() {
        this.chestRenderer.run();
    }
}
