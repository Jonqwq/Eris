package org.eris.modules.impl.render;

import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import org.eris.event.annotations.EventTarget;
import org.eris.event.impl.events.EventRender3D;
import org.eris.modules.Category;
import org.eris.modules.Module;
import org.eris.modules.value.impl.ModeValue;
import org.eris.utils.client.MathUtil;
import org.eris.utils.render.RenderUtil;
import org.eris.utils.rotation.RotationUtil;
import org.eris.utils.target.TargetUtils;

import java.awt.*;

import static java.lang.Math.sin;

public class PlayerMarker extends Module {
    private final ModeValue modeValue = new ModeValue("Mode", new String[]{"Box", "Rectangle"}, "Rectangle");

    public PlayerMarker() {
        super("PlayerMarker", Category.Render);
    }

    @EventTarget
    public void onRender3D(EventRender3D event) {
        for (Entity entity: mc.theWorld.loadedEntityList) {
            if (TargetUtils.selectedTarget(entity, true)) {
                if (RotationUtil.getDistanceToEntity(entity, mc.thePlayer) <= 5.0) {
                    switch (modeValue.getValue()) {
                        case "Box" -> {
                            RenderUtil.renderBoundingBox((EntityPlayer) entity, Color.RED, 200.0f);
                            RenderUtil.resetColor();
                        }
                        case "Rectangle" -> {
                            float f = mc.getRenderManager().playerViewY;
                            float f1 = mc.getRenderManager().playerViewX;
                            double camX = RenderManager.getRenderPosX();
                            double camY = RenderManager.getRenderPosY();
                            double camZ = RenderManager.getRenderPosZ();
                            double n = MathUtil.linearInterpolate(event.getPartialTicks(), entity.lastTickPosX, entity.posX);
                            double ex = n - camX;
                            double n2 = MathUtil.linearInterpolate(event.getPartialTicks(), entity.lastTickPosY + 1, entity.posY + 1);
                            double ey = n2 - camY;
                            double n3 = MathUtil.linearInterpolate(event.getPartialTicks(), entity.lastTickPosZ, entity.posZ);
                            double ez = n3 - camZ;

                            GlStateManager.pushMatrix();
                            GlStateManager.disableLighting();
                            GlStateManager.depthMask(false);
                            GlStateManager.disableDepth();
                            GlStateManager.enableBlend();
                            GlStateManager.disableAlpha();
                            GlStateManager.pushMatrix();
                            GlStateManager.translate(ex, ey, ez);
                            GlStateManager.rotate(-f, 0.0f, 1.0f, 0.0f);
                            GlStateManager.rotate(f1, 1.0f, 0.0f, 0.0f);
                            GlStateManager.rotate((float) (sin(System.currentTimeMillis() / 800.0) * 360), 0.0f, 0.0f, 1f);
                            GlStateManager.scale(-0.025, -0.025, 1.0);
                            GlStateManager.resetColor();

                            RenderUtil.drawTextureLocationZoom(-24.0, -24.0, 48.0, 48.0, "target.png", HUD.mainColor.getColor(), HUD.secondColor.getColor(), HUD.mainColor.getColor(), HUD.secondColor.getColor());

                            GlStateManager.popMatrix();
                            GlStateManager.depthMask(true);
                            GlStateManager.enableDepth();
                            GlStateManager.disableBlend();
                            GlStateManager.enableAlpha();
                            GlStateManager.resetColor();
                            GlStateManager.popMatrix();
                        }
                    }
                }
            }
        }
    }
}
