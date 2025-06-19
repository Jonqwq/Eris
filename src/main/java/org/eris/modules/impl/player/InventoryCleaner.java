package org.eris.modules.impl.player;

import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.GuiGameOver;
import net.minecraft.client.gui.GuiIngameMenu;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.*;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.C0DPacketCloseWindow;
import net.minecraft.network.play.client.C0EPacketClickWindow;
import net.minecraft.network.play.client.C16PacketClientStatus;
import net.minecraft.network.play.server.S2DPacketOpenWindow;
import org.eris.event.annotations.EventTarget;
import org.eris.event.impl.events.EventMotion;
import org.eris.event.impl.events.EventPacket;
import org.eris.event.impl.events.EventWorldChange;
import org.eris.modules.Category;
import org.eris.modules.Module;
import org.eris.modules.value.impl.BoolValue;
import org.eris.modules.value.impl.ModeValue;
import org.eris.modules.value.impl.NumberValue;
import org.eris.utils.player.InventoryUtil;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

public class InventoryCleaner extends Module {
    private final BoolValue postValue = new BoolValue("Post", false);
    private final ModeValue mode = new ModeValue("Mode", new String[]{"OpenInv" ,"Spoof"}, "OpenInv");
    private final NumberValue delay = new NumberValue("Delay", 5, 0, 300, 10);
    public final NumberValue slotWeapon = new NumberValue("Weapon Slot", 1, 1, 9, 1);
    public final NumberValue slotPick = new NumberValue("Pickaxe Slot", 2, 1, 9, 1);
    public final NumberValue slotAxe = new NumberValue("Axe Slot", 3, 1, 9, 1);
    public final NumberValue slotGApple = new NumberValue("Gapple Slot", 4, 1, 9, 1);
    public final NumberValue slotShovel = new NumberValue("Shovel Slot", 5, 1, 9, 1);
    public final NumberValue slotBow = new NumberValue("Bow Slot", 6, 1, 9, 1);
    public final NumberValue slotBlock = new NumberValue("Block Slot", 7, 1, 9, 1);
    public final NumberValue slotPearl = new NumberValue("Pearl Slot", 8, 1, 9, 1);

    public final String[] serverItems = {"选择游戏", "加入游戏", "职业选择菜单", "玩法投票", "离开房间", "离开对局", "再来一局", "selector", "tracking compass", "(right click)", "tienda ", "perfil", "salir", "shop", "collectibles", "game", "profil", "lobby", "show all", "hub", "friends only", "cofre", "(click", "teleport", "play", "exit", "hide all", "jeux", "gadget", " (activ", "emote", "amis", "bountique", "choisir", "choose "};
    private final int[] bestArmorPieces = new int[4];
    private final List<Integer> trash = new ArrayList<>();
    private final int[] bestToolSlots = new int[3];
    private final List<Integer> gappleStackSlots = new ArrayList<>();
    private int bestSwordSlot;
    private int bestPearlSlot;
    private int bestBowSlot;
    private boolean serverOpen;
    private boolean clientOpen;
    private int ticksSinceLastClick;
    private boolean nextTickCloseInventory;

    public InventoryCleaner() {
        super("InventoryCleaner", Category.Player);
    }

    @EventTarget
    private void onPacket(EventPacket event) {
        final Packet<?> packet = event.getPacket();
        if (packet instanceof S2DPacketOpenWindow) {
            this.clientOpen = false;
            this.serverOpen = false;
        }
        if (packet instanceof C16PacketClientStatus clientStatus) {
            if (clientStatus.getStatus() == C16PacketClientStatus.EnumState.OPEN_INVENTORY_ACHIEVEMENT) {
                this.clientOpen = true;
                this.serverOpen = true;
            }
        } else if (packet instanceof C0DPacketCloseWindow packetCloseWindow) {
            if (packetCloseWindow.windowId == mc.thePlayer.inventoryContainer.windowId) {
                this.clientOpen = false;
                this.serverOpen = false;
            }
        } else if (packet instanceof C0EPacketClickWindow && !mc.thePlayer.isUsingItem()) {
            this.ticksSinceLastClick = 0;
        }
    }

