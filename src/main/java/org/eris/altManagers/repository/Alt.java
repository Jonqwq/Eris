/*
 * MoonLight Hacked Client
 *
 * A free and open-source hacked client for Minecraft.
 * Developed using Minecraft's resources.
 *
 * Repository: https://github.com/randomguy3725/MoonLight
 *
 * Author(s): [Randumbguy & wxdbie & opZywl & MukjepScarlet & lucas & eonian]
 */
package org.eris.altManagers.repository;

import com.google.gson.JsonParser;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.HttpUtil;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Session;
import org.apache.commons.lang3.StringUtils;
import org.eris.altManagers.login.AltLoginThread;
import org.eris.altManagers.login.AltType;
import org.eris.altManagers.login.SessionUpdatingAltLoginListener;
import org.eris.altManagers.mslogin.Auth;
import org.eris.altManagers.repository.credential.AltCredential;
import org.eris.altManagers.repository.credential.MicrosoftAltCredential;
import org.eris.altManagers.utils.FakeEntityPlayer;
import org.eris.utils.MSTimer;
import org.eris.utils.fontRender.FontManager;
import org.eris.utils.render.RenderUtil;
import org.eris.utils.render.RoundedUtil;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.awt.*;
import java.net.URL;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ForkJoinPool;

import static com.mojang.authlib.minecraft.MinecraftProfileTexture.Type.SKIN;

@Getter
@Setter
public class Alt {
    private final AltRepositoryGUI repository;
    private final AltCredential credential;
    private FakeEntityPlayer player;
    private long unbanDate;

    private boolean invalid;

    public Alt(@NotNull AltCredential credential, @NotNull FakeEntityPlayer player, @NotNull AltRepositoryGUI repository, boolean invalid) {
        this.repository = repository;
        this.credential = credential;
        this.player = player;
        this.invalid = invalid;
    }

    protected boolean mouseClicked(float width, float y, int mouseX, int mouseY) {
        if (!isHovered(width, y, mouseX, mouseY)) return false;

        if (Minecraft.getSystemTime() - lastClickTime < 250L) {
            logIn(true);
        } else {
            select();
        }

        this.lastClickTime = Minecraft.getSystemTime();
        return true;
    }

    public void drawAlt(float width, int y, int mouseX, int mouseY) {

        RoundedUtil.drawRoundedRect(AltRepositoryGUI.HORIZONTAL_MARGIN, y, width, AltRepositoryGUI.PLAYER_BOX_HEIGHT, 5, (!isSelected() ? new Color(0, 0, 0, 75) : new Color(0, 0, 0, 100)));

        if (triedAuthorizing() && alpha > 0) {
            RenderUtil.drawRoundedRect(AltRepositoryGUI.HORIZONTAL_MARGIN, y, animationX,
                    AltRepositoryGUI.PLAYER_BOX_HEIGHT, 5, (int) Math.max(0, alpha) << 24 | (isLoginSuccessful() ?
                            SUCCESS_LOGIN_COLOR :
                            FAILED_LOGIN_COLOR));
            renderAltBox(width, mouseX, mouseY);
        }

        drawSkull(player, y);
        FontManager.axiformaBold18.drawString((invalid ? EnumChatFormatting.STRIKETHROUGH : "") + player.getGameProfile().getName(), 53, y + 3, TEXT_SELECTED_COLOR);

        FontManager.axiforma14.drawString("Email: " + credential.getLogin(), 53, y + AltRepositoryGUI.HORIZONTAL_MARGIN,
                TEXT_SELECTED_COLOR);

        String password = credential.getPassword();

        if (StringUtils.isNotBlank(password)) {
            FontManager.axiforma14.drawString("Password:", 53, y + 24, TEXT_SELECTED_COLOR);
            FontManager.axiforma14.drawString(new String(new char[password.length()]).replace('\0', '*'),
                    FontManager.axiforma14.getStringWidth("Password:") + 57, y + 25, TEXT_SELECTED_COLOR);
        }

        if (repository.getCurrentAlt() == this) {
            FontManager.axiformaBold20.drawString("Logged", width - 35, y + AltRepositoryGUI.PLAYER_BOX_HEIGHT / 2F - 5,
                    new Color(255, 255, 255, 50).getRGB());
        }

        if (unbanDate != -1) {
            if (unbanDate - System.currentTimeMillis() < 0) {
                unbanDate = 0;
            }
        }

        if (unbanDate != 0) {
            String unbansIn;
            if (unbanDate != -1) {
                int seconds = (int) ((unbanDate - System.currentTimeMillis()) / 1000);
                String days = seconds > 86400 ? (seconds / 86400) + "d " : "";
                seconds = !days.isEmpty() ? seconds % 86400 : seconds;
                String hours = seconds > 3600 ? seconds / 3600 + "h " : "";
                seconds = !hours.isEmpty() ? seconds % 3600 : seconds;
                String minutes = seconds > 60 ? seconds / 60 + "m " : "";
                unbansIn = days + hours + minutes;
            } else {
                unbansIn = "Permed";
            }

            FontManager.axiformaBold20.drawString(unbansIn, width - FontManager.axiformaBold20.getStringWidth(unbansIn) - (repository.getCurrentAlt() == this ? 45 : 0) + 5, y + AltRepositoryGUI.PLAYER_BOX_HEIGHT / 2F - 5,
                    TEXT_SELECTED_COLOR);
        }


    }

