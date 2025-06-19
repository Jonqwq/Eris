package org.eris.modules.impl.combat;

import org.eris.event.annotations.EventTarget;
import org.eris.event.impl.events.EventUpdate;
import org.eris.modules.Category;
import org.eris.modules.Module;
import org.eris.utils.MSTimer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.EntityFireball;
import net.minecraft.network.play.client.C02PacketUseEntity;

public class AntiFireBall extends Module {
    public static final MSTimer timer = new MSTimer();

    public AntiFireBall() {
        super("AntiFireBall", Category.Combat);
    }

    @EventTarget
    public void onUpdate(EventUpdate event) {
        for (Entity entity : AntiFireBall.mc.theWorld.loadedEntityList) {
            if (!(entity instanceof EntityFireball) || !((double)AntiFireBall.mc.thePlayer.getDistanceToEntity(entity) < 6.0) || !timer.hasTimePassed(0L)) continue;
            mc.getNetHandler().getNetworkManager().sendPacket(new C02PacketUseEntity(entity, C02PacketUseEntity.Action.ATTACK));
            AntiFireBall.mc.thePlayer.swingItem();
        }
    }
}

