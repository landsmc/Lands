package br.lands.dev.engine.command;

import lombok.Getter;
import br.lands.dev.engine.Engine;
import br.lands.dev.engine.account.Account;

import java.util.UUID;

@Getter
public abstract class CommandContext {

    private final CommandSender sender;

    private final String[] args;
    private final String label;

    public CommandContext(CommandSender sender, String[] args, String label, int subCommandCount) {
        int commandIndex = args.length - subCommandCount;

        String[] text = new String[commandIndex];

        System.arraycopy(args, subCommandCount, text, 0, commandIndex);

        StringBuilder message = new StringBuilder();

        message.append(label);

        for (int start = 0; start < subCommandCount; start++)
            message.append(".").append(args[start]);

        String commandLabel = message.toString();

        this.sender = sender;

        this.args = text;
        this.label = commandLabel;
    }

    public String getSubCommand() {
        return label.replace(".", " ");
    }

    public String getMessage(int start, String... args) {
        StringBuilder message = new StringBuilder();

        for (int i = start; i < args.length; i++)
            message.append(args[i]).append(" ");

        return message.toString();
    }

    public boolean hasFlag(String[] args, String flag) {
        for (String arg : args) {
            if (arg.equalsIgnoreCase(flag)) {
                return true;
            }
        }
        return false;
    }

    public Account getAccount() {
        return getAccount(sender.getId());
    }

    public Account getAccount(UUID id) {
        return Engine.getProfileData().of(id, false);
    }

    public Account getAccount(String name) {
        return getAccount(name, false);
    }

    public Account getAccount(String name, boolean cache) {
        return Engine.getProfileData().of(name, cache);
    }
}
