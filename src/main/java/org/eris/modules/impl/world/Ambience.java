package org.eris.modules.impl.world;

import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S03PacketTimeUpdate;
import org.eris.event.annotations.EventTarget;
import org.eris.event.impl.events.EventPacket;
import org.eris.event.impl.events.EventUpdate;
import org.eris.modules.Category;
import org.eris.modules.Module;
import org.eris.modules.value.impl.BoolValue;
import org.eris.modules.value.impl.ModeValue;
import org.eris.modules.value.impl.NumberValue;

public class Ambience extends Module {
    private final ModeValue mode = new ModeValue("Time Mode", new String[]{"Static", "Cycle"}, "Static");
    private final ModeValue weatherMode = new ModeValue("Weather Mode", new String[]{"Clear", "Rain"}, "Clear");
    private final NumberValue cycleSpeed = new NumberValue("Cycle Speed", 24.0, 1.0, 24.0, 1.0);
    private final BoolValue reverseCycle = new BoolValue("Reverse Cycle", false);
    private final NumberValue time = new NumberValue("Static Time", 24000.0, 0.0, 24000.0, 100.0);
    private final NumberValue rainStrength = new NumberValue("Rain Strength", 0.1, 0.1, 0.5, 0.05);
    private final BoolValue displayTag = new BoolValue("Display Tag", false);

    private int timeCycle = 0;

    public Ambience() {
        super("Ambience", Category.World);
    }

    public void onEnable() {
        timeCycle = 0;
    }

    @EventTarget
    public void onUpdate(EventUpdate event) {
        this.setSuffix((displayTag.getValue() ? "Time: " + (mode.getValue().equalsIgnoreCase("cycle") ? "Cycle" + (reverseCycle.getValue() ? ", Reverse" : "") : "Static, " + time.getValue().toString()) + " | Weather: " + weatherMode.getValue() : ""));
        if (mode.getValue().equalsIgnoreCase("static")) {
            mc.theWorld.setWorldTime(time.getValue().intValue());
        } else {
            mc.theWorld.setWorldTime(timeCycle);
            timeCycle += (int) ((reverseCycle.getValue() ? -cycleSpeed.getValue() : cycleSpeed.getValue()) * 10);

            if (timeCycle > 24000) {
                timeCycle = 0;
            } else if (timeCycle < 0) {
                timeCycle = 24000;
            }
        }
        if (weatherMode.getValue().equalsIgnoreCase("clear")) {
            mc.theWorld.setRainStrength(0f);
        } else {
            mc.theWorld.setRainStrength(rainStrength.getValue().floatValue());
        }
    }

    @EventTarget
    public void onPacket(EventPacket event) {
        Packet<?> packet = event.getPacket();
        if (packet instanceof S03PacketTimeUpdate) {
            event.cancelEvent();
        }
    }
}
