package net.minecraft.client.gui;

import com.google.common.collect.ComparisonChain;
import com.google.common.collect.Ordering;
import com.mojang.authlib.GameProfile;

import java.util.Comparator;
import java.util.List;

import lombok.Setter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EnumPlayerModelParts;
import net.minecraft.scoreboard.IScoreObjectiveCriteria;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.MathHelper;
import net.minecraft.world.WorldSettings;
import org.eris.Client;
import org.eris.managers.impl.DynamicIslandManager;
import org.eris.utils.dynamicIsland.PriorityUtil;

public class GuiPlayerTabOverlay extends Gui {
    private static final Ordering<NetworkPlayerInfo> NETWORK_PLAYER_INFO_ORDERING = Ordering.from(new GuiPlayerTabOverlay.PlayerComparator());
    private final Minecraft mc;
    private final GuiIngame guiIngame;
    @Setter
    private IChatComponent footer;
    @Setter
    private IChatComponent header;

    /**
     * The last time the playerlist was opened (went from not being renderd, to being rendered)
     */
    private long lastTimeOpened;

    /**
     * Weither or not the playerlist is currently being rendered
     */
    private boolean isBeingRendered;

    public GuiPlayerTabOverlay(Minecraft mcIn, GuiIngame guiIngameIn) {
        this.mc = mcIn;
        this.guiIngame = guiIngameIn;
    }

    /**
     * Returns the name that should be renderd for the player supplied
     */
    public String getPlayerName(NetworkPlayerInfo networkPlayerInfoIn) {
        return networkPlayerInfoIn.getDisplayName() != null ? networkPlayerInfoIn.getDisplayName().getFormattedText() : ScorePlayerTeam.formatPlayerName(networkPlayerInfoIn.getPlayerTeam(), networkPlayerInfoIn.getGameProfile().getName());
    }

    /**
     * Called by GuiIngame to update the information stored in the playerlist, does not actually render the list,
     * however.
     *
     * @param willBeRendered True if the playerlist is intended to be renderd subsequently.
     */
    public void updatePlayerList(boolean willBeRendered) {
        if (willBeRendered && !this.isBeingRendered) {
            this.lastTimeOpened = Minecraft.getSystemTime();
        }

        this.isBeingRendered = willBeRendered;
    }

