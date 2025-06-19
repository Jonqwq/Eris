package org.eris.modules.impl.render;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GLAllocation;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Vec3;
import org.eris.event.annotations.EventTarget;
import org.eris.event.impl.events.EventRender2D;
import org.eris.event.impl.events.EventRender3D;
import org.eris.modules.Category;
import org.eris.modules.Module;
import org.eris.modules.value.impl.BoolValue;
import org.eris.modules.value.impl.NumberValue;
import org.eris.utils.render.ColorUtil;
import org.eris.utils.render.RenderUtil;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.GL11;
import org.lwjgl.util.glu.GLU;

import java.awt.*;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

public class ESP extends Module {
    private final BoolValue armorValue = new BoolValue("Armor", true);
    private final BoolValue healthValue = new BoolValue("Health", true);
    private final BoolValue boxValue = new BoolValue("Box", true);
    private final NumberValue width2d = new NumberValue("BoxWidth", 0.5f, 0.1f, 1.0f, 0.1f);
    private final DecimalFormat decimalFormat = new DecimalFormat("0.0#", new DecimalFormatSymbols(Locale.ENGLISH));
    private static final FloatBuffer modelView = GLAllocation.createDirectFloatBuffer(16);
    private static final FloatBuffer projection = GLAllocation.createDirectFloatBuffer(16);
    private static final IntBuffer viewport = GLAllocation.createDirectIntBuffer(16);
    private final List<Vec3> positions = new ArrayList<>();

    public ESP() {
        super("ESP", Category.Render);
    }

    @EventTarget
    public void onRender3D(EventRender3D event) {
        for (Entity entity : mc.theWorld.loadedEntityList) {
            if (!(entity instanceof EntityPlayer) && this.notValid(entity)) continue;
            ESP.updateView();
        }
    }

    @EventTarget
    public void onRender2DEvent(EventRender2D e) {
        GlStateManager.pushMatrix();
        ScaledResolution sr = new ScaledResolution(mc);
        double twoScale = (double)sr.getScaleFactor() / Math.pow(sr.getScaleFactor(), 2.0);
        GlStateManager.scale(twoScale, twoScale, twoScale);
        for (EntityPlayer entity : ESP.getLoadedPlayers()) {
            if (this.notValid(entity) || !RenderUtil.isInViewFrustum(entity)) continue;
            this.updatePositions(entity);
            int maxLeft = Integer.MAX_VALUE;
            int maxRight = Integer.MIN_VALUE;
            int maxBottom = Integer.MIN_VALUE;
            int maxTop = Integer.MAX_VALUE;
            Iterator<Vec3> iterator2 = this.positions.iterator();
            boolean canEntityBeSeen = false;
            while (iterator2.hasNext()) {
                Vec3 screenPosition = ESP.WorldToScreen(iterator2.next());
                if (screenPosition == null || !(screenPosition.zCoord >= 0.0) || !(screenPosition.zCoord < 1.0)) continue;
                maxLeft = (int)Math.min(screenPosition.xCoord, maxLeft);
                maxRight = (int)Math.max(screenPosition.xCoord, maxRight);
                maxBottom = (int)Math.max(screenPosition.yCoord, maxBottom);
                maxTop = (int)Math.min(screenPosition.yCoord, maxTop);
                canEntityBeSeen = true;
            }
            if (!canEntityBeSeen) continue;
            if (this.healthValue.getValue()) {
                this.drawHealth(entity, maxLeft, maxTop, maxBottom);
            }
            if (this.armorValue.getValue()) {
                this.drawArmor(entity, maxTop, maxRight, maxBottom);
            }
            if (this.boxValue.getValue()) {
                this.drawBox(maxLeft, maxTop, maxRight, maxBottom);
            }
        }
        GlStateManager.popMatrix();
    }

    public static List<EntityPlayer> getLoadedPlayers() {
        return mc.theWorld.playerEntities;
    }

