package org.eris.command.commands;

import org.eris.Client;
import org.eris.command.Command;
import org.eris.modules.Module;
import org.eris.utils.client.ClientUtil;
import org.lwjgl.input.Keyboard;

import java.util.ArrayList;
import java.util.List;

public class BindsCommand extends Command {
    public BindsCommand() {
        super("binds");
    }

    @Override
    public List<String> autoComplete(int arg, String[] args) {
        return new ArrayList<>();
    }

    @Override
    public void run(String[] args, String originalMessage) {
        for (Module module : Client.instance.getModuleManager().getModuleMap().values()) {
            if (module.getKey() == -1) continue;
            ClientUtil.sendMessage("§a[Binds]§f" + module.getName() + " :" + Keyboard.getKeyName(module.getKey()));
        }
    }
}
