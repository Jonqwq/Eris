package org.eris.ui.gui.clientMenu.dropDown;

import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import org.apache.commons.lang3.StringUtils;
import org.eris.Client;
import org.eris.modules.Category;
import org.eris.modules.Module;
import org.eris.modules.impl.render.HUD;
import org.eris.modules.value.Value;
import org.eris.modules.value.impl.*;
import org.eris.utils.MSTimer;
import org.eris.utils.fontRender.FontManager;
import org.eris.utils.msic.MinecraftInstance;
import org.eris.utils.msic.MouseUtils;
import org.eris.utils.render.HSBData;
import org.eris.utils.render.RenderUtil;
import org.eris.utils.render.RoundedUtil;
import org.eris.utils.render.StencilUtil;
import org.eris.utils.render.animation.AnimationUtil;
import org.eris.utils.render.animation.Direction;
import org.eris.utils.render.animation.impl.EaseBackIn;
import org.lwjgl.input.Mouse;

import java.awt.*;
import java.util.*;
import java.util.List;

public class PagePanel implements MinecraftInstance {
    private float lastScrollbarY, lastScrollbarHeight, scrollbarAlpha;
    protected float pageHeight = 300, maxPageHeight = 300;
    protected final EaseBackIn guiAnimation;
    private float dragWheel, prevDragWheel;
    private final GuiDropDownMenu parent;
    private final Category.Pages page;
    protected float renderX, renderY;
    protected boolean isDragging;
    protected float dragX, dragY;
    protected float pageX, pageY;
    private final MSTimer timer;

    public PagePanel(Category.Pages page, float pageX, float pageY, GuiDropDownMenu parent) {
        this.guiAnimation = new EaseBackIn(360, 1, 1.3f);
        this.page = page;
        this.pageX = pageX;
        this.pageY = pageY;
        this.parent = parent;
        this.timer = new MSTimer();
    }

