package br.lands.dev.engine.proxy.service.server.discord.listener;

import br.lands.dev.engine.Constant;
import br.lands.dev.engine.Engine;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.Message;
import net.dv8tion.jda.api.entities.Role;
import net.dv8tion.jda.api.entities.User;
import net.dv8tion.jda.api.entities.channel.middleman.GuildChannel;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import net.md_5.bungee.BungeeCord;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public class MessageListener extends ListenerAdapter {

    @Override
    public void onMessageReceived(@NotNull MessageReceivedEvent event) {
        if (!event.isFromGuild()) return;

        User user = event.getAuthor();
        if (user.isBot() || event.isWebhookMessage()) return;

        Message message = event.getMessage();
        if (message.isSuppressedEmbeds() || message.isTTS()) return;

        long channelId = 1311840760320102420L;
        if (event.getChannel().getIdLong() != channelId) return;

        String minecraftMessage = formatMessage(message);
        Engine.getAccountController().getCache().values().stream()
                .filter(account -> account.isStaffer() && account.getToggle().isStaffChatMessagesEnabled())
                .forEach(account -> {
                    ProxiedPlayer player = BungeeCord.getInstance().getPlayer(account.getId());
                    if (player != null)
                        player.sendMessage(Constant.STAFF_CHAT_PREFIX + "§e" + user.getName() + " §8(Discord)§f: " + minecraftMessage);
                });
    }

    private String formatMessage(final Message message) {
        String content = message.getContentRaw().trim();
        if (content.length() > 300)
            content = content.substring(0, 250) + " §8[...]";

        List<Member> members = message.getMentions().getMembers();
        List<GuildChannel> channels = message.getMentions().getChannels();
        List<Role> roles = message.getMentions().getRoles();
        String[] args = content.split(" ");
        for (int i = 0; i < args.length; i++) {
            String s = args[i];
            if (!members.isEmpty() && s.contains("<@!")) {
                String id = StringUtils.replace(s.split("<@!")[1], ">", "");
                formatMember(members, args, i, id);
            }

            if (!members.isEmpty() && s.contains("<@")) {
                final String id = StringUtils.replace(s.split("<@")[1], ">", "");
                formatMember(members, args, i, id);
            }

            if (s.equalsIgnoreCase("@everyone"))
                args[i] = "§c@everyone§f";

            if (s.equalsIgnoreCase("@here"))
                args[i] = "§c@here§f";

            if (!channels.isEmpty() && s.contains("<#")) {
                String id = StringUtils.replace(s.split("<#")[1], ">", "");
                GuildChannel channel = channels.stream().filter(m -> m.getId().equals(id)).findFirst().orElse(null);
                if (channel != null) {
                    args[i] = "§e#" + channel.getName() + "§f";
                } else args[i] = "§4#unknown-channel§f";
            }

            if (!roles.isEmpty() && s.contains("<@&")) {
                String id = StringUtils.replace(s.split("<@&")[1], ">", "");
                Role role = roles.stream().filter(m -> m.getId().equals(id)).findFirst().orElse(null);
                if (role != null) {
                    args[i] = "§b@" + role.getName() + "§f";
                } else args[i] = "§4@unknown-role§f";
            }
        }

        String result = Engine.JOINER.join(args);
        if (message.getReferencedMessage() != null) {
            Message reference = message.getReferencedMessage();
            User referenceAuthor = reference.getAuthor();
            result = "§9> " + referenceAuthor.getName() + "#" + referenceAuthor.getDiscriminator() + " §r" + result;
        }

        return result;
    }

    private void formatMember(List<Member> members, String[] args, int i, String id) {
        Member member = members.stream().filter(m -> m.getId().equals(id)).findFirst().orElse(null);
        if (member != null) {
            User user = member.getUser();
            args[i] = "§6@" + user.getName() + "§f";
        } else args[i] = "§6@unknown#0000§f";
    }

    public Role getHighestRole(Member member) {
        if (member == null) return null;
        List<Role> roles = new ArrayList<>(member.getRoles());
        if (roles.isEmpty()) return null;

        roles.sort((role1, role2) -> Integer.compare(role2.getPosition(), role1.getPosition()));
        return roles.get(0);
    }
}
