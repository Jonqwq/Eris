package org.eris.command.commands;

import org.eris.Client;
import org.eris.command.Command;
import org.eris.utils.client.ClientUtil;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
public class HelpCommand extends Command {
    public HelpCommand() {
        super("help", "h");
    }

    @Override
    public List<String> autoComplete(int arg, String[] args) {
        return new ArrayList<>();
    }

    @Override
    public void run(String[] args, String originalMessage) {
        ClientUtil.sendMessage("§a[Commands]:§f");
        for (Command command : Client.instance.getCommandManager().getCommands()) {
            ClientUtil.sendMessage("§e." + Arrays.toString(command.getNames()));
        }
    }
}
