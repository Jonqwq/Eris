package org.eris.ui.hud.impl;

import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.inventory.Slot;
import org.eris.modules.value.impl.ModeValue;
import org.eris.ui.hud.HUD;
import org.eris.utils.fontRender.FontManager;
import org.eris.utils.render.RenderUtil;
import org.eris.utils.render.RoundedUtil;
import org.lwjgl.opengl.GL11;

import java.awt.*;

public class Inventory extends HUD {
    public ModeValue invMode = new ModeValue("Inventory Mode", new String[]{"Eris", "Xylitol", "Simple"}, "Eris");

    public Inventory() {
        super(174, 80, "Inventory");
    }

    @Override
    public void drawHUD(int xPos, int yPos, float partialTicks) {
        boolean hasStacks = false;

        switch (invMode.getValue()) {
            case "Eris" -> {
                RenderUtil.addBlur(() -> RoundedUtil.drawRoundedRect(xPos, yPos, width - 4, height, 15f, Color.WHITE));
                RenderUtil.addBloom(() -> RoundedUtil.drawRoundedRect(xPos, yPos, width - 4, height, 15f, new Color(255, 255, 255, 150)));
                RoundedUtil.drawRoundedRect(xPos, yPos, width - 4, height, 15f, new Color(200, 200, 200, 64));

                FontManager.greycliffCFBold20.drawString("Inventory", xPos + 7f, yPos + 6f, new Color(255, 255, 255, 200).getRGB());

                if (!(mc.currentScreen instanceof GuiInventory)) {
                    for (int i = 9; i < mc.thePlayer.inventoryContainer.inventorySlots.size() - 9; ++i) {
                        GL11.glPushMatrix();
                        GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);

                        if (mc.theWorld != null) {
                            RenderHelper.enableGUIStandardItemLighting();
                        }

                        GlStateManager.pushMatrix();
                        GlStateManager.disableAlpha();
                        GlStateManager.clear(256);
                        Slot slot = mc.thePlayer.inventoryContainer.inventorySlots.get(i);
                        int x = slot.xDisplayPosition;
                        int y = slot.yDisplayPosition;
                        mc.getRenderItem().renderItemAndEffectIntoGUI(slot.getStack(), xPos + x - 4, yPos + y - 66);
                        mc.getRenderItem().renderItemOverlayIntoGUI(mc.fontRendererObj, slot.getStack(), xPos + x - 4, yPos + y - 66, null);
                        GlStateManager.disableBlend();
                        GlStateManager.scale(0.5d, 0.5d, 0.5d);
                        GlStateManager.disableDepth();
                        GlStateManager.disableLighting();
                        GlStateManager.enableDepth();
                        GlStateManager.scale(2.0f, 2.0f, 2.0f);
                        GlStateManager.enableAlpha();
                        GlStateManager.popMatrix();
                        GL11.glPopMatrix();

                        if (!slot.getHasStack()) {
                            RoundedUtil.drawRoundedRect(xPos + x - 2, yPos + y - 65, 14, 14, 5f, new Color(200, 200, 200, 64));
                        }
                    }
                }
            }

            case "Simple" -> {
                RenderUtil.addBlur(() -> RenderUtil.drawRectWH(xPos, yPos, width, height, -1));
                RenderUtil.addBloom(() -> RenderUtil.drawRectWH(xPos, yPos, width, height, Color.BLACK.getRGB()));
                RenderUtil.drawRectWH(xPos, yPos, width, height, new Color(0, 0, 0, 76).getRGB());
                RenderUtil.drawRectWH(xPos, yPos + 5, 0.8, 8, org.eris.modules.impl.render.HUD.color(1).getRGB());
                FontManager.material18.drawStringDynamic("\uED97", xPos + 6, yPos + 7.7, 1, 6);
                FontManager.museoSans20.drawStringDynamic("Inventory", xPos + 20, yPos + 6.7, 1, 6);

                if (!(mc.currentScreen instanceof GuiInventory)) {
                    for (int i = 9; i < mc.thePlayer.inventoryContainer.inventorySlots.size() - 9; ++i) {
                        GL11.glPushMatrix();
                        GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);

                        if (mc.theWorld != null) {
                            RenderHelper.enableGUIStandardItemLighting();
                        }

                        GlStateManager.pushMatrix();
                        GlStateManager.disableAlpha();
                        GlStateManager.clear(256);
                        Slot slot = mc.thePlayer.inventoryContainer.inventorySlots.get(i);
                        if (slot.getHasStack()) hasStacks = true;
                        int x = slot.xDisplayPosition;
                        int y = slot.yDisplayPosition;
                        mc.getRenderItem().renderItemAndEffectIntoGUI(slot.getStack(), xPos + x - 4, yPos + y - 66);
                        mc.getRenderItem().renderItemOverlayIntoGUI(mc.fontRendererObj, slot.getStack(), xPos + x - 4, yPos + y - 66, null);
                        GlStateManager.disableBlend();
                        GlStateManager.scale(0.5d, 0.5d, 0.5d);
                        GlStateManager.disableDepth();
                        GlStateManager.disableLighting();
                        GlStateManager.enableDepth();
                        GlStateManager.scale(2.0f, 2.0f, 2.0f);
                        GlStateManager.enableAlpha();
                        GlStateManager.popMatrix();
                        GL11.glPopMatrix();
                    }
                }

                if (!hasStacks) {
                    FontManager.axiforma20.drawString("Empty.", xPos + (float) width / 2 - (float) FontManager.axiforma20.getStringWidth("Empty") / 2 - 2, yPos + (float) height / 2 - 4, new Color(255, 255, 255, 160).getRGB());
                }
            }

