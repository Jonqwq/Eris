package org.eris.modules;

import org.eris.modules.impl.msic.IMBlocker;
import lombok.Getter;
import net.minecraft.client.Minecraft;
import org.eris.Client;
import org.eris.event.annotations.EventTarget;
import org.eris.event.impl.events.EventKey;
import org.eris.event.impl.events.EventRender2D;
import org.eris.modules.impl.combat.*;
import org.eris.modules.impl.movement.*;
import org.eris.modules.impl.msic.*;
import org.eris.modules.impl.player.*;
import org.eris.modules.impl.render.*;
import org.eris.modules.impl.world.*;
import org.eris.modules.value.Value;

import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Collectors;

public class ModuleManager {
    @Getter
    private final Map<String, Module> moduleMap = new HashMap<>();
    private boolean enabledNeededMod = true;

    public void init() {
        Client.instance.getEventManager().register(this);
        Client.instance.getHudManager().init();
        Minecraft.logger.info("[Client] Init Modules");

        // Combat
        this.addModule(new AimAssist());
        this.addModule(new AntiFireBall());
        this.addModule(new AutoClicker());
        this.addModule(new BackTrack());
        this.addModule(new NoClickDelay());
        this.addModule(new SuperKnockBack());
        // this.addModule(new Test());
        this.addModule(new ThroughGrass());
        this.addModule(new Velocity());

        // Movement
        this.addModule(new Eagle());
        this.addModule(new InventoryMove());
        this.addModule(new NoJumpDelay());
        this.addModule(new Sprint());

        // Misc
        this.addModule(new IMBlocker());
        this.addModule(new Teams());
        this.addModule(new IslandTest());

        // Player
        this.addModule(new AutoTool());
        this.addModule(new Blink());
        this.addModule(new ContainerStealer());
        this.addModule(new FastPlace());
        this.addModule(new InventoryCleaner());
        this.addModule(new PingSpoof());

        // Render
        this.addModule(new BetterCamera());
        this.addModule(new Chams());
        this.addModule(new ClickGUI());
        this.addModule(new DashTrail());
        this.addModule(new ESP());
        this.addModule(new FireFlies());
        this.addModule(new FullBright());
        this.addModule(new GlowESP());
        this.addModule(new Hat());
        this.addModule(new HUD());
        this.addModule(new ItemPhysics());
        this.addModule(new JumpCircles());
        this.addModule(new Notification());
        this.addModule(new PlayerMarker());
        this.addModule(new Projectile());

        // World
        this.addModule(new Ambience());
        this.addModule(new CancelC03());
        this.sortModulesByName();
    }

    public void sortModulesByName() {
        ArrayList<Map.Entry<String, Module>> entryList = new ArrayList<>(this.moduleMap.entrySet());
        entryList.sort(Comparator.comparing(entry -> entry.getValue().getName()));
        this.moduleMap.clear();
        for (Map.Entry<String, Module> entry2 : entryList) {
            this.moduleMap.put(entry2.getKey(), entry2.getValue());
        }
    }

    public void addModule(Module module) {
        for (Field field : module.getClass().getDeclaredFields()) {
            try {
                field.setAccessible(true);
                Object obj = field.get(module);
                if (!(obj instanceof Value)) continue;
                module.getValues().add((Value<?>)obj);
            } catch (IllegalAccessException ignore) {
            }
        }
        this.moduleMap.put(module.getClass().getSimpleName(), module);
    }

    public <T extends Module> T getModule(Class<T> cls) {
        return cls.cast(this.moduleMap.get(cls.getSimpleName()));
    }

    public Module getModule(String name) {
        for (Module module : this.moduleMap.values()) {
            if (!module.getName().equalsIgnoreCase(name)) continue;
            return module;
        }
        return null;
    }

    @EventTarget
    public void onKey(EventKey event) {
        this.moduleMap.values().stream().filter(module -> module.getKey() == event.getKey() && event.getKey() != -1).forEach(Module::toggle);
    }

    public List<Module> getModsByPage(Category.Pages pages) {
        return this.moduleMap.values().stream().filter(module -> module.getCategory().pages == pages).collect(Collectors.toList());
    }

    public List<Module> getModsByCategory(Category category) {
        return this.moduleMap.values().stream().filter(module -> module.getCategory() == category).collect(Collectors.toList());
    }

    @EventTarget
    private void on2DRender(EventRender2D event) {
        if (this.enabledNeededMod) {
            this.enabledNeededMod = false;
            this.moduleMap.values().stream().filter(Module::isAlwaysEnabled).forEach(module -> module.setState(true));
        }
    }
}
