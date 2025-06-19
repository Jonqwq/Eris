package org.eris.modules.impl.combat;

import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S14PacketEntity;
import net.minecraft.network.play.server.S18PacketEntityTeleport;
import net.minecraft.util.Vec3;
import org.eris.event.annotations.EventTarget;
import org.eris.event.impl.events.EventMotion;
import org.eris.event.impl.events.EventPacket;
import org.eris.event.impl.events.EventRender3D;
import org.eris.event.impl.events.EventWorldChange;
import org.eris.managers.impl.PingSpoofManager;
import org.eris.modules.Category;
import org.eris.modules.Module;
import org.eris.modules.impl.render.HUD;
import org.eris.modules.value.impl.NumberValue;
import org.eris.utils.render.ColorUtil;
import org.eris.utils.render.RenderUtil;
import org.eris.utils.rotation.RotationUtil;
import org.eris.utils.target.TargetUtils;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class BackTrack extends Module {
    private final NumberValue maxRange = new NumberValue("MaxRange", 4, 2, 8, 0.5);
    private final NumberValue minRange = new NumberValue("MinRange", 2, 1, 8, 0.5);
    public NumberValue maxPingSpoof = new NumberValue("Max Delay", 1000, 50, 10000, 1);
    private Vec3 realPosition = new Vec3(0, 0, 0);
    private final List<EntityLivingBase> targets = new ArrayList<>();
    private boolean draw;
    private Entity targetPlayer;

    public BackTrack() {
        super("BackTrack", Category.Combat);
    }

    @EventTarget
    public void onMotion(EventMotion event) {
        if (event.isPost()) {
            for (Entity entity : mc.theWorld.loadedEntityList) {
                if (TargetUtils.selectedTarget(entity, true)) {
                    if (RotationUtil.getDistanceToEntity(entity, mc.thePlayer) <= 9.0f) {
                        targets.add((EntityLivingBase) entity);
                    }
                }
            }

            targets.removeIf((targetPlayer -> RotationUtil.getDistanceToEntity(targetPlayer, mc.thePlayer) > 9.0f || targetPlayer.getHealth() <= 0 || targetPlayer.isDead));

            if (targets.isEmpty()) {
                targetPlayer = null;
                return;
            }

            targets.sort(Comparator.comparingDouble(entity -> entity.hurtTime));
            final Entity entity = targets.get(0);

            if (entity != targetPlayer) {
                targetPlayer = entity;
                realPosition.xCoord = entity.posX;
                realPosition.yCoord = entity.posY;
                realPosition.zCoord = entity.posZ;
            }

            if (targetPlayer == null || !mc.thePlayer.isSwingInProgress) {
                return;
            }

            double realDistance = realPosition.distanceTo(mc.thePlayer);
            double clientDistance = targetPlayer.getDistanceToEntity(mc.thePlayer);
            boolean canSpoof = realDistance > clientDistance && realDistance < maxRange.getValue() && realDistance > minRange.getValue();

            if (canSpoof) {
                PingSpoofManager.spoof(maxPingSpoof.getValue().intValue(), true, true, true, true);
                draw = true;
            }

            if (realDistance > clientDistance || realDistance < maxRange.getValue() || realDistance > minRange.getValue()) {
                PingSpoofManager.disable();
                PingSpoofManager.dispatch();
            }
        }
    }

    @EventTarget
    public void onPacket(EventPacket event) {
        final Packet<?> packet = event.getPacket();

        if (targetPlayer == null) {
            return;
        }

        if (packet instanceof S14PacketEntity s14PacketEntity) {
            if (s14PacketEntity.entityId == targetPlayer.getEntityId()) {
                realPosition.xCoord += s14PacketEntity.getPosX() / 32D;
                realPosition.yCoord += s14PacketEntity.getPosY() / 32D;
                realPosition.zCoord += s14PacketEntity.getPosZ() / 32D;
            }
        } else if (packet instanceof S18PacketEntityTeleport s18PacketEntityTeleport) {
            if (s18PacketEntityTeleport.getEntityId() == targetPlayer.getEntityId()) {
                realPosition = new Vec3(s18PacketEntityTeleport.getX() / 32D, s18PacketEntityTeleport.getY() / 32D, s18PacketEntityTeleport.getZ() / 32D);
            }
        }
    }

    @EventTarget
    public void onRender3D(EventRender3D event) {
        if (targetPlayer == null) {
            return;
        }

        if (draw) {
            GlStateManager.pushMatrix();
            GlStateManager.pushAttrib();
            GlStateManager.enableBlend();
            GlStateManager.disableTexture2D();
            GlStateManager.disableLighting();
            GL11.glDepthMask(false);

            double expand = 0.14;
            RenderUtil.color(ColorUtil.withAlpha(HUD.color(1), 150));
            RenderUtil.drawBoundingBox(mc.thePlayer.getEntityBoundingBox().offset(-mc.thePlayer.posX, -mc.thePlayer.posY, -mc.thePlayer.posZ).offset(realPosition.xCoord, realPosition.yCoord, realPosition.zCoord).expand(expand, expand, expand));

            GlStateManager.enableTexture2D();
            GlStateManager.enableLighting();
            GlStateManager.disableBlend();
            GL11.glDepthMask(true);
            GlStateManager.popAttrib();
            GlStateManager.popMatrix();
            GlStateManager.resetColor();
        }
    }

    @EventTarget
    public void onWorld(EventWorldChange event) {
        targets.clear();
        draw = false;
        if (targetPlayer != null) {
            PingSpoofManager.disable();
            PingSpoofManager.dispatch();
            targetPlayer = null;
        }
    }

    @Override
    public void onDisable() {
        targets.clear();
        draw = false;
        if (targetPlayer != null) {
            PingSpoofManager.disable();
            PingSpoofManager.dispatch();
        }
    }
}
