package net.minecraft.nord.pylon.command;

public interface CommandHandler {

    void handle(String commandDir);

    void loadInheritor(CommandInheritor inheritor);
}
