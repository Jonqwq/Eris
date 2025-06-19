package org.eris.ui.hud.impl;

import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.scoreboard.Score;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.util.EnumChatFormatting;
import org.apache.commons.lang3.StringUtils;
import org.eris.Client;
import org.eris.modules.value.impl.BoolValue;
import org.eris.modules.value.impl.ModeValue;
import org.eris.ui.hud.HUD;
import org.eris.utils.render.ColorUtil;
import org.eris.utils.render.RenderUtil;
import org.eris.utils.render.RoundedUtil;

import java.awt.*;
import java.util.Collection;
import java.util.List;

public class Scoreboard extends HUD {
    private final ModeValue backgroundStyle = new ModeValue("Background Style", new String[]{"Normal", "GradientAlpha", "Colored"}, "Normal");
    private final BoolValue textShadow = new BoolValue("Text Shadow", false);
    private final BoolValue redNumbers = new BoolValue("Red Numbers", false);

    public Scoreboard() {
        super(90, 160, "Scoreboard");
    }

    @Override
    public void drawHUD(int posX, int posY, float partialTicks) {
        FontRenderer font = mc.fontRendererObj;

        ScoreObjective scoreObjective = this.getScoreObjective();

        if (scoreObjective == null) {
            return;
        }

        net.minecraft.scoreboard.Scoreboard scoreboard = scoreObjective.getScoreboard();
        Collection<Score> sortedScores = scoreboard.getSortedScores(scoreObjective);
        List<Score> list = Lists.newArrayList(Iterables.filter(sortedScores, score -> score.getPlayerName() != null && !score.getPlayerName().startsWith("#")));

        if (list.size() > 15) {
            sortedScores = Lists.newArrayList(Iterables.skip(list, sortedScores.size() - 15));
        } else {
            sortedScores = list;
        }

        int maxWidth = mc.fontRendererObj.getStringWidth(scoreObjective.getDisplayName());

        boolean domain = false;
        for (Score score : sortedScores) {
            ScorePlayerTeam playerTeam = scoreboard.getPlayersTeam(score.getPlayerName());
            String playerName = ScorePlayerTeam.formatPlayerName(playerTeam, score.getPlayerName()) + ":" + (redNumbers.getValue() ? " " + EnumChatFormatting.RED + score.getScorePoints() : "");

            if (!domain) {
                playerName = "quickmacro.com";
                domain = true;
            }

            maxWidth = Math.max(maxWidth, mc.fontRendererObj.getStringWidth(playerName));
        }

        if (!redNumbers.getValue()) {
            maxWidth += 4;
        }

        boolean flip = posX <= (new ScaledResolution(mc).getScaledWidth() - maxWidth) / 2f;
        final Color color = org.eris.modules.impl.render.HUD.color(1);
        int lineHeight = font.getHeight();
        int totalHeight = (sortedScores.size()) * lineHeight;
        int xEnd = posX + maxWidth;
        int yEnd = posY + totalHeight;
        int index = -1;

        this.setWidth(maxWidth);
        this.setHeight(totalHeight);

        for (Score score : sortedScores) {
            ++index;
            ScorePlayerTeam playerTeam = scoreboard.getPlayersTeam(score.getPlayerName());
            String playerName = ScorePlayerTeam.formatPlayerName(playerTeam, score.getPlayerName());

            int y = yEnd - index * lineHeight;
            int finalMaxWidth = maxWidth;

            switch (backgroundStyle.getValue()) {
                case "Normal" -> {
                    RenderUtil.addBlur(() -> RenderUtil.drawRectWH(posX, y, finalMaxWidth, lineHeight, Color.BLACK.getRGB()));
                    RenderUtil.addBloom(() -> RenderUtil.drawRectWH(posX, y, finalMaxWidth, lineHeight, Color.BLACK.getRGB()));
                    drawRect(posX, y, xEnd, y + lineHeight, 1342177280);
                }
                case "Colored" -> {
                    final int opacity = Client.instance.getModuleManager().getModule(org.eris.modules.impl.render.HUD.class).blurValue.getValue() ? ColorUtil.applyOpacity(color, 0.2f).getRGB() : 1342177280;
                    RenderUtil.addBlur(() -> RenderUtil.drawRectWH(posX, y, finalMaxWidth, lineHeight, Color.BLACK.getRGB()));
                    RenderUtil.addBloom(() -> RenderUtil.drawRectWH(posX, y, finalMaxWidth, lineHeight, color.getRGB()));
                    drawRect(posX, y, xEnd, y + lineHeight, opacity);
                }
                case "GradientAlpha" -> RoundedUtil.drawGradientAlphaRect(posX, y, finalMaxWidth, lineHeight, flip, new Color(20, 20, 20, 130));
            }

            if (index == 0) {
                font.drawString(EnumChatFormatting.GOLD + "QuickMarco.com", posX + 2, y, ColorUtil.applyOpacity(553648127, 1f), textShadow.getValue());
            } else {
                font.drawString(playerName, posX + 2, y, ColorUtil.applyOpacity(553648127, 1f), textShadow.getValue());
            }

            if (redNumbers.getValue()) {
                String scorePoint = EnumChatFormatting.RED + "" + score.getScorePoints();
                font.drawString(scorePoint, xEnd - font.getStringWidth(scorePoint), y, ColorUtil.applyOpacity(553648127, 1F), textShadow.getValue());
            }

            if (index == sortedScores.size() - 1) {
                String replaced = StringUtils.replace(StringUtils.replace(scoreObjective.getDisplayName(), "花雨庭", "Quick Macro"), "§c✿", "§c⌨");
                switch (backgroundStyle.getValue()) {
                    case "Normal" -> {
                        RenderUtil.addBlur(() -> RenderUtil.drawRectWH(posX, y - lineHeight - 1, finalMaxWidth, lineHeight + 1, Color.BLACK.getRGB()));
                        RenderUtil.addBloom(() -> RenderUtil.drawRectWH(posX, y - lineHeight - 1, finalMaxWidth, lineHeight + 1, Color.BLACK.getRGB()));
                        drawRect(posX, y - lineHeight - 1, xEnd, y, new Color(0, 0, 0, 110).getRGB());
                    }
                    case "Colored" -> {
                        final int opacity = Client.instance.getModuleManager().getModule(org.eris.modules.impl.render.HUD.class).blurValue.getValue() ? ColorUtil.applyOpacity(color, 0.2f).getRGB() : new Color(0, 0, 0, 110).getRGB();
                        RenderUtil.addBlur(() -> RenderUtil.drawRectWH(posX, y - lineHeight - 1, finalMaxWidth, lineHeight + 1, Color.BLACK.getRGB()));
                        RenderUtil.addBloom(() -> RenderUtil.drawRectWH(posX, y - lineHeight - 1, finalMaxWidth, lineHeight + 1, color.getRGB()));
                        drawRect(posX, y - lineHeight - 1, xEnd, y, opacity);
                    }
                    case "GradientAlpha" -> RoundedUtil.drawGradientAlphaRect(posX, y - lineHeight - 1, finalMaxWidth, lineHeight + 1, flip, new Color(20, 20, 20, 160));
                }
                font.drawString(replaced, posX + (float) maxWidth / 2 - (float) font.getStringWidth(replaced) / 2, y - lineHeight, ColorUtil.applyOpacity(553648127, 1f), textShadow.getValue());
            }
        }
    }

    private ScoreObjective getScoreObjective() {
        net.minecraft.scoreboard.Scoreboard worldScoreboard = mc.theWorld.getScoreboard();
        ScoreObjective scoreobjective = null;
        ScorePlayerTeam scoreplayerteam = worldScoreboard.getPlayersTeam(mc.thePlayer.getCommandSenderName());
        if (scoreplayerteam != null) {
            int colorIndex = scoreplayerteam.getChatFormat().getColorIndex();
            if (colorIndex >= 0) {
                scoreobjective = worldScoreboard.getObjectiveInDisplaySlot(3 + colorIndex);
            }
        }
        return scoreobjective != null ? scoreobjective : worldScoreboard.getObjectiveInDisplaySlot(1);
    }
}
