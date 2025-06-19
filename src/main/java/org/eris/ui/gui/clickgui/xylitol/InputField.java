package org.eris.ui.gui.clickgui.xylitol;

import lombok.Getter;
import lombok.Setter;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.ChatAllowedCharacters;
import net.minecraft.util.MathHelper;
import org.eris.utils.MSTimer;
import org.eris.utils.fontRender.AWTFontRenderer;
import org.eris.utils.msic.MouseUtils;
import org.eris.utils.render.ColorAnimation;
import org.eris.utils.render.RoundedUtil;
import org.eris.utils.render.animation.AnimationUtil;
import org.lwjgl.input.Keyboard;

import java.awt.*;

public class InputField extends Gui {
    private final MSTimer timerUtil = new MSTimer();
    public AWTFontRenderer font;
    @Setter
    @Getter
    private float xPosition;
    @Setter
    @Getter
    private float yPosition;
    @Setter
    @Getter
    private float radius = 2.0f;
    @Setter
    @Getter
    private float alpha = 1.0f;
    @Setter
    private float width;
    @Getter
    @Setter
    private float height;
    @Setter
    @Getter
    private Color outline = Color.WHITE;
    @Getter
    private Color fill = new Color(32, 32, 32);
    private final Color focusedFill = new Color(32, 32, 32);
    private final Color focusedTextColor = new Color(77, 77, 77);
    private final ColorAnimation realFillColor = new ColorAnimation(new Color(0, 0, 0, 144));
    @Getter
    private String text = "";
    @Setter
    private String backgroundText;
    @Getter
    private int maxStringLength = 32;
    @Setter
    @Getter
    private boolean drawingBackground = true;
    private boolean isFocused;
    private int lineScrollOffset;
    @Getter
    private int cursorPosition;
    @Getter
    private int selectionEnd;
    private boolean cursorBlinkAnimationStats = false;
    private float cursorBlinkAnimation = 0.0f;
    @Setter
    private boolean visible = true;

    public InputField(AWTFontRenderer font) {
        this.font = font;
    }

    public void setText(String text) {
        this.text = text.length() > this.maxStringLength ? text.substring(0, this.maxStringLength) : text;
        this.setCursorPositionZero();
    }

    public String getSelectedText() {
        int i = Math.min(this.cursorPosition, this.selectionEnd);
        int j = Math.max(this.cursorPosition, this.selectionEnd);
        return this.text.substring(i, j);
    }

    public void writeText(String text) {
        int l;
        String s = "";
        String s1 = ChatAllowedCharacters.filterAllowedCharacters(text);
        int min = Math.min(this.cursorPosition, this.selectionEnd);
        int max = Math.max(this.cursorPosition, this.selectionEnd);
        int len = this.maxStringLength - this.text.length() - (min - max);
        if (!this.text.isEmpty()) {
            s = s + this.text.substring(0, min);
        }
        if (len < s1.length()) {
            s = s + s1.substring(0, len);
            l = len;
        } else {
            s = s + s1;
            l = s1.length();
        }
        if (!this.text.isEmpty() && max < this.text.length()) {
            s = s + this.text.substring(max);
        }
        this.text = s;
        this.moveCursorBy(min - this.selectionEnd + l);
    }

    public void deleteWords(int num) {
        if (!this.text.isEmpty()) {
            if (this.selectionEnd != this.cursorPosition) {
                this.writeText("");
            } else {
                this.deleteFromCursor(this.getNthWordFromCursor(num) - this.cursorPosition);
            }
        }
    }

    public void deleteFromCursor(int num) {
        if (!this.text.isEmpty()) {
            if (this.selectionEnd != this.cursorPosition) {
                this.writeText("");
            } else {
                boolean negative = num < 0;
                int i = negative ? this.cursorPosition + num : this.cursorPosition;
                int j = negative ? this.cursorPosition : this.cursorPosition + num;
                String s = "";
                if (i >= 0) {
                    s = this.text.substring(0, i);
                }
                if (j < this.text.length()) {
                    s = s + this.text.substring(j);
                }
                this.text = s;
                if (negative) {
                    this.moveCursorBy(num);
                }
            }
        }
    }

    public int getNthWordFromCursor(int n) {
        return this.getNthWordFromPos(n, this.getCursorPosition());
    }

    public int getNthWordFromPos(int n, int pos) {
        return this.func_146197_a(n, pos);
    }