    public void renderPage(int mouseX, int mouseY) {
        this.renderX = AnimationUtil.smooth(this.renderX, this.pageX, 0.2f);
        this.renderY = AnimationUtil.smooth(this.renderY, this.pageY, 0.2f);

        String head = StringUtils.left(this.page.name(), 1);
        String display = this.page.name().substring(1);
        String pageName = this.page.name().equals("HUD") ? "HUD" : head + display.toLowerCase();

        GlStateManager.pushMatrix();
        GlStateManager.translate(this.renderX + 60, this.renderY + this.pageHeight / 2, 0);
        GlStateManager.scale(guiAnimation.getOutput(), guiAnimation.getOutput(), guiAnimation.getOutput());
        GlStateManager.translate(-this.renderX - 60, -this.renderY - this.pageHeight / 2, 0);

        RenderUtil.addBlur(() -> {
            GlStateManager.pushMatrix();
            GlStateManager.translate(this.renderX + 60, this.renderY + this.pageHeight / 2, 0);
            GlStateManager.scale(guiAnimation.getOutput(), guiAnimation.getOutput(), guiAnimation.getOutput());
            GlStateManager.translate(-this.renderX - 60, -this.renderY - this.pageHeight / 2, 0);
            RoundedUtil.drawRoundedRect(this.renderX, this.renderY, 120, this.pageHeight, 15, this.getColor(new Color(200, 200, 200, 255)));
            GlStateManager.popMatrix();
        });

        RenderUtil.addBloom(() -> {
            GlStateManager.pushMatrix();
            GlStateManager.translate(this.renderX + 60, this.renderY + this.pageHeight / 2, 0);
            GlStateManager.scale(guiAnimation.getOutput(), guiAnimation.getOutput(), guiAnimation.getOutput());
            GlStateManager.translate(-this.renderX - 60, -this.renderY - this.pageHeight / 2, 0);
            RoundedUtil.drawRoundedRect(this.renderX, this.renderY, 120, this.pageHeight, 15, this.getColor(new Color(200, 200, 200, 255)));
            GlStateManager.popMatrix();
        });

        RoundedUtil.drawRoundedRect(this.renderX, this.renderY, 120, this.pageHeight, 15, this.getColor(new Color(200, 200, 200, 180)));
        FontManager.axiformaBold20.drawCenteredString(pageName, this.renderX + 58, this.renderY + 9, Color.DARK_GRAY.getRGB());

        if (page != Category.Pages.CONFIGS) {
            List<Module> modules = Client.instance.getModuleManager().getModsByPage(this.page);
            modules.sort(Comparator.comparing(Module::getName));

            this.dragWheel = AnimationUtil.smooth(this.dragWheel, this.prevDragWheel, 0.2f);
            float moduleY = this.renderY + this.dragWheel + 25;

            StencilUtil.initStencilToWrite();
            RoundedUtil.drawRoundedRect(this.renderX, this.renderY + 25, 120, 15, 0, Color.WHITE);
            RoundedUtil.drawRoundedRect(this.renderX, this.renderY + 25, 120, this.pageHeight - 25, 15, Color.WHITE);
            StencilUtil.readStencilBuffer();

            for (int i = 0; i < modules.size(); ++i) {
                Module module = modules.get(i);
                module.setAnimationAlpha((int) AnimationUtil.smooth(module.getAnimationAlpha(), module.isState() ? 220 : 0, 0.1f));
                module.setAnimationAlphaII((int) AnimationUtil.smooth(module.getAnimationAlphaII(), MouseUtils.isHovering(this.renderX, moduleY, 120, 22, mouseX, mouseY) ? 200 : 64, 0.1f));

                RenderUtil.drawRectWH(this.renderX, moduleY, 120, 22, this.getColor(new Color(128, 128, 128, module.getAnimationAlphaII())).getRGB());
                Color color = this.getColor(RenderUtil.reAlpha((HUD.color(i)), module.getAnimationAlpha()));

                RenderUtil.drawRectWH(this.renderX, moduleY, 120, 22, this.getColor(color).getRGB());
                FontManager.axiforma20.drawString(module.getName(), this.renderX + 8, moduleY + 7, this.getColor(module.isState() ? new Color(220, 220, 220, 200) : new Color(64, 64, 64, 200)).getRGB());

                float totalValueHeight = module.getTotalValueHeight(false);
                module.setValuesHeight(AnimationUtil.smooth(module.getValuesHeight(), totalValueHeight, 0.2f));
                RoundedUtil.drawRoundedRect(this.renderX + 1, moduleY + 23, 118, module.getValuesHeight() - 2, 4, this.getColor(new Color(0, 0, 0, 50)));

                RenderUtil.startGlScissor((int) this.renderX, (int) moduleY + 22, 120, (int) module.getValuesHeight());
                if ((module.isValuesVisible() || module.getValuesHeight() != 0) && !module.getValues().isEmpty()) {
                    float valuesY = moduleY + 25;

                    for (Value<?> value : module.getValues()) {
                        if (value.isHidden()) {
                            value.setAimHeight(0);
                            value.setAnimation(0);
                            if (value instanceof NumberValue nv) {
                                nv.setAnimatedLength(0);
                            } else if (value instanceof MultiNumberValue mnv) {
                                mnv.setAnimatedL(0);
                                mnv.setAnimatedR(0);
                            }
                        } else {
                            value.setAimHeight(value.getNormalHeight());
                        }

                        value.setHeight(AnimationUtil.smooth(value.getHeight(), value.getAimHeight(), 0.4f));

                        if (value.getHeight() == 0 && value.getAimHeight() == 0) {
                            continue;
                        }

                        if (value instanceof BoolValue bv) {
                            bv.setAnimation(AnimationUtil.smooth(bv.getAnimation() * 10, bv.getValue() ? 10 : 0, 0.2f) / 10);

                            if (!Mouse.isButtonDown(0) && bv.getMenuButtonSize().isForward() & bv.isCanChangValue()) {
                                bv.setValue(!bv.getValue());
                                bv.setCanChangValue(false);
                            } else if (!Mouse.isButtonDown(0) && bv.getMenuButtonSize().finished(Direction.FORWARDS)) {
                                bv.getMenuButtonSize().changeDirection();
                            }

                            float buttonSize = (float) (bv.getMenuButtonSize().getOutput() * 3);

                            FontManager.axiforma18.drawString(bv.getName(), this.renderX + 8, valuesY + 5, this.getColor(new Color((int) (90 + 110 * bv.getAnimation()), (int) (90 + 110 * bv.getAnimation()), (int) (90 + 110 * bv.getAnimation()), 240)).getRGB());

                            RoundedUtil.drawRoundedRect(this.renderX + 95, valuesY + 3, 19, 11, 5, this.getColor(Color.GRAY));
                            RoundedUtil.drawRoundedRect(this.renderX + 96, valuesY + 4, 17, 9, 4.5f, this.getColor(new Color(150, 150, 150, (int) (200 * (1 - bv.getAnimation())))));
                            RoundedUtil.drawRoundedRect(this.renderX + 96, valuesY + 4, 17, 9, 4.5f, this.getColor(RenderUtil.reAlpha((HUD.color(0)), (int) (200 * bv.getAnimation()))));
                            RoundedUtil.drawRoundedRect(this.renderX + 97 + bv.getAnimation() * 8 - buttonSize / 2, valuesY + 5 - buttonSize / 2, 7 + buttonSize, 7 + buttonSize, 3 + buttonSize / 2, this.getColor(new Color(200, 200, 200, 200)));
                        } else if (value instanceof NumberValue nv) {
                            double percentage = (nv.getValue() - nv.getMin()) / (nv.getMax() - nv.getMin());
                            double displayLength = percentage * 105;

                            String valueText = String.valueOf(nv.getValue());
                            if (valueText.endsWith(".0")) {
                                valueText = valueText.substring(0, valueText.length() - 2);
                            }

                            nv.setAnimatedLength(AnimationUtil.smooth(nv.getAnimatedLength(), (float) displayLength, 0.2f));
                            nv.setSliderSize(AnimationUtil.smooth(nv.getSliderSize() * 10, (MouseUtils.isHovering((float) (this.renderX + 3 + displayLength), valuesY + 17, 10, 10, mouseX, mouseY) || nv.isSliding()) ? 20 : 0, 0.2f) / 10);
                            nv.setAnimation(AnimationUtil.smooth(nv.getAnimation(), module.isState() ? 1 : 0, 0.1f));

                            FontManager.axiforma18.drawString(nv.getName(), this.renderX + 8, valuesY + 7, this.getColor(new Color(200, 200, 200, 240)).getRGB());
                            FontManager.axiforma14.drawString(valueText, this.renderX + 112 - FontManager.axiforma14.getStringWidth(valueText), valuesY + 9, this.getColor(new Color(200, 200, 200, 240)).getRGB());

                            RoundedUtil.drawRoundedRect(this.renderX + 8, valuesY + 20, 105, 2, 1.5f, this.getColor(new Color(200, 200, 200, 180)));

                            if (displayLength != 0) {
                                RoundedUtil.drawGradientRoundedRect(this.renderX + 8, valuesY + 20.5f, nv.getAnimatedLength(), 1, 1.5f, this.getColor(HUD.color(1)), this.getColor(HUD.color(1)), this.getColor(HUD.color(4)), this.getColor(HUD.color(4)));
                            }

                            RoundedUtil.drawRoundedRect(this.renderX + 5 + nv.getAnimatedLength() - nv.getSliderSize() / 2, valuesY + 18 - nv.getSliderSize() / 2, 6 + nv.getSliderSize(), 6 + nv.getSliderSize(), 2.5f + nv.getSliderSize() / 2, this.getColor(new Color(85, 85, 85)));
                            RoundedUtil.drawRoundedRect(this.renderX + 6 + nv.getAnimatedLength() - nv.getSliderSize() / 2, valuesY + 19 - nv.getSliderSize() / 2, 4 + nv.getSliderSize(), 4 + nv.getSliderSize(), 1.5f + nv.getSliderSize() / 2, this.getColor(new Color(200, 200, 200)));

                            if (nv.isSliding()) {
                                double v = Math.max(nv.getMin(), Math.min(nv.getMax(), round((mouseX - this.renderX - 8) * ((nv.getMax() - nv.getMin()) / 105) + nv.getMin(), nv.getInc())));
                                nv.setValue((double) Math.round(v * (1.0 / nv.getInc())) / (1.0 / nv.getInc()));
                            }
                        } else if (value instanceof MultiNumberValue mnv) {
                            double percentageL = (mnv.getValue()[0] - mnv.getMin()) / (mnv.getMax() - mnv.getMin());
                            double percentageR = (mnv.getValue()[1] - mnv.getMin()) / (mnv.getMax() - mnv.getMin());
                            float minX = (float) (percentageL * 105);
                            float maxX = (float) (percentageR * 105);

                            String minValue = String.valueOf(mnv.getValue()[0]);
                            String maxValue = String.valueOf(mnv.getValue()[1]);

                            if (minValue.endsWith(".0")) {
                                minValue = minValue.substring(0, minValue.length() - 2);
                            }

                            if (maxValue.endsWith(".0")) {
                                maxValue = maxValue.substring(0, maxValue.length() - 2);
                            }

                            mnv.setAnimatedL(AnimationUtil.smooth(mnv.getAnimatedL(), minX, 0.2f));
                            mnv.setAnimatedR(AnimationUtil.smooth(mnv.getAnimatedR(), maxX, 0.2f));
                            mnv.setLSliderSize(AnimationUtil.smooth(mnv.getLSliderSize() * 10, (mnv.isSlidingL() || MouseUtils.isHovering(this.renderX + 4.5f + mnv.getAnimatedL() - mnv.getLSliderSize() / 2, valuesY + 17.5f - mnv.getLSliderSize() / 2, 7 + mnv.getLSliderSize(), 7 + mnv.getLSliderSize(), mouseX, mouseY)) ? 20 : 0, 0.2f) / 10);
                            mnv.setRSliderSize(AnimationUtil.smooth(mnv.getRSliderSize() * 10, (mnv.isSlidingR() || MouseUtils.isHovering(this.renderX + 4.5f + mnv.getAnimatedR() - mnv.getRSliderSize() / 2, valuesY + 17.5f - mnv.getRSliderSize() / 2, 7 + mnv.getRSliderSize(), 7 + mnv.getRSliderSize(), mouseX, mouseY)) ? 20 : 0, 0.2f) / 10);
                            mnv.setAnimation(AnimationUtil.smooth(mnv.getAnimation(), module.isState() ? 1 : 0, 0.1f));

                            FontManager.axiforma18.drawString(mnv.getName(), this.renderX + 8, valuesY + 7, this.getColor(new Color(200, 200, 200, 240)).getRGB());
                            FontManager.axiforma14.drawString(minValue + "-" + maxValue, this.renderX + 112 - FontManager.axiforma14.getStringWidth(minValue + "-" + maxValue), valuesY + 9, this.getColor(new Color(200, 200, 200, 240)).getRGB());

                            RoundedUtil.drawRoundedRect(this.renderX + 8, valuesY + 20, 105, 2, 1.5f, this.getColor(new Color(200, 200, 200, 180)));

                            if (maxX != 0) {
                                RoundedUtil.drawGradientRoundedRect(this.renderX + 8 + mnv.getAnimatedL(), valuesY + 20.5f, mnv.getAnimatedR() - mnv.getAnimatedL(), 1, 1.5f, this.getColor(HUD.color(1)), this.getColor(HUD.color(1)), this.getColor(HUD.color(4)), this.getColor(HUD.color(4)));
                            }

                            // left slider
                            RoundedUtil.drawRoundedRect(this.renderX + 5 + mnv.getAnimatedL() - mnv.getLSliderSize() / 2, valuesY + 18 - mnv.getLSliderSize() / 2, 6 + mnv.getLSliderSize(), 6 + mnv.getLSliderSize(), 2.5f + mnv.getLSliderSize() / 2, this.getColor(new Color(85, 85, 85)));
                            RoundedUtil.drawRoundedRect(this.renderX + 6 + mnv.getAnimatedL() - mnv.getLSliderSize() / 2, valuesY + 19 - mnv.getLSliderSize() / 2, 4 + mnv.getLSliderSize(), 4 + mnv.getLSliderSize(), 1.5f + mnv.getLSliderSize() / 2, this.getColor(new Color(200, 200, 200)));

                            // right slider
                            RoundedUtil.drawRoundedRect(this.renderX + 5 + mnv.getAnimatedR() - mnv.getRSliderSize() / 2, valuesY + 18 - mnv.getRSliderSize() / 2, 6 + mnv.getRSliderSize(), 6 + mnv.getRSliderSize(), 2.5f + mnv.getRSliderSize() / 2, this.getColor(new Color(85, 85, 85)));
                            RoundedUtil.drawRoundedRect(this.renderX + 6 + mnv.getAnimatedR() - mnv.getRSliderSize() / 2, valuesY + 19 - mnv.getRSliderSize() / 2, 4 + mnv.getRSliderSize(), 4 + mnv.getRSliderSize(), 1.5f + mnv.getRSliderSize() / 2, this.getColor(new Color(200, 200, 200)));

                            double possibleValue = round((mouseX - this.renderX - 8) * ((mnv.getMax() - mnv.getMin()) / 105) + mnv.getMin(), mnv.getInc());
                            if (mnv.isSlidingR()) {
                                if (possibleValue < mnv.getValue()[0]) {
                                    mnv.setSlidingR(false);
                                    mnv.setSlidingL(true);
                                } else {
                                    double v = Math.max(mnv.getValue()[0], Math.min(mnv.getMax(), possibleValue));
                                    mnv.setValue(new double[]{mnv.getValue()[0], Math.round(v * (1.0 / mnv.getInc())) / (1.0 / mnv.getInc())});
                                }
                            } else if (mnv.isSlidingL()) {
                                if (possibleValue > mnv.getValue()[1]) {
                                    mnv.setSlidingR(true);
                                    mnv.setSlidingL(false);
                                } else {
                                    double v = Math.max(mnv.getMin(), Math.min(mnv.getValue()[1], possibleValue));
                                    mnv.setValue(new double[]{Math.round(v * (1.0 / mnv.getInc())) / (1.0 / mnv.getInc()), mnv.getValue()[1]});
                                }
                            }
                        } else if (value instanceof ModeValue mv) {
                            mv.setNormalHeight(mv.isUnfold() ? 52 + mv.getModes().length * (FontManager.axiformaBold18.getHeight() + 6) : 44);
                            mv.setAnimation(AnimationUtil.smooth(mv.getAnimation() * 10, mv.isUnfold() ? 10 : 0, 0.3f) / 10);

                            FontManager.axiforma18.drawString(mv.getName(), this.renderX + 8, valuesY + 5, this.getColor(new Color(200, 200, 200, 240)).getRGB());
                            RoundedUtil.drawRoundedRect(this.renderX + 9, valuesY + 17, 103, 18, 6, this.getColor(new Color(128, 128, 128, 200)));
                            RoundedUtil.drawRoundedRect(this.renderX + 10, valuesY + 18, 101, 16, 5.5f, this.getColor(new Color(200, 200, 200, 220)));
                            FontManager.axiformaBold18.drawString(mv.getValue(), this.renderX + 16, valuesY + 23, this.getColor(Color.DARK_GRAY).getRGB());

                            GlStateManager.pushMatrix();
                            GlStateManager.translate(this.renderX + 103, valuesY + 26, 0);
                            GlStateManager.rotate(-180 * mv.getAnimation(), 0, 0, 1);
                            FontManager.icon24.drawString("S", -4, -3, this.getColor(Color.DARK_GRAY).getRGB());
                            GlStateManager.popMatrix();

                            if (mv.isUnfold()) {
                                GlStateManager.pushMatrix();
                                GlStateManager.translate(this.renderX + 60, valuesY + 40, 0);
                                GlStateManager.scale(1, mv.getAnimation(), 0);
                                GlStateManager.translate(-this.renderX - 60, -valuesY - 40, 0);

                                RoundedUtil.drawRoundedRect(this.renderX + 9, valuesY + 40, 103, mv.getModes().length * (FontManager.axiformaBold18.getHeight() + 6) + 2, 8, this.getColor(new Color(128, 128, 128, 180)));
                                RoundedUtil.drawRoundedRect(this.renderX + 10, valuesY + 41, 101, mv.getModes().length * (FontManager.axiformaBold18.getHeight() + 6), 7.5f, this.getColor(new Color(200, 200, 200, 200)));

                                float y = valuesY + 47;
                                for (String name : mv.getModes()) {
                                    if (mv.is(name)) {
                                        mv.setYAnimation(AnimationUtil.smooth(mv.getYAnimation(), y - valuesY - 51, 0.3f));
                                        RoundedUtil.drawGradientRoundedRect(this.renderX + 12, valuesY + 47 + mv.getYAnimation(), 97, FontManager.axiformaBold18.getHeight() + 2, 5.5f, this.getColor(RenderUtil.reAlpha(HUD.color(1).darker(), 180)), this.getColor(RenderUtil.reAlpha(HUD.color(1).darker(), 180)), this.getColor(RenderUtil.reAlpha(HUD.color(4).darker(), 180)), this.getColor(RenderUtil.reAlpha(HUD.color(4).darker(), 180)));
                                    }

                                    FontManager.axiformaBold18.drawString(name, this.renderX + 16, y, mv.is(name) ? this.getColor(new Color(200, 200, 200)).getRGB() : this.getColor(Color.DARK_GRAY).getRGB());

                                    y += FontManager.axiformaBold18.getHeight() + 6;
                                }

                                GlStateManager.popMatrix();
                            }
                        } else if (value instanceof ColorValue cv) {
                            final HSBData hsbData = new HSBData(cv.getColor());
                            float alpha = (float) (15 >> 24 & 0xFF) / 255.0f;
                            float red = (float) (15 >> 16 & 0xFF) / 255.0f;
                            float green = (float) (15 >> 8 & 0xFF) / 255.0f;
                            float blue = (float) (15 & 0xFF) / 255.0f;

                            cv.setColorBarY(AnimationUtil.smooth(cv.getColorBarY(), hsbData.getHue() * 60, 0.3f));
                            cv.setPosAnimation(new float[]{AnimationUtil.smooth(cv.getPosAnimation()[0], hsbData.getSaturation() * 60, 0.3f), AnimationUtil.smooth(cv.getPosAnimation()[1], (1 - hsbData.getBrightness()) * 60, 0.3f)});
                            cv.setAnimation(AnimationUtil.smooth(cv.getAnimation(), MouseUtils.isHovering(this.renderX + 10 + hsbData.getSaturation() * 60, valuesY + 17 + (1 - hsbData.getBrightness()) * 70, 12, 12, mouseX, mouseY) || (cv.isSliding() && MouseUtils.isHovering(this.renderX + 26, valuesY + 18, 72, 72, mouseX, mouseY)) ? 2 : 0, 0.2f));
                            cv.setSliderSize(AnimationUtil.smooth(cv.getSliderSize() * 10, MouseUtils.isHovering(this.renderX + 93 - cv.getSliderSize(), valuesY + 22 + cv.getColorBarY() - cv.getSliderSize(), 13 + cv.getSliderSize() * 2, 3 + cv.getSliderSize() * 2, mouseX, mouseY) || (cv.isSliding() && MouseUtils.isHovering(this.renderX + 114, valuesY + 23, 11, 62, mouseX, mouseY)) ? 5f : 0, 0.2f) / 10);

                            FontManager.axiforma18.drawString(cv.getName(), this.renderX + 8, valuesY + 7, this.getColor(new Color(200, 200, 200, 240)).getRGB());
                            RoundedUtil.drawRoundedRect(this.renderX + 17, valuesY + 24, 60, 60, 10, this.getColor(Color.getHSBColor(hsbData.getHue(), 1.0f, 1.0f)));
                            RoundedUtil.drawGradientWithAlphaRoundedRect(this.renderX + 17, valuesY + 24, 60, 60, 10, this.getColor(Color.getHSBColor(hsbData.getHue(), 0.0f, 1.0f)), this.getColor(Color.getHSBColor(hsbData.getHue(), 0.0f, 1.0f)), this.getColor(new Color(red, green, blue, alpha)), this.getColor(new Color(red, green, blue, alpha)));
                            RoundedUtil.drawGradientWithAlphaRoundedRect(this.renderX + 17, valuesY + 24, 60, 60, 10, this.getColor(Color.getHSBColor(hsbData.getHue(), 1.0f, 0.0f)), this.getColor(new Color(red, green, blue, alpha)), this.getColor(Color.getHSBColor(hsbData.getHue(), 1.0f, 0.0f)), this.getColor(new Color(red, green, blue, alpha)));
                            RoundedUtil.drawRoundedRect(this.renderX + 13 + cv.getPosAnimation()[0] - cv.getAnimation() / 2, valuesY + 20 + cv.getPosAnimation()[1] - cv.getAnimation() / 2, 8 + cv.getAnimation(), 8 + cv.getAnimation(), 3.5f + cv.getAnimation() / 2, this.getColor(new Color(85, 85, 85)));
                            RoundedUtil.drawRoundedRect(this.renderX + 14 + cv.getPosAnimation()[0] - cv.getAnimation() / 2, valuesY + 21 + cv.getPosAnimation()[1] - cv.getAnimation() / 2, 6 + cv.getAnimation(), 6 + cv.getAnimation(), 2.5f + cv.getAnimation() / 2, this.getColor(cv.getColor()));

                            // render color bar
                            RoundedUtil.drawColorBar(this.renderX + 95, valuesY + 24, 9, 60, 3.5f, 5);
                            RoundedUtil.drawRoundedRect(this.renderX + 94 - cv.getSliderSize(), valuesY + 23 + cv.getColorBarY() - cv.getSliderSize(), 11 + cv.getSliderSize() * 2, 1 + cv.getSliderSize() * 2, 0.5f + cv.getSliderSize(), this.getColor(Color.WHITE));

                            if (cv.isSliding()) {
                                if (MouseUtils.isHovering(this.renderX + 11, valuesY + 18, 72, 72, mouseX, mouseY)) {
                                    hsbData.setSaturation(Math.max(0, Math.min(1, (mouseX - this.renderX - 17) / 60.1f)));
                                    hsbData.setBrightness(Math.max(0, Math.min(1, 1 - (mouseY - valuesY - 24) / 60.1f)));
                                    cv.setValue(hsbData.getAsColor().getRGB());
                                } else if (MouseUtils.isHovering(this.renderX + 94, valuesY + 23, 11, 62, mouseX, mouseY)) {
                                    hsbData.setHue(Math.max(0, Math.min(1, (mouseY - valuesY - 24) / 60.1f)));
                                    cv.setValue(hsbData.getAsColor().getRGB());
                                }
                            }
                        } else if (value instanceof TextValue tv) {
                            List<String> texts = splitTextValue(tv);

                            int height = (FontManager.axiforma18.getHeight() + 2) * (texts.size() - 1);
                            tv.setNormalHeight(height + 44);

                            FontManager.axiforma18.drawString(tv.getName(), this.renderX + 8, valuesY + 7, this.getColor(new Color(200, 200, 200, 240)).getRGB());
                            RoundedUtil.drawRoundedRect(this.renderX + 9, valuesY + 19, 103, 18 + height, 6, this.getColor(new Color(128, 128, 128, 200)));
                            RoundedUtil.drawRoundedRect(this.renderX + 10, valuesY + 20, 101, 16 + height, 5.5f, this.getColor(new Color(200, 200, 200, 220)));

                            for (int j = 0; j < texts.size(); ++j) {
                                float yPos = valuesY + 25 + (FontManager.axiforma18.getHeight() + 2) * j;

                                String displayText = texts.get(j);

                                if (parent.editingValue == tv && j == texts.size() - 1 && tv.getTimer().hasTimePassed(400)) {
                                    displayText += "|";
                                }

                                if (tv.getTimer().hasTimePassed(800)) {
                                    tv.getTimer().reset();
                                }

                                FontManager.axiforma18.drawString(displayText, this.renderX + 16, yPos, this.getColor(Color.DARK_GRAY).getRGB());
                            }
                        }

                        valuesY += value.getHeight();
                    }
                } else if (!module.isValuesVisible()) {
                    for (Value<?> value : module.getValues()) {
                        value.setAnimation(0);

                        if (value instanceof BoolValue bv) {
                            bv.getMenuButtonSize().reset();
                        } else if (value instanceof NumberValue nv) {
                            nv.setAnimatedLength(0);
                            nv.setSliderSize(0);
                            nv.setSliding(false);
                        }
                    }
                }

                RenderUtil.stopGlScissor();
                moduleY += 22 + module.getValuesHeight();
            }

            this.pageHeight = Math.min(this.maxPageHeight, moduleY - this.renderY - this.dragWheel + 13);
            float maxDragHeight = moduleY - this.renderY - this.dragWheel - 25;

            // render scrollbar
            float visibleHeight = this.pageHeight - 35;
            float scrollRange = Math.max(0, maxDragHeight - visibleHeight);
            this.scrollbarAlpha = AnimationUtil.smooth(this.scrollbarAlpha, (scrollRange > 0 && !this.timer.hasTimePassed(1000)) ? 200 : 0, 0.1f);

            if (scrollRange > 0) {
                float scrollProgress = Math.max(0, Math.min(1, (-this.dragWheel) / scrollRange));
                this.lastScrollbarHeight = Math.max(10, (visibleHeight / maxDragHeight) * visibleHeight);
                this.lastScrollbarY = AnimationUtil.smooth(this.lastScrollbarY, this.renderY + 25 + scrollProgress * (visibleHeight - this.lastScrollbarHeight), 0.3f);
            }

            if (this.scrollbarAlpha != 0) {
                RoundedUtil.drawRoundedRect(this.renderX + 119, lastScrollbarY, 1, lastScrollbarHeight, 0.5f, this.getColor(new Color(64, 64, 64, (int) this.scrollbarAlpha)));
            }

            // ensure you can see the modules correctly
            if (this.prevDragWheel > 0 || this.pageHeight < this.maxPageHeight) {
                this.prevDragWheel = AnimationUtil.smooth(this.prevDragWheel, 0, 0.4f);
            } else if (this.prevDragWheel < -maxDragHeight + this.maxPageHeight - 38) {
                this.prevDragWheel = AnimationUtil.smooth(this.prevDragWheel, -maxDragHeight + this.maxPageHeight - 38, 0.4f);
            }

            StencilUtil.endStencilBuffer();
        } else {

        }

        GlStateManager.popMatrix();
    }

