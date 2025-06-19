package org.eris.modules.impl.player;

import net.minecraft.client.entity.EntityOtherPlayerMP;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.network.play.client.C0APacketAnimation;
import net.minecraft.network.play.client.C0BPacketEntityAction;
import org.eris.Client;
import org.eris.event.annotations.EventTarget;
import org.eris.event.impl.events.*;
import org.eris.managers.impl.DynamicIslandManager;
import org.eris.modules.Category;
import org.eris.modules.Module;
import org.eris.modules.value.impl.BoolValue;
import org.eris.modules.value.impl.ModeValue;
import org.eris.modules.value.impl.NumberValue;
import org.eris.ui.hud.notification.NotificationManager;
import org.eris.utils.MSTimer;
import org.eris.utils.client.PacketUtil;
import org.eris.utils.fontRender.FontManager;
import org.eris.utils.render.animation.AnimationUtil;

import java.awt.*;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

public class Blink extends Module {
    private final ModeValue mode = new ModeValue("Mode", new String[]{"Simple", "Slow Release", "Delay"}, "Slow Release");
    private final NumberValue maxTime = new NumberValue("Max Time", 10, 1, 60, 1, () -> this.mode.is("Simple"));
    private final NumberValue maxPackets = new NumberValue("Max Packets", 50, 1, 100, 1, () -> !this.mode.is("Simple"));
    private final BoolValue smooth = new BoolValue("Smooth", false, () -> mode.is("Simple"));
    private final BoolValue autoclose = new BoolValue("Auto Close", false);
    private final LinkedList<List<Packet<?>>> packets = new LinkedList<>();
    private final MSTimer timer = new MSTimer();
    private EntityOtherPlayerMP fakePlayer;
    private float present;
    private int ticks;

    public Blink() {
        super("Blink", Category.Player);
    }

    @Override
    public void onEnable() {
        if (mc.thePlayer == null) {
            return;
        }
        this.packets.clear();
        this.packets.add(new ArrayList<>());
        this.timer.reset();
        this.ticks = 0;
        this.fakePlayer = new EntityOtherPlayerMP(mc.theWorld, mc.thePlayer.getGameProfile());
        this.fakePlayer.clonePlayer(mc.thePlayer, true);
        this.fakePlayer.copyLocationAndAnglesFrom(mc.thePlayer);
        this.fakePlayer.rotationYawHead = mc.thePlayer.rotationYawHead;
        mc.theWorld.addEntityToWorld(-1337, this.fakePlayer);
    }

    @EventTarget
    public void onWorld(EventWorldLoad event) {
        this.setState(false);
    }

    @Override
    public void onDisable() {
        this.packets.forEach(this::sendTick);
        this.packets.clear();
        try {
            if (this.fakePlayer != null) {
                mc.theWorld.removeEntity(this.fakePlayer);
            }
        } catch (Exception exception) {
            // empty catch block
        }
    }

    @EventTarget
    public void onPacket(EventPacket event) {
        Packet<?> packet = event.getPacket();
        if (PacketUtil.isClientPacket(packet)) {
            if (!packets.isEmpty()) {
                //this.packets.getLast().add(packet);
                 mc.addScheduledTask(() -> this.packets.getLast().add(packet));
            }
            event.cancelEvent();
        }
    }

    @EventTarget
    public void onTick(EventTick event) {
        ++this.ticks;
        this.packets.add(new ArrayList<>());

        switch (this.mode.getValue()) {
            case "Simple" -> {
                if (this.timer.hasTimePassed(this.maxTime.getValue().longValue() * 1000)) {
                    if (this.autoclose.getValue()) {
                        this.setState(false);
                    } else if (this.smooth.getValue()) {
                        this.poll();
                    } else {
                        this.packets.forEach(this::sendTick);
                        this.packets.clear();
                        this.timer.reset();
                    }
                }
            }

            case "Slow Release" -> {
                if (this.packets.size() > this.maxPackets.getValue() && this.ticks % 5 == 0) {
                    this.poll();
                }
            }

            case "Delay" -> {
                if (this.packets.size() > this.maxPackets.getValue()) {
                    this.poll();
                }
            }
        }
    }