    private void drawBox(int left, int top, int right, int bottom) {
        RenderUtil.drawRectBordered((double)left + 0.5, (double)top + 0.5, (double)right - 0.5, (double)bottom - 0.5, 1.0, ColorUtil.getColor(0, 0, 0, 0), Color.WHITE.getRGB());
        RenderUtil.drawRectBordered((double)left - 0.5, (double)top - 0.5, (double)right + 0.5, (double)bottom + 0.5, 1.0, ColorUtil.getColor(0, 0), ColorUtil.getColor(0));
        RenderUtil.drawRectBordered((double)left + 1.5, (double)top + 1.5, (double)right - 1.5, (double)bottom - 1.5, 1.0, ColorUtil.getColor(0, 0), ColorUtil.getColor(0));
    }

    private void drawArmor(EntityLivingBase entityLivingBase, float top, float right, float bottom) {
        float height = bottom + 1.0f - top;
        float currentArmor = entityLivingBase.getTotalArmorValue();
        float armorPercent = currentArmor / 20.0f;
        RenderUtil.drawESPRect(right + 2.0f + 1.0f + 2.0f, top - 2.0f, right + 1.0f - 1.0f + 2.0f, bottom + 1.0f, new Color(25, 25, 25, 150).getRGB());
        RenderUtil.drawESPRect(right + 3.0f + 2.0f, top + height * (1.0f - armorPercent) - 1.0f, right + 1.0f + 2.0f, bottom, new Color(78, 206, 229).getRGB());
        RenderUtil.drawESPRect(right + 3.0f + 2.0f + 1.0f, bottom + 1.0f, right + 3.0f + 2.0f, top - 2.0f, new Color(0, 0, 0, 255).getRGB());
        RenderUtil.drawESPRect(right + 1.0f + 2.0f, bottom + 1.0f, right + 1.0f + 2.0f - 1.0f, top - 2.0f, new Color(0, 0, 0, 255).getRGB());
        RenderUtil.drawESPRect(right + 1.0f + 2.0f, top - 1.0f, right + 3.0f + 2.0f, top - 2.0f, new Color(0, 0, 0, 255).getRGB());
        RenderUtil.drawESPRect(right + 1.0f + 2.0f, bottom + 1.0f, right + 3.0f + 2.0f, bottom, new Color(0, 0, 0, 255).getRGB());
    }

    private void drawHealth(EntityLivingBase entityLivingBase, float left, float top, float bottom) {
        float height = bottom + 1.0f - top;
        float currentHealth = entityLivingBase.getHealth();
        float maxHealth = entityLivingBase.getMaxHealth();
        float healthPercent = currentHealth / maxHealth;
        String healthStr = "§f" + this.decimalFormat.format(currentHealth) + "§c❤";
        float bottom2 = top + height * (1.0f - healthPercent) - 1.0f;
        float health = entityLivingBase.getHealth();
        float[] fractions = new float[]{0.0f, 0.5f, 1.0f};
        Color[] colors = new Color[]{Color.RED, Color.YELLOW, Color.GREEN};
        float progress = health / entityLivingBase.getMaxHealth();
        Color customColor = health >= 0.0f ? ColorUtil.blendColors(fractions, colors, progress).brighter() : Color.RED;
        mc.fontRendererObj.drawStringWithShadow(healthStr, left - 3.0f - 2.0f - (float)mc.fontRendererObj.getStringWidth(healthStr), bottom2, -1);
        RenderUtil.drawESPRect(left - 3.0f - 2.0f, bottom, left - 1.0f - 2.0f, top - 1.0f, new Color(25, 25, 25, 150).getRGB());
        RenderUtil.drawESPRect(left - 3.0f - 2.0f, bottom, left - 1.0f - 2.0f, bottom2, customColor.getRGB());
        RenderUtil.drawESPRect(left - 3.0f - 2.0f, bottom + 1.0f, left - 3.0f - 2.0f - 1.0f, top - 2.0f, new Color(0, 0, 0, 255).getRGB());
        RenderUtil.drawESPRect(left - 1.0f - 2.0f + 1.0f, bottom + 1.0f, left - 1.0f - 2.0f, top - 2.0f, new Color(0, 0, 0, 255).getRGB());
        RenderUtil.drawESPRect(left - 3.0f - 2.0f, top - 1.0f, left - 1.0f - 2.0f, top - 2.0f, new Color(0, 0, 0, 255).getRGB());
        RenderUtil.drawESPRect(left - 3.0f - 2.0f, bottom + 1.0f, left - 1.0f - 2.0f, bottom, new Color(0, 0, 0, 255).getRGB());
    }

