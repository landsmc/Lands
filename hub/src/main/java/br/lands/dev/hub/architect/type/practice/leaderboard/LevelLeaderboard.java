package br.lands.dev.hub.architect.type.practice.leaderboard;

import br.lands.dev.engine.Engine;
import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.api.level.LevelApi;
import br.lands.dev.engine.bukkit.api.hologram.leaderboard.LeaderboardHologram;
import br.lands.dev.engine.bukkit.api.hologram.type.client.HologramClient;
import br.lands.dev.engine.member.type.practice.PracticeMember;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class LevelLeaderboard extends LeaderboardHologram {

    public LevelLeaderboard(Player host, Location location) {
        super("level", host, location, 10);
    }

    @Override
    public void handle() {
        HologramClient client = getHologram();

        int itemsPerPage = 10;
        int totalPages = (int) Math.ceil(100.0 / itemsPerPage);

        client.writeProperty("page", 0);

        int currentPage = client.getInt("page"),
                start = currentPage * itemsPerPage;

        List<String> lines = new ArrayList<>(Arrays.asList(
                String.format("§6§lTOP 100 §7(%d/%d)", currentPage + 1, totalPages),
                "§e§lNÍVEL",
                ""
        ));

        List<PracticeMember> memberList = new ArrayList<>(Engine.getPracticeData().ranking("info.level", 100).stream()
                .filter(member -> Engine.getAccountData().of(member.getId()) != null)
                .toList());

        for (int i = start; i < start + itemsPerPage; i++) {
            if (i < memberList.size()) {
                PracticeMember member = memberList.get(i);

                if (member == null) continue;

                Account account = Engine.getAccountData().of(member.getId());

                lines.add(String.format("§e%s. %s §7- %s",
                        i + 1,
                        account.getGroup().getColor() + account.getName() + (account.hasClan() ? " §8[" + account.getClan().getTag() + "]" : ""),
                        LevelApi.getDefaultLevelColor(member.getInfoLevel())
                ));
            } else {
                lines.add(String.format("§e%s. §7...", i + 1));
            }
        }

        lines.addAll(List.of(
                "",
                "§eClique para alternar."
        ));

        client.setSpaciousText(lines);

        client.setTouch((player, touch) -> {
            int nextPage = (client.getInt("page") + 1) % totalPages;
            client.writeProperty("page", nextPage);

            updateHologram(memberList, itemsPerPage, totalPages, nextPage);
            player.playSound(player.getLocation(), Sound.CLICK, 1f, 1f);
        });
    }

    private void updateHologram(List<PracticeMember> memberList, int itemsPerPage, int totalPages, int nextPage) {
        HologramClient hologram = getHologram();

        List<String> newLines = new ArrayList<>(Arrays.asList(
                String.format("§6§lTOP 100 §7(%d/%d)", nextPage + 1, totalPages),
                "§e§lNÍVEL",
                ""));

        int startIdx = nextPage * itemsPerPage;

        for (int i = startIdx; i < startIdx + itemsPerPage; i++) {
            if (i < memberList.size()) {
                PracticeMember member = memberList.get(i);

                if (member == null) continue;

                Account account = Engine.getAccountData().of(member.getId());

                if (account == null) {
                    newLines.add(String.format("§e%s. ...", i + 1));
                    continue;
                }

                newLines.add(String.format("§e%s. %s §7- %s",
                        i + 1,
                        account.getGroup().getColor() + account.getName() + (account.hasClan() ? " §8[" + account.getClan().getTag() + "]" : ""),
                        LevelApi.getDefaultLevelColor(member.getInfoLevel())
                ));
            } else {
                newLines.add(String.format("§e%s. §7...", i + 1));
            }
        }

        newLines.addAll(List.of(
                "",
                "§eClique para alternar."
        ));

        hologram.setSpaciousText(newLines);
    }
}
