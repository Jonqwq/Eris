package org.eris.ui.hud.impl;

import net.minecraft.client.gui.GuiDisconnected;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.gui.GuiMultiplayer;
import net.minecraft.client.renderer.GlStateManager;
import org.eris.Client;
import org.eris.event.annotations.EventTarget;
import org.eris.event.impl.events.EventTick;
import org.eris.managers.impl.BanManager;
import org.eris.managers.impl.KillsManager;
import org.eris.modules.value.impl.ModeValue;
import org.eris.ui.hud.HUD;
import org.eris.utils.fontRender.FontManager;
import org.eris.utils.render.ColorUtil;
import org.eris.utils.render.RenderUtil;
import org.eris.utils.render.RoundedUtil;
import org.eris.utils.render.animation.Animation;
import org.eris.utils.render.animation.Direction;
import org.eris.utils.render.animation.impl.EaseOutExpo;

import java.awt.*;
import java.text.DecimalFormat;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class SessionInfo extends HUD {
    private final ModeValue sessionMode = new ModeValue("Mode", new String[]{"Eris", "Alaska", "Xylitol", "Simple"}, "Eris");
    private final Animation attackAnimation = new EaseOutExpo(800, 1.0);
    private final Animation blockAnimation = new EaseOutExpo(800, 1.0);
    private final Animation springAnimation = new EaseOutExpo(800, 1.0);
    private static long startTime = System.currentTimeMillis(), endTime = -1;

    public SessionInfo() {
        super(150, 20, "SessionInfo");
    }

    @Override
    public void drawHUD(int xPos, int yPos, float partialTicks) {
        final Color color = org.eris.modules.impl.render.HUD.color(1);
        final Color color4 = org.eris.modules.impl.render.HUD.color(4);
        final Color color8 = org.eris.modules.impl.render.HUD.color(8);
        final Color color16 = org.eris.modules.impl.render.HUD.color(16);
        final Color bgColor = new Color(0, 0, 0, 76);
        final Color white = Color.WHITE;

        switch (sessionMode.getValue()) {
            case "Simple" -> {
                setHeight(63);
                setWidth(160);
                RenderUtil.addBlur(() -> RoundedUtil.drawRoundedRect(xPos, yPos, width, height, 0, Color.BLACK));
                RenderUtil.addBloom(() -> RoundedUtil.drawRoundedRect(xPos, yPos, width, height, 0, Color.BLACK));
                RoundedUtil.drawRoundedRect(xPos, yPos, width, height, 0, bgColor);
                RoundedUtil.drawRoundedRect((float) xPos, (float) (yPos + 6), 0.8F, 8, 0, color);
                FontManager.icon18.drawStringDynamic("O", xPos + 5, yPos + 8, 1, 6);
                FontManager.museoSans20.drawStringDynamic("Session", xPos + 17, yPos + 7, 1, 6);
                GlStateManager.pushMatrix();
                RenderUtil.drawPlayerHead(xPos + 6.0f, yPos + 20, 35, 35, mc.thePlayer);
                GlStateManager.popMatrix();
                FontManager.axiforma20.drawString(mc.session.getUsername(), xPos + 46.0f, yPos + 28, -1);
                FontManager.axiforma18.drawString(sessionTime() + " - " + BanManager.bans + " Bans", xPos + 46.0f, (float) (yPos + 28 + FontManager.axiforma18.getHeight()), new Color(255, 255, 255, 160).getRGB());
            }

            case "Xylitol" -> {
                setWidth(150);
                setHeight(60);
                float y = yPos + 6f;
                float infoWidth = xPos + getWidth() - 6f;
                RenderUtil.drawRectWH(xPos, yPos, getWidth(), 1f, color.getRGB());
                RenderUtil.drawRectWH(xPos, yPos + 1f, getWidth(), getHeight() + 10, new Color(0, 0, 0, 100).getRGB());
                FontManager.greycliffCFBold20.drawStringDynamic("Info", xPos + 6f, y, 1, 6);
                y += FontManager.axiforma22.getHeight() + 1f;

                RenderUtil.addBlur(() -> RenderUtil.drawRectWH(xPos, yPos + 1f, getWidth(), getHeight() + 10, new Color(0, 0, 0, 255).getRGB()));
                RenderUtil.addBloom(() -> RenderUtil.drawRectWH(xPos, yPos + 1f, getWidth(), getHeight() + 10, new Color(0, 0, 0, 255).getRGB()));

                FontManager.axiforma16.drawString("User", xPos + 6f, y - 3, -1);
                FontManager.axiforma16.drawString(Client.getUser(), infoWidth - FontManager.axiforma16.getStringWidth(Client.getUser()), y - 3, -1);

                FontManager.axiforma16.drawString("Name", xPos + 6f, y + 10, -1);
                String name = mc.thePlayer.getNameClear();
                FontManager.axiforma16.drawString(name, infoWidth - FontManager.axiforma16.getStringWidth(name), y + 10, -1);
                y += FontManager.axiforma16.getHeight() + 2f;

                FontManager.axiforma16.drawString("Elapsed", xPos + 6f, y + 10, -1);
                String timeString = sessionTime();
                FontManager.axiforma16.drawString(timeString, infoWidth - FontManager.axiforma16.getStringWidth(timeString) + 3, y + 10, -1);
                y += FontManager.axiforma16.getHeight() + 2f;

                FontManager.axiforma16.drawString("Bans", xPos + 6f, y + 10, -1);
                String bans = String.valueOf(BanManager.bans);
                FontManager.axiforma16.drawString(bans, infoWidth - FontManager.axiforma16.getStringWidth(bans), y + 10, -1);
            }

            case "Alaska" -> {
                final Color opacity = Client.instance.getModuleManager().getModule(org.eris.modules.impl.render.HUD.class).blurValue.getValue() ? ColorUtil.applyOpacity(color, 0.25f) : bgColor;
                float deaths = KillsManager.deaths == 0 ? 1 : KillsManager.deaths;
                float kills = KillsManager.kills;
                final DecimalFormat df = new DecimalFormat("0.0");
                final String formattedKD = df.format(kills / deaths);

                RenderUtil.addBlur(() -> {
                    RoundedUtil.drawIsoscelesTrapezoid(xPos + 14, yPos, FontManager.greycliffCFBold22.getStringWidth("Session State") + 29f, 17f, 8f, Color.BLACK);
                    RenderUtil.drawRectWH(xPos + 1f, yPos + 19f, 103f, 60f, Color.BLACK.getRGB());
                });

                RenderUtil.addBloom(() -> {
                    RoundedUtil.drawRightTrapezoid(xPos + 1f, yPos, FontManager.greycliffCFBold22.getStringWidth("Session State") + 42.5f, 17f, 8f, false, color);
                    RenderUtil.drawRectWH(xPos + 1f, yPos + 19f, 103f, 60f, color.getRGB());
                });

                RoundedUtil.drawGradientRightTrapezoid(xPos + 1f, yPos, 14f, 17f, 8f, true, color, color4, color8, color16);
                RoundedUtil.drawIsoscelesTrapezoid(xPos + 14, yPos, FontManager.greycliffCFBold22.getStringWidth("Session State") + 29f, 17f, 8f, opacity);
                RoundedUtil.drawParallelogram(FontManager.greycliffCFBold22.getStringWidth("Session State") + xPos + 50f, yPos, 1.5f, 17f, -8f, color);
                RenderUtil.drawRectWH(xPos + 1f, yPos + 19f, 103f, 60f, opacity.getRGB());

                FontManager.icon29.drawString("O", xPos + 4f, yPos + 5f, white.getRGB());
                FontManager.greycliffCFBold22.drawStringDynamic("Session State", xPos + 32, yPos + 4, 1, 6);

                FontManager.axiforma18.drawString("Play Time: " + sessionTime(), xPos + 7, yPos + 25, white.getRGB());
                FontManager.axiforma18.drawString("Name: " + mc.session.getUsername(), xPos + 7, yPos + 39, white.getRGB());
                FontManager.axiforma18.drawString("K/D: " + formattedKD, xPos + 7, yPos + 53, white.getRGB());
                FontManager.axiforma18.drawString("Bans: " + BanManager.bans, xPos + 7, yPos + 66, white.getRGB());

                this.setWidth(105);
                this.setHeight(70);
            }

            case "Eris" -> {
                final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("hh:mm a", Locale.US);
                final String formattedTime = LocalTime.now().format(formatter);

                RenderUtil.addBlur(() -> RoundedUtil.drawRoundedRect(xPos, yPos, 140, 60, 15f, white));
                RenderUtil.addBloom(() -> RoundedUtil.drawRoundedRect(xPos, yPos, 140, 60, 15f, new Color(255, 255, 255, 150)));

                RoundedUtil.drawRoundedRect(xPos, yPos, 140, 60, 15f, new Color(200, 200, 200, 64));
                RoundedUtil.drawRoundPlayerHead(xPos + 91, yPos + 12, 36, 36, 10f, mc.thePlayer);

                if (mc.gameSettings.keyBindAttack.isKeyDown()) {
                    attackAnimation.setDirection(Direction.FORWARDS);
                } else {
                    attackAnimation.setDirection(Direction.BACKWARDS);
                }

                if (mc.thePlayer.isBlocking() || mc.thePlayer.isUsingItem()) {
                    blockAnimation.setDirection(Direction.FORWARDS);
                } else {
                    blockAnimation.setDirection(Direction.BACKWARDS);
                }

                if (mc.thePlayer.isSprinting()) {
                    springAnimation.setDirection(Direction.FORWARDS);
                } else {
                    springAnimation.setDirection(Direction.BACKWARDS);
                }

                attackAnimation.setDuration(200);
                blockAnimation.setDuration(200);
                springAnimation.setDuration(200);

                int addX = 0;
                for (int i = 0; i < 5; ++i) {
                    RoundedUtil.drawRoundedRect(xPos + addX + 11, yPos + 9, 10, 10, 3.5f, getBg(i));
                    addX += 15;
                }

                double offset = -mc.thePlayer.hurtTime * 23;

                FontManager.icon29.drawString(mc.thePlayer.isInWater() || mc.thePlayer.isInLava() ? "w" : "q", xPos + 11, yPos + 10.5f, white.getRGB());
                FontManager.icon29.drawString("P", xPos + 26, yPos + 10f, ColorUtil.getColor(255, (int) (255 + offset), (int) (255 + offset)));
                FontManager.icon29.drawString("O", xPos + 41, yPos + 10.5f, white.getRGB());
                FontManager.icon29.drawString("k", xPos + 56, yPos + 10f, white.getRGB());
                FontManager.icon29.drawString(mc.theWorld.getWorldTime() > 15000 ? "t" : "f", xPos + 71, yPos + 10.5f, white.getRGB());
                FontManager.axiformaBold35.drawString(mc.session.getUsername(), xPos + 10, yPos + 30, new Color(200, 200, 200, 100).getRGB());
                FontManager.axiforma20.drawString(formattedTime, xPos + 7, yPos + 43, new Color(255, 255, 255, 200).getRGB());

                this.setWidth(160);
                this.setHeight(60);
            }
        }
    }

    private Color getBg(int i) {
        Color bg = new Color(200, 200, 200, 64);

        if (i == 0) {
            int animate = (int) springAnimation.getOutput();
            int k = 200 - animate * 150;
            bg = new Color(k, k, k, Math.max(animate * 100, 64));
        } else if (i == 2) {
            int animate = (int) attackAnimation.getOutput();
            int k = 200 - animate * 150;
            bg = new Color(k, k, k, Math.max(animate * 100, 64));
        } else if (i == 3) {
            int animate = (int) blockAnimation.getOutput();
            int k = 200 - animate * 150;
            bg = new Color(k, k, k, Math.max(animate * 100, 64));
        }

        return bg;
    }

    @EventTarget
    public void onTick(EventTick event) {
        if (endTime == -1 && ((!mc.isSinglePlayer() && mc.getCurrentServerData() == null) || mc.currentScreen instanceof GuiMainMenu || mc.currentScreen instanceof GuiMultiplayer || mc.currentScreen instanceof GuiDisconnected)) {
            endTime = System.currentTimeMillis();
        } else if (endTime != -1 && (mc.isSinglePlayer() || mc.getCurrentServerData() != null)) {
            startTime = System.currentTimeMillis();
            endTime = -1;
        }
    }

    public static long getTimeDiff() {
        return (endTime == -1 ? System.currentTimeMillis() : endTime) - startTime;
    }

    public static String sessionTime() {
        int elapsedTime = (int) getTimeDiff() / 1000;
        String days = elapsedTime > 86400 ? elapsedTime / 86400 + "d " : "";
        elapsedTime = !days.isEmpty() ? elapsedTime % 86400 : elapsedTime;
        String hours = elapsedTime > 3600 ? elapsedTime / 3600 + "h " : "";
        elapsedTime = !hours.isEmpty() ? elapsedTime % 3600 : elapsedTime;
        String minutes = elapsedTime > 60 ? elapsedTime / 60 + "m " : "";
        elapsedTime = !minutes.isEmpty() ? elapsedTime % 60 : elapsedTime;
        String seconds = elapsedTime > 0 ? elapsedTime + "s " : "";
        return days + hours + minutes + seconds;
    }
}
