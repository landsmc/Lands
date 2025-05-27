package br.lands.dev.engine.proxy.command.list;

import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import br.lands.dev.engine.Constant;
import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.api.medal.Medal;
import br.lands.dev.engine.api.medal.cache.MedalCacheLoader;
import br.lands.dev.engine.command.CommandInheritor;
import br.lands.dev.engine.command.annotation.Command;
import br.lands.dev.engine.command.annotation.Completer;
import br.lands.dev.engine.proxy.command.structure.ProxyCommandContext;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class MedalCommand implements CommandInheritor {

    @Completer(name = "medal")
    public List<String> medalCompleter(ProxyCommandContext context) {
        Account account = context.getAccount();

        Set<String> medalNames = getMedalList(account)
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
        Account account = context.getAccount();

        String[] args = context.getArgs();

        if (args.length == 0) {
            sendMedalList(account);
            return;
        }

        Medal medal = MedalCacheLoader.fromName(args[0]);

        if (medal == null || !medal.has(account)) {
            account.send("§cA medalha solicitada não foi encontrada ou você não a possui.");
            return;
        }

        if (account.isUsingMedal(medal)) {
            account.send("§cVocê já está usando a medalha " + medal.getColoredName() + "§c.");
            return;
        }

        account.setMedal(medal);

        account.send("§aA medalha '" + medal.getColoredName() + "§a' foi selecionada.");
    }

    protected Set<Medal> getMedalList(Account account) {
        return account.getMedals();
    }

    protected void sendMedalList(Account account) {
        Set<Medal> list = getMedalList(account);

        if (list.stream().allMatch(Medal::isNone)) {
            account.send("§cVocê não possui medalhas! Adquira medalhas acessando a nossa loja em: §e" + Constant.SERVER_STORE);
            return;
        }

        TextComponent component = new TextComponent("§aSuas medalhas: ");

        int index = 1;
        boolean end = false;
        for (Medal medal : list) {
            if (index >= list.size())
                end = true;

            component.addExtra(createMedalComponent(account, medal, end));
            index++;
        }

        account.send(component);
    }

    protected TextComponent createMedalComponent(Account account, Medal medal, boolean end) {
        TextComponent component = new TextComponent(medal.getColoredSymbol());

        component.addExtra("§f" + (end ? "." : ", "));

        component.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, TextComponent.fromLegacyText(
                medal.getColoredName()
                        + "\n\n" + (account.isUsingMedal(medal) ? "§cSelecionada." : "§eClique para selecionar.")
        )));

        component.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/medal " + medal.getName()));

        return component;
    }
}