    private void drawSkull(@NotNull FakeEntityPlayer player, int scrolled) {
        Minecraft mc = Minecraft.getMinecraft();

        mc.getTextureManager().bindTexture(player.getLocationSkin());
        Gui.drawScaledCustomSizeModalRect(18, scrolled + 2, 8.0F, 8.0F, 8, 8, 32, 32, 64.0F, 64.0F);
    }

    private final MSTimer timer = new MSTimer();
    private float alpha = 255;
    private float animationX = 0;

    private void renderAltBox(float width, int mouseX, int mouseY) {
        float altBoxAlphaStep = repository.getAltBoxAlphaStep();

        if (timer.hasTimePassed(UPDATE_MILLIS_DELAY) && alpha > 0) {
            this.alpha -= altBoxAlphaStep;
            timer.reset();
        }

        if (animationX < width) {
            this.animationX = Math.min(animationX + repository.getAltBoxAnimationStep(), width);
        }
    }

    private long lastTimeAlreadyLogged;

    public CompletableFuture<Session> logIn(boolean trippsol) {
        CompletableFuture<Session> sessionCompletableFuture = CompletableFuture.supplyAsync(() -> {
            Session session = null;

            if (!isLoggingIn() && !isLoginSuccessful()) {
                setLoggingIn(true);

                if (credential instanceof MicrosoftAltCredential) {
                    try {
                        final MicrosoftAltCredential cast = (MicrosoftAltCredential) credential;

                        Map.Entry<String, String> authRefreshTokens = Auth.refreshToken(cast.getRefreshToken());
                        String xblToken = Auth.authXBL(authRefreshTokens.getKey());
                        Map.Entry<String, String> xstsTokenUserhash = Auth.authXSTS(xblToken);
                        String accessToken = Auth.authMinecraft(xstsTokenUserhash.getValue(), xstsTokenUserhash.getKey());

                        if (Alt.accountCheck(accessToken)) {
                            session = new Session(cast.getName(), cast.getUUID().toString(), accessToken, "mojang");

                            Minecraft.getMinecraft().session = session;

                            repository.getAlts().forEach(Alt::resetLogged);
                            repository.setCurrentAlt(Alt.this);
                            setGameProfile(session.getProfile());
                            setLoginProperty(true);
                            setInvalid(false);

                            //todo Moonlight.INSTANCE.getNotificationManager().post(NotificationType.NOTIFY,"Logged in! " + Alt.this);

                        }
                    } catch (Throwable e) {
                        setLoginProperty(false);
                        setInvalid(true);
                        //todo Moonlight.INSTANCE.getNotificationManager().post(NotificationType.NOTIFY,e.getClass().getName() + ':' + e.getMessage());
                    }
                } else {
                    session = new AltLoginThread(credential, new SessionUpdatingAltLoginListener() {

                        @Override
                        public void onLoginSuccess(AltType type, Session session) {
                            super.onLoginSuccess(type, session);

                            repository.getAlts().forEach(Alt::resetLogged);
                            repository.setCurrentAlt(Alt.this);
                            setGameProfile(session.getProfile());
                            setLoginProperty(true);
                            setInvalid(false);

                            //todo Moonlight.INSTANCE.getNotificationManager().post(NotificationType.NOTIFY, "Logged in! " + Alt.this);
                        }

                        @Override
                        public void onLoginFailed() {
                            setLoginProperty(false);
                            setInvalid(true);
                            //todo Moonlight.INSTANCE.getNotificationManager().post(NotificationType.NOTIFY,"Invalid credentials!");
                        }
                    }).run();
                }

                setLoggingIn(false);

                this.alpha = 255;
                this.animationX = 0;
            } else if (isLoggingIn()) {
                if (System.currentTimeMillis() > lastTimeAlreadyLogged + 150) {
                    //todo Moonlight.INSTANCE.getNotificationManager().post(NotificationType.NOTIFY,"Already trying logging in!");
                    this.lastTimeAlreadyLogged = System.currentTimeMillis();
                }
            } else if (isLoginSuccessful()) {
                if (System.currentTimeMillis() > lastTimeAlreadyLogged + 150) {
                    //todo Moonlight.INSTANCE.getNotificationManager().post(NotificationType.NOTIFY,"Already logged in!");
                    this.lastTimeAlreadyLogged = System.currentTimeMillis();
                }
            }

            return session;
        }, ForkJoinPool.commonPool());

        return sessionCompletableFuture.whenCompleteAsync((session, throwable) -> {
            if (throwable != null) {
                //todo Moonlight.LOGGER.warn("An error occurred while logging in!", throwable);
                return;
            }

            if (isLoginSuccessful() && session != null && session.getProfile() != null && session.getProfile()
                    .getId() != null) {

                try {
                    //todo Moonlight.INSTANCE.getNotificationManager().post(NotificationType.OKAY, "Logged in! " + this);

                    repository.saveAlts();
                } catch (Throwable t) {
                    //todo Moonlight.LOGGER.warn("An unexpected error occurred while loading Hypixel profile!", t);
                }
            }
        });
    }

