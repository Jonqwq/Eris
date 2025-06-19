package org.eris.utils.render;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import org.eris.utils.msic.MinecraftInstance;

import java.awt.*;

public class GradientUtil implements MinecraftInstance {
    private static final ShaderUtil gradientMaskShader = new ShaderUtil("GradientMask");

    public static void applyGradient(float x, float y, float width, float height, float alpha, Color bottomLeft, Color topLeft, Color bottomRight, Color topRight, Runnable content) {
        ScaledResolution sr = new ScaledResolution(mc);
        RenderUtil.resetColor();
        GLUtil.startBlend();
        gradientMaskShader.init();
        gradientMaskShader.setUniformf("location", x * (float) sr.getScaleFactor(), (float) Minecraft.getMinecraft().displayHeight - height * (float) sr.getScaleFactor() - y * (float) sr.getScaleFactor());
        gradientMaskShader.setUniformf("rectSize", width * (float) sr.getScaleFactor(), height * (float) sr.getScaleFactor());
        gradientMaskShader.setUniformf("alpha", alpha);
        gradientMaskShader.setUniformi("tex", 0);
        gradientMaskShader.setUniformf("color1", (float) bottomLeft.getRed() / 255.0f, (float) bottomLeft.getGreen() / 255.0f, (float) bottomLeft.getBlue() / 255.0f);
        gradientMaskShader.setUniformf("color2", (float) topLeft.getRed() / 255.0f, (float) topLeft.getGreen() / 255.0f, (float) topLeft.getBlue() / 255.0f);
        gradientMaskShader.setUniformf("color3", (float) bottomRight.getRed() / 255.0f, (float) bottomRight.getGreen() / 255.0f, (float) bottomRight.getBlue() / 255.0f);
        gradientMaskShader.setUniformf("color4", (float) topRight.getRed() / 255.0f, (float) topRight.getGreen() / 255.0f, (float) topRight.getBlue() / 255.0f);
        content.run();
        gradientMaskShader.unload();
        GLUtil.endBlend();
    }

    public static void applyGradientHorizontal(float x, float y, float width, float height, float alpha, Color left, Color right, Runnable content) {
        GradientUtil.applyGradient(x, y, width, height, alpha, left, left, right, right, content);
    }

    public static void applyGradientVertical(float x2, float y2, float width, float height, float alpha, Color top, Color bottom, Runnable content) {
        GradientUtil.applyGradient(x2, y2, width, height, alpha, bottom, top, bottom, top, content);
    }
}
