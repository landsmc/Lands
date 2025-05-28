package br.lands.dev.engine.api.collectible.type.artifact;

import br.lands.dev.engine.Engine;
import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.api.collectible.Collectible;
import br.lands.dev.engine.api.collectible.CollectibleCategory;
import br.lands.dev.engine.api.collectible.rarity.CollectibleRarity;
import br.lands.dev.engine.api.collectible.type.artifact.listener.ArtifactListener;
import br.lands.dev.engine.api.item.Item;
import lombok.Getter;
import br.lands.dev.engine.account.metadata.group.type.GroupType;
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
        Account account = Engine.getAccountController().of(player.getUniqueId());

        if (account == null) return false;

        if (account.hasCooldown(getCooldownKey())) {
            account.send("§cAguarde " + account.getCooldownTime(getCooldownKey()) + " para usar " + getName() + " novamente.");
            return true;
        }

        return false;
    }

    public void setCooldown(Player player, long time) {
        Account account = Engine.getAccountController().of(player.getUniqueId());

        if (account == null) return;

        if (!account.isStaffer())
            account.setCooldown(getCooldownKey(), time);
    }

    public static void handle() {
        Bukkit.getPluginManager().registerEvents(new ArtifactListener(), Engine.getJavaPlugin());
    }
}
