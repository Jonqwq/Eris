package org.eris.modules.impl.render;

import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import org.eris.event.annotations.EventTarget;
import org.eris.event.impl.events.EventUpdate;
import org.eris.modules.Category;
import org.eris.modules.Module;

public class FullBright extends Module {
    public FullBright() {
        super("FullBright", Category.Render);
    }

    @EventTarget
    public void onUpdate(EventUpdate event){
        mc.thePlayer.addPotionEffect(new PotionEffect(Potion.nightVision.id, 5200, 1));
    }

    @Override
    public void onDisable() {
        if (mc.thePlayer.isPotionActive(Potion.nightVision)) {
            mc.thePlayer.removePotionEffect(Potion.nightVision.id);
        }
    }
}
