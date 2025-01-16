package net.minecraft.nord.pylon.command;

import lombok.Getter;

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

    public String getCommandLabel() {
        return label.replace(".", " ");
    }

    public String getMessage(int start, String... args) {
        StringBuilder message = new StringBuilder();

        for (int i = start; i < args.length; i++)
            message.append(args[i]).append(" ");

        return message.toString();
    }
}
