package org.eris.utils.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ThreadDownloadImageData;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.util.ResourceLocation;
import org.eris.utils.msic.MinecraftInstance;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

public class SkinUtil implements MinecraftInstance {
    private static final Map<String, ResourceLocation> SKIN_CACHE = new HashMap<>();
    private static final Base64.Decoder decoder = Base64.getDecoder();

    public static ResourceLocation getResourceLocation(String uuid) throws MalformedURLException {
        if (SKIN_CACHE.containsKey(uuid)) {
            return SKIN_CACHE.get(uuid);
        }

        URL skinUrl = getSkinURL(new URL("https://sessionserver.mojang.com/session/minecraft/profile/" + uuid));

        if (skinUrl != null) {
            ResourceLocation resourceLocation = new ResourceLocation("cache", "skins/" + uuid);
            ThreadDownloadImageData skinTexture = new ThreadDownloadImageData(null, skinUrl.toString(), DefaultPlayerSkin.getDefaultSkinLegacy(), null);
            mc.getTextureManager().loadTexture(resourceLocation, skinTexture);
            SKIN_CACHE.put(uuid, resourceLocation);
            return resourceLocation;
        }

        return null;
    }

    public static URL getSkinURL(URL url) {
        try {
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(10000);
            conn.setReadTimeout(10000);

            if (conn.getResponseCode() == 200) {
                BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder response = new StringBuilder();
                String line;

                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }

                reader.close();
                JsonParser parser = new JsonParser();
                JsonObject root = parser.parse(response.toString()).getAsJsonObject();
                JsonArray properties = root.getAsJsonArray("properties");
                JsonObject firstProperty = properties.get(0).getAsJsonObject();
                String base64Value = firstProperty.get("value").getAsString();

                byte[] decodedBytes = decoder.decode(base64Value);
                String decodedJson = new String(decodedBytes, StandardCharsets.UTF_8);

                JsonObject textureData = parser.parse(decodedJson).getAsJsonObject();
                JsonObject textures = textureData.getAsJsonObject("textures");
                JsonObject skin = textures.getAsJsonObject("SKIN");
                String skinUrl = skin.get("url").getAsString();

                conn.disconnect();
                return new URL(skinUrl);
            } else {

                conn.disconnect();
                return null;
            }
        } catch (Exception exception) {
            Minecraft.logger.error(exception.getMessage());
        }
        return null;
    }
}
