package org.eris.ui.gui.alt;

import lombok.SneakyThrows;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.*;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Session;
import org.apache.commons.lang3.StringUtils;
import org.eris.Client;
import org.eris.config.configs.AccountConfig;
import org.eris.ui.gui.alt.auth.Account;
import org.eris.ui.gui.alt.auth.MicrosoftAuth;
import org.eris.ui.gui.alt.auth.SessionManager;
import org.eris.ui.gui.alt.gui.GuiAltCracked;
import org.eris.ui.gui.alt.gui.GuiMicrosoftAuth;
import org.eris.ui.gui.alt.gui.GuiSessionLogin;
import org.eris.ui.gui.alt.gui.GuiSetAltID;
import org.eris.ui.gui.alt.utils.AltNotification;
import org.eris.ui.gui.alt.utils.cookie.CookieUtil;
import org.eris.ui.gui.alt.utils.cookie.LoginData;
import org.eris.utils.MSTimer;
import org.eris.utils.client.SkinUtil;
import org.eris.utils.fontRender.FontManager;
import org.eris.utils.msic.MouseUtils;
import org.eris.utils.render.RenderUtil;
import org.eris.utils.render.RoundedUtil;
import org.eris.utils.render.StencilUtil;
import org.eris.utils.render.animation.AnimationUtil;
import org.eris.utils.render.animation.impl.GuiDisplayAnimation;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.IOException;
import java.net.MalformedURLException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;

public class GuiAccountManager extends GuiScreen {
    private static final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    private int selectedAccount = -1;
    private GuiButton loginButton = null;
    private GuiButton deleteButton = null;
    private GuiButton cancelButton = null;
    private final GuiScreen previousScreen;
    private ExecutorService executor = null;
    private AltNotification altNotification = null;
    private CompletableFuture<Void> task = null;
    private GuiAccountList guiAccountList = null;
    private float notiWidth, notiHeight;

    public GuiAccountManager(GuiScreen previousScreen) {
        this.previousScreen = previousScreen;
    }

    public GuiAccountManager(GuiScreen previousScreen, AltNotification altNotification) {
        this.previousScreen = previousScreen;
        this.altNotification = altNotification;
    }

    @Override
    public void initGui() {
        super.initGui();
        Keyboard.enableRepeatEvents(true);

        buttonList.clear();
        buttonList.add(new GuiAltsButton(6, this.width / 2 - 160, this.height - 54, 78, 20, "Cookie"));
        buttonList.add(loginButton = new GuiAltsButton(0, this.width / 2 - 78, this.height - 54, 78, 20, "Login"));
        buttonList.add(deleteButton = new GuiAltsButton(2, this.width / 2 + 84, this.height - 54, 78, 20, "Delete"));
        buttonList.add(new GuiAltsButton(7, this.width / 2 + 3, this.height - 54, 78, 20, "SetID"));
        buttonList.add(new GuiAltsButton(5, this.width / 2 - 160, this.height - 29, 78, 20, "Token"));
        buttonList.add(new GuiAltsButton(1, this.width / 2 - 78, this.height - 29, 78, 20, "Microsoft"));
        buttonList.add(new GuiAltsButton(4, this.width / 2 + 3, this.height - 29, 78, 20, "Offline"));
        buttonList.add(cancelButton = new GuiAltsButton(3, this.width / 2 + 84, this.height - 29, 78, 20, "Back"));

        guiAccountList = new GuiAccountList(mc);
        guiAccountList.registerScrollButtons(11, 12);
        updateScreen();
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float renderPartialTicks) {
        Client.instance.getVideoPlayer().render(this.width, this.height);

        if (guiAccountList != null) {
            guiAccountList.drawScreen(mouseX, mouseY, renderPartialTicks);
        }

        FontManager.axiformaExtraBold36.drawCenteredString("Alt Manager", width / 2f, 14, -1);
        FontManager.axiforma14.drawString("(" + AccountConfig.size() + " alts)", width / 2f + 59, 11, -1);

        this.notiWidth = AnimationUtil.smooth(this.notiWidth, altNotification != null && !altNotification.isExpired() ? FontManager.axiforma18.getStringWidth(altNotification.getMessage()) + 40 : 0, 0.1f);
        this.notiHeight = AnimationUtil.smooth(this.notiHeight, altNotification != null && !altNotification.isExpired() ? 30 : 0, 0.1f);
        RoundedUtil.drawRoundedRect(this.width / 2f - this.notiWidth / 2, 20, this.notiWidth, this.notiHeight, 10, new Color(64, 64, 64, 180));

        if (altNotification != null && !altNotification.isExpired()) {
            RenderUtil.startGlScissor((int) (this.width / 2f - this.notiWidth / 2), 20, (int) this.notiWidth, (int) this.notiHeight);
            RoundedUtil.drawRoundedRect(this.width / 2f - this.notiWidth / 2 + 3, 23, 24, 24, 7, new Color(75, 141, 188));
            FontManager.axiformaBold18.drawString(altNotification.getTitle(), this.width / 2f - this.notiWidth / 2 + 32, 26, new Color(185, 251, 255).getRGB());
            FontManager.axiforma18.drawString(altNotification.getMessage(), this.width / 2f - this.notiWidth / 2 + 32, 37, new Color(200, 230, 255).getRGB());

            switch (altNotification.getMode()) {
                case 1 ->
                        FontManager.icon44.drawString("C", this.width / 2f - this.notiWidth / 2 + 7, 28.5f, new Color(185, 251, 255).getRGB());
                case 2 ->
                        FontManager.icon44.drawString("A", this.width / 2f - this.notiWidth / 2 + 6.5f, 28.5f, new Color(185, 251, 255).getRGB());
                case 3 -> {
                    RoundedUtil.drawRoundedRect(this.width / 2f - this.notiWidth / 2 + 14, 26, 1.5f, 19, 0.5f, new Color(185, 251, 255));
                    RoundedUtil.drawRoundedRect(this.width / 2f - this.notiWidth / 2 + 6, 35, 18, 1.5f, 0.5f, new Color(185, 251, 255));
                }
            }

            RenderUtil.stopGlScissor();
        }

        for (GuiButton guiButton : this.buttonList) {
            guiButton.drawButton(this.mc, mouseX, mouseY);
        }
    }

