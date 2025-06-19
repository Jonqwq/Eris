package org.eris.modules.impl.render;

import net.minecraft.client.gui.ScaledResolution;
import org.eris.modules.Category;
import org.eris.modules.Module;
import org.eris.modules.value.impl.ModeValue;
import org.eris.ui.gui.clickgui.book.GuiClientMenu;
import org.eris.ui.gui.clickgui.normal.NormalClickGui;
import org.eris.ui.gui.clickgui.xylitol.XylitolClickGui;
import org.lwjgl.input.Keyboard;

public class ClickGUI extends Module {
    private final ModeValue mode = new ModeValue("Mode", new String[]{"Test", "Normal", "Xylitol"}, "Xylitol");
    private final ScaledResolution sr = new ScaledResolution(mc);
    private final GuiClientMenu guiClientMenu = new GuiClientMenu();
    public float posX = (float) sr.getScaledWidth() / 2 + 100;
    public float posY = (float) sr.getScaledHeight() / 2f + 50;

    public ClickGUI() {
        super("ClickGUI", Category.Render);
        this.setKey(Keyboard.KEY_RSHIFT);
    }

    @Override
    public void onEnable() {
        if (mc.currentScreen instanceof XylitolClickGui || mc.currentScreen instanceof NormalClickGui) {
            this.setState(false);
            return;
        }

        switch (mode.getValue()) {
            case "Test" -> mc.displayGuiScreen(guiClientMenu);
            case "Normal" -> mc.displayGuiScreen(new NormalClickGui());
            case "Xylitol" -> {
                XylitolClickGui.x = this.posX;
                XylitolClickGui.y = this.posY;
                mc.displayGuiScreen(new XylitolClickGui());
            }

        }
        this.setState(false);
    }
}
