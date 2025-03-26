package net.server.lands.engine.proxy.command.list;

import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import net.server.lands.engine.Constant;
import net.server.lands.engine.api.medal.Medal;
import net.server.lands.engine.api.medal.cache.MedalCacheLoader;
import net.server.lands.engine.command.CommandInheritor;
import net.server.lands.engine.command.annotation.Command;
import net.server.lands.engine.command.annotation.Completer;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.proxy.command.structure.ProxyCommandContext;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class MedalCommand implements CommandInheritor {

    @Completer(name = "medal")
    public List<String> medalCompleter(ProxyCommandContext context) {
        Profile profile = context.getProfile();

        Set<String> medalNames = getMedalList(profile)
                .stream()
                .map(Medal::getName)
                .collect(Collectors.toSet());

        List<String> list = new ArrayList<>();

        String[] args = context.getArgs();

        if (args.length > 0 && !args[0].isEmpty()) {
            String name = args[0].toLowerCase();

            medalNames.stream()
                    .filter(search -> name.toLowerCase().startsWith(search))
                    .forEach(list::add);
        } else
            list.addAll(medalNames);

        return list;
    }

    @Command(name = "medal", aliases = {"medalha"})
    public void medal(ProxyCommandContext context) {
        Profile profile = context.getProfile();

        String[] args = context.getArgs();

        if (args.length == 0) {
            sendMedalList(profile);
            return;
        }

        Medal medal = MedalCacheLoader.fromName(args[0]);

        if (medal == null || !medal.has(profile)) {
            profile.send("§cA medalha solicitada não foi encontrada ou você não a possui.");
            return;
        }

        if (profile.isUsingMedal(medal)) {
            profile.send("§cVocê já está usando a medalha " + medal.getColoredName() + "§c.");
            return;
        }

        profile.setMedal(medal);

        profile.send("§aA medalha '" + medal.getColoredName() + "§a' foi selecionada.");
    }

    protected Set<Medal> getMedalList(Profile profile) {
        return profile.getMedals();
    }

    protected void sendMedalList(Profile profile) {
        Set<Medal> list = getMedalList(profile);

        if (list.stream().allMatch(Medal::isNone)) {
            profile.send("§cVocê não possui medalhas! Adquira medalhas acessando a nossa loja em: §e" + Constant.SERVER_STORE);
            return;
        }

        TextComponent component = new TextComponent("§aSuas medalhas: ");

        int index = 1;
        boolean end = false;
        for (Medal medal : list) {
            if (index >= list.size())
                end = true;

            component.addExtra(createMedalComponent(profile, medal, end));
            index++;
        }

        profile.send(component);
    }

    protected TextComponent createMedalComponent(Profile profile, Medal medal, boolean end) {
        TextComponent component = new TextComponent(medal.getColoredSymbol());

        component.addExtra("§f" + (end ? "." : ", "));

        component.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, TextComponent.fromLegacyText(
                medal.getColoredName()
                        + "\n\n" + (profile.isUsingMedal(medal) ? "§cSelecionada." : "§eClique para selecionar.")
        )));

        component.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/medal " + medal.getName()));

        return component;
    }
}