    @Override
    public void onGuiClosed() {
        Keyboard.enableRepeatEvents(false);

        if (task != null && !task.isDone()) {
            task.cancel(true);
        }
        if (executor != null && !executor.isShutdown()) { // Properly shutdown executor
            executor.shutdownNow();
            executor = null;
        }
    }

    @Override
    public void updateScreen() {
        if (loginButton != null && deleteButton != null) {
            loginButton.enabled = deleteButton.enabled = selectedAccount >= 0 && (task == null || task.isDone());
        }
        if (altNotification != null && altNotification.isExpired()) {
            altNotification = null; // Clear expired notification
        }
        super.updateScreen();
    }

    @Override
    public void handleMouseInput() throws IOException {
        if (guiAccountList != null) {
            guiAccountList.handleMouseInput();
        }
        super.handleMouseInput();
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) {
        switch (keyCode) {
            case Keyboard.KEY_UP: {
                if (selectedAccount > 0) {
                    --selectedAccount;
                    guiAccountList.scrollBy(-guiAccountList.getSlotHeight()); // Scroll view
                    if (isCtrlKeyDown()) {
                        AccountConfig.swap(selectedAccount, selectedAccount + 1);
                    }
                }
            }
            break;
            case Keyboard.KEY_DOWN: {
                if (selectedAccount < AccountConfig.size() - 1) {
                    ++selectedAccount;
                    guiAccountList.scrollBy(guiAccountList.getSlotHeight()); // Scroll view
                    if (isCtrlKeyDown()) {
                        AccountConfig.swap(selectedAccount, selectedAccount - 1);
                    }
                }
            }
            break;
            case Keyboard.KEY_RETURN: {
                if (loginButton.enabled) actionPerformed(loginButton);
            }
            break;
            case Keyboard.KEY_DELETE: {
                if (deleteButton.enabled) actionPerformed(deleteButton);
            }
            break;
            case Keyboard.KEY_ESCAPE: {
                actionPerformed(cancelButton);
            }
            break;
        }

        if (isKeyComboCtrlC(keyCode) && selectedAccount >= 0 && selectedAccount < AccountConfig.size()) {
            Account acc = AccountConfig.get(selectedAccount);
            if (acc != null && !StringUtils.isBlank(acc.getUsername()) && !acc.getUsername().equals("???")) {
                setClipboardString(acc.getUsername());
                this.altNotification = new AltNotification("Copied username to clipboard!", "Alt Manager", 2000L, 3);
            } else if (acc != null && !StringUtils.isBlank(acc.getAccessToken())) {
                setClipboardString(acc.getAccessToken());
                this.altNotification = new AltNotification("Copied access token to clipboard!", "Alt Manager", 2000L, 3);
            }
        }
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        if (button == null || !button.enabled) return;

        switch (button.id) {
            case 0: { // Login
                if (task != null && !task.isDone()) return;

                if (executor == null || executor.isShutdown()) {
                    executor = Executors.newSingleThreadExecutor();
                }

                final Account account = AccountConfig.get(selectedAccount);
                final String originalUsername = StringUtils.isBlank(account.getUsername()) ? "???" : account.getUsername();

                altNotification = new AltNotification(String.format("Logging in... (%s)", originalUsername), "Alt Manager", -1L, 3);
                updateScreen();

                // Session Token Account
                if (StringUtils.isBlank(account.getRefreshToken()) && !StringUtils.isBlank(account.getAccessToken())) {
                    task = CompletableFuture.runAsync(() -> {
                        try {
                            String token = account.getAccessToken();
                            String[] playerInfo = GuiSessionLogin.getProfileInfo(token); // Validates and gets info
                            SessionManager.setSession(new Session(playerInfo[0], playerInfo[1], token, "mojang"));

                            account.setUsername(playerInfo[0]);
                            account.setTimestamp(System.currentTimeMillis());

                            this.altNotification = new AltNotification(String.format("Logged in as %s!", playerInfo[0]), "Alt Manager", 5000L, 2);
                        } catch (IOException ioe) {
                            this.altNotification = new AltNotification(String.format("Login failed for %s: %s", originalUsername, ioe.getMessage() != null && ioe.getMessage().contains("401") ? "Invalid/Expired Token" : "API Error"), "Alt Manager", 5000L, 1);
                        } catch (Exception e) { // Catch other potential errors like JSON parsing
                            this.altNotification = new AltNotification(String.format("Login failed for %s: Error processing profile", originalUsername), "Alt Manager", 5000L, 1);
                            // e.printStackTrace(); // Good for debugging
                        }
                    }, executor).whenComplete((res, ex) -> updateScreen()); // Re-enable button
                }
                // Microsoft Account
                else if (!StringUtils.isBlank(account.getRefreshToken())) {
                    final AtomicReference<String> currentRefreshToken = new AtomicReference<>(account.getRefreshToken());
                    final AtomicReference<String> currentAccessToken = new AtomicReference<>(account.getAccessToken());

                    CompletableFuture<Session> loginAttemptFuture = MicrosoftAuth.login(currentAccessToken.get(), executor)
                            .handle((session, error) -> { // session is Session result, error is Throwable from initial login attempt
                                if (session != null) { // Login with current access token succeeded
                                    this.altNotification = new AltNotification(String.format("Successful login! (%s)", session.getUsername()), "Alt Manager", 5000L, 2);
                                    return CompletableFuture.completedFuture(session); // Short-circuit to thenAccept
                                }

                                if (StringUtils.isBlank(currentRefreshToken.get())) {
                                    throw new RuntimeException("Current access token invalid and no refresh token available.");
                                }

                                this.altNotification = new AltNotification(String.format("Refreshing Microsoft access tokens... (%s)", originalUsername), "Processing Login", -1L, 3);

                                return MicrosoftAuth.refreshMSAccessTokens(currentRefreshToken.get(), executor)
                                        .thenComposeAsync(msAccessTokens -> {
                                            this.altNotification = new AltNotification(String.format("Acquiring Xbox access token... (%s)", originalUsername), "Processing Login", -1L, 3);
                                            currentRefreshToken.set(msAccessTokens.get("refresh_token")); // Update for saving
                                            return MicrosoftAuth.acquireXboxAccessToken(msAccessTokens.get("access_token"), executor);
                                        }, executor)
                                        .thenComposeAsync(xboxAccessToken -> {
                                            this.altNotification = new AltNotification(String.format("Acquiring Xbox XSTS token... (%s)", originalUsername), "Processing Login", -1L, 3);
                                            return MicrosoftAuth.acquireXboxXstsToken(xboxAccessToken, executor);
                                        }, executor)
                                        .thenComposeAsync(xboxXstsData -> {
                                            this.altNotification = new AltNotification(String.format("Acquiring Minecraft access token... (%s)", originalUsername), "Processing Login", -1L, 3);
                                            return MicrosoftAuth.acquireMCAccessToken(xboxXstsData.get("Token"), xboxXstsData.get("uhs"), executor);
                                        }, executor)
                                        .thenComposeAsync(mcToken -> {
                                            this.altNotification = new AltNotification(String.format("Fetching your Minecraft profile... (%s)", originalUsername), "Processing Login", -1L, 3);
                                            currentAccessToken.set(mcToken); // This is the new Minecraft access token
                                            return MicrosoftAuth.login(mcToken, executor);
                                        }, executor);
                            })
                            .thenCompose(Function.identity());

                    task = loginAttemptFuture.thenAccept(finalSession -> {
                        account.setRefreshToken(currentRefreshToken.get());
                        account.setAccessToken(finalSession.getToken());
                        account.setUsername(finalSession.getUsername());
                        account.setTimestamp(System.currentTimeMillis());
                        SessionManager.setSession(finalSession);

                        if (this.altNotification == null || !this.altNotification.getMessage().startsWith("Successful login")) {
                            this.altNotification = new AltNotification(String.format("Successful login! (%s)", finalSession.getUsername()), "Alt Manager", 5000L, 2);
                        }
                    }).exceptionally(ex -> {
                        Throwable cause = ex.getCause() != null ? ex.getCause() : ex; // Unwrap CompletionException
                        this.altNotification = new AltNotification(String.format("Login failed for %s: %s", originalUsername, cause.getMessage()), "Alt Manager", 5000L, 1);
                        return null; // Required for exceptionally
                    }).whenComplete((res, ex) -> updateScreen()); // Re-enable button
                } else {
                    altNotification = new AltNotification(String.format("Cannot login: Account %s has no token information.", originalUsername), "Alt Manager", 5000L, 1);
                    updateScreen(); // Re-enable button as no async task was started
                }
            }
            break;
            case 1: { // Add Microsoft
                mc.displayGuiScreen(new GuiMicrosoftAuth(this.previousScreen)); // Use this.previousScreen for consistency
            }
            break;
            case 2: { // Delete
                if (selectedAccount >= 0 && selectedAccount < AccountConfig.size()) {
                    AccountConfig.remove(selectedAccount);
                    if (selectedAccount >= AccountConfig.size() && AccountConfig.size() > 0) { // If last element was deleted
                        selectedAccount = AccountConfig.size() - 1;
                    } else if (AccountConfig.size() == 0) {
                        selectedAccount = -1;
                    }
                }
                updateScreen();
            }
            break;
            case 3: { // Cancel/Back
                GuiDisplayAnimation.displayGuiScreen(this.previousScreen instanceof GuiMainMenu ? this.previousScreen : new GuiMainMenu());
            }
            break;
            case 4: { // Offline
                mc.displayGuiScreen(new GuiAltCracked(this));
            }
            break;
            case 5: { // Token Login GUI
                mc.displayGuiScreen(new GuiSessionLogin(this));
            }
            break;
            case 6: { // Cookie Login
                new Thread(() -> {
                    try {
                        UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                    } catch (Exception e) {
                        // e.printStackTrace();
                        SwingUtilities.invokeLater(() -> this.altNotification = new AltNotification("Failed to set L&F for cookie dialog.", "Alt Manager", 3000L, 1));
                        return;
                    }

                    JDialog dialog = new JDialog();
                    dialog.setAlwaysOnTop(true);

                    JFileChooser chooser = new JFileChooser();
                    FileNameExtensionFilter filter = new FileNameExtensionFilter("Text Files", "txt");
                    chooser.setFileFilter(filter);

                    SwingUtilities.invokeLater(() -> {
                        int returnVal = chooser.showOpenDialog(null);
                        dialog.dispose();

                        if (returnVal == JFileChooser.APPROVE_OPTION) {
                            this.executor.submit(() -> {
                                try {
                                    SwingUtilities.invokeLater(() -> this.altNotification = new AltNotification("Attempting cookie login...", "Processing Login", -1L, 3));
                                    LoginData loginData = CookieUtil.instance.loginWithCookie(chooser.getSelectedFile());

                                    if (loginData == null) {
                                        SwingUtilities.invokeLater(() -> this.altNotification = new AltNotification("Failed to login with cookie!", "Alt Manager", 5000L, 1));
                                        return;
                                    }
                                    Minecraft.getMinecraft().addScheduledTask(() -> {
                                        this.mc.session = new Session(loginData.username, loginData.uuid, loginData.mcToken, "mojang"); // "mojang" for consistency if it's a real MC token
                                        this.altNotification = new AltNotification("Logged in with cookie: " + loginData.username, "Alt Manager", 5000L, 2);
                                    });
                                } catch (Exception e) {
                                    // e.printStackTrace();
                                    SwingUtilities.invokeLater(() -> this.altNotification = new AltNotification("Cookie login error: " + e.getMessage(), "Alt Manager", 5000L, 1));
                                }
                            });
                        } else {
                            SwingUtilities.invokeLater(() -> this.altNotification = new AltNotification("Cookie login cancelled.", "Alt Manager", 2000L, 3));
                        }
                    });
                }).start();
                break;
            }
            case 7: { // SetID
                mc.displayGuiScreen(new GuiSetAltID(this));
                break;
            }
            default: {
                if (guiAccountList != null) {
                    guiAccountList.actionPerformed(button);
                }
            }
        }
    }

