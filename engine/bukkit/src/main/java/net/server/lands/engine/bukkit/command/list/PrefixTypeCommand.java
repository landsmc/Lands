package net.server.lands.engine.bukkit.command.list;

import net.server.lands.engine.bukkit.command.structure.BukkitCommandContext;
import net.server.lands.engine.bukkit.event.list.profile.objects.ProfilePrefixTypeChangeEvent;
import net.server.lands.engine.command.CommandInheritor;
import net.server.lands.engine.command.annotation.Command;
import net.server.lands.engine.command.annotation.Completer;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.profile.metadata.group.type.GroupType;
import net.server.lands.engine.profile.metadata.tag.prefix.TagPrefix;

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
        Profile profile = context.getProfile();

        String[] args = context.getArgs();

        if (args.length == 0) {
            profile.send("§cUso: /" + context.getLabel() + " (tipo).");
            return;
        }

        TagPrefix prefix = TagPrefix.of(args[0]);

        if (prefix == null) {
            profile.send("§cO prefixo \"" + args[0] + "\" não foi encontrado.");
            return;
        }

        if (profile.isUsingTagPrefix(prefix)) {
            profile.send("§cVocê já está usando o prefixo " + prefix.getName() + ".");
            return;
        }

        profile.setTagPrefix(prefix);

        profile.send("§aO prefixo " + prefix.getName() + " foi selecionado.");

        new ProfilePrefixTypeChangeEvent(profile, prefix).call();
    }
}