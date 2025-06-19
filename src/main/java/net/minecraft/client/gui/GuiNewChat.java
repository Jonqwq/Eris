package net.minecraft.client.gui;

import com.google.common.collect.Lists;
import lombok.Getter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.MathHelper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.eris.Client;
import org.eris.modules.impl.render.HUD;
import org.eris.utils.render.ColorUtil;
import org.eris.utils.render.RenderUtil;
import org.eris.utils.render.RoundedUtil;
import org.eris.utils.render.animation.Direction;

import java.awt.*;
import java.util.Iterator;
import java.util.List;

public class GuiNewChat extends Gui {
    private static final Logger logger = LogManager.getLogger();
    private final Minecraft mc;
    @Getter
    private final List<String> sentMessages = Lists.newArrayList();
    private final List<ChatLine> chatLines = Lists.newArrayList();
    private final List<ChatLine> drawnChatLines = Lists.newArrayList();
    private int scrollPos;
    private boolean isScrolled;

    public GuiNewChat(Minecraft mcIn) {
        this.mc = mcIn;
    }

    public void drawChat(int updateCounter) {
        if (this.mc.gameSettings.chatVisibility != EntityPlayer.EnumChatVisibility.HIDDEN) {
            float opacity = this.mc.gameSettings.chatOpacity * 0.9f + 0.1f;
            final ScaledResolution sr = new ScaledResolution(mc);
            int chatLineToDrawCount = this.drawnChatLines.size();
            int lineCount = this.getLineCount();
            int chatLineCount = 0;
            boolean chatOpened = false;

            HUD hud = Client.instance.getModuleManager().getModule(HUD.class);
            boolean animation = hud.chatAnimation.getValue();

            if (chatLineToDrawCount > 0) {
                if (this.getChatOpen()) {
                    chatOpened = true;
                }

                float chatScale = this.getChatScale();
                int renderWidth = MathHelper.ceiling_float_int((float) this.getChatWidth() / chatScale);
                GlStateManager.pushMatrix();
                GlStateManager.translate(2.0f, 20.0f, 0.0f);
                GlStateManager.scale(chatScale, chatScale, 1.0f);


                for (int i = 0; i + this.scrollPos < this.drawnChatLines.size() && i < lineCount; ++i) {
                    ChatLine chatline = this.drawnChatLines.get(i + this.scrollPos);

                    if (chatline != null) {
                        int elapsedTicks = updateCounter - chatline.getUpdatedCounter();

                        if (elapsedTicks >= 200 && animation) {
                            chatline.smooth.setDirection(Direction.BACKWARDS);
                        }

                        if (!chatline.smooth.finished(Direction.BACKWARDS) || (!animation && elapsedTicks < 200) || chatOpened) {
                            int alpha = animation ? (int) (255 * opacity) : this.getAlpha(elapsedTicks, chatOpened, opacity);

                            ++chatLineCount;

                            if (alpha > 3) {
                                final Color hudColor = HUD.color(1);
                                final int bgColor = Client.instance.getModuleManager().getModule(HUD.class).blurValue.getValue() ? ColorUtil.applyOpacity(hudColor, 0.2f).getRGB() : new Color(0, 0, 0, alpha / 2).getRGB();
                                final String message = chatline.getChatComponent().getFormattedText();
                                float renderPosY = -i * 9.0f;
                                float messagePosX = 0.0f;
                                float finalWidth = renderWidth + 4.0f;

                                GlStateManager.pushMatrix();
                                if (animation && !chatOpened) {
                                    GlStateManager.translate(chatline.smooth.getOutput() * finalWidth - finalWidth, 0.0, 0.0);
                                }

                                if (hud.chatBlur.getValue() && !hud.chatBgStyle.is("GradientAlpha")) {
                                    final boolean opened = chatOpened;
                                    int color = Color.BLACK.getRGB();
                                    RenderUtil.addBlur(() -> {
                                        GlStateManager.pushMatrix();
                                        GlStateManager.translate(2.0f, sr.getScaledHeight() - 28.0f, 0.0f);
                                        GlStateManager.scale(chatScale, chatScale, 1.0f);
                                        if (animation && !opened) {
                                            GlStateManager.translate(chatline.smooth.getOutput() * finalWidth - finalWidth, 0.0, 0.0);
                                        }
                                        RenderUtil.drawRect(0.0, renderPosY - 9, finalWidth, renderPosY, color);
                                        GlStateManager.popMatrix();
                                    });

                                    RenderUtil.addBloom(() -> {
                                        GlStateManager.pushMatrix();
                                        GlStateManager.translate(2.0f, sr.getScaledHeight() - 28.0f, 0.0f);
                                        GlStateManager.scale(chatScale, chatScale, 1.0f);
                                        if (animation && !opened) {
                                            GlStateManager.translate(chatline.smooth.getOutput() * finalWidth - finalWidth, 0.0, 0.0);
                                        }
                                        switch (hud.chatBgStyle.getValue()) {
                                            case "Normal" -> RenderUtil.drawRect(0.0, renderPosY - 9, finalWidth, renderPosY, color);
                                            case "Colored" -> RenderUtil.drawRect(0.0, renderPosY - 9, finalWidth, renderPosY, hudColor.getRGB());
                                        }
                                        GlStateManager.popMatrix();
                                    });
                                }

                                switch (hud.chatBgStyle.getValue()) {
                                    case "Normal" -> RenderUtil.drawRect(0.0, renderPosY - 9, finalWidth, renderPosY, new Color(0, 0, 0, alpha / 2).getRGB());
                                    case "GradientAlpha" -> RoundedUtil.drawGradientAlphaRect(0.0f, renderPosY - 9, finalWidth, 9, true, new Color(20, 20, 20, 180));
                                    case "Colored" -> RenderUtil.drawRect(0.0, renderPosY - 9, finalWidth, renderPosY, bgColor);
                                }

                                GlStateManager.enableBlend();
                                this.mc.fontRendererObj.drawStringWithShadow(message, messagePosX, renderPosY - 8, new Color(255, 255, 255, alpha).getRGB());
                                GlStateManager.disableAlpha();
                                GlStateManager.disableBlend();
                                GlStateManager.popMatrix();
                            }
                        }
                    }
                }

                if (chatOpened) {
                    int fontHeight = this.mc.fontRendererObj.FONT_HEIGHT;
                    int drawnChatLinesHeight = chatLineToDrawCount * fontHeight + chatLineToDrawCount;
                    int chatLinesHeight = chatLineCount * fontHeight + chatLineCount;
                    int scrolledPosY = this.scrollPos * chatLinesHeight / chatLineToDrawCount;
                    int barHeight = chatLinesHeight * chatLinesHeight / drawnChatLinesHeight;

                    if (drawnChatLinesHeight != chatLinesHeight) {
                        int color = isScrolled ? new Color(112, 112, 112, 200).getRGB() : new Color(255, 255, 255, 200).getRGB();
                        GlStateManager.pushMatrix();
                        RenderUtil.startGlScissor(0, sr.getScaledHeight() - lineCount * fontHeight - 48, sr.getScaledWidth(), sr.getScaledHeight());
                        drawRect(renderWidth + 3.0, -scrolledPosY, renderWidth + 4.0, -scrolledPosY - barHeight, color);
                        RenderUtil.stopGlScissor();
                        GlStateManager.popMatrix();
                    }
                }

                GlStateManager.popMatrix();
            }
        }
    }