    @EventTarget
    private void onMotion(EventMotion event) {
        if (mc.currentScreen instanceof GuiGameOver) {
            this.setState(false);
        }

        if ((postValue.getValue() && event.isPost()) || (!postValue.getValue() && event.isPre())) {
            if (!mc.thePlayer.isOnLadder() && !mc.thePlayer.isUsingItem() && (mc.currentScreen == null || mc.currentScreen instanceof GuiChat || mc.currentScreen instanceof GuiInventory || !mc.thePlayer.isSpectator() || mc.currentScreen instanceof GuiIngameMenu)) {

                this.ticksSinceLastClick++;

                if (this.ticksSinceLastClick < Math.floor(this.delay.getValue() / 50)) return;

                if (this.clientOpen || (mc.currentScreen == null && this.mode.getValue().equals("Spoof"))) {
                    this.clear();

                    for (int slot = InventoryUtil.INCLUDE_ARMOR_BEGIN; slot < InventoryUtil.END; slot++) {
                        final ItemStack stack = mc.thePlayer.inventoryContainer.getSlot(slot).getStack();

                        if (stack != null) {
                            if (stack.getItem() instanceof ItemSword && InventoryUtil.isBestSword(mc.thePlayer, stack)) {
                                this.bestSwordSlot = slot;
                            } else if (stack.getItem() instanceof ItemTool && InventoryUtil.isBestTool(mc.thePlayer, stack)) {
                                final int toolType = InventoryUtil.getToolType(stack);
                                if (toolType != -1 && slot != this.bestToolSlots[toolType])
                                    this.bestToolSlots[toolType] = slot;
                            } else if (stack.getItem() instanceof ItemArmor armor && InventoryUtil.isBestArmor(mc.thePlayer, stack)) {
                                final int pieceSlot = this.bestArmorPieces[armor.armorType];
                                if (pieceSlot == -1 || slot != pieceSlot) {
                                    this.bestArmorPieces[armor.armorType] = slot;
                                }
                            } else if (stack.getItem() instanceof ItemBow && InventoryUtil.isBestBow(mc.thePlayer, stack)) {
                                if (slot != this.bestBowSlot) {
                                    this.bestBowSlot = slot;
                                }
                            } else if (stack.getItem() instanceof ItemAppleGold) {
                                this.gappleStackSlots.add(slot);
                            } else if (stack.getItem() instanceof ItemEnderPearl) {
                                this.bestPearlSlot = slot;
                            } else if (!this.trash.contains(slot) && !isValidStack(stack)) {
                                if (Arrays.stream(serverItems).anyMatch(stack.getDisplayName()::contains)) continue;
                                if (stack.getItem() instanceof ItemSkull) continue;
                                this.trash.add(slot);
                            }
                        }
                    }

                    final boolean busy = (!this.trash.isEmpty()) || this.equipArmor(false) || this.sortItems(false);

                    if (!busy) {
                        if (this.nextTickCloseInventory) {
                            if (!mode.is("OpenInv")) this.close();
                            this.nextTickCloseInventory = false;
                        } else {
                            this.nextTickCloseInventory = true;
                        }
                        return;
                    } else {
                        boolean waitUntilNextTick = !this.serverOpen;

                        if (!mode.is("OpenInv")) {
                            this.open();
                        }

                        if (this.nextTickCloseInventory)
                            this.nextTickCloseInventory = false;

                        if (waitUntilNextTick) return;
                    }

                    if (this.equipArmor(true)) {
                        return;
                    }

                    if (this.dropItem(this.trash)) {
                        return;
                    }

                    this.sortItems(true);
                }
            }
        }
    }

    @EventTarget
    public void onWorldChange(EventWorldChange event) {
        this.setState(false);
    }


    private boolean sortItems(final boolean moveItems) {
        int goodSwordSlot = this.slotWeapon.getValue().intValue() + 35;

        if (this.bestSwordSlot != -1) {
            if (this.bestSwordSlot != goodSwordSlot) {
                if (moveItems) {
                    this.putItemInSlot(goodSwordSlot, this.bestSwordSlot);
                    this.bestSwordSlot = goodSwordSlot;
                }

                return true;
            }
        }
        int goodBowSlot = this.slotBow.getValue().intValue() + 35;

        if (this.bestBowSlot != -1) {
            if (this.bestBowSlot != goodBowSlot) {
                if (moveItems) {
                    this.putItemInSlot(goodBowSlot, this.bestBowSlot);
                    this.bestBowSlot = goodBowSlot;
                }
                return true;
            }
        }
        int goodGappleSlot = this.slotGApple.getValue().intValue() + 35;

        if (!this.gappleStackSlots.isEmpty()) {
            this.gappleStackSlots.sort(Comparator.comparingInt(slot -> mc.thePlayer.inventoryContainer.getSlot(slot).getStack().stackSize));

            final int bestGappleSlot = this.gappleStackSlots.get(0);

            if (bestGappleSlot != goodGappleSlot) {
                if (moveItems) {
                    this.putItemInSlot(goodGappleSlot, bestGappleSlot);
                    this.gappleStackSlots.set(0, goodGappleSlot);
                }
                return true;
            }
        }


        final int[] toolSlots = {
                slotPick.getValue().intValue() + 35,
                slotAxe.getValue().intValue() + 35,
                slotShovel.getValue().intValue() + 35};

        for (final int toolSlot : this.bestToolSlots) {
            if (toolSlot != -1) {
                final int type = InventoryUtil.getToolType(mc.thePlayer.inventoryContainer.getSlot(toolSlot).getStack());

                if (type != -1) {
                    if (toolSlot != toolSlots[type]) {
                        if (moveItems) {
                            this.putToolsInSlot(type, toolSlots);
                        }
                        return true;
                    }
                }
            }
        }

        int goodBlockSlot = this.slotBlock.getValue().intValue() + 35;
        int mostBlocksSlot = getMostBlocks();
        if (mostBlocksSlot != -1 && mostBlocksSlot != goodBlockSlot) {
            Slot slot = mc.thePlayer.inventoryContainer.getSlot(goodBlockSlot);
            ItemStack stack = slot.getStack();
            if (!(stack != null && stack.getItem() instanceof ItemBlock && stack.stackSize >= mc.thePlayer.inventoryContainer.getSlot(mostBlocksSlot).getStack().stackSize && Arrays.stream(serverItems).noneMatch(stack.getDisplayName().toLowerCase()::contains))) {
                this.putItemInSlot(goodBlockSlot, mostBlocksSlot);
            }
        }

        int goodPearlSlot = this.slotPearl.getValue().intValue() + 35;

        if (this.bestPearlSlot != -1) {
            if (this.bestPearlSlot != goodPearlSlot) {
                if (moveItems) {
                    this.putItemInSlot(goodPearlSlot, this.bestPearlSlot);
                    this.bestPearlSlot = goodPearlSlot;
                }
                return true;
            }
        }
        return false;
    }