    private static final byte SELECTED_POSITION = 0;
    private static final byte AUTHORIZED_POSITION = 1;
    private static final byte LOGGED_POSITION = 2;
    private static final byte LOGGING_IN_POSITION = 3;

    private byte state = 0b000;

    private void modifyState(byte pos, boolean b) {
        byte mask = (byte) (1 << pos);

        if (!b) {
            this.state = (byte) (state & ~mask);
        } else {
            this.state = (byte) (state & ~mask | 1 << pos & mask);
        }
    }

    private boolean state(byte pos) {
        byte mask = (byte) (1 << pos);
        return (state & mask) == mask;
    }

    public void resetLogged() {
        modifyState(AUTHORIZED_POSITION, false);
        modifyState(LOGGED_POSITION, false);
    }

    private void setLoginProperty(boolean b) {
        modifyState(AUTHORIZED_POSITION, true);
        modifyState(LOGGED_POSITION, b);
    }

    public boolean isLoginSuccessful() {
        return triedAuthorizing() && state(LOGGED_POSITION);
    }

    public boolean isLoginUnsuccessful() {
        return triedAuthorizing() && !state(LOGGED_POSITION);
    }

    public boolean triedAuthorizing() {
        return state(AUTHORIZED_POSITION);
    }

    void setSelectedProperty(boolean b) {
        modifyState(SELECTED_POSITION, b);
    }

    public boolean isSelected() {
        return state(SELECTED_POSITION);
    }

    public boolean isLoggingIn() {
        return state(LOGGING_IN_POSITION);
    }

    private void setLoggingIn(boolean b) {
        modifyState(LOGGING_IN_POSITION, b);
    }


    public void setGameProfile(@NotNull GameProfile gameProfile) {
        setupPlayer(gameProfile, null);

        Minecraft mc = Minecraft.getMinecraft();

        gameProfile.getProperties().clear();
        gameProfile.getProperties().putAll(mc.fillSessionProfileProperties());

        MinecraftProfileTexture profileTexture = mc.getSessionService().getTextures(gameProfile, false).get(SKIN);

        if (profileTexture != null) {
            mc.addScheduledTask(
                    () -> mc.getSkinManager().loadSkin(profileTexture, SKIN, (type, skinLocation, texture) -> setupPlayer(gameProfile, skinLocation)));
        }
    }

    void setupPlayer(@NotNull GameProfile gameProfile, @Nullable ResourceLocation skinLocation) {
        Minecraft mc = Minecraft.getMinecraft();
        this.player = new FakeEntityPlayer(gameProfile, skinLocation);

        mc.getRenderManager().cacheActiveRenderInfo(player.worldObj, mc.fontRendererObj, player, player,
                mc.gameSettings, 0.0F);
    }

    long lastClickTime;

    public void select() {
        Alt selected = repository.getAlts().stream().filter(Alt::isSelected).findAny().orElse(null);
        if (selected != null) selected.setSelectedProperty(false);

        setSelectedProperty(true);
        repository.selectAlt(selected, this, null);
    }