    class GuiAccountList extends GuiSlot {
        private float prevScrolledAmount;
        private float lastScrollBarHeight;
        private float lastScrollBarY;
        private float scrollBarAlpha;
        private final MSTimer msTimer;

        public GuiAccountList(Minecraft mc) {
            super(mc, GuiAccountManager.this.width, GuiAccountManager.this.height, 36, GuiAccountManager.this.height - 64, 38);
            this.msTimer = new MSTimer();
        }

        @Override
        protected int getSize() {
            return AccountConfig.size();
        }

        @Override
        protected void elementClicked(int slotIndex, boolean isDoubleClick, int mouseX, int mouseY) {
            if (slotIndex < 0 || slotIndex >= getSize()) return;
            GuiAccountManager.this.selectedAccount = slotIndex;
            GuiAccountManager.this.updateScreen();
            if (isDoubleClick && loginButton.enabled) {
                GuiAccountManager.this.actionPerformed(loginButton);
            }
        }

        @Override
        protected boolean isSelected(int slotIndex) {
            return slotIndex == GuiAccountManager.this.selectedAccount;
        }

        @Override
        protected int getContentHeight() {
            return this.getSize() * this.slotHeight;
        }

        @Override
        public int getListWidth() {
            return 230;
        }

        @Override
        protected int getScrollBarX() {
            return this.left + this.width / 2 + this.getListWidth() / 2 + 2;
        }

