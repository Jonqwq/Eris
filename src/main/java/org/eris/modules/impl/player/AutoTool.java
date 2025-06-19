package org.eris.modules.impl.player;

import org.eris.event.annotations.EventTarget;
import org.eris.event.impl.events.EventRender2D;
import org.eris.modules.Category;
import org.eris.modules.Module;
import org.eris.modules.value.impl.BoolValue;
import org.eris.utils.item.SpoofItemUtil;
import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MovingObjectPosition;

public class AutoTool extends Module {
    private final BoolValue silent = new BoolValue("Silent", false);
    private int prevItem = 0;
    private boolean mining = false;

    public AutoTool() {
        super("AutoTool", Category.Player);
    }

    @Override
    public void onEnable() {
        prevItem = 0;
    }

    @EventTarget
    public void onRender2D(EventRender2D event) {
        if (!mc.gameSettings.keyBindUseItem.isKeyDown() && mc.gameSettings.keyBindAttack.isKeyDown() && mc.objectMouseOver != null && mc.objectMouseOver.getBlockPos() != null && !mc.theWorld.isAirBlock(mc.objectMouseOver.getBlockPos()) && mc.objectMouseOver.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK) {
            if (!mining) {
                prevItem = mc.thePlayer.inventory.currentItem;
                if (silent.getValue() && !SpoofItemUtil.spoofing) {
                    SpoofItemUtil.startSpoof(prevItem);
                }
            }
            switchSlot();
            mining = true;
        } else {
            if (mining) {
                if (silent.getValue() && SpoofItemUtil.spoofing) {
                    SpoofItemUtil.stopSpoof();
                } else if (!silent.getValue()) {
                    mc.thePlayer.inventory.currentItem = prevItem;
                    mc.playerController.updateController();
                }
                mining = false;
            } else {
                prevItem = mc.thePlayer.inventory.currentItem;
            }
        }
    }

    private void switchSlot() {
        float bestSpeed = 1f;
        int bestSlot = -1;
        BlockPos blockPos = mc.objectMouseOver.getBlockPos();
        if (blockPos == null) return;
        Block block = mc.theWorld.getBlockState(blockPos).getBlock();
        for (int i = 0; i < 9; ++i) {
            float speed;
            ItemStack item = mc.thePlayer.inventory.getStackInSlot(i);
            if (item == null || !((speed = item.getStrVsBlock(block)) > bestSpeed)) continue;
            bestSpeed = speed;
            bestSlot = i;
        }
        if (bestSlot != -1) {
            mc.thePlayer.inventory.currentItem = bestSlot;
        }
    }
}
