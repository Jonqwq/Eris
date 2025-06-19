package org.eris.managers.impl;

import net.minecraft.client.gui.GuiDownloadTerrain;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.*;
import net.minecraft.network.play.server.*;
import net.minecraft.util.Tuple;
import org.eris.event.annotations.EventTarget;
import org.eris.event.impl.CancellableEvent;
import org.eris.event.impl.events.EventMotion;
import org.eris.event.impl.events.EventPacket;
import org.eris.event.impl.events.EventWorldChange;
import org.eris.managers.Managers;
import org.eris.utils.MSTimer;
import org.eris.utils.client.PacketUtil;

import java.util.Arrays;
import java.util.concurrent.ConcurrentLinkedQueue;

public class PingSpoofManager extends Managers {
    public static ConcurrentLinkedQueue<PacketUtil.TimedPacket> timedPackets = new ConcurrentLinkedQueue<>();
    static MSTimer enabledTimer = new MSTimer();
    public static boolean enabled;
    static long amount;
    static Tuple<Class[], Boolean> regular = new Tuple<>(new Class[]{C0FPacketConfirmTransaction.class, C00PacketKeepAlive.class, S1CPacketEntityMetadata.class}, false);
    static Tuple<Class[], Boolean> velocity = new Tuple<>(new Class[]{S12PacketEntityVelocity.class, S27PacketExplosion.class}, false);
    static Tuple<Class[], Boolean> teleports = new Tuple<>(new Class[]{S08PacketPlayerPosLook.class, S39PacketPlayerAbilities.class, S09PacketHeldItemChange.class}, false);
    static Tuple<Class[], Boolean> players = new Tuple<>(new Class[]{S13PacketDestroyEntities.class, S14PacketEntity.class, S14PacketEntity.S16PacketEntityLook.class, S14PacketEntity.S15PacketEntityRelMove.class, S14PacketEntity.S17PacketEntityLookMove.class, S18PacketEntityTeleport.class, S20PacketEntityProperties.class, S19PacketEntityHeadLook.class}, false);
    static Tuple<Class[], Boolean> blink = new Tuple<>(new Class[]{C02PacketUseEntity.class, C0DPacketCloseWindow.class, C0EPacketClickWindow.class, C0CPacketInput.class, C0BPacketEntityAction.class, C08PacketPlayerBlockPlacement.class, C07PacketPlayerDigging.class, C09PacketHeldItemChange.class, C13PacketPlayerAbilities.class, C15PacketClientSettings.class, C16PacketClientStatus.class, C17PacketCustomPayload.class, C18PacketSpectate.class, C19PacketResourcePackStatus.class, C03PacketPlayer.class, C03PacketPlayer.C04PacketPlayerPosition.class, C03PacketPlayer.C05PacketPlayerLook.class, C03PacketPlayer.C06PacketPlayerPosLook.class, C0APacketAnimation.class}, false);
    static Tuple<Class[], Boolean> movement = new Tuple<>(new Class[]{C03PacketPlayer.class, C03PacketPlayer.C04PacketPlayerPosition.class, C03PacketPlayer.C05PacketPlayerLook.class, C03PacketPlayer.C06PacketPlayerPosLook.class}, false);
    public static Tuple<Class[], Boolean>[] types = new Tuple[]{regular, velocity, teleports, players, blink, movement};

    @EventTarget
    public void onPacket(EventPacket event) {
        if (event.getEventType() == EventPacket.EventState.SEND) {
            event.set(onPacket(event.getPacket(), event).isCancelled());
        } else if (event.getEventType() == EventPacket.EventState.RECEIVE) {
            event.set(onPacket(event.getPacket(), event).isCancelled());
        }
    }

    public CancellableEvent onPacket(Packet<?> packet, CancellableEvent event) {
        if (!event.isCancelled() && enabled && Arrays.stream(types).anyMatch(tuple -> tuple.getSecond() && Arrays.stream(tuple.getFirst()).anyMatch(regularPacket -> regularPacket == packet.getClass()))) {
            event.cancelEvent();
            timedPackets.add(new PacketUtil.TimedPacket(packet));
        }
        return event;
    }

    public static void dispatch() {
        if (!timedPackets.isEmpty()) {
            boolean enabled = PingSpoofManager.enabled;
            PingSpoofManager.enabled = false;
            timedPackets.forEach(timedPacket -> PacketUtil.receive(timedPacket.getPacket()));
            PingSpoofManager.enabled = enabled;
            timedPackets.clear();
        }
    }

    public static void disable() {
        enabled = false;
        enabledTimer.setTime(enabledTimer.lastMS - 999999999);
    }

    @EventTarget
    public void onWorldChange(EventWorldChange event) {
        dispatch();
    }

    @EventTarget
    public void onMotion(EventMotion event) {
        if (event.isPost()) {
            if (!(enabled = !enabledTimer.finished(100) && !(mc.currentScreen instanceof GuiDownloadTerrain))) {
                dispatch();
            } else {
                enabled = false;
                timedPackets.forEach(packet -> {
                    if (packet.getTime() + amount < System.currentTimeMillis()) {
                        PacketUtil.receive(packet.getPacket());
                        timedPackets.remove(packet);
                    }
                });
                enabled = true;
            }
        }
    }

    public static void spoof(int amount, boolean regular, boolean velocity, boolean teleports, boolean players) {
        spoof(amount, regular, velocity, teleports, players, false);
    }

    public static void spoof(int amount, boolean regular, boolean velocity, boolean teleports, boolean players, boolean blink, boolean movement) {
        enabledTimer.reset();
        PingSpoofManager.regular.setSecond(regular);
        PingSpoofManager.velocity.setSecond(velocity);
        PingSpoofManager.teleports.setSecond(teleports);
        PingSpoofManager.players.setSecond(players);
        PingSpoofManager.blink.setSecond(blink);
        PingSpoofManager.movement.setSecond(movement);
        PingSpoofManager.amount = amount;
    }

    public static void spoof(int amount, boolean regular, boolean velocity, boolean teleports, boolean players, boolean blink) {
        spoof(amount, regular, velocity, teleports, players, blink, false);
    }
}