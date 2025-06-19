package org.eris.utils.render;

import lombok.Getter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.shader.Framebuffer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import org.eris.Client;
import org.eris.modules.impl.render.HUD;
import org.eris.utils.client.MathUtil;
import org.eris.utils.render.animation.AnimationUtil;
import org.eris.utils.render.shader.KawaseBloom;
import org.eris.utils.render.shader.KawaseBlur;
import org.lwjgl.opengl.GL11;

import java.awt.*;
import java.util.ArrayList;
import java.util.regex.Pattern;

import static org.lwjgl.opengl.GL11.*;

public class RenderUtil {
    private static final Minecraft mc = Minecraft.getMinecraft();
    private static final Tessellator tessellator = Tessellator.getInstance();
    private static final WorldRenderer worldrenderer = tessellator.getWorldRenderer();
    private static Framebuffer stencilFramebuffer = new Framebuffer(1, 1, false);
    private static final Frustum frustum = new Frustum();
    public static final Pattern colorPattern = Pattern.compile("(?i)§[0-9A-FK-OR]");
    @Getter
    private static final ArrayList<Runnable> blurTasks;
    @Getter
    private static final ArrayList<Runnable> bloomTasks;

    public static void addBlur(Runnable context) {
        blurTasks.add(context);
    }

    public static void addBloom(Runnable context) {
        bloomTasks.add(context);
    }

    public static void drawBlur(Runnable runnable, int iterations, int offset) {
        HUD hud = Client.instance.getModuleManager().getModule(HUD.class);
        if (hud == null) return;
        if (!mc.gameSettings.ofFastRender && hud.blurValue.getValue()) {
            stencilFramebuffer = createFrameBuffer(stencilFramebuffer);
            stencilFramebuffer.framebufferClear();
            stencilFramebuffer.bindFramebuffer(false);
            runnable.run();
            stencilFramebuffer.unbindFramebuffer();
            KawaseBlur.renderBlur(stencilFramebuffer.framebufferTexture, iterations, offset);
        }
    }

    public static void drawBloom(Runnable runnable) {
        HUD hud = Client.instance.getModuleManager().getModule(HUD.class);
        if (hud == null) return;
        if (!mc.gameSettings.ofFastRender && hud.bloomValue.getValue()) {
            stencilFramebuffer = createFrameBuffer(stencilFramebuffer);
            stencilFramebuffer.framebufferClear();
            stencilFramebuffer.bindFramebuffer(false);
            runnable.run();
            stencilFramebuffer.unbindFramebuffer();
            KawaseBloom.renderBloom(stencilFramebuffer.framebufferTexture, hud.bloomIterations.getValue().intValue(), hud.bloomOffset.getValue().intValue());
        }
    }

    public static void setupOrientationMatrix(double x, double y, double z) {
        GlStateManager.translate(x - mc.getRenderManager().viewerPosX, y - mc.getRenderManager().viewerPosY, z - mc.getRenderManager().viewerPosZ);
    }

    public static String stripColor(final String input) {
        return colorPattern.matcher(input).replaceAll("");
    }

    public static int colorSwitch(Color firstColor, Color secondColor, float time, int index, long timePerIndex, double speed) {
        return colorSwitch(firstColor, secondColor, time, index, timePerIndex, speed, 255.0);
    }

    public static boolean isInViewFrustum(Entity entity) {
        return RenderUtil.isBBInFrustum(entity.getEntityBoundingBox()) || entity.ignoreFrustumCheck;
    }

    public static boolean isBBInFrustum(AxisAlignedBB aabb) {
        frustum.setPosition(mc.thePlayer.posX, mc.thePlayer.posY, mc.thePlayer.posZ);
        return frustum.isBoundingBoxInFrustum(aabb);
    }

    public static void drawPlayerHead(float x, float y, float width, float height, AbstractClientPlayer player) {
        drawPlayerHead(x, y, width, height, 1f, false, player);
    }

    public static void drawRoundPlayerHead(float x, float y, float width, float height, float radius, AbstractClientPlayer player) {
        StencilUtil.checkSetupFBO(mc.getFramebuffer());
        glClear(GL_STENCIL_BUFFER_BIT);
        glEnable(GL_STENCIL_TEST);
        glStencilFunc(GL_ALWAYS, 1, 1);
        glStencilOp(GL_REPLACE, GL_REPLACE, GL_REPLACE);
        glColorMask(false, false, false, false);

        RoundedUtil.renderRoundedRect(x, y, width, height, radius, -1);

        GL11.glColorMask(true, true, true, true);
        GL11.glStencilFunc(GL11.GL_EQUAL, 1, 1);
        GL11.glStencilOp(GL11.GL_KEEP, GL11.GL_KEEP, GL11.GL_KEEP);

        RenderUtil.color(-1, 200f);

        GLUtil.startBlend();
        mc.getTextureManager().bindTexture(player.getLocationSkin());
        Gui.drawScaledCustomSizeModalRect(x, y, 8f, 8f, 8, 8, width, height, 64f, 64f);
        GLUtil.endBlend();

        GL11.glDisable(GL11.GL_STENCIL_TEST);
        GlStateManager.disableBlend();
    }