    /**
     * Renders the playerlist, its background, headers and footers.
     */
    public void renderPlayerList(int width, Scoreboard scoreboardIn, ScoreObjective scoreObjectiveIn) {
        NetHandlerPlayClient nethandlerplayclient = this.mc.thePlayer.sendQueue;
        List<NetworkPlayerInfo> list = NETWORK_PLAYER_INFO_ORDERING.sortedCopy(nethandlerplayclient.getPlayerInfoMap());
        int maxWidth = 0;
        int maxHeight = 0;

        for (NetworkPlayerInfo networkplayerinfo : list) {
            int nameWidth = this.mc.fontRendererObj.getStringWidth(this.getPlayerName(networkplayerinfo));
            maxWidth = Math.max(maxWidth, nameWidth);

            if (scoreObjectiveIn != null && scoreObjectiveIn.getRenderType() != IScoreObjectiveCriteria.EnumRenderType.HEARTS) {
                nameWidth = this.mc.fontRendererObj.getStringWidth(" " + scoreboardIn.getValueFromObjective(networkplayerinfo.getGameProfile().getName(), scoreObjectiveIn).getScorePoints());
                maxHeight = Math.max(maxHeight, nameWidth);
            }
        }

        list = list.subList(0, Math.min(list.size(), 80));
        int totalPlayers = list.size();
        int rowsPerColumn = totalPlayers;
        int columns;

        for (columns = 1; rowsPerColumn > 20; rowsPerColumn = (totalPlayers + columns - 1) / columns) {
            ++columns;
        }

        boolean showAvatars = this.mc.isIntegratedServerRunning() || this.mc.getNetHandler().getNetworkManager().getIsencrypted();
        int l;

        if (scoreObjectiveIn != null) {
            if (scoreObjectiveIn.getRenderType() == IScoreObjectiveCriteria.EnumRenderType.HEARTS) {
                l = 90;
            } else {
                l = maxHeight;
            }
        } else {
            l = 0;
        }

        int i1 = Math.min(columns * ((showAvatars ? 9 : 0) + maxWidth + l + 13), width - 50) / columns;
        int j1 = width / 2 - (i1 * columns + (columns - 1) * 5) / 2;
        int renderY = 10;
        int totalWidth = i1 * columns + (columns - 1) * 5;
        List<String> list1 = null;
        List<String> list2 = null;

        if (this.header != null) {
            list1 = this.mc.fontRendererObj.listFormattedStringToWidth(this.header.getFormattedText(), width - 50);

            for (String s : list1) {
                totalWidth = Math.max(totalWidth, this.mc.fontRendererObj.getStringWidth(s));
            }
        }

        if (this.footer != null) {
            list2 = this.mc.fontRendererObj.listFormattedStringToWidth(this.footer.getFormattedText(), width - 50);

            for (String s2 : list2) {
                totalWidth = Math.max(totalWidth, this.mc.fontRendererObj.getStringWidth(s2));
            }
        }

        if (list1 != null) {
            drawRect(width / 2 - totalWidth / 2 - 1, renderY - 1, width / 2 + totalWidth / 2 + 1, renderY + list1.size() * this.mc.fontRendererObj.FONT_HEIGHT, Integer.MIN_VALUE);

            for (String s3 : list1) {
                int i2 = this.mc.fontRendererObj.getStringWidth(s3);
                this.mc.fontRendererObj.drawStringWithShadow(s3, (float) (width / 2 - i2 / 2), (float) renderY, -1);
                renderY += this.mc.fontRendererObj.FONT_HEIGHT;
            }

            ++renderY;
        }

        drawRect(width / 2 - totalWidth / 2 - 1, renderY - 1, width / 2 + totalWidth / 2 + 1, renderY + rowsPerColumn * 9, Integer.MIN_VALUE);

        for (int k4 = 0; k4 < totalPlayers; ++k4) {
            int l4 = k4 / rowsPerColumn;
            int i5 = k4 % rowsPerColumn;
            int j2 = j1 + l4 * i1 + l4 * 5;
            int k2 = renderY + i5 * 9;
            drawRect(j2, k2, j2 + i1, k2 + 8, 553648127);
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.enableAlpha();
            GlStateManager.enableBlend();
            GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);

            if (k4 < list.size()) {
                NetworkPlayerInfo networkPlayerInfo = list.get(k4);
                String s1 = this.getPlayerName(networkPlayerInfo);
                GameProfile gameprofile = networkPlayerInfo.getGameProfile();

                if (showAvatars) {
                    EntityPlayer entityplayer = this.mc.theWorld.getPlayerEntityByUUID(gameprofile.getId());
                    boolean flag1 = entityplayer != null && entityplayer.isWearing(EnumPlayerModelParts.CAPE) && (gameprofile.getName().equals("Dinnerbone") || gameprofile.getName().equals("Grumm"));
                    this.mc.getTextureManager().bindTexture(networkPlayerInfo.getLocationSkin());
                    int l2 = 8 + (flag1 ? 8 : 0);
                    int i3 = 8 * (flag1 ? -1 : 1);
                    Gui.drawScaledCustomSizeModalRect(j2, k2, 8.0F, (float) l2, 8, i3, 8, 8, 64.0F, 64.0F);

                    if (entityplayer != null && entityplayer.isWearing(EnumPlayerModelParts.HAT)) {
                        int j3 = 8 + (flag1 ? 8 : 0);
                        int k3 = 8 * (flag1 ? -1 : 1);
                        Gui.drawScaledCustomSizeModalRect(j2, k2, 40.0F, (float) j3, 8, k3, 8, 8, 64.0F, 64.0F);
                    }

                    j2 += 9;
                }

                if (networkPlayerInfo.getGameType() == WorldSettings.GameType.SPECTATOR) {
                    s1 = EnumChatFormatting.ITALIC + s1;
                    this.mc.fontRendererObj.drawStringWithShadow(s1, (float) j2, (float) k2, -1862270977);
                } else {
                    this.mc.fontRendererObj.drawStringWithShadow(s1, (float) j2, (float) k2, -1);
                }

                if (scoreObjectiveIn != null && networkPlayerInfo.getGameType() != WorldSettings.GameType.SPECTATOR) {
                    int k5 = j2 + maxWidth + 1;
                    int l5 = k5 + l;

                    if (l5 - k5 > 5) {
                        this.drawScoreboardValues(scoreObjectiveIn, k2, gameprofile.getName(), k5, l5, networkPlayerInfo);
                    }
                }

                this.drawPing(i1, j2 - (showAvatars ? 9 : 0), k2, networkPlayerInfo);
            }
        }

