package org.eris.utils.target;

import org.eris.Client;
import org.eris.modules.impl.msic.Teams;
import org.eris.utils.msic.MinecraftInstance;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;

public class TargetUtils implements MinecraftInstance {
    public static boolean selectedTarget(Entity entity, boolean canAttackCheck) {
        if (entity instanceof EntityLivingBase && entity.isEntityAlive() && entity != mc.thePlayer) {
            if (!entity.isInvisible()) {
                if (entity instanceof EntityPlayer) {
                    if (canAttackCheck) {
//                        if (isBot(entity))
//                            return false;
                        if (((EntityPlayer) entity).isSpectator()) return false;
                        return !Client.instance.getModuleManager().getModule(Teams.class).isState() || !Teams.isSameTeam(entity);
                    }
                    return true;
                }
            }
        }
        return false;
    }
}
