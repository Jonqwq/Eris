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

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import org.eris.utils.fontRender.AWTFontRenderer;
import org.eris.utils.fontRender.FontManager;
import org.eris.utils.render.RenderUtil;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public abstract class AbstractGroup extends Gui {

    protected final AWTFontRenderer titleFontRenderer;
    protected final String title;
    protected boolean hidden;

    protected int xPosition;
    protected final int yPosition;
    protected final int width;
    protected final int height;

    protected AbstractGroup(@Nullable String title,
                            int xPosition,
                            int yPosition,
                            int width,
                            int height,
                            @NotNull AWTFontRenderer titleFontRenderer) {
        this.title = title != null && !(title = title.trim()).isEmpty() ? title : null;
        this.xPosition = xPosition;
        this.yPosition = yPosition;
        this.width = width;
        this.height = height;
        this.titleFontRenderer = titleFontRenderer;
    }

    protected AbstractGroup(String title, int xPosition, int yPosition, int width, int height) {
        this(title, xPosition, yPosition, width, height, FontManager.axiformaBold35);
    }

    public void drawGroup(Minecraft mc, int mouseX, int mouseY) {
        if (this.hidden) return;

        RenderUtil.drawRect(this.xPosition, this.yPosition, this.width, this.height, 0xD2FFFFFF);

        if (this.title != null) {
            this.titleFontRenderer.drawString(this.title, this.xPosition + (this.width - this.titleFontRenderer.getStringWidth(this.title)) / 2.0F, this.yPosition + 4, 0);
        }
    }
}
