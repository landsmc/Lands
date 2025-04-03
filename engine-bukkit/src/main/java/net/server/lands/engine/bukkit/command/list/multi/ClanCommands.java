package net.server.lands.engine.bukkit.command.list.multi;

import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import net.server.lands.engine.api.clan.metadata.tag.builder.ClanTagBuilder;
import net.server.lands.engine.api.clan.metadata.tag.cache.ClanTagCacheLoader;
import net.server.lands.engine.api.clan.metadata.tag.enums.ClanTagStyle;
import net.server.lands.engine.bukkit.command.structure.BukkitCommandContext;
import net.server.lands.engine.bukkit.service.event.list.profile.objects.ProfileTagChangeEvent;
import net.server.lands.engine.command.CommandInheritor;
import net.server.lands.engine.command.annotation.Command;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.profile.metadata.clan.display.ClanDisplay;

import java.util.Arrays;
import java.util.List;

public class ClanCommands implements CommandInheritor {

    @Command(name = "clantag")
    public void clanTagCmd(BukkitCommandContext context) {
        Profile profile = context.getProfile();

        if (!profile.hasClan()) {
            profile.send("§cVocê não faz parte de um clã.");
            return;
        }

        if (profile.getClan().isStyle(ClanTagStyle.FIXED)) {
            profile.send("§cO estilo do seu clã é fixo, portanto, não pode usar uma clã tag especial.");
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

    @Command(name = "clandisplay")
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