        @Override
        protected void drawBackground() {
            // empty.
        }

        @SneakyThrows
        @Override
        protected void drawSlot(int slotIndex, int x, int y, int k, int mouseXIn, int mouseYIn) {
            if (slotIndex < 0 || slotIndex >= getSize()) {
                return;
            }

            Account account = AccountConfig.get(slotIndex);
            String username = StringUtils.isBlank(account.getUsername()) ? "???" : account.getUsername();

            String displayName = String.format("%s%s", username, (StringUtils.isBlank(account.getRefreshToken()) && !StringUtils.isBlank(account.getAccessToken())) ? " (Token)" : "");

            String time = sdf.format(new Date(account.getTimestamp()));

            this.renderHead(x + 4, y + 2, account.getUuid());

            if (SessionManager.getSession().getUsername().equals(username)) {
                FontManager.axiformaBold20.drawStringDynamic(displayName, x + 37, y + 7, 0, 4, 1, this.isSelected(slotIndex));
            } else {
                FontManager.axiformaBold20.drawString(displayName, x + 37, y + 7, -1);
            }

            if (this.isSelected(slotIndex)) {
                FontManager.axiforma14.drawString("Last Login Time:  " + time, x + 37, y + 22, new Color(64, 64, 64, 230).getRGB());
            } else {
                FontManager.axiforma14.drawString("Last Login Time:  " + time, x + 37, y + 22, new Color(200, 200, 200, 230).getRGB());
            }
        }

