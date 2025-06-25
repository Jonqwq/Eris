package org.eris.utils.render;

import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ResourceLocation;
import org.eris.utils.msic.MinecraftInstance;
import org.lwjgl.opengl.GL11;

import java.awt.*;

public class RoundedUtil implements MinecraftInstance {
    private static final ShaderUtil circleShader = new ShaderUtil("Circle");
    private static final ShaderUtil roundedShader = new ShaderUtil("RoundedRect");
    private static final ShaderUtil roundedMaskShader = new ShaderUtil("RoundedMask");
    private static final ShaderUtil roundedOutlineShader = new ShaderUtil("RoundRectOutline");
    private static final ShaderUtil roundedColorBarShader = new ShaderUtil("RoundedRectColorBar");
    private static final ShaderUtil roundedGradientShader = new ShaderUtil("RoundedRectGradient");
    private static final ShaderUtil roundedGradientWithAlphaShader = new ShaderUtil("RoundedRectGradientWithAlpha");
    private static final ShaderUtil roundedGradientAlphaShader = new ShaderUtil("GradientAlphaRect");

    private static void setupRoundedRectUniforms(float x, float y, float width, float height, float radius, ShaderUtil roundedTexturedShader) {
        final ScaledResolution sr = new ScaledResolution(mc);
        roundedTexturedShader.setUniformf("location", x * (float) sr.getScaleFactor(), (float) mc.displayHeight - height * (float) sr.getScaleFactor() - y * (float) sr.getScaleFactor());
        roundedTexturedShader.setUniformf("rectSize", width * (float) sr.getScaleFactor(), height * (float) sr.getScaleFactor());
        roundedTexturedShader.setUniformf("radius", radius * (float) sr.getScaleFactor());
    }

    public static void drawGradientHorizontal(float x, float y, float width, float height, float radius, Color left, Color right) {
        RoundedUtil.drawGradientRoundedRect(x, y, width, height, radius, left, left, right, right);
    }

    public static void drawCircle(float x, float y, float radius, float progress, boolean change, float smoothness, float lineWidth, Color color) {
        float wh = radius + 10;
        float f = (wh / 2f) - ((radius + lineWidth) / 2f);
        final ScaledResolution sr = new ScaledResolution(mc);

        RenderUtil.resetColor();
        GLUtil.startBlend();
        RenderUtil.setAlphaLimit(0.0f);
        circleShader.init();
        circleShader.setUniformf("radialSmoothness", smoothness);
        circleShader.setUniformf("radius", radius);
        circleShader.setUniformf("borderThickness", lineWidth);
        circleShader.setUniformf("progress", progress);
        circleShader.setUniformi("change", change ? 1 : -1);
        circleShader.setUniformf("color", color.getRed() / 255f, color.getGreen() / 255f, color.getBlue() / 255f, color.getAlpha() / 255f);
        circleShader.setUniformf("pos", (x + f) * sr.getScaleFactor(), (mc.displayHeight - ((radius + lineWidth) * sr.getScaleFactor())) - ((y + f) * sr.getScaleFactor()));
        ShaderUtil.drawQuads(x, y, wh, wh);
        circleShader.unload();
        GLUtil.endBlend();
    }

    public static void drawColorBar(float x, float y, float width, float height, float radius, int totalBlocks) {
        RenderUtil.resetColor();
        GLUtil.startBlend();
        roundedColorBarShader.init();
        RoundedUtil.setupRoundedRectUniforms(x, y, width, height, radius, roundedColorBarShader);
        roundedColorBarShader.setUniformf("blockHeight", 13.0f);
        roundedColorBarShader.setUniformi("totalBlocks", totalBlocks);
        ShaderUtil.drawQuads(x - 1.0f, y - 1.0f, width + 2.0f, height + 2.0f);
        roundedColorBarShader.unload();
        GLUtil.endBlend();
    }

