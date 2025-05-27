package br.lands.dev.engine.command;

public interface CommandHandler {

    void handle(String commandDir);

    void loadInheritor(CommandInheritor inheritor);
}