    @EventTarget
    public void onAddDynamicIsland(EventAddDynamicIsland event) {
        if (event.getState() == EventAddDynamicIsland.State.PRE) {
            this.present = AnimationUtil.smooth(this.present, this.mode.is("Simple") ? (float) this.timer.getPassedTime() / (this.maxTime.getValue().intValue() * 1000) : this.packets.size() / this.maxPackets.getValue().floatValue(), this.mode.is("Simple") ? 0.1f : 0.3f);
            Client.instance.getManagers().getManager(DynamicIslandManager.class).addContent(() -> FontManager.icon44.drawString("U", 11, 13, -1), "Blink", packets.size() + " packets to send", this.present, new Color(120, 80, 143));
        }
    }

    private void poll() {
        if (this.packets.isEmpty()) {
            return;
        }
        this.sendTick(this.packets.getFirst());
        this.packets.removeFirst();
    }

    @Override
    public String getSuffix() {
        return this.mode.getValue();
    }

    private void sendTick(List<Packet<?>> tick) {
        tick.forEach(packet -> {
            PacketUtil.sendPacketNoEvent(packet);
            this.handleFakePlayerPacket(packet);
        });
    }

    private void handleFakePlayerPacket(Packet<?> packet) {
        if (packet instanceof C03PacketPlayer.C04PacketPlayerPosition position) {
            this.fakePlayer.setPositionAndRotation2(position.getPositionX(), position.getPositionY(), position.getPositionZ(), this.fakePlayer.rotationYaw, this.fakePlayer.rotationPitch, 3, true);
            this.fakePlayer.onGround = position.isOnGround();
        } else if (packet instanceof C03PacketPlayer.C05PacketPlayerLook rotation) {
            this.fakePlayer.setPositionAndRotation2(this.fakePlayer.posX, this.fakePlayer.posY, this.fakePlayer.posZ, rotation.getYaw(), rotation.getPitch(), 3, true);
            this.fakePlayer.onGround = rotation.isOnGround();
            this.fakePlayer.rotationYawHead = rotation.getYaw();
            this.fakePlayer.rotationYaw = rotation.getYaw();
            this.fakePlayer.rotationPitch = rotation.getPitch();
        } else if (packet instanceof C03PacketPlayer.C06PacketPlayerPosLook positionRotation) {
            this.fakePlayer.setPositionAndRotation2(positionRotation.getPositionX(), positionRotation.getPositionY(), positionRotation.getPositionZ(), positionRotation.getYaw(), positionRotation.getPitch(), 3, true);
            this.fakePlayer.onGround = positionRotation.isOnGround();
            this.fakePlayer.rotationYawHead = positionRotation.getYaw();
            this.fakePlayer.rotationYaw = positionRotation.getYaw();
            this.fakePlayer.rotationPitch = positionRotation.getPitch();
        } else if (packet instanceof C0BPacketEntityAction action) {
            if (action.getAction() == C0BPacketEntityAction.Action.START_SPRINTING) {
                this.fakePlayer.setSprinting(true);
            } else if (action.getAction() == C0BPacketEntityAction.Action.STOP_SPRINTING) {
                this.fakePlayer.setSprinting(false);
            } else if (action.getAction() == C0BPacketEntityAction.Action.START_SNEAKING) {
                this.fakePlayer.setSneaking(true);
            } else if (action.getAction() == C0BPacketEntityAction.Action.STOP_SNEAKING) {
                this.fakePlayer.setSneaking(false);
            }
        } else if (packet instanceof C0APacketAnimation) {
            this.fakePlayer.swingItem();
        }
    }

    @EventTarget
    public void onUpdate(EventUpdate event) {
        if (mc.thePlayer.hurtTime > 0 && this.autoclose.getValue()) {
            this.setState(false);
            NotificationManager.addNotification(NotificationManager.NotificationType.INFO, "Blink", "Auto close blink because you were hurt", 5.0f);
        }
    }
}
