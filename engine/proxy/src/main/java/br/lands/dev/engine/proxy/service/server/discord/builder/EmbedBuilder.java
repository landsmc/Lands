package br.lands.dev.engine.proxy.service.server.discord.builder;

import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.api.punishment.enums.PunishmentCategory;
import br.lands.dev.engine.api.punishment.enums.PunishmentReason;
import lombok.RequiredArgsConstructor;
import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.MessageEmbed;
import net.dv8tion.jda.api.entities.channel.concrete.TextChannel;

import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.Arrays;

@RequiredArgsConstructor
public class EmbedBuilder {
    private final JDA jda;

    public void sendPunishEmbed(Account punished, PunishmentCategory category, PunishmentReason reason) {
        Guild guild = jda.getGuildById("1068075327533887518");
        if (guild == null) return;

        TextChannel channel = guild.getTextChannelById("1351920782095417457");
        if (channel == null) return;

        channel.sendMessageEmbeds(new MessageEmbed(
                null,
                null,
                ":warning: A nossa equipe aplicou uma nova punição em um possível infrator!\n" +
                        "-# Confira os detalhes abaixo e mantenha-se atento às regras da comunidade.",
                null,
                OffsetDateTime.now(ZoneId.of("GMT-3")),
                16753920,
                new MessageEmbed.Thumbnail(
                        "https://minotar.net/helm/" + (punished == null ? "2705fc73-2b50-4653-acc6-c94cc0698494" : punished.getId()) + ".png",
                        null,
                        128,
                        128
                ),
                null,
                new MessageEmbed.AuthorInfo(
                        "Uma nova punição foi aplicada!",
                        null,
                        "https://static.wikia.nocookie.net/minecraft_gamepedia/images/1/19/Bordure_Indented_Banner_Pattern.png/revision/latest?cb=20241218140436",
                        null
                ),
                null,
                new MessageEmbed.Footer("Lands", "https://media.discordapp.net/attachments/1304458935444443297/1396177081179574373/631a99227728389.Y3JvcCw2NjksNTIzLDYyNSwyNzg.png?ex=687d22bb&is=687bd13b&hm=cb9dac64d0735e980262bf638370b3a035bb8b4e2fc3050daf000c5fbaaea687&=&format=webp&quality=lossless", null),
                null,
                Arrays.asList(
                        new MessageEmbed.Field(
                                "Infrator",
                                (punished == null ? "Não informado" : punished.getName()),
                                true
                        ),
                        new MessageEmbed.Field(
                                "Motivo",
                                reason.getName(),
                                true
                        ),
                        new MessageEmbed.Field(
                                "Categoria",
                                category.getName(),
                                true
                        )
                ))).queue();
    }
}
