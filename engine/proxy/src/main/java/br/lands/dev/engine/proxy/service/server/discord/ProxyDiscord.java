package br.lands.dev.engine.proxy.service.server.discord;
import br.lands.dev.engine.proxy.service.server.discord.builder.EmbedBuilder;
import br.lands.dev.engine.proxy.service.server.discord.listener.MessageListener;
import br.lands.dev.engine.proxy.service.server.discord.webook.WebhookProvider;
import lombok.Getter;
import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.JDABuilder;
import net.dv8tion.jda.api.OnlineStatus;
import net.dv8tion.jda.api.entities.Activity;
import net.dv8tion.jda.api.requests.GatewayIntent;

@Getter
public class ProxyDiscord {
    private final JDA jda;
    private final WebhookProvider webhookProvider;
    private final EmbedBuilder embedBuilder;

    public ProxyDiscord(String token) {
        this.jda = JDABuilder.createDefault(token,
                GatewayIntent.MESSAGE_CONTENT, GatewayIntent.GUILD_MESSAGES, GatewayIntent.GUILD_WEBHOOKS,
                GatewayIntent.GUILD_VOICE_STATES, GatewayIntent.GUILD_MEMBERS)
                .setAutoReconnect(true)
                .build();
        this.jda.getPresence().setPresence(OnlineStatus.DO_NOT_DISTURB, Activity.playing("www.cvv.org.br | landsmc.com"));

        this.jda.addEventListener(new MessageListener());
        this.webhookProvider = new WebhookProvider(this);
        this.webhookProvider.onEnable();
        this.embedBuilder = new EmbedBuilder(this.jda);
    }

    public void onDisable() {
        if (this.webhookProvider != null)
            this.webhookProvider.onDisable();
    }
}
