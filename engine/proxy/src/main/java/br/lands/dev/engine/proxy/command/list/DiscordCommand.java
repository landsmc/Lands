package br.lands.dev.engine.proxy.command.list;

import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.account.metadata.discord.Discord;
import br.lands.dev.engine.command.CommandContext;
import br.lands.dev.engine.command.annotation.Command;
import br.lands.dev.engine.proxy.ProxyEngine;
import br.lands.dev.engine.proxy.service.server.discord.web.request.DiscordLinkRequest;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.plugin.Plugin;
import net.md_5.bungee.api.scheduler.ScheduledTask;

import java.util.Random;

public class DiscordCommand {

    @Command(name = "vincular", aliases = {"vinculardiscord"})
    public void discordCommand(CommandContext context) {
        String[] args = context.getArgs();
        Account account = context.getAccount();
        Discord discord = account.getMetadata().getDiscord();
        if (discord != null && discord.getId() != null && !discord.getId().isEmpty()) {
            account.send("");
            return;
        }

        String authURL = "https://discord.com/oauth2/authorize?client_id=1395630539863494727&response_type=code&redirect_uri=https%3A%2F%2Flocalhost%3A8080%2Fdiscord%2Fcallback&scope=identify&state=" + account.getId().toString();

        TextComponent component = new TextComponent("§a§nClique aqui§r");
        TextComponent extraComponent = new TextComponent("§a para conectar o seu Discord!");
        component.setClickEvent(new ClickEvent(ClickEvent.Action.OPEN_URL, authURL));
        component.addExtra(extraComponent);
        account.send(component);

        DiscordLinkRequest request = new DiscordLinkRequest();
        new ScheduledTask() {
            @Override
            public int getId() {
                return new Random().nextInt(1000);
            }

            @Override
            public Plugin getOwner() {
                return ProxyEngine.getInstance();
            }

            @Override
            public Runnable getTask() {
                return null;
            }

            @Override
            public void cancel() {
            }
        };
    }
}