package net.server.lands.engine.bukkit.util.tag;

import net.server.lands.engine.Engine;
import net.server.lands.engine.bukkit.service.user.UserModel;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.profile.metadata.tag.Tag;
import net.server.lands.engine.profile.metadata.tag.builder.TagBuilder;
import net.server.lands.engine.profile.metadata.tag.prefix.TagPrefix;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

public class TagHandler {

    public static void updateTag(Profile profile) {
        updateTag(profile, UserModel.has(profile.getId()) ? UserModel.of(profile.getId()).getTag() : profile.getTag());
    }

    public static void updateTag(Player player) {
        Profile profile = Engine.getProfileController().of(player.getUniqueId());

        if (profile != null)
            updateTag(profile);
    }

    public static void updateTag(Profile profile, TagBuilder tag) {
        Player player = profile.player();

        if (player == null) return;

        if (tag == null)
            tag = Tag.DEFAULT.getBuilder();

        String order = "tag:" + tag.getOrder() + ":" + player.getEntityId();

        String prefix = getAdjustedPrefix(profile.getTagPrefix(), tag);
        String suffix = !profile.isUsingFake() ? (profile.hasClan() && profile.getToggle().isClanTagEnabled() ? " " + profile.getClanTagDisplay() : "") : "";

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
            if (onlinePlayer.equals(player)) continue;

            Profile onlineProfile = Engine.getProfileController().of(onlinePlayer.getUniqueId());

            // Exibe a tag do jogador `player` para `onlinePlayer`
            applyTagForViewer(player, onlinePlayer, tag);

            // Exibe a tag do `onlinePlayer` para o `player`
            TagBuilder onlineTag = onlineProfile.getTag();

            if (UserModel.has(onlinePlayer.getUniqueId()))
                onlineTag = UserModel.of(onlinePlayer.getUniqueId()).getTag();

            applyTagForViewer(onlinePlayer, player, onlineTag);
        }
    }

    private static void applyTagForViewer(Player player, Player viewer, TagBuilder tag) {
        UserModel viewerModel = UserModel.of(viewer.getUniqueId());
        if (viewerModel == null) return;

        Profile viewerProfile = viewerModel.getProfile();

        // Definindo o prefixo do viewer com base no TagPrefix do visualizador
        TagPrefix viewerPrefixType = viewerProfile.getTagPrefix();
        String viewerPrefix = getAdjustedPrefix(viewerPrefixType, tag);

        // Verifica a própria tag de clã do viewer
        String viewerClanTag = !viewerProfile.isUsingFake() ? (viewerProfile.hasClan() && viewerProfile.getToggle().isClanTagEnabled()
                ? " " + viewerProfile.getClanTagDisplay()
                : "") : "";

        // Verifica a tag de clã do player
        Profile playerProfile = Engine.getProfileController().of(player.getUniqueId());

        String playerClanTag = playerProfile != null && !playerProfile.isUsingFake() ? (playerProfile.hasClan() && playerProfile.getToggle().isClanTagEnabled()
                ? " " + playerProfile.getClanTagDisplay()
                : "") : "";

        // Gerar ordem para o time específico do visualizador
        String viewerOrder = "tag:" + tag.getOrder() + ":" + player.getEntityId();

        // Removendo times antigos para o visualizador
        for (Team old : viewer.getScoreboard().getTeams()) {
            if (old.getName().startsWith("tag:") && old.hasEntry(player.getName())) {
                old.unregister();
            }
        }

        // Criando ou obtendo a equipe com a tag ajustada para o visualizador, com a tag de clã do player
        Team viewerTeam = createTeamIfNotExists(viewerOrder, viewer, player.getName(), viewerPrefix, playerClanTag);

        // Adicionando o jogador (player) à equipe com a visualização do viewer
        viewerTeam.addEntry(player.getName());

        // Adicionando a própria tag de clã do viewer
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
