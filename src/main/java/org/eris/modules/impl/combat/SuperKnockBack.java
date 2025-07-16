package org.eris.modules.impl.combat;

import org.eris.event.annotations.EventTarget;
import org.eris.event.impl.events.EventAttack;
import org.eris.event.impl.events.EventUpdate;
import org.eris.modules.Category;
import org.eris.modules.Module;
import org.eris.modules.value.impl.BoolValue;
import org.eris.modules.value.impl.ModeValue;
import net.minecraft.network.play.client.C0BPacketEntityAction;

public class SuperKnockBack extends Module {
    private final ModeValue mode = new ModeValue("Mode", new String[]{"WTap", "Packet"}, "WTap");
    private final BoolValue onlyMoveValue = new BoolValue("OnlyMove", true);
    private final BoolValue onlyGroundValue = new BoolValue("OnlyGround", false);
    public static boolean sprint = true;

    public SuperKnockBack() {
        super("SuperKnockBack", Category.Combat);
    }

    @Override
    public void onEnable() {
        sprint = true;
    }

    @EventTarget
    public void onAttack(EventAttack event) {
        if (mc.thePlayer.moveForward <= 0 && onlyMoveValue.getValue() || !mc.thePlayer.onGround && onlyGroundValue.getValue()) {
            return;
        }
        if (event.isPre()) {
            switch (mode.getValue()) {
                case "WTap":
                    if (mc.thePlayer.serverSprintState == mc.thePlayer.isSprinting()) {
                        sprint = !mc.thePlayer.serverSprintState;
                    }
                    break;
                case "Packet":
                    if (mc.thePlayer.isSprinting()) {
                        mc.getNetHandler().addToSendQueue(new C0BPacketEntityAction(mc.thePlayer, C0BPacketEntityAction.Action.STOP_SPRINTING));
                    }
                    mc.getNetHandler().addToSendQueue(new C0BPacketEntityAction(mc.thePlayer, C0BPacketEntityAction.Action.START_SPRINTING));
                    mc.getNetHandler().addToSendQueue(new C0BPacketEntityAction(mc.thePlayer, C0BPacketEntityAction.Action.STOP_SPRINTING));
                    mc.getNetHandler().addToSendQueue(new C0BPacketEntityAction(mc.thePlayer, C0BPacketEntityAction.Action.START_SPRINTING));
                    mc.thePlayer.setSprinting(true);
                    mc.thePlayer.serverSprintState = true;
                    break;
            }
        }
    }

    @EventTarget
    public void onUpdate(EventUpdate event) {
        this.setSuffix(this.mode.getValue());
    }
}
