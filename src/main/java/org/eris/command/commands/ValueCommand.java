package org.eris.command.commands;

import org.eris.Client;
import org.eris.command.Command;
import org.eris.modules.Module;
import org.eris.modules.value.Value;
import org.eris.modules.value.impl.BoolValue;
import org.eris.modules.value.impl.ModeValue;
import org.eris.modules.value.impl.MultiNumberValue;
import org.eris.modules.value.impl.NumberValue;
import org.eris.utils.client.ClientUtil;
import net.minecraft.util.EnumChatFormatting;

import java.util.ArrayList;
import java.util.List;

public class ValueCommand extends Command {

    public ValueCommand() {
        super("v", "value");
    }

    @Override
    public List<String> autoComplete(int arg, String[] args) {
        return new ArrayList<>();
    }


    @Override
    public void run(String[] args, String originalMessage) {
        String[] strings = originalMessage.split(" ");
        if (strings.length < 2) {
            alert();
        } else {
            String[] values = strings[1].split("=");
            String[] infos = values[0].split("\\.");
            if (values.length != 2 || infos.length != 2) {
                alert();
            } else {
                Module module = Client.instance.getModuleManager().getModule(infos[0]);
                if (module == null) {
                    ClientUtil.sendMessage(EnumChatFormatting.RED + "Module " + infos[0] + " not found.");
                } else {
                    for (Value<?> value : module.getValues()) {
                        if (value.getName().equalsIgnoreCase(infos[1])) {
                            try {
                                if (value instanceof BoolValue) {
                                    boolean b = Boolean.parseBoolean(values[1]);
                                    if (!b && !values[1].equalsIgnoreCase("false")) {
                                        throw new Exception();
                                    }
                                    ((BoolValue) value).setValue(b);
                                } else if (value instanceof NumberValue) {
                                    ((NumberValue) value).setValue(Double.valueOf(values[1]));
                                } else if (value instanceof ModeValue) {
                                    ((ModeValue) value).setMode(values[1]);
                                } else if (value instanceof MultiNumberValue) {
                                    ClientUtil.sendMessage(EnumChatFormatting.RED + "Change multi number value by commands isn't supported");
                                }

                                if (!(value instanceof MultiNumberValue)) {
                                    ClientUtil.sendMessage(EnumChatFormatting.GREEN + "Succeed to set module " + module.getName() + "'s value " + value.getName() + " to " + values[1] + ".");
                                }

                                return;
                            } catch (Exception e) {
                                ClientUtil.sendMessage(EnumChatFormatting.RED + "Cannot set module " + module.getName() + "'s value " + value.getName() + " to " + values[1] + ".");
                                return;
                            }
                        }
                    }
                    ClientUtil.sendMessage(EnumChatFormatting.RED + "Module " + module.getName() + "'s value " + infos[1] + " not found.");
                }
            }
        }
    }

    private void alert() {
        ClientUtil.sendMessage("Usage: v <Module>.<ValueName>" + "=<NewValue>");
    }
}
