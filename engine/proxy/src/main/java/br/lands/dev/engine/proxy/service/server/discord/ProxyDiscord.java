package br.lands.dev.engine.proxy.service.server.discord;
import br.lands.dev.engine.proxy.service.server.discord.listener.MessageListener;
import br.lands.dev.engine.proxy.service.server.discord.webook.WebhookProvider;
import lombok.Getter;
import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.JDABuilder;
import net.dv8tion.jda.api.requests.GatewayIntent;

@Getter
public class ProxyDiscord {
    private final JDA jda;
    private final WebhookProvider webhookProvider;

    public ProxyDiscord(String token) {
        this.jda = JDABuilder.createDefault(token)
                .enableIntents(GatewayIntent.MESSAGE_CONTENT)
                .build();
        this.jda.addEventListener(new MessageListener());
        this.webhookProvider = new WebhookProvider(this);
    }
}
