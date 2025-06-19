package org.eris.ui.gui.clientMenu.normal;

import org.eris.Client;
import org.eris.modules.Category;
import org.eris.modules.Module;
import org.eris.utils.fontRender.FontManager;
import org.eris.utils.render.RenderUtil;
import org.eris.utils.render.RoundedUtil;
import org.eris.utils.render.animation.AnimationUtil;
import org.eris.utils.render.animation.impl.OutputAnimation;
import org.lwjgl.input.Mouse;

import java.awt.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;

/**
 * @author xiatian233, ChengFeng
 */
public class CategoryPanel {
    private final Category category;
    private final OutputAnimation animation = new OutputAnimation(0);
    ArrayList<ModuleRender> moduleRenders;
    int width;
    int height;
    int moduleY;
    int roundIndexY;
    int xPosition;
    int yPosition;
    int animateTarget = 0;
    int alphaTarget = 0;
    int nowAlpha = 0;
    int scroll = 0;
    int targetScroll = 0;
    private boolean extended = false;

    public CategoryPanel(Category category) {
        this.category = category;
        moduleRenders = new ArrayList<>();
        for (Module m : Client.instance.getModuleManager().getModsByCategory(category).stream().sorted(Comparator.comparing(Module::getName)).toList()) {
            moduleRenders.add(new ModuleRender(m));
        }
    }

    public void setExtended(boolean value) {
        extended = value;

        if (extended) {
            animateTarget = 200;
            alphaTarget = 255;
        } else {
            animateTarget = 0;
            alphaTarget = 0;
        }
    }

    public void drawScreen(int mouseX, int mouseY, int x, int y, int alpha) {
        width = 100;
        height = 20;
        moduleY = 0;
        roundIndexY = 0;
        xPosition = x;
        yPosition = y;
        for (ModuleRender moduleRender : moduleRenders) {
            roundIndexY += FontManager.axiforma18.getHeight() + 7;
            if (moduleRender.canSetValue) {
                roundIndexY += moduleRender.index;
            }
        }
        animation.animate(animateTarget, 0.2f);

        RoundedUtil.drawRoundedRect(x, y, width, height + (int) animation.getOutput(), 3f, new Color(0, 0, 0, alpha));
        FontManager.axiforma20.drawString(category.name(), x + (float) width / 2 - (float) FontManager.axiforma20.getStringWidth(category.name()) / 2, y + (float) height / 2 - (float) FontManager.axiforma20.getHeight() / 2, -1);

        nowAlpha = (int) AnimationUtil.animate(alphaTarget, nowAlpha, 0.1);
        RenderUtil.drawRect(x + 5, y + 19, x + width - 5, y + 20, new Color(255, 255, 255, nowAlpha).getRGB());

        if (mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height + animation.getOutput()) {
            int wheel = Mouse.getDWheel();
            if (wheel != 0) {
                if (wheel > 0) {
                    targetScroll += 15;
                } else targetScroll -= 15;

                if (targetScroll > 0) targetScroll = 0;
            }
        }

        scroll = (int) AnimationUtil.animate(targetScroll, scroll, 0.9);

        RenderUtil.startGlScissor(x, y + 20, width, (int) (height + animation.getOutput()) - 20);
        for (ModuleRender moduleRender : moduleRenders) {
            moduleRender.settingAnimation.animate(moduleY, 20);
            moduleRender.draw(mouseX, mouseY, x, y + scroll, (int) moduleRender.settingAnimation.getOutput());
            moduleY += FontManager.axiforma18.getHeight() + 7;
            if (moduleRender.canSetValue) {
                moduleY += moduleRender.index;
            }
        }
        RenderUtil.stopGlScissor();
    }

    public void drawShader(int x, int y) {
        RoundedUtil.drawRoundedRect(x, y, width, height + (int) animation.getOutput(), 3f, new Color(0, 0, 0, 255));
    }

    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        if (mouseX >= xPosition && mouseX <= xPosition + width && mouseY >= yPosition + 20 && mouseY <= yPosition + height + animation.getOutput() - 3) {
            for (ModuleRender moduleRender : moduleRenders) {
                moduleRender.mouseClicked(mouseButton);
            }
        }

        if (mouseX >= xPosition && mouseX <= xPosition + width && mouseY >= yPosition && mouseY <= yPosition + 20 && mouseButton == 1) {
            setExtended(!extended);
        }
    }
}
