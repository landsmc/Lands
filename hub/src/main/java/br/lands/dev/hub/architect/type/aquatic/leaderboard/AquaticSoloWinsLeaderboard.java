package br.lands.dev.hub.architect.type.aquatic.leaderboard;

import br.lands.dev.engine.Engine;
import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.api.arcade.objects.type.ArcadeType;
import br.lands.dev.engine.bukkit.api.hologram.leaderboard.LeaderboardHologram;
import br.lands.dev.engine.bukkit.api.hologram.type.client.HologramClient;
import br.lands.dev.engine.member.objects.arcade.stats.normal.stat.ArcadeNormalStat;
import br.lands.dev.engine.member.type.aquatic.AquaticMember;
import br.lands.dev.engine.util.Util;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class AquaticSoloWinsLeaderboard extends LeaderboardHologram {

    public AquaticSoloWinsLeaderboard(Player player, Location location) {
        super("solowins", player, location, 10);
    }

    @Override
    public void handle() {
        HologramClient hologram = getHologram();

        int itemsPerPage = 10;
        int totalPages = (int) Math.ceil(100.0 / itemsPerPage); // 100 items, 10 per page

        // Retrieve the page number from the hologram, default to 0 if not set
        hologram.writeProperty("page", 0);

        int currentPage = hologram.getInt("page");

        // Fetch top 100 players
        List<AquaticMember> members = Engine.getAquaticData().ranking("metadata.statsList", 100)
                .stream()
                .filter(member -> Engine.getAccountData().of(member.getId()) != null)
                .sorted((a, b) -> Integer.compare(b.getStats(ArcadeType.AQUATIC_SOLO).getInt(ArcadeNormalStat.WIN_STREAK), a.getStats(ArcadeType.AQUATIC_SOLO).getInt(ArcadeNormalStat.WIN_STREAK)))
                .toList();

        // Add header
        List<String> lines = new ArrayList<>(Arrays.asList(
                String.format("§b§lTOP 100 §7(%d/%d)", currentPage + 1, totalPages),
                "§e§lSOLO WINSTREAK",
                ""
        ));

        // Calculate start and end indices for the current page
        int start = currentPage * itemsPerPage;

        // Convert Collection to List for easier access by index
        List<AquaticMember> memberList = new ArrayList<>(members);

        for (int i = start; i < start + itemsPerPage; i++) {
            if (i < memberList.size()) {
                AquaticMember member = memberList.get(i);

                Account account = Engine.getAccountData().of(member.getId());

                lines.add(String.format("§e%s. %s §7- %s",
                        i + 1,
                        account.getGroup().getColor() + account.getName() + (account.hasClan() ? " §8[" + account.getClan().getTag() + "]" : ""),
                        Util.formatNumber(member.getStats(ArcadeType.AQUATIC_SOLO).getInt(ArcadeNormalStat.WIN_STREAK))
                ));
            } else {
                lines.add(String.format("§e%s. §7...", i + 1));
            }
        }

        // Add footer
        lines.add("§6§lClique para trocar!");

        hologram.setSpaciousText(lines);

        // Handle touch events to navigate pages
        hologram.setTouch((player, touch) -> {
            int nextPage = (hologram.getInt("page") + 1) % totalPages; // Cycle to the next page, wrapping around after the last page
            hologram.writeProperty("page", nextPage); // Store the new page number

            updateHologram(memberList, itemsPerPage, totalPages, nextPage); // Update the hologram text for the new page
            player.playSound(player.getLocation(), Sound.CLICK, 1f, 1f);
        });
    }

    // Method to update hologram text based on page
    private void updateHologram(List<AquaticMember> memberList, int itemsPerPage, int totalPages, int nextPage) {
        HologramClient hologram = getHologram();

        List<String> newLines = new ArrayList<>(Arrays.asList(
                String.format("§b§lTOP 100 §7(%d/%d)", nextPage + 1, totalPages),
                "§e§lSOLO WINSTREAK",
                ""));

        int startIdx = nextPage * itemsPerPage;

        for (int i = startIdx; i < startIdx + itemsPerPage; i++) {
            if (i < memberList.size()) {
                AquaticMember member = memberList.get(i);

                Account account = Engine.getAccountData().of(member.getId());

                if (account == null) {
                    newLines.add(String.format("§e%s. ...", i + 1));
                    continue;
                }

                newLines.add(String.format("§e%s. %s §7- %s",
                        i + 1,
                        account.getGroup().getColor() + account.getName() + (account.hasClan() ? " §8[" + account.getClan().getTag() + "]" : ""),
                        Util.formatNumber(member.getStats(ArcadeType.AQUATIC_SOLO).getInt(ArcadeNormalStat.WIN_STREAK))
                ));
            } else {
                newLines.add(String.format("§e%s. §7...", i + 1));
            }
        }

        newLines.add("§6§lClique para trocar!");

        hologram.setSpaciousText(newLines);
    }
}