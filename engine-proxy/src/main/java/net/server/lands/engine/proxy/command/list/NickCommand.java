package net.server.lands.engine.proxy.command.list;

import lombok.SneakyThrows;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import net.server.lands.engine.Constant;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.mojang.status.MojangStatus;
import net.server.lands.engine.backend.database.type.redis.message.list.profile.nick.ProfileNickChangeMessage;
import net.server.lands.engine.command.CommandInheritor;
import net.server.lands.engine.command.annotation.Command;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.profile.metadata.group.type.GroupType;
import net.server.lands.engine.proxy.command.structure.ProxyCommandContext;
import net.server.lands.engine.util.list.MinecraftNameUtil;
import net.server.lands.engine.util.list.Validator;

import java.util.List;
import java.util.concurrent.TimeUnit;

public class NickCommand implements CommandInheritor {

    @Command(name = "nick", aliases = {"fake"}, group = GroupType.PRO, runAsync = true)
    public void nick(ProxyCommandContext context) {
        Profile profile = context.getProfile();

        String[] args = context.getArgs();

        String label = "/" + context.getLabel();

        if (args.length == 0) {
            profile.send("§cUso do " + label + ":",
                    "§c* " + label + " (nome)",
                    "§c* " + label + " random",
                    "§c* " + label + " reset");

            if (profile.isStaffer())
                profile.send("§c* " + label + " list");

            return;
        }

        String name = args[0];

        /* Ver a lista de nomes */
        if (profile.isStaffer() && name.equalsIgnoreCase("list")) {
            List<Profile> fakeList = Engine.getProfileController().list(Profile::isUsingFake);

            if (fakeList.isEmpty()) {
                profile.send("§cNão há jogadores com nomes falsos.");
                return;
            }

            TextComponent builder = new TextComponent("§aLista de fakes: ");

            int index = 1;
            boolean end = false;
            for (Profile faker : fakeList) {
                if (index >= fakeList.size()) end = true;

                TextComponent component = new TextComponent("§f" + faker.getNickname());

                component.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, TextComponent.fromLegacyText("§7" + faker.getName())));

                builder.addExtra(component);
                builder.addExtra("§r" + (end ? "." : ", "));

                index++;
            }

            profile.send(builder);
            return;
        }

        /* Restaurar para o nick original */
        if (name.equalsIgnoreCase("#") || name.equalsIgnoreCase("reset")) {
            if (!profile.isUsingFake()) {
                profile.send("§cVocê não está usando fake.");
                return;
            }

            profile.setFake("");

            new ProfileNickChangeMessage(profile, profile.getNickname()).submit();
            return;
        }

        /* Nome Aleatório */
        if (name.equalsIgnoreCase("random")) {
            do name = MinecraftNameUtil.generateRandomName(16);

            while (isNotValidName(name));
        }

        if (profile.hasCooldown(Constant.NICK_CHANGE_COOLDOWN_KEY)) {
            profile.send("§cAguarde " + profile.getCooldownTime(Constant.NICK_CHANGE_COOLDOWN_KEY) + " para trocar de nick novamente.");
            return;
        }

        if (isNotValidName(name)) {
            profile.send("§cO nick informado é inválido.");
            return;
        }

        profile.setFake(name);

        new ProfileNickChangeMessage(profile, name).submit();

        if (!profile.hasGroup(GroupType.CREATOR_PLUS))
            profile.setCooldown(Constant.NICK_CHANGE_COOLDOWN_KEY, TimeUnit.SECONDS.toMillis(15));
    }

    @SneakyThrows
    protected boolean isNotValidName(String name) {
        return !Validator.isNickname(name) || (Engine.getMojang().isOriginal(name).equals(MojangStatus.OK)
                || Engine.getProfileController().contains(profile -> profile.getNickname().equalsIgnoreCase(name)));
    }
}
