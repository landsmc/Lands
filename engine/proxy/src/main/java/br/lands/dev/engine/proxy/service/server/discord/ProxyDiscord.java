package br.lands.dev.engine.proxy.service.server.discord;

import lombok.Getter;
import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.JDABuilder;
import net.dv8tion.jda.api.requests.GatewayIntent;

@Getter
public class ProxyDiscord {
    private final JDA jda;

    public ProxyDiscord(String token) {
        jda = JDABuilder.createDefault(token)
                .enableIntents(GatewayIntent.MESSAGE_CONTENT)
                .build();
    }
}