    private int getAlpha(double elapsedTicks, boolean chatOpened, float opacity) {
        double fadePercent = elapsedTicks / 200.0D;
        fadePercent = 1.0D - fadePercent;
        fadePercent = fadePercent * 10.0D;
        fadePercent = MathHelper.clamp_double(fadePercent, 0.0D, 1.0D);
        fadePercent = fadePercent * fadePercent;
        int alpha = (int) (255.0D * fadePercent);

        if (chatOpened) {
            alpha = 255;
        }

        alpha = (int) ((float) alpha * opacity);
        return alpha;
    }

    /**
     * Clears the chat.
     */
    public void clearChatMessages() {
        this.drawnChatLines.clear();
        this.chatLines.clear();
        this.sentMessages.clear();
    }

    public void printChatMessage(IChatComponent chatComponent) {
        this.printChatMessageWithOptionalDeletion(chatComponent, 0);
    }

    /**
     * prints the ChatComponent to Chat. If the ID is not 0, deletes an existing Chat Line of that ID from the GUI
     */
    public void printChatMessageWithOptionalDeletion(IChatComponent chatComponent, int chatLineId) {
        this.setChatLine(chatComponent, chatLineId, this.mc.ingameGUI.getUpdateCounter(), false);
        logger.info("[CHAT] " + chatComponent.getUnformattedText());
    }

    private void setChatLine(IChatComponent chatComponent, int chatLineId, int updateCounter, boolean displayOnly) {
        if (chatLineId != 0) {
            this.deleteChatLine(chatLineId);
        }

        int i = MathHelper.floor_float((float) this.getChatWidth() / this.getChatScale());
        List<IChatComponent> list = GuiUtilRenderComponents.splitText(chatComponent, i, this.mc.fontRendererObj, false, false);
        boolean flag = this.getChatOpen();

        for (IChatComponent ichatcomponent : list) {
            if (flag && this.scrollPos > 0) {
                this.isScrolled = true;
                this.scroll(1);
            }

            this.drawnChatLines.add(0, new ChatLine(updateCounter, ichatcomponent, chatLineId));
        }

        while (this.drawnChatLines.size() > 100) {
            this.drawnChatLines.remove(this.drawnChatLines.size() - 1);
        }

        if (!displayOnly) {
            this.chatLines.add(0, new ChatLine(updateCounter, chatComponent, chatLineId));

            while (this.chatLines.size() > 100) {
                this.chatLines.remove(this.chatLines.size() - 1);
            }
        }
    }

