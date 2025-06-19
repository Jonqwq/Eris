package net.minecraft.network;

import net.minecraft.network.play.server.S01PacketJoinGame;
import net.minecraft.network.play.server.S07PacketRespawn;
import net.minecraft.network.play.server.S08PacketPlayerPosLook;
import net.minecraft.src.Config;
import net.minecraft.util.IThreadListener;
import org.eris.Client;
import org.eris.event.impl.events.EventPacket;
import org.eris.utils.msic.MinecraftInstance;

public class PacketThreadUtil implements MinecraftInstance {
    public static int lastDimensionId = Integer.MIN_VALUE;

    public static <T extends INetHandler> void checkThreadAndEnqueue(final Packet<T> packetIn, final T netHandler, IThreadListener listener) throws ThreadQuickExitException {
        if (!listener.isCallingFromMinecraftThread()) {
            listener.addScheduledTask(() -> {
                PacketThreadUtil.clientPreProcessPacket(packetIn);
                packetIn.processPacket(netHandler);
            });
            throw ThreadQuickExitException.INSTANCE;
        }
        PacketThreadUtil.clientPreProcessPacket(packetIn);
    }

    protected static void clientPreProcessPacket(Packet<?> p_clientPreProcessPacket_0_) {
        if (p_clientPreProcessPacket_0_ instanceof S08PacketPlayerPosLook) {
            Config.getRenderGlobal().onPlayerPositionSet();
        }

        if (p_clientPreProcessPacket_0_ instanceof S07PacketRespawn s07) {
            lastDimensionId = s07.getDimensionID();
        } else if (p_clientPreProcessPacket_0_ instanceof S01PacketJoinGame s01) {
            lastDimensionId = s01.getDimension();
        } else {
            lastDimensionId = Integer.MIN_VALUE;
        }
    }
}
