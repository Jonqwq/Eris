package org.eris.modules.impl.combat;

import net.minecraft.item.ItemBow;
import net.minecraft.item.ItemEnderPearl;
import net.minecraft.item.ItemFood;
import net.minecraft.util.MovingObjectPosition;
import org.eris.event.annotations.EventTarget;
import org.eris.event.impl.events.EventAttack;
import org.eris.event.impl.events.EventTick;
import org.eris.modules.Category;
import org.eris.modules.Module;
import org.eris.modules.value.impl.BoolValue;
import org.eris.modules.value.impl.NumberValue;
import org.eris.utils.MSTimer;
import org.eris.utils.client.MathUtil;
import org.eris.utils.player.PlayerUtil;

public class AutoClicker extends Module {
    private final NumberValue minCps = new NumberValue("MinCPS", 8, 1, 20, 0.1);
    private final NumberValue maxCps = new NumberValue("MaxCPS", 14, 1, 20, 0.1);
    private final BoolValue rightClick = new BoolValue("Right Click", true);
    private final BoolValue leftClick = new BoolValue("Left Click", true);
    private final BoolValue hitSelect = new BoolValue("Hit Select", false);
    private final BoolValue breakBlocks = new BoolValue("Break Blocks", true);
    private final BoolValue butterFly = new BoolValue("ButterFly", false);

    private final MSTimer timer = new MSTimer();
    private int ticksDown, attackTicks;
    private long nextSwing;

    public AutoClicker() {
        super("AutoClicker", Category.Combat);
    }

    @Override
    public void onEnable() {
        this.timer.reset();
    }

    @EventTarget
    public void onTick(EventTick event) {
        this.attackTicks++;

        if (timer.finished(this.nextSwing) && (!hitSelect.getValue() || attackTicks >= 10 || mc.thePlayer.hurtTime > 0 && timer.finished(this.nextSwing)) && mc.currentScreen == null) {
            final long clicks = (long) (MathUtil.getRandomBetween(minCps.getValue(), maxCps.getValue()) * 1.5);

            if (mc.gameSettings.keyBindAttack.isKeyDown()) {
                ticksDown++;
            } else {
                ticksDown = 0;
            }

            if (this.nextSwing >= 50 * 2 && butterFly.getValue()) {
                this.nextSwing = (long) (Math.random() * 100);
            } else {
                this.nextSwing = 1000 / clicks;
            }

            if (rightClick.getValue() && mc.gameSettings.keyBindUseItem.isKeyDown() && !mc.gameSettings.keyBindAttack.isKeyDown()) {
                if (mc.thePlayer.getHeldItem().getItem() instanceof ItemEnderPearl || mc.thePlayer.getHeldItem().getItem() instanceof ItemBow || mc.thePlayer.getHeldItem().getItem() instanceof ItemFood) return;
                PlayerUtil.sendClick(1, true);
                if (Math.random() > 0.9) {
                    PlayerUtil.sendClick(1, true);
                }
            }

            if (leftClick.getValue() && ticksDown > 1 && !mc.gameSettings.keyBindUseItem.isKeyDown() && (!breakBlocks.getValue() || mc.objectMouseOver == null || mc.objectMouseOver.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK)) {
                PlayerUtil.sendClick(0, true);
            } else if (!breakBlocks.getValue()) {
                mc.playerController.curBlockDamageMP = 0;
            }

            this.timer.reset();
        }
    }

    @EventTarget
    public void onAttack(EventAttack event) {
        this.attackTicks = 0;
    }
}
