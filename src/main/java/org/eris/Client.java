package org.eris;

import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import lombok.Getter;
import net.minecraft.client.Minecraft;
import net.viaLoadingBase.ViaLoadingBase;
import net.viaMCP.ViaMCP;
import org.eris.command.CommandManager;
import org.eris.config.ConfigManager;
import org.eris.event.EventManager;
import org.eris.managers.Managers;
import org.eris.modules.ModuleManager;
import org.eris.modules.impl.msic.IMBlocker;
import org.eris.altManagers.repository.AltRepositoryGUI;
import org.eris.ui.hud.HUDManager;
import org.eris.utils.rotation.RotationUtil;
import org.eris.utils.video.VideoPlayer;

@Getter
public class Client {
    public static Client instance;
    public static String name = "Eris";
    public static String version = "Beta";
    @Getter
    private static String user;
    private Managers managers;
    private EventManager eventManager;
    private ModuleManager moduleManager;
    private ConfigManager configManager;
    private CommandManager commandManager;
    private HUDManager hudManager;
    private VideoPlayer videoPlayer;
    private RotationUtil rotationUtil;
    private AltRepositoryGUI altRepositoryGUI;

    public void init() {
        Minecraft.logger.info("[Client] Init Client");
        try {
            instance = this;
            user = "Dev";
            this.managers = new Managers();
            this.eventManager = new EventManager();
            this.moduleManager = new ModuleManager();
            this.configManager = new ConfigManager();
            this.commandManager = new CommandManager();
            this.hudManager = new HUDManager();
            this.videoPlayer = new VideoPlayer();
            this.eventManager.register(this);
            this.eventManager.register(this.rotationUtil = new RotationUtil());
            this.managers.init();
            this.moduleManager.init();
            this.commandManager.init();
            this.videoPlayer.init(VideoPlayer.copyClientVideo());
            this.configManager.loadAllConfig();
            this.altRepositoryGUI = new AltRepositoryGUI();
            IMBlocker.init();
            try {
                ViaMCP.create();
                ViaMCP.instance.initAsyncSlider();
                ViaLoadingBase.getInstance().reload(ProtocolVersion.v1_12_2);
            } catch (Exception exception) {
                Minecraft.logger.error("[ViaVersion] Error", exception);
            }
        } catch (Exception exception) {
            Minecraft.logger.error("[Client] Filed to Init", exception);
        }
    }
}
