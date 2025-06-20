package org.eris.modules;

public enum Category {
    Combat(Pages.COMBAT),
    Movement(Pages.MOVEMENT),
    Render(Pages.RENDER),
    World(Pages.WORLD),
    Player(Pages.PLAYER),
    Misc(Pages.MISC),
    HUD(Pages.HUD);

    public final Pages pages;

    Category(Pages pages) {
        this.pages = pages;
    }

    public enum Pages {
        COMBAT,
        MOVEMENT,
        RENDER,
        WORLD,
        PLAYER,
        MISC,
        HUD,
        CONFIGS
    }
}
