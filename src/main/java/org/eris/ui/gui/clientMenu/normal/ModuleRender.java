package org.eris.ui.gui.clientMenu.normal;

import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import org.eris.modules.Module;
import org.eris.modules.impl.render.HUD;
import org.eris.modules.value.Value;
import org.eris.modules.value.impl.BoolValue;
import org.eris.modules.value.impl.ColorValue;
import org.eris.modules.value.impl.ModeValue;
import org.eris.modules.value.impl.NumberValue;
import org.eris.utils.MSTimer;
import org.eris.utils.fontRender.FontManager;
import org.eris.utils.msic.MouseUtils;
import org.eris.utils.render.ColorUtil;
import org.eris.utils.render.HSBData;
import org.eris.utils.render.RenderUtil;
import org.eris.utils.render.RoundedUtil;
import org.eris.utils.render.animation.AnimationUtil;
import org.eris.utils.render.animation.Direction;
import org.eris.utils.render.animation.impl.ContinualAnimation;
import org.eris.utils.render.animation.impl.EaseBackIn;
import org.lwjgl.input.Mouse;

import java.awt.*;
import java.io.IOException;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.Arrays;

public class ModuleRender {
    public final Module module;
    final ContinualAnimation settingAnimation = new ContinualAnimation();
    private final EaseBackIn hoverAnimation = new EaseBackIn(200, 0.3F, 2.0F);
    public int index;
    int color;
    MSTimer valueTimer = new MSTimer();
    boolean canSetValue = false;
    private boolean hover;
    private int nowAlpha = 0;
    private boolean openedCP;

    public ModuleRender(Module module) {
        this.module = module;
    }

    public static double round(final double value, final double inc) {
        if (inc == 0.0) return value;
        else if (inc == 1.0) return Math.round(value);
        else {
            final double halfOfInc = inc / 2.0;
            final double floored = Math.floor(value / inc) * inc;

            if (value >= floored + halfOfInc)
                return new BigDecimal(Math.ceil(value / inc) * inc)
                        .doubleValue();
            else return new BigDecimal(floored)
                    .doubleValue();
        }
    }

