package org.eris.modules.impl.render;

import net.minecraft.client.gui.GuiScreen;
import org.eris.Client;
import org.eris.modules.Category;
import org.eris.modules.Module;
import org.eris.modules.value.impl.ModeValue;
import org.eris.modules.value.impl.NumberValue;
import org.eris.ui.gui.clientMenu.clientDefault.GuiClientMenu;
import org.eris.ui.gui.clientMenu.dropDown.GuiDropDownMenu;
import org.lwjgl.input.Keyboard;

public class ClientMenu extends Module {
    private static final ModeValue mode = new ModeValue("Mode", new String[]{"Client", "Drop Down"}, "Client");
    public static final NumberValue maxHeight = new NumberValue("Max Height", 300, 100, 800, 50, () -> mode.is("Drop Down"));
    private final GuiClientMenu guiClientMenu = new GuiClientMenu();
    private final GuiDropDownMenu guiDropDownMenu = new GuiDropDownMenu();
    private GuiScreen lastGuiScreen;

    public ClientMenu() {
        super("ClientMenu", Category.Render);
        this.setKey(Keyboard.KEY_RSHIFT);
    }

    @Override
    public void onEnable() {
        switch (mode.getValue()) {
            case "Client" -> {
                if (this.lastGuiScreen == this.guiDropDownMenu) {
                    for (Module module : Client.instance.getModuleManager().getModuleMap().values()) {
                        module.setAnimationAlpha(0);
                    }
                }
                mc.displayGuiScreen(this.guiClientMenu);
                this.lastGuiScreen = this.guiClientMenu;
            }
            case "Drop Down" -> {
                this.guiDropDownMenu.resetAnimation();
                mc.displayGuiScreen(this.guiDropDownMenu);
                this.lastGuiScreen = this.guiDropDownMenu;
            }
        }
        this.setState(false);
    }
}
