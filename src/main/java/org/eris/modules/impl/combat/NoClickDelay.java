package org.eris.modules.impl.combat;

import org.eris.event.annotations.EventTarget;
import org.eris.event.impl.events.EventMotion;
import org.eris.modules.Category;
import org.eris.modules.Module;
public class NoClickDelay extends Module {
    public NoClickDelay() {
        super("NoClickDelay", Category.Combat);
    }

    @EventTarget
    public void onMotion(EventMotion event) {
        if (mc.thePlayer != null && mc.theWorld != null) {
            mc.leftClickCounter = 0;
        }
    }
}
