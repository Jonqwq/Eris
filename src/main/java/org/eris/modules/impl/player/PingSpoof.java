package org.eris.modules.impl.player;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import org.eris.event.annotations.EventTarget;
import org.eris.event.impl.events.EventUpdate;
import org.eris.managers.impl.PingSpoofManager;
import org.eris.modules.Category;
import org.eris.modules.Module;
import org.eris.modules.value.impl.BoolValue;
import org.eris.modules.value.impl.NumberValue;
import org.eris.utils.client.MathUtil;
import org.eris.utils.rotation.RotationUtil;

import java.util.ArrayList;
import java.util.List;

public class PingSpoof extends Module {
    private final NumberValue minDelay = new NumberValue("Min Delay", 50, 50, 1000, 1);
    private final NumberValue maxDelay = new NumberValue("Max Delay", 100, 50, 100, 1);
    private final BoolValue nearPlayer = new BoolValue("Only Near Players", false);
    private final BoolValue teleports = new BoolValue("Delay Teleports", false);
    private final BoolValue velocity = new BoolValue("Delay Velocity", false);
    private final BoolValue entities = new BoolValue("Delay Entity Movements", false);
    private final List<EntityLivingBase> targets = new ArrayList<>();

    public PingSpoof() {
        super("PingSpoof", Category.Player);
    }

    @EventTarget
    public void onUpdate(EventUpdate event) {
        if (maxDelay.getValue() < minDelay.getValue()) {
            maxDelay.setValue(minDelay.getValue());
        }
        for (Entity entity : mc.theWorld.loadedEntityList) {
            if (entity instanceof EntityPlayer && mc.thePlayer != entity) {
                if (RotationUtil.getDistanceToEntity(entity, mc.thePlayer) <= 5.0f) {
                    targets.add((EntityLivingBase) entity);
                }
            }
        }
        targets.removeIf((targetPlayer -> RotationUtil.getDistanceToEntity(targetPlayer, mc.thePlayer) > 9.0f || targetPlayer.getHealth() <= 0 || targetPlayer.isDead));
        if ((!targets.isEmpty() || !nearPlayer.getValue()) && mc.thePlayer.getHealth() > 0) {
            PingSpoofManager.spoof(MathUtil.getRandom(minDelay.getValue().intValue(), maxDelay.getValue().intValue()), true, velocity.getValue(), teleports.getValue(), entities.getValue());
        }
    }
}
