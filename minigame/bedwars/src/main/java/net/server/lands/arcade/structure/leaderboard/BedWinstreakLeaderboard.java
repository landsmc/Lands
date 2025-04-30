package net.server.lands.arcade.structure.leaderboard;

import net.server.lands.engine.Engine;
import net.server.lands.engine.api.arcade.objects.type.ArcadeType;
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
import java.util.logging.Level;

public class BedWinstreakLeaderboard extends LeaderboardHologram {

    private final ArcadeType arcade;

    public BedWinstreakLeaderboard(ArcadeType arcade, Player player, Location location) {
        super(arcade.name() + "_winstreak", player, location, 10);

        this.arcade = arcade;
    }

    @Override
    public void handle() {
        try {
            HologramClient hologram = getHologram();

            int itemsPerPage = 10;
            int totalPages = (int) Math.ceil(100.0 / itemsPerPage); // 100 items, 10 per page

            hologram.writeProperty("page", 0);

            int currentPage = hologram.getInt("page");

            List<BedMember> members = Engine.getBedData().ranking("metadata.statsList", 100)
                    .stream()
                    .filter(member -> Engine.getProfileData().of(member.getId()) != null)
                    .sorted((a, b) -> Integer.compare(b.getTotalWinstreak(arcade), a.getTotalWinstreak(arcade))) // Ordem decrescente
                    .toList();

            List<String> lines = new ArrayList<>(Arrays.asList(
                    String.format("§b§lTOP 100 §7(%d/%d)", currentPage + 1, totalPages),
                    "§e§lWINSTREAK",
                    ""
            ));

            int start = currentPage * itemsPerPage;

            List<BedMember> memberList = new ArrayList<>(members);

            for (int i = start; i < start + itemsPerPage; i++) {
                if (i < memberList.size()) {
                    BedMember member = memberList.get(i);

                    Profile profile = Engine.getProfileData().of(member.getId());

                    lines.add(String.format("§e%s. %s §7- %s",
                            i + 1,
                            profile.getGroup().getColor() + profile.getName() + (profile.hasClan() ? " §8[" + profile.getClan().getTag() + "]" : ""),
                            Util.formatNumber(member.getTotalWinstreak(arcade))
                    ));
                } else {
                    lines.add(String.format("§e%s. §7...", i + 1));
                }
            }

            lines.add("§6§lClique para trocar!");

            hologram.setSpaciousText(lines);

            hologram.setTouch((player, touch) -> {
                int nextPage = (hologram.getInt("page") + 1) % totalPages;
                hologram.writeProperty("page", nextPage);

                updateHologram(memberList, itemsPerPage, totalPages, nextPage);
                player.playSound(Sound.CLICK);
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Method to update hologram text based on page
    private void updateHologram(List<BedMember> memberList, int itemsPerPage, int totalPages, int nextPage) {
        HologramClient hologram = getHologram();

        List<String> newLines = new ArrayList<>(Arrays.asList(
                String.format("§b§lTOP 100 §7(%d/%d)", nextPage + 1, totalPages),
                "§e§lWINSTREAK",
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
                        Util.formatNumber(member.getTotalWinstreak(arcade))
                ));
            } else {
                newLines.add(String.format("§e%s. §7...", i + 1));
            }
        }

        newLines.add("§6§lClique para trocar!");

        hologram.setSpaciousText(newLines);
    }
}