        @Override
        public void drawScreen(int mouseXIn, int mouseYIn, float p_148128_3_) {
            this.mouseX = mouseXIn;
            this.mouseY = mouseYIn;
            int scrollBarX = this.getScrollBarX();
            this.bindAmountScrolled();

            this.prevScrolledAmount = AnimationUtil.smooth(this.prevScrolledAmount, this.amountScrolled, 0.2f);

            int k = this.left + this.width / 2 - this.getListWidth() / 2 + 2;
            int l = this.top + 4 - (int) this.prevScrolledAmount;

            RenderUtil.drawBlur(() -> RenderUtil.drawRectWH(0, 0, GuiAccountList.this.width, GuiAccountList.this.height, -1), 2, 3);
            RoundedUtil.drawRoundedRect(k - 1, this.top - 1, this.getListWidth() + 2, this.bottom - this.top + 2, 10, new Color(0, 0, 0, 90));

            StencilUtil.initStencilToWrite();
            RoundedUtil.drawRoundedRect(k - 1, this.top - 1, this.getListWidth() + 2, this.bottom - this.top + 2, 10, Color.BLACK);
            StencilUtil.readStencilBuffer();

            this.drawSelectionBox(k, l, mouseXIn, mouseYIn);

            int j1 = this.getMaxScrollAmount();

            if (j1 > 0) {
                int scrollBarHeight = (this.bottom - this.top - 10) * (this.bottom - this.top - 10) / this.getContentHeight();
                scrollBarHeight = MathHelper.clamp_int(scrollBarHeight, 32, this.bottom - this.top - 18);
                int scrollBarY = (int) this.prevScrolledAmount * (this.bottom - this.top - scrollBarHeight - 10) / j1 + this.top + 5;

                if (scrollBarY < this.top) {
                    scrollBarY = this.top;
                }

                this.lastScrollBarHeight = AnimationUtil.smooth(this.lastScrollBarHeight, scrollBarHeight, 0.1f);
                this.lastScrollBarY = AnimationUtil.smooth(this.lastScrollBarY, scrollBarY, 0.1f);
            }

            this.scrollBarAlpha = AnimationUtil.smooth(this.scrollBarAlpha, !this.msTimer.hasTimePassed(400) ? 230 : 0, 0.1f);

            RoundedUtil.drawRoundedRect(scrollBarX, this.lastScrollBarY, 1, this.lastScrollBarHeight - 1, 0.5f, new Color(220, 220, 220, (int) this.scrollBarAlpha));
            StencilUtil.endStencilBuffer();
        }

