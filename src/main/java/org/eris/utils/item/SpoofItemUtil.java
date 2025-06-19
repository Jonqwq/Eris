package org.eris.utils.item;

import org.eris.utils.msic.MinecraftInstance;
import net.minecraft.item.ItemStack;

public class SpoofItemUtil implements MinecraftInstance {
    private static int spoofSlot = 0;
    public static boolean spoofing = false;

    public static void startSpoof(int slot) {
        if (!spoofing) {
            spoofSlot = slot;
            spoofing = true;
        }
    }

    public static void stopSpoof() {
        for (int i = 0; i < 9; ++i) {
            if (i == spoofSlot) {
                mc.thePlayer.inventory.currentItem = i;
                mc.playerController.updateController();
            }
        }
        spoofing = false;
    }

    public static int getSlot() {
        return spoofing ? spoofSlot : mc.thePlayer.inventory.currentItem;
    }

    public static ItemStack getStack() {
        return spoofing ? mc.thePlayer.inventory.getStackInSlot(spoofSlot) : mc.thePlayer.inventory.getCurrentItem();
    }

    public void setSlot(int slot) {
        spoofSlot = slot;
    }
}