    static final float FHD_ANIMATION_STEP = 5;
    private static final int UPDATES_PER_SECOND = 100;
    private static final int UPDATE_MILLIS_DELAY = 1_000 / UPDATES_PER_SECOND;
    private static final int TEXT_SELECTED_COLOR = new Color(198, 198, 198).getRGB();
    private static final int SUCCESS_LOGIN_COLOR = 0x6E8D3D;
    private static final int FAILED_LOGIN_COLOR = 0x9E3939;

    private boolean isHovered(float width, float y, int mouseX, int mouseY) {
        return mouseX >= AltRepositoryGUI.HORIZONTAL_MARGIN && mouseX <= width + AltRepositoryGUI.HORIZONTAL_MARGIN && mouseY >= y && mouseY <= y + AltRepositoryGUI.PLAYER_BOX_HEIGHT;
    }

    @NotNull
    public static Alt fromNBT(AltRepositoryGUI gui, @NotNull NBTTagCompound tagCompound) {
        String login = tagCompound.getString("login");
        String password = tagCompound.getString("password", null);

        NBTTagCompound profileTag = tagCompound.getCompoundTag("profile", null);
        GameProfile profile = NBTUtil.readGameProfileFromNBT(profileTag);
        FakeEntityPlayer fakeEntityPlayer = new FakeEntityPlayer(Objects.requireNonNull(profile), null);

        boolean invalid = false;
        if (tagCompound.hasKey("invalid")) {
            invalid = tagCompound.getBoolean("invalid");
        }

        final AltCredential credential;

        if (tagCompound.hasKey("Microsoft") && tagCompound.getBoolean("Microsoft")) {
            credential = new MicrosoftAltCredential(tagCompound.getString("Name"), tagCompound.getString("RefreshToken"), UUID.fromString(tagCompound.getString("UUID")));
        } else {
            credential = new AltCredential(login, password);
        }

        return new Alt(credential, fakeEntityPlayer, gui, invalid);
    }

    public NBTBase asNBTCompound() {
        NBTTagCompound compound = new NBTTagCompound();

        compound.setString("unbanDate", String.valueOf(unbanDate));
        compound.setString("login", credential.getLogin());
        compound.setBoolean("invalid", invalid);
        if (credential.getPassword() != null) compound.setString("password", credential.getPassword());
        compound.setTag("profile", NBTUtil.writeGameProfile(new NBTTagCompound(), player.getGameProfile()));

        if (credential instanceof MicrosoftAltCredential cast) {
            compound.setBoolean("Microsoft", true);
            compound.setString("Name", cast.getName());
            compound.setString("UUID", cast.getUUID().toString());
            compound.setString("RefreshToken", cast.getRefreshToken());
        }

        return compound;
    }

    @Override
    public String toString() {
        return "Username: " + player.getGameProfile().getName();
    }

    public static boolean accountCheck(String token) {
        Map<String, String> headers = Map.of(
                "Authorization", "Bearer " + token,
                "User-Agent", "MojangSharp/0.1",
                "Charset", "UTF-8",
                "connection", "keep-alive"
        );

        try {
            String attributesRaw = HttpUtil.get(new URL("https://api.minecraftservices.com/player/attributes"), headers);

            var attributes = new JsonParser().parse(attributesRaw).getAsJsonObject();

            var privileges = attributes.getAsJsonObject("privileges");
            var multiPlayerServerPrivilege = privileges.getAsJsonObject("multiplayerServer");
            if (!multiPlayerServerPrivilege.get("enabled").getAsBoolean()) {
                //todo Moonlight.INSTANCE.getNotificationManager().post(NotificationType.NOTIFY,"Oops, this player don't have privilege to play online server.");
                return false;
            }

            if (attributes.has("banStatus")) {
                var bannedScopes = attributes.getAsJsonObject("banStatus").getAsJsonObject("bannedScopes");
                if (bannedScopes.has("MULTIPLAYER")) {
                    var multiplayerBan = bannedScopes.getAsJsonObject("MULTIPLAYER");
                    if (!bannedScopes.has("expires") ||
                            multiplayerBan.get("expires") == null ||
                            multiplayerBan.get("expires").getAsLong() >= System.currentTimeMillis()) {
                        //todo Moonlight.INSTANCE.getNotificationManager().post(NotificationType.NOTIFY,"Oops, this player got banned from mojang.");
                        return false;
                    }
                }
            }
        } catch (Throwable e) {
            //todo Moonlight.INSTANCE.getNotificationManager().post(NotificationType.WARNING,"Failed to get player attributes.");
            e.printStackTrace();
        }

        return true;
    }
}
