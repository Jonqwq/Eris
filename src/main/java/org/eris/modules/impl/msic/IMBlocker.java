package org.eris.modules.impl.msic;

import com.github.skystardust.InputMethodBlocker.NativeUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.*;
import net.minecraft.client.gui.inventory.GuiContainerCreative;
import net.minecraft.client.gui.inventory.GuiEditSign;
import net.minecraft.util.Util;
import org.eris.event.annotations.EventTarget;
import org.eris.event.impl.events.EventTick;
import org.eris.modules.Category;
import org.eris.modules.Module;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Objects;

public class IMBlocker extends Module {
    public IMBlocker() {
        super("IMBlocker", Category.Misc);
    }

    public static void init(){
        try {
            saveNativeFile();
        } catch (IOException exception) {
            Minecraft.logger.error("[InputMethodBlocker] Save Native File Error", exception);
        }
        NativeUtils.inactiveInputMethod("");
    }

    @EventTarget
    public void onTick(EventTick event) {
        GuiScreen guiScreen = mc.currentScreen;

        if (guiScreen instanceof GuiChat) {
            NativeUtils.activeInputMethod("");
        }

        if (guiScreen instanceof GuiRepair) {
            if (GuiRepair.nameField.isFocused()) {
                NativeUtils.activeInputMethod("");
            } else {
                NativeUtils.inactiveInputMethod("");
            }
        }

        if (guiScreen instanceof GuiContainerCreative) {
            if (GuiContainerCreative.searchField.isFocused()) {
                NativeUtils.activeInputMethod("");
            } else {
                NativeUtils.inactiveInputMethod("");
            }
        }

        if (guiScreen instanceof GuiControls) {
            NativeUtils.inactiveInputMethod("");
        }

        if (guiScreen == null) {
            NativeUtils.inactiveInputMethod("");
        }

        if (guiScreen instanceof GuiEditSign) {
            NativeUtils.activeInputMethod("");
        }

        if (guiScreen instanceof GuiCommandBlock) {
            NativeUtils.activeInputMethod("");
        }

        if (guiScreen instanceof GuiCreateWorld) {
            NativeUtils.activeInputMethod("");
        }

        if (guiScreen instanceof GuiScreenBook) {
            NativeUtils.activeInputMethod("");
        }

        if (guiScreen instanceof GuiRenameWorld) {
            NativeUtils.activeInputMethod("");
        }

        if (guiScreen instanceof GuiScreenAddServer) {
            NativeUtils.activeInputMethod("");
        }

        if (guiScreen instanceof GuiScreenServerList) {
            NativeUtils.activeInputMethod("");
        }

        if (guiScreen instanceof GuiMultiplayer) {
            NativeUtils.inactiveInputMethod("");
        }

        if (guiScreen instanceof GuiSelectWorld) {
            NativeUtils.inactiveInputMethod("");
        }
    }

    private static void saveNativeFile() throws IOException {
        Util.OSBit osType = Util.getOSBit();
        if (osType == Util.OSBit.X64) {
            saveTempNativeFile("assets/minecraft/IMBlocker/IMBlocker-Natives-x64.dll");
        } else if (osType == Util.OSBit.X32) {
            saveTempNativeFile("assets/minecraft/IMBlocker/IMBlocker-Natives-x86.dll");
        }
    }

    private static void saveTempNativeFile(String fileName) throws IOException {
        InputStream fileInputStream = Objects.requireNonNull(IMBlocker.class.getClassLoader().getResource(fileName)).openStream();
        File nativeFile = File.createTempFile("IMBlocker", ".dll");
        FileOutputStream out = new FileOutputStream(nativeFile);
        int i;
        byte[] buf = new byte[1024];
        while ((i = fileInputStream.read(buf)) != -1) {
            out.write(buf, 0, i);
        }
        fileInputStream.close();
        out.close();
        nativeFile.deleteOnExit();
        System.load(nativeFile.toString());
    }
}