    public static void drawRoundedRectOutline(float x, float y, float width, float height, float radius, float outlineThickness, Color color, Color outlineColor) {
        RenderUtil.setAlphaLimit(0.0f);
        RenderUtil.resetColor();
        GLUtil.startBlend();
        roundedOutlineShader.init();
        RoundedUtil.setupRoundedRectUniforms(x, y, width, height, radius, roundedOutlineShader);
        roundedOutlineShader.setUniformf("outlineThickness", outlineThickness);
        roundedOutlineShader.setUniformf("color", (float) color.getRed() / 255.0f, (float) color.getGreen() / 255.0f, (float) color.getBlue() / 255.0f, (float) color.getAlpha() / 255.0f);
        roundedOutlineShader.setUniformf("outlineColor", (float) outlineColor.getRed() / 255.0f, (float) outlineColor.getGreen() / 255.0f, (float) outlineColor.getBlue() / 255.0f, (float) outlineColor.getAlpha() / 255.0f);
        ShaderUtil.drawQuads(x - (2.0f + outlineThickness), y - (2.0f + outlineThickness), width + (4.0f + outlineThickness * 2.0f), height + (4.0f + outlineThickness * 2.0f));
        roundedOutlineShader.unload();
        GLUtil.endBlend();
    }

    public static void drawGradientRoundedRect(float x, float y, float width, float height, float radius, Color bottomLeft, Color topLeft, Color bottomRight, Color topRight) {
        RenderUtil.setAlphaLimit(0.0f);
        RenderUtil.resetColor();
        GLUtil.startBlend();
        roundedGradientShader.init();
        RoundedUtil.setupRoundedRectUniforms(x, y, width, height, radius, roundedGradientShader);
        roundedGradientShader.setUniformf("color1", (float) topLeft.getRed() / 255.0f, (float) topLeft.getGreen() / 255.0f, (float) topLeft.getBlue() / 255.0f, (float) topLeft.getAlpha() / 255.0f);
        roundedGradientShader.setUniformf("color2", (float) bottomLeft.getRed() / 255.0f, (float) bottomLeft.getGreen() / 255.0f, (float) bottomLeft.getBlue() / 255.0f, (float) bottomLeft.getAlpha() / 255.0f);
        roundedGradientShader.setUniformf("color3", (float) topRight.getRed() / 255.0f, (float) topRight.getGreen() / 255.0f, (float) topRight.getBlue() / 255.0f, (float) topRight.getAlpha() / 255.0f);
        roundedGradientShader.setUniformf("color4", (float) bottomRight.getRed() / 255.0f, (float) bottomRight.getGreen() / 255.0f, (float) bottomRight.getBlue() / 255.0f, (float) bottomRight.getAlpha() / 255.0f);
        ShaderUtil.drawQuads(x - 1.0f, y - 1.0f, width + 2.0f, height + 2.0f);
        roundedGradientShader.unload();
        GLUtil.endBlend();
    }

    public static void drawGradientWithAlphaRoundedRect(float x, float y, float width, float height, float radius, Color bottomLeft, Color topLeft, Color bottomRight, Color topRight) {
        RenderUtil.setAlphaLimit(0.0f);
        RenderUtil.resetColor();
        GLUtil.startBlend();
        roundedGradientWithAlphaShader.init();
        RoundedUtil.setupRoundedRectUniforms(x, y, width, height, radius, roundedGradientWithAlphaShader);
        roundedGradientWithAlphaShader.setUniformf("color1", (float) topLeft.getRed() / 255.0f, (float) topLeft.getGreen() / 255.0f, (float) topLeft.getBlue() / 255.0f, (float) topLeft.getAlpha() / 255.0f);
        roundedGradientWithAlphaShader.setUniformf("color2", (float) bottomLeft.getRed() / 255.0f, (float) bottomLeft.getGreen() / 255.0f, (float) bottomLeft.getBlue() / 255.0f, (float) bottomLeft.getAlpha() / 255.0f);
        roundedGradientWithAlphaShader.setUniformf("color3", (float) topRight.getRed() / 255.0f, (float) topRight.getGreen() / 255.0f, (float) topRight.getBlue() / 255.0f, (float) topRight.getAlpha() / 255.0f);
        roundedGradientWithAlphaShader.setUniformf("color4", (float) bottomRight.getRed() / 255.0f, (float) bottomRight.getGreen() / 255.0f, (float) bottomRight.getBlue() / 255.0f, (float) bottomRight.getAlpha() / 255.0f);
        ShaderUtil.drawQuads(x - 1.0f, y - 1.0f, width + 2.0f, height + 2.0f);
        roundedGradientWithAlphaShader.unload();
        GLUtil.endBlend();
    }

