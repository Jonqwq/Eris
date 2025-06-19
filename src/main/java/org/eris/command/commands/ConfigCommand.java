package org.eris.command.commands;

import org.eris.Client;
import org.eris.command.Command;
import org.eris.utils.client.ClientUtil;
import net.minecraft.util.EnumChatFormatting;

import java.util.ArrayList;
import java.util.List;

public class ConfigCommand extends Command {
    public ConfigCommand() {
        super("config", "cfg");
    }

    @Override
    public List<String> autoComplete(int arg, String[] args) {
        return new ArrayList<>();
    }

    @Override
    public void run(String[] args, String message) {
        if (args.length == 2) {
            switch (args[0]) {
                case "save": {
                    String name = args[1];
                    if (!name.isEmpty()) {
                        Client.instance.getConfigManager().saveModuleConfig(name + ".json");
                        ClientUtil.sendMessage(EnumChatFormatting.GREEN + "Config " + name + " Saved!");
                    } else {
                        ClientUtil.sendMessage(EnumChatFormatting.RED + "?");
                    }
                    break;
                }

                case "load": {
                    String name = args[1];
                    if (!name.isEmpty()) {
                        Client.instance.getConfigManager().loadModuleConfig(name + ".json");
                        ClientUtil.sendMessage(EnumChatFormatting.GREEN + "Config " + name + " Loaded!");
                    } else {
                        ClientUtil.sendMessage(EnumChatFormatting.RED + "?");
                    }
                    break;
                }
            }

        } else {
            ClientUtil.sendMessage(EnumChatFormatting.RED + "Usage: config save/load <name>");
        }
    }
}
