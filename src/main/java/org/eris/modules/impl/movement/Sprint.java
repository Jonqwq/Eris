package org.eris.modules.impl.movement;

import org.eris.event.annotations.EventTarget;
import org.eris.event.impl.events.EventStrafe;
import org.eris.modules.Category;
import org.eris.modules.Module;

public class Sprint extends Module {
    public Sprint() {
        super("Sprint", Category.Movement);
    }

    @EventTarget
    public void onStrafe(EventStrafe event) {
        mc.gameSettings.keyBindSprint.setPressed(true);
    }
}
