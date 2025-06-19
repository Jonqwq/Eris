package org.eris.modules.impl.msic;

import org.eris.modules.Category;
import org.eris.modules.Module;
import org.eris.ui.hud.notification.NotificationManager;

public class IslandTest extends Module {
    public IslandTest() {
        super("IslandTest", Category.Misc);
    }

    @Override
    public void onEnable() {
        NotificationManager.addNotification(NotificationManager.NotificationType.INFO, "Info Test", "This is a info island test");
    }

    @Override
    public void onDisable() {
        NotificationManager.addNotification(NotificationManager.NotificationType.WARNING, "Warning Test", "This is a warning island test");
    }
}
