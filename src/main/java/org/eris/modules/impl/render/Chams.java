package org.eris.modules.impl.render;

import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.util.BlockPos;
import org.eris.event.annotations.EventTarget;
import org.eris.event.impl.events.EventRenderChest;
import org.eris.event.impl.events.EventRenderLivingEntity;
import org.eris.event.impl.events.EventWorldChange;
import org.eris.modules.Category;
import org.eris.modules.Module;
import org.eris.modules.value.impl.BoolValue;
import org.eris.modules.value.impl.ColorValue;
import org.eris.modules.value.impl.ModeValue;
import org.eris.utils.render.ColorUtil;
import org.eris.utils.render.RenderUtil;
import org.lwjgl.opengl.GL11;

import java.awt.*;
import java.util.HashSet;
import java.util.Set;

public class Chams extends Module {
    private final BoolValue entities = new BoolValue("Entities", false);
    private final BoolValue players = new BoolValue("Players", true);
    private final BoolValue animals = new BoolValue("Animals", true);
    private final BoolValue mobs = new BoolValue("Mobs", true);
    private final BoolValue lighting = new BoolValue("Lighting", true);
    private final BoolValue onlyBehindWalls = new BoolValue("Only behind walls", false);
    private final BoolValue chests = new BoolValue("Chests", false);
    private final ModeValue chestColor = new ModeValue("Chest Color Mode", new String[]{"Sync", "Custom", "Smart"}, "Smart", chests::getValue);
    private final ModeValue wallColorMode = new ModeValue("Not Visible", new String[]{"Sync", "Opposite", "Custom", "Team"}, "Sync");
    private final ColorValue wallColor = new ColorValue("Not Visible Color", Color.RED.getRGB(), () -> wallColorMode.is("Custom"));
    private final ModeValue visibleColorMode = new ModeValue("Visible", new String[]{"Sync", "Custom", "Team"}, "Sync");
    private final ColorValue visibleColor = new ColorValue("Visible Color", Color.BLUE.getRGB(), () -> visibleColorMode.is("Custom"));
    private final Set<BlockPos> openedChests = new HashSet<>();

    public Chams() {
        super("Chams", Category.Render);
    }

    @EventTarget
    public void onRenderChest(EventRenderChest event) {
        if (chests.getValue()) {

            Color color = switch (chestColor.getValue()) {
                case "Sync" -> HUD.mainColor.getColor();
                case "Custom" -> this.visibleColor.getColor();
                case "Smart" -> getBlockColor(event.getEntity(), event.getPartialTicks());
                default -> Color.WHITE;
            };

            this.openedChests.removeIf(pos -> !(mc.theWorld.getTileEntity(pos) instanceof TileEntityChest));

            GL11.glPushMatrix();
            GL11.glDisable(GL11.GL_DEPTH_TEST);
            GL11.glDepthMask(false);
            GL11.glDisable(GL11.GL_TEXTURE_2D);

            if (!lighting.getValue()) {
                GL11.glDisable(GL11.GL_LIGHTING);
            }

            RenderUtil.color(color);

            event.drawChest();

            GL11.glDepthMask(true);
            GL11.glEnable(GL11.GL_DEPTH_TEST);

            RenderUtil.resetColor();

            if (!lighting.getValue()) {
                GL11.glDisable(GL11.GL_LIGHTING);
            }

            RenderUtil.color(color);
            event.drawChest();
            event.cancelEvent();

            GL11.glEnable(GL11.GL_LIGHTING);
            GL11.glEnable(GL11.GL_TEXTURE_2D);
            GL11.glPopMatrix();
        }
    }

    @EventTarget
    public void onRenderLivingEntity(EventRenderLivingEntity event) {
        if (!isValidEntity(event.entity())) return;

        if (event.state() == EventRenderLivingEntity.EventState.PRE) {
            Color behindWallsColor = switch (wallColorMode.getValue()) {
                case "Sync" -> HUD.secondColor.getColor();
                case "Opposite" -> ColorUtil.getOppositeColor(HUD.mainColor.getColor());
                case "Custom" -> wallColor.getColor();
                case "Team" -> getTeamColor(event.entity());
                default -> Color.WHITE;
            };

            GL11.glPushMatrix();
            GL11.glEnable(GL11.GL_POLYGON_OFFSET_LINE);
            GL11.glPolygonOffset(1.0F, 1000000.0F);

            GL11.glDisable(GL11.GL_TEXTURE_2D);
            GL11.glBlendFunc(770, 771);

            if (!lighting.getValue()) {
                GL11.glDisable(GL11.GL_LIGHTING);
            }

            RenderUtil.color(behindWallsColor);

            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);

            GL11.glDisable(GL11.GL_DEPTH_TEST);
            GL11.glEnable(GL11.GL_LIGHTING);
            GL11.glDepthMask(false);
        } else {
            GL11.glEnable(GL11.GL_DEPTH_TEST);
            GL11.glDepthMask(true);

            Color visibleColor = switch (visibleColorMode.getValue()) {
                case "Sync" -> HUD.mainColor.getColor();
                case "Custom" -> this.visibleColor.getColor();
                default -> Color.WHITE;
            };

            if (onlyBehindWalls.getValue()) {
                GL11.glDisable(GL11.GL_BLEND);
                GL11.glEnable(GL11.GL_TEXTURE_2D);
                GL11.glEnable(GL11.GL_LIGHTING);
                GL11.glColor4f(1, 1, 1, 1);
            } else {
                if (!lighting.getValue()) {
                    GL11.glDisable(GL11.GL_LIGHTING);
                }
                RenderUtil.color(visibleColor);
            }

            event.drawModel();

            GL11.glEnable(GL11.GL_TEXTURE_2D);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GL11.glDisable(GL11.GL_BLEND);
            GL11.glEnable(GL11.GL_LIGHTING);

            GL11.glPolygonOffset(1.0f, -1000000.0f);
            GL11.glDisable(GL11.GL_POLYGON_OFFSET_LINE);
            GL11.glPopMatrix();
        }
    }

    @EventTarget
    public void onWorldChange(EventWorldChange event) {
        this.openedChests.clear();
    }

    @Override
    public void onDisable() {
        this.openedChests.clear();
    }

    private Color getBlockColor(TileEntityChest chest, float partialTicks) {
        BlockPos pos = chest.getPos();

        float openness = chest.prevLidAngle + (chest.lidAngle - chest.prevLidAngle) * partialTicks;

        if (openness > 0) {
            openedChests.add(pos);
        }

        return openedChests.contains(pos) ? new Color(255, 0, 80) : new Color(80, 255, 0);
    }

    private Color getTeamColor(Entity entity) {
        if (entity instanceof EntityPlayer) {
            String text = entity.getDisplayName().getFormattedText();
            for (int i = 0; i < text.length(); i++) {
                if ((text.charAt(i) == (char) 0x00A7) && (i + 1 < text.length())) {
                    char oneMore = Character.toLowerCase(text.charAt(i + 1));
                    int colorCode = "0123456789abcdefklmnorg".indexOf(oneMore);
                    if (colorCode < 16) {
                        return new Color(mc.fontRendererObj.colorCode[colorCode]);
                    }
                }
            }
        }
        return Color.WHITE;
    }

    public boolean isValidEntity(Entity entity) {
        return entities.getValue() && (players.getValue() && entity instanceof EntityPlayer || animals.getValue() && entity instanceof EntityAnimal || mobs.getValue() && entity instanceof EntityMob);
    }
}
