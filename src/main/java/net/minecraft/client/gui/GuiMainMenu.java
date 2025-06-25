package net.minecraft.client.gui;

import net.minecraft.client.shader.Framebuffer;
import net.minecraft.src.Config;
import org.eris.Client;
import org.eris.ui.gui.alt.GuiAccountManager;
import org.eris.utils.fontRender.FontManager;
import org.eris.utils.msic.MouseUtils;
import org.eris.utils.render.RenderUtil;
import org.eris.utils.render.RoundedUtil;
import org.eris.utils.render.animation.AnimationUtil;
import org.eris.utils.render.animation.impl.GuiDisplayAnimation;
import org.eris.utils.render.shader.KawaseBloom;
import org.eris.utils.render.shader.KawaseBlur;

import java.awt.*;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Locale;

/**
 * @author Jon_awa
 * @since 25/4/23
 */
public class GuiMainMenu extends GuiScreen {
    private Framebuffer stencilFramebuffer = new Framebuffer(1, 1, false);
    private final ArrayList<Runnable> bloomTasks;
    private final ArrayList<Runnable> blurTasks;
    private final float[] animation;

    public GuiMainMenu() {
        this.bloomTasks = new ArrayList<>();
        this.blurTasks = new ArrayList<>();
        this.animation = new float[]{0, 0, 0, 0, 0};
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        ScaledResolution sr = new ScaledResolution(mc);
        LocalDateTime currentDateTime = LocalDateTime.now();
        DateTimeFormatter time = DateTimeFormatter.ofPattern("HH:mm", Locale.US);
        DateTimeFormatter date = DateTimeFormatter.ofPattern("EEEE, MMMM dd", Locale.US);
        int width = sr.getScaledWidth();
        int height = sr.getScaledHeight();

        Client.instance.getVideoPlayer().render(width, height);

        this.bloomTasks.add(() -> {
            FontManager.axiformaExtraBold28.drawCenteredString(currentDateTime.format(date), (float) width / 2, (float) height / 7 - 18, -1);
            FontManager.axiformaExtraBold100.drawCenteredString(currentDateTime.format(time), (float) width / 2, (float) height / 7, -1);
            FontManager.axiforma20.drawString(Client.name + " " + Client.version, 5, height - FontManager.axiforma20.getHeight() * 3 - 4, -1);
            FontManager.axiforma20.drawString("Minecraft 1.8.9", 5, height - FontManager.axiforma20.getHeight() * 2 - 3, -1);
            FontManager.axiforma20.drawString(Config.getOptifineVersion(), 5, height - FontManager.axiforma20.getHeight() - 2, -1);
            FontManager.axiforma20.drawString("©Mojang Studios. Do not distribute!", width - FontManager.axiforma20.getStringWidth("©Mojang Studios. Do not distribute! ") - 4, height - FontManager.axiforma20.getHeight() - 2, -1);
            FontManager.axiforma22.drawCenteredString("Single", width / 2f - 160, height - 40, -1);
            FontManager.axiforma22.drawCenteredString("Multi", width / 2f - 80, height - 40, -1);
            FontManager.axiforma22.drawCenteredString("Alts", width / 2f, height - 40, -1);
            FontManager.axiforma22.drawCenteredString("Options", width / 2f + 80, height - 40, -1);
            FontManager.axiforma22.drawCenteredString("Exit", width / 2f + 160, height - 40, -1);
        });

        this.blurTasks.add(() -> {
            RoundedUtil.drawRoundedRect(width / 2 - 200, height - 60, 400, 50, 16, Color.BLACK);
            FontManager.axiformaExtraBold28.drawCenteredString(currentDateTime.format(date), (float) width / 2, (float) height / 7 - 18, -1);
            FontManager.axiformaExtraBold100.drawCenteredString(currentDateTime.format(time), (float) width / 2, (float) height / 7, -1);
        });

        this.drawBlur();

        this.animation[0] = AnimationUtil.smooth(this.animation[0], MouseUtils.isHovering(width / 2f - 200, height - 60, 80, 50, mouseX, mouseY) ? 60 : 0, 0.1f);
        this.animation[1] = AnimationUtil.smooth(this.animation[1], MouseUtils.isHovering(width / 2f - 120, height - 60, 80, 50, mouseX, mouseY) ? 60 : 0, 0.1f);
        this.animation[2] = AnimationUtil.smooth(this.animation[2], MouseUtils.isHovering(width / 2f - 40, height - 60, 80, 50, mouseX, mouseY) ? 60 : 0, 0.1f);
        this.animation[3] = AnimationUtil.smooth(this.animation[3], MouseUtils.isHovering(width / 2f + 40, height - 60, 80, 50, mouseX, mouseY) ? 60 : 0, 0.1f);
        this.animation[4] = AnimationUtil.smooth(this.animation[4], MouseUtils.isHovering(width / 2f + 120, height - 60, 80, 50, mouseX, mouseY) ? 60 : 0, 0.1f);

        RoundedUtil.drawRoundedRect(width / 2 - 200, height - 60, 400, 50, 16, new Color(0, 0, 0, 10));
        RoundedUtil.drawRoundedRect(width / 2f - 190, height - 50, 60, 30, 11, new Color(200, 200, 200, (int) this.animation[0]));
        RoundedUtil.drawRoundedRect(width / 2f - 110, height - 50, 60, 30, 11, new Color(200, 200, 200, (int) this.animation[1]));
        RoundedUtil.drawRoundedRect(width / 2f - 30, height - 50, 60, 30, 11, new Color(200, 200, 200, (int) this.animation[2]));
        RoundedUtil.drawRoundedRect(width / 2f + 50, height - 50, 60, 30, 11, new Color(200, 200, 200, (int) this.animation[3]));
        RoundedUtil.drawRoundedRect(width / 2f + 130, height - 50, 60, 30, 11, new Color(200, 200, 200, (int) this.animation[4]));

        this.drawBloom();

        FontManager.axiformaExtraBold28.drawCenteredString(currentDateTime.format(date), (float) width / 2, (float) height / 7 - 18, new Color(255, 255, 255, 220).getRGB());
        FontManager.axiformaExtraBold100.drawCenteredString(currentDateTime.format(time), (float) width / 2, (float) height / 7, new Color(255, 255, 255, 220).getRGB());

        FontManager.axiforma20.drawString(Client.name + " " + Client.version, 5, height - FontManager.axiforma20.getHeight() * 3 - 4, new Color(255, 255, 255, 220).getRGB());
        FontManager.axiforma20.drawString("Minecraft 1.8.9", 5, height - FontManager.axiforma20.getHeight() * 2 - 3, new Color(255, 255, 255, 220).getRGB());
        FontManager.axiforma20.drawString(Config.getOptifineVersion(), 5, height - FontManager.axiforma20.getHeight() - 2, new Color(255, 255, 255, 220).getRGB());
        FontManager.axiforma20.drawString("©Mojang Studios. Do not distribute!", width - FontManager.axiforma20.getStringWidth("©Mojang Studios. Do not distribute! ") - 4, height - FontManager.axiforma20.getHeight() - 2, new Color(255, 255, 255, 220).getRGB());

        FontManager.axiforma22.drawCenteredString("Single", width / 2f - 160, height - 40, new Color(255, 255, 255, 220).getRGB());
        FontManager.axiforma22.drawCenteredString("Multi", width / 2f - 80, height - 40, new Color(255, 255, 255, 220).getRGB());
        FontManager.axiforma22.drawCenteredString("Alts", width / 2f, height - 40, new Color(255, 255, 255, 220).getRGB());
        FontManager.axiforma22.drawCenteredString("Options", width / 2f + 80, height - 40, new Color(255, 255, 255, 220).getRGB());
        FontManager.axiforma22.drawCenteredString("Exit", width / 2f + 160, height - 40, new Color(255, 255, 255, 220).getRGB());
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        if (MouseUtils.isHovering(width / 2f - 200, height - 60, 400, 50, mouseX, mouseY)) {
            if (MouseUtils.isHovering(width / 2f - 200, height - 60, 80, 50, mouseX, mouseY)) {
                GuiDisplayAnimation.displayGuiScreen(new GuiSelectWorld(this));
            } else if (MouseUtils.isHovering(width / 2f - 120, height - 60, 80, 50, mouseX, mouseY)) {
                GuiDisplayAnimation.displayGuiScreen(new GuiMultiplayer(this));
            } else if (MouseUtils.isHovering(width / 2f - 40, height - 60, 80, 50, mouseX, mouseY)) {
                GuiDisplayAnimation.displayGuiScreen(new GuiAccountManager(this));
            } else if (MouseUtils.isHovering(width / 2f + 40, height - 60, 80, 50, mouseX, mouseY)) {
                GuiDisplayAnimation.displayGuiScreen(new GuiOptions(this, this.mc.gameSettings));
            } else if (MouseUtils.isHovering(width / 2f + 120, height - 60, 80, 50, mouseX, mouseY)) {
                this.mc.shutdown();
            }
        }
    }

    private void drawBlur() {
        if (!mc.gameSettings.ofFastRender) {
            stencilFramebuffer = RenderUtil.createFrameBuffer(stencilFramebuffer);
            stencilFramebuffer.framebufferClear();
            stencilFramebuffer.bindFramebuffer(false);

            for (Runnable runnable : this.blurTasks) {
                runnable.run();
            }
            this.blurTasks.clear();

            stencilFramebuffer.unbindFramebuffer();
            KawaseBlur.renderBlur(stencilFramebuffer.framebufferTexture, 2, 3);
        }
    }

    private void drawBloom() {
        if (!this.mc.gameSettings.ofFastRender) {
            this.stencilFramebuffer = RenderUtil.createFrameBuffer(this.stencilFramebuffer);
            this.stencilFramebuffer.framebufferClear();
            this.stencilFramebuffer.bindFramebuffer(false);

            for (Runnable runnable : this.bloomTasks) {
                runnable.run();
            }
            this.bloomTasks.clear();

            this.stencilFramebuffer.unbindFramebuffer();
            KawaseBloom.renderBloom(this.stencilFramebuffer.framebufferTexture, 3, 1);
        }
    }
}
