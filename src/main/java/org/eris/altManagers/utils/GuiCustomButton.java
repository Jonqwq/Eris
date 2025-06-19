package org.eris.altManagers.utils;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import org.eris.utils.fontRender.AWTFontRenderer;
import org.eris.utils.fontRender.FontManager;
import org.eris.utils.msic.MouseUtils;
import org.eris.utils.render.RoundedUtil;
import org.eris.utils.render.animation.Animation;
import org.eris.utils.render.animation.Direction;
import org.eris.utils.render.animation.impl.SmoothStepAnimation;
import org.jetbrains.annotations.NotNull;

import java.awt.*;

public class GuiCustomButton extends GuiButton {

    private final Animation hoverAnimation = new SmoothStepAnimation(400, 1);
    public AWTFontRenderer fontRenderer = FontManager.axiforma16;
    public float radius = 8;
    public Runnable clickAction;

    public GuiCustomButton(String text, int buttonId, float xPosition, float yPosition, float radius, AWTFontRenderer fontRenderer) {
        super(buttonId, (int) xPosition, (int) yPosition, 200, 20, text);
        this.radius = radius;
        this.fontRenderer = fontRenderer;
    }

    public GuiCustomButton(String text, int buttonId, float xPosition, float yPosition, float width, float height, float radius, AWTFontRenderer fontRenderer) {
        super(buttonId, (int) xPosition, (int) yPosition, (int) width, (int) height, text);
        this.radius = radius;
        this.fontRenderer = fontRenderer;
    }

    public GuiCustomButton(String text, int buttonId, float xPosition, float yPosition) {
        super(buttonId, (int) xPosition, (int) yPosition, 200, 20, text);
    }

    public GuiCustomButton(String buttonText,
                           int id,
                           int x,
                           int y,
                           int width,
                           int height,
                           int radius,
                           @NotNull AWTFontRenderer fontRenderer) {
        super(id, x, y, width, height, buttonText);
        this.radius = radius;
        this.fontRenderer = fontRenderer;
    }

    public void drawButton(int mouseX, int mouseY) {
        drawButton(Minecraft.getMinecraft(), mouseX, mouseY);
    }

    @Override
    public void drawButton(Minecraft mc, int mouseX, int mouseY) {

        boolean hovered = MouseUtils.isHovering(xPosition, yPosition, width, height, mouseX, mouseY);
        hoverAnimation.setDirection(hovered ? Direction.FORWARDS : Direction.BACKWARDS);
        Color rectColor = new Color(0, 0, 0, 128);
        RoundedUtil.drawRoundedRect(xPosition, yPosition, width, height, radius, rectColor);

        fontRenderer.drawCenteredString(displayString, xPosition + width / 2f, yPosition + fontRenderer.getMiddleOfBox(height) + 2, -1);
    }
}