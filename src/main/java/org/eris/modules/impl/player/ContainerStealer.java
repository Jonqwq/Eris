package org.eris.modules.impl.player;

import net.minecraft.client.gui.GuiGameOver;
import net.minecraft.init.Items;
import net.minecraft.inventory.ContainerBrewingStand;
import net.minecraft.inventory.ContainerChest;
import net.minecraft.inventory.ContainerFurnace;
import net.minecraft.item.*;
import net.minecraft.network.play.client.C0EPacketClickWindow;
import net.minecraft.util.MathHelper;
import org.eris.event.annotations.EventTarget;
import org.eris.event.impl.events.EventMotion;
import org.eris.event.impl.events.EventWorldChange;
import org.eris.modules.Category;
import org.eris.modules.Module;
import org.eris.modules.value.impl.BoolValue;
import org.eris.modules.value.impl.NumberValue;
import org.eris.utils.MSTimer;
import org.eris.utils.player.ItemUtils;

public class ContainerStealer extends Module {
    private final BoolValue postValue = new BoolValue("Post", false);
    public final BoolValue furnace = new BoolValue("Furnace", true);
    public final BoolValue brewingStand = new BoolValue("BrewingStand", true);
    private final BoolValue usePacket = new BoolValue("UsePacket", false);
    private final NumberValue delay = new NumberValue("StealDelay", 100, 0, 1000, 10);
    private final BoolValue trash = new BoolValue("PickTrash", true);
    public final BoolValue silentValue = new BoolValue("Silent", true);
    public final BoolValue silentTitleValue = new BoolValue("SilentTitle", true);

    public static final MSTimer timer = new MSTimer();
    public static boolean isChest = false;
    public static MSTimer openChestTimer = new MSTimer();
    private int nextDelay = 0;

    public ContainerStealer() {
        super("ContainerStealer", Category.Player);
    }

    @EventTarget
    public void onMotion(EventMotion event) {
        if (mc.currentScreen instanceof GuiGameOver) {
            this.setState(false);
        }

        if ((postValue.getValue() && event.isPost()) || (!postValue.getValue() && event.isPre())) {
            if (mc.thePlayer.openContainer == null)
                return;
            if (mc.thePlayer.openContainer instanceof ContainerFurnace container && furnace.getValue()) {
                if (isFurnaceEmpty(container) && openChestTimer.delay(100) && timer.delay(100)) {
                    mc.thePlayer.closeScreen();
                    return;
                }
                for (int shot = 0; shot < container.tileFurnace.getSizeInventory(); ++shot) {
                    if (container.tileFurnace.getStackInSlot(shot) != null) {
                        if (timer.delay(nextDelay)) {
                            if (usePacket.getValue()) {
                                ItemStack itemstack = mc.thePlayer.openContainer.slotClick(shot, 0, 1, mc.thePlayer);
                                mc.getNetHandler().getNetworkManager().sendPacket(new C0EPacketClickWindow(container.windowId, shot, 0, 1, itemstack, (short) 0));
                            } else {
                                mc.playerController.windowClick(container.windowId, shot, 0, 1, mc.thePlayer);
                            }
                            nextDelay = (int) (delay.getValue() * MathHelper.getRandomDoubleInRange(0.75, 1.25));
                            timer.reset();
                        }
                    }
                }
            }

            if (mc.thePlayer.openContainer instanceof ContainerBrewingStand container && brewingStand.getValue()) {
                if (isBrewingStandEmpty(container) && openChestTimer.delay(100) && timer.delay(100)) {
                    mc.thePlayer.closeScreen();
                    return;
                }
                for (int shot = 0; shot < container.tileBrewingStand.getSizeInventory(); ++shot) {
                    if (container.tileBrewingStand.getStackInSlot(shot) != null) {
                        if (timer.delay(nextDelay)) {
                            if (usePacket.getValue()) {
                                ItemStack itemstack = mc.thePlayer.openContainer.slotClick(shot, 0, 1, mc.thePlayer);
                                mc.getNetHandler().getNetworkManager().sendPacket(new C0EPacketClickWindow(container.windowId, shot, 0, 1, itemstack, (short) 0));
                            } else {
                                mc.playerController.windowClick(container.windowId, shot, 0, 1, mc.thePlayer);
                            }
                            nextDelay = (int) (delay.getValue() * MathHelper.getRandomDoubleInRange(0.75, 1.25));
                            timer.reset();
                        }
                    }
                }
            }

            if (mc.thePlayer.openContainer instanceof ContainerChest container && isChest) {
                if (isChestEmpty(container) && openChestTimer.delay(100) && timer.delay(100)) {
                    mc.thePlayer.closeScreen();
                    return;
                }
                for (int shot = 0; shot < container.getLowerChestInventory().getSizeInventory(); ++shot) {
                    if (container.getLowerChestInventory().getStackInSlot(shot) != null) {
                        if (timer.delay(nextDelay) && (isItemUseful(container, shot) || trash.getValue())) {
                            if (usePacket.getValue()) {
                                ItemStack itemstack = mc.thePlayer.openContainer.slotClick(shot, 0, 1, mc.thePlayer);
                                mc.getNetHandler().getNetworkManager().sendPacket(new C0EPacketClickWindow(container.windowId, shot, 0, 1, itemstack, (short) 0));
                            } else {
                                mc.playerController.windowClick(container.windowId, shot, 0, 1, mc.thePlayer);
                            }
                            nextDelay = (int) (delay.getValue() * MathHelper.getRandomDoubleInRange(0.75, 1.25));
                            timer.reset();
                        }
                    }
                }
            }
        }
    }

    @EventTarget
    public void onWorldChange(EventWorldChange event) {
        this.setState(false);
    }

    private boolean isChestEmpty(ContainerChest chest) {
        for (int i = 0; i < chest.getLowerChestInventory().getSizeInventory(); ++i) {
            if (chest.getLowerChestInventory().getStackInSlot(i) != null) {
                if (isItemUseful(chest, i) || trash.getValue()) {
                    return false;
                }
            }
        }
        return true;
    }

    private boolean isFurnaceEmpty(ContainerFurnace furnace) {
        for (int i = 0; i < furnace.tileFurnace.getSizeInventory(); ++i) {
            if (furnace.tileFurnace.getStackInSlot(i) != null) {
                return false;
            }
        }
        return true;
    }

    private boolean isBrewingStandEmpty(ContainerBrewingStand brewingStand) {
        for (int i = 0; i < brewingStand.tileBrewingStand.getSizeInventory(); ++i) {
            if (brewingStand.tileBrewingStand.getStackInSlot(i) != null) {
                return false;
            }
        }
        return true;
    }

    private boolean isItemUseful(ContainerChest chest, int shot) {
        ItemStack itemStack = chest.getLowerChestInventory().getStackInSlot(shot);
        Item item = itemStack.getItem();
        if (item instanceof ItemAxe || item instanceof ItemPickaxe) return true;
        if (item instanceof ItemFood) return true;
        if (item instanceof ItemBow || item == Items.arrow) return true;
        if (item instanceof ItemPotion && !ItemUtils.isPotionNegative(itemStack)) return true;
        if (item instanceof ItemSword && ItemUtils.isBestSword(chest, itemStack)) return true;
        if (item instanceof ItemArmor && ItemUtils.isBestArmor(chest, itemStack)) return true;
        if (item instanceof ItemBlock) return true;
        return item instanceof ItemEnderPearl;
    }
}
