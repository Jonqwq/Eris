package org.eris.modules;

import lombok.Getter;
import lombok.Setter;
import net.minecraft.util.EnumChatFormatting;
import org.eris.Client;
import org.eris.managers.impl.DynamicIslandManager;
import org.eris.modules.impl.render.Notification;
import org.eris.modules.value.Value;
import org.eris.ui.hud.notification.NotificationManager;
import org.eris.utils.msic.MinecraftInstance;
import org.eris.utils.render.animation.Animation;
import org.eris.utils.render.animation.Direction;
import org.eris.utils.render.animation.impl.DecelerateAnimation;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class Module implements MinecraftInstance {
    private final Animation moduleListAnimation = new DecelerateAnimation(250, 1).setDirection(Direction.BACKWARDS);
    private final Animation menuSizeAnimation = new DecelerateAnimation(200, 0.05);
    private final List<Value<?>> values = new ArrayList<>();
    private boolean isValuesVisible = false;
    private boolean alwaysEnabled = false;
    private boolean state = false;
    private int animationAlpha;
    private int animationAlphaII;
    private float valuesHeight;
    private Category category;
    private String suffix;
    private String name;
    private int key = -1;

    public Module(String name, Category category) {
        this.name = name;
        this.category = category;
        this.suffix = "";
    }

    public void setState(boolean state) {
        if (this.state == state) {
            return;
        }

        this.state = state;

        if (mc.theWorld != null) {
            mc.theWorld.playSound(mc.thePlayer.posX, mc.thePlayer.posY, mc.thePlayer.posZ, "random.click", 0.5f, state ? 0.6f : 0.5f, false);
        }

        if (state) {
            Client.instance.getEventManager().register(this);
            this.onEnable();

            if (Notification.notiMode.is("Dynamic Island")) {
                Client.instance.getManagers().getManager(DynamicIslandManager.class).addContent(this);
            } else {
                NotificationManager.addNotification(NotificationManager.NotificationType.SUCCESS, "Module Toggled", this.name + " was §2enabled");
            }
        } else {
            Client.instance.getEventManager().unregister(this);
            this.onDisable();

            if (Notification.notiMode.is("Dynamic Island")) {
                Client.instance.getManagers().getManager(DynamicIslandManager.class).addContent(this);
            } else {
                NotificationManager.addNotification(NotificationManager.NotificationType.DISABLE, "Module Toggled", this.name + " was §4disabled");
            }
        }
    }

    public float getTotalValueHeight(boolean ignoreVisible) {
        float totalHeight = 0;

        if (this.isValuesVisible || ignoreVisible) {
            for (Value<?> value : this.getValues()) {
                if (!value.isAvailable()) continue;
                totalHeight += value.getHeight();
            }
        }

        return totalHeight;
    }

    public void setSuffix(Object obj) {
        String suffix = obj.toString();
        this.suffix = suffix.isEmpty() ? suffix : String.format("§f%s§7", EnumChatFormatting.GRAY + suffix);
    }

    public <T extends Module> T getModule(Class<T> clazz) {
        return Client.instance.getModuleManager().getModule(clazz);
    }

    public void toggle() {
        this.setState(!this.state);
    }

    public void onEnable() {
    }

    public void onDisable() {
    }
}
