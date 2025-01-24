package br.minecraft.nord.engine.command;

public interface CommandHandler {

    void handle(String commandDir);

    void loadInheritor(CommandInheritor inheritor);
}
