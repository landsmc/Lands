package br.lands.dev.engine.bukkit.util.tag;

import br.lands.dev.engine.Engine;
import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.bukkit.service.user.UserModel;
import br.lands.dev.engine.account.metadata.tag.Tag;
import br.lands.dev.engine.account.metadata.tag.builder.TagBuilder;
import br.lands.dev.engine.account.metadata.tag.prefix.TagPrefix;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

public class TagHandler {

    public static void updateTag(Account account) {
        updateTag(account, UserModel.has(account.getId()) ? UserModel.of(account.getId()).getTag() : account.getTag());
    }

    public static void updateTag(Player player) {
        Account account = Engine.getAccountController().of(player.getUniqueId());

        if (account != null)
            updateTag(account);
    }

    public static void updateTag(Account account, TagBuilder tag) {
        Player player = account.player();

        if (player == null) return;

        if (tag == null)
            tag = Tag.DEFAULT.getBuilder();

        String order = "tag:" + tag.getOrder() + ":" + player.getEntityId();

        String prefix = getAdjustedPrefix(account.getTagPrefix(), tag);
        String suffix = !account.isUsingFake() ? (account.hasClan() && account.getToggle().isClanTagEnabled() ? " " + account.getClanTagDisplay() : "") : "";

        // Limpar equipes antigas do jogador
        for (Team old : player.getScoreboard().getTeams()) {
            if (old.getName().startsWith("tag:") && old.hasEntry(player.getName())) {
                old.unregister();
            }
        }

        Team team = createTeamIfNotExists(order, player, player.getName(), prefix, suffix);
        Scoreboard scoreboard = team.getScoreboard();

        player.setDisplayName(team.getPrefix() + player.getName() + team.getSuffix());
        player.setScoreboard(scoreboard);

        for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
            if (onlinePlayer.getUniqueId().equals(player.getUniqueId())) continue;

            Account onlineAccount = Engine.getAccountController().of(onlinePlayer.getUniqueId());

            // Exibe a tag do jogador `player` para `onlinePlayer`
            applyTagForViewer(player, onlinePlayer, tag);

            // Exibe a tag do `onlinePlayer` para o `player`
            TagBuilder onlineTag = onlineAccount.getTag();

            if (UserModel.has(onlinePlayer.getUniqueId()))
                onlineTag = UserModel.of(onlinePlayer.getUniqueId()).getTag();

            applyTagForViewer(onlinePlayer, player, onlineTag);
        }
    }

    private static void applyTagForViewer(Player player, Player viewer, TagBuilder tag) {
        if (viewer.getScoreboard() == null ||
                viewer.getScoreboard().equals(Bukkit.getScoreboardManager().getMainScoreboard())) {
            viewer.setScoreboard(Bukkit.getScoreboardManager().getNewScoreboard());
        }

        Scoreboard scoreboard = viewer.getScoreboard();

        for (Team old : scoreboard.getTeams()) {
            if (old.getName().startsWith("tag:") && old.hasEntry(player.getName())) {
                old.unregister();
            }
        }

        Account viewerAccount  = Engine.getAccountController().of(viewer.getUniqueId());
        Account playerAccount  = Engine.getAccountController().of(player.getUniqueId());

        String viewerPrefix = getAdjustedPrefix(viewerAccount.getTagPrefix(), tag);

        String playerClanTag = playerAccount != null && !playerAccount.isUsingFake() &&
                playerAccount.hasClan() && playerAccount.getToggle().isClanTagEnabled()
                ? " " + playerAccount.getClanTagDisplay() : "";

        String viewerClanTag = !viewerAccount.isUsingFake() &&
                viewerAccount.hasClan() && viewerAccount.getToggle().isClanTagEnabled()
                ? " " + viewerAccount.getClanTagDisplay() : "";

        String viewerOrder = "tag:" + tag.getOrder() + ":" + player.getEntityId();

        Team viewerTeam = scoreboard.getTeam(viewerOrder);
        if (viewerTeam == null) viewerTeam = scoreboard.registerNewTeam(viewerOrder);

        viewerTeam.setCanSeeFriendlyInvisibles(false);
        viewerTeam.setPrefix(viewerPrefix);
        viewerTeam.setSuffix(playerClanTag);
        viewerTeam.addEntry(player.getName());

        viewer.setDisplayName(viewerPrefix + viewer.getName() + viewerClanTag);
    }

    private static Team createTeamIfNotExists(String order, Player player, String entry, String prefix, String suffix) {
        Scoreboard scoreboard = player.getScoreboard();

        if (scoreboard == null || scoreboard.equals(Bukkit.getScoreboardManager().getMainScoreboard()))
            scoreboard = Bukkit.getScoreboardManager().getNewScoreboard();

        Team team = scoreboard.getTeam(order);
        if (team == null) team = scoreboard.registerNewTeam(order);

        team.setCanSeeFriendlyInvisibles(false);
        team.setPrefix(prefix);
        team.setSuffix(suffix);

        if (!team.hasEntry(entry))
            team.addEntry(entry);

        return team;
    }

    private static String getAdjustedPrefix(TagPrefix prefixType, TagBuilder tag) {
        String prefix = tag.getByPrefix(prefixType);

        if (prefix.length() > 16)
            prefix = prefix.substring(0, 16);

        return prefix;
    }

    public static void removeTag(Player player) {
        player.setDisplayName(player.getName());
        player.setPlayerListName(player.getName());

        player.getScoreboard().getTeams().stream()
                .filter(team -> team.getName().startsWith("tag:"))
                .forEach(Team::unregister);

        for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
            if (onlinePlayer.equals(player) || onlinePlayer.getScoreboard().equals(Bukkit.getScoreboardManager().getMainScoreboard()))
                continue;

            onlinePlayer.getScoreboard().getTeams().forEach(team -> removeEntries(team, player.getName()));
        }
    }

    private static void removeEntries(Team team, String entry) {
        if (team.getName().startsWith("tag:")) {
            team.removeEntry(entry);

            if (team.getEntries().isEmpty())
                team.unregister();
        }
    }
}
