package org.eris.modules.impl.world;

import org.eris.event.annotations.EventTarget;
import org.eris.event.impl.events.EventPacket;
import org.eris.event.impl.events.EventUpdate;
import org.eris.modules.Category;
import org.eris.modules.Module;
import org.eris.utils.client.PacketUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.network.play.client.C08PacketPlayerBlockPlacement;
import net.minecraft.network.play.server.S08PacketPlayerPosLook;

import javax.vecmath.Vector2f;
import java.util.concurrent.LinkedBlockingQueue;

public class CancelC03 extends Module {
    private final LinkedBlockingQueue<Packet<?>> packets = new LinkedBlockingQueue<>();
    private boolean onGround = false;
    private Vector2f rotation;
    private double x;
    private double y;
    private double z;

    public CancelC03() {
        super("CancelC03", Category.World);
    }

    @Override
    public void onEnable() {
        if (mc.thePlayer == null) {
            return;
        }
        this.onGround = mc.thePlayer.onGround;
        this.x = mc.thePlayer.posX;
        this.y = mc.thePlayer.posY;
        this.z = mc.thePlayer.posZ;
        this.rotation = new Vector2f(mc.thePlayer.rotationYaw, mc.thePlayer.rotationPitch);
        float f = mc.gameSettings.mouseSensitivity * 0.6f + 0.2f;
        float gcd = f * f * f * 1.2f;
        this.rotation.x -= this.rotation.x % gcd;
        this.rotation.y -= this.rotation.y % gcd;
        this.packets.clear();
    }

    @Override
    public void onDisable(){
        this.sendPacket();
        this.packets.clear();
    }

    @EventTarget
    public void onPacket(EventPacket event) {
        Packet<?> packet = event.getPacket();
        if (packet instanceof C08PacketPlayerBlockPlacement) {
            Vector2f current = new Vector2f(mc.thePlayer.rotationYaw, mc.thePlayer.rotationPitch);
            float f = mc.gameSettings.mouseSensitivity * 0.6f + 0.2f;
            float gcd = f * f * f * 1.2f;
            current.x -= current.x % gcd;
            current.y -= current.y % gcd;
            if (this.rotation.equals(current)) {
                return;
            }
            this.rotation = current;
            event.cancelEvent();
            PacketUtil.sendPacketNoEvent(new C03PacketPlayer.C05PacketPlayerLook(current.x, current.y, this.onGround));
            PacketUtil.sendPacketNoEvent(new C08PacketPlayerBlockPlacement(mc.thePlayer.getHeldItem()));
        }
        if (packet instanceof C03PacketPlayer) {
            this.packets.add(packet);
            event.cancelEvent();
        }
        if (event.getPacket() instanceof S08PacketPlayerPosLook) {
            this.setState(false);
        }
    }

    @EventTarget
    public void onUpdate(EventUpdate event) {
        mc.thePlayer.motionX = 0.0;
        mc.thePlayer.motionY = 0.0;
        mc.thePlayer.motionZ = 0.0;
        mc.thePlayer.setPosition(this.x, this.y, this.z);
    }

    private void sendPacket() {
        try {
            while (!packets.isEmpty()) {
                mc.getNetHandler().addToSendQueue(packets.take());
            }
        } catch (Exception exception) {
            Minecraft.logger.error("[CancelC03] Failed Send Packets");
        }
    }
}