    public int func_146197_a(int n, int pos) {
        int i = pos;
        boolean negative = n < 0;
        int j = Math.abs(n);
        for (int k = 0; k < j; ++k) {
            if (!negative) {
                int l = this.text.length();
                if ((i = this.text.indexOf(32, i)) == -1) {
                    i = l;
                    continue;
                }
                while (i < l && this.text.charAt(i) == ' ') {
                    ++i;
                }
                continue;
            }
            while (i > 0 && this.text.charAt(i - 1) == ' ') {
                --i;
            }
            while (i > 0 && this.text.charAt(i - 1) != ' ') {
                --i;
            }
        }
        return i;
    }

    public void moveCursorBy(int p_146182_1_) {
        this.setCursorPosition(this.selectionEnd + p_146182_1_);
    }

    public void setCursorPositionZero() {
        this.setCursorPosition(0);
    }

    public void setCursorPositionEnd() {
        this.setCursorPosition(this.text.length());
    }

    public boolean keyTyped(char cha, int keyCode) {
        if (!this.isFocused) {
            return false;
        }
        this.timerUtil.reset();
        if (GuiScreen.isKeyComboCtrlA(keyCode)) {
            this.setCursorPositionEnd();
            this.setSelectionPos(0);
            return true;
        }
        if (GuiScreen.isKeyComboCtrlC(keyCode)) {
            GuiScreen.setClipboardString(this.getSelectedText());
            return true;
        }
        if (GuiScreen.isKeyComboCtrlV(keyCode)) {
            this.writeText(GuiScreen.getClipboardString());
            return true;
        }
        if (GuiScreen.isKeyComboCtrlX(keyCode)) {
            GuiScreen.setClipboardString(this.getSelectedText());
            this.writeText("");
            return true;
        }
        switch (keyCode) {
            case 14: {
                if (GuiScreen.isCtrlKeyDown()) {
                    this.deleteWords(-1);
                } else {
                    this.deleteFromCursor(-1);
                }
                return true;
            }
            case 199: {
                if (GuiScreen.isShiftKeyDown()) {
                    this.setSelectionPos(0);
                } else {
                    this.setCursorPositionZero();
                }
                return true;
            }
            case 203: {
                if (GuiScreen.isShiftKeyDown()) {
                    if (GuiScreen.isCtrlKeyDown()) {
                        this.setSelectionPos(this.getNthWordFromPos(-1, this.getSelectionEnd()));
                    } else {
                        this.setSelectionPos(this.getSelectionEnd() - 1);
                    }
                } else if (GuiScreen.isCtrlKeyDown()) {
                    this.setCursorPosition(this.getNthWordFromCursor(-1));
                } else {
                    this.moveCursorBy(-1);
                }
                return true;
            }
            case 205: {
                if (GuiScreen.isShiftKeyDown()) {
                    if (GuiScreen.isCtrlKeyDown()) {
                        this.setSelectionPos(this.getNthWordFromPos(1, this.getSelectionEnd()));
                    } else {
                        this.setSelectionPos(this.getSelectionEnd() + 1);
                    }
                } else if (GuiScreen.isCtrlKeyDown()) {
                    this.setCursorPosition(this.getNthWordFromCursor(1));
                } else {
                    this.moveCursorBy(1);
                }
                return true;
            }
            case 207: {
                if (GuiScreen.isShiftKeyDown()) {
                    this.setSelectionPos(this.text.length());
                } else {
                    this.setCursorPositionEnd();
                }
                return true;
            }
            case 211: {
                if (GuiScreen.isCtrlKeyDown()) {
                    this.deleteWords(1);
                } else {
                    this.deleteFromCursor(1);
                }
                return true;
            }
        }
        if (ChatAllowedCharacters.isAllowedCharacter(cha)) {
            this.writeText(Character.toString(cha));
            return true;
        }
        return false;
    }

    public boolean mouseClicked(int mouseX, int mouseY, int mouseButton) {
        boolean flag = MouseUtils.isHovering(this.xPosition, this.yPosition, this.width, this.height, mouseX, mouseY);
        this.setFocused(flag);
        if (this.isFocused && flag && mouseButton == 0) {
            float xPos = this.xPosition;
            if (this.backgroundText != null && this.backgroundText.equals("Search")) {
                xPos += 13.0f;
            }
            float i = (float)mouseX - xPos;
            String s = this.font.trimStringToWidth(this.text.substring(this.lineScrollOffset), (int)this.getWidth());
            this.setCursorPosition(this.font.trimStringToWidth(s, (int)i).length() + this.lineScrollOffset);
        }
        return flag;
    }

