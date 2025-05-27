package br.lands.dev.engine.proxy.command.list;

import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import br.lands.dev.engine.command.CommandInheritor;
import br.lands.dev.engine.command.annotation.Command;
import br.lands.dev.engine.command.annotation.Completer;
import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.account.metadata.tag.builder.TagBuilder;
import br.lands.dev.engine.account.metadata.tag.cache.TagCacheLoader;
import br.lands.dev.engine.proxy.command.structure.ProxyCommandContext;
import br.lands.dev.engine.util.list.cooldown.CooldownType;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

public class TagCommand implements CommandInheritor {

    @Completer(name = "tag")
    public List<String> tagCompleter(ProxyCommandContext context) {
        Account account = context.getAccount();

        Set<String> tagNames = getTagList(account)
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
        Account account = context.getAccount();

        String[] args = context.getArgs();

        if (args.length == 0) {
            sendTagList(account);
            return;
        }

        if (account.hasCooldown(CooldownType.TAG_CHANGE)) {
            account.send("§cAguarde " + account.getCooldownTime(CooldownType.TAG_CHANGE) + " para trocar de tag novamente.");
            return;
        }

        TagBuilder tag = TagCacheLoader.from(args[0]);

        if (tag == null || !tag.has(account)) {
            account.send("§cA tag solicitada não foi encontrada ou você não a possui.");
            return;
        }

        if (account.isUsingTag(tag)) {
            account.send("§cVocê já está usando a tag " + tag.getColoredName() + "§c!");
            return;
        }

        account.setTag(tag);

        account.send("§aA tag " + tag.getColoredName() + "§a foi selecionada.");

        account.setCooldown(CooldownType.TAG_CHANGE, TimeUnit.SECONDS.toMillis(5));
    }

    protected Set<TagBuilder> getTagList(Account account) {
        return TagCacheLoader.getOrderedTags()
                .stream()
                .filter(tag -> tag.has(account))
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    protected void sendTagList(Account account) {
        Set<TagBuilder> list = getTagList(account);

        TextComponent component = new TextComponent("§aSuas tags: ");

        int index = 1;
        boolean end = false;
        for (TagBuilder tag : list) {
            if (index >= list.size())
                end = true;

            component.addExtra(createTagComponent(account, tag, end));
            index++;
        }

        account.send(component);
    }

    protected TextComponent createTagComponent(Account account, TagBuilder tag, boolean end) {
        TextComponent component = new TextComponent(tag.getColoredName());

        component.addExtra("§f" + (end ? "." : ", "));

        component.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, TextComponent.fromLegacyText(
                "§7Prévia:"
                + "\n§8* " + tag.getPrefix() + account.getNickname()
                + "\n\n" + (account.isUsingTag(tag) ? "§cSelecionada." : "§eClique para usar!")
        )));

        component.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/tag " + tag.getName()));

        return component;
    }
}
