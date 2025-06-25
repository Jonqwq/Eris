package org.eris.ui.hud.impl;

import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.scoreboard.ScorePlayerTeam;
import org.eris.ui.hud.HUD;
import org.eris.utils.fontRender.AWTFontRenderer;
import org.eris.utils.fontRender.FontManager;
import org.eris.utils.render.RenderUtil;
import org.eris.utils.render.RoundedUtil;
import org.eris.utils.rotation.RotationUtil;
import org.eris.utils.target.TargetUtils;

import java.awt.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * @author Jon_awa
 * @since 25/1/27
 * @version 1.0
 */
public class PlayerTracker extends HUD {
    private float realWidth = 140;

    public PlayerTracker() {
        super(170, 70, "PlayerTracker");
    }

    @Override
    public void drawHUD(int posX, int posY, float partialTicks) {
        final List<EntityPlayer> players = new ArrayList<>(mc.theWorld.playerEntities.stream().filter(player -> TargetUtils.selectedTarget(player, true)).toList());
        final AWTFontRenderer font18 = FontManager.axiforma18;
        final AWTFontRenderer font14 = FontManager.axiforma14;
        float realX;

        players.sort(Comparator.comparingDouble(player -> RotationUtil.getDistanceToEntity(player, mc.thePlayer)));

        RenderUtil.addBlur(() -> RoundedUtil.drawRoundedRect(posX, posY, realWidth, 70, 15, Color.WHITE));
        RenderUtil.addBloom(() -> RoundedUtil.drawRoundedRect(posX, posY, realWidth, 70, 15, new Color(255, 255, 255, 150)));
        RoundedUtil.drawRoundedRect(posX, posY, realWidth, 70, 15, new Color(200, 200, 200, 64));

        if (!players.isEmpty()) {
            final EntityPlayer player = players.get(0);
            final String playerName = this.getPlayerName(player);
            final String distance = (int) RotationUtil.getDistanceToEntity(player, mc.thePlayer) + "m";
            float healthPresent = player.getHealth() / player.getMaxHealth();
            int stringWidth = font18.getStringWidth(playerName);
            final Color color = healthPresent > 0.5 ? new Color(63, 157, 4, 150) : (healthPresent > 0.25 ? new Color(255, 144, 2, 150) : new Color(168, 1, 1, 150));
            float angleDifference = RotationUtil.getAngleDifference(RotationUtil.toRotation(RotationUtil.getCenter(player.getEntityBoundingBox()), true).getYaw(), mc.thePlayer.rotationYaw) % 360;
            float centerX = posX + 10 + stringWidth / 2f;
            float centerY = posY + 55;

            RoundedUtil.drawRoundPlayerHead(posX + stringWidth / 2f + 4, posY + 10, 12, 12, 3, (AbstractClientPlayer) player);
            RenderUtil.drawCircle(posX + stringWidth / 2f + 10, posY + 16, 11, 3, 0, 360, new Color(20, 20, 20, 100));
            RenderUtil.drawCircle(posX + stringWidth / 2f + 10, posY + 16, 11, 3, 270, 360 * healthPresent + 270, color);
            font18.drawString(playerName, posX + 10, posY + 30, -1);
            font14.drawCenteredString(distance, posX + 10 + stringWidth / 2f, posY + 43, -1);

            GlStateManager.pushMatrix();
            GlStateManager.translate(centerX + 1, centerY + 4, 0);
            GlStateManager.rotate(angleDifference, 0.0f, 0.0f, 1.0f);
            GlStateManager.translate(-centerX - 1, -centerY - 4, 0);
            FontManager.icon29.drawCenteredString("v", centerX, centerY, -1);
            GlStateManager.popMatrix();

            this.realWidth = 110 + Math.max(40, stringWidth + 40);
            realX = Math.max(posX + 45, posX + stringWidth + 15);
        } else {
            this.drawDefault(posX, posY);
            this.realWidth = 170;
            realX = posX + 40;
        }

        if (players.size() >= 2) {
            final EntityPlayer player = players.get(1);
            int stringWidth = font18.getStringWidth(this.getPlayerName(player));
            this.draw(posY, realX, player);
            this.realWidth = realWidth + Math.max(40, stringWidth) - 40;
            realX = Math.max(realX + 35, realX + stringWidth + 5);
        } else {
            this.drawDefault((int) realX, posY);
            realX = realX + 40;
        }

        if (players.size() >= 3) {
            final EntityPlayer player = players.get(2);
            int stringWidth = font18.getStringWidth(this.getPlayerName(player));
            this.draw(posY, realX, player);
            this.realWidth = realWidth + Math.max(40, stringWidth) - 40;
            realX = Math.max(realX + 35, realX + stringWidth + 5);
        } else {
            this.drawDefault((int) realX, posY);
            realX = realX + 40;
        }

        if (players.size() >= 4) {
            final EntityPlayer player = players.get(3);
            int stringWidth = font18.getStringWidth(this.getPlayerName(player));
            this.draw(posY, realX, player);
            this.realWidth = realWidth + Math.max(40, stringWidth) - 40;
        } else {
            this.drawDefault((int) realX, posY);
        }

        this.setWidth((int) realWidth);
    }

