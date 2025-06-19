package org.eris.utils.client;

import net.minecraft.client.multiplayer.ServerData;
import org.eris.utils.msic.MinecraftInstance;

import java.util.Objects;

public class ConnectionUtil implements MinecraftInstance {
    public static String lastIP;
    public static int lastPort;
    public static String getRemoteIp() {
        String serverIp = "SinglePlayer";

        if (Objects.requireNonNull(mc.theWorld).isRemote) {
            final ServerData serverData = mc.getCurrentServerData();
            if(serverData != null) {
                serverIp = serverData.serverIP;
            }
        }

        return serverIp;
    }
}