    public void drawTextBox(int mouseX, int mouseY) {
        if (this.getVisible()) {
            boolean cursorBlink;
            if (this.isFocused()) {
                this.realFillColor.animateTo(this.focusedFill, 0.5f);
                Keyboard.enableRepeatEvents(true);
            } else {
                this.realFillColor.animateTo(this.fill, 0.5f);
            }
            Color textColorWithAlpha = this.focusedTextColor;
            float xPos = this.xPosition + 3.0f;
            float yPos = this.yPosition + this.font.getMiddleOfBox(this.height);
            if (this.isDrawingBackground()) {
                RoundedUtil.renderRoundedRect(this.xPosition, this.yPosition, this.width, this.height, this.radius, this.realFillColor.getColor().getRGB());
            }
            if (this.backgroundText != null) {
                if (this.backgroundText.equals("Search")) {
                    xPos += 15.0f;
                }
                if (this.text.isEmpty()) {
                    this.font.drawString(this.backgroundText, xPos, yPos, new Color(77, 77, 77).getRGB());
                }
            }
            int cursorPos = this.cursorPosition - this.lineScrollOffset;
            String text = this.font.trimStringToWidth(this.text.substring(this.lineScrollOffset), (int)this.getWidth());
            boolean cursorInBounds = cursorPos >= 0 && cursorPos <= text.length();
            float j1 = xPos;
            if (!text.isEmpty()) {
                String s1 = cursorInBounds ? text.substring(0, cursorPos) : text;
                this.font.drawString(s1, xPos, yPos, textColorWithAlpha.getRGB());
                j1 = (float)this.font.getStringWidth(s1) + 0.5f;
            }
            boolean cursorEndPos = this.cursorPosition < this.text.length() || this.text.length() >= this.getMaxStringLength();
           if (cursorEndPos) {
                j1 -= 1.0f;
            }
            if (!text.isEmpty() && cursorInBounds && cursorPos < text.length()) {
                this.font.drawString(text.substring(cursorPos), j1 + 2.0f, yPos, textColorWithAlpha.getRGB());
            }
            cursorBlink = this.timerUtil.hasTimePassed(1000L) || cursorEndPos;
            if (cursorBlink) {
                if (this.cursorBlinkAnimation == 1.0f || this.cursorBlinkAnimation == 0.0f) {
                    this.cursorBlinkAnimationStats = !this.cursorBlinkAnimationStats;
                }
            } else {
                this.cursorBlinkAnimationStats = false;
            }
            this.cursorBlinkAnimation = AnimationUtil.animate(this.cursorBlinkAnimation, this.cursorBlinkAnimationStats ? 0.0f : 1.0f, 0.1f);
        }
    }

    public void setMaxStringLength(int len) {
        this.maxStringLength = len;
        if (this.text.length() > len) {
            this.text = this.text.substring(0, len);
        }
    }

    public void setCursorPosition(int p_146190_1_) {
        this.cursorPosition = p_146190_1_;
        int i = this.text.length();
        this.cursorPosition = MathHelper.clamp_int(this.cursorPosition, 0, i);
        this.setSelectionPos(this.cursorPosition);
    }

    public float getWidth() {
        boolean flag = this.backgroundText != null && this.backgroundText.equals("Search");
        return this.isDrawingBackground() ? this.width - (float)(flag ? 24 : 11) : this.width;
    }

    public void setSelectionPos(int selectionPos) {
        int i = this.text.length();
        if (selectionPos > i) {
            selectionPos = i;
        }
        if (selectionPos < 0) {
            selectionPos = 0;
        }
        this.selectionEnd = selectionPos;
        if (this.font != null) {
            if (this.lineScrollOffset > i) {
                this.lineScrollOffset = i;
            }
            float j = this.getWidth();
            String s = this.font.trimStringToWidth(this.text.substring(this.lineScrollOffset), (int)j);
            int k = s.length() + this.lineScrollOffset;
            if (selectionPos == this.lineScrollOffset) {
                this.lineScrollOffset -= this.font.trimStringToWidth(this.text, (int)j, true).length();
            }
            if (selectionPos > k) {
                this.lineScrollOffset += selectionPos - k;
            } else if (selectionPos <= this.lineScrollOffset) {
                this.lineScrollOffset -= this.lineScrollOffset - selectionPos;
            }
            this.lineScrollOffset = MathHelper.clamp_int(this.lineScrollOffset, 0, i);
        }
    }

    public boolean getVisible() {
        return this.visible;
    }

    public void setFill(Color fill) {
        this.realFillColor.setColor(fill);
        this.fill = fill;
    }

    public void setDrawingLine(boolean drawingLine) {
    }

    public boolean isFocused() {
        return this.isFocused;
    }

    public void setFocused(boolean focused) {
        this.isFocused = focused;
    }
}
