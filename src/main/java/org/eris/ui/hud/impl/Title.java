package org.eris.ui.hud.impl;

import net.minecraft.client.Minecraft;
import org.eris.Client;
import org.eris.event.annotations.EventTarget;
import org.eris.event.impl.events.EventPreRender;
import org.eris.event.impl.events.EventTick;
import org.eris.modules.value.impl.BoolValue;
import org.eris.modules.value.impl.ModeValue;
import org.eris.ui.hud.HUD;
import org.eris.utils.client.ConnectionUtil;
import org.eris.utils.fontRender.FontManager;
import org.eris.utils.render.ColorUtil;
import org.eris.utils.render.RenderUtil;
import org.eris.utils.render.RoundedUtil;

import java.awt.*;

public class Title extends HUD {
    private final ModeValue titleMode = new ModeValue("Title Mode", new String[]{"Simple", "Old", "Xylitol", "Eris", "Alaska"}, "Simple");
    private final BoolValue dynamic = new BoolValue("Dynamic", false, () -> titleMode.is("Eris"));
    private final StringBuilder markStrBuilder = new StringBuilder();
    int updateTick;
    int charIndex;
    boolean backward;

    public Title() {
        super(50, 20, "Title");
    }

    @Override
    public void drawHUD(int x, int y, float partialTicks) {
        String clientName = org.eris.modules.impl.render.HUD.clientName.getValue();
        final Color color = org.eris.modules.impl.render.HUD.color(1);
        final Color color4 = org.eris.modules.impl.render.HUD.color(4);
        final Color color8 = org.eris.modules.impl.render.HUD.color(8);
        final Color color16 = org.eris.modules.impl.render.HUD.color(16);
        final Color bgColor = new Color(0, 0, 0, 76);

        switch (this.titleMode.getValue()) {
            case "Simple" -> {
                String name = markStrBuilder.toString();
                int strWidth = FontManager.museoSans20.getStringWidth(name) + FontManager.material18.getStringWidth("\uEB13");
                int userWidth = FontManager.axiforma20.getStringWidth(Client.getUser());
                width = Math.max(strWidth + 20, userWidth + 30);
                int height = FontManager.museoSans20.getHeight() + FontManager.axiforma20.getHeight() + 2;
                RenderUtil.addBlur(() -> RenderUtil.drawRectWH(x, y, width, height, -1));
                RenderUtil.addBloom(() -> RenderUtil.drawRectWH(x, y, width, height, Color.BLACK.getRGB()));
                RenderUtil.drawRectWH(x, y, width, height, bgColor.getRGB());
                RenderUtil.drawRectWH(x, y + 5, 1.2, 8, color.getRGB());
                int iconX = x + 5;
                int strX = x + 19;
                float userX = x + (float) (width - userWidth) / 2 + 4.0f;
                int iconY = y + 8;
                int strY = y + 6;
                int userY = y + 16;
                FontManager.material18.drawStringDynamic("\uEB13", iconX, iconY, 1, 6);
                FontManager.museoSans20.drawStringDynamic(name, strX, strY, 1, 6);
                FontManager.axiforma18.drawString(Client.getUser(), userX, userY, -1);
            }

            case "Alaska" -> {
                final Color opacity = Client.instance.getModuleManager().getModule(org.eris.modules.impl.render.HUD.class).blurValue.getValue() ? ColorUtil.applyOpacity(color, 0.25f) : bgColor;
                final String text = Client.getUser()  + " | " + Minecraft.getDebugFPS() + "fps | " + ConnectionUtil.getRemoteIp();
                final int clientNameWidth = FontManager.greycliffCFBold20.getStringWidth(Client.name);
                final int textWidth = FontManager.axiforma18.getStringWidth(text);

                RenderUtil.addBlur(() -> {
                    RoundedUtil.drawRightTrapezoid(x + 2f, y, 11f, 16f, 8f, true, Color.BLACK);
                    RoundedUtil.drawIsoscelesTrapezoid(FontManager.axiforma18.getStringWidth(Client.name) + x + 28f, y, 12f + textWidth, 16f, 8f, Color.BLACK);
                });

                RenderUtil.addBloom(() -> RoundedUtil.drawRightTrapezoid(x + 1f, y, 39f + FontManager.greycliffCFBold20.getStringWidth(Client.name) + textWidth, 16f, 8f, false, color));

                RenderUtil.drawRectWH(x + 1f, y, 1f, 16F, color.getRGB());
                RoundedUtil.drawRightTrapezoid(x + 2f, y, 11f, 16f, 8f, true, opacity);
                RoundedUtil.drawGradientParallelogram(x + 13f, y, FontManager.greycliffCFBold20.getStringWidth(Client.name) + 15f, 16f, 8f, color, color4, color8, color16);
                RoundedUtil.drawIsoscelesTrapezoid(FontManager.axiforma18.getStringWidth(Client.name) + x + 28f, y, 12f + textWidth, 16f, 8f, opacity);
                RoundedUtil.drawParallelogram(FontManager.axiforma18.getStringWidth(Client.name) + x + 46f + textWidth, y, 1.5f, 16f, -8f, color);

                FontManager.icon36.drawString("x", x + 3f, y + 2f, color.getRGB());
                FontManager.greycliffCFBold22.drawString(Client.name, clientNameWidth + x + 10f,  y + 3f, Color.WHITE.getRGB());
                FontManager.axiforma18.drawString(text, FontManager.greycliffCFBold20.getStringWidth(Client.name) + x + 38f, y + 4.5f, Color.WHITE.getRGB());
            }

            case "Xylitol" -> {
                String title = String.format(" |  %s  |  fps:%s  |  %s", Client.getUser(), Minecraft.getDebugFPS(), Client.version);
                float width = FontManager.axiforma18.getStringWidth(title) + FontManager.axiforma18.getStringWidth(clientName) + 8;
                RenderUtil.addBlur(() -> RenderUtil.drawRect(x, y + 1, width + x + 7, FontManager.axiforma20.getHeight() + y + 3, Color.BLACK.getRGB()));
                RenderUtil.addBloom(() -> RenderUtil.drawRect(x, y + 1, width + x + 7, FontManager.axiforma20.getHeight() + y + 3, Color.BLACK.getRGB()));
                RenderUtil.drawRect(x, y + 1, width + x + 7, FontManager.axiforma20.getHeight() + y + 3, new Color(0, 0, 0, 100).getRGB());
                RenderUtil.drawRectWH(x, y, width + 6, 1, color.getRGB());

                FontManager.axiforma20.drawStringDynamic(clientName, x + 5, y + 4.5f, 1, 6);
                FontManager.axiforma18.drawString(title, x + 7 + FontManager.axiforma20.getStringWidth(clientName), y + 5.5f, -1);
            }

            case "Eris" -> {
                String displayString = this.dynamic.getValue() ? getDynamicString(System.currentTimeMillis() / 2) : clientName;
                RenderUtil.addBloom(() -> FontManager.borel70.drawStringDynamic(displayString, x, y, 1, 6));
                FontManager.borel70.drawStringDynamic(displayString, x, y, 1, 6);
            }

            case "Old" -> {
                String text = Client.getUser() + " | FPS : " + Minecraft.getDebugFPS() + " | Yaw: " + (int) mc.thePlayer.rotationYaw % 360 + " | Pitch: " + (int) mc.thePlayer.rotationPitch;
                int otRectX = FontManager.axiforma14.getStringWidth(text) + x + 6;
                RenderUtil.drawRoundedRect(x, y + 1.0f, otRectX, y + 14.0f, 4, new Color(0, 0, 0, 150).getRGB());
                RenderUtil.drawRoundedRect(x, y, otRectX, y + 2.0f, 4, color.getRGB());

                FontManager.axiforma14.drawStringWithShadow(text, x + 3.0f, y + 6.0f, new Color(255, 255, 255).getRGB());
            }
        }
    }

