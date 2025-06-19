package org.eris.utils.client;

import org.eris.utils.msic.MinecraftInstance;
import net.minecraft.util.ChatComponentText;

public class ClientUtil implements MinecraftInstance {
    public static void sendMessage(Object message) {
        String text = String.valueOf(message);
        mc.ingameGUI.getChatGUI().printChatMessage(new ChatComponentText(text));
    }
}
