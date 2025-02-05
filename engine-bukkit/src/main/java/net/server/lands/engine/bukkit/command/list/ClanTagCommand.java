package net.server.lands.engine.bukkit.command.list;

import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import net.server.lands.engine.api.clan.metadata.tag.builder.ClanTagBuilder;
import net.server.lands.engine.api.clan.metadata.tag.cache.ClanTagCacheLoader;
import net.server.lands.engine.bukkit.command.structure.BukkitCommandContext;
import net.server.lands.engine.bukkit.event.list.profile.objects.ProfileTagChangeEvent;
import net.server.lands.engine.command.CommandInheritor;
import net.server.lands.engine.command.annotation.Command;
import net.server.lands.engine.command.annotation.Completer;
import net.server.lands.engine.profile.Profile;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ClanTagCommand implements CommandInheritor {

    @Completer(name = "clantag", subCommands = {"ct"})
    public List<String> clanTagCompleter(BukkitCommandContext context) {
        Profile profile = context.getProfile();

        if (!profile.hasClan()) return new ArrayList<>();

        String[] args = context.getArgs();

        List<String> list = new ArrayList<>(),
                tagNames = profile.getClanTags().stream().map(ClanTagBuilder::getName).collect(Collectors.toList());

        if (args.length > 0 && !args[0].isEmpty()) {
            String search = args[0].toLowerCase();

            for (String name : tagNames) {
                if (name.toLowerCase().startsWith(search))
                    list.add(name);
            }
        } else
            list.addAll(tagNames);

        return list;
    }

    @Command(name = "clantag", aliases = {"ct"})
    public void clanTagCmd(BukkitCommandContext context) {
        Profile profile = context.getProfile();

        if (!profile.hasClan()) {
            profile.send("§cVocê não faz parte de um clan.");
            return;
        }

        String[] args = context.getArgs();

        if (args.length == 0) {
            sendClanTags(profile);
            return;
        }

        ClanTagBuilder tag = ClanTagCacheLoader.fromName(args[0]);

        if (tag == null || !tag.has(profile)) {
            profile.send("§cA clã tag não foi encontrada ou você não a possui.");
            return;
        }

        if (profile.isUsingClanTag(tag.id())) {
            profile.send("§cVocê já está usando a clã tag " + tag.getColoredName() + "§c.");
            return;
        }

        profile.setClanTag(tag);

        profile.send("§aA clã tag " + tag.getColoredName() + "§a foi selecionada.");

        new ProfileTagChangeEvent(profile, profile.getOldTag(), profile.getTag()).call();
    }

    protected void sendClanTags(Profile profile) {
        List<ClanTagBuilder> tags = profile.getClanTags();

        int index = 1;
        boolean end = false;

        TextComponent message = new TextComponent("§aSuas clã tags: ");

        for (ClanTagBuilder tag : tags) {
            if (index >= tags.size())
                end = true;

            message.addExtra(createClanTagComponent(profile, tag, end));
            index++;
        }

        profile.send(message);
    }

    protected TextComponent createClanTagComponent(Profile profile, ClanTagBuilder tag, boolean end) {
        TextComponent message = new TextComponent(tag.getColoredName());

        message.addExtra("§f" + (end ? "." : ", "));

        message.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, TextComponent.fromLegacyText(
                tag.getColoredName()
                        + "\n\n" + (profile.isUsingClanTag(tag.id()) ? "§cSelecionada." : "§eClique para selecionar.")
        )));

        message.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/clantag " + tag.id()));

        return message;
    }
}
