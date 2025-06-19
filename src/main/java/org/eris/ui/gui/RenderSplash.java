package org.eris.ui.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.shader.Framebuffer;
import org.eris.utils.fontRender.FontManager;
import org.eris.utils.msic.MinecraftInstance;
import org.eris.utils.render.RenderUtil;

import java.awt.*;

public class RenderSplash implements MinecraftInstance {
    private static String progress = "Launching...";

    public void drawSplash() {
        ScaledResolution sr = new ScaledResolution(mc);
        int scaleFactor = sr.getScaleFactor();
        Framebuffer framebuffer = new Framebuffer(sr.getScaledWidth() * scaleFactor, sr.getScaledHeight() * scaleFactor, true);
        framebuffer.bindFramebuffer(false);
        GlStateManager.matrixMode(5889);
        GlStateManager.loadIdentity();
        GlStateManager.ortho(0.0, sr.getScaledWidth(), sr.getScaledHeight(), 0.0, 1000.0, 3000.0);
        GlStateManager.matrixMode(5888);
        GlStateManager.loadIdentity();
        GlStateManager.translate(0.0f, 0.0f, -2000.0f);
        GlStateManager.disableLighting();
        GlStateManager.disableFog();
        GlStateManager.disableDepth();
        GlStateManager.enableTexture2D();
        Gui.drawRect(0.0, 0.0, sr.getScaledWidth(), sr.getScaledHeight(), new Color(175, 175, 175).getRGB());
        RenderUtil.drawLoadingCircle((float) sr.getScaledWidth() / 2, (float) sr.getScaledHeight() / 2.0f + 15.0f, Color.GRAY);
        FontManager.axiforma24.drawCenteredString(progress, (float) sr.getScaledWidth() / 2, sr.getScaledHeight() / 2.0f - 10, Color.GRAY.getRGB());
        framebuffer.unbindFramebuffer();
        framebuffer.framebufferRender(sr.getScaledWidth() * scaleFactor, sr.getScaledHeight() * scaleFactor);
        GlStateManager.enableAlpha();
        GlStateManager.alphaFunc(516, 0.1f);
        mc.updateDisplay();
    }

    public void setProgress(int step, String progress) {
        this.drawSplash();
        RenderSplash.progress = progress;
        Minecraft.logger.info("[Startup] " + step + " -> " + progress);
    }
}
