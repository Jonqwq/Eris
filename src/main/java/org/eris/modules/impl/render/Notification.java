package org.eris.modules.impl.render;

import net.minecraft.client.renderer.GlStateManager;
import org.eris.event.annotations.EventTarget;
import org.eris.event.impl.events.EventRender2D;
import org.eris.ui.hud.notification.NotificationManager;
import org.eris.modules.Category;
import org.eris.modules.Module;
import org.eris.modules.value.impl.ModeValue;

public class Notification extends Module {
    public static final ModeValue notiMode = new ModeValue("Mode", new String[]{"Dynamic Island", "Corner", "Center"}, "Corner");
    public static final ModeValue notiStyle = new ModeValue("Style", new String[]{"Exhibition", "Xylitol", "White", "Simple"}, "Exhibition", () -> !notiMode.is("Dynamic Island"));
    public static final ModeValue notiColor = new ModeValue("Color", new String[]{"White", "Black"}, "White", () -> notiStyle.is("Exhibition") && !notiMode.is("Dynamic Island"));
    public static final ModeValue notiAnimation = new ModeValue("Animation", new String[]{"Side", "Zoom"}, "Side", () -> !notiMode.is("Dynamic Island"));

    public Notification() {
        super("Notification", Category.Render);
    }

    @EventTarget
    public void onRender2D(EventRender2D event) {
        if (!notiMode.is("Dynamic Island")) {
            GlStateManager.resetColor();
            NotificationManager.drawNotifications();
        }
    }
}
