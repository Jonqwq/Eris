package org.eris.utils.client;

import lombok.Getter;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.network.Packet;
import org.eris.utils.msic.MinecraftInstance;

public class PacketUtil implements MinecraftInstance {
    public static void receive(Packet<?> packet) {
        NetHandlerPlayClient netHandler = mc.getNetHandler();
        if (netHandler != null) {
            if (isClientPacket(packet)) {
                netHandler.addToSendQueue(packet);
            } else {
                netHandler.addToReceiveQueue(packet);
            }
        }
    }

    public static void send(Packet<?> packet) {
        if (mc.thePlayer != null) {
            mc.getNetHandler().addToSendQueue(packet);
        }
    }

    public static void sendPacketNoEvent(Packet<?> packet) {
        mc.getNetHandler().addToSendQueueUnregistered(packet);
    }

    public static boolean isClientPacket(Packet<?> packet) {
        return packet.getClass().getSimpleName().startsWith("C");
    }

    @Getter
    public static class TimedPacket {
        private final Packet<?> packet;
        private final long time;

        public TimedPacket(final Packet<?> packet) {
            this.packet = packet;
            this.time = System.currentTimeMillis();
        }
    }
}
