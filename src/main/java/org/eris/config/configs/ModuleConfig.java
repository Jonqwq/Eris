package org.eris.config.configs;

import com.google.gson.JsonObject;
import org.eris.Client;
import org.eris.config.Config;
import org.eris.modules.Module;
import org.eris.modules.value.Value;
import org.eris.modules.value.impl.*;

import java.awt.*;

public class ModuleConfig extends Config {

    @Override
    public JsonObject saveConfig() {
        JsonObject object = new JsonObject();

        for (Module module : Client.instance.getModuleManager().getModuleMap().values()) {

            JsonObject moduleObject = new JsonObject();

            moduleObject.addProperty("state", module.isState());
            moduleObject.addProperty("key", module.getKey());

            JsonObject valuesObject = new JsonObject();

            for (Value<?> value : module.getValues()) {
                if (value instanceof NumberValue nv) {
                    valuesObject.addProperty(value.getName(), nv.getValue());
                } else if (value instanceof MultiNumberValue mnv) {
                    JsonObject multiNumberObject = new JsonObject();

                    multiNumberObject.addProperty("Min", mnv.getValue()[0]);
                    multiNumberObject.addProperty("Max", mnv.getValue()[1]);

                    valuesObject.add(value.getName(), multiNumberObject);
                } else if (value instanceof BoolValue bv) {
                    valuesObject.addProperty(value.getName(), bv.getValue());
                } else if (value instanceof ModeValue mv) {
                    valuesObject.addProperty(value.getName(), mv.getValue());
                } else if (value instanceof ColorValue cv) {
                    valuesObject.addProperty(value.getName(), cv.getValue());
                } else if (value instanceof TextValue tv) {
                    valuesObject.addProperty(value.getName(), tv.getValue());
                }
            }

            moduleObject.add("values", valuesObject);
            object.add(module.getName(), moduleObject);
        }

        return object;
    }

    @Override
    public void loadConfig(JsonObject object) {
        for (Module module : Client.instance.getModuleManager().getModuleMap().values()) {
            if (object.has(module.getName())) {
                JsonObject moduleObject = object.get(module.getName()).getAsJsonObject();

                if (moduleObject.has("state")) {
                    module.setState(moduleObject.get("state").getAsBoolean());
                }

                if (moduleObject.has("key")) {
                    module.setKey(moduleObject.get("key").getAsInt());
                }

                if (moduleObject.has("values")) {
                    JsonObject valuesObject = moduleObject.get("values").getAsJsonObject();

                    for (Value<?> value : module.getValues()) {
                        if (valuesObject.has(value.getName())) {
                            if (value instanceof NumberValue nv) {
                                nv.setValue(valuesObject.get(value.getName()).getAsNumber().doubleValue());
                            } else if (value instanceof MultiNumberValue mnv) {
                                JsonObject multiNumberObject = valuesObject.get(value.getName()).getAsJsonObject();
                                double min = multiNumberObject.get("Min").getAsDouble();
                                double max = multiNumberObject.get("Max").getAsDouble();
                                mnv.setValue(new double[]{min, max});
                            } else if (value instanceof BoolValue bv) {
                                bv.setValue(valuesObject.get(value.getName()).getAsBoolean());
                            } else if (value instanceof ModeValue mv) {
                                mv.setMode(valuesObject.get(value.getName()).getAsString());
                            } else if (value instanceof ColorValue cv) {
                                Color color = new Color(valuesObject.get(value.getName()).getAsInt());
                                cv.setValue(new Color(color.getRed(), color.getGreen(), color.getBlue()).getRGB());
                            } else if (value instanceof TextValue tv) {
                                tv.setValue(valuesObject.get(value.getName()).getAsString());
                            }
                        }
                    }
                }
            }
        }
    }
}