    public void draw(int mouseX, int mouseY, int x, int y, int moduleY) {
        int height = 20;
        color = module.isState() ? Color.PINK.getRGB() : -1;
        hover = MouseUtils.isHovering(x + 5, y + (float) height / 2 - (float) FontManager.axiforma18.getHeight() / 2 + 20 + moduleY, FontManager.axiforma18.getStringWidth(module.getName()), FontManager.axiforma18.getHeight(), mouseX, mouseY);
        int targetAlpha;
        if (hover) {
            hoverAnimation.setDirection(Direction.FORWARDS);
            targetAlpha = 255;
        } else {
            hoverAnimation.setDirection(Direction.BACKWARDS);
            targetAlpha = 100;
        }
        if (canSetValue) targetAlpha = 255;

        FontManager.axiforma18.drawString(module.getName(), (float) (x + (5 * (1 + hoverAnimation.getOutput()))), y + (float) height / 2 - (float) FontManager.axiforma18.getHeight() / 2 + 20 + moduleY, color);

        nowAlpha = (int) AnimationUtil.animate(targetAlpha, nowAlpha, 0.1);
        RoundedUtil.drawRoundedRect(x + 90, y + height / 2 - FontManager.axiforma18.getHeight() / 2 + 20 + moduleY, 5, 5, 4f, new Color(255, 255, 255, nowAlpha));

        if (canSetValue) {
            index = 0;
            int numberIndex = 0;
            int addition = 0;
            RoundedUtil.drawRoundedRect(x, y + height / 2 - FontManager.axiforma18.getHeight() / 2 + 20 + moduleY + FontManager.axiforma18.getHeight(), 100, index, 0f, new Color(0, 0, 0, 100));
            for (Value<?> value : module.getValues()) {
                if (!value.isAvailable()) continue;
                if (value instanceof NumberValue numberValue) {
                    DecimalFormat df = new DecimalFormat("#.#");
                    double d = Double.parseDouble(df.format(((((Number) numberValue.getValue()).doubleValue() - numberValue.getMin()) / (numberValue.getMax() - numberValue.getMin()))));
                    double present = 80 * d;
                    numberValue.numberAnim.animate(present, 0.1f);

                    FontManager.axiforma14.drawString(numberValue.getName() + " " + numberValue.getValue(), x + 10, y + (float) height / 2 - (float) FontManager.axiforma14.getHeight() / 2 + 20 + moduleY + FontManager.axiforma14.getHeight() + 8 + numberIndex * 15 + addition - FontManager.axiforma14.getHeight() + 8, -1);
                    RoundedUtil.drawRoundedRect(x + 10, y + (float) height / 2 - (float) FontManager.axiforma18.getHeight() / 2 + 20 + moduleY + FontManager.axiforma18.getHeight() + 8 + numberIndex * 15 + addition + 10, 80, 3F, 1F, new Color(0, 0, 0, 130));
                    RoundedUtil.drawRoundedRect(x + 10, y + (float) height / 2 - (float) FontManager.axiforma18.getHeight() / 2 + 20 + moduleY + FontManager.axiforma18.getHeight() + 8 + numberIndex * 15 + addition + 10, (int) numberValue.numberAnim.getOutput(), 3F, 1F, Color.PINK);
                    if (MouseUtils.isHovering(x + 10, y + (float) height / 2 - (float) FontManager.axiforma18.getHeight() / 2 + 20 + moduleY + FontManager.axiforma18.getHeight() + 8 + numberIndex * 15 + addition + 5, 80, 9F, mouseX, mouseY) && Mouse.isButtonDown(0)) {

                        double num = Math.max(numberValue.getMin(), Math.min(numberValue.getMax(), round((mouseX - (x + 10)) * (numberValue.getMax() - numberValue.getMin()) / 80 + numberValue.getMin(), numberValue.getInc())));
                        num = (double) Math.round(num * (1.0D / numberValue.getInc())) / (1.0D / numberValue.getInc());

                        numberValue.setValue(num);
                    }
                    numberIndex++;
                    addition += 10;
                }
                index += 16;

                if (value instanceof BoolValue boolValue) {
                    boolean hover = MouseUtils.isHovering(x + 5, y + (float) height / 2 - (float) FontManager.axiforma14.getHeight() / 2 + 20 + moduleY + FontManager.axiforma14.getHeight() + 8 + numberIndex * 15 + addition - FontManager.axiforma14.getHeight() + 8, 100, 5F, mouseX, mouseY);
                    FontManager.axiforma14.drawString(boolValue.getName(), x + 10, y + (float) height / 2 - (float) FontManager.axiforma14.getHeight() / 2 + 20 + moduleY + FontManager.axiforma14.getHeight() + 8 + numberIndex * 15 + addition - FontManager.axiforma14.getHeight() + 8, -1);

                    if (hover && Mouse.isButtonDown(0)) {
                        if (valueTimer.hasTimePassed(300)) {
                            boolValue.setValue(!(Boolean) boolValue.getValue());
                            valueTimer.reset();
                        }
                    }

                    if (hover) {
                        boolValue.easeBackIn.setDirection(Direction.FORWARDS);
                    } else {
                        boolValue.easeBackIn.setDirection(Direction.BACKWARDS);
                    }

                    RoundedUtil.drawRoundedRect((float) (x + FontManager.axiforma14.getStringWidth(boolValue.getName()) + ((15) * (1 + boolValue.easeBackIn.getOutput()))), y + (float) height / 2 - (float) FontManager.axiforma14.getHeight() / 2 + 20 + moduleY + FontManager.axiforma14.getHeight() + 8 + numberIndex * 15 + addition - FontManager.axiforma14.getHeight() + 8, 5, 5F, 1F, HUD.mainColor.getColor());

                    if (boolValue.getValue()) {
                        boolValue.decelerateAnimation.setDirection(Direction.FORWARDS);
                    } else {
                        boolValue.decelerateAnimation.setDirection(Direction.BACKWARDS);
                    }

                    if (boolValue.getValue()) {
                        FontManager.icon14.drawString("A", (float) (x + FontManager.axiforma14.getStringWidth(boolValue.getName()) + 14 * (1 + boolValue.easeBackIn.getOutput())), y + (float) height / 2 - (float) FontManager.icon14.getHeight() / 2 + 20 + moduleY + FontManager.icon14.getHeight() + 8 + numberIndex * 15 + addition - FontManager.icon14.getHeight() + 8, ColorUtil.applyOpacity(new Color(-1), (float) boolValue.decelerateAnimation.getOutput()).getRGB());
                    }

                    numberIndex++;
                }

                if (value instanceof ModeValue modeValue) {
                    FontManager.axiforma14.drawString(modeValue.getName(), x + 10, y + (float) height / 2 - (float) FontManager.axiforma14.getHeight() / 2 + 24 + moduleY + FontManager.axiforma14.getHeight() + 8 + numberIndex * 15 + addition - FontManager.axiforma14.getHeight(), -1);
                    RoundedUtil.drawRoundedRect(x + 10, y + (float) height / 2 - (float) FontManager.axiforma14.getHeight() / 2 + 20 + moduleY + FontManager.axiforma14.getHeight() + 14 + numberIndex * 15 + addition, 80, 8F, 3F, HUD.mainColor.getColor());
                    GlStateManager.resetColor();
                    if (MouseUtils.isHovering(x + 10, y + (float) height / 2 - (float) FontManager.axiforma14.getHeight() / 2 + 20 + moduleY + FontManager.axiforma14.getHeight() + 14 + numberIndex * 15 + addition, 80, 8F, mouseX, mouseY) && Mouse.isButtonDown(0) && valueTimer.hasTimePassed(200)) {
                        if (Arrays.asList(modeValue.getModes()).indexOf(modeValue.getValue()) < modeValue.getModes().length - 1) {
                            modeValue.setValue(modeValue.getModes()[Arrays.asList(modeValue.getModes()).indexOf(modeValue.getValue()) + 1]);
                        } else {
                            modeValue.setValue(modeValue.getModes()[0]);
                        }
                        valueTimer.reset();
                    }
                    FontManager.axiforma14.drawString(modeValue.getValue(), x + 10 + 40 - (float) FontManager.axiforma16.getStringWidth(modeValue.getValue()) / 2, y + (float) height / 2 - (float) FontManager.axiforma18.getHeight() / 2 + 20 + moduleY + FontManager.axiforma18.getHeight() + 12 + numberIndex * 15 + addition + 6F - (float) FontManager.axiforma16.getHeight() / 2 + 2f, -1);
                    numberIndex++;
                    addition += 6;
                }

                if (value instanceof ColorValue colorValue) {
                    boolean hover = MouseUtils.isHovering(x + 10, y + (float) height / 2 - (float) FontManager.axiforma14.getHeight() / 2 + 20 + moduleY + FontManager.axiforma14.getHeight() + 14 + numberIndex * 15 + addition, 11, 11, mouseX, mouseY);

                    final Color valColor = colorValue.getColor();

                    HSBData data = new HSBData(valColor);

                    final float[] hsb = {
                            data.getHue(),
                            data.getSaturation(),
                            data.getBrightness(),
                            colorValue.getColor().getAlpha(),
                    };
                    RoundedUtil.drawRoundedRect(x + 10, y + height / 2 - FontManager.axiforma14.getHeight() / 2 + 20 + moduleY + FontManager.axiforma14.getHeight() + 14 + numberIndex * 15 + addition, 11, 11, 3f, colorValue.getColor());
                    FontManager.axiforma14.drawString(colorValue.getName(), x + 10, y + (float) height / 2 - (float) FontManager.axiforma14.getHeight() / 2 + 24 + moduleY + FontManager.axiforma14.getHeight() + 8 + numberIndex * 15 + addition - FontManager.axiforma14.getHeight(), 0xffffffff, false);
                    if (hover && Mouse.isButtonDown(0)) {
                        if (valueTimer.hasTimePassed(300)) {

                            openedCP = !openedCP;
                            valueTimer.reset();
                        }
                    }
                    if (openedCP) {
                        GlStateManager.pushMatrix();
                        GlStateManager.translate(6, (float) height / 2 - (float) FontManager.axiforma14.getHeight() / 2 + 20 + moduleY + FontManager.axiforma14.getHeight() + 14 + numberIndex * 15 + addition, 6);

                        Gui.drawRectNoCheck(x + 10 + 3, y + 8.5f + 3, 61, 61, new Color(0, 0, 0).getRGB());
                        Gui.drawRectNoCheck(x + 10, y + 8.5f + 3.5, 60, 60, getColor(Color.getHSBColor(hsb[0], 1, 1)).getRGB());
                        RenderUtil.drawHorizontalGradientSideways(x + 10, y + 8.5f + 3.5, 60, 60, getColor(Color.getHSBColor(hsb[0], 0, 1)).getRGB(), 0x00F);
                        RenderUtil.drawVerticalGradientSideways(x + 10, y + 8.5f + 3.5, 60, 60, 0x00F, getColor(Color.getHSBColor(hsb[0], 1, 0)).getRGB());

                        Gui.drawRectNoCheck(x + 10 + hsb[1] * 60 - .5, y + 8.5f + 3.5 + ((1 - hsb[2]) * 60) - .5, 1.5, 1.5, new Color(0, 0, 0).getRGB());
                        Gui.drawRectNoCheck(x + 10 + hsb[1] * 60, y + 8.5f + 3.5 + ((1 - hsb[2]) * 60), .5, .5, getColor(valColor).getRGB());

                        final boolean onSB = MouseUtils.isHovering(x + 13, y + 8.5f + 3, 61, 61, mouseX, mouseY - (height / 2 - FontManager.axiforma14.getHeight() / 2 + 20 + moduleY + FontManager.axiforma14.getHeight() + 14 + numberIndex * 15 + addition));

                        if (onSB && Mouse.isButtonDown(0)) {
                            data.setSaturation(Math.min(Math.max((mouseX - (x + 13) - 3) / 60F, 0), 1));
                            data.setBrightness(1 - Math.min(Math.max((mouseY - ((float) height / 2 - (float) FontManager.axiforma14.getHeight() / 2 + 20 + moduleY + FontManager.axiforma14.getHeight() + 14 + numberIndex * 15 + addition) - y + 8.5f - 3 - 16) / 60F, 0), 1));
                            colorValue.setValue(data.getAsColor().getRGB());

                        }

                        Gui.drawRectNoCheck(x + 10 + 67, y + 8.5f + 3, 10, 61, new Color(0, 0, 0).getRGB());

                        for (float f = 0F; f < 5F; f += 1F) {
                            final Color lasCol = Color.getHSBColor(f / 5F, 1F, 1F);
                            final Color tarCol = Color.getHSBColor(Math.min(f + 1F, 5F) / 5F, 1F, 1F);
                            RenderUtil.drawVerticalGradientSideways(x + 10 + 67.5, y + 8.5f + 3.5 + f * 12, 9, 12, getColor(lasCol).getRGB(), getColor(tarCol).getRGB());
                        }

                        Gui.drawRectNoCheck(x + 10 + 67.5, y + 8.5f + 2 + hsb[0] * 60, 9, 2, new Color(0, 0, 0).getRGB());
                        Gui.drawRectNoCheck(x + 10 + 67.5, y + 8.5f + 2.5 + hsb[0] * 60, 9, 1, HUD.secondColor.getColorAsInt());

                        final boolean onHue = MouseUtils.isHovering(x + 10 + 67, y + 8.5f + 3, 10, 61, mouseX - 6, mouseY - (height / 2 - FontManager.axiforma14.getHeight() / 2 + 20 + moduleY + FontManager.axiforma14.getHeight() + 14 + numberIndex * 15 + addition));

                        if (onHue && Mouse.isButtonDown(0)) {
                            data.setHue(Math.min(Math.max((mouseY - ((float) height / 2 - (float) FontManager.axiforma14.getHeight() / 2 + 20 + moduleY + FontManager.axiforma14.getHeight() + 14 + numberIndex * 15 + addition) - y + 8.5f - 3 - 16) / 60F, 0), 1));
                            colorValue.setValue(data.getAsColor().getRGB());
                        }
                        GlStateManager.popMatrix();

                    }
                    numberIndex++;
                    addition += 12;
                }
            }
            index += addition;
        } else {
            for (Value<?> value : module.getValues()) {
                if (!value.isAvailable()) continue;
                if (value instanceof NumberValue) {
                    value.numberAnim.setNow(0);
                }
            }
        }
    }

    private Color getColor(Color color) {
        return RenderUtil.reAlpha(color, (int) (1f * color.getAlpha()));
    }

    protected void mouseClicked(int mouseButton) throws IOException {
        if (hover && mouseButton == 0) {
            module.toggle();
        }
        if (hover && mouseButton == 1 && !module.getValues().isEmpty()) {
            canSetValue = !canSetValue;
        }
    }
}