    public void refreshChat() {
        this.drawnChatLines.clear();
        this.resetScroll();

        for (int i = this.chatLines.size() - 1; i >= 0; --i) {
            ChatLine chatline = this.chatLines.get(i);
            this.setChatLine(chatline.getChatComponent(), chatline.getChatLineID(), chatline.getUpdatedCounter(), true);
        }
    }

    /**
     * Adds this string to the list of sent messages, for recall using the up/down arrow keys
     */
    public void addToSentMessages(String message) {
        if (this.sentMessages.isEmpty() || !(this.sentMessages.get(this.sentMessages.size() - 1)).equals(message)) {
            this.sentMessages.add(message);
        }
    }

    /**
     * Resets the chat scroll (executed when the GUI is closed, among others)
     */
    public void resetScroll() {
        this.scrollPos = 0;
        this.isScrolled = false;
    }

    /**
     * Scrolls the chat by the given number of lines.
     */
    public void scroll(int amount) {
        this.scrollPos += amount;
        int i = this.drawnChatLines.size();

        if (this.scrollPos > i - this.getLineCount()) {
            this.scrollPos = i - this.getLineCount();
        }

        if (this.scrollPos <= 0) {
            this.scrollPos = 0;
            this.isScrolled = false;
        }
    }

    /**
     * Gets the chat component under the mouse
     */
    public IChatComponent getChatComponent(int mouseX, int mouseY) {
        if (this.getChatOpen()) {
            ScaledResolution scaledresolution = new ScaledResolution(this.mc);
            int i = scaledresolution.getScaleFactor();
            float f = this.getChatScale();
            int j = mouseX / i - 3;
            int k = mouseY / i - 27;
            j = MathHelper.floor_float((float) j / f);
            k = MathHelper.floor_float((float) k / f);

            if (j >= 0 && k >= 0) {
                int l = Math.min(this.getLineCount(), this.drawnChatLines.size());

                if (j <= MathHelper.floor_float((float) this.getChatWidth() / this.getChatScale()) && k < this.mc.fontRendererObj.FONT_HEIGHT * l + l) {
                    int i1 = k / this.mc.fontRendererObj.FONT_HEIGHT + this.scrollPos;

                    if (i1 >= 0 && i1 < this.drawnChatLines.size()) {
                        ChatLine chatline = this.drawnChatLines.get(i1);
                        int j1 = 0;

                        for (IChatComponent ichatcomponent : chatline.getChatComponent()) {
                            if (ichatcomponent instanceof ChatComponentText) {
                                j1 += this.mc.fontRendererObj.getStringWidth(GuiUtilRenderComponents.func_178909_a(((ChatComponentText) ichatcomponent).getChatComponentText_TextValue(), false));

                                if (j1 > j) {
                                    return ichatcomponent;
                                }
                            }
                        }
                    }

                }
            }
        }
        return null;
    }

    /**
     * Returns true if the chat GUI is open
     */
    public boolean getChatOpen() {
        return this.mc.currentScreen instanceof GuiChat;
    }

    /**
     * finds and deletes a Chat line by ID
     */
    public void deleteChatLine(int id) {
        Iterator<ChatLine> iterator = this.drawnChatLines.iterator();

        while (iterator.hasNext()) {
            ChatLine chatline = iterator.next();

            if (chatline.getChatLineID() == id) {
                iterator.remove();
            }
        }

        iterator = this.chatLines.iterator();

        while (iterator.hasNext()) {
            ChatLine chatline1 = iterator.next();

            if (chatline1.getChatLineID() == id) {
                iterator.remove();
                break;
            }
        }
    }

    public int getChatWidth() {
        return calculateChatBoxWidth(this.mc.gameSettings.chatWidth);
    }

    public int getChatHeight() {
        return calculateChatBoxHeight(this.getChatOpen() ? this.mc.gameSettings.chatHeightFocused : this.mc.gameSettings.chatHeightUnfocused);
    }

    /**
     * Returns the chat scale from mc.gameSettings.chatScale
     */
    public float getChatScale() {
        return this.mc.gameSettings.chatScale;
    }

    public static int calculateChatBoxWidth(float scale) {
        int i = 320;
        int j = 40;
        return MathHelper.floor_float(scale * (float) (i - j) + (float) j);
    }

    public static int calculateChatBoxHeight(float scale) {
        int i = 180;
        int j = 20;
        return MathHelper.floor_float(scale * (float) (i - j) + (float) j);
    }

    public int getLineCount() {
        return this.getChatHeight() / 9;
    }
}
