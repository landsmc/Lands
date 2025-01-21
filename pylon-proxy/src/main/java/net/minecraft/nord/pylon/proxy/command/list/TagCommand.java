package net.minecraft.nord.pylon.proxy.command.list;

import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import net.minecraft.nord.pylon.Constant;
import net.minecraft.nord.pylon.backend.database.type.redis.message.list.profile.tag.ProfileTagChangeMessage;
import net.minecraft.nord.pylon.command.CommandInheritor;
import net.minecraft.nord.pylon.command.annotation.Command;
import net.minecraft.nord.pylon.command.annotation.Completer;
import net.minecraft.nord.pylon.profile.Profile;
import net.minecraft.nord.pylon.profile.metadata.tag.builder.TagBuilder;
import net.minecraft.nord.pylon.profile.metadata.tag.cache.TagCacheLoader;
import net.minecraft.nord.pylon.proxy.command.structure.ProxyCommandContext;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

public class TagCommand implements CommandInheritor {

    @Completer(name = "tag")
    public List<String> completer(ProxyCommandContext context) {
        Profile profile = context.getProfile();

        Set<String> tagNames = getTagList(profile)
                .stream()
                .map(TagBuilder::getName)
                .collect(Collectors.toSet());

        List<String> list = new ArrayList<>();

        String[] args = context.getArgs();

        if (args.length > 0 && !args[0].isEmpty()) {
            String name = args[0].toLowerCase();

            for (String tagName : tagNames) {
                if (tagName.toLowerCase().startsWith(name))
                    list.add(tagName);
            }
        } else
            list.addAll(tagNames);

        return list;
    }

    @Command(name = "tag")
    public void tag(ProxyCommandContext context) {
        Profile profile = context.getProfile();

        String[] args = context.getArgs();

        if (args.length == 0) {
            sendTagList(profile);
            return;
        }

        if (profile.hasCooldown(Constant.TAG_COMMAND_COOLDOWN_KEY)) {
            profile.send("§cAguarde " + profile.getCooldownTime(Constant.TAG_COMMAND_COOLDOWN_KEY) + " para trocar de tag novamente.");
            return;
        }

        TagBuilder tag = TagCacheLoader.from(args[0]);

        if (tag == null || !tag.has(profile)) {
            profile.send("§cA tag solicitada não foi encontrada ou você não a possui.");
            return;
        }

        if (profile.isUsingTag(tag)) {
            profile.send("§cVocê já está usando a tag " + tag.getColoredName() + "§c!");
            return;
        }

        new ProfileTagChangeMessage(profile, profile.getTag(), tag).submit();

        profile.setTag(tag);

        profile.send("§aA tag " + tag.getColoredName() + "§a foi selecionada.");

        if (!profile.isStaffer())
            profile.setCooldown(Constant.TAG_COMMAND_COOLDOWN_KEY, TimeUnit.SECONDS.toMillis(5));
    }

    protected Set<TagBuilder> getTagList(Profile profile) {
        return TagCacheLoader.getBuilders()
                .stream()
                .filter(tag -> tag.has(profile))
                .sorted(Comparator.comparing(TagBuilder::getCategory))
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    protected void sendTagList(Profile profile) {
        Set<TagBuilder> list = getTagList(profile);

        TextComponent component = new TextComponent("§aSuas tags: ");

        int index = 1;
        boolean end = false;
        for (TagBuilder tag : list) {
            if (index >= list.size())
                end = true;

            component.addExtra(createTagComponent(profile, tag, end));
            index++;
        }

        profile.send(component);
    }

    protected TextComponent createTagComponent(Profile profile, TagBuilder tag, boolean end) {
        TextComponent component = new TextComponent(tag.getColoredName());

        component.addExtra("§f" + (end ? "." : ", "));

        component.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, TextComponent.fromLegacyText(
                "§7Prévia:"
                        + "\n§8" + Constant.ARROW_SYMBOL + " " + tag.getPrefix() + profile.getNickname()
                        + "\n\n" + (profile.isUsingTag(tag) ? "§cSelecionada." : "§eClique para usar!")
        )));

        component.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/tag " + tag.getName()));

        return component;
    }
}