    public void onMouseClicked(int mouseX, int mouseY, int mouseButton) {
        if (page != Category.Pages.CONFIGS) {
            List<Module> modules = Client.instance.getModuleManager().getModsByPage(this.page);
            modules.sort(Comparator.comparing(Module::getName));

            float moduleY = this.renderY + this.dragWheel + 25;
            for (int i = 0; i < modules.size(); ++i) {
                Module module = modules.get(i);

                if (MouseUtils.isHovering(this.renderX, moduleY, 120, 22, mouseX, mouseY)) {
                    if (mouseButton == 0) {
                        module.toggle();
                    } else if (mouseButton == 1) {
                        module.setValuesVisible(!module.isValuesVisible());
                    }
                    return;
                }

                if (module.isValuesVisible()) {
                    float valuesY = moduleY + 25;

                    for (Value<?> value : module.getValues()) {
                        if (value.getHeight() == 0 && value.getAimHeight() == 0) continue;

                        if (value instanceof BoolValue bv) {
                            if (MouseUtils.isHovering(this.renderX + 95, valuesY + 3, 17, 9, mouseX, mouseY) && mouseButton == 0) {
                                bv.setCanChangValue(true);
                                bv.getMenuButtonSize().setDirection(Direction.FORWARDS);
                            }
                        } else if (value instanceof NumberValue nv) {
                            if (MouseUtils.isHovering(this.renderX + 3, valuesY + 17, 115, 10, mouseX, mouseY) && mouseButton == 0) {
                                nv.setSliding(true);
                                parent.editingValue = nv;
                            }
                        } else if (value instanceof MultiNumberValue mnv) {
                            double percentageL = (mnv.getValue()[0] - mnv.getMin()) / (mnv.getMax() - mnv.getMin());
                            double percentageR = (mnv.getValue()[1] - mnv.getMin()) / (mnv.getMax() - mnv.getMin());
                            float minX = (float) (percentageL * 105);
                            float maxX = (float) (percentageR * 105);

                            if (MouseUtils.isHovering(this.renderX + 2, valuesY + 17, minX + 10, 10, mouseX, mouseY) && mouseButton == 0) {
                                mnv.setSlidingL(true);
                                parent.editingValue = mnv;
                            } else if (MouseUtils.isHovering(this.renderX + 3 + maxX, valuesY + 17, 115 - maxX, 10, mouseX, mouseY) && mouseButton == 0) {
                                mnv.setSlidingR(true);
                                parent.editingValue = mnv;
                            }
                        } else if (value instanceof ModeValue mv) {
                            if (MouseUtils.isHovering(this.renderX + 8, valuesY + 17, 103, 18, mouseX, mouseY) && (mouseButton == 0 || mouseButton == 1)) {
                                mv.setUnfold(!mv.isUnfold());
                            }

                            if (mv.isUnfold()) {
                                float y = valuesY + 47;

                                for (String name : mv.getModes()) {
                                    if (MouseUtils.isHovering(this.renderX + 10, y - 5, 100, FontManager.axiformaBold18.getHeight() + 7, mouseX, mouseY) && mouseButton == 0) {
                                        mv.setValue(name);
                                    }

                                    y += FontManager.axiformaBold18.getHeight() + 6;
                                }
                            }
                        } else if (value instanceof ColorValue cv) {
                            final HSBData hsbData = new HSBData(cv.getColor());

                            if ((MouseUtils.isHovering(this.renderX + 10 + hsbData.getSaturation() * 60, valuesY + 17 + (1 - hsbData.getBrightness()) * 60, 12, 12, mouseX, mouseY) || MouseUtils.isHovering(this.renderX + 93 - cv.getSliderSize(), valuesY + 22 + cv.getColorBarY() - cv.getSliderSize(), 13 + cv.getSliderSize() * 2, 3 + cv.getSliderSize() * 2, mouseX, mouseY)) && mouseButton == 0) {
                                cv.setSliding(true);
                                parent.editingValue = cv;
                            }
                        } else if (value instanceof TextValue tv) {
                            List<String> texts = splitTextValue(tv);
                            int height = (FontManager.axiforma18.getHeight() + 2) * (texts.size() - 1);

                            if (MouseUtils.isHovering(this.renderX + 8, valuesY + 19, 103, 18 + height, mouseX, mouseY) && mouseButton == 0) {
                                if (parent.editingValue != tv) {
                                    tv.getTimer().reset();
                                    parent.editingValue = tv;
                                }
                            } else {
                                if (parent.editingValue == tv) {
                                    parent.editingValue = null;
                                }
                            }
                        }

                        valuesY += value.getHeight();
                    }
                }

                moduleY += 22 + module.getValuesHeight();
            }
        }
    }

