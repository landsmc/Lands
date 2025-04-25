package net.server.lands.hub.architect.type.bedwars.leaderboard;

import net.server.lands.engine.Engine;
import net.server.lands.engine.bukkit.api.hologram.leaderboard.LeaderboardHologram;
import net.server.lands.engine.bukkit.api.hologram.type.client.HologramClient;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.profile.member.type.bedwars.BedMember;
import net.server.lands.engine.util.Util;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class BedFinalKillLeaderboard extends LeaderboardHologram {

    public BedFinalKillLeaderboard(Player player, Location location) {
        super("kills", player, location, 10);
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
        List<BedMember> members = Engine.getBedData().ranking("metadata.statsList", 100)
                .stream()
                .filter(member -> Engine.getProfileData().of(member.getId()) != null)
                .sorted((a, b) -> Integer.compare(b.getTotalFinalKills(), a.getTotalFinalKills()))
                .toList();

        // Add header
        List<String> lines = new ArrayList<>(Arrays.asList(
                String.format("§b§lTOP 100 §7(%d/%d)", currentPage + 1, totalPages),
                "§e§lKILLS FINAIS",
                ""
        ));

        // Calculate start and end indices for the current page
        int start = currentPage * itemsPerPage;

        // Convert Collection to List for easier access by index
        List<BedMember> memberList = new ArrayList<>(members);

        for (int i = start; i < start + itemsPerPage; i++) {
            if (i < memberList.size()) {
                BedMember member = memberList.get(i);

                Profile profile = Engine.getProfileData().of(member.getId());

                lines.add(String.format("§e%s. %s §7- %s",
                        i + 1,
                        profile.getGroup().getColor() + profile.getName() + (profile.hasClan() ? " §8[" + profile.getClan().getTag() + "]" : ""),
                        Util.formatNumber(member.getTotalFinalKills())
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
            player.playSound(Sound.CLICK);
        });
    }

    // Method to update hologram text based on page
    private void updateHologram(List<BedMember> memberList, int itemsPerPage, int totalPages, int nextPage) {
        HologramClient hologram = getHologram();

        List<String> newLines = new ArrayList<>(Arrays.asList(
                String.format("§b§lTOP 100 §7(%d/%d)", nextPage + 1, totalPages),
                "§e§lKILLS FINAIS",
                ""));

        int startIdx = nextPage * itemsPerPage;

        for (int i = startIdx; i < startIdx + itemsPerPage; i++) {
            if (i < memberList.size()) {
                BedMember member = memberList.get(i);

                Profile profile = Engine.getProfileData().of(member.getId());

                if (profile == null) {
                    newLines.add(String.format("§e%s. ...", i + 1));
                    continue;
                }

                newLines.add(String.format("§e%s. %s §7- %s",
                        i + 1,
                        profile.getGroup().getColor() + profile.getName() + (profile.hasClan() ? " §8[" + profile.getClan().getTag() + "]" : ""),
                        Util.formatNumber(member.getTotalFinalKills())
                ));
            } else {
                newLines.add(String.format("§e%s. §7...", i + 1));
            }
        }

        newLines.add("§6§lClique para trocar!");

        hologram.setSpaciousText(newLines);
    }
}