            case "Xylitol" -> {
                GlStateManager.pushMatrix();
                float realY = yPos + 6f;

                RenderUtil.addBlur(() -> RenderUtil.drawRectWH(xPos, yPos + 1f, getWidth(), getHeight(), new Color(0, 0, 0, 255).getRGB()));
                RenderUtil.addBloom(() -> RenderUtil.drawRectWH(xPos, yPos + 1f, getWidth(), getHeight(), new Color(0, 0, 0, 255).getRGB()));
                RenderUtil.drawRectWH(xPos, yPos, getWidth(), 1f, org.eris.modules.impl.render.HUD.color(1).getRGB());
                RenderUtil.drawRectWH(xPos, yPos + 1f, getWidth(), getHeight(), new Color(0, 0, 0, 100).getRGB());

                FontManager.greycliffCFBold20.drawStringDynamic("Inventory", xPos + 6f, realY, 1, 6);

                RenderHelper.enableGUIStandardItemLighting();
                GlStateManager.enableDepth();

                for (int i = 9; i < mc.thePlayer.inventoryContainer.inventorySlots.size() - 9; ++i) {
                    Slot slot = mc.thePlayer.inventoryContainer.inventorySlots.get(i);
                    if (slot.getHasStack()) hasStacks = true;
                    int x = slot.xDisplayPosition;
                    int y = slot.yDisplayPosition;
                    mc.getRenderItem().renderItemAndEffectIntoGUI(slot.getStack(), xPos + 2 + x - 4, y + y - 70);
                    mc.getRenderItem().renderItemOverlayIntoGUI(mc.fontRendererObj, slot.getStack(), xPos + 2 + x - 4, y + y - 70, null);
                }

                RenderHelper.disableStandardItemLighting();
                GlStateManager.disableDepth();
                GlStateManager.popMatrix();

                if (!hasStacks) {
                    FontManager.axiforma20.drawString("Empty.", xPos + (float) width / 2 - (float) FontManager.axiforma20.getStringWidth("Empty") / 2, realY + (float) height / 2 - 5, Color.WHITE.getRGB());
                }
            }
        }
    }
}