        if (list2 != null) {
            renderY = renderY + rowsPerColumn * 9 + 1;
            drawRect(width / 2 - totalWidth / 2 - 1, renderY - 1, width / 2 + totalWidth / 2 + 1, renderY + list2.size() * this.mc.fontRendererObj.FONT_HEIGHT, Integer.MIN_VALUE);

            for (String s4 : list2) {
                int j5 = this.mc.fontRendererObj.getStringWidth(s4);
                this.mc.fontRendererObj.drawStringWithShadow(s4, (float) (width / 2 - j5 / 2), (float) renderY, -1);
                renderY += this.mc.fontRendererObj.FONT_HEIGHT;
            }
        }
    }

    public void addDynamicIslandPlayerList(int width, Scoreboard scoreboardIn, ScoreObjective scoreObjectiveIn) {
        float[] renderSize = this.getRenderSize(width, scoreboardIn, scoreObjectiveIn);

        Client.instance.getManagers().getManager(DynamicIslandManager.class).addContent(() -> {
            NetHandlerPlayClient nethandlerplayclient = this.mc.thePlayer.sendQueue;
            List<NetworkPlayerInfo> list = NETWORK_PLAYER_INFO_ORDERING.sortedCopy(nethandlerplayclient.getPlayerInfoMap());
            int maxWidth = 0;
            int maxHeight = 0;

            for (NetworkPlayerInfo networkplayerinfo : list) {
                int nameWidth = this.mc.fontRendererObj.getStringWidth(this.getPlayerName(networkplayerinfo));
                maxWidth = Math.max(maxWidth, nameWidth);

                if (scoreObjectiveIn != null && scoreObjectiveIn.getRenderType() != IScoreObjectiveCriteria.EnumRenderType.HEARTS) {
                    nameWidth = this.mc.fontRendererObj.getStringWidth(" " + scoreboardIn.getValueFromObjective(networkplayerinfo.getGameProfile().getName(), scoreObjectiveIn).getScorePoints());
                    maxHeight = Math.max(maxHeight, nameWidth);
                }
            }

            list = list.subList(0, Math.min(list.size(), 80));
            int totalPlayers = list.size();
            int rowsPerColumn = totalPlayers;
            int columns;

            for (columns = 1; rowsPerColumn > 20; rowsPerColumn = (totalPlayers + columns - 1) / columns) {
                ++columns;
            }

            int l;

            if (scoreObjectiveIn != null) {
                if (scoreObjectiveIn.getRenderType() == IScoreObjectiveCriteria.EnumRenderType.HEARTS) {
                    l = 90;
                } else {
                    l = maxHeight;
                }
            } else {
                l = 0;
            }

            int listWidth = Math.min(columns * (9 + maxWidth + l + 13), width - 50) / columns;
            int totalWidth = listWidth * columns + (columns - 1) * 5;
            int renderX = (int) ((renderSize[0] + 18 - totalWidth) / 2);
            int renderY = 10;
            List<String> headTexts = null;
            List<String> footerTexts = null;

            if (this.header != null) {
                headTexts = this.mc.fontRendererObj.listFormattedStringToWidth(this.header.getFormattedText(), width - 50);

                for (String text : headTexts) {
                    totalWidth = Math.max(totalWidth, this.mc.fontRendererObj.getStringWidth(text));
                }
            }

            if (this.footer != null) {
                footerTexts = this.mc.fontRendererObj.listFormattedStringToWidth(this.footer.getFormattedText(), width - 50);

                for (String text : footerTexts) {
                    totalWidth = Math.max(totalWidth, this.mc.fontRendererObj.getStringWidth(text));
                }
            }

            if (headTexts != null) {
                for (String text : headTexts) {
                    int stringWidth = this.mc.fontRendererObj.getStringWidth(text);
                    this.mc.fontRendererObj.drawString(text, (int) (renderSize[0] / 2 -  (float) stringWidth / 2) + 10, renderY, -1);
                    renderY += this.mc.fontRendererObj.getHeight();
                }

                ++renderY;
            }

            for (int i = 0; i < totalPlayers; ++i) {
                int xIndex = i / rowsPerColumn;
                int yIndex = i % rowsPerColumn;
                int x = renderX + xIndex * listWidth + xIndex * 5;
                int y = renderY + yIndex * 12;
                GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
                GlStateManager.enableAlpha();
                GlStateManager.enableBlend();
                GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);

                if (i < list.size()) {
                    NetworkPlayerInfo networkPlayerInfo = list.get(i);
                    String name = this.getPlayerName(networkPlayerInfo);
                    GameProfile gameprofile = networkPlayerInfo.getGameProfile();

                    EntityPlayer entityplayer = this.mc.theWorld.getPlayerEntityByUUID(gameprofile.getId());
                    boolean flag1 = entityplayer != null && entityplayer.isWearing(EnumPlayerModelParts.CAPE) && (gameprofile.getName().equals("Dinnerbone") || gameprofile.getName().equals("Grumm"));
                    this.mc.getTextureManager().bindTexture(networkPlayerInfo.getLocationSkin());
                    int l2 = 8 + (flag1 ? 8 : 0);
                    int i3 = 8 * (flag1 ? -1 : 1);
                    Gui.drawScaledCustomSizeModalRect(x, y, 8.0F, (float) l2, 8, i3, 8, 8, 64.0F, 64.0F);

                    if (entityplayer != null && entityplayer.isWearing(EnumPlayerModelParts.HAT)) {
                        int j3 = 8 + (flag1 ? 8 : 0);
                        int k3 = 8 * (flag1 ? -1 : 1);
                        Gui.drawScaledCustomSizeModalRect(x, y, 40.0F, (float) j3, 8, k3, 8, 8, 64.0F, 64.0F);
                    }

                    x += 9;

                    if (networkPlayerInfo.getGameType() == WorldSettings.GameType.SPECTATOR) {
                        name = EnumChatFormatting.ITALIC + name;
                        this.mc.fontRendererObj.drawString(name, x, y, -1862270977);
                    } else {
                        this.mc.fontRendererObj.drawString(name, x, y, -1);
                    }

                    if (scoreObjectiveIn != null && networkPlayerInfo.getGameType() != WorldSettings.GameType.SPECTATOR) {
                        int k5 = x + maxWidth + 1;
                        int l5 = k5 + l;

                        if (l5 - k5 > 5) {
                            this.drawScoreboardValues(scoreObjectiveIn, y, gameprofile.getName(), k5, l5, networkPlayerInfo);
                        }
                    }

                    this.drawPing(listWidth, x - 9, y, networkPlayerInfo);
                }
            }

            if (footerTexts != null) {
                renderY = renderY + rowsPerColumn * 12 + 1;

                for (String text : footerTexts) {
                    int stringWidth = this.mc.fontRendererObj.getStringWidth(text);
                    this.mc.fontRendererObj.drawString(text, (int) (renderSize[0] / 2 - (float) stringWidth / 2) + 10, renderY, -1);
                    renderY += this.mc.fontRendererObj.getHeight();
                }
            }
        }, (int) renderSize[0] + 17, (int) (renderSize[1] + 3), PriorityUtil.SUPREME);
    }

    private float[] getRenderSize(int width, Scoreboard scoreboardIn, ScoreObjective scoreObjectiveIn) {
        NetHandlerPlayClient nethandlerplayclient = this.mc.thePlayer.sendQueue;
        List<NetworkPlayerInfo> list = NETWORK_PLAYER_INFO_ORDERING.sortedCopy(nethandlerplayclient.getPlayerInfoMap());
        int maxWidth = 0;
        int maxHeight = 0;

        for (NetworkPlayerInfo networkplayerinfo : list) {
            int nameWidth = this.mc.fontRendererObj.getStringWidth(this.getPlayerName(networkplayerinfo));
            maxWidth = Math.max(maxWidth, nameWidth);

            if (scoreObjectiveIn != null && scoreObjectiveIn.getRenderType() != IScoreObjectiveCriteria.EnumRenderType.HEARTS) {
                nameWidth = this.mc.fontRendererObj.getStringWidth(" " + scoreboardIn.getValueFromObjective(networkplayerinfo.getGameProfile().getName(), scoreObjectiveIn).getScorePoints());
                maxHeight = Math.max(maxHeight, nameWidth);
            }
        }

        list = list.subList(0, Math.min(list.size(), 80));
        int totalPlayers = list.size();
        int rowsPerColumn = totalPlayers;
        int columns;

        for (columns = 1; rowsPerColumn > 20; rowsPerColumn = (totalPlayers + columns - 1) / columns) {
            ++columns;
        }

        int l;

        if (scoreObjectiveIn != null) {
            if (scoreObjectiveIn.getRenderType() == IScoreObjectiveCriteria.EnumRenderType.HEARTS) {
                l = 90;
            } else {
                l = maxHeight;
            }
        } else {
            l = 0;
        }

        int listWidth = Math.min(columns * (9 + maxWidth + l + 13), width - 50) / columns;
        int totalHeight = 10;
        int totalWidth = listWidth * columns + (columns - 1) * 5;
        List<String> headTexts = null;
        List<String> footerTexts = null;

        if (this.header != null) {
            headTexts = this.mc.fontRendererObj.listFormattedStringToWidth(this.header.getFormattedText(), width - 50);

            for (String text : headTexts) {
                totalWidth = Math.max(totalWidth, this.mc.fontRendererObj.getStringWidth(text));
            }
        }

        if (this.footer != null) {
            footerTexts = this.mc.fontRendererObj.listFormattedStringToWidth(this.footer.getFormattedText(), width - 50);

            for (String text : footerTexts) {
                totalWidth = Math.max(totalWidth, this.mc.fontRendererObj.getStringWidth(text));
            }
        }

        if (headTexts != null) {
            totalHeight += this.mc.fontRendererObj.getHeight() * (headTexts.size()) + 1;
        }

        totalHeight = totalHeight + rowsPerColumn * 12 + 1;

        if (footerTexts != null) {
            totalHeight += this.mc.fontRendererObj.getHeight() * footerTexts.size() + 4;
        }

        return new float[]{totalWidth, totalHeight};
    }

    protected void drawPing(int p_175245_1_, int p_175245_2_, int p_175245_3_, NetworkPlayerInfo networkPlayerInfoIn) {
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        this.mc.getTextureManager().bindTexture(icons);
        int j;

        if (networkPlayerInfoIn.getResponseTime() < 0) {
            j = 5;
        } else if (networkPlayerInfoIn.getResponseTime() < 150) {
            j = 0;
        } else if (networkPlayerInfoIn.getResponseTime() < 300) {
            j = 1;
        } else if (networkPlayerInfoIn.getResponseTime() < 600) {
            j = 2;
        } else if (networkPlayerInfoIn.getResponseTime() < 1000) {
            j = 3;
        } else {
            j = 4;
        }

        this.zLevel += 100.0F;
        this.drawTexturedModalRect(p_175245_2_ + p_175245_1_ - 11, p_175245_3_, 0, 176 + j * 8, 10, 8);
        this.zLevel -= 100.0F;
    }

    private void drawScoreboardValues(ScoreObjective p_175247_1_, int p_175247_2_, String p_175247_3_, int p_175247_4_, int p_175247_5_, NetworkPlayerInfo p_175247_6_) {
        int i = p_175247_1_.getScoreboard().getValueFromObjective(p_175247_3_, p_175247_1_).getScorePoints();

        if (p_175247_1_.getRenderType() == IScoreObjectiveCriteria.EnumRenderType.HEARTS) {
            this.mc.getTextureManager().bindTexture(icons);

            if (this.lastTimeOpened == p_175247_6_.func_178855_p()) {
                if (i < p_175247_6_.func_178835_l()) {
                    p_175247_6_.func_178846_a(Minecraft.getSystemTime());
                    p_175247_6_.func_178844_b(this.guiIngame.getUpdateCounter() + 20);
                } else if (i > p_175247_6_.func_178835_l()) {
                    p_175247_6_.func_178846_a(Minecraft.getSystemTime());
                    p_175247_6_.func_178844_b(this.guiIngame.getUpdateCounter() + 10);
                }
            }

            if (Minecraft.getSystemTime() - p_175247_6_.func_178847_n() > 1000L || this.lastTimeOpened != p_175247_6_.func_178855_p()) {
                p_175247_6_.func_178836_b(i);
                p_175247_6_.func_178857_c(i);
                p_175247_6_.func_178846_a(Minecraft.getSystemTime());
            }

            p_175247_6_.func_178843_c(this.lastTimeOpened);
            p_175247_6_.func_178836_b(i);
            int j = MathHelper.ceiling_float_int((float) Math.max(i, p_175247_6_.func_178860_m()) / 2.0F);
            int k = Math.max(MathHelper.ceiling_float_int((float) (i / 2)), Math.max(MathHelper.ceiling_float_int((float) (p_175247_6_.func_178860_m() / 2)), 10));
            boolean flag = p_175247_6_.func_178858_o() > (long) this.guiIngame.getUpdateCounter() && (p_175247_6_.func_178858_o() - (long) this.guiIngame.getUpdateCounter()) / 3L % 2L == 1L;

            if (j > 0) {
                float f = Math.min((float) (p_175247_5_ - p_175247_4_ - 4) / (float) k, 9.0F);

                if (f > 3.0F) {
                    for (int l = j; l < k; ++l) {
                        this.drawTexturedModalRect((float) p_175247_4_ + (float) l * f, (float) p_175247_2_, flag ? 25 : 16, 0, 9, 9);
                    }

                    for (int j1 = 0; j1 < j; ++j1) {
                        this.drawTexturedModalRect((float) p_175247_4_ + (float) j1 * f, (float) p_175247_2_, flag ? 25 : 16, 0, 9, 9);

                        if (flag) {
                            if (j1 * 2 + 1 < p_175247_6_.func_178860_m()) {
                                this.drawTexturedModalRect((float) p_175247_4_ + (float) j1 * f, (float) p_175247_2_, 70, 0, 9, 9);
                            }

                            if (j1 * 2 + 1 == p_175247_6_.func_178860_m()) {
                                this.drawTexturedModalRect((float) p_175247_4_ + (float) j1 * f, (float) p_175247_2_, 79, 0, 9, 9);
                            }
                        }

                        if (j1 * 2 + 1 < i) {
                            this.drawTexturedModalRect((float) p_175247_4_ + (float) j1 * f, (float) p_175247_2_, j1 >= 10 ? 160 : 52, 0, 9, 9);
                        }

                        if (j1 * 2 + 1 == i) {
                            this.drawTexturedModalRect((float) p_175247_4_ + (float) j1 * f, (float) p_175247_2_, j1 >= 10 ? 169 : 61, 0, 9, 9);
                        }
                    }
                } else {
                    float f1 = MathHelper.clamp_float((float) i / 20.0F, 0.0F, 1.0F);
                    int i1 = (int) ((1.0F - f1) * 255.0F) << 16 | (int) (f1 * 255.0F) << 8;
                    String s = "" + (float) i / 2.0F;

                    if (p_175247_5_ - this.mc.fontRendererObj.getStringWidth(s + "hp") >= p_175247_4_) {
                        s = s + "hp";
                    }

                    this.mc.fontRendererObj.drawStringWithShadow(s, (float) ((p_175247_5_ + p_175247_4_) / 2 - this.mc.fontRendererObj.getStringWidth(s) / 2), (float) p_175247_2_, i1);
                }
            }
        } else {
            String s1 = EnumChatFormatting.YELLOW + "" + i;
            this.mc.fontRendererObj.drawStringWithShadow(s1, (float) (p_175247_5_ - this.mc.fontRendererObj.getStringWidth(s1)), (float) p_175247_2_, 16777215);
        }
    }

    public void func_181030_a() {
        this.header = null;
        this.footer = null;
    }

    static class PlayerComparator implements Comparator<NetworkPlayerInfo> {
        private PlayerComparator() {
        }

        public int compare(NetworkPlayerInfo p_compare_1_, NetworkPlayerInfo p_compare_2_) {
            ScorePlayerTeam scoreplayerteam = p_compare_1_.getPlayerTeam();
            ScorePlayerTeam scoreplayerteam1 = p_compare_2_.getPlayerTeam();
            return ComparisonChain.start().compareTrueFirst(p_compare_1_.getGameType() != WorldSettings.GameType.SPECTATOR, p_compare_2_.getGameType() != WorldSettings.GameType.SPECTATOR).compare(scoreplayerteam != null ? scoreplayerteam.getRegisteredName() : "", scoreplayerteam1 != null ? scoreplayerteam1.getRegisteredName() : "").compare(p_compare_1_.getGameProfile().getName(), p_compare_2_.getGameProfile().getName()).result();
        }
    }
}
