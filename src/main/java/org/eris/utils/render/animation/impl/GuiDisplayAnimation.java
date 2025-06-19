package org.eris.utils.render.animation.impl;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import org.eris.utils.msic.MinecraftInstance;
import org.eris.utils.render.RenderUtil;
import org.eris.utils.render.animation.AnimationUtil;

import java.awt.*;

public class GuiDisplayAnimation implements MinecraftInstance {
    private static GuiScreen targetScreen;
    private static int progress;
    private static boolean played;

    public static void displayGuiScreen(GuiScreen guiScreenIn) {
        targetScreen = guiScreenIn;
        progress = 0;
        played = false;
    }

    public static void drawAnimation(ScaledResolution sr) {
        if ((progress = (int) AnimationUtil.smooth(progress, played ? 0 : 25500, 0.2f)) > 25400) {
            Minecraft.getMinecraft().displayGuiScreen(targetScreen);
            played = true;
        }
        RenderUtil.drawRect(0, 0, sr.getScaledWidth(), sr.getScaledHeight(), new Color(0, 0, 0, progress / 100).getRGB());
    }

    static {
        played = true;
    }
}
