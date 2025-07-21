package br.lands.dev.engine.proxy.command.list;

import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.command.CommandContext;
import br.lands.dev.engine.command.annotation.Command;

public class DiscordCommand {

    @Command(name = "vincular", aliases = {"vinculardiscord"})
    public void discordCommand(CommandContext context) {
        String[] args = context.getArgs();
        Account account = context.getAccount();
    }
}
