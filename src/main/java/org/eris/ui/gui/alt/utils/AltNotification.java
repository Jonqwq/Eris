package org.eris.ui.gui.alt.utils;

import lombok.Getter;

public class AltNotification {
    @Getter
    private final String message;
    @Getter
    private final String title;
    private final long duration;
    private final long startTime;

    /**
     *  1 is FAILED, 2 is SUCCESS, 3 is INFO
     */
    @Getter
    private final int mode;

    public AltNotification(String message, String title, long duration, int mode) {
        this.message = message;
        this.title = title;
        this.duration = duration;
        this.startTime = System.currentTimeMillis();
        this.mode = mode;
    }

    public boolean isExpired() {
        return duration >= 0 && duration < System.currentTimeMillis() - startTime;
    }
}