        @Override
        protected void drawSelectionBox(int baseX, int baseY, int mouseXIn, int mouseYIn) {
            for (int slotIndex = 0; slotIndex < this.getSize(); ++slotIndex) {
                int slotTop = baseY + slotIndex * this.slotHeight + this.headerPadding;
                int visibleHeight = this.slotHeight - 4;

                Account account = AccountConfig.get(slotIndex);
                account.setRenderAnimation(AnimationUtil.smooth(account.getRenderAnimation() * 100, this.showSelectionBox && this.isSelected(slotIndex) ? 100 : 0, 0.2f) / 100);
                RoundedUtil.drawRoundedRect(baseX + 2, slotTop, this.getListWidth() - 4, visibleHeight, 9, new Color((int) (30 + 170 * account.getRenderAnimation()), (int) (30 + 170 * account.getRenderAnimation()), (int) (30 + 170 * account.getRenderAnimation()), 100));

                this.drawSlot(slotIndex, baseX, slotTop, visibleHeight, mouseXIn, mouseYIn);
            }
        }

        @Override
        public void handleMouseInput() {
            if (this.isMouseYWithinSlotBounds(this.mouseY)) {
                if (Mouse.getEventButton() == 0 && Mouse.getEventButtonState() && this.mouseY >= this.top && this.mouseY <= this.bottom) {
                    int i = (this.width - this.getListWidth()) / 2;
                    int j = (this.width + this.getListWidth()) / 2;
                    int k = this.mouseY - this.top - this.headerPadding + (int) this.amountScrolled - 4;
                    int l = k / this.slotHeight;

                    if (l < this.getSize() && this.mouseX >= i && this.mouseX <= j && l >= 0 && k >= 0) {
                        this.elementClicked(l, false, this.mouseX, this.mouseY);
                        this.selectedElement = l;
                    }
                }

                if (Mouse.isButtonDown(0) && this.getEnabled()) {
                    if (this.initialClickY != -1) {
                        if (this.initialClickY >= 0) {
                            this.amountScrolled -= (float) (this.mouseY - this.initialClickY) * this.scrollMultiplier;
                            this.initialClickY = this.mouseY;
                        }
                    } else {
                        if (this.mouseY >= this.top && this.mouseY <= this.bottom) {
                            int j2 = (this.width - this.getListWidth()) / 2;
                            int k2 = (this.width + this.getListWidth()) / 2;
                            int l2 = this.mouseY - this.top - this.headerPadding + (int) this.prevScrolledAmount - 4;
                            int i1 = l2 / this.slotHeight;

                            if (i1 < this.getSize() && this.mouseX >= j2 && this.mouseX <= k2 && i1 >= 0 && l2 >= 0) {
                                boolean flag = i1 == this.selectedElement && Minecraft.getSystemTime() - this.lastClicked < 250L;
                                this.elementClicked(i1, flag, this.mouseX, this.mouseY);
                                this.selectedElement = i1;
                                this.lastClicked = Minecraft.getSystemTime();
                            }

                            int i3 = this.getScrollBarX();
                            int j1 = i3 + 6;

                            if (this.mouseX >= i3 && this.mouseX <= j1) {
                                this.scrollMultiplier = -1.0F;
                                int k1 = this.getMaxScrollAmount();

                                if (k1 < 1) {
                                    k1 = 1;
                                }

                                int l1 = (int) ((float) ((this.bottom - this.top) * (this.bottom - this.top)) / (float) this.getContentHeight());
                                l1 = MathHelper.clamp_int(l1, 32, this.bottom - this.top - 8);
                                this.scrollMultiplier /= (float) (this.bottom - this.top - l1) / (float) k1;
                            } else {
                                this.scrollMultiplier = 1.0F;
                            }

                            this.initialClickY = this.mouseY;
                        } else {
                            this.initialClickY = -2;
                        }
                    }
                } else {
                    this.initialClickY = -1;
                }

                int i2 = Mouse.getEventDWheel();

                if (i2 != 0 && MouseUtils.isHovering(this.left + this.width / 2f - this.getListWidth() / 2f + 1, this.top - 1, this.getListWidth() + 2, this.bottom - this.top + 2, mouseX, mouseY)) {
                    if (i2 > 0) {
                        i2 = -1;
                    } else {
                        i2 = 1;
                    }

                    this.msTimer.reset();
                    this.amountScrolled += (float) (i2 * this.slotHeight / 2);
                }
            }
        }

