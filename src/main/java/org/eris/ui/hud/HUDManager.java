package org.eris.ui.hud;

import net.minecraft.client.Minecraft;
import org.eris.Client;
import org.eris.ui.hud.impl.*;
import org.eris.modules.value.Value;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

public class HUDManager {
    public Map<String, HUD> hudObjects = new HashMap<>();

    public void init() {
        this.add(new PlayerTracker());
        this.add(new ModuleList());
        this.add(new Inventory());
        this.add(new SessionInfo());
        this.add(new Title());
        this.add(new Effects());
        this.add(new Scoreboard());
    }

    private void add(HUD hud) {
        this.hudObjects.put(hud.getClass().getSimpleName(), hud);
        for (Field field : hud.getClass().getDeclaredFields()) {
            try {
                field.setAccessible(true);
                Object obj = field.get(hud);
                if (!(obj instanceof Value)) continue;
                hud.module.getValues().add((Value<?>)obj);
            }
            catch (IllegalAccessException e) {
                Minecraft.logger.error(e);
            }
        }
        Client.instance.getModuleManager().getModuleMap().put(hud.getClass().getSimpleName(), hud.module);
    }
}

