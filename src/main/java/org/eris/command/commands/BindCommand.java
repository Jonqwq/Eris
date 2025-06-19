package org.eris.command.commands;

import org.eris.Client;
import org.eris.command.Command;
import org.eris.modules.Module;
import org.eris.utils.client.ClientUtil;
import net.minecraft.util.EnumChatFormatting;
import org.lwjgl.input.Keyboard;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class BindCommand extends Command {
    public BindCommand() {
        super("bind", "b");
    }

    @Override
    public List<String> autoComplete(int arg, String[] args) {
        String prefix = "";
        boolean flag = false;

        if (arg == 0 || args.length == 0) {
            flag = true;
        } else if (arg == 1) {
            flag = true;
            prefix = args[0];
        }

        if (flag) {
            String finalPrefix = prefix.toLowerCase();
            return Client.instance.getModuleManager().getModuleMap().values().stream().map(Module::getName).filter(name -> name.toLowerCase().startsWith(finalPrefix)).collect(Collectors.toList());
        } else if (arg == 2) {
            ArrayList<String> arrayList = new ArrayList<>();
            arrayList.add("none");
            arrayList.add("show");
            return arrayList;
        } else return new ArrayList<>();
    }

    @Override
    public void run(String[] args, String originalMessage) {
        if (args.length == 2) {
            Module m = Client.instance.getModuleManager().getModule(args[0]);
            if (m != null) {
                int key = Keyboard.getKeyIndex(args[1].toUpperCase());
                m.setKey(key);
                ClientUtil.sendMessage(EnumChatFormatting.GREEN + "Success bound " + m.getName() + " to " + Keyboard.getKeyName(m.getKey()) + "!");
            } else {
                ClientUtil.sendMessage(EnumChatFormatting.RED + "Module not found!");
            }
        } else {
            ClientUtil.sendMessage(EnumChatFormatting.RED + "Usage: bind <Module> <Key>");
        }
    }
}
