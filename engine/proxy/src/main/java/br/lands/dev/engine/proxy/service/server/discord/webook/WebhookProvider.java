package br.lands.dev.engine.proxy.service.server.discord.webook;

import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.proxy.service.server.discord.ProxyDiscord;
import club.minnced.discord.webhook.WebhookClient;
import club.minnced.discord.webhook.WebhookClientBuilder;
import club.minnced.discord.webhook.send.AllowedMentions;
import club.minnced.discord.webhook.send.WebhookMessageBuilder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.dv8tion.jda.api.entities.Webhook;
import net.dv8tion.jda.api.entities.channel.concrete.TextChannel;

import java.util.concurrent.CompletableFuture;

@RequiredArgsConstructor
@Getter
public class WebhookProvider {

    private final ProxyDiscord discord;

    private WebhookClient webhookClient;
    private long textChannel;

    public void onEnable() {
        this.textChannel = 1291217517783810120L;
    }

    public void onDisable() {
        TextChannel textChannel = discord.getJda().getTextChannelById(this.textChannel);
        if (textChannel == null) {
            System.out.println("No chat found with provided ID");
            return;
        }

        if (this.webhookClient != null)
            textChannel.deleteWebhookById(String.valueOf(webhookClient.getId())).queue();
    }

    public void sendMessage(Account account, String message) {
        String webHookMessage = message;
        CompletableFuture.runAsync(() -> {
            try {
                TextChannel textChannel = discord.getJda().getTextChannelById(this.textChannel);
                if (textChannel == null) return;

                WebhookClient webhookClient = this.webhookClient;
                if (webhookClient == null)
                    this.webhookClient = webhookClient = createWebhook(textChannel);

                if (webhookClient == null) {
                    System.out.println("No webhook found to hook a message! (Channel reached webhook limit?)");
                    return;
                }

                webhookClient.send(new WebhookMessageBuilder()
                        .setAllowedMentions(new AllowedMentions()
                                .withParseEveryone(false).withParseUsers(true))
                        .setUsername(account.getName())
                        .setAvatarUrl("https://minotar.net/helm/" + account.getId() + ".png")
                        .setContent(webHookMessage).build());
            } catch (Exception e) {
                System.out.println("Failed to hook message (Rate limit?)");
                e.printStackTrace();
            }
        });
    }

    private WebhookClient createWebhook(TextChannel textChannel) {
        try {
            return createClient(textChannel.createWebhook("Cássio Martim Chat API").complete());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    private WebhookClient getWebhook() {
        return this.webhookClient;
    }

    private WebhookClient createClient(Webhook webhook) {
        WebhookClientBuilder builder = WebhookClientBuilder.fromJDA(webhook);
        builder.setThreadFactory((job) -> {
            Thread thread = new Thread(job);
            thread.setName("Webhook-" + webhook.getId());
            thread.setDaemon(true);
            return thread;
        });
        builder.setWait(true);
        return builder.build();
    }

}
