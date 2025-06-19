package org.eris.modules.impl.movement;

import net.minecraft.client.gui.GuiScreen;
import org.eris.event.annotations.EventTarget;
import org.eris.event.impl.events.EventUpdate;
import org.eris.modules.value.impl.TextValue;
import org.eris.ui.gui.clickgui.book.GuiClientMenu;
import org.eris.ui.gui.clickgui.normal.NormalClickGui;
import org.eris.ui.gui.clickgui.xylitol.XylitolClickGui;
import org.eris.modules.Category;
import org.eris.modules.Module;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.settings.KeyBinding;
import org.lwjgl.input.Keyboard;

import java.util.Arrays;
import java.util.List;

public class InventoryMove extends Module {
    private static final List<KeyBinding> keys = Arrays.asList(mc.gameSettings.keyBindForward, mc.gameSettings.keyBindBack, mc.gameSettings.keyBindLeft, mc.gameSettings.keyBindRight, mc.gameSettings.keyBindJump);

    public InventoryMove() {
        super("InventoryMove", Category.Movement);
    }

    public static void updateStates() {
        if (mc.currentScreen != null && !(mc.currentScreen instanceof GuiChat)) {
            for (KeyBinding key : keys) {
                key.setPressed(GameSettings.isKeyDown(key));
                if (Keyboard.isKeyDown(Keyboard.KEY_UP)) {
                    if (mc.thePlayer.rotationPitch > -90) {
                        mc.thePlayer.rotationPitch -= 5;
                    }
                }
                if (Keyboard.isKeyDown(Keyboard.KEY_DOWN)) {
                    if (mc.thePlayer.rotationPitch < 90) {
                        mc.thePlayer.rotationPitch += 5;
                    }
                }
                if (Keyboard.isKeyDown(Keyboard.KEY_LEFT)) {
                    mc.thePlayer.rotationYaw -= 5;
                }
                if (Keyboard.isKeyDown(Keyboard.KEY_RIGHT)) {
                    mc.thePlayer.rotationYaw += 5;
                }
            }
        }
    }

    @EventTarget
    public void onUpdate(EventUpdate event) {
        GuiScreen screen = mc.currentScreen;
        if (screen instanceof GuiContainer || screen instanceof XylitolClickGui || screen instanceof NormalClickGui || (screen instanceof GuiClientMenu g && !(g.getEditingValue() instanceof TextValue))) {
            updateStates();
        }
    }
}
