package br.lands.dev.arcade.user.provider.types;

import br.lands.dev.arcade.game.arena.Arena;
import br.lands.dev.arcade.user.User;
import br.lands.dev.engine.Engine;
import br.lands.dev.engine.api.arcade.objects.type.ArcadeType;
import br.lands.dev.engine.member.objects.arcade.stats.ArcadeStats;
import br.lands.dev.engine.member.type.pvp.PvPMember;
import br.lands.dev.engine.member.type.pvp.objects.stats.LavaStats;
import br.lands.dev.engine.member.type.pvp.objects.stats.asset.LavaStatsAssets;
import org.bukkit.entity.Player;

public class LavaUser extends User {

    public LavaUser(PvPMember member, Arena arena) {
        super(member, arena);
    }

    public ArcadeStats getStats() {
        return getMember().getStats(ArcadeType.PVP_LAVA);
    }

    public int getInt(LavaStatsAssets assets) {
        return getStats().getInt(assets.id());
    }

    public void addInt(LavaStatsAssets assets, int value) {
        getStats().setInt(assets.id(), getInt(assets) + value);
    }

    public void removeInt(LavaStatsAssets assets, int value) {
        getStats().setInt(assets.id(), getInt(assets) - value);
    }

    public void conclude(LavaStats.LavaLevel level) {
        Player player = getPlayer();

        PvPMember member = getMember();

        ArcadeStats stats = getStats();

        int xp = Engine.getRandom().ints(15, 35).findFirst().orElse(15),
                coins = Engine.getRandom().ints(70, 150).findFirst().orElse(70);

//
//        stats.incrementLevel(level);
        member.updateStats(stats);

        member.addCoins(coins);

        player.sendMessage(new String[]{
                "§aO nível " + level.getColoredName() + "§a foi concluído.",
                "§b+" + xp + " XP's",
                "§6+" + coins + " Coins"});

        getArena().spawn(player);
    }
}