    public static void drawRoundedRect(float x, float y, float width, float height, float radius, Color color) {
        RenderUtil.setAlphaLimit(0.0f);
        RenderUtil.resetColor();
        GLUtil.startBlend();
        roundedShader.init();
        RoundedUtil.setupRoundedRectUniforms(x, y, width, height, radius, roundedShader);
        roundedShader.setUniformf("color", (float) color.getRed() / 255.0f, (float) color.getGreen() / 255.0f, (float) color.getBlue() / 255.0f, (float) color.getAlpha() / 255.0f);
        ShaderUtil.drawQuads(x - 1.0f, y - 1.0f, width + 2.0f, height + 2.0f);
        roundedShader.unload();
        GLUtil.endBlend();
    }

    public static void drawRoundedRect(int x, int y, int width, int height, float radius, Color color) {
        RoundedUtil.drawRoundedRect((float) x, (float) y, (float) width, (float) height, radius, color);
    }

    public static void drawRoundPlayerHead(float x, float y, float width, float height, float radius, AbstractClientPlayer player) {
        drawRoundPlayerHead(x, y, width, height, radius, player.getLocationSkin());
    }

    public static void drawRoundPlayerHead(float x, float y, float width, float height, float radius, ResourceLocation skin) {
        RenderUtil.resetColor();
        GLUtil.startBlend();
        roundedMaskShader.init();
        RoundedUtil.setupRoundedRectUniforms(x, y, width, height, radius, roundedMaskShader);
        roundedMaskShader.setUniformf("alpha", 1.0f);

        mc.getTextureManager().bindTexture(skin);
        Gui.drawScaledCustomSizeModalRect(x, y, 8f, 8f, 8, 8, width, height, 64f, 64f);

        roundedMaskShader.unload();
        GLUtil.endBlend();
    }

    public static void drawGradientAlphaRect(float x, float y, float width, float height, boolean from_left_to_right, Color color) {
        RenderUtil.resetColor();
        GLUtil.startBlend();
        GL11.glBlendFunc(770, 771);
        RenderUtil.setAlphaLimit(0.0f);
        roundedGradientAlphaShader.init();
        RoundedUtil.setupRoundedRectUniforms(x, y, width, height, 0f, roundedGradientAlphaShader);
        roundedGradientAlphaShader.setUniformf("color", color.getRed() / 255f, color.getGreen() / 255f, color.getBlue() / 255f, color.getAlpha() / 255f);
        roundedGradientAlphaShader.setUniformf("gWidth", width);
        roundedGradientAlphaShader.setUniformf("startSide", from_left_to_right ? 0f : 1f);
        ShaderUtil.drawQuads(x, y, width, height);
        roundedGradientAlphaShader.unload();
        GLUtil.endBlend();
    }

    public static void drawGradientParallelogram(float x, float y, float width, float height, float offset, Color bottomLeft, Color topLeft, Color bottomRight, Color topRight) {
        RenderUtil.resetColor();
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        roundedGradientShader.init();
        setupRoundedRectUniforms(x, y, width, height, 0f, roundedGradientShader);
        roundedGradientShader.setUniformf("color1", bottomLeft.getRed() / 255f, bottomLeft.getGreen() / 255f, bottomLeft.getBlue() / 255f, bottomLeft.getAlpha() / 255f);
        roundedGradientShader.setUniformf("color2", topLeft.getRed() / 255f, topLeft.getGreen() / 255f, topLeft.getBlue() / 255f, topLeft.getAlpha() / 255f);
        roundedGradientShader.setUniformf("color3", bottomRight.getRed() / 255f, bottomRight.getGreen() / 255f, bottomRight.getBlue() / 255f, bottomRight.getAlpha() / 255f);
        roundedGradientShader.setUniformf("color4", topRight.getRed() / 255f, topRight.getGreen() / 255f, topRight.getBlue() / 255f, topRight.getAlpha() / 255f);
        ShaderUtil.drawParallelogram(x, y, offset, width, height);
        roundedGradientShader.unload();
        GlStateManager.disableBlend();
    }

