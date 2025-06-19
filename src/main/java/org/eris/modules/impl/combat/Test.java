package org.eris.modules.impl.combat;

import net.minecraft.client.audio.GuardianSound;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.DataWatcher;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityGuardian;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.*;
import net.minecraft.network.play.server.*;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Vec3;
import net.minecraft.world.Explosion;
import org.eris.event.annotations.EventTarget;
import org.eris.event.impl.events.EventPacket;
import org.eris.event.impl.events.EventRender3D;
import org.eris.event.impl.events.EventWorldChange;
import org.eris.modules.Category;
import org.eris.modules.Module;
import org.eris.modules.impl.render.HUD;
import org.eris.modules.value.impl.BoolValue;
import org.eris.modules.value.impl.ModeValue;
import org.eris.modules.value.impl.NumberValue;
import org.eris.utils.MSTimer;
import org.eris.utils.client.ClientUtil;
import org.eris.utils.client.PacketUtil;
import org.eris.utils.render.ColorUtil;
import org.eris.utils.render.RenderUtil;
import org.eris.utils.rotation.RotationUtil;
import org.eris.utils.target.TargetUtils;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Test extends Module {
    private final NumberValue maxRange = new NumberValue("MaxRange", 4.85, 2, 6, 0.01);
    private final NumberValue minRange = new NumberValue("MinRange", 2.22, 1, 6, 0.01);
    private final BoolValue onlyAttacking = new BoolValue("OnlyAttacking", true);
    private final BoolValue activity = new BoolValue("Activity", true);
    private final BoolValue rangeFix = new BoolValue("RangeFix", true);
    private final BoolValue attackTimeFix = new BoolValue("AttackTimeFix", true);
    private final ModeValue updateMode = new ModeValue("UpdateMode", new String[]{"Dynamic", "OnAttacking", "PacketLength", "Normal"}, "PacketLength");
    private final NumberValue processPacketLength = new NumberValue("ProcessPacketLength", 20, 1, 20, 1, () -> updateMode.is("OnAttacking") || updateMode.is("Dynamic"));
    private final NumberValue packetUpdateLength = new NumberValue("MaxPacketLength", 40, 1, 100, 1, () -> updateMode.is("PacketLength"));
    private final NumberValue backTrackDelay = new NumberValue("BackTrackDelay", 1400, 1, 10000, 100, () -> updateMode.is("Normal"));
    private final ModeValue processS12Mode = new ModeValue("ProcessS12Mode", new String[]{"Cancel", "InPut"}, "InPut");
    private final ModeValue processS27Mode = new ModeValue("ProcessS27Mode", new String[]{"Cancel", "InPut"}, "InPut");
    private final ModeValue processS18Mode = new ModeValue("ProcessS18Mode", new String[]{"Cancel", "InPut"}, "InPut");
    private final ModeValue processS08Mode = new ModeValue("ProcessS08Mode", new String[]{"Silent", "InPut"}, "Silent");
    private final BoolValue debugger = new BoolValue("Debugger", true);
    private final ModeValue pingMode = new ModeValue("PingDisplayMode", new String[]{"New", "Old"}, "Old");
    private final BoolValue lagServerPackets = new BoolValue("LagServerPackets", true);

    private final List<Packet<?>> storedPackets = new ArrayList<>();
    private final MSTimer timer = new MSTimer();
    private final MSTimer attackingTimer = new MSTimer();
    private boolean attacking = false;
    private double posDistance = 0;
    private String type = "";
    private double x = 0, y = 0, z = 0;
    private int updateLength = 0;
    private double realDistance = 0, lastDistance = 0;
    private long lastKeepAliveTime = 0;
    private long ping = 0L;
    private final MSTimer updateTimer = new MSTimer();
    private double lastNum = 0;

    public Test() {
        super("Test", Category.Combat);
    }

    @Override
    public void onEnable() {
        storedPackets.clear();
        timer.reset();
        attackingTimer.reset();
    }

    @EventTarget
    public void onWorld(EventWorldChange event) {
        ping = 0L;
        lastKeepAliveTime = 0;
        storedPackets.clear();
        if (debugger.getValue()) ClientUtil.sendMessage("[§cBackTrack§a] Reset Packets");
    }

    @EventTarget
    public void onPacket(EventPacket event) {
        final Packet<?> packet = event.getPacket();
        final Entity closestTarget = getClosestEntity();

        if (closestTarget == null) {
            return;
        }

        double posX = closestTarget.posX;
        double posY = closestTarget.posY;
        double posZ = closestTarget.posZ;
        double maxHitRange = this.maxRange.getValue();
        double minHitRange = this.minRange.getValue();

        if (packet instanceof C00PacketKeepAlive) {
            long millis = System.currentTimeMillis();
            if (updateTimer.hasTimePassed(800)) {
                ping = millis - lastKeepAliveTime;
                updateTimer.reset();
            }
            lastKeepAliveTime = millis;
        }

        long lengthDisPlay = pingMode.is("New") ? ping : getPing(mc.thePlayer);

        if (lengthDisPlay > 0) {
            this.setSuffix(lengthDisPlay + "ms " + storedPackets.size());
        } else {
            this.setSuffix(storedPackets.size() + "Packets");
        }

        if (closestTarget instanceof EntityLivingBase) {
            double targetMotionX = Math.abs(closestTarget.lastTickPosX - closestTarget.posX);
            double targetMotionZ = Math.abs(closestTarget.lastTickPosZ - closestTarget.posZ);
            double targetBPS = Math.sqrt(targetMotionX * targetMotionX + targetMotionZ * targetMotionZ);
            boolean targetCloseToPlayer = (mc.thePlayer.getDistance(closestTarget.posX, closestTarget.posY, closestTarget.posZ)) < mc.thePlayer.getDistance(closestTarget.lastTickPosX, closestTarget.lastTickPosY, closestTarget.lastTickPosZ);
            double adjust = (targetCloseToPlayer) ? targetBPS : 0;

            if (lagServerPackets.getValue()) {
                lastNum = adjust;
            }

            double distance = closestTarget.getCollisionBorderSize() * 3 - lastNum;
            int realX = closestTarget.serverPosX / 32;
            int realY = closestTarget.serverPosY / 32;
            int realZ = closestTarget.serverPosZ / 32;
            posDistance = mc.thePlayer.getDistance(posX, posY, posZ) - distance;
            realDistance = mc.thePlayer.getDistance(realX, realY, realZ) - distance;
            lastDistance = mc.thePlayer.getDistance(x, y, z) - distance;
        }

        if (packet instanceof S14PacketEntity s14) {
            Entity entity = s14.getEntity(mc.theWorld);
            if (entity == closestTarget) {
                x += s14.getPosX() / 32.0;
                y += s14.getPosY() / 32.0;
                z += s14.getPosZ() / 32.0;
            }
        }

        if (packet instanceof S18PacketEntityTeleport s18) {
            if (s18.getEntityId() == closestTarget.getEntityId()) {
                x = s18.getX() / 32.0;
                y = s18.getY() / 32.0;
                z = s18.getZ() / 32.0;
            }
        }

        if (mc.thePlayer.isDead) {
            return;
        }

        if (mc.theWorld != null) {
            if (canWork()) {
                if (canBlockPacket(packet)) {
                    storedPackets.add(packet);
                    event.cancelEvent();
                }
            } else {
                if (!storedPackets.isEmpty()) {
                    if (canBlockPacket(packet)) {
                        storedPackets.add(packet);
                        event.cancelEvent();
                    }
                }
                if (debugger.getValue()) {
                    ClientUtil.sendMessage("[§cBackTrack§a] ProcessPacket 0X001");
                }
                processPacket(closestTarget);
            }
        } else {
            if (!storedPackets.isEmpty()) {
                if (canBlockPacket(packet)) {
                    storedPackets.add(packet);
                    event.cancelEvent();
                }
            }
            if (debugger.getValue()) {
                ClientUtil.sendMessage("[§cBackTrack§a] ProcessPacket 0X002");
            }
            processPacket(closestTarget);
        }

        if (!canWork() || !canWork2(closestTarget) || !canWork3()) {
            if (debugger.getValue()) {
                ClientUtil.sendMessage("[§cBackTrack§a] ProcessPacket 0X003");
            }
            processPacket(closestTarget);
            if (activity.getValue()) {
                timer.reset();
            }
        }

        if (realDistance > maxHitRange || lastDistance < minHitRange) {
            if (debugger.getValue()) {
                ClientUtil.sendMessage("[§cBackTrack§a] ProcessPacket 0X004");
            }
            processPacket(closestTarget);
            timer.reset();
        } else {
            if (realDistance < minHitRange) {
                if (!storedPackets.isEmpty()) {
                    if (debugger.getValue()) {
                        ClientUtil.sendMessage("[§cBackTrack§a] ProcessPacket 0X005");
                    }
                    processPacket(closestTarget);
                }
                timer.reset();
                return;
            }

            if (posDistance > minHitRange) {
                if (updateMode.is("OnAttacking")) {
                    int add = processPacketLength.getValue().intValue();
                    if (packet instanceof C02PacketUseEntity) {
                        updateLength += add;
                    }
                }

                if (updateMode.is("Dynamic")) {
                    int add = processPacketLength.getValue().intValue();
                    if (packet instanceof C00PacketKeepAlive
                            || packet instanceof C03PacketPlayer
                            || packet instanceof C02PacketUseEntity
                            || packet instanceof C0FPacketConfirmTransaction
                            || packet instanceof C0BPacketEntityAction
                            || packet instanceof C08PacketPlayerBlockPlacement
                            || packet instanceof C0APacketAnimation
                    ) {
                        updateLength += add;
                    }
                }

                if (updateMode.is("PacketLength")) {
                    if (storedPackets.size() > packetUpdateLength.getValue()) {
                        if (debugger.getValue()) {
                            ClientUtil.sendMessage("[§cBackTrack§a] ProcessPacket 0X006");
                        }
                        processPacket(closestTarget);
                    }
                }

                if (updateLength > 0) {
                    if (debugger.getValue()) {
                        ClientUtil.sendMessage("[§cBackTrack§a] ProcessPacket 0X007");
                    }
                    processPacket(closestTarget);
                    --updateLength;
                    return;
                }

                if (rangeFix.getValue() && posDistance > lastDistance) {
                    if (debugger.getValue()) {
                        ClientUtil.sendMessage("[§cBackTrack§a] ProcessPacket 0X008");
                    }
                    processPacket(closestTarget);
                    timer.reset();
                    return;
                }
            }

            if (updateMode.is("Normal")) {
                if (timer.hasTimePassed(backTrackDelay.getValue())) {
                    if (debugger.getValue()) {
                        ClientUtil.sendMessage("[§cBackTrack§a] ProcessPacket 0X009");
                    }
                    processPacket(closestTarget);
                }
            }
        }

        if (packet instanceof C02PacketUseEntity) {
            attacking = true;
            attackingTimer.reset();
        }

        if (attacking) {
            if (attackingTimer.hasTimePassed(400)) {
                attacking = false;
            }
        }
    }

    @EventTarget
    public void onRender3D(EventRender3D event) {
        final Entity target = getClosestEntity();

        if (target == null) {
            return;
        }

        if (!storedPackets.isEmpty()) {
            this.drawBox(new Vec3(x, y, z), target);
        }
    }

    @Override
    public void onDisable() {
        storedPackets.clear();
        updateLength = 0;
    }

    private AxisAlignedBB createAxisAlignedBB(Vec3 renderVec3, Entity targetEntity) {
        float width = targetEntity.width;
        float height = targetEntity.height;
        double halfWidth = width / 2;
        double minX = renderVec3.xCoord - halfWidth;
        double minY = renderVec3.yCoord;
        double minZ = renderVec3.zCoord - halfWidth;
        double maxX = renderVec3.xCoord + halfWidth;
        double maxY = renderVec3.yCoord + height;
        double maxZ = renderVec3.zCoord + halfWidth;
        return new AxisAlignedBB(minX, minY, minZ, maxX, maxY, maxZ);
    }

    private void drawBox(Vec3 renderVec3, Entity entity) {
        GlStateManager.pushMatrix();
        GlStateManager.pushAttrib();
        GlStateManager.enableBlend();
        GlStateManager.disableTexture2D();
        GlStateManager.disableLighting();
        GL11.glDepthMask(false);

        RenderUtil.color(ColorUtil.withAlpha(HUD.color(1), 150));
        RenderUtil.drawBoundingBox(createAxisAlignedBB(renderVec3, entity));

        GlStateManager.enableTexture2D();
        GlStateManager.enableLighting();
        GlStateManager.disableBlend();
        GL11.glDepthMask(true);
        GlStateManager.popAttrib();
        GlStateManager.popMatrix();
        GlStateManager.resetColor();
    }

    private boolean canBlockPacket(Packet<?> packet) {
        return (packet instanceof S14PacketEntity
                // || packet instanceof S00PacketKeepAlive
                || packet instanceof S32PacketConfirmTransaction
                || packet instanceof S18PacketEntityTeleport
                || packet instanceof S12PacketEntityVelocity
                || packet instanceof S19PacketEntityHeadLook
                || packet instanceof S08PacketPlayerPosLook
                || packet instanceof S27PacketExplosion
                || packet instanceof S0FPacketSpawnMob
        );
    }

    private void processPacket(Entity target) {
        if (mc.timer.timerSpeed == 1) {
            while (!storedPackets.isEmpty()) {
                try {
                    final Packet<?> packet = storedPackets.get(0);
                    if (packet instanceof S14PacketEntity s14) {
                        Entity entity = s14.getEntity(mc.theWorld);
                        if (entity != null) {
                            entity.serverPosX += s14.getPosX();
                            entity.serverPosY += s14.getPosY();
                            entity.serverPosZ += s14.getPosZ();
                            double d0 = entity.serverPosX / 32.0;
                            double d1 = entity.serverPosY / 32.0;
                            double d2 = entity.serverPosZ / 32.0;
                            float f = s14.func_149060_h() ? (s14.getYaw() * 360f) / 256f : entity.rotationYaw;
                            float f1 = s14.func_149060_h() ? (s14.getPitch() * 360f) / 256f : entity.rotationPitch;
                            if (entity instanceof EntityLivingBase) {
                                entity.setPositionAndRotation2(d0, d1, d2, f, f1, 3, false);
                            }
                            entity.onGround = s14.getOnGround();
                        }
                        type = "s14";
                    }

                    if (packet instanceof S18PacketEntityTeleport s18) {
                        if (processS18Mode.is("InPut")) {
                            Entity entity = mc.theWorld.getEntityByID(s18.getEntityId());
                            if (entity != null) {
                                entity.serverPosX = s18.getX();
                                entity.serverPosY = s18.getY();
                                entity.serverPosZ = s18.getZ();
                                double d0 = entity.serverPosX / 32.0;
                                double d1 = entity.serverPosY / 32.0;
                                double d2 = entity.serverPosZ / 32.0;
                                float f = (s18.getYaw() * 360f) / 256.0f;
                                float f1 = (s18.getPitch() * 360f) / 256.0f;

                                if (entity instanceof EntityLivingBase) {
                                    if (Math.abs(entity.posX - d0) < 0.03125 && Math.abs(entity.posY - d1) < 0.015625 && Math.abs(entity.posZ - d2) < 0.03125) {
                                        entity.setPositionAndRotation2(entity.posX, entity.posY, entity.posZ, f, f1, 3, true);
                                    } else {
                                        entity.setPositionAndRotation2(d0, d1, d2, f, f1, 3, true);
                                    }
                                }

                                entity.onGround = s18.getOnGround();
                            }
                        }
                        type = "s18";
                    }

//                    if (packet instanceof S00PacketKeepAlive s00) {
//                        mc.getNetHandler().addToSendQueue(new C00PacketKeepAlive(s00.getID()));
//                        type = "s00";
//                    }

                    if (packet instanceof S12PacketEntityVelocity s12) {
                        if (processS12Mode.is("InPut")) {
                            Entity entity = mc.theWorld.getEntityByID(s12.getEntityID());
                            if (entity != null) {
                                entity.ticksSinceVelocity = 0;
                                entity.setVelocity((double) s12.getMotionX() / 8000.0D, (double) s12.getMotionY() / 8000.0D, (double) s12.getMotionZ() / 8000.0D);
                            }
                        }
                        type = "s12";
                    }

                    if (packet instanceof S27PacketExplosion s27) {
                        if (processS27Mode.is("InPut")) {
                            Explosion explosion = new Explosion(mc.theWorld, target, s27.getX(), s27.getY(), s27.getZ(), s27.getStrength(), s27.getAffectedBlockPositions());
                            explosion.doExplosionB(true);
                            mc.thePlayer.motionX += s27.getMotionX();
                            mc.thePlayer.motionY += s27.getMotionY();
                            mc.thePlayer.motionZ += s27.getMotionZ();
                        }
                        type = "s27";
                    }

                    if (packet instanceof S29PacketSoundEffect s29) {
                        mc.theWorld.playSound(s29.getX(), s29.getY(), s29.getZ(), s29.getSoundName(), s29.getVolume(), s29.getPitch(), false);
                        type = "s29";
                    }

                    if (packet instanceof S32PacketConfirmTransaction s32) {
                        EntityPlayer entityPlayer = mc.thePlayer;
                        Container container = null;

                        if (s32.getWindowId() == 0) {
                            container = entityPlayer.inventoryContainer;
                        } else if (s32.getWindowId() == entityPlayer.openContainer.windowId) {
                            container = entityPlayer.openContainer;
                        }

                        if (container != null && !s32.getAccepted()) {
                            PacketUtil.sendPacketNoEvent(new C0FPacketConfirmTransaction(s32.getWindowId(), s32.getActionNumber(), true));
                        }
                        type = "s32";
                    }

                    if (packet instanceof S19PacketEntityHeadLook s19) {
                        Entity entity = s19.getEntity(mc.theWorld);
                        if (entity != null) {
                            entity.setRotationYawHead((s19.getYaw() * 360) / 256f);
                        }
                        type = "s19";
                    }

                    if (packet instanceof S08PacketPlayerPosLook s08) {
                        EntityPlayer entityPlayer = mc.thePlayer;
                        double d0 = s08.getX();
                        double d1 = s08.getY();
                        double d2 = s08.getZ();
                        float f = s08.getYaw();
                        float f1 = s08.getPitch();

                        if (processS08Mode.is("InPut")) {
                            entityPlayer.setPositionAndRotation(d0, d1, d2, f, f1);
                            PacketUtil.sendPacketNoEvent(new C03PacketPlayer.C06PacketPlayerPosLook(d0, entityPlayer.getEntityBoundingBox().minY, d2, f, f1, false));
                        } else {
                            entityPlayer.setPositionAndRotation(d0, d1, d2, entityPlayer.rotationYaw, entityPlayer.rotationPitch);
                            PacketUtil.sendPacketNoEvent(new C03PacketPlayer.C06PacketPlayerPosLook(d0, entityPlayer.getEntityBoundingBox().minY, d2, entityPlayer.rotationYaw, entityPlayer.rotationPitch, false));
                        }

                        if (entityPlayer.isOnLadder()) {
                            entityPlayer.prevPosX = entityPlayer.posX;
                            entityPlayer.prevPosY = entityPlayer.posY;
                            entityPlayer.prevPosZ = entityPlayer.posZ;
                            mc.displayGuiScreen(null);
                        }

                        type = "s08";
                    }

                    if (packet instanceof S0FPacketSpawnMob s0f) {
                        double d0 = s0f.getX() / 32.0;
                        double d1 = s0f.getY() / 32.0;
                        double d2 = s0f.getZ() / 32.0;
                        float f = (s0f.getYaw() * 360) / 256f;
                        float f1 = (s0f.getPitch() * 360) / 256f;
                        EntityLivingBase entityLivingBase = (EntityLivingBase) EntityList.createEntityByID(s0f.getEntityType(), mc.theWorld);
                        entityLivingBase.serverPosX = s0f.getX();
                        entityLivingBase.serverPosY = s0f.getY();
                        entityLivingBase.serverPosZ = s0f.getZ();
                        entityLivingBase.renderYawOffset = entityLivingBase.rotationYawHead = (s0f.getHeadPitch() * 360) / 256f;
                        Entity[] aentity = entityLivingBase.getParts();

                        if (aentity != null) {
                            int i = s0f.getEntityID() - entityLivingBase.getEntityId();
                            for (Entity entity : aentity) {
                                entity.setEntityId(entity.getEntityId() + i);
                            }
                        }

                        entityLivingBase.setEntityId(s0f.getEntityID());
                        entityLivingBase.setPositionAndRotation(d0, d1, d2, f, f1);
                        entityLivingBase.motionX = (s0f.getVelocityX() / 8000.0);
                        entityLivingBase.motionY = (s0f.getVelocityY() / 8000.0);
                        entityLivingBase.motionZ = (s0f.getVelocityZ() / 8000.0);
                        mc.theWorld.addEntityToWorld(s0f.getEntityID(), entityLivingBase);
                        List<DataWatcher.WatchableObject> list = s0f.func_149027_c();

                        if (list != null) {
                            entityLivingBase.getDataWatcher().updateWatchedObjectsFromList(list);
                        }
                        type = "s0f";
                    }

                    if (packet instanceof S19PacketEntityStatus s19) {
                        EntityGuardian entity = (EntityGuardian) s19.getEntity(mc.theWorld);
                        if (entity != null) {
                            if (s19.getOpCode() == 21) {
                                mc.getSoundHandler().playSound(new GuardianSound(entity));
                            } else {
                                entity.handleHealthUpdate(s19.getOpCode());
                            }
                        }
                        type = "s19";
                    }

                    if (PacketUtil.isClientPacket(packet)) {
                        PacketUtil.sendPacketNoEvent(packet);
                    }

                    storedPackets.remove(packet);
                } catch (Exception exception) {
                    if (debugger.getValue()) {
                        ClientUtil.sendMessage("[§cBackTrack§a] Error: " + type);
                        ClientUtil.sendMessage("[§cBackTrack§a] " + exception);
                    }
                }
            }
        }
    }

    private Entity getClosestEntity() {
        final List<Entity> filteredEntities = new ArrayList<>();

        if (mc.theWorld == null || mc.thePlayer == null || mc.theWorld.loadedEntityList.isEmpty()) {
            return null;
        }

        for (int i = 0; i < mc.theWorld.loadedEntityList.size(); ++i) {
            Entity entity = mc.theWorld.loadedEntityList.get(i);
            if (TargetUtils.selectedTarget(entity, true)) {
                filteredEntities.add(entity);
            }
        }

        filteredEntities.sort(Comparator.comparingDouble(entity -> RotationUtil.getDistanceToEntity(entity, mc.thePlayer)));

        return filteredEntities.isEmpty() ? null : filteredEntities.get(0);
    }

    private boolean canWork() {
        return true;
        // if (!onlyAura.get()) {
        //     return true;
        // }
        // return KillAura.state || KillAura.getState();
    }

    private boolean canWork2(Entity near3) {
        if (!attackTimeFix.getValue()) {
            return true;
        }
        if (near3 instanceof EntityLivingBase) {
            return (near3.posY - near3.lastTickPosY) > 0 || mc.thePlayer.posY <= near3.posY || mc.thePlayer.onGround;
        }
        return false;
    }

    private boolean canWork3() {
        if (onlyAttacking.getValue()) {
            return attacking;
        }
        return true;
    }

    private int getPing(Entity entity) {
        NetworkPlayerInfo uniqueID = mc.getNetHandler().getPlayerInfo(entity.getUniqueID());
        return uniqueID != null ? uniqueID.getResponseTime() : 0;
    }
}
