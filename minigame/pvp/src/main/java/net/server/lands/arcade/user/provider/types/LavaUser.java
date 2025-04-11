package net.server.lands.arcade.user.provider.types;

import net.server.lands.arcade.game.arena.Arena;
import net.server.lands.arcade.user.User;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.arcade.objects.type.ArcadeType;
import net.server.lands.engine.profile.member.objects.arcade.stats.ArcadeStats;
import net.server.lands.engine.profile.member.type.pvp.PvPMember;
import net.server.lands.engine.profile.member.type.pvp.objects.stats.LavaStats;
import net.server.lands.engine.profile.member.type.pvp.objects.stats.asset.LavaStatsAssets;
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