    @EventTarget
    public void onTick(EventTick event) {
        String clientName = org.eris.modules.impl.render.HUD.clientName.getValue();

        if (dynamic.getValue()) {
            updateTick++;

            if (updateTick > 5) {
                updateTick = 0;

                if (backward) {
                    charIndex--;
                    if (charIndex <= 0) {
                        backward = false;
                    }
                } else {
                    charIndex++;
                    if (charIndex >= clientName.length()) {
                        backward = true;
                        charIndex = clientName.length();
                    }
                }
                try {
                    markStrBuilder.setLength(0);

                    if (!clientName.isEmpty()) {
                        markStrBuilder.append(clientName, 0, charIndex);
                    }
                } catch (IndexOutOfBoundsException exception) {
                    // empty
                }
            }
        }
    }

    @EventTarget
    public void onPreRender(EventPreRender event) {
        String clientName = org.eris.modules.impl.render.HUD.clientName.getValue();
        if (updateTick == 10) {
            if (backward && charIndex > 0) {
                markStrBuilder.deleteCharAt(charIndex - 1);
                charIndex--;
            } else if (charIndex < clientName.length()) {
                markStrBuilder.append(clientName.charAt(charIndex));
                charIndex++;
            }

            if (charIndex <= 0) {
                backward = false;
            } else if (charIndex >= clientName.length()) {
                backward = true;
            }

            updateTick = 0;
        }
    }

    private String getDynamicString(long currentTimeMillis) {
        String name = org.eris.modules.impl.render.HUD.clientName.getValue();
        int changeInterval = 200;
        int length = name.length();
        long timeInCycle = currentTimeMillis / changeInterval % (2L * length);

        int visibleLength;
        if (timeInCycle < length) {
            visibleLength = length - (int) timeInCycle;
        } else {
            visibleLength = (int) (timeInCycle - length);
        }

        return name.substring(0, visibleLength);
    }
}
