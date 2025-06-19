package org.eris.event.impl.events;

import lombok.Getter;
import lombok.Setter;
import org.eris.event.impl.Event;

@Getter
@Setter
public class EventAddDynamicIsland implements Event {
    private State state;

    public EventAddDynamicIsland(State state) {
        this.state = state;
    }

    public EventAddDynamicIsland setState(State state) {
        this.state = state;
        return this;
    }

    public enum State {
        PRE,
        POST
    }
}
