package br.lands.dev.engine.api.arcade.objects.room.team;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import net.md_5.bungee.api.ChatColor;
import br.lands.dev.engine.api.arcade.objects.room.Room;
import br.lands.dev.engine.account.metadata.tag.Tag;
import br.lands.dev.engine.account.metadata.tag.builder.TagBuilder;
import br.lands.dev.engine.account.metadata.tag.cache.TagCacheLoader;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Getter
@Setter
@AllArgsConstructor
@ToString
public class Team
{

    private final String name;
    private final String id;

    private final ChatColor color;
    private final Color rgb;

    private final Room arena;
    private final Location spawn;

    private final Set<UUID> members = new HashSet<>();

    private int maxPlayers;

    @Override
    public boolean equals(Object teamObj)
    {
        if (teamObj == null || getClass() != teamObj.getClass()) return false;

        Team team = (Team) teamObj;

        return team.getArena().equals(arena) && team.getName().equals(name) && team.getId().equals(id);
    }

    public List<Player> getPlayers()
    {
        return members.stream().map(Bukkit::getPlayer).collect(Collectors.toList());
    }

    public int getTotalPlayers()
    {
        return members.size();
    }

    public boolean isFull()
    {
        return members.size() >= maxPlayers;
    }

    public boolean isDead()
    {
        return members.isEmpty();
    }

    public String getColoredName()
    {
        return color + name;
    }

    public String getIdBoldName()
    {
        return color + "§l" + id + "§r " + name;
    }

    public String getCodeId()
    {
        return name.toLowerCase() + ":" + id.toLowerCase();
    }

    public TagBuilder getTag()
    {
        TagBuilder tag = TagCacheLoader.find(name);

        if (tag == null)
            tag = Tag.SPECTATOR.getBuilder();

        return tag;
    }
}