        private void renderHead(float x, float y, String uuid) throws MalformedURLException {
            if (uuid == null || uuid.isEmpty()) {
                RoundedUtil.drawRoundPlayerHead(x, y, 30, 30, 7, DefaultPlayerSkin.TEXTURE_STEVE);
            } else {
                ResourceLocation skin = SkinUtil.getResourceLocation(uuid);
                RoundedUtil.drawRoundPlayerHead(x, y, 30, 30, 7, Objects.requireNonNullElse(skin, DefaultPlayerSkin.TEXTURE_STEVE));
            }
        }
    }

    static class GuiAltsButton extends GuiButton {
        private float buttonAnimation;
        private float visibleAnimation;

        public GuiAltsButton(int buttonId, int x, int y, int widthIn, int heightIn, String buttonText) {
            super(buttonId, x, y, widthIn, heightIn, buttonText);
        }

        @Override
        public void drawButton(Minecraft mc, int mouseX, int mouseY) {
            this.hovered = mouseX >= this.xPosition && mouseY >= this.yPosition && mouseX < this.xPosition + this.width && mouseY < this.yPosition + this.height;
            this.buttonAnimation = AnimationUtil.smooth(this.buttonAnimation * 100, this.hovered ? 100 : 0, 0.1f) / 100;
            this.visibleAnimation = AnimationUtil.smooth(this.visibleAnimation * 100, !this.enabled ? 100 : 0, 0.1f) / 100;

            RoundedUtil.drawRoundedRect(this.xPosition, this.yPosition, this.width, this.height, 6, new Color((int) (200 * this.buttonAnimation), (int) (200 * this.buttonAnimation), (int) (200 * this.buttonAnimation), 90));
            FontManager.axiforma18.drawCenteredString(this.displayString, this.xPosition + this.width / 2f, this.yPosition + (this.height - 8f) / 2, -1);
            RoundedUtil.drawRoundedRect(this.xPosition, this.yPosition, this.width, this.height, 6, new Color(100, 100, 100, (int) (180 * this.visibleAnimation)));
        }
    }
}
