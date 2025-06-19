package org.eris.ui.hud.impl;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.util.EnumChatFormatting;
import org.apache.commons.lang3.StringUtils;
import org.eris.Client;
import org.eris.event.annotations.EventTarget;
import org.eris.event.impl.events.EventTick;
import org.eris.modules.Category;
import org.eris.modules.Module;
import org.eris.modules.value.impl.BoolValue;
import org.eris.modules.value.impl.ModeValue;
import org.eris.modules.value.impl.NumberValue;
import org.eris.ui.hud.HUD;
import org.eris.utils.fontRender.FontManager;
import org.eris.utils.render.ColorUtil;
import org.eris.utils.render.RenderUtil;
import org.eris.utils.render.RoundedUtil;
import org.eris.utils.render.animation.Animation;
import org.eris.utils.render.animation.Direction;

import java.awt.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public class ModuleList extends HUD {
    private final NumberValue moduleHeight = new NumberValue("Height", 11, 9, 20, 1);
    private final BoolValue moduleBackground = new BoolValue("Background", true);
    private final ModeValue backgroundMode = new ModeValue("Background Mode", new String[]{"Normal", "GradientAlpha", "Colored"}, "Normal");
    private final ModeValue shadowMode = new ModeValue("Shadow Mode", new String[]{"Normal", "Colored"}, "Normal");
    private final NumberValue backgroundAlpha = new NumberValue("Background Alpha", .35, .01, 1, .01, () -> !backgroundMode.is("GradientAlpha"));
    private final BoolValue unimportant = new BoolValue("Unimportant Modules", true);
    private final ModeValue displayAnimation = new ModeValue("Animation", new String[]{"MoveIn", "ScaleIn"}, "ScaleIn");
    private final ModeValue line = new ModeValue("Line", new String[]{"None", "Top", "Right", "RightShort"}, "Top");
    private final BoolValue textShadow = new BoolValue("Text Shadow", false);
    private final ModeValue fontValue = new ModeValue("Font", new String[]{"Axiforma", "Tahoma", "Apple", "Minecraft"}, "Axiforma");
    private final ModeValue fontSize = new ModeValue("Font Size", new String[]{"16", "18", "20", "22"}, "20", () -> !fontValue.is("Minecraft"));
    public List<Module> modules;

    public ModuleList() {
        super(100, 100, "ModuleList");
    }

    @Override
    public void drawHUD(int xPos, int yPos, float partialTicks) {
        final ScaledResolution sr = new ScaledResolution(mc);
        boolean notReverse = yPos > sr.getScaledHeight() / 2f + 50;
        int maxWidth = 100;
        float yOffset = 0;
        int count = 0;

        if (modules == null) return;

        for (Module module : modules) {
            if (unimportant.getValue() && (module.getCategory() == Category.Render || module.getCategory() == Category.HUD)) {
                continue;
            }

            final Animation moduleAnimation = module.getModuleListAnimation();
            moduleAnimation.setDirection(module.isState() ? Direction.FORWARDS : Direction.BACKWARDS);

            if (!module.isState() && moduleAnimation.finished(Direction.BACKWARDS)) {
                continue;
            }

            String displayText = formatModule(module);

            float textWidth = getFont().getStringWidth(displayText);
            float screenWidth = sr.getScaledWidth();
            boolean flip = xPos <= (screenWidth - maxWidth) / 2f;

            float x = flip ? xPos : width - (textWidth - xPos + 5f);
            float y = yOffset + yPos + 3f;
            float heightVal = (float) (moduleHeight.getValue() + 1);
            float alphaAnimation = 1;

            boolean vanillaFont = fontValue.getValue().equals("Minecraft");
            float offset = fontValue.getValue().equals("Minecraft") ? 1 : 0;
            int textColor = org.eris.modules.impl.render.HUD.color(count).getRGB();
            int shadowColor = shadowMode.is("Normal") ? Color.BLACK.getRGB() : textColor;

            if (count == 0) {
                maxWidth = (int) (textWidth + 6);
            }

            switch (displayAnimation.getValue()) {
                case "MoveIn" -> {
                    if (flip) {
                        x -= (float) Math.abs((moduleAnimation.getOutput() - 1) * (screenWidth - (2 - textWidth)));
                    } else {
                        x += (float) Math.abs((moduleAnimation.getOutput() - 1) * (2 + textWidth));
                    }
                }

                case "ScaleIn" -> {
                    RenderUtil.scaleStart(x + getFont().getStringWidth(displayText) / 2f, y + heightVal / 2 - getFont().getHeight() / 2f, (float) moduleAnimation.getOutput());
                    alphaAnimation = (float) moduleAnimation.getOutput();
                }
            }

            if (moduleBackground.getValue()) {
                float finalX = x;
                final float opacity = backgroundAlpha.getValue().floatValue() * alphaAnimation;
                final float actualAlpha = Math.min(opacity, 0.5f);
                switch (backgroundMode.getValue()) {
                    case "Normal" -> {
                        RenderUtil.addBlur(() -> {
                            RenderUtil.scaleStart((float) ((double) finalX + getFont().getStringWidth(displayText) / 2f), y + heightVal / 2 - getFont().getHeight() / 2f, (float) moduleAnimation.getOutput());
                            Gui.drawRectNoCheck((float) ((double) finalX - 2), y - 4, textWidth + (flip ? 7 : 6), heightVal, shadowColor);
                            RenderUtil.scaleEnd();
                        });
                        RenderUtil.addBloom(() -> {
                            RenderUtil.scaleStart((float) ((double) finalX + getFont().getStringWidth(displayText) / 2f), y + heightVal / 2 - getFont().getHeight() / 2f, (float) moduleAnimation.getOutput());
                            Gui.drawRectNoCheck((float) ((double) finalX - 2), y - 4, textWidth + (flip ? 7 : 6), heightVal, shadowColor);
                            RenderUtil.scaleEnd();
                        });
                        Gui.drawRectNoCheck(finalX - 2, y - 4, textWidth + (flip ? 7 : 6), heightVal, ColorUtil.applyOpacity(new Color(20, 20, 20), opacity).getRGB());
                    }
                    case "GradientAlpha" -> RoundedUtil.drawGradientAlphaRect(finalX - 2, y - 4, textWidth + (flip ? 7 : 6), heightVal, flip, new Color(20, 20, 20, flip ? 150 : 120));
                    case "Colored" -> {
                        RenderUtil.addBlur(() -> {
                            RenderUtil.scaleStart((float) ((double) finalX + getFont().getStringWidth(displayText) / 2f), y + heightVal / 2 - getFont().getHeight() / 2f, (float) moduleAnimation.getOutput());
                            Gui.drawRectNoCheck((float) ((double) finalX - 2), y - 4, textWidth + (flip ? 7 : 6), heightVal, shadowColor);
                            RenderUtil.scaleEnd();
                        });
                        RenderUtil.addBloom(() -> {
                            RenderUtil.scaleStart((float) ((double) finalX + getFont().getStringWidth(displayText) / 2f), y + heightVal / 2 - getFont().getHeight() / 2f, (float) moduleAnimation.getOutput());
                            Gui.drawRectNoCheck((float) ((double) finalX - 2), y - 4, textWidth + (flip ? 7 : 6), heightVal, shadowColor);
                            RenderUtil.scaleEnd();
                        });
                        Gui.drawRectNoCheck(finalX - 2, y - 4, textWidth + (flip ? 7 : 6), heightVal, ColorUtil.applyOpacity(textColor, actualAlpha));
                    }
                }
            }

            switch (line.getValue()) {
                case "Top" -> {
                    if (count == 0) {
                        if (notReverse) {
                            Gui.drawRectNoCheck(x - 2, y - 5 + heightVal, textWidth + 6 - offset, 1, textColor);
                        } else {
                            Gui.drawRectNoCheck(x - 2, y - 5, textWidth + 6 - offset, 1, textColor);
                        }
                    }
                }

                case "Right" -> {
                    if (flip) {
                        Gui.drawRectNoCheck(x - 2, y - 4, 1, heightVal, textColor);
                    } else {
                        Gui.drawRectNoCheck(x + textWidth + 3, y - 4, 1, heightVal, textColor);
                    }
                }

                case "RightShort" -> {
                    if (flip) {
                        Gui.drawRectNoCheck(x - 2, y - 3, 1, heightVal - 2, textColor);
                    } else {
                        Gui.drawRectNoCheck(x + textWidth + 3, y - 3, 1, heightVal - 2, textColor);
                    }
                }
            }

            if (textShadow.getValue() && !vanillaFont) {
                getFont().drawString(displayText, x + 0.5f, y - 1 + getFont().getMiddleOfBox(heightVal) + 0.5f, ColorUtil.applyOpacity(textColor, alphaAnimation), true);
            }

            getFont().drawString(displayText, (int) (vanillaFont ?  x + 1 : x) + ((flip ? (vanillaFont ? 1 : 2) : 0)), (int) (y - 1 - (vanillaFont ? 2 : 1) + getFont().getMiddleOfBox(heightVal)), ColorUtil.applyOpacity(textColor, alphaAnimation), (vanillaFont && textShadow.getValue()));

            if (displayAnimation.getValue().equals("ScaleIn")) {
                RenderUtil.scaleEnd();
            }

            yOffset += notReverse ? (float) -(moduleAnimation.getOutput() * heightVal) : (float) (moduleAnimation.getOutput() * heightVal);
            ++count;
        }

        this.setWidth(maxWidth);
        this.setHeight((int) (count * (moduleHeight.getValue() + 1)));
    }

    @EventTarget
    public void onTick(EventTick event) {
        if (modules == null) {
            modules = new ArrayList<>(Client.instance.getModuleManager().getModuleMap().values());
            modules.removeIf(module -> (module.getCategory() == Category.Render || module.getCategory() == Category.HUD) && !unimportant.getValue());
        }

        modules.sort(Comparator.<Module>comparingDouble(module -> {
            String name = module.getName() + (!Objects.equals(module.getSuffix(), "") ? " " + module.getSuffix() : "");
            return getFont().getStringWidth(name);
        }).reversed());
    }

    private String formatModule(Module module) {
        String name = StringUtils.replace(module.getName(), " ", "");
        String formatText = "%s %s%s";
        String suffix = module.getSuffix();
        if (suffix == null || suffix.isEmpty()) {
            return name;
        } else {
            return String.format(formatText, name, EnumChatFormatting.GRAY, suffix);
        }
    }

    private FontRenderer getFont() {
        return switch (fontValue.getValue()) {
            case "Axiforma" -> switch (fontSize.getValue()) {
                case "16" -> FontManager.axiforma16;
                case "18" -> FontManager.axiforma18;
                case "20" -> FontManager.axiforma20;
                case "22" -> FontManager.axiforma22;
                default -> mc.fontRendererObj;
            };
            case "Tahoma" -> switch (fontSize.getValue()) {
                case "16" -> FontManager.tahoma16;
                case "18" -> FontManager.tahoma18;
                case "20" -> FontManager.tahoma20;
                case "22" -> FontManager.tahoma22;
                default -> mc.fontRendererObj;
            };
            case "Apple" -> switch (fontSize.getValue()) {
                case "16" -> FontManager.apple16;
                case "18" -> FontManager.apple18;
                case "20" -> FontManager.apple20;
                case "22" -> FontManager.apple22;
                default -> mc.fontRendererObj;
            };
            default -> mc.fontRendererObj;
        };
    }
}