    private boolean dropItem(final List<Integer> listOfSlots) {
        if (!listOfSlots.isEmpty()) {
            int slot = listOfSlots.remove(0);
            InventoryUtil.windowClick(mc, slot, 1, InventoryUtil.ClickType.DROP_ITEM);
            return true;
        }
        return false;
    }

    public int getMostBlocks() {
        int stack = 0;
        int biggestSlot = -1;
        for (int i = 9; i < 45; i++) {
            Slot slot = mc.thePlayer.inventoryContainer.getSlot(i);
            ItemStack itemStack = slot.getStack();
            if (itemStack != null && itemStack.getItem() instanceof ItemBlock && itemStack.stackSize > stack && Arrays.stream(serverItems).noneMatch(itemStack.getDisplayName().toLowerCase()::contains)) {
                stack = itemStack.stackSize;
                biggestSlot = i;
            }
        }
        return biggestSlot;
    }

    private boolean equipArmor(boolean moveItems) {
        for (int i = 0; i < this.bestArmorPieces.length; i++) {
            final int piece = this.bestArmorPieces[i];

            if (piece != -1) {
                int armorPieceSlot = i + 5;
                final ItemStack stack = mc.thePlayer.inventoryContainer.getSlot(armorPieceSlot).getStack();
                if (stack != null) {
                    continue;
                }

                if (moveItems) {
                    InventoryUtil.windowClick(mc, piece, 0, InventoryUtil.ClickType.SHIFT_CLICK);
                }
                return true;
            }
        }
        return false;
    }

    private void putItemInSlot(final int slot, final int slotIn) {
        InventoryUtil.windowClick(mc, slotIn, slot - 36, InventoryUtil.ClickType.SWAP_WITH_HOT_BAR_SLOT);
    }

    private void putToolsInSlot(final int tool, final int[] toolSlots) {
        final int toolSlot = toolSlots[tool];
        InventoryUtil.windowClick(mc, this.bestToolSlots[tool], toolSlot - 36, InventoryUtil.ClickType.SWAP_WITH_HOT_BAR_SLOT);
        this.bestToolSlots[tool] = toolSlot;
    }

    private static boolean isValidStack(final ItemStack stack) {
        if (stack.getItem() instanceof ItemBlock && InventoryUtil.isStackValidToPlace(stack)) {
            return true;
        } else if (stack.getItem() instanceof ItemPotion && InventoryUtil.isBuffPotion(stack)) {
            return true;
        } else if (stack.getItem() instanceof ItemFood && InventoryUtil.isGoodFood(stack)) {
            return true;
        } else {
            return InventoryUtil.isGoodItem(stack);
        }
    }

    @Override
    public void onEnable() {
        this.ticksSinceLastClick = 0;
        this.clientOpen = mc.currentScreen instanceof GuiInventory;
        this.serverOpen = this.clientOpen;
    }

    @Override
    public void onDisable() {
        this.close();
        this.clear();
    }

    private void open() {
        if (!this.clientOpen && !this.serverOpen) {
            mc.thePlayer.sendQueue.addToSendQueue(new C16PacketClientStatus(C16PacketClientStatus.EnumState.OPEN_INVENTORY_ACHIEVEMENT));
            this.serverOpen = true;
        }
    }

    private void close() {
        if (!this.clientOpen && this.serverOpen) {
            mc.thePlayer.sendQueue.addToSendQueue(new C0DPacketCloseWindow(mc.thePlayer.inventoryContainer.windowId));
            this.serverOpen = false;
        }
    }

    private void clear() {
        this.trash.clear();
        this.bestBowSlot = -1;
        this.bestSwordSlot = -1;
        this.gappleStackSlots.clear();
        Arrays.fill(this.bestArmorPieces, -1);
        Arrays.fill(this.bestToolSlots, -1);
    }
}
