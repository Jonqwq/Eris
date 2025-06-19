package org.eris.managers.impl;

import net.minecraft.entity.Entity;
import org.eris.event.annotations.EventTarget;
import org.eris.event.impl.events.EventAttack;
import org.eris.event.impl.events.EventUpdate;
import org.eris.event.impl.events.EventWorldChange;
import org.eris.managers.Managers;
import org.eris.ui.hud.notification.NotificationManager;
import org.eris.utils.MSTimer;
import org.eris.utils.target.TargetUtils;

import java.util.concurrent.CopyOnWriteArrayList;

public class KillsManager extends Managers {
    private final CopyOnWriteArrayList<Entity> attackedEntityList = new CopyOnWriteArrayList<>();
    private final MSTimer lastAttackTimer = new MSTimer();
    private final MSTimer delay = new MSTimer();
    private boolean inCombat = false;
    public static int deaths = 0;
    public static int kills = 0;
    private int tempKills = 0;
    private Entity target;

    @EventTarget
    public void onAttack(EventAttack event) {
        Entity target = event.getTarget();
        if (target != null) {
            if (TargetUtils.selectedTarget(target, true)) {
                this.target = target;
                if (!attackedEntityList.contains(target)) {
                    attackedEntityList.add(target);
                }
            }
            lastAttackTimer.reset();
        }
    }

    @EventTarget
    public void onUpdate(EventUpdate event) {
        if (mc.thePlayer.isDead() || mc.thePlayer.getHealth() <= 0) return;

        if (!attackedEntityList.isEmpty()) {
            for (Entity entity : attackedEntityList) {
                if (entity.isDead()) {
                    playerDeathEvent();
                    attackedEntityList.remove(entity);
                }
            }
        }

        inCombat = false;

        if (!lastAttackTimer.hasTimePassed(1000)) {
            inCombat = true;
            return;
        }

        if (target != null) {
            if (mc.thePlayer.getDistanceToEntity(target) > 7 || !inCombat || target.isDead()) {
                inCombat = false;
                target = null;
            }
        }
    }

    @EventTarget
    public void onWorld(EventWorldChange event) {
        inCombat = false;
        target = null;
        attackedEntityList.clear();
    }

    private void playerDeathEvent() {
        ++kills;
        ++tempKills;

        if (delay.hasTimePassed(5000)) {
            NotificationManager.addNotification(NotificationManager.NotificationType.SUCCESS, "KillCounter", "Killed " + tempKills + " " + (tempKills > 1 ? "players" : "player"));
            tempKills = 0;
            delay.reset();
        }

        if (!inCombat && tempKills != 0 && delay.hasTimePassed(5000)) {
            NotificationManager.addNotification(NotificationManager.NotificationType.SUCCESS, "KillCounter", "Killed " + tempKills + " " + (tempKills > 1 ? "players" : "player"));
            tempKills = 0;
            delay.reset();
        }
    }
}
