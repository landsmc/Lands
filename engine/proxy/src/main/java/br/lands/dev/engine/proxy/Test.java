package br.lands.dev.engine.proxy;

import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.api.punishment.enums.PunishmentCategory;
import br.lands.dev.engine.api.punishment.enums.PunishmentReason;
import br.lands.dev.engine.proxy.service.server.discord.ProxyDiscord;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

public class Test {
    public static void main(String[] args) {
        ProxyDiscord discord = new ProxyDiscord("MTM5NTYzMDUzOTg2MzQ5NDcyNw.GKSuKG.gYazN8vcv35jcqvlUf2uxQtnC0NK5lvAjQGqXc");
        try {
            Thread.sleep(TimeUnit.SECONDS.toMillis(3));
            System.out.println("foi");
        } catch (Exception ex) {
            ex.printStackTrace();
        }

        discord.getEmbedBuilder().sendPunishEmbed(null, PunishmentCategory.BAN, PunishmentReason.CHEATING);
    }
}
