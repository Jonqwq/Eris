package org.eris.modules.impl.player;

import org.eris.event.annotations.EventTarget;
import org.eris.event.impl.events.EventTick;
import org.eris.modules.Category;
import org.eris.modules.Module;
import org.eris.modules.value.impl.NumberValue;
import net.minecraft.item.ItemBlock;

public class FastPlace extends Module {
    private final NumberValue ticks = new NumberValue("Ticks", 0, 0, 4, 1);

    public FastPlace() {
        super("FastPlace", Category.Player);
    }

    @EventTarget
    public void onTick(EventTick event) {
        if (mc.thePlayer.getHeldItem() != null && mc.thePlayer.getHeldItem().getItem() instanceof ItemBlock) {
            mc.rightClickDelayTimer = Math.min(0, ticks.getValue().intValue());
        }
    }
}
