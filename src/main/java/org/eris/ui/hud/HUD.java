package org.eris.ui.hud;

import lombok.Getter;
import lombok.Setter;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import org.eris.Client;
import org.eris.modules.Category;
import org.eris.modules.Module;
import org.eris.utils.fontRender.FontManager;
import org.eris.utils.msic.MinecraftInstance;
import org.lwjgl.input.Mouse;

import java.awt.*;

public abstract class HUD extends Gui implements MinecraftInstance {
    @Getter
    private final String name;
    @Getter
    @Setter
    public int height;
    @Setter
    @Getter
    public int width;
    @Getter
    public boolean drag = false;
    public Module module;
    public int alpha = 100;
    @Setter
    @Getter
    private int posX = 0;
    @Setter
    @Getter
    private int posY = 0;
    private float dragX;
    private float dragY;

    public HUD(int width, int height, String name) {
        Client.instance.getEventManager().register(this);
        this.height = height;
        this.width = width;
        this.name = name;
        this.module = new Module(name, Category.HUD);
    }

    public boolean isHovering(int mouseX, int mouseY) {
        return mouseX >= this.posX && mouseX <= this.posX + this.width && mouseY >= this.posY && mouseY <= this.posY + this.height;
    }

    public abstract void drawHUD(int var1, int var2, float var3);

    public void doDrag(int mouseX, int mouseY) {
        if (this.drag && this.module.isState()) {
            if (!Mouse.isButtonDown(0)) {
                this.drag = false;
            }
            this.posX = (int) ((float) mouseX - this.dragX);
            this.posY = (int) ((float) mouseY - this.dragY);
        }
    }

    public void mouseClick(int mouseX, int mouseY, int button) {
        if (mouseX > this.posX && mouseX < this.posX + this.width && mouseY > this.posY - 2 && mouseY < this.posY + this.height && this.module.isState()) {
            if (button == 1) {
                this.module.toggle();
            }
            if (button == 0) {
                this.drag = true;
                this.dragX = mouseX - this.posX;
                this.dragY = mouseY - this.posY;
            }
        }
    }

    public void draw(float partialTicks) {
        GlStateManager.resetColor();
        this.drawHUD(this.posX, this.posY, partialTicks);
    }

    public void renderTag() {
        if (!this.module.isState()) {
            return;
        }
        FontManager.axiforma18.drawString(this.name, this.posX, this.posY - FontManager.axiforma16.getHeight(), new Color(255, 255, 255, this.alpha).getRGB());
    }
}
