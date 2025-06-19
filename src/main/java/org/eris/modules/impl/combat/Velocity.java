package org.eris.modules.impl.combat;

import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S12PacketEntityVelocity;
import org.eris.event.annotations.EventTarget;
import org.eris.event.impl.events.EventMotion;
import org.eris.event.impl.events.EventMoveInput;
import org.eris.event.impl.events.EventPacket;
import org.eris.managers.impl.PingSpoofManager;
import org.eris.modules.Category;
import org.eris.modules.Module;
import org.eris.modules.value.impl.BoolValue;
import org.eris.modules.value.impl.ModeValue;
import org.eris.modules.value.impl.NumberValue;
import org.eris.utils.player.PlayerUtil;

public class Velocity extends Module {
    private final ModeValue mode = new ModeValue("Mode", new String[]{"Legit", "DelayRelease", "Test"}, "Legit");
    public final NumberValue probability = new NumberValue("Probability", 100, 0, 100, 1, () -> mode.is("Legit"));
    public final BoolValue legitTiming = new BoolValue("Legit Timing", false, () -> mode.is("Legit"));
    private final NumberValue delay = new NumberValue("Delay", 10, 1, 50, 1, () -> mode.is("DelayRelease"));
    private final BoolValue pingSpoof = new BoolValue("Ping Spoof", true, () -> mode.is("DelayRelease"));
    private boolean jump;

    public Velocity() {
        super("Velocity", Category.Combat);
    }

    @EventTarget
    public void onMotion(EventMotion event) {
        if (mode.is("Legit")) {
            if (event.isPre()) {
                jump = false;
            }
        }
    }

    @EventTarget
    public void onMoveInput(EventMoveInput event) {
        if (mode.is("Legit")) {
            if (jump && PlayerUtil.hasMotion(mc.thePlayer) && Math.random() * 100 < probability.getValue()) {
                event.setJump(true);
            }
        }
    }

    @EventTarget
    public void onPacket(EventPacket event) {
        final Packet<?> packet = event.getPacket();
        if (event.getEventType() == EventPacket.EventState.RECEIVE) {
            if (packet instanceof S12PacketEntityVelocity s12) {
                switch (mode.getValue()) {
                    case "Legit" -> {
                        if (mc.thePlayer != null) {
                            if (event.isCancelled() || !mc.thePlayer.onGround) {
                                return;
                            }

                            if (s12.getEntityID() == mc.thePlayer.getEntityId() && s12.getMotionY() > 0 && (!legitTiming.getValue() || mc.thePlayer.ticksSinceVelocity <= 14 || mc.thePlayer.onGroundTicks <= 1)) {
                                jump = true;
                            }
                        }
                    }
                    case "DelayRelease" -> {
                        if (s12.getEntityID() == mc.thePlayer.getEntityId() && mc.thePlayer.hurtTime != 0) {
                            PingSpoofManager.spoof(delay.getValue().intValue() * 50, pingSpoof.getValue(), true, pingSpoof.getValue(), false);
                        }
                    }
                    case "Test" -> {
                        if (mc.thePlayer.hurtTime > 0 && mc.thePlayer.onGround) {
                            mc.thePlayer.motionY = 0.4199999;

                            float yaw = mc.thePlayer.rotationYaw * 0.017453292F;

                            mc.thePlayer.motionX -= Math.sin(yaw) * 0.2;
                            mc.thePlayer.motionZ += Math.cos(yaw) * 0.2;
                        }
                        if (mc.thePlayer.hurtTime > 0) {
                            mc.thePlayer.motionX -= 1.0E-7;
                            mc.thePlayer.motionY -= 1.0E-7;
                            mc.thePlayer.motionZ -= 1.0E-7;
                            mc.thePlayer.isAirBorne = true;
                        }
                    }
                }
            }
        }
    }
}
