package br.lands.dev.engine.bukkit.command.list;

import br.lands.dev.engine.bukkit.command.structure.BukkitCommandContext;
import br.lands.dev.engine.bukkit.event.list.account.objects.AccountPrefixTypeChangeEvent;
import br.lands.dev.engine.command.CommandInheritor;
import br.lands.dev.engine.command.annotation.Command;
import br.lands.dev.engine.command.annotation.Completer;
import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.account.metadata.group.type.GroupType;
import br.lands.dev.engine.account.metadata.tag.prefix.TagPrefix;

import java.util.ArrayList;
import java.util.List;

public class PrefixTypeCommand implements CommandInheritor {

    @Completer(name = "prefixtype", subCommands = {"pft"}, group = GroupType.LANDS)
    public List<String> prefixTypeCompleter(BukkitCommandContext context) {
        List<String> list = new ArrayList<>(),
                prefixList = TagPrefix.list().stream()
                        .map(prefix -> prefix.name().toLowerCase())
                        .toList();

        String[] args = context.getArgs();

        if (args.length > 0 && !args[0].isEmpty()) {
            String prefixName = args[0].toLowerCase();

            for (String prefix : prefixList) {
                if (prefix.toLowerCase().startsWith(prefixName))
                    list.add(prefix);
            }
        } else
            list.addAll(prefixList);

        return list;
    }

    @Command(name = "prefixtype", aliases = {"pft"}, group = GroupType.LANDS)
    public void prefixType(BukkitCommandContext context) {
        Account account = context.getAccount();

        String[] args = context.getArgs();

        if (args.length == 0) {
            account.send("§cUso: /" + context.getLabel() + " (tipo).");
            return;
        }

        TagPrefix prefix = TagPrefix.of(args[0]);

        if (prefix == null) {
            account.send("§cO prefixo \"" + args[0] + "\" não foi encontrado.");
            return;
        }

        if (account.isUsingTagPrefix(prefix)) {
            account.send("§cVocê já está usando o prefixo " + prefix.getName() + ".");
            return;
        }

        account.setTagPrefix(prefix);

        account.send("§aO prefixo " + prefix.getName() + " foi selecionado.");

        new AccountPrefixTypeChangeEvent(account, prefix).call();
    }
}