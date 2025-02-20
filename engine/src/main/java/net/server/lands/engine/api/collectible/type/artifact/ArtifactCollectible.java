package net.server.lands.engine.api.collectible.type.artifact;

import net.server.lands.engine.Engine;
import net.server.lands.engine.api.collectible.Collectible;
import net.server.lands.engine.api.collectible.CollectibleCategory;
import net.server.lands.engine.api.collectible.rarity.CollectibleRarity;
import net.server.lands.engine.api.collectible.type.artifact.listener.ArtifactListener;
import net.server.lands.engine.api.item.Item;
import lombok.Getter;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.profile.metadata.group.type.GroupType;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;

import java.util.List;

@Getter
public abstract class ArtifactCollectible extends Collectible implements Listener {

    public ArtifactCollectible(String name, CollectibleRarity rarity, List<GroupType> groups, long releasedAt) {
        super(name, CollectibleCategory.ARTIFACT, rarity, groups, releasedAt);

        Bukkit.getPluginManager().registerEvents(this, Engine.getJavaPlugin());

        Engine.getCollectibleController().save(this);
    }

    public abstract void handle(Player host);

    public ItemStack getArtifactItem() {
        if (getIcon() == null) return null;

        return Item.of(getIcon().getType(), "§a" + getName() + " §7(Clique)");
    }

    public String getCooldownKey() {
        return "artifact-collectible-cooldown-" + getName().toLowerCase();
    }

    public boolean hasCooldown(Player player) {
        Profile profile = Engine.getProfileController().of(player.getUniqueId());

        if (profile == null) return false;

        if (profile.hasCooldown(getCooldownKey())) {
            profile.send("§cAguarde " + profile.getCooldownTime(getCooldownKey()) + " para usar " + getName() + " novamente.");
            return true;
        }

        return false;
    }

    public void setCooldown(Player player, long time) {
        Profile profile = Engine.getProfileController().of(player.getUniqueId());

        if (profile == null) return;

        if (!profile.isStaffer())
            profile.setCooldown(getCooldownKey(), time);
    }

    public static void handle() {
        Bukkit.getPluginManager().registerEvents(new ArtifactListener(), Engine.getJavaPlugin());
    }
}
