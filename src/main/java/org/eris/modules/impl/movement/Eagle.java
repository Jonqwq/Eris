package org.eris.modules.impl.movement;

import net.minecraft.block.Block;
import net.minecraft.block.BlockAir;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.client.C08PacketPlayerBlockPlacement;
import net.minecraft.network.play.client.C0APacketAnimation;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import org.eris.event.annotations.EventTarget;
import org.eris.event.impl.events.EventMotion;
import org.eris.ui.hud.notification.NotificationManager;
import org.eris.modules.Category;
import org.eris.modules.Module;
import org.eris.modules.value.impl.BoolValue;
import org.eris.utils.item.SpoofItemUtil;
import org.eris.utils.player.InventoryUtil;

public class Eagle extends Module {
    private final BoolValue autoPlace = new BoolValue("AutoPlace", false);
    private final BoolValue spoofItem = new BoolValue("SpoofItem", false, autoPlace::getValue);
    private boolean sneaking;
    private boolean keepSneaking;

    public Eagle() {
        super("Eagle", Category.Movement);
    }

    @EventTarget
    public void onMotion(EventMotion event) {
        if (event.isPre()) {
            if (getBlockUnderPlayer(mc.thePlayer) instanceof BlockAir) {
                KeyBinding.setKeyBindState(mc.gameSettings.keyBindSneak.getKeyCode(), true);
                this.sneaking = true;
            } else {
                KeyBinding.setKeyBindState(mc.gameSettings.keyBindSneak.getKeyCode(), false);
                this.sneaking = false;
            }

            if (autoPlace.getValue()) {
                ItemStack item = mc.thePlayer.getHeldItem();

                if (item != null && item.getItem() != null) {
                    MovingObjectPosition obj = mc.objectMouseOver;

                    if (obj != null) {
                        BlockPos blockPos = obj.getBlockPos();
                        Vec3 hitVec = obj.hitVec;

                        if (blockPos != null && !mc.theWorld.isAirBlock(blockPos) && obj.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK && (sneaking || !mc.thePlayer.onGround) && blockPos.getY() <= (mc.thePlayer.posY - 1) && blockPos.getY() > (mc.thePlayer.posY - 3)) {
                            float x = (float) (hitVec.xCoord - (double) blockPos.getX());
                            float y = (float) (hitVec.yCoord - (double) blockPos.getY());
                            float z = (float) (hitVec.zCoord - (double) blockPos.getZ());

                            setSlot();

                            if (item.stackSize != 0 && item.getItem() != null && item.getItem() instanceof ItemBlock) {
                                mc.getNetHandler().getNetworkManager().sendPacket(new C08PacketPlayerBlockPlacement(blockPos, obj.sideHit.getIndex(), item, x, y, z));
                                mc.getNetHandler().getNetworkManager().sendPacket(new C0APacketAnimation());
                            } else {
                                setSlot();
                            }

                        } else if (autoPlace.getValue() && spoofItem.getValue() && SpoofItemUtil.spoofing) {
                            SpoofItemUtil.stopSpoof();
                        }
                    }
                }
            }
        }
    }

    private void setSlot() {
        int blockSlot = InventoryUtil.findBlocks();

        if (blockSlot == -1) {
            NotificationManager.addNotification(NotificationManager.NotificationType.WARNING, "Eagle", "There is no block to place!", 5.0f);
            KeyBinding.setKeyBindState(mc.gameSettings.keyBindSneak.getKeyCode(), true);
            this.keepSneaking = true;
            this.setState(false);
        }

        if (autoPlace.getValue() && spoofItem.getValue() && !SpoofItemUtil.spoofing) {
            SpoofItemUtil.startSpoof(mc.thePlayer.inventory.currentItem);
        }

        mc.thePlayer.inventory.currentItem = blockSlot;
        mc.playerController.updateController();
    }

    @Override
    public void onEnable() {
        this.sneaking = false;
        this.keepSneaking = false;
        if (mc.thePlayer != null) {
            mc.thePlayer.setSneaking(false);
        }
    }

    @Override
    public void onDisable() {
        this.sneaking = false;
        if (!this.keepSneaking) {
            KeyBinding.setKeyBindState(mc.gameSettings.keyBindSneak.getKeyCode(), false);
        }
        if (autoPlace.getValue() && spoofItem.getValue() && SpoofItemUtil.spoofing) {
            SpoofItemUtil.stopSpoof();
        }
    }

    public static Block getBlock(BlockPos pos) {
        return mc.theWorld.getBlockState(pos).getBlock();
    }

    public static Block getBlockUnderPlayer(final EntityPlayer player) {
        return getBlock(new BlockPos(player.posX, player.posY - 1.0, player.posZ));
    }
}
