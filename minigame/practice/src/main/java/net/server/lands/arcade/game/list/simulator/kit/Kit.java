package net.server.lands.arcade.game.list.simulator.kit;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.server.lands.arcade.game.list.simulator.kit.list.Neo;
import net.server.lands.arcade.game.list.simulator.kit.list.None;
import net.server.lands.arcade.user.User;
import net.server.lands.arcade.user.provider.types.simulator.SimulatorUser;
import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.bukkit.BukkitEngine;
import net.server.lands.engine.bukkit.api.cooldown.Cooldown;
import net.server.lands.engine.bukkit.service.manager.list.CooldownManager;
import net.server.lands.engine.event.IgnoreEvent;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;

import java.text.DecimalFormat;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@Getter
@RequiredArgsConstructor
@IgnoreEvent
public abstract class Kit implements Listener {

    private final String name;
    private final Item icon;

    private final long cooldown;

    private final List<String> lore;

    public Kit(String name, Item icon, long cooldown, String... lore) {
        this(name, icon, cooldown, Arrays.asList(lore));
    }

    public List<Item> getKitItems() {
        return Collections.emptyList();
    }

    public void setCooldown(Player player) {
        BukkitEngine.getManager().getCooldown().addCooldown(player.getUniqueId(), "kit-" + name, cooldown);
    }

    public boolean hasCooldown(Player player) {
        CooldownManager manager = BukkitEngine.getManager().getCooldown();

        String name = getName();

        if (manager.hasCooldown(player, "kit-" + name)) {
            Cooldown cooldown = manager.getCooldown(player, "kit-" + name);
            if (cooldown == null) return false;

            player.sendMessage("§cAguarde " + new DecimalFormat("#.#").format(cooldown.getRemaining())
                    + "s para usar o kit " + name + " novamente.");
            return true;
        }

        return false;
    }

    public boolean isKitItem(ItemStack stack) {
        if (stack == null || stack.getType() == Material.AIR) return false;

        return getKitItems().stream().anyMatch(item -> item.isSimilar(stack));
    }

    public boolean isUsing(Player player) {
        User userObj = (User) User.of(player.getUniqueId());

        if (!(userObj instanceof SimulatorUser)) return false;

        SimulatorUser user = (SimulatorUser) userObj;

        return user.isSelected(this);
    }

    public boolean isUsingNeo(Player player) {
        SimulatorUser user = (SimulatorUser) SimulatorUser.of(player.getUniqueId());

        return user != null && user.isSelected(Neo.class);
    }

    public boolean isNone() {
        return getClass().isAssignableFrom(None.class);
    }
}