    private static Vec3 WorldToScreen(Vec3 position) {
        FloatBuffer screenPositions = BufferUtils.createFloatBuffer(3);
        boolean result = GLU.gluProject((float)position.xCoord, (float)position.yCoord, (float)position.zCoord, modelView, projection, viewport, screenPositions);
        if (result) {
            return new Vec3(screenPositions.get(0), (float) Display.getHeight() - screenPositions.get(1), screenPositions.get(2));
        }
        return null;
    }

    public void updatePositions(Entity entity) {
        this.positions.clear();
        Vec3 position = ESP.getEntityRenderPosition(entity);
        AxisAlignedBB axisAlignedBB = getAxisAlignedBB(entity, position);
        this.positions.add(new Vec3(axisAlignedBB.minX, axisAlignedBB.minY, axisAlignedBB.minZ));
        this.positions.add(new Vec3(axisAlignedBB.minX, axisAlignedBB.minY, axisAlignedBB.maxZ));
        this.positions.add(new Vec3(axisAlignedBB.minX, axisAlignedBB.maxY, axisAlignedBB.minZ));
        this.positions.add(new Vec3(axisAlignedBB.minX, axisAlignedBB.maxY, axisAlignedBB.maxZ));
        this.positions.add(new Vec3(axisAlignedBB.maxX, axisAlignedBB.minY, axisAlignedBB.minZ));
        this.positions.add(new Vec3(axisAlignedBB.maxX, axisAlignedBB.minY, axisAlignedBB.maxZ));
        this.positions.add(new Vec3(axisAlignedBB.maxX, axisAlignedBB.maxY, axisAlignedBB.minZ));
        this.positions.add(new Vec3(axisAlignedBB.maxX, axisAlignedBB.maxY, axisAlignedBB.maxZ));
    }

    private AxisAlignedBB getAxisAlignedBB(Entity entity, Vec3 position) {
        double x = position.xCoord - entity.posX;
        double y = position.yCoord - entity.posY;
        double z = position.zCoord - entity.posZ;
        double height = entity instanceof EntityItem ? 0.5 : (double) entity.height + 0.1;
        double width = entity instanceof EntityItem ? 0.25 : this.width2d.getValue();
        return new AxisAlignedBB(entity.posX - width + x, entity.posY + y, entity.posZ - width + z, entity.posX + width + x, entity.posY + height + y, entity.posZ + width + z);
    }

    private static Vec3 getEntityRenderPosition(Entity entity) {
        return new Vec3(ESP.getEntityRenderX(entity), ESP.getEntityRenderY(entity), ESP.getEntityRenderZ(entity));
    }

    private static double getEntityRenderX(Entity entity) {
        return entity.lastTickPosX + (entity.posX - entity.lastTickPosX) * (double)Minecraft.getMinecraft().timer.renderPartialTicks - RenderManager.getRenderPosX();
    }

    private static double getEntityRenderY(Entity entity) {
        return entity.lastTickPosY + (entity.posY - entity.lastTickPosY) * (double)Minecraft.getMinecraft().timer.renderPartialTicks - RenderManager.getRenderPosY();
    }

    private static double getEntityRenderZ(Entity entity) {
        return entity.lastTickPosZ + (entity.posZ - entity.lastTickPosZ) * (double)Minecraft.getMinecraft().timer.renderPartialTicks - RenderManager.getRenderPosZ();
    }

    private boolean notValid(Entity entity) {
        if (entity == mc.thePlayer && mc.gameSettings.thirdPersonView == 0) {
            return true;
        }
        if (entity.isInvisible()) {
            return true;
        }
        if (entity instanceof EntityArmorStand) {
            return true;
        }
        return !(entity instanceof EntityPlayer);
    }

    private static void updateView() {
        GL11.glGetFloat(2982, modelView);
        GL11.glGetFloat(2983, projection);
        GL11.glGetInteger(2978, viewport);
    }
}