    private void draw(int y, float x, EntityPlayer player) {
        final String playerName = this.getPlayerName(player);
        final String distance = (int) RotationUtil.getDistanceToEntity(player, mc.thePlayer) + "m";
        int stringWidth = FontManager.axiforma18.getStringWidth(playerName);
        float healthPresent = player.getHealth() / player.getMaxHealth();
        final Color color = healthPresent > 0.5 ? new Color(63, 157, 4, 150) : (healthPresent > 0.25 ? new Color(255, 144, 2, 150) : new Color(168, 1, 1, 150));
        float angleDifference = RotationUtil.getAngleDifference(RotationUtil.toRotation(RotationUtil.getCenter(player.getEntityBoundingBox()), true).getYaw(), mc.thePlayer.rotationYaw) % 360;
        float centerX = x + stringWidth / 2f;
        float centerY = y + 55;

        RoundedUtil.drawRoundPlayerHead(x + stringWidth / 2f - 6, y + 10, 12, 12, 3, (AbstractClientPlayer) player);
        RenderUtil.drawCircle(x + stringWidth / 2f, y + 16, 11, 3, 0, 360, new Color(20, 20, 20, 100));
        RenderUtil.drawCircle(x + stringWidth / 2f, y + 16, 11, 3, 270, 360 * healthPresent + 270, color);
        FontManager.axiforma18.drawString(playerName, x, y + 30, -1);
        FontManager.axiforma14.drawCenteredString(distance, x + stringWidth / 2f, y + 43, -1);

        GlStateManager.pushMatrix();
        GlStateManager.translate(centerX + 1, centerY + 4, 0);
        GlStateManager.rotate(angleDifference, 0.0f, 0.0f, 1.0f);
        GlStateManager.translate(-centerX - 1, -centerY - 4, 0);
        FontManager.icon29.drawCenteredString("v", centerX, centerY, -1);
        GlStateManager.popMatrix();
    }

    private void drawDefault(int x, int y) {
        RoundedUtil.drawRoundedRect(x + 19, y + 10, 12, 12, 3, new Color(200, 200, 200, 64));
        RenderUtil.drawCircle(x + 25, y + 16, 11, 3, 0, 360, new Color(20, 20, 20, 100));
        RoundedUtil.drawRoundedRect(x + 10, y + 33, 30, 2, 1, new Color(200, 200, 200, 64));
        RoundedUtil.drawRoundedRect(x + 20, y + 43, 10, 2, 1, new Color(200, 200, 200, 64));
        RoundedUtil.drawRoundedRect(x + 23.5f, y + 53.5f, 3, 3, 1, new Color(200, 200, 200, 64));
    }

    private String getPlayerName(EntityPlayer player) {
        return player.getDisplayName() != null ? player.getDisplayName().getFormattedText() : ScorePlayerTeam.formatPlayerName(player.getTeam(), player.getGameProfile().getName());
    }
}
