package org.eris.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParser;
import com.viaversion.viaversion.libs.fastutil.objects.ObjectArrayList;
import net.minecraft.client.Minecraft;
import org.eris.Client;
import org.eris.config.configs.*;
import org.apache.commons.io.FileUtils;
import org.eris.utils.msic.MinecraftInstance;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class ConfigManager implements MinecraftInstance {
    private final List<Config> configs = new ArrayList<>();
    public static final File clientDir = new File(mc.mcDataDir, Client.name);
    public static final File moduleDir = new File(clientDir, "modules");
    public static final File hudDir = new File(clientDir, "huds");
    public static final File altsDir = new File(clientDir, "alts");
    private static final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    public ConfigManager() {
        if (!clientDir.exists()) {
            if (!clientDir.mkdir()) {
                Minecraft.logger.error("[Client] failed to create client dir");
            }
        }

        if (!moduleDir.exists()) {
            if (!moduleDir.mkdir()) {
                Minecraft.logger.error("[Client] failed to create module config dir");
            }
        }

        if (!hudDir.exists()) {
            if (!hudDir.mkdir()) {
                Minecraft.logger.error("[Client] failed to create hud config dir");
            }
        }

        if (!altsDir.exists()) {
            if (!altsDir.mkdir()) {
                Minecraft.logger.error("[Client] failed to create alts config dir");
            }
        }

        this.configs.add(new AccountConfig());
        this.configs.add(new HudConfig());
        this.configs.add(new ModuleConfig());
    }


    public void loadModuleConfig(String name) {
        JsonParser jsonParser = new JsonParser();
        final File file = new File(moduleDir, name);
        if (file.exists()) {
            Minecraft.logger.info("[Client] Loading module config: {}", name);
            for (Config config : this.configs) {
                if (config instanceof ModuleConfig) {
                    try {
                        config.loadConfig(jsonParser.parse(new FileReader(file)).getAsJsonObject());
                        break;
                    } catch (FileNotFoundException e) {
                        Minecraft.logger.error("[Client] Failed to load module config: {}", name, e);
                        break;
                    }
                }
            }
        } else {
            Minecraft.logger.info("[Client] Module config {} doesn't exist, creating a new one...", name);
            this.saveModuleConfig(name);
        }
    }


    public void saveModuleConfig(String name) {
        final File file = new File(moduleDir, name);
        try {
            Minecraft.logger.info("[Client] Saving module config: {}", name);

            if (!file.exists()) {
                if (!file.createNewFile()) {
                    Minecraft.logger.info("[Client] Failed to creat module config: {}", name);
                }
            }

            for (Config config : this.configs) {
                if (config instanceof ModuleConfig) {
                    FileUtils.writeByteArrayToFile(file, gson.toJson(config.saveConfig()).getBytes(StandardCharsets.UTF_8));
                    break;
                }
            }
        } catch (IOException e) {
            Minecraft.logger.info("[Client] Failed to save module config: {}", name);
        }
    }

    public void loadHudConfig(String name) {
        JsonParser jsonParser = new JsonParser();
        final File file = new File(hudDir, name);
        if (file.exists()) {
            Minecraft.logger.info("[Client] Loading hud config: {}", name);
            for (Config config : this.configs) {
                if (config instanceof HudConfig) {
                    try {
                        config.loadConfig(jsonParser.parse(new FileReader(file)).getAsJsonObject());
                        break;
                    } catch (FileNotFoundException e) {
                        Minecraft.logger.error("[Client] Failed to load hud config: {}", name, e);
                        break;
                    }
                }
            }
        } else {
            Minecraft.logger.info("[Client] Hud config {} doesn't exist, creating a new one...", name);
            this.saveHudConfig(name);
        }
    }

    public void saveHudConfig(String name) {
        final File file = new File(hudDir, name);
        try {
            Minecraft.logger.info("[Client] Saving hud config: {}", name);

            if (!file.exists()) {
                if (!file.createNewFile()) {
                    Minecraft.logger.info("[Client] Failed to creat hud config: {}", name);
                }
            }

            for (Config config : this.configs) {
                if (config instanceof HudConfig) {
                    FileUtils.writeByteArrayToFile(file, gson.toJson(config.saveConfig()).getBytes(StandardCharsets.UTF_8));
                    break;
                }
            }
        } catch (IOException e) {
            Minecraft.logger.info("[Client] Failed to save hud config: {}", name);
        }
    }

    public void loadAccountConfig() {
        JsonParser jsonParser = new JsonParser();
        final File file = new File(altsDir, "alts.json");
        if (file.exists()) {
            Minecraft.logger.info("[Client] Loading alts config: alts.json");
            for (Config config : this.configs) {
                if (config instanceof AccountConfig) {
                    try {
                        config.loadConfig(jsonParser.parse(new FileReader(file)).getAsJsonObject());
                        break;
                    } catch (FileNotFoundException e) {
                        Minecraft.logger.error("[Client] Failed to load alts config: alts.json", e);
                        break;
                    }
                }
            }
        } else {
            Minecraft.logger.info("[Client] Hud config alts.json doesn't exist, creating a new one...");
            this.saveAccountConfig();
        }
    }

    public void saveAccountConfig() {
        final File file = new File(altsDir, "alts.json");
        try {
            Minecraft.logger.info("[Client] Saving alts config: alts.json");

            if (!file.exists()) {
                if (!file.createNewFile()) {
                    Minecraft.logger.info("[Client] Failed to creat alts config: alts.json");
                }
            }

            for (Config config : this.configs) {
                if (config instanceof AccountConfig) {
                    FileUtils.writeByteArrayToFile(file, gson.toJson(config.saveConfig()).getBytes(StandardCharsets.UTF_8));
                    break;
                }
            }
        } catch (IOException e) {
            Minecraft.logger.info("[Client] Failed to save alts config: alts.json");
        }
    }

    public void loadAllConfig() {
        Minecraft.logger.info("[Client] Loading all default configs");
        this.loadModuleConfig("Default.json");
        this.loadHudConfig("Default.json");
        this.loadAccountConfig();
    }

    public void saveAllConfig() {
        Minecraft.logger.info("[Client] Saving all default configs...");
        this.saveModuleConfig("Default.json");
        this.saveHudConfig("Default.json");
        this.saveAccountConfig();
    }

    public List<String[]> getModuleConfigs() {
        try (Stream<Path> paths = Files.walk(moduleDir.toPath())) {
            return paths.filter(Files::isRegularFile)
                    .filter(path -> {
                        String fileName = path.getFileName().toString();
                        return fileName.endsWith(".json");
                    })
                    .map(path -> {
                        try {
                            String fileName = path.getFileName().toString();
                            String nameWithoutJson = fileName.substring(0, fileName.length() - 5);

                            FileTime lastModifiedTime = Files.getLastModifiedTime(path);
                            Instant instant = lastModifiedTime.toInstant();
                            LocalDateTime dateTime = LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
                            String modifiedDate = dateTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

                            return new String[]{nameWithoutJson, modifiedDate};
                        } catch (IOException e) {
                            return null;
                        }
                    })
                    .filter(Objects::nonNull)
                    .collect(Collectors.toCollection(ObjectArrayList::new));
        } catch (IOException e) {
            return Collections.emptyList();
        }
    }

    public List<String[]> getHudConfigs() {
        try (Stream<Path> paths = Files.walk(hudDir.toPath())) {
            return paths.filter(Files::isRegularFile)
                    .filter(path -> {
                        String fileName = path.getFileName().toString();
                        return fileName.endsWith(".json");
                    })
                    .map(path -> {
                        try {
                            String fileName = path.getFileName().toString();
                            String nameWithoutJson = fileName.substring(0, fileName.length() - 5);

                            FileTime lastModifiedTime = Files.getLastModifiedTime(path);
                            Instant instant = lastModifiedTime.toInstant();
                            LocalDateTime dateTime = LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
                            String modifiedDate = dateTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

                            return new String[]{nameWithoutJson, modifiedDate};
                        } catch (IOException e) {
                            return null;
                        }
                    })
                    .filter(Objects::nonNull)
                    .collect(Collectors.toCollection(ObjectArrayList::new));
        } catch (IOException e) {
            return Collections.emptyList();
        }
    }
}
