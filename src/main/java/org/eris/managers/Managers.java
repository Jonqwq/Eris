package org.eris.managers;

import org.eris.Client;
import org.eris.managers.impl.BanManager;
import org.eris.managers.impl.DynamicIslandManager;
import org.eris.managers.impl.KillsManager;
import org.eris.managers.impl.PingSpoofManager;
import org.eris.utils.msic.MinecraftInstance;

import java.util.HashMap;
import java.util.Map;

public class Managers implements MinecraftInstance {
    private final Map<String, Managers> managers = new HashMap<>();

    public void init() {
        this.addManager(new BanManager());
        this.addManager(new PingSpoofManager());
        this.addManager(new KillsManager());
        this.addManager(new DynamicIslandManager());
        this.managers.forEach((name, manager) -> Client.instance.getEventManager().register(manager));
    }

    public <T extends Managers> T getManager(Class<T> clazz) {
        return clazz.cast(this.managers.get(clazz.getSimpleName()));
    }

    private void addManager(Managers manager) {
        this.managers.put(manager.getClass().getSimpleName(), manager);
    }
}
