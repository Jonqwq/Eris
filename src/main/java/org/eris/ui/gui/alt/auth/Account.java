package org.eris.ui.gui.alt.auth;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class Account {
    private float renderAnimation;
    private String refreshToken;
    private String accessToken;
    private String username;
    private long timestamp;
    private String uuid;

    public Account(String refreshToken, String accessToken, String username, long timestamp, String uuid) {
        this.renderAnimation = 0;
        this.accessToken = accessToken;
        this.refreshToken = refreshToken;
        this.username = username;
        this.timestamp = timestamp;
        this.uuid = uuid;
    }
}
