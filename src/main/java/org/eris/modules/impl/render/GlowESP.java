package org.eris.modules.impl.render;

import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.shader.Framebuffer;
import net.minecraft.entity.Entity;
import org.eris.event.annotations.EventTarget;
import org.eris.event.impl.events.EventRender3D;
import org.eris.modules.Category;
import org.eris.modules.Module;
import org.eris.modules.value.impl.NumberValue;
import org.eris.utils.render.RenderUtil;
import org.eris.utils.render.ShaderUtil;
import org.lwjgl.opengl.GL11;

public class GlowESP extends Module {
    private final NumberValue radius = new NumberValue("Radius", 1, 1, 50, 1);
    private final NumberValue alpha = new NumberValue("Transparency", 1, 1, 255, 1);
    private final ShaderUtil glow = new ShaderUtil("ESP");
    private final ScaledResolution sr = new ScaledResolution(mc);
    private Framebuffer fbVertical, fbHorizontal;

    public GlowESP() {
        super("GlowESP", Category.Render);
    }

    @EventTarget
    public void onRender3D(EventRender3D event) {
        mc.gameSettings.ofFastRender = false;

        GL11.glDisable(GL11.GL_BLEND);
        GlStateManager.pushMatrix();
        GlStateManager.pushAttrib();

        fbVertical = setupFramebuffer(fbVertical);
        fbHorizontal = setupFramebuffer(fbHorizontal);

        fbVertical.bindFramebuffer(true);
        mc.entityRenderer.setupCameraTransform(mc.timer.renderPartialTicks, 0);
        for (Entity entity : mc.theWorld.playerEntities) {
            if (entity != mc.thePlayer) {
                if (RenderUtil.isBBInFrustum(entity.getEntityBoundingBox())) {
                    mc.getRenderManager().renderEntitySimple(entity, event.getPartialTicks());
                }
            }
        }

        mc.entityRenderer.setupOverlayRendering();

        GL11.glEnable(GL11.GL_BLEND);
        GL11.glDisable(GL11.GL_ALPHA_TEST);
        OpenGlHelper.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ZERO);
        fbHorizontal.bindFramebuffer(true);
        glow.init();
        updateUniforms();
        glow.setUniformf("direction", 1, 0);
        drawFramebuffer(fbVertical, this.sr);

        OpenGlHelper.setActiveTexture(OpenGlHelper.lightmapTexUnit + 7);
        drawFramebuffer(fbVertical, this.sr);
        OpenGlHelper.setActiveTexture(OpenGlHelper.defaultTexUnit);

        mc.getFramebuffer().bindFramebuffer(true);
        glow.setUniformf("direction", 0, 1);
        drawFramebuffer(fbHorizontal, this.sr);
        OpenGlHelper.glUseProgram(0);
        GlStateManager.popMatrix();
        GlStateManager.popAttrib();
        GL11.glEnable(GL11.GL_ALPHA_TEST);
    }

    private Framebuffer setupFramebuffer(Framebuffer framebuffer) {
        if (framebuffer != null) {
            framebuffer.deleteFramebuffer();
        }

        framebuffer = new Framebuffer(mc.displayWidth, mc.displayHeight, false);
        return framebuffer;
    }

    private void drawFramebuffer(Framebuffer framebuffer, ScaledResolution scaledResolution) {
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, framebuffer.framebufferTexture);
        GL11.glBegin(GL11.GL_QUADS);
        GL11.glTexCoord2d(0, 1);
        GL11.glVertex2d(0, 0);
        GL11.glTexCoord2d(0, 0);
        GL11.glVertex2d(0, scaledResolution.getScaledHeight());
        GL11.glTexCoord2d(1, 0);
        GL11.glVertex2d(scaledResolution.getScaledWidth(), scaledResolution.getScaledHeight());
        GL11.glTexCoord2d(1, 1);
        GL11.glVertex2d(scaledResolution.getScaledWidth(), 0);
        GL11.glEnd();
    }

    private void updateUniforms() {
        glow.setUniformi("texture", 0);
        glow.setUniformi("texture2", 8);
        glow.setUniformf("texelSize", 1.0F / mc.displayWidth, 1.0F / mc.displayHeight);
        glow.setUniformf("alpha", 3f / 255 * alpha.getValue().intValue());
        glow.setUniformi("radius", radius.getValue().intValue());

        glow.setUniformf("color", HUD.color(1).getRed(), HUD.color(1).getGreen(), HUD.color(1).getBlue());
    }
}