    public void onDragWheel() {
        if (Mouse.getEventDWheel() != 0) {
            this.prevDragWheel += Mouse.getEventDWheel() * 0.5f;
            this.timer.reset();
        }
    }

    private static List<String> splitTextValue(TextValue tv) {
        String value = tv.getValue();
        List<String> texts = new ArrayList<>();

        while (!value.isEmpty()) {
            String trimmed = FontManager.axiforma18.trimStringToWidth(value, 86);

            if (trimmed.isEmpty()) {
                break;
            }

            texts.add(trimmed);
            value = value.substring(trimmed.length());
        }

        return texts;
    }

    public void resetAnimation() {
        ScaledResolution sr = new ScaledResolution(mc);
        this.guiAnimation.setDirection(Direction.FORWARDS);
        this.renderY = this.pageY + this.pageHeight / 2 <= sr.getScaledHeight() / 2f ? sr.getScaledHeight() : 0;
    }

    private Color getColor(Color color) {
        return RenderUtil.reAlpha(color, Math.min((int) (color.getAlpha() * this.guiAnimation.getOutput()), 255));
    }

    private static double round(double value, double inc) {
        if (inc <= 0) {
            return -114514.1919810F;
        } else if (inc == 1) {
            return Math.round(value);
        } else {
            return Math.round(value / inc) * inc;
        }
    }
}
