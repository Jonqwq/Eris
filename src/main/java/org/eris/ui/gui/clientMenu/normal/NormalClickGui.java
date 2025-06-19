package org.eris.ui.gui.clientMenu.normal;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import org.eris.Client;
import org.eris.modules.Category;
import org.eris.utils.MSTimer;
import org.eris.utils.fontRender.FontManager;
import org.eris.utils.msic.MinecraftInstance;
import org.eris.utils.render.RenderUtil;
import org.eris.utils.render.animation.Direction;
import org.eris.utils.render.animation.impl.EaseBackIn;
import org.lwjgl.input.Keyboard;

import java.io.IOException;
import java.util.ArrayList;

/**
 * @author xiatian233 && ChengFeng
 */
public class NormalClickGui extends GuiScreen implements MinecraftInstance {
    private final EaseBackIn easeBackIn = new EaseBackIn(500, 1F, 1.5F);
    private final MSTimer timer = new MSTimer();
    private final MSTimer startTimer = new MSTimer();
    private final ScaledResolution sr = new ScaledResolution(MinecraftInstance.mc);
    public int indexX;
    public int indexY;
    ArrayList<CategoryPanel> categoryPanels;
    private int openIndex = 0;
    private boolean shouldDo = true;
    private boolean shouldClose = false;

    public NormalClickGui() {
        categoryPanels = new ArrayList<>();
        for (Category category : Category.values()) {
            categoryPanels.add(new CategoryPanel(category));
        }
        easeBackIn.setDirection(Direction.BACKWARDS);
    }

    @Override
    public void initGui() {
        easeBackIn.setDirection(Direction.FORWARDS);

        timer.reset();
        startTimer.reset();
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        if (easeBackIn.finished(Direction.BACKWARDS)) {
            Minecraft.getMinecraft().displayGuiScreen(null);
            return;
        }
        indexY = 40;
        indexX = 110;

        if (shouldClose && startTimer.hasTimePassed(categoryPanels.size() * 50L)) {
            easeBackIn.setDirection(Direction.BACKWARDS);
        }

        if (!shouldClose || startTimer.hasTimePassed(categoryPanels.size() * 50L)) {
            RenderUtil.scaleStart(sr.getScaledWidth() / 2f, sr.getScaledHeight() / 2f, (float) easeBackIn.getOutput());
        }
        for (CategoryPanel categoryPanel : categoryPanels) {
            categoryPanel.drawScreen(mouseX, mouseY, indexX, indexY, (int) (120 * easeBackIn.getOutput()));
            indexX += 110;
        }
        if (!shouldClose || startTimer.hasTimePassed(categoryPanels.size() * 50L)) {
            RenderUtil.scaleEnd();
        }

        if (startTimer.hasTimePassed(500)) {
            if (shouldDo && timer.hasTimePassed(100)) {
                categoryPanels.get(openIndex).setExtended(true);
                openIndex++;
                if (openIndex == categoryPanels.size()) {
                    openIndex = categoryPanels.size() - 1;
                    shouldDo = false;
                }
                timer.reset();
            }
        }

        if (shouldClose && timer.hasTimePassed(50)) {
            categoryPanels.get(openIndex).setExtended(false);
            openIndex--;
            if (openIndex == -1) {
                openIndex = 0;
                shouldClose = false;
            }
            timer.reset();
        }

        String text = "按下Ctrl + 想要绑定的键位来绑定按键,按下Delete来删除键位";
        FontManager.axiforma20.drawString(text, (float) sr.getScaledWidth() / 2 - (float) FontManager.axiforma20.getStringWidth(text) / 2, sr.getScaledHeight() - FontManager.axiforma20.getHeight() - 40, -1);
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        for (CategoryPanel categoryPanel : categoryPanels) {
            categoryPanel.mouseClicked(mouseX, mouseY, mouseButton);
        }
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) {
        if (keyCode == Keyboard.KEY_ESCAPE) {
            Client.instance.getConfigManager().saveModuleConfig("modules.json");
            timer.reset();
            shouldClose = true;
            startTimer.reset();
        }
    }

    @Override
    public void onGuiClosed() {
        Client.instance.getConfigManager().saveAllConfig();
    }
}
