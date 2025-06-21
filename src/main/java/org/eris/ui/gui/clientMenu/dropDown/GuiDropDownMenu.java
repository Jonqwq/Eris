package org.eris.ui.gui.clientMenu.dropDown;

import lombok.Getter;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.ChatAllowedCharacters;
import org.eris.modules.Category;
import org.eris.modules.impl.render.ClientMenu;
import org.eris.modules.value.Value;
import org.eris.modules.value.impl.ColorValue;
import org.eris.modules.value.impl.MultiNumberValue;
import org.eris.modules.value.impl.NumberValue;
import org.eris.modules.value.impl.TextValue;
import org.eris.utils.msic.MouseUtils;
import org.eris.utils.render.animation.Direction;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

import java.io.IOException;
import java.util.ArrayList;

/**
 * @author Jon_awa
 * @since 2025/6/19
 */
@Getter
public class GuiDropDownMenu extends GuiScreen {
    private final ArrayList<PagePanel> pagePanel;
    protected Value<?> editingValue = null;

    public GuiDropDownMenu() {
        this.pagePanel = new ArrayList<>();
        int pageX = 20;
        for (Category.Pages pages : Category.Pages.values()) {
            pagePanel.add(new PagePanel(pages, pageX, 20, this));
            pageX += 130;
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        for (PagePanel pagePanel : this.pagePanel) {
            if (pagePanel.isDragging) {
                if (!Mouse.isButtonDown(0)) {
                    pagePanel.isDragging = false;
                } else {
                    pagePanel.pageX = mouseX - pagePanel.dragX;
                    pagePanel.pageY = mouseY - pagePanel.dragY;
                }
            }

            pagePanel.maxPageHeight = ClientMenu.maxHeight.getValue().floatValue();
            pagePanel.renderPage(mouseX, mouseY);

            if (pagePanel.guiAnimation.finished(Direction.BACKWARDS)) {
                this.mc.displayGuiScreen(null);
            }
        }
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        for (PagePanel pagePanel : this.pagePanel) {
            if (pagePanel.page == Category.Pages.CONFIGS && pagePanel.getChosenConfig() != null && !MouseUtils.isHovering(pagePanel.renderX, pagePanel.renderY + 25, 120, pagePanel.pageHeight - 25, mouseX, mouseY)) {
                pagePanel.setChosenConfig(null);
            }

            if (MouseUtils.isHovering(pagePanel.pageX, pagePanel.pageY, 120, 25, mouseX, mouseY)) {
                if (pagePanel.page == Category.Pages.CONFIGS && MouseUtils.isHovering(pagePanel.renderX + 102, pagePanel.renderY + 8, 11, 9, mouseX, mouseY)) {
                    pagePanel.onMouseClicked(mouseX, mouseY, mouseButton);
                } else if (mouseButton == 0) {
                    pagePanel.dragX = mouseX - pagePanel.pageX;
                    pagePanel.dragY = mouseY - pagePanel.pageY;
                    pagePanel.isDragging = true;
                }
                break;
            } else if (MouseUtils.isHovering(pagePanel.renderX, pagePanel.renderY + 25, 120, pagePanel.pageHeight - 25, mouseX, mouseY)) {
                pagePanel.onMouseClicked(mouseX, mouseY, mouseButton);
                break;
            }
        }
    }

    @Override
    protected void mouseReleased(int mouseX, int mouseY, int state) {
        if (this.editingValue != null) {
            if (this.editingValue instanceof NumberValue nv) {
                nv.setSliding(false);
            } else if (this.editingValue instanceof MultiNumberValue mnv) {
                mnv.setSlidingL(false);
                mnv.setSlidingR(false);
            } else if (this.editingValue instanceof ColorValue cv) {
                cv.setSliding(false);
            }

            if (!(this.editingValue instanceof TextValue)) {
                this.editingValue = null;
            }
        }

        super.mouseReleased(mouseX, mouseY, state);
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        if (this.editingValue != null) {
            if (this.editingValue instanceof TextValue tv) {
                String value;

                if (keyCode == Keyboard.KEY_BACK && !tv.getValue().isEmpty()) {
                    value = tv.getValue().substring(0, tv.getValue().length() - 1);
                } else if (isKeyComboCtrlV(keyCode)) {
                    value = tv.getValue() + getClipboardString();
                } else if (isEnterKeyDown() || keyCode == Keyboard.KEY_ESCAPE) {
                    this.editingValue = null;
                    return;
                } else {
                    value = tv.getValue() + ChatAllowedCharacters.filterAllowedCharacters(String.valueOf(typedChar));
                }

                tv.setValue(value);
            }
            return;
        }

        if (keyCode == Keyboard.KEY_ESCAPE) {
            for (PagePanel pagePanel : this.pagePanel) {
                pagePanel.guiAnimation.setDirection(Direction.BACKWARDS);
                pagePanel.isDragging = false;
            }
            this.editingValue = null;
        }
    }

    @Override
    public void handleMouseInput() throws IOException {
        for (PagePanel pagePanel : this.pagePanel) {
            if (MouseUtils.isHovering(pagePanel.renderX, pagePanel.renderY + 23, 120, pagePanel.pageHeight - 23, Mouse.getEventX() * this.width / mc.displayWidth, this.height - Mouse.getEventY() * this.height / mc.displayHeight - 1)) {
                pagePanel.onDragWheel();
                break;
            }
        }

        super.handleMouseInput();
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    public void resetAnimation() {
        for (PagePanel pagePanel : this.pagePanel) {
            pagePanel.resetAnimation();
        }
    }
}
