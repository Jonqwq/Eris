package org.eris.event.impl.events;

import org.eris.event.impl.Event;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.entity.Entity;

@Getter
public class EventAttack implements Event {
    private final boolean pre;
    @Setter
    private Entity target;

    public EventAttack(Entity entity, boolean pre) {
        this.target = entity;
        this.pre = pre;
    }

    public boolean isPost() {
        return !pre;
    }
}
