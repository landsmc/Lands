package net.server.lands.engine.bukkit.command.list;

import net.server.lands.engine.bukkit.command.structure.BukkitCommandContext;
import net.server.lands.engine.bukkit.event.list.profile.objects.ProfileTagChangeEvent;
import net.server.lands.engine.command.CommandInheritor;
import net.server.lands.engine.command.annotation.Command;
import net.server.lands.engine.command.annotation.Completer;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.profile.metadata.clan.display.ClanDisplay;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class ClanDisplayCommand implements CommandInheritor {

    @Completer(name = "clandisplay", subCommands = {"cd"})
    public List<String> clanDisplayCompleter(BukkitCommandContext context) {
        Profile profile = context.getProfile();

        if (!profile.hasClan()) return new ArrayList<>();

        String[] args = context.getArgs();

        List<String> list = new ArrayList<>(),
                displayNames = Arrays.stream(ClanDisplay.values()).map(Enum::name).collect(Collectors.toList());

        if (args.length > 0 && !args[0].isEmpty()) {
            String search = args[0].toLowerCase();

            for (String displayName : displayNames) {
                if (displayName.toLowerCase().startsWith(search))
                    list.add(displayName);
            }
        } else
            list.addAll(displayNames);

        return list;
    }

    @Command(name = "clandisplay", aliases = {"cd"})
    public void clanDisplayCmd(BukkitCommandContext context) {
        Profile profile = context.getProfile();

        if (!profile.hasClan()) {
            profile.send("§cVocê não faz parte de um clan.");
            return;
        }

        String[] args = context.getArgs();

        if (args.length == 0) {
            profile.send("§cUso: /" + context.getLabel() + " (tipo).");
            return;
        }

        ClanDisplay display = Arrays.stream(ClanDisplay.values())
                .filter(search -> search.name().equalsIgnoreCase(args[0]))
                .findFirst()
                .orElse(null);

        if (display == null) {
            profile.send("§cO display solicitado não foi encontrado.");
            return;
        }

        if (profile.isUsingDisplay(display)) {
            profile.send("§cVocê já está usando o display " + display.name() + ".");
            return;
        }

        profile.setClanDisplay(display);

        profile.send("§aO display '" + display.name() + "' foi selecionado.");

        new ProfileTagChangeEvent(profile, profile.getOldTag(), profile.getTag()).call();
    }
}