    public static void drawParallelogram(float x, float y, float width, float height, float offset, Color color) {
        RenderUtil.resetColor();
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        roundedShader.init();

        setupRoundedRectUniforms(x, y, width, height, 0f, roundedShader);
        roundedShader.setUniformf("color", color.getRed() / 255f, color.getGreen() / 255f, color.getBlue() / 255f, color.getAlpha() / 255f);

        ShaderUtil.drawParallelogram(x, y, offset, width, height);
        roundedShader.unload();
        GlStateManager.disableBlend();
    }

    public static void drawRightTrapezoid(float x, float y, float width, float height, float offset, boolean down, Color color) {
        RenderUtil.resetColor();
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        roundedShader.init();

        setupRoundedRectUniforms(x, y, width, height, 0f, roundedShader);
        roundedShader.setUniformf("color", color.getRed() / 255f, color.getGreen() / 255f, color.getBlue() / 255f, color.getAlpha() / 255f);

        ShaderUtil.drawRightTrapezoid(x, y, offset, width, height, down);
        roundedShader.unload();
        GlStateManager.disableBlend();
    }

    public static void drawIsoscelesTrapezoid(float x, float y, float width, float height, float offset, Color color) {
        RenderUtil.resetColor();
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        roundedShader.init();
        setupRoundedRectUniforms(x, y, width, height, 0f, roundedShader);
        roundedShader.setUniformf("color", color.getRed() / 255f, color.getGreen() / 255f, color.getBlue() / 255f, color.getAlpha() / 255f);
        ShaderUtil.drawTrapezoid(x, y, offset, width, height);
        roundedShader.unload();
        GlStateManager.disableBlend();
    }

    public static void drawGradientRightTrapezoid(float x, float y, float width, float height, float offset, boolean down, Color bottomLeft, Color topLeft, Color bottomRight, Color topRight) {
        drawGradientRightTrapezoid(x, y, width, height, offset, 0f, down, bottomLeft, topLeft, bottomRight, topRight);
    }

    public static void drawGradientRightTrapezoid(float x, float y, float width, float height, float offset, float radius, boolean down, Color bottomLeft, Color topLeft, Color bottomRight, Color topRight) {
        RenderUtil.resetColor();
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        roundedGradientShader.init();
        setupRoundedRectUniforms(x, y, width, height, radius, roundedGradientShader);
        roundedGradientShader.setUniformf("color1", bottomLeft.getRed() / 255f, bottomLeft.getGreen() / 255f, bottomLeft.getBlue() / 255f, bottomLeft.getAlpha() / 255f);
        roundedGradientShader.setUniformf("color2", topLeft.getRed() / 255f, topLeft.getGreen() / 255f, topLeft.getBlue() / 255f, topLeft.getAlpha() / 255f);
        roundedGradientShader.setUniformf("color3", bottomRight.getRed() / 255f, bottomRight.getGreen() / 255f, bottomRight.getBlue() / 255f, bottomRight.getAlpha() / 255f);
        roundedGradientShader.setUniformf("color4", topRight.getRed() / 255f, topRight.getGreen() / 255f, topRight.getBlue() / 255f, topRight.getAlpha() / 255f);
        ShaderUtil.drawRightTrapezoid(x, y, offset, width, height, down);
        roundedGradientShader.unload();
        GlStateManager.disableBlend();
    }
}
