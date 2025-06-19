package org.eris.event.impl.events;

import org.eris.event.impl.CancellableEvent;
import lombok.Getter;

@Getter
public class EventKey extends CancellableEvent {
    private final int key;

    public EventKey(int key) {
        this.key = key;
    }
}