    public static void drawPlayerHead(float x, float y, float width, float height, float opacity, boolean hurtColor, AbstractClientPlayer player) {
        final double offset = hurtColor ? -(player.hurtTime * 23) : 0;
        color(ColorUtil.getColor(255, (int) (255 + offset), (int) (255 + offset)), opacity);
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA);
        mc.getTextureManager().bindTexture(player.getLocationSkin());
        Gui.drawScaledCustomSizeModalRect(x, y, 8f, 8f, 8, 8, width, height, 64f, 64f);
        GlStateManager.disableBlend();
        GlStateManager.resetColor();
    }

    public static void drawESPRect(float left, float top, float right, float bottom, int color) {
        if (left < right) {
            float i = left;
            left = right;
            right = i;
        }
        if (top < bottom) {
            float j2 = top;
            top = bottom;
            bottom = j2;
        }
        float f3 = (float) (color >> 24 & 0xFF) / 255.0f;
        float f = (float) (color >> 16 & 0xFF) / 255.0f;
        float f1 = (float) (color >> 8 & 0xFF) / 255.0f;
        float f2 = (float) (color & 0xFF) / 255.0f;
        Tessellator tessellator = Tessellator.getInstance();
        WorldRenderer worldrenderer = tessellator.getWorldRenderer();
        GlStateManager.enableBlend();
        GlStateManager.disableTexture2D();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        GlStateManager.color(f, f1, f2, f3);
        worldrenderer.begin(7, DefaultVertexFormats.POSITION);
        worldrenderer.pos(left, bottom, 0.0).endVertex();
        worldrenderer.pos(right, bottom, 0.0).endVertex();
        worldrenderer.pos(right, top, 0.0).endVertex();
        worldrenderer.pos(left, top, 0.0).endVertex();
        tessellator.draw();
        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
    }

    public static void enableGL2D() {
        glDisable(2929);
        glEnable(3042);
        glDisable(3553);
        glBlendFunc(770, 771);
        glDepthMask(true);
        glEnable(2848);
        glHint(3154, 4354);
        glHint(3155, 4354);
    }

    public static void disableGL2D() {
        glEnable(3553);
        glDisable(3042);
        glEnable(2929);
        glDisable(2848);
        glHint(3154, 4352);
        glHint(3155, 4352);
    }

    public static void drawHLine(float x, float y, float width, int height) {
        if (y < x) {
            float var5 = x;
            x = y;
            y = var5;
        }
        RenderUtil.drawRect(x, width, y + 1.0f, width + 1.0f, height);
    }

    public static void drawVLine(float x, float y, float width, int height) {
        if (width < y) {
            float f = y;
            y = width;
            width = f;
        }
        RenderUtil.drawRect(x, y + 1.0f, x + 1.0f, width, height);
    }

    public static void drawRoundedRect(float x, float y, float width, float height, int borderC, int insideC) {
        RenderUtil.enableGL2D();
        glScalef(0.5f, 0.5f, 0.5f);
        RenderUtil.drawVLine(x *= 2.0f, (y *= 2.0f) + 1.0f, (height *= 2.0f) - 2.0f, borderC);
        RenderUtil.drawVLine((width *= 2.0f) - 1.0f, y + 1.0f, height - 2.0f, borderC);
        RenderUtil.drawHLine(x + 2.0f, width - 3.0f, y, borderC);
        RenderUtil.drawHLine(x + 2.0f, width - 3.0f, height - 1.0f, borderC);
        RenderUtil.drawHLine(x + 1.0f, x + 1.0f, y + 1.0f, borderC);
        RenderUtil.drawHLine(width - 2.0f, width - 2.0f, y + 1.0f, borderC);
        RenderUtil.drawHLine(width - 2.0f, width - 2.0f, height - 2.0f, borderC);
        RenderUtil.drawHLine(x + 1.0f, x + 1.0f, height - 2.0f, borderC);
        RenderUtil.drawRect(x + 1.0f, y + 1.0f, width - 1.0f, height - 1.0f, insideC);
        glScalef(2.0f, 2.0f, 2.0f);
        RenderUtil.disableGL2D();
        Gui.drawRect(0.0, 0.0, 0.0, 0.0, 0);
    }

    public static void drawTextureLocationZoom(final double x, final double y, final double width, final double height, final String image, Color c, Color c1, Color c2, Color c3) {
        glPushMatrix();
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA);
        GlStateManager.enableTexture2D();
        Minecraft.getMinecraft().getTextureManager().bindTexture(new ResourceLocation("client/images/" + image));
        GlStateManager.resetColor();
        GlStateManager.shadeModel(GL_SMOOTH);

        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_LINEAR);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_LINEAR);
        drawModalRectWithCustomSizedTexture((int) x, (int) y, 0f, 0f, (int) width, (int) height, (float) width, (float) height, c, c1, c2, c3);
        GlStateManager.disableBlend();
        glPopMatrix();
    }

    public static void drawModalRectWithCustomSizedTexture(int x, int y, float u, float v, int width, int height, float textureWidth, float textureHeight, Color c, Color c1, Color c2, Color c3) {
        float f = 1.0F / textureWidth;
        float f1 = 1.0F / textureHeight;
        Tessellator tessellator = Tessellator.getInstance();
        WorldRenderer worldRenderer = tessellator.getWorldRenderer();
        worldRenderer.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
        worldRenderer.pos(x, y + height, 0.0D).tex(u * f, (v + (float) height) * f1).color(c3.getRed(), c3.getGreen(), c3.getBlue(), c3.getAlpha()).endVertex();
        worldRenderer.pos(x + width, y + height, 0.0D).tex((u + (float) width) * f, (v + (float) height) * f1).color(c2.getRed(), c2.getGreen(), c2.getBlue(), c2.getAlpha()).endVertex();
        worldRenderer.pos(x + width, y, 0.0D).tex((u + (float) width) * f, v * f1).color(c1.getRed(), c1.getGreen(), c1.getBlue(), c1.getAlpha()).endVertex();
        worldRenderer.pos(x, y, 0.0D).tex(u * f, v * f1).color(c.getRed(), c.getGreen(), c.getBlue(), c.getAlpha()).endVertex();
        tessellator.draw();
    }

    public static void drawRectBordered(double x2, double y2, double x1, double y1, double width, int internalColor, int borderColor) {
        RenderUtil.rectangle(x2 + width, y2 + width, x1 - width, y1 - width, internalColor);
        RenderUtil.rectangle(x2 + width, y2, x1 - width, y2 + width, borderColor);
        RenderUtil.rectangle(x2, y2, x2 + width, y1, borderColor);
        RenderUtil.rectangle(x1 - width, y2, x1, y1, borderColor);
        RenderUtil.rectangle(x2 + width, y1 - width, x1 - width, y1, borderColor);
    }

    public static int getColor(int red, int green, int blue) {
        return getColor(red, green, blue, 255);
    }

    public static int getColor(Color color) {
        return getColor(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
    }

    public static int getColor(int brightness) {
        return getColor(brightness, brightness, brightness, 255);
    }

    public static int getColor(int brightness, int alpha) {
        return getColor(brightness, brightness, brightness, alpha);
    }

    public static int getColor(int red, int green, int blue, int alpha) {
        int color = MathHelper.clamp_int(alpha, 0, 255) << 24;
        color |= MathHelper.clamp_int(red, 0, 255) << 16;
        color |= MathHelper.clamp_int(green, 0, 255) << 8;
        return color | MathHelper.clamp_int(blue, 0, 255);
    }

    public static void rectangle(double left, double top, double right, double bottom, int color) {
        double var5;
        if (left < right) {
            var5 = left;
            left = right;
            right = var5;
        }
        if (top < bottom) {
            var5 = top;
            top = bottom;
            bottom = var5;
        }
        float var6 = (float) (color >> 24 & 0xFF) / 255.0f;
        float var7 = (float) (color >> 16 & 0xFF) / 255.0f;
        float var8 = (float) (color >> 8 & 0xFF) / 255.0f;
        float var9 = (float) (color & 0xFF) / 255.0f;
        WorldRenderer worldRenderer = Tessellator.getInstance().getWorldRenderer();
        GlStateManager.enableBlend();
        GlStateManager.disableTexture2D();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        GlStateManager.color(var7, var8, var9, var6);
        worldRenderer.begin(7, DefaultVertexFormats.POSITION);
        worldRenderer.pos(left, bottom, 0.0).endVertex();
        worldRenderer.pos(right, bottom, 0.0).endVertex();
        worldRenderer.pos(right, top, 0.0).endVertex();
        worldRenderer.pos(left, top, 0.0).endVertex();
        Tessellator.getInstance().draw();
        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
    }

    public static int colorSwitch(Color firstColor, Color secondColor, float time, int index, long timePerIndex, double speed, double alpha) {
        long now = (long) (speed * (double) System.currentTimeMillis() + (double) ((long) index * timePerIndex));

        float redDiff = (float) (firstColor.getRed() - secondColor.getRed()) / time;
        float greenDiff = (float) (firstColor.getGreen() - secondColor.getGreen()) / time;
        float blueDiff = (float) (firstColor.getBlue() - secondColor.getBlue()) / time;

        int red = Math.round((float) secondColor.getRed() + redDiff * (float) (now % (long) time));
        int green = Math.round((float) secondColor.getGreen() + greenDiff * (float) (now % (long) time));
        int blue = Math.round((float) secondColor.getBlue() + blueDiff * (float) (now % (long) time));

        float redInverseDiff = (float) (secondColor.getRed() - firstColor.getRed()) / time;
        float greenInverseDiff = (float) (secondColor.getGreen() - firstColor.getGreen()) / time;
        float blueInverseDiff = (float) (secondColor.getBlue() - firstColor.getBlue()) / time;

        int inverseRed = Math.round((float) firstColor.getRed() + redInverseDiff * (float) (now % (long) time));
        int inverseGreen = Math.round((float) firstColor.getGreen() + greenInverseDiff * (float) (now % (long) time));
        int inverseBlue = Math.round((float) firstColor.getBlue() + blueInverseDiff * (float) (now % (long) time));

        if (now % ((long) time * 2L) < (long) time) {
            return new Color(inverseRed, inverseGreen, inverseBlue, (int) alpha).getRGB();
        }

        return new Color(red, green, blue, (int) alpha).getRGB();
    }

    public static float[] getNextWheelPosition(int wheel, float[] memorize, float topY, float bottomY, float objectY, float offset, boolean updateAction) {
        float reversingOffset;
        float target = memorize[0];
        float current = memorize[1];
        if (updateAction) {
            int i;
            if (wheel > 0) {
                for (i = 0; i < 15; ++i) {
                    float f = target;
                    target = f + 1.0f;
                    if (f > 0.0f) break;
                }
                if (target > 0.0f) {
                    target = 0.0f;
                }
            } else if (wheel < 0) {
                for (i = 0; i < 15 && !(topY + (objectY - current + (target - 1.0f)) + offset < bottomY); ++i) {
                    target -= 1.0f;
                }
            }
        }
        if (objectY - current + target < (reversingOffset = bottomY - topY - offset)) {
            float diff = reversingOffset - (objectY - current + target);
            target = Math.min(target + diff, 0.0f);
        }
        current = AnimationUtil.animate(current, target, 0.2f);
        return new float[]{target, current};
    }

    public static void drawImage(ResourceLocation imageLocation, double x, double y, double width, double height, int color) {
        GlStateManager.pushMatrix();
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(770, 771);
        GlStateManager.disableAlpha();
        mc.getTextureManager().bindTexture(imageLocation);
        color(color);
        Gui.drawModalRectWithCustomSizedTexture((float) x, (float) y, 0.0f, 0.0f, (float) width, (float) height, (float) width, (float) height);
        GlStateManager.resetColor();
        GlStateManager.bindTexture(0);
        GlStateManager.enableAlpha();
        GlStateManager.disableBlend();
        GlStateManager.popMatrix();
    }

    public static void drawImage(ResourceLocation image, float x, float y, int width, int height) {
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA);
        mc.getTextureManager().bindTexture(image);
        Gui.drawModalRectWithCustomSizedTexture(x, y, 0, 0, width, height, width, height);
        GlStateManager.disableBlend();
    }

    public static void renderBoundingBox(EntityLivingBase entityLivingBase, Color color, float alpha) {
        AxisAlignedBB bb = getInterpolatedBoundingBox(entityLivingBase);
        GlStateManager.pushMatrix();
        GLUtil.setup2DRendering();
        GLUtil.enableCaps(3042, 2832, 2881, 2848);
        glDisable(2929);
        glDepthMask(false);
        glLineWidth(3.0f);
        glColor4f(color.getRed(), color.getGreen(), color.getBlue(), alpha);
        color(reAlpha(color, (int) alpha).getRGB());
        RenderGlobal.drawSelectionBoundingBox(bb, false, true);
        glDepthMask(true);
        glEnable(2929);
        GLUtil.disableCaps();
        GLUtil.end2DRendering();
        GlStateManager.popMatrix();
    }

    public static Vec3 getRenderPos(double x, double y, double z) {
        x -= RenderManager.getRenderPosX();
        y -= RenderManager.getRenderPosY();
        z -= RenderManager.getRenderPosZ();

        return new Vec3(x, y, z);
    }

    public static void glVertex3D(Vec3 vector3d) {
        glVertex3d(vector3d.xCoord, vector3d.yCoord, vector3d.zCoord);
    }

    public static void drawBoundingBox(final AxisAlignedBB aa) {
        glBegin(GL_QUADS);
        glVertex3D(getRenderPos(aa.minX, aa.minY, aa.minZ));
        glVertex3D(getRenderPos(aa.minX, aa.maxY, aa.minZ));
        glVertex3D(getRenderPos(aa.maxX, aa.minY, aa.minZ));
        glVertex3D(getRenderPos(aa.maxX, aa.maxY, aa.minZ));
        glVertex3D(getRenderPos(aa.maxX, aa.minY, aa.maxZ));
        glVertex3D(getRenderPos(aa.maxX, aa.maxY, aa.maxZ));
        glVertex3D(getRenderPos(aa.minX, aa.minY, aa.maxZ));
        glVertex3D(getRenderPos(aa.minX, aa.maxY, aa.maxZ));
        glEnd();

        glBegin(GL_QUADS);
        glVertex3D(getRenderPos(aa.maxX, aa.maxY, aa.minZ));
        glVertex3D(getRenderPos(aa.maxX, aa.minY, aa.minZ));
        glVertex3D(getRenderPos(aa.minX, aa.maxY, aa.minZ));
        glVertex3D(getRenderPos(aa.minX, aa.minY, aa.minZ));
        glVertex3D(getRenderPos(aa.minX, aa.maxY, aa.maxZ));
        glVertex3D(getRenderPos(aa.minX, aa.minY, aa.maxZ));
        glVertex3D(getRenderPos(aa.maxX, aa.maxY, aa.maxZ));
        glVertex3D(getRenderPos(aa.maxX, aa.minY, aa.maxZ));
        glEnd();

        glBegin(GL_QUADS);
        glVertex3D(getRenderPos(aa.minX, aa.maxY, aa.minZ));
        glVertex3D(getRenderPos(aa.maxX, aa.maxY, aa.minZ));
        glVertex3D(getRenderPos(aa.maxX, aa.maxY, aa.maxZ));
        glVertex3D(getRenderPos(aa.minX, aa.maxY, aa.maxZ));
        glVertex3D(getRenderPos(aa.minX, aa.maxY, aa.minZ));
        glVertex3D(getRenderPos(aa.minX, aa.maxY, aa.maxZ));
        glVertex3D(getRenderPos(aa.maxX, aa.maxY, aa.maxZ));
        glVertex3D(getRenderPos(aa.maxX, aa.maxY, aa.minZ));
        glEnd();

        glBegin(GL_QUADS);
        glVertex3D(getRenderPos(aa.minX, aa.minY, aa.minZ));
        glVertex3D(getRenderPos(aa.maxX, aa.minY, aa.minZ));
        glVertex3D(getRenderPos(aa.maxX, aa.minY, aa.maxZ));
        glVertex3D(getRenderPos(aa.minX, aa.minY, aa.maxZ));
        glVertex3D(getRenderPos(aa.minX, aa.minY, aa.minZ));
        glVertex3D(getRenderPos(aa.minX, aa.minY, aa.maxZ));
        glVertex3D(getRenderPos(aa.maxX, aa.minY, aa.maxZ));
        glVertex3D(getRenderPos(aa.maxX, aa.minY, aa.minZ));
        glEnd();

        glBegin(GL_QUADS);
        glVertex3D(getRenderPos(aa.minX, aa.minY, aa.minZ));
        glVertex3D(getRenderPos(aa.minX, aa.maxY, aa.minZ));
        glVertex3D(getRenderPos(aa.minX, aa.minY, aa.maxZ));
        glVertex3D(getRenderPos(aa.minX, aa.maxY, aa.maxZ));
        glVertex3D(getRenderPos(aa.maxX, aa.minY, aa.maxZ));
        glVertex3D(getRenderPos(aa.maxX, aa.maxY, aa.maxZ));
        glVertex3D(getRenderPos(aa.maxX, aa.minY, aa.minZ));
        glVertex3D(getRenderPos(aa.maxX, aa.maxY, aa.minZ));
        glEnd();

        glBegin(GL_QUADS);
        glVertex3D(getRenderPos(aa.minX, aa.maxY, aa.maxZ));
        glVertex3D(getRenderPos(aa.minX, aa.minY, aa.maxZ));
        glVertex3D(getRenderPos(aa.minX, aa.maxY, aa.minZ));
        glVertex3D(getRenderPos(aa.minX, aa.minY, aa.minZ));
        glVertex3D(getRenderPos(aa.maxX, aa.maxY, aa.minZ));
        glVertex3D(getRenderPos(aa.maxX, aa.minY, aa.minZ));
        glVertex3D(getRenderPos(aa.maxX, aa.maxY, aa.maxZ));
        glVertex3D(getRenderPos(aa.maxX, aa.minY, aa.maxZ));
        glEnd();
    }

    public static double[] getInterpolatedPos(Entity entity) {
        float ticks = mc.timer.renderPartialTicks;
        return new double[]{MathUtil.interpolate(entity.lastTickPosX, entity.posX, ticks) - mc.getRenderManager().viewerPosX, MathUtil.interpolate(entity.lastTickPosY, entity.posY, ticks) - mc.getRenderManager().viewerPosY, MathUtil.interpolate(entity.lastTickPosZ, entity.posZ, ticks) - mc.getRenderManager().viewerPosZ};
    }

    public static AxisAlignedBB getInterpolatedBoundingBox(Entity entity) {
        double[] renderingEntityPos = getInterpolatedPos(entity);
        double entityRenderWidth = (double) entity.width / 1.5;
        return new AxisAlignedBB(renderingEntityPos[0] - entityRenderWidth, renderingEntityPos[1], renderingEntityPos[2] - entityRenderWidth, renderingEntityPos[0] + entityRenderWidth, renderingEntityPos[1] + (double) entity.height + (entity.isSneaking() ? -0.3 : 0.18), renderingEntityPos[2] + entityRenderWidth).expand(0.15, 0.15, 0.15);
    }

    public static void drawRect(double left, double top, double right, double bottom, int color) {
        Tessellator tessellator = Tessellator.getInstance();
        WorldRenderer worldrenderer = tessellator.getWorldRenderer();
        double minX = Math.min(left, right);
        double maxX = Math.max(left, right);
        double minY = Math.min(top, bottom);
        double maxY = Math.max(top, bottom);
        float alpha = (float) (color >> 24 & 0xFF) / 255.0f;
        float red = (float) (color >> 16 & 0xFF) / 255.0f;
        float green = (float) (color >> 8 & 0xFF) / 255.0f;
        float blue = (float) (color & 0xFF) / 255.0f;
        GlStateManager.enableBlend();
        GlStateManager.disableTexture2D();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        GlStateManager.color(red, green, blue, alpha);
        worldrenderer.begin(7, DefaultVertexFormats.POSITION);
        worldrenderer.pos(minX, maxY, 0.0).endVertex();
        worldrenderer.pos(maxX, maxY, 0.0).endVertex();
        worldrenderer.pos(maxX, minY, 0.0).endVertex();
        worldrenderer.pos(minX, minY, 0.0).endVertex();
        tessellator.draw();
        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
    }

    public static void drawHGradientRect(double x, double y, double width, double height, int startColor, int endColor) {
        float f = (float) (startColor >> 24 & 0xFF) / 255.0f;
        float f1 = (float) (startColor >> 16 & 0xFF) / 255.0f;
        float f2 = (float) (startColor >> 8 & 0xFF) / 255.0f;
        float f3 = (float) (startColor & 0xFF) / 255.0f;
        float f4 = (float) (endColor >> 24 & 0xFF) / 255.0f;
        float f5 = (float) (endColor >> 16 & 0xFF) / 255.0f;
        float f6 = (float) (endColor >> 8 & 0xFF) / 255.0f;
        float f7 = (float) (endColor & 0xFF) / 255.0f;
        GLUtil.setup2DRendering(() -> {
            glShadeModel(7425);
            worldrenderer.begin(7, DefaultVertexFormats.POSITION_COLOR);
            // 左上 (start color)
            worldrenderer.pos(x, y, 0.0).color(f1, f2, f3, f).endVertex();
            // 左下 (start color)
            worldrenderer.pos(x, y + height, 0.0).color(f1, f2, f3, f).endVertex();
            // 右下 (end color)
            worldrenderer.pos(x + width, y + height, 0.0).color(f5, f6, f7, f4).endVertex();
            // 右上 (end color)
            worldrenderer.pos(x + width, y, 0.0).color(f5, f6, f7, f4).endVertex();
            tessellator.draw();
            GlStateManager.resetColor();
            glShadeModel(7424);
        });
    }

    public static void drawVGradientRect(double x, double y, double width, double height, int startColor, int endColor) {
        float f = (float) (startColor >> 24 & 0xFF) / 255.0f;
        float f1 = (float) (startColor >> 16 & 0xFF) / 255.0f;
        float f2 = (float) (startColor >> 8 & 0xFF) / 255.0f;
        float f3 = (float) (startColor & 0xFF) / 255.0f;
        float f4 = (float) (endColor >> 24 & 0xFF) / 255.0f;
        float f5 = (float) (endColor >> 16 & 0xFF) / 255.0f;
        float f6 = (float) (endColor >> 8 & 0xFF) / 255.0f;
        float f7 = (float) (endColor & 0xFF) / 255.0f;
        GLUtil.setup2DRendering(() -> {
            glShadeModel(7425);
            worldrenderer.begin(7, DefaultVertexFormats.POSITION_COLOR);
            worldrenderer.pos(x + width, y, 0.0).color(f1, f2, f3, f).endVertex();
            worldrenderer.pos(x, y, 0.0).color(f1, f2, f3, f).endVertex();
            worldrenderer.pos(x, y + height, 0.0).color(f5, f6, f7, f4).endVertex();
            worldrenderer.pos(x + width, y + height, 0.0).color(f5, f6, f7, f4).endVertex();
            tessellator.draw();
            GlStateManager.resetColor();
            glShadeModel(7424);
        });
    }

    public static void drawHorizontalGradientSideways(double x, double y, double width, double height, int leftColor, int rightColor) {
        GLUtil.setup2DRendering(() -> {
            glShadeModel(7425);
            GLUtil.setupRendering(7, () -> {
                color(leftColor);
                glVertex2d(x, y);
                glVertex2d(x, y + height);
                color(rightColor);
                glVertex2d(x + width, y + height);
                glVertex2d(x + width, y);
                GlStateManager.resetColor();
            });
            glShadeModel(7424);
        });
    }

    public static void drawVerticalGradientSideways(double x, double y, double width, double height, int topColor, int bottomColor) {
        GLUtil.setup2DRendering(() -> {
            glShadeModel(7425);
            GLUtil.setupRendering(7, () -> {
                color(topColor);
                glVertex2d(x + width, y);
                glVertex2d(x, y);
                color(bottomColor);
                glVertex2d(x, y + height);
                glVertex2d(x + width, y + height);
                GlStateManager.resetColor();
            });
            glShadeModel(7424);
        });
    }

    public static void drawFilledCircle(double x, double y, float radius, int color) {
        float correctRadius = radius * 2.0f;

        GLUtil.setup2DRendering(() -> {
            glColor(color);
            glEnable(2832);
            glHint(3153, 4354);
            glPointSize(correctRadius);
            GLUtil.setupRendering(0, () -> glVertex2d(x, y));
            glDisable(2832);
            GlStateManager.resetColor();
        });
    }

    public static void drawLoadingCircle(float x, float y, Color color) {
        int startRot = (int) (((double) System.nanoTime() / 5000000L) % 360.001);
        int endRot = (int) (((double) System.nanoTime() / 2000000L) % 360.001);
        if (Math.sqrt(startRot - endRot) <= 10) {
            if (startRot > endRot) {
                startRot = endRot - 20;
            } else {
                endRot = startRot + 20;
            }
        }
        if (endRot > 0 && endRot < startRot) {
            startRot = -(360 - startRot);
        }
        drawCircle(x, y, 9f, 3.2f, startRot, endRot, color);
    }

    public static void drawCircle(float x, float y, float radius, float lineWidth, float start, float end, Color color) {
        GlStateManager.enableBlend();
        GlStateManager.disableTexture2D();
        GlStateManager.tryBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ZERO);
        glColor(color.getRGB());
        GL11.glEnable(GL11.GL_LINE_SMOOTH);
        GL11.glLineWidth(lineWidth);
        GL11.glBegin(GL11.GL_LINE_STRIP);
        for (float i = end; i >= start; i -= (360 / 90.0f)) {
            GL11.glVertex2f((float) (x + (Math.cos(i * Math.PI / 180) * (radius * 1.001f))), (float) (y + (Math.sin(i * Math.PI / 180) * (radius * 1.001f))));
        }
        GL11.glEnd();
        GL11.glDisable(GL_LINE_SMOOTH);
        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
    }

    public static void glColor(int color) {
        float f = (float) (color >> 24 & 0xFF) / 255.0f;
        float f1 = (float) (color >> 16 & 0xFF) / 255.0f;
        float f2 = (float) (color >> 8 & 0xFF) / 255.0f;
        float f3 = (float) (color & 0xFF) / 255.0f;
        glColor4f(f1, f2, f3, f);
    }

    public static void enableRender3D(boolean disableDepth) {
        if (disableDepth) {
            glDepthMask(false);
            glDisable(2929);
        }
        glDisable(3008);
        glEnable(3042);
        glDisable(3553);
        glBlendFunc(770, 771);
        glEnable(2848);
        glHint(3154, 4354);
        glLineWidth(1.0f);
    }

    public static void disableRender3D(boolean enableDepth) {
        if (enableDepth) {
            glDepthMask(true);
            glEnable(2929);
        }
        glEnable(3553);
        glDisable(3042);
        glEnable(3008);
        glDisable(2848);
        glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
    }

    public static void resetColor() {
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
    }

    public static void setAlphaLimit(float limit) {
        GlStateManager.enableAlpha();
        GlStateManager.alphaFunc(GL11.GL_GREATER, (float) (limit * 0.01));
    }

    public static Color reAlpha(Color color, int alpha) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha);
    }

    public static Framebuffer createFrameBuffer(Framebuffer framebuffer) {
        if (framebuffer == null || framebuffer.framebufferWidth != Minecraft.getMinecraft().displayWidth || framebuffer.framebufferHeight != Minecraft.getMinecraft().displayHeight) {
            if (framebuffer != null) {
                framebuffer.deleteFramebuffer();
            }
            return new Framebuffer(Minecraft.getMinecraft().displayWidth, Minecraft.getMinecraft().displayHeight, true);
        }
        return framebuffer;
    }

    public static void bindTexture(int texture) {
        glBindTexture(GL_TEXTURE_2D, texture);
    }

    public static void color(int color) {
        glColor4ub(((byte) (color >> 16 & 0xFF)), ((byte) (color >> 8 & 0xFF)), ((byte) (color & 0xFF)), ((byte) (color >> 24 & 0xFF)));
    }

    public static void color(final double red, final double green, final double blue, final double alpha) {
        glColor4d(red, green, blue, alpha);
    }

    public static void color(Color color) {
        if (color == null) color = Color.white;
        color(color.getRed() / 255F, color.getGreen() / 255F, color.getBlue() / 255F, color.getAlpha() / 255F);
    }

    public static void color(int color, float alpha) {
        float r = (float) (color >> 16 & 255) / 255.0F;
        float g = (float) (color >> 8 & 255) / 255.0F;
        float b = (float) (color & 255) / 255.0F;
        GlStateManager.color(r, g, b, alpha);
    }

    public static void drawRectWH(double x, double y, double width, double height, int color) {
        resetColor();
        setAlphaLimit(0.0f);
        GLUtil.setup2DRendering(true);
        Tessellator tessellator = Tessellator.getInstance();
        WorldRenderer worldrenderer = tessellator.getWorldRenderer();
        worldrenderer.begin(7, DefaultVertexFormats.POSITION_COLOR);
        worldrenderer.pos(x, y, 0.0).color(color).endVertex();
        worldrenderer.pos(x, y + height, 0.0).color(color).endVertex();
        worldrenderer.pos(x + width, y + height, 0.0).color(color).endVertex();
        worldrenderer.pos(x + width, y, 0.0).color(color).endVertex();
        tessellator.draw();
        GLUtil.end2DRendering();
    }

    public static void scaleStart(float x, float y, float scale) {
        GlStateManager.pushMatrix();
        GlStateManager.translate(x, y, 0.0f);
        GlStateManager.scale(scale, scale, 1.0f);
        GlStateManager.translate(-x, -y, 0.0f);
    }

    public static void scaleEnd() {
        GlStateManager.popMatrix();
    }

    public static void startGlScissor(int x, int y, int width, int height) {
        Minecraft mc = Minecraft.getMinecraft();
        int scaleFactor = 1;
        int k = mc.gameSettings.guiScale;
        if (k == 0) {
            k = 1000;
        }
        while (scaleFactor < k && mc.displayWidth / (scaleFactor + 1) >= 320 && mc.displayHeight / (scaleFactor + 1) >= 240) {
            ++scaleFactor;
        }
        GlStateManager.pushMatrix();
        GL11.glEnable(GL11.GL_SCISSOR_TEST);
        GL11.glScissor(x * scaleFactor, mc.displayHeight - (y + height) * scaleFactor, width * scaleFactor, height * scaleFactor);
    }

    public static void stopGlScissor() {
        GL11.glDisable(GL11.GL_SCISSOR_TEST);
        GL11.glPopMatrix();
    }

    public static void customRotatedObject2D(float XPos, float YPos, float width, float height, double rotate) {
        GlStateManager.translate(XPos + width / 2, YPos + height / 2, 0);
        GL11.glRotated(rotate, 0.0, 0.0, 1.0);
        GlStateManager.translate(-XPos - width / 2, -YPos - height / 2, 0);
    }

    static {
        blurTasks = new ArrayList<>();
        bloomTasks = new ArrayList<>();
    }
}
