/*
 * MoonLight Hacked Client
 *
 * A free and open-source hacked client for Minecraft.
 * Developed using Minecraft's resources.
 *
 * Repository: https://github.com/randomguy3725/MoonLight
 *
 * Author(s): [Randumbguy & wxdbie & opZywl & MukjepScarlet & lucas & eonian]
 */
package org.eris.altManagers.group;

import lombok.Getter;
import net.minecraft.client.Minecraft;
import org.eris.utils.fontRender.AWTFontRenderer;
import org.eris.utils.render.RenderUtil;

import java.awt.*;


@Getter
public class GuiRoundedGroup extends AbstractGroup {
    protected final int radius;

    public GuiRoundedGroup(String title, int xPosition, int yPosition, int width, int height, int radius, AWTFontRenderer titleFontRenderer) {
        super(title, xPosition, yPosition, width, height, titleFontRenderer);
        this.radius = radius;
    }

    public GuiRoundedGroup(String title, int xPosition, int yPosition, int width, int height, int radius) {
        super(title, xPosition, yPosition, width, height);
        this.radius = radius;
    }

    @Override
    public void drawGroup(Minecraft mc, int mouseX, int mouseY) {
        if (this.hidden) return;

        RenderUtil.drawRoundedRect(this.xPosition, this.yPosition, this.width, this.height, this.radius, new Color(0, 0, 0, 80).getRGB());

        if (this.title != null) {
            this.titleFontRenderer.drawString(this.title, this.xPosition + (this.width - this.titleFontRenderer.getStringWidth(this.title)) / 2.0F, this.yPosition + 4, new Color(198, 198, 198).getRGB());
        }
    }
}
