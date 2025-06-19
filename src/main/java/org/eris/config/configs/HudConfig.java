package org.eris.config.configs;

import com.google.gson.JsonObject;
import org.eris.Client;
import org.eris.config.Config;
import org.eris.ui.hud.HUD;

public class HudConfig extends Config {

    @Override
    public JsonObject saveConfig() {
        JsonObject object = new JsonObject();

        for (HUD hud : Client.instance.getHudManager().hudObjects.values()) {
            JsonObject hudObject = new JsonObject();

            hudObject.addProperty("x", hud.getPosX());
            hudObject.addProperty("y", hud.getPosY());

            object.add(hud.getName(), hudObject);
        }

        return object;
    }

    @Override
    public void loadConfig(JsonObject object) {
        for (HUD hud : Client.instance.getHudManager().hudObjects.values()) {
            if (object.has(hud.getName())) {
                JsonObject hudObject = object.get(hud.getName()).getAsJsonObject();

                hud.setPosX(hudObject.get("x").getAsInt());
                hud.setPosY(hudObject.get("y").getAsInt());
            }
        }
    }
}
