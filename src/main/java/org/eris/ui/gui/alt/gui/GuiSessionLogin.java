package org.eris.ui.gui.alt.gui;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.util.Session;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.eris.Client;
import org.eris.config.configs.AccountConfig;
import org.eris.ui.gui.alt.GuiAccountManager;
import org.eris.ui.gui.alt.auth.Account;
import org.eris.ui.gui.alt.auth.SessionManager;
import org.lwjgl.input.Keyboard;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

public class GuiSessionLogin extends GuiScreen {
    private String status = null;
    private GuiButton cancelButton = null;
    private final GuiScreen previousScreen;
    private GuiTextField sessionField = null;

    public GuiSessionLogin(GuiScreen previousScreen) {
        this.previousScreen = previousScreen;
    }

    @Override
    public void initGui() {
        super.initGui();
        Keyboard.enableRepeatEvents(true);
        sessionField = new GuiTextField(1, fontRendererObj, width / 2 - 100, height / 2, 200, 20);
        sessionField.setMaxStringLength(Integer.MAX_VALUE); // Increased max length for potentially long tokens
        sessionField.setFocused(true);

        buttonList.clear();
        buttonList.add(new GuiButton(1, width / 2 - 100, height / 2 + 35, "Login"));
        buttonList.add(cancelButton = new GuiButton(0, width / 2 - 100, height / 2 + 65, "Cancel"));
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        Client.instance.getVideoPlayer().render(this.width, this.height);

        super.drawScreen(mouseX, mouseY, partialTicks);
        sessionField.drawTextBox();
        if (status != null) {
            fontRendererObj.drawStringWithShadow(status, (float) width / 2 - 100, (float) height / 2 - 20, -1);
        }
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) {
        sessionField.textboxKeyTyped(typedChar, keyCode);
        if (keyCode == Keyboard.KEY_RETURN && sessionField.isFocused()) {
            actionPerformed(this.buttonList.get(0));
        }
        if (keyCode == Keyboard.KEY_ESCAPE) {
            actionPerformed(cancelButton);
        }
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        if (button != null && button.id == 0) {
            mc.displayGuiScreen(new GuiAccountManager(previousScreen));
        }

        if (button != null && button.id == 1) {
            if (sessionField.getText().trim().isEmpty()) {
                status = "§cToken cannot be empty!";
            }
            try {
                String token = sessionField.getText().trim();
                String[] playerInfo = getProfileInfo(token);
                SessionManager.setSession(new Session(playerInfo[0], playerInfo[1], token,"mojang"));
                status = "§2Logged in as " + playerInfo[0];

                // Save the token login information
                Account sessionAccount = new Account("", token, playerInfo[0], System.currentTimeMillis(),playerInfo[1]);
                AccountConfig.add(sessionAccount);
            } catch (Exception e) {
                status = "§4Invalid token or API error.";
                // e.printStackTrace();
            }
        }
    }

    public static String[] getProfileInfo(String token) throws IOException {
        CloseableHttpClient client = HttpClients.createDefault();
        HttpGet request = new HttpGet("https://api.minecraftservices.com/minecraft/profile");
        request.setHeader("Authorization", "Bearer " + token);
        CloseableHttpResponse response = client.execute(request);
        try {
            int statusCode = response.getStatusLine().getStatusCode();
            String jsonString = EntityUtils.toString(response.getEntity(), StandardCharsets.UTF_8);
            if (statusCode != 200) {
                throw new IOException("Failed to fetch profile, status code: " + statusCode + ", response: " + jsonString);
            }
            JsonObject jsonObject = new JsonParser().parse(jsonString).getAsJsonObject();
            String IGN = jsonObject.get("name").getAsString();
            String UUID = jsonObject.get("id").getAsString();
            return new String[]{IGN, UUID};
        } finally {
            response.close();
            client.close();
        }
    }
}