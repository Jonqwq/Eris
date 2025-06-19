package org.eris.ui.hud.impl;

import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ResourceLocation;
import org.eris.modules.value.impl.ModeValue;
import org.eris.ui.hud.HUD;
import org.eris.utils.fontRender.FontManager;
import org.eris.utils.render.ColorUtil;
import org.eris.utils.render.RenderUtil;
import org.eris.utils.render.RoundedUtil;
import org.eris.utils.render.animation.Direction;
import org.eris.utils.render.animation.impl.ContinualAnimation;
import org.eris.utils.render.animation.impl.EaseBackIn;

import java.awt.*;
import java.util.List;
import java.util.*;

public class Effects extends HUD {
    public final ModeValue potionMode = new ModeValue("Mode", new String[]{"Eris", "Alaska", "Xylitol", "Simple"}, "Eris");
    private final Map<Integer, Integer> potionMaxDurations = new HashMap<>();
    private final ContinualAnimation widthAnimation = new ContinualAnimation();
    private final ContinualAnimation heightAnimation = new ContinualAnimation();
    private final EaseBackIn animation = new EaseBackIn(500, 1.0, 1.3f);
    private int maxString = 0;

    public Effects() {
        super(150, 100, "Effects");
    }

    @Override
    public void drawHUD(int x, int y, float partialTicks) {
        final List<PotionEffect> effects = mc.thePlayer.getActivePotionEffects().stream().toList();
        final Color color = org.eris.modules.impl.render.HUD.color(1);
        final Color color4 = org.eris.modules.impl.render.HUD.color(4);
        final Color color8 = org.eris.modules.impl.render.HUD.color(8);
        final Color color16 = org.eris.modules.impl.render.HUD.color(16);
        final Color bgColor = new Color(0, 0, 0, 76);
        final ArrayList<Integer> needRemove = new ArrayList<>();
        int offsetX = 21;
        int offsetY = 14;
        int yAddition = 16;

        for (Map.Entry<Integer, Integer> entry : this.potionMaxDurations.entrySet()) {
            if (mc.thePlayer.getActivePotionEffect(Potion.potionTypes[entry.getKey()]) != null) continue;
            needRemove.add(entry.getKey());
        }

        for (int id : needRemove) {
            this.potionMaxDurations.remove(id);
        }

        for (PotionEffect effect : effects) {
            if (this.potionMaxDurations.containsKey(effect.getPotionID()) && this.potionMaxDurations.get(effect.getPotionID()) >= effect.getDuration()) {
                continue;
            }
            this.potionMaxDurations.put(effect.getPotionID(), effect.getDuration());
        }

        float width;
        float height;

        if (mc.currentScreen instanceof GuiChat && effects.isEmpty()) {
            animation.setDirection(Direction.FORWARDS);
            mc.thePlayer.addPotionEffect(new PotionEffect(Potion.example.getId(), -1, -1));
        } else if (!(mc.currentScreen instanceof GuiChat)) {
            animation.setDirection(Direction.BACKWARDS);
            mc.thePlayer.removePotionEffect(Potion.example.getId());
        }

        switch (potionMode.getValue()) {
            case "Eris" -> {
                if (!effects.isEmpty()) {
                    int addY = 0;
                    for (PotionEffect potionEffect : effects) {
                        final Potion potion = Potion.potionTypes[potionEffect.getPotionID()];
                        final String text = this.get(potionEffect, false) + "  " + Potion.getDurationString(potionEffect);
                        float f = (float) potionEffect.getDuration() / (float) this.potionMaxDurations.get(potionEffect.getPotionID());
                        double translateX = (FontManager.axiforma18.getStringWidth(text) + 55 + x) * potionEffect.animation.getOutput() - (FontManager.axiforma18.getStringWidth(text) + 55 + x);
                        int finalY = addY;

                        if (potionEffect.getDuration() < 12 && potionEffect.getDuration() >= 0) {
                            potionEffect.animation.setDirection(Direction.BACKWARDS);
                        } else {
                            potionEffect.animation.setDirection(Direction.FORWARDS);
                        }

                        RenderUtil.addBlur(() -> {
                            GlStateManager.pushMatrix();
                            GlStateManager.translate(translateX, 0.0, 0.0);
                            RoundedUtil.drawRoundedRect(x + 1, y + finalY + 1, 28, 28, 13.5f, Color.WHITE);
                            RoundedUtil.drawRoundedRect(x + 33, y + finalY + 7.5f, FontManager.axiforma18.getStringWidth(text) + 20, 15f, 6.5f, Color.WHITE);
                            GlStateManager.popMatrix();
                        });

                        RenderUtil.addBloom(() -> {
                            GlStateManager.pushMatrix();
                            GlStateManager.translate(translateX, 0.0, 0.0);
                            RoundedUtil.drawRoundedRect(x + 1, y + finalY + 1, 28, 28, 13.5f, new Color(255, 255, 255, 150));
                            RoundedUtil.drawRoundedRect(x + 33, y + finalY + 7.5f, FontManager.axiforma18.getStringWidth(text) + 20, 15f, 6.5f, new Color(255, 255, 255, 150));
                            GlStateManager.popMatrix();
                        });

                        GlStateManager.pushMatrix();
                        GlStateManager.translate(translateX, 0.0, 0.0);

                        {
                            RoundedUtil.drawRoundedRect(x + 1, y + finalY + 1, 28, 28, 13.5f, new Color(200, 200, 200, 64));
                            RoundedUtil.drawRoundedRect(x + 4.2f, y + finalY + 14, 1.5f, 1.5f, 0.25f, new Color(255, 255, 255));

                            RoundedUtil.drawRoundedRect(x + 33, y + finalY + 7.5f, FontManager.axiforma18.getStringWidth(text) + 20, 15f, 6.5f, new Color(200, 200, 200, 64));

                            if (potion.hasStatusIcon()) {
                                RenderUtil.drawImage(new ResourceLocation("client/images/potions/" + potionEffect.getPotionID() + ".png"), x + 10f, y + finalY + 10f, 10.0, 10.0, new Color(Potion.potionTypes[potionEffect.getPotionID()].getLiquidColor()).getRGB());
                            }

                            RenderUtil.drawCircle(x + 15, y + finalY + 15, 10, 2, -180,  f * 360 - 180, Color.WHITE);
                            //RoundedUtil.drawCircle((float) x, y + finalY, 20, f, false, 1f, 1f, new Color(255, 255, 255, 200));

                            FontManager.axiforma14.drawString(intToRomanByGreedy(potionEffect.getAmplifier() + 1), x + 18, y + finalY + 17, new Color(255, 255, 255, 200).getRGB());
                            FontManager.axiforma18.drawString(text, x + 42, y + finalY + 12, new Color(255, 255, 255, 200).getRGB());
                        }

                        GlStateManager.popMatrix();
                        addY += (int) (35 * potionEffect.animation.getOutput());
                    }
                }
            }

            case "Simple" -> {
                width = 72;
                height = effects.size() * 14 + 20;
                this.widthAnimation.animate(width + offsetX + 18, 70);
                this.heightAnimation.animate(height, 70);
                setWidth((int) widthAnimation.getOutput());
                setHeight((int) heightAnimation.getOutput());

                if (!effects.isEmpty()) {
                    int finalI = yAddition;
                    RenderUtil.addBlur(() -> RenderUtil.drawRectWH(x, y, (int) this.widthAnimation.getOutput(), heightAnimation.getOutput() + finalI - 8f, -1));
                    RenderUtil.addBloom(() -> RenderUtil.drawRectWH(x, y, (int) this.widthAnimation.getOutput(), heightAnimation.getOutput() + finalI - 8f, Color.BLACK.getRGB()));

                    RenderUtil.drawRectWH(x, y, (int) this.widthAnimation.getOutput(), heightAnimation.getOutput() + yAddition - 8f, bgColor.getRGB());
                    RenderUtil.drawRectWH(x, y + 5.6, 0.8, 8, color.getRGB());
                    FontManager.material18.drawStringDynamic("\uEB17", x + 6, y + 8, 1, 6);
                    FontManager.museoSans20.drawStringDynamic("Effects", x + 20, y + 7, 1, 6);

                    for (PotionEffect potionEffect : effects) {
                        int potionID = potionEffect.getPotionID();
                        Integer maxDuration = potionMaxDurations.get(potionID);

                        if (maxDuration == null || maxDuration < potionEffect.getDuration()) {
                            potionMaxDurations.put(potionID, potionEffect.getDuration());
                        }

                        FontManager.axiforma18.drawString(this.get(potionEffect), x + 8, y + yAddition - offsetY + 23, -1);
                        FontManager.axiforma18.drawString(Potion.getDurationString(potionEffect), x + width + 16, y + yAddition - offsetY + 23, new Color(255, 255, 255, 160).getRGB());
                        yAddition = yAddition + 14;
                    }
                }

                if (mc.currentScreen instanceof GuiChat && effects.isEmpty()) {
                    setWidth(100);
                    setHeight(30);
                } else {
                    setWidth((int) widthAnimation.getOutput());
                    setHeight((int) heightAnimation.getOutput());
                }
            }

            case "Alaska" -> {
                final Color opacity = ColorUtil.applyOpacity(color, 0.25f);

                RenderUtil.scaleStart(x + 50, y + 15, (float) animation.getOutput());
                RenderUtil.scaleEnd();
                width = Math.max(90, effects.isEmpty() ? 0 : FontManager.axiforma18.getStringWidth(get(effects.get(effects.size() - 1)) + 25));
                height = effects.size() * 25f;

                widthAnimation.animate(width, 50);
                heightAnimation.animate(height, 50);

                if (!effects.isEmpty()) {
                    RenderUtil.addBlur(() -> {
                        RoundedUtil.drawIsoscelesTrapezoid(x + 14, y , FontManager.greycliffCFBold22.getStringWidth("Effects") + 45f, 17f, 8f, Color.BLACK);
                        RenderUtil.drawRectWH(x + 1f, y + 19f, this.widthAnimation.getOutput(), this.heightAnimation.getOutput(), Color.BLACK.getRGB());
                    });

                    RenderUtil.addBloom(() -> {
                        RoundedUtil.drawGradientRightTrapezoid(x + 1f, y, 59f + FontManager.greycliffCFBold22.getStringWidth("Effects"), 17f, 8f, false, color, color4, color8, color16);
                        RenderUtil.drawRectWH(x + 1f, y + 19f, this.widthAnimation.getOutput(), this.heightAnimation.getOutput(), color.getRGB());
                    });

                    RoundedUtil.drawGradientRightTrapezoid(x + 1f, y, 14f, 17f, 8f, true, color, color4, color8, color16);
                    RoundedUtil.drawIsoscelesTrapezoid(x + 14, y , FontManager.greycliffCFBold22.getStringWidth("Effects") + 45f, 17f, 8f, opacity);
                    RoundedUtil.drawParallelogram(FontManager.greycliffCFBold22.getStringWidth("Effects") + x + 67f, y, 1.5f, 17f, -8f, color);
                    RenderUtil.drawRectWH(x + 1f, y + 19f, this.widthAnimation.getOutput(), this.heightAnimation.getOutput(), opacity.getRGB());

                    FontManager.material18.drawString("\uEB17", x + 5f, y + 7f, Color.WHITE.getRGB());
                    FontManager.greycliffCFBold22.drawStringDynamic("Effects", x + 41, y + 4, 1, 6);

                    for (PotionEffect potionEffect : effects) {
                        Potion potion = Potion.potionTypes[potionEffect.getPotionID()];

                        if (potion.hasStatusIcon()) {
                            RenderUtil.drawImage(new ResourceLocation("client/images/potions/" + potionEffect.getPotionID() + ".png"), x + offsetX - 15, y + yAddition - offsetY + 20, 10.0, 10.0, new Color(Potion.potionTypes[potionEffect.getPotionID()].getLiquidColor()).getRGB());
                        }

                        String potionName = this.get(potionEffect);
                        FontManager.axiforma18.drawString(potionName, (float) (x + offsetX) - 2.0f, y + yAddition - offsetY + 22, -1);
                        RoundedUtil.drawGradientRightTrapezoid(x + 6, y + yAddition - offsetY + 34, (float) potionEffect.getDuration() / ((float) this.potionMaxDurations.get(potionEffect.getPotionID())) * (this.widthAnimation.getOutput() - 12.0f), 2.0f, 2.0f, 1f, false, color, color4, color8, color16);
                        yAddition += 24;
                    }
                }
            }

            case "Xylitol" -> {
                RenderUtil.scaleStart(x + 50, y + 15, (float) animation.getOutput());
                RenderUtil.scaleEnd();
                width = !effects.isEmpty() ? Math.max(50 + FontManager.tahoma16.getStringWidth(get(effects.get(effects.size() - 1))), 60 + FontManager.tahoma16.getStringWidth(get(effects.get(effects.size() - 1)))) : 0;
                height = effects.size() * 25;

                widthAnimation.animate(width, 50);
                heightAnimation.animate(height, 50);

                if (!effects.isEmpty()) {
                    RenderUtil.addBlur(() -> RenderUtil.drawRectWH(x, y + 1, this.widthAnimation.getOutput(), 17.0 + this.heightAnimation.getOutput(), new Color(0, 0, 0, 255).getRGB()));
                    RenderUtil.addBloom(() -> RenderUtil.drawRectWH(x, y + 1, this.widthAnimation.getOutput(), 17.0 + this.heightAnimation.getOutput(), new Color(0, 0, 0, 255).getRGB()));
                    RenderUtil.drawRectWH(x, y, this.widthAnimation.getOutput(), 1.0, color.getRGB());
                    RenderUtil.drawRectWH(x, y + 1, this.widthAnimation.getOutput(), 17.0 + this.heightAnimation.getOutput(), bgColor.getRGB());
                    FontManager.greycliffCFBold20.drawStringDynamic("Potion", (float) x + 6.0f, y + 6, 1, 6);
                    RenderUtil.startGlScissor(x, y + 18, (int) this.widthAnimation.getOutput(), (int) this.heightAnimation.getOutput());

                    for (PotionEffect potionEffect : effects) {
                        Potion potion = Potion.potionTypes[potionEffect.getPotionID()];

                        if (potion.hasStatusIcon()) {
                            RenderUtil.drawImage(new ResourceLocation("client/images/potions/" + potionEffect.getPotionID() + ".png"), x + offsetX - 15, y + yAddition - offsetY + 20, 10.0, 10.0, new Color(Potion.potionTypes[potionEffect.getPotionID()].getLiquidColor()).getRGB());
                        }

                        String potionName = this.get(potionEffect);
                        FontManager.tahoma18.drawString(potionName, (float) (x + offsetX) - 2.0f, y + yAddition - offsetY + 22, -1);
                        RoundedUtil.drawGradientHorizontal(x + 6, y + yAddition - offsetY + 34, (float) potionEffect.getDuration() / ((float) this.potionMaxDurations.get(potionEffect.getPotionID())) * (this.widthAnimation.getOutput() - 12.0f), 2.0f, 1.5f, color, color4);
                        yAddition += 24;

                        if (this.maxString >= mc.fontRendererObj.getStringWidth(potionName)) {
                            continue;
                        }

                        this.maxString = mc.fontRendererObj.getStringWidth(potionName);
                    }

                    RenderUtil.stopGlScissor();
                } else {
                    maxString = 0;
                }
            }
        }
    }

    private String get(PotionEffect potionEffect) {
        return this.get(potionEffect, true);
    }

    private String get(PotionEffect potionEffect, boolean showSize) {
        Potion potion = Potion.potionTypes[potionEffect.getPotionID()];
        String s1 = I18n.format(potion.getName());
        if (showSize) s1 = s1 + " " + this.intToRomanByGreedy(potionEffect.getAmplifier() + 1);
        return s1;
    }

    private String intToRomanByGreedy(int num) {
        int[] values = new int[]{1000, 900, 500, 400, 100, 90, 50, 40, 10, 9, 5, 4, 1};
        String[] symbols = new String[]{"M", "CM", "D", "CD", "C", "XC", "L", "XL", "X", "IX", "V", "IV", "I"};
        StringBuilder stringBuilder = new StringBuilder();
        for (int i = 0; i < values.length && num >= 0; ++i) {
            while (values[i] <= num) {
                num -= values[i];
                stringBuilder.append(symbols[i]);
            }
        }
        return stringBuilder.toString();
    }
}
