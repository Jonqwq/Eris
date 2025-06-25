package org.eris.ui.gui.alt.gui;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.util.EnumChatFormatting;
import org.eris.Client;
import org.eris.ui.gui.alt.utils.PasswordField;
import org.lwjgl.input.Keyboard;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public final class GuiSetAltID extends GuiScreen {
    private PasswordField password;
    private final GuiScreen previousScreen;
    private GuiTextField username;
    private GuiTextField customName;
    private static String code;
    private static String rtusername;

    public GuiSetAltID(GuiScreen previousScreen) {
        this.previousScreen = previousScreen;
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        switch (button.id) {
            case 1: {
                text = EnumChatFormatting.GRAY + "Idle...";
                this.mc.displayGuiScreen(this.previousScreen);
                break;
            }
            case 0: {
                text = EnumChatFormatting.GRAY + "Setting...";
                setID(this.username.getText(), this.password.getText(), this.customName.getText());
            }
        }
    }

    String text;
    @Override
    public void drawScreen(int x2, int y2, float partialTicks) {
        Client.instance.getVideoPlayer().render(this.width, this.height);
        this.username.drawTextBox();
        this.password.drawTextBox();
        this.customName.drawTextBox();
        drawCenteredString(mc.fontRendererObj, "Set Alt ID", width / 2, 20, -1);
        if (code!= null && !code.isEmpty()){
            text = EnumChatFormatting.GREEN + rtusername;
        }else {
            text = EnumChatFormatting.GRAY + "Idle...";
        }
        drawCenteredString(mc.fontRendererObj, text, width / 2, 29, -1);
        if (this.username.getText().isEmpty()) {
            this.drawString(mc.fontRendererObj, "E-Mail", width / 2 - 96, 66, -7829368);
        }
        if (this.password.getText().isEmpty()) {
            this.drawString(mc.fontRendererObj, "Password", width / 2 - 96, 106, -7829368);
        }
        if (this.customName.getText().isEmpty()) {
            this.drawString(mc.fontRendererObj, "Custom Name", width / 2 - 96, 146, -7829368);
        }
        super.drawScreen(x2, y2, partialTicks);
    }

    @Override
    public void initGui() {
        super.initGui();
        int y = height / 4 + 24;
        this.buttonList.add(new GuiButton(0, width / 2 - 100, y + 72 + 12 + 12, "Set"));
        this.buttonList.add(new GuiButton(1, width / 2 - 100, y + 72 + 12 + 36, "Back"));
        this.username = new GuiTextField(y, mc.fontRendererObj, width / 2 - 100, 60, 200, 20);
        this.password = new PasswordField(20, mc.fontRendererObj, width / 2 - 100, 100, 200, 20);
        this.customName = new GuiTextField(30, mc.fontRendererObj, width / 2 - 100, 140, 200, 20);
        this.username.setFocused(true);
        Keyboard.enableRepeatEvents(true);
    }

    @Override
    protected void keyTyped(char character, int key) {
        try {
            super.keyTyped(character, key);
        } catch (IOException e) {
            // e.printStackTrace();
        }

        if (character == '\t') {
            if (!this.username.isFocused() && !this.password.isFocused()) {
                this.username.setFocused(true);
            } else {
                this.username.setFocused(this.password.isFocused());
                this.password.setFocused(!this.username.isFocused());
                this.customName.setFocused(!this.customName.isFocused());
            }
        }

        if (character == '\r') {
            this.actionPerformed(this.buttonList.get(0));
        }

        this.username.textboxKeyTyped(character, key);
        this.password.textboxKeyTyped(character, key);
        this.customName.textboxKeyTyped(character, key);
    }

    @Override
    protected void mouseClicked(int x2, int y2, int button) {
        try {
            super.mouseClicked(x2, y2, button);
        } catch (IOException e) {
            // e.printStackTrace();
        }
        this.username.mouseClicked(x2, y2, button);
        this.password.mouseClicked(x2, y2, button);
        this.customName.mouseClicked(x2, y2, button);
    }

    @Override
    public void onGuiClosed() {
        Keyboard.enableRepeatEvents(false);
        text = EnumChatFormatting.GRAY + "Idle...";
    }

    /**
     * Called from the main game loop to update the screen.
     */
    @Override
    public void updateScreen() {
        super.updateScreen();
        this.username.updateCursorCounter();
        this.password.updateCursorCounter();
        this.customName.updateCursorCounter();
    }

    private static void setID(String email, String password, String customname) {
        new Thread(() -> {
            // 请求参数
            String username = email + ":" + password;

            String apiUrl = "https://api.tzixgp.com/api/set-username";
            // 构建 JSON 请求体
            String requestBody;
            if (customname != null && !customname.isEmpty()) {
                requestBody = String.format("""
                        {
                            "username": "%s",
                            "customUsername": "%s"
                        }
                        """, username, customname);
            } else {
                requestBody = String.format("""
                        {
                            "username": "%s"
                        }
                        """, username);
            }
            // 创建 HttpClient
            HttpClient client = HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(10))
                    .build();

            // 构建请求
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(apiUrl))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                    .build();

            try {
                // 发送请求
                HttpResponse<String> response = client.send(
                        request,
                        HttpResponse.BodyHandlers.ofString()
                );

                code = "" + response.statusCode();
                JSONObject jsonObject = JSON.parseObject(response.body());
                rtusername = "Set Alt ID: " + jsonObject.getString("username");
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }
}

