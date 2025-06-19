package org.eris.config;

import com.google.gson.JsonObject;
import org.eris.utils.msic.MinecraftInstance;

public abstract class Config implements MinecraftInstance {
    public abstract JsonObject saveConfig();

    public abstract void loadConfig(JsonObject object);
}
