package org.eris.modules.impl.render;

import net.minecraft.client.gui.ScaledResolution;
import org.eris.modules.Category;
import org.eris.modules.Module;
import org.eris.modules.value.impl.ModeValue;
import org.eris.ui.gui.clientMenu.clientDefault.GuiClientMenu;
import org.eris.ui.gui.clientMenu.normal.NormalClickGui;
import org.lwjgl.input.Keyboard;

public class ClickGUI extends Module {
    private final ModeValue mode = new ModeValue("Mode", new String[]{"Client", "Drop Down"}, "Client");
    private final ScaledResolution sr = new ScaledResolution(mc);
    private final GuiClientMenu guiClientMenu = new GuiClientMenu();
    //private final GuiClientMenu guiClientMenu = new GuiClientMenu();

    public ClickGUI() {
        super("ClickGUI", Category.Render);
        this.setKey(Keyboard.KEY_RSHIFT);
    }

    @Override
    public void onEnable() {
        switch (mode.getValue()) {
            case "Client" -> mc.displayGuiScreen(this.guiClientMenu);
            case "Normal" -> mc.displayGuiScreen(new NormalClickGui());
        }
        this.setState(false);
    